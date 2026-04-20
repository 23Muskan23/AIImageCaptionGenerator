package com.example.aigenerate;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.os.Handler;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class ProcessingActivity extends AppCompatActivity {

    ImageView aiRobot;
    TextView step1, step2, step3, iconStep1, iconStep2, iconStep3;
    Bitmap receivedBitmap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_processing);

        aiRobot   = findViewById(R.id.aiRobot);
        step1     = findViewById(R.id.step1);
        step2     = findViewById(R.id.step2);
        step3     = findViewById(R.id.step3);
        iconStep1 = findViewById(R.id.iconStep1);
        iconStep2 = findViewById(R.id.iconStep2);
        iconStep3 = findViewById(R.id.iconStep3);

        // Animate robot
        aiRobot.animate().scaleX(1.05f).scaleY(1.05f).setDuration(800)
                .withEndAction(() -> aiRobot.animate().scaleX(1f).scaleY(1f)
                        .setDuration(800)).start();

        // Receive bitmap
        receivedBitmap = BitmapHolder.get();

        if (receivedBitmap == null) {
            finish();
            return;
        }

        runProcessing();
    }

    private void runProcessing() {
        Handler handler = new Handler();

        // Step 1 tick at 1 second
        handler.postDelayed(() -> {
            iconStep1.setText("✔");
            iconStep1.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
        }, 1000);

        // Step 2 tick + run ML Kit at 2 seconds
        handler.postDelayed(() -> {
            iconStep2.setText("✔");
            iconStep2.setTextColor(getResources().getColor(android.R.color.holo_green_dark));

            // ✅ Run ML Kit image labeling
            CaptionHelper.generateCaption(receivedBitmap, new CaptionHelper.CaptionCallback() {

                @Override
                public void onCaptionReady(String caption, float confidence) {
                    // Step 3 tick
                    iconStep3.setText("✔");
                    iconStep3.setTextColor(
                            getResources().getColor(android.R.color.holo_green_dark));

                    // Navigate to ResultActivity after short delay
                    handler.postDelayed(() -> {
                        Intent intent = new Intent(ProcessingActivity.this, ResultActivity.class);
                        intent.putExtra("caption", caption);
                        intent.putExtra("confidence", confidence);
                        startActivity(intent);
                        finish();
                    }, 800);
                }

                @Override
                public void onError(String error) {
                    iconStep3.setText("✔");
                    iconStep3.setTextColor(
                            getResources().getColor(android.R.color.holo_green_dark));

                    handler.postDelayed(() -> {
                        Intent intent = new Intent(ProcessingActivity.this, ResultActivity.class);
                        intent.putExtra("image", receivedBitmap);
                        intent.putExtra("caption", "An image detected by AI.");
                        intent.putExtra("confidence", 0.75f);
                        startActivity(intent);
                        finish();
                    }, 800);
                }
            });

        }, 2000);
    }
}