package com.example.afterme;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class PersonalNotesActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_personal_notes);

        String key = "my_information";
        SharedPreferences notes = getSharedPreferences("personal_notes", MODE_PRIVATE);
        TextView status = findViewById(R.id.notesStatus);
        EditText editor = findViewById(R.id.notesEditor);

        ((TextView) findViewById(R.id.notesTitle)).setText(R.string.information_title);
        editor.setHint(R.string.information_hint);
        if (savedInstanceState == null) {
            editor.setText(notes.getString(key, ""));
        }
        findViewById(R.id.saveNotes).setOnClickListener(view -> {
            notes.edit().putString(key, editor.getText().toString().trim()).apply();
            status.setText(R.string.notes_saved);
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
    }
}
