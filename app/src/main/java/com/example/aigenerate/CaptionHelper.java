package com.example.aigenerate;

import android.graphics.Bitmap;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.label.ImageLabel;
import com.google.mlkit.vision.label.ImageLabeler;
import com.google.mlkit.vision.label.ImageLabeling;
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions;
import java.util.List;

public class CaptionHelper {

    public interface CaptionCallback {
        void onCaptionReady(String caption, float confidence);
        void onError(String error);
    }

    public static void generateCaption(Bitmap bitmap, CaptionCallback callback) {

        InputImage image = InputImage.fromBitmap(bitmap, 0);

        ImageLabelerOptions options = new ImageLabelerOptions.Builder()
                .setConfidenceThreshold(0.60f)
                .build();

        ImageLabeler labeler = ImageLabeling.getClient(options);

        labeler.process(image)
                .addOnSuccessListener(labels -> {
                    if (labels.isEmpty()) {
                        callback.onCaptionReady("An image with unrecognized content.", 0.5f);
                        return;
                    }

                    // Build a natural caption from detected labels
                    String caption = buildCaption(labels);
                    float topConfidence = labels.get(0).getConfidence();
                    callback.onCaptionReady(caption, topConfidence);
                })
                .addOnFailureListener(e -> {
                    callback.onError(e.getMessage());
                });
    }

    private static String buildCaption(List<ImageLabel> labels) {
        if (labels.size() == 1) {
            return "An image showing " + labels.get(0).getText().toLowerCase() + ".";
        }
        if (labels.size() == 2) {
            return "An image showing " +
                    labels.get(0).getText().toLowerCase() + " and " +
                    labels.get(1).getText().toLowerCase() + ".";
        }
        // 3+ labels
        return "An image showing " +
                labels.get(0).getText().toLowerCase() + ", " +
                labels.get(1).getText().toLowerCase() + ", and " +
                labels.get(2).getText().toLowerCase() + ".";
    }
}