package com.example.aigenerate;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.ImageDecoder;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class MainActivity extends AppCompatActivity {

    private static final int CAMERA_PERMISSION_CODE = 101;

    View bgHomeActive, bgHistoryActive, bgSettingsActive;
    LinearLayout mainHomeContent;

    // ✅ Modern way to get results (replaces onActivityResult)
    private ActivityResultLauncher<Intent> cameraLauncher;
    private ActivityResultLauncher<Intent> galleryLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // --- Views ---
        mainHomeContent    = findViewById(R.id.mainHomeContent);
        bgHomeActive       = findViewById(R.id.bg_home_active);
        bgHistoryActive    = findViewById(R.id.bg_history_active);
        bgSettingsActive   = findViewById(R.id.bg_settings_active);

        LinearLayout navHome     = findViewById(R.id.nav_home);
        LinearLayout navHistory  = findViewById(R.id.nav_history);
        LinearLayout navSettings = findViewById(R.id.nav_settings);
        ImageView btnMenu        = findViewById(R.id.btn_menu);
        ImageView btnNotification= findViewById(R.id.btn_notification);
        CardView cardTakePhoto   = findViewById(R.id.cardTakePhoto);
        CardView cardChoosePhoto = findViewById(R.id.cardChoosePhoto);
        CardView cardVoice       = findViewById(R.id.cardVoice);

        // ✅ Camera launcher — fires when camera returns a photo
        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Bitmap bitmap = (Bitmap) result.getData().getExtras().get("data");
                        if (bitmap != null) {
                            goToProcessing(bitmap);
                        }
                    }
                }
        );

        // ✅ Gallery launcher — fires when user picks a photo
        // ✅ Gallery launcher — fixed for emulator
        galleryLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Uri imageUri = result.getData().getData();
                        try {
                            Bitmap bitmap;
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                                ImageDecoder.Source source =
                                        ImageDecoder.createSource(getContentResolver(), imageUri);
                                bitmap = ImageDecoder.decodeBitmap(source,
                                        (decoder, info, src) -> {
                                            // Scale down to avoid memory issues
                                            decoder.setTargetSampleSize(2);
                                            decoder.setMutableRequired(true);
                                        });
                            } else {
                                bitmap = MediaStore.Images.Media.getBitmap(
                                        getContentResolver(), imageUri);
                                // Scale down manually
                                bitmap = Bitmap.createScaledBitmap(bitmap,
                                        bitmap.getWidth() / 2,
                                        bitmap.getHeight() / 2, true);
                            }
                            goToProcessing(bitmap);
                        } catch (Exception e) {
                            Toast.makeText(this, "Error: " + e.getMessage(),
                                    Toast.LENGTH_LONG).show();
                        }
                    }
                }
        );

        // --- Bottom Nav ---
        navHome.setOnClickListener(v -> {
            updateBottomNav(1);
            mainHomeContent.setVisibility(View.VISIBLE);
        });
        navHistory.setOnClickListener(v -> {
            updateBottomNav(2);
            Intent intent = new Intent(MainActivity.this, HistoryActivity.class);
            startActivity(intent);
        });
        navSettings.setOnClickListener(v -> {
            updateBottomNav(3);
            Intent intent = new Intent(MainActivity.this, SettingsActivity.class);
            startActivity(intent);
        });

        // --- Top Bar ---
        btnMenu.setOnClickListener(v -> {
            androidx.appcompat.widget.PopupMenu popup =
                    new androidx.appcompat.widget.PopupMenu(MainActivity.this, v);
            popup.getMenu().add("Audio Instructions");
            popup.getMenu().add("About AI Model (TFLite)");
            popup.getMenu().add("User Profile");
            popup.getMenu().add("Feedback");
            popup.setOnMenuItemClickListener(item -> {
                if ("About AI Model (TFLite)".equals(item.getTitle())) {
                    Toast.makeText(this, "Model: MobileNet (On-Device TFLite)",
                            Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(this, item.getTitle(), Toast.LENGTH_SHORT).show();
                }
                return true;
            });
            popup.show();
        });

        btnNotification.setOnClickListener(v -> {
            new androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("Recent Alerts")
                    .setMessage("• TFLite model loaded successfully.\n• Tip: Use voice for hands-free captioning.")
                    .setPositiveButton("OK", (d, w) -> d.dismiss())
                    .show();
        });

        // --- Action Buttons ---
        cardTakePhoto.setOnClickListener(v -> askCameraPermission());

        cardChoosePhoto.setOnClickListener(v -> {
            Intent galleryIntent = new Intent(Intent.ACTION_PICK,
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            galleryLauncher.launch(galleryIntent);
        });

        cardVoice.setOnClickListener(v ->
                Toast.makeText(this, "Voice Command Started...", Toast.LENGTH_SHORT).show());
    }

    // ✅ This is the key method — sends bitmap to ProcessingActivity
    // ✅ Store bitmap in memory, don't pass through Intent
    private void goToProcessing(Bitmap bitmap) {
        // Scale down to safe size before storing
        int maxSize = 800;
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();

        if (width > maxSize || height > maxSize) {
            float scale = Math.min((float) maxSize / width, (float) maxSize / height);
            width = (int)(width * scale);
            height = (int)(height * scale);
            bitmap = Bitmap.createScaledBitmap(bitmap, width, height, true);
        }

        // Convert to ARGB_8888 to ensure compatibility
        Bitmap safeBitmap = bitmap.copy(Bitmap.Config.ARGB_8888, true);

        // Store in global holder instead of Intent
        BitmapHolder.set(safeBitmap);

        Toast.makeText(this, "Image loaded! Processing...", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(MainActivity.this, ProcessingActivity.class);
        startActivity(intent);  // No bitmap in intent anymore
    }

    void updateBottomNav(int selected) {
        bgHomeActive.setVisibility(View.INVISIBLE);
        bgHistoryActive.setVisibility(View.INVISIBLE);
        bgSettingsActive.setVisibility(View.INVISIBLE);
        if (selected == 1) bgHomeActive.setVisibility(View.VISIBLE);
        else if (selected == 2) bgHistoryActive.setVisibility(View.VISIBLE);
        else if (selected == 3) bgSettingsActive.setVisibility(View.VISIBLE);
    }

    private void askCameraPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA}, CAMERA_PERMISSION_CODE);
        } else {
            openCamera();
        }
    }

    private void openCamera() {
        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        cameraLauncher.launch(cameraIntent);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CAMERA_PERMISSION_CODE) {
            if (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openCamera();
            } else {
                Toast.makeText(this, "Camera permission required!", Toast.LENGTH_SHORT).show();
            }
        }
    }
}