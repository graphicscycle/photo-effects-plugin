package com.photoandvideoeditor.support;

import android.app.Activity;
import android.content.Intent;

import com.photoandvideoeditor.activities.EditorActivity;

public class MyExceptionHandlerPix implements Thread.UncaughtExceptionHandler {
    private final Activity activity;

    public MyExceptionHandlerPix(Activity activity) {
        this.activity = activity;
    }

    @Override
    public void uncaughtException(Thread thread, Throwable throwable) {
        Intent intent = new Intent(activity, EditorActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        activity.startActivity(intent);
        activity.finish();
        System.exit(2);
    }
}
