package com.example.aigenerate;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

public class SettingsActivity extends AppCompatActivity {

    SwitchCompat switchVoiceOutput, switchAutoSpeak, switchDarkMode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.fragment_settings);

        // ── Back Button ───────────────────────────────────────────
        findViewById(R.id.settingsBtnBack).setOnClickListener(v -> finish());

        // ── Switches ──────────────────────────────────────────────
        switchVoiceOutput = findViewById(R.id.switchVoiceOutput);
        switchAutoSpeak   = findViewById(R.id.switchAutoSpeak);
        switchDarkMode    = findViewById(R.id.switchDarkMode);

        switchVoiceOutput.setOnCheckedChangeListener((btn, isChecked) ->
                Toast.makeText(this,
                        "Voice Output: " + (isChecked ? "ON" : "OFF"),
                        Toast.LENGTH_SHORT).show());

        switchAutoSpeak.setOnCheckedChangeListener((btn, isChecked) ->
                Toast.makeText(this,
                        "Auto-Speak: " + (isChecked ? "ON" : "OFF"),
                        Toast.LENGTH_SHORT).show());

        switchDarkMode.setOnCheckedChangeListener((btn, isChecked) ->
                Toast.makeText(this,
                        "Dark Mode: " + (isChecked ? "ON" : "OFF") + " (Coming soon!)",
                        Toast.LENGTH_SHORT).show());

        // ── Language Row ──────────────────────────────────────────
        findViewById(R.id.settingsRowLanguage).setOnClickListener(v -> {
            String[] languages = {"English", "हिंदी (Hindi)"};
            new AlertDialog.Builder(this)
                    .setTitle("Select Language")
                    .setItems(languages, (dialog, which) -> {
                        String lang = languages[which];
                        Toast.makeText(this, lang + " selected", Toast.LENGTH_SHORT).show();
                    })
                    .show();
        });

        // ── Clear History ─────────────────────────────────────────
        findViewById(R.id.settingsRowClearHistory).setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Clear History")
                    .setMessage("Are you sure you want to delete all saved captions?")
                    .setPositiveButton("Clear", (dialog, which) ->
                            Toast.makeText(this, "History cleared!", Toast.LENGTH_SHORT).show())
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        // ── About ─────────────────────────────────────────────────
        findViewById(R.id.settingsRowAbout).setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("About AlcaptionGen")
                    .setMessage("AlcaptionGen v1.0\n\nAI-powered image caption generator.\nBuilt with ML Kit & TensorFlow Lite.\n\nSmart Vision. Spoken for You.")
                    .setPositiveButton("OK", null)
                    .show();
        });

        // ── Help & Support ────────────────────────────────────────
        findViewById(R.id.settingsRowHelp).setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Help & Support")
                    .setMessage("1. Take or choose a photo\n2. AI generates a caption\n3. Tap Speak to hear it\n4. Share or Save the result\n\nFor issues, contact: support@alcaptiongen.com")
                    .setPositiveButton("OK", null)
                    .show();
        });
    }
}