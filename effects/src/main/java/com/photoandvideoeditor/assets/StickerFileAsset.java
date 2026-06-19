package com.photoandvideoeditor.assets;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import java.io.IOException;
import java.io.InputStream;

public class StickerFileAsset {

    public static Bitmap loadBitmapFromAssets(Context context, String assetPath) {
        try (InputStream inputStream = context.getAssets().open(assetPath)) {
            return BitmapFactory.decodeStream(inputStream);
        } catch (IOException e) {
            return null;
        }
    }
}
