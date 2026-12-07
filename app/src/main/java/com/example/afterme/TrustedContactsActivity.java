package com.example.afterme;

import android.database.sqlite.SQLiteException;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.room.Room;

import com.example.afterme.database.AppDatabase;
import com.example.afterme.database.TrustedContact;
import com.example.afterme.database.TrustedContactDao;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TrustedContactsActivity extends AppCompatActivity {
    private final ExecutorService databaseExecutor = Executors.newSingleThreadExecutor();
    private AppDatabase database;
    private TextView savedContacts;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_trusted_contacts);

        database = Room.databaseBuilder(getApplicationContext(), AppDatabase.class,
                "after_me_database").build();
        savedContacts = findViewById(R.id.textSavedContacts);

        EditText name = findViewById(R.id.editContactName);
        EditText relationship = findViewById(R.id.editRelationship);
        EditText phone = findViewById(R.id.editPhoneNumber);
        TextView status = findViewById(R.id.textContactStatus);
        View save = findViewById(R.id.btnSaveContact);
        save.setOnClickListener(view -> {
            TrustedContact contact = new TrustedContact();
            contact.name = name.getText().toString().trim();
            contact.relationship = relationship.getText().toString().trim();
            contact.phoneNumber = phone.getText().toString().trim();
            if (contact.name.isEmpty() || contact.relationship.isEmpty()
                    || contact.phoneNumber.isEmpty()) {
                status.setText(R.string.contact_missing_fields);
                return;
            }
            save.setEnabled(false);
            databaseExecutor.execute(() -> {
                int result;
                try {
                    TrustedContactDao contacts = database.trustedContactDao();
                    result = contacts.insertIfNew(contact)
                            ? R.string.contact_saved : R.string.contact_duplicate;
                    refreshContacts();
                } catch (SQLiteException exception) {
                    result = R.string.contact_save_error;
                }
                int message = result;
                runOnUiThread(() -> {
                    if (!isDestroyed()) {
                        status.setText(message);
                        save.setEnabled(true);
                    }
                });
            });
        });
        databaseExecutor.execute(this::refreshContacts);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void refreshContacts() {
        CharSequence text;
        try {
            List<String> rows = new ArrayList<>();
            for (TrustedContact contact : database.trustedContactDao().getAllContacts()) {
                rows.add(contact.name + "\n" + contact.relationship + " · " + contact.phoneNumber);
            }
            text = rows.isEmpty() ? getText(R.string.no_contacts) : TextUtils.join("\n\n", rows);
        } catch (SQLiteException exception) {
            text = getText(R.string.contacts_load_error);
        }
        CharSequence displayText = text;
        runOnUiThread(() -> {
            if (!isDestroyed()) {
                savedContacts.setText(displayText);
            }
        });
    }

    @Override
    protected void onDestroy() {
        databaseExecutor.execute(database::close);
        databaseExecutor.shutdown();
        super.onDestroy();
    }
}
