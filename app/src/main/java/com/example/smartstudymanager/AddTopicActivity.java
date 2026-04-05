package com.example.smartstudymanager;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * AddTopicActivity.java
 * Screen that allows users to add a new Study Topic.
 * Validates input and adds to the in-memory ArrayList via TopicManager.
 */
public class AddTopicActivity extends AppCompatActivity {

    // ─── Views ────────────────────────────────────────────────────────────────
    private TextInputLayout     tilName;
    private TextInputLayout     tilSubject;
    private TextInputEditText   etName;
    private TextInputEditText   etSubject;
    private RadioGroup          rgDifficulty;
    private RadioButton         rbEasy;
    private RadioButton         rbMedium;
    private RadioButton         rbHard;
    private MaterialButton      btnSave;
    private MaterialButton      btnClear;

    // ─── Lifecycle ────────────────────────────────────────────────────────────
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_topic);

        // Show back arrow in toolbar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Add New Topic");
        }

        bindViews();
        setupClickListeners();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    // ─── Setup ────────────────────────────────────────────────────────────────

    private void bindViews() {
        tilName      = findViewById(R.id.tilName);
        tilSubject   = findViewById(R.id.tilSubject);
        etName       = findViewById(R.id.etName);
        etSubject    = findViewById(R.id.etSubject);
        rgDifficulty = findViewById(R.id.rgDifficulty);
        rbEasy       = findViewById(R.id.rbEasy);
        rbMedium     = findViewById(R.id.rbMedium);
        rbHard       = findViewById(R.id.rbHard);
        btnSave      = findViewById(R.id.btnSave);
        btnClear     = findViewById(R.id.btnClear);
    }

    private void setupClickListeners() {
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                saveTopic();
            }
        });

        btnClear.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                clearForm();
            }
        });
    }

    // ─── Logic ────────────────────────────────────────────────────────────────

    private void saveTopic() {
        // Validate name
        String name = etName.getText() != null ? etName.getText().toString().trim() : "";
        if (TextUtils.isEmpty(name)) {
            tilName.setError("Topic name is required");
            return;
        }
        tilName.setError(null);

        // Validate subject
        String subject = etSubject.getText() != null ? etSubject.getText().toString().trim() : "";
        if (TextUtils.isEmpty(subject)) {
            tilSubject.setError("Subject is required");
            return;
        }
        tilSubject.setError(null);

        // Determine difficulty
        int selectedId = rgDifficulty.getCheckedRadioButtonId();
        int difficulty;
        if (selectedId == R.id.rbEasy)        difficulty = Topic.DIFFICULTY_EASY;
        else if (selectedId == R.id.rbHard)   difficulty = Topic.DIFFICULTY_HARD;
        else                                  difficulty = Topic.DIFFICULTY_MEDIUM; // default

        // Create & save topic
        Topic newTopic = new Topic(name, subject, difficulty);
        boolean added  = TopicManager.getInstance().addTopic(newTopic);

        if (added) {
            Toast.makeText(this, "✅ Topic \"" + name + "\" added!", Toast.LENGTH_SHORT).show();
            clearForm();
            finish(); // go back to previous screen
        } else {
            Toast.makeText(this, "⚠️ A topic with this name already exists.", Toast.LENGTH_SHORT).show();
        }
    }

    private void clearForm() {
        etName.setText("");
        etSubject.setText("");
        rbMedium.setChecked(true);
        tilName.setError(null);
        tilSubject.setError(null);
    }
}
