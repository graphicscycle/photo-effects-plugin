package com.photoandvideoeditor;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.photoandvideoeditor.activities.EditorActivity;
import com.photoandvideoeditor.support.Constants;
import com.photoandvideoeditor.utils.BitmapTransfer;

/**
 * Public entry point for integrating photo effects into another app.
 *
 * Usage from your collage maker project:
 * <pre>
 * // settings.gradle.kts
 * include(":effects")
 * project(":effects").projectDir = file("../PhotoEditorApp/effects")
 *
 * // build.gradle.kts
 * implementation(project(":effects"))
 *
 * // Launch effects editor
 * EffectsPlugin.openEditor(context, imageUri);
 * </pre>
 */
public final class EffectsPlugin {

    public static final String EXTRA_IMAGE_URI = Constants.KEY_DATA_RESULT;
    public static final int REQUEST_CODE_EFFECTS = 9001;

    private EffectsPlugin() {
    }

    /**
     * Opens the full effects editor with an image from a URI.
     */
    public static void openEditor(@NonNull Context context, @NonNull Uri imageUri) {
        Intent intent = new Intent(context, EditorActivity.class);
        intent.putExtra(Constants.KEY_DATA_RESULT, imageUri.toString());
        if (!(context instanceof Activity)) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        }
        context.startActivity(intent);
    }

    /**
     * Opens the effects editor and returns the result to the calling activity.
     */
    public static void openEditorForResult(@NonNull Activity activity, @NonNull Uri imageUri) {
        Intent intent = new Intent(activity, EditorActivity.class);
        intent.putExtra(Constants.KEY_DATA_RESULT, imageUri.toString());
        activity.startActivityForResult(intent, REQUEST_CODE_EFFECTS);
    }

    /**
     * Opens the effects editor with an in-memory bitmap (uses temp transfer cache).
     */
    public static void openEditor(@NonNull Context context, @NonNull Bitmap bitmap) {
        BitmapTransfer.setBitmap(bitmap);
        Intent intent = new Intent(context, EditorActivity.class);
        intent.putExtra(Constants.KEY_IS_BITMAP_TRANSFER, true);
        if (!(context instanceof Activity)) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        }
        context.startActivity(intent);
    }

    /**
     * Opens the effects editor with a bitmap and returns the result.
     */
    public static void openEditorForResult(@NonNull Activity activity, @NonNull Bitmap bitmap) {
        BitmapTransfer.setBitmap(bitmap);
        Intent intent = new Intent(activity, EditorActivity.class);
        intent.putExtra(Constants.KEY_IS_BITMAP_TRANSFER, true);
        activity.startActivityForResult(intent, REQUEST_CODE_EFFECTS);
    }

    /**
     * Reads the edited bitmap URI from an activity result intent, if present.
     */
    @Nullable
    public static Uri getResultUri(@Nullable Intent data) {
        if (data == null) {
            return null;
        }
        String uriString = data.getStringExtra(Constants.KEY_DATA_RESULT);
        if (uriString == null) {
            return null;
        }
        return Uri.parse(uriString);
    }
}
