package com.photoandvideoeditor.utils;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;

import com.google.android.gms.tasks.Task;
import com.google.android.play.core.review.ReviewInfo;
import com.google.android.play.core.review.ReviewManager;
import com.google.android.play.core.review.ReviewManagerFactory;
import com.photoandvideoeditor.video_maker.util.SessionManager;

public class ReviewDialog {
    public void launchReviewDialog(Context context) {
        ReviewManager manager = ReviewManagerFactory.create(context);
        Task<ReviewInfo> request = manager.requestReviewFlow();

        request.addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                Log.d("review_tag", "launchReviewDialog: success");

                // Get the ReviewInfo object
                ReviewInfo reviewInfo = task.getResult();
                Task<Void> flow = manager.launchReviewFlow((Activity) context, reviewInfo);
                flow.addOnCompleteListener(flowTask -> {
                    // Review dialog has been shown (or not shown if Play decides so)
                    Log.d("review_tag", "Review flow completed");
                    new SessionManager(context.getApplicationContext()).setBooleanData(SessionManager.prefAppRated, Boolean.valueOf(true));
                });
            } else {
                Log.d("review_tag", "launchReviewDialog: fail");

                // Fallback: open Play Store page
                openPlayStorePage(context);
            }
        });
    }

    public void openPlayStorePage(Context context) {
        final String appPackageName = context.getPackageName();
        try {
            context.startActivity(new Intent(Intent.ACTION_VIEW,
                    Uri.parse("market://details?id=" + appPackageName)));
        } catch (ActivityNotFoundException e) {
            context.startActivity(new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id=" + appPackageName)));
        }
    }
}