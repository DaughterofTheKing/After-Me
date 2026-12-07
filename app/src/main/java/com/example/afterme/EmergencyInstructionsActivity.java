package com.example.afterme;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.LocationManager;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.location.LocationManagerCompat;
import androidx.core.os.CancellationSignal;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class EmergencyInstructionsActivity extends AppCompatActivity {
    private static final String FIRST_ACTION = "emergency_instructions";
    private static final String CONTACT = "emergency_contact";
    private static final String DESTINATION = "emergency_destination";
    private static final String COORDINATES = "emergency_coordinates";
    private static final String PIN_X = "emergency_pin_x";
    private static final String PIN_Y = "emergency_pin_y";
    private static final String SOUND = "emergency_sound";

    private Button useLocation;
    private Button clearLocation;
    private TextView coordinatesView;
    private TextView locationStatus;
    private String coordinates = "";
    private CancellationSignal locationRequest;
    private MediaPlayer confirmation;

    private final ActivityResultLauncher<String[]> locationPermission =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), grants -> {
                if (hasPermission(Manifest.permission.ACCESS_COARSE_LOCATION)
                        || hasPermission(Manifest.permission.ACCESS_FINE_LOCATION)) {
                    readLocation();
                } else {
                    locationStatus.setText(R.string.location_access_denied);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_emergency_instructions);
        SharedPreferences notes = getSharedPreferences("personal_notes", MODE_PRIVATE);

        EditText firstAction = findViewById(R.id.firstAction);
        EditText contact = findViewById(R.id.emergencyContact);
        EditText destination = findViewById(R.id.destination);
        MeetingSketchView sketch = findViewById(R.id.meetingSketch);
        CheckBox sound = findViewById(R.id.confirmationSound);
        TextView saveStatus = findViewById(R.id.emergencySaveStatus);
        useLocation = findViewById(R.id.useLocation);
        clearLocation = findViewById(R.id.clearLocation);
        coordinatesView = findViewById(R.id.locationCoordinates);
        locationStatus = findViewById(R.id.locationStatus);

        if (savedInstanceState == null) {
            firstAction.setText(notes.getString(FIRST_ACTION, ""));
            contact.setText(notes.getString(CONTACT, ""));
            destination.setText(notes.getString(DESTINATION, ""));
            sound.setChecked(notes.getBoolean(SOUND, false));
            coordinates = notes.getString(COORDINATES, "");
            sketch.setPin(notes.getFloat(PIN_X, .73f), notes.getFloat(PIN_Y, .33f));
        } else {
            coordinates = savedInstanceState.getString(COORDINATES, "");
            sketch.setPin(savedInstanceState.getFloat(PIN_X), savedInstanceState.getFloat(PIN_Y));
        }

        showCoordinates();
        useLocation.setOnClickListener(view -> {
            if (hasPermission(Manifest.permission.ACCESS_COARSE_LOCATION)
                    || hasPermission(Manifest.permission.ACCESS_FINE_LOCATION)) {
                readLocation();
            } else {
                locationPermission.launch(new String[] {
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                });
            }
        });
        clearLocation.setOnClickListener(view -> {
            cancelLocation();
            coordinates = "";
            showCoordinates();
        });
        findViewById(R.id.saveEmergency).setOnClickListener(view -> {
            notes.edit()
                    .putString(FIRST_ACTION, firstAction.getText().toString().trim())
                    .putString(CONTACT, contact.getText().toString().trim())
                    .putString(DESTINATION, destination.getText().toString().trim())
                    .putString(COORDINATES, coordinates)
                    .putFloat(PIN_X, sketch.getPinX())
                    .putFloat(PIN_Y, sketch.getPinY())
                    .putBoolean(SOUND, sound.isChecked())
                    .apply();
            saveStatus.setText(R.string.notes_saved);
            if (sound.isChecked()) {
                playConfirmation();
            }
        });
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.ime());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
    }

    private boolean hasPermission(String permission) {
        return ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED;
    }

    @SuppressLint("MissingPermission")
    private void readLocation() {
        LocationManager manager = getSystemService(LocationManager.class);
        String provider = null;
        if (manager != null) {
            if (hasPermission(Manifest.permission.ACCESS_FINE_LOCATION)
                    && manager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                provider = LocationManager.GPS_PROVIDER;
            } else if (manager.isProviderEnabled("fused")) {
                provider = "fused";
            } else if (manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                provider = LocationManager.NETWORK_PROVIDER;
            }
        }
        if (provider == null) {
            locationStatus.setText(R.string.location_unavailable);
            return;
        }

        CancellationSignal request = new CancellationSignal();
        locationRequest = request;
        useLocation.setEnabled(false);
        locationStatus.setText(R.string.location_lookup);
        try {
            LocationManagerCompat.getCurrentLocation(manager, provider, request,
                    ContextCompat.getMainExecutor(this), location -> {
                        if (locationRequest != request) {
                            return;
                        }
                        locationRequest = null;
                        useLocation.setEnabled(true);
                        if (location == null) {
                            locationStatus.setText(R.string.location_unavailable);
                            return;
                        }
                        coordinates = getString(R.string.location_coordinates,
                                Math.round(location.getAccuracy()),
                                location.getLatitude(), location.getLongitude());
                        showCoordinates();
                    });
        } catch (IllegalArgumentException | SecurityException exception) {
            cancelLocation();
            locationStatus.setText(R.string.location_unavailable);
        }
    }

    private void showCoordinates() {
        coordinatesView.setText(coordinates);
        boolean hasCoordinates = !coordinates.isEmpty();
        coordinatesView.setVisibility(hasCoordinates ? View.VISIBLE : View.GONE);
        clearLocation.setVisibility(hasCoordinates ? View.VISIBLE : View.GONE);
        locationStatus.setText("");
    }

    private void cancelLocation() {
        if (locationRequest != null) {
            locationRequest.cancel();
            locationRequest = null;
            useLocation.setEnabled(true);
            locationStatus.setText("");
        }
    }

    private void playConfirmation() {
        releaseConfirmation();
        confirmation = MediaPlayer.create(this, R.raw.save_confirmation);
        if (confirmation != null) {
            confirmation.setOnCompletionListener(player -> {
                if (confirmation == player) {
                    releaseConfirmation();
                }
            });
            confirmation.start();
        }
    }

    private void releaseConfirmation() {
        if (confirmation != null) {
            confirmation.release();
            confirmation = null;
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        MeetingSketchView sketch = findViewById(R.id.meetingSketch);
        state.putString(COORDINATES, coordinates);
        state.putFloat(PIN_X, sketch.getPinX());
        state.putFloat(PIN_Y, sketch.getPinY());
    }

    @Override
    protected void onStop() {
        cancelLocation();
        releaseConfirmation();
        super.onStop();
    }
}
