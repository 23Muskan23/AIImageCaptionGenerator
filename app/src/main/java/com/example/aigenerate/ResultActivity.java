package com.example.aigenerate;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Locale;

public class ResultActivity extends AppCompatActivity {

    ImageView btnBack, btnFav, imgResult;
    TextView tvCaption, tvConfidencePercent;
    ImageButton btnShare, btnSave;
    LinearLayout btnLanguage, btnVoice;
    androidx.appcompat.widget.AppCompatButton btnSpeak;
    ProgressBar progressBarConfidence;

    boolean isFav = false;
    TextToSpeech tts;

    String captionText;
    float confidence;
    String currentLanguage = "en";
    String captionHindi = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        // ── Initialize Views ──────────────────────────────────────
        btnBack             = findViewById(R.id.btnBack);
        btnFav              = findViewById(R.id.btnFav);
        imgResult           = findViewById(R.id.imgResult);
        tvCaption           = findViewById(R.id.tvCaption);
        tvConfidencePercent = findViewById(R.id.tvConfidencePercent);
        btnShare            = findViewById(R.id.btnShare);
        btnSave             = findViewById(R.id.btnSave);
        btnLanguage         = findViewById(R.id.btnLanguage);
        btnVoice            = findViewById(R.id.btnVoice);
        btnSpeak            = findViewById(R.id.btnSpeak);

        // ── ✅ Get bitmap from BitmapHolder (not from Intent) ──────
        Bitmap bitmap = BitmapHolder.get();
        captionText   = getIntent().getStringExtra("caption");
        confidence    = getIntent().getFloatExtra("confidence", 0.0f);

        // Fallback if something went wrong
        if (captionText == null || captionText.isEmpty()) {
            captionText = "Could not generate a caption. Please try again.";
        }
        if (bitmap == null) {
            Toast.makeText(this, "Image not received", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // ── Display image and caption ─────────────────────────────
        imgResult.setImageBitmap(bitmap);
        tvCaption.setText(captionText);

        // ── Display confidence percentage ─────────────────────────
        int confidencePct = Math.min((int)(confidence * 100), 99);
        tvConfidencePercent.setText(confidencePct + "%");

        // ── TextToSpeech setup ────────────────────────────────────
        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                tts.setLanguage(Locale.ENGLISH);
            }
        });

        // ── BACK button ───────────────────────────────────────────
        btnBack.setOnClickListener(v -> finish());

        // ── FAVORITE toggle ───────────────────────────────────────
        btnFav.setOnClickListener(v -> {
            if (!isFav) {
                btnFav.setImageResource(R.drawable.ic_heart_filled);
                isFav = true;
                Toast.makeText(this, "Added to Favorites ❤️", Toast.LENGTH_SHORT).show();
            } else {
                btnFav.setImageResource(R.drawable.ic_heart_border);
                isFav = false;
                Toast.makeText(this, "Removed from Favorites", Toast.LENGTH_SHORT).show();
            }
        });

        // ── SPEAK button ──────────────────────────────────────────
        btnSpeak.setOnClickListener(v -> {
            if (tts != null) {
                tts.speak(tvCaption.getText().toString(),
                        TextToSpeech.QUEUE_FLUSH, null, null);
            }
        });

        // ── SHARE button ──────────────────────────────────────────
        btnShare.setOnClickListener(v -> {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT,
                    "AI Caption: " + tvCaption.getText().toString());
            startActivity(Intent.createChooser(shareIntent, "Share caption via"));
        });

        // ── SAVE button ───────────────────────────────────────────
        btnSave.setOnClickListener(v -> {
            Toast.makeText(this, "Saved to History 💾", Toast.LENGTH_SHORT).show();
        });

        // ── LANGUAGE toggle (English ↔ Hindi) ─────────────────────
        btnLanguage.setOnClickListener(v -> {
            if (currentLanguage.equals("en")) {
                currentLanguage = "hi";
                captionHindi = translateToHindi(captionText);
                tvCaption.setText(captionHindi);
                tts.setLanguage(new Locale("hi"));
                Toast.makeText(this, "Hindi mode on", Toast.LENGTH_SHORT).show();
            } else {
                currentLanguage = "en";
                tvCaption.setText(captionText);
                tts.setLanguage(Locale.ENGLISH);
                Toast.makeText(this, "English mode on", Toast.LENGTH_SHORT).show();
            }
        });

        // ── VOICE toggle ──────────────────────────────────────────
        btnVoice.setOnClickListener(v -> {
            Toast.makeText(this, "Voice feature coming soon!", Toast.LENGTH_SHORT).show();
        });
    }

    private String translateToHindi(String english) {
        return english
                .replace("An image showing", "एक तस्वीर जिसमें")
                .replace("a person", "एक व्यक्ति")
                .replace("a dog", "एक कुत्ता")
                .replace("a cat", "एक बिल्ली")
                .replace("a car", "एक गाड़ी")
                .replace("in natural surroundings", "प्राकृतिक परिवेश में")
                .replace("captured in", "के बीच")
                .replace("Could not generate a caption", "कैप्शन नहीं बन सका");
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        BitmapHolder.clear(); // ✅ Free memory when done
        super.onDestroy();
    }
}