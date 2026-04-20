package com.example.aigenerate;

import android.graphics.Bitmap;

// Global in-memory storage for bitmap — avoids parcel size limit
public class BitmapHolder {
    private static Bitmap bitmap;

    public static void set(Bitmap bmp) {
        bitmap = bmp;
    }

    public static Bitmap get() {
        return bitmap;
    }

    public static void clear() {
        bitmap = null;
    }
}