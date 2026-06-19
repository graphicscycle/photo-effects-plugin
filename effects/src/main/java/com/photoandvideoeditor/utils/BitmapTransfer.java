package com.photoandvideoeditor.utils;

import android.graphics.Bitmap;

public class BitmapTransfer {
    public static Bitmap bitmap = null;

    public static void setBitmap(Bitmap b) {
        bitmap = b;
    }

    public static Bitmap getBitmap() {
        return bitmap;
    }
}
