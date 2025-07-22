package com.photoandvideoeditor.video_maker.activity;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.media.MediaScannerConnection;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Display;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;

import com.airbnb.lottie.LottieAnimationView;
import com.arthenica.ffmpegkit.*;
import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.photoandvideoeditor.MyApplication;
import com.photoandvideoeditor.R;
import com.photoandvideoeditor.activities.BaseActivity;
import com.photoandvideoeditor.utils.Helper;
import com.photoandvideoeditor.video_maker.theme.util.FileUtils;
import com.photoandvideoeditor.video_maker.theme.util.Utils;
import com.photoandvideoeditor.video_maker.util.Ads_Preference;
import com.photoandvideoeditor.video_maker.util.KSUtil;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;

public class VideoMakerActivity extends BaseActivity {
    TextView perTV;
    FrameLayout banner_container;

    private MyApplication application;
    private OnBackPressedCallback callback;
    private int imageProcessing = 0;
    LottieAnimationView animationView1;
    private AdView adView;
    private InterstitialAd interstitialAd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_video_maker);
        setEdgeToEdgeEnable(findViewById(R.id.video_maker_root));

        banner_container = findViewById(R.id.banner_container);
        if (!Helper.isPremium()) {
            loadAd();
//            banner_container.setVisibility(View.VISIBLE);
//            loadBanner();
//            banner_container.post(new Runnable() {
//                @Override
//                public void run() {
//                    loadBanner();
//                }
//            });
        } else banner_container.setVisibility(View.GONE);


        perTV = findViewById(R.id.perTV);
        application = MyApplication.getInstance();

        callback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                onBackPressedHandler();
            }
        };

        callback.setEnabled(false);

        if (!MyApplication.isImageProcessDone) {

            float totalSize = application.selectedImages.size() * 30;

            final Handler handler = new Handler(Looper.getMainLooper());
            final Runnable checkCondition = new Runnable() {
                @SuppressLint("SetTextI18n")
                @Override
                public void run() {
                    if (MyApplication.isImageProcessDone) {
                        Log.d("process_tag", "showInterstitial: Yes:" + application.videoImages.size());
                        handler.removeCallbacksAndMessages(null);
                        new ProcessVideo().executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);

                        Log.d("process_tag", "showInterstitial: Yes:2:" + application.videoImages.size());

                    } else {
                        imageProcessing = (int) (application.videoImages.size() * 100 / totalSize);
                        perTV.setText((int)(imageProcessing / 2) + " %");
                        Log.d("progress_tag", "showInterstitial: size:" + imageProcessing);
                        // Check again after delay (non-blocking)
                        handler.postDelayed(this, 700); // 100ms delay
                    }
                }
            };
            handler.postDelayed(checkCondition, 700); // 100ms delay

        } else {
            new ProcessVideo().executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
        }

    }

    @Override
    protected void onResume() {
        super.onResume();
        callback.setEnabled(true);
    }

    public class ProcessVideo extends AsyncTask<Integer, Integer, String> {
        File imgDir;
        String cmd;

        @Override
        protected void onPreExecute() {
//dosomething
        }


        protected String doInBackground(Integer... params) {

            new File(FileUtils.TEMP_DIRECTORY, "video.txt").delete();
            if (!VideoThemeActivity.logFile.exists()) {
                try {
                    VideoThemeActivity.logFile.createNewFile();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            imgDir = FileUtils.getImageDirectory(VideoThemeActivity.application.selectedTheme
                    .toString());
            Calendar c = Calendar.getInstance();

            SimpleDateFormat df = new SimpleDateFormat("dd_MM_yyyy_HH_mm_ss");
            String formattedDate = df.format(c.getTime());

            VideoThemeActivity.outputPath = VideoThemeActivity.folderPath;
            File file = new File(VideoThemeActivity.outputPath);
            if (!file.exists())
                file.mkdirs();
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                Log.e("111", "doInBackground: " + "q1");
                VideoThemeActivity.outputPath = FileUtils.filepath1
                        + "/" + MyApplication.appName
                        + "/" + "video_" + formattedDate + ".mp4";

            } else {
                Log.e("111", "doInBackground: " + "q2");
                VideoThemeActivity.outputPath = Environment.getExternalStorageDirectory().getPath()
                        + "/" + MyApplication.appName
                        + "/" + "video_" + formattedDate + ".mp4";
            }

            int finalwidth = MyApplication.VIDEO_WIDTH;
            VideoThemeActivity.duration1 = Float.parseFloat(""
                    + String.valueOf(VideoThemeActivity.total)
                    .replace(" Seconds", "")) * 1000;

            //without frame
            if (Utils.framePostion > -1) {
                File file11 = new File(FileUtils.frameFile.getAbsolutePath());
                Log.d("111", "doInBackground: " + "cmd: if");

                if (file11.exists()) {
                    Log.d("111", "doInBackground: " + "cmd: if if");

                    cmd = "-y&-r&22.0/" + VideoThemeActivity.application.getSecond() + "&-i&" +
                            imgDir.getAbsolutePath() + "/img%5d.jpg" + "&-i&" +
                            FileUtils.frameFile.getAbsolutePath() + "&-ss&" + 0 +
                            "&-stream_loop -1 -i " + VideoThemeActivity.application.getMusicData().trackdata +
                            "&-filter_complex&[1]scale=" + finalwidth +
                            ":-1[b];[0:v][b]overlay&-vcodec&libx264&-acodec&aac&-r&30&-t&" +
                            VideoThemeActivity.total + "&-strict&experimental&-preset&ultrafast&" +
                            VideoThemeActivity.outputPath + "";

                } else {
                    Log.d("111", "doInBackground: " + "cmd: if else");

                    cmd = "-y&-r&" + 22.0 / VideoThemeActivity.application.getSecond() +
                            "&-i&" + imgDir.getAbsolutePath() + "/img%5d.jpg&-ss&" + 0 +
                            "&-stream_loop -1 -i " + VideoThemeActivity.application.getMusicData().trackdata +
                            "&-map&0:0&-map&1:0&-vcodec&libx264&-acodec&aac&-r&30&-t&" + VideoThemeActivity.total +
                            "&-strict&experimental&-preset&ultrafast&" + VideoThemeActivity.outputPath + "";
                }
                Log.e("withframe", String.valueOf(Utils.framePostion));


            } else {
                //without frame
                Log.v("withoutframe", "withoutframe");
                Log.d("111", "doInBackground: " + "cmd: else");

                cmd = "-y&-r&" + 22.0 / VideoThemeActivity.application.getSecond()
                        + "&-i&" + imgDir.getAbsolutePath()
                        + "/img%5d.jpg&-ss&" +  //" -stream_loop -1 -i "
                        0 +
//                        "-i&" +
                        "&-stream_loop -1 -i " + VideoThemeActivity.application.getMusicData().trackdata +
                        "&-map&0:0&-map&1:0" +
                        "&-vcodec&libx264" +
                        "&-acodec&aac&-r&30&-t&" + VideoThemeActivity.total +
                        "&-strict&experimental&-preset&ultrafast&" + VideoThemeActivity.outputPath + "";
            }

            /*if (Utils.framePostion > -1) {
                File file11 = new File(FileUtils.frameFile.getAbsolutePath());
                if (file11.exists()) {

                    cmd = "-y&-r&22.0/" + VideoThemeActivity.application.getSecond() + "&-i&" + imgDir.getAbsolutePath() + "/img%5d.jpg" + "&-i&"
                            + FileUtils.frameFile.getAbsolutePath() + "&-ss&" + 0
                            + "&-i&" + VideoThemeActivity.application.getMusicData().trackdata + "&-filter_complex&[1]scale="
                            + finalwidth +
                            ":-1[b];[0:v][b]overlay&-vcodec&libx264&-acodec&aac&-r&30&-t&" +
                            VideoThemeActivity.total + "&-strict&experimental&-preset&ultrafast&" +
                            VideoThemeActivity.outputPath + "";

                } else {
                    cmd = "-y&-r&" + 22.0 / VideoThemeActivity.application.getSecond() + "&-i&" + imgDir.getAbsolutePath()
                            + "/img%5d.jpg&-ss&" +
                            0 + "&-i&" + VideoThemeActivity.application.getMusicData().trackdata +
                            "&-map&0:0&-map&1:0&-vcodec&libx264&-acodec&aac&-r&30&-t&" + VideoThemeActivity.total +
                            "&-strict&experimental&-preset&ultrafast&" + VideoThemeActivity.outputPath + "";
                }
                Log.e("withframe", String.valueOf(Utils.framePostion));


            } else {
                //without frame
                Log.v("withoutframe", "withoutframe");
                cmd = "-y&-r&" + 22.0 / VideoThemeActivity.application.getSecond() + "&-i&" + imgDir.getAbsolutePath()
                        + "/img%5d.jpg&-ss&" +

                        0 + "&-i&" + VideoThemeActivity.application.getMusicData().trackdata +
                        "&-map&0:0&-map&1:0&-vcodec&libx264&-acodec&aac&-r&30&-t&" + VideoThemeActivity.total +
                        "&-strict&experimental&-preset&ultrafast&" + VideoThemeActivity.outputPath + "";
            }*/
            String[] command = cmd.split("&");
            if (command.length != 0) {
                execFFmpegBinary(command);
            } else {
                Toast.makeText(getApplicationContext(), "Command Empty", Toast.LENGTH_LONG).show();
            }
            return VideoThemeActivity.outputPath;

        }


        @Override
        protected void onPostExecute(String result) {
//dosomething
//            perTV.setText("100 %");
        }

        @Override
        protected void onProgressUpdate(final Integer... values) {
//dosomething
        }

    }

    private void fileCopy() throws IOException {

        Log.e("video_output", "onPostExecute: " + VideoThemeActivity.outputPath);

        Calendar c = Calendar.getInstance();
        SimpleDateFormat df = new SimpleDateFormat("dd_MM_yyyy_HH_mm_ss");
        String formattedDate = df.format(c.getTime());
        String videoFormate = MyApplication.appName + "_" + formattedDate + ".mp4";

        File copyVideo = new File(VideoThemeActivity.outputPath);

        String movePath = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES).getAbsolutePath() + "/" + MyApplication.appName + "/" + videoFormate;

        Log.e("vvvv", "movePath: " + movePath);


        File destination = new File(movePath);
        Log.e("vvvv", "11");

        if (!destination.getParentFile().exists()) {
            destination.getParentFile().mkdirs();
            Log.e("vvvv", "22 " + destination.getAbsolutePath());
        }
        if (!destination.exists()) {
            destination.createNewFile();
            Log.e("vvvv", "23");

        }

        Log.e("vvvv", "33");
        try {
            FileUtils.copyFile(copyVideo, destination);
            Log.e("vvvv", "44 ");

        } catch (IOException e) {
            e.printStackTrace();
            Log.e("vvvv", "55 " + e.getMessage());

        }

    }

    @SuppressLint("SetTextI18n")
    void execFFmpegBinary(final String[] command) {
        FFmpegKitConfig.enableLogCallback(log -> Log.e("FFmpegKitConfig", log.getMessage()));

        FFmpegKitConfig.enableStatisticsCallback(statistics -> {
            float progress = ((float) statistics.getTime() / ((KSUtil.videoPathList.size() - 1) * VideoThemeActivity.seconds)) * 100;

            if (statistics.getTime() < 1000 || progress == 100) {
                if (imageProcessing == 0) {
                    perTV.setText("" + 0 + " %");
                    Log.d("progress_tag", "percentage if:1:" + perTV.getText().toString());
                } else {
                    perTV.setText("" + 50 + " %");
                    Log.d("progress_tag", "percentage if:0:" + perTV.getText().toString());
                }
                Log.d("progress_tag", "percentage if:" + perTV.getText().toString());

            } else {
                int pg;
                if (imageProcessing == 0) {
                    pg = (int) (progress / 1000);
                    Log.d("progress_tag", "percentage else:1:" + perTV.getText().toString());
                } else {
                    pg = ((int) (progress / 2000)) + 50;
                    Log.d("progress_tag", "percentage else:0:" + perTV.getText().toString());
                }
                perTV.setText(pg + " %");
                Log.d("progress_tag", "percentage else:" + perTV.getText().toString());

                Log.d("progress_tag", "percentage " + perTV.getText().toString());
            }
        });

        // Convert String[] command array to a single String command
        String commandString = TextUtils.join(" ", command);

        FFmpegSession executionId = FFmpegKit.executeAsync(
                commandString, session -> {
                    final ReturnCode returnCode = session.getReturnCode();

                    if (ReturnCode.isSuccess(returnCode)) {
                        perTV.setText("100 %");//final progress

                        removeFrameImage(VideoThemeActivity.folderPath);
                        removeFrameImage(VideoThemeActivity.folderPath + "/temp");
                        removeFrameImage(VideoThemeActivity.folderPath + "/edittmpzoom");
                        FileUtils.deleteFile(VideoThemeActivity.tempFile);
                        removemusic(VideoThemeActivity.folderPath + "/music/");

                        File f = new File(VideoThemeActivity.outputPath);
                        MediaScannerConnection.scanFile(getApplicationContext(),
                                new String[]{f.getAbsolutePath()},
                                new String[]{"mp4"}, null);

                        try {
                            fileCopy();
                        } catch (IOException e) {
                            e.printStackTrace();
                        }

                        VideoThemeActivity.handler.postDelayed(runnable, 1000);
                    } else if (ReturnCode.isCancel(returnCode)) {
                        Log.e("TAG", "Async command execution cancelled by user.");
                    } else {
                        Log.e("TAG", String.format("Async command execution failed with returnCode=%s.", returnCode));
                    }
                });

        Log.e("TAG", "execFFmpegMergeVideo executionId-" + executionId);


    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }

    Runnable runnable = new Runnable() {

        @Override
        public void run() {
            if(interstitialAd == null) {
                VideoThemeActivity.handler.removeCallbacks(runnable);

                Intent in = new Intent(VideoMakerActivity.this,
                        SaveVideoFileActivity.class);
                in.putExtra("videourl", VideoThemeActivity.outputPath);
                in.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(in);
            } else {
                interstitialAd.show(VideoMakerActivity.this);
            }
        }
    };


    void removeFrameImage(String path) {
        File appimages = new File(path);
        if (appimages.exists()) {
            File[] files = appimages.listFiles();
            if (files != null) {
                for (File f : files) {
                    if ((f.getName().endsWith(".jpg") || f.getName().endsWith(
                            ".png"))) f.delete();
                }
            }
        }
    }

    void removemusic(String path) {
        File appimages = new File(path);
        if (appimages.exists()) {
            File[] files = appimages.listFiles();
            if (files != null) {
                for (File f : files) {
                    if ((f.getName().endsWith(".mp3"))) f.delete();
                }
            }
        }
    }

    boolean back = false;

    public void onBackPressedHandler() {
        if (back) {
            finish();
        }
    }

    private void loadBanner() {

        adView = new AdView(this);
        adView.setAdUnitId(this.getString(R.string.banner_id));
//        adView.setAdUnitId(new Ads_Preference(this).get_admob_banner_id());
        banner_container.removeAllViews();
        banner_container.addView(adView);

        AdSize adSize = getAdSize();
        adView.setAdSize(adSize);

        AdRequest adRequest = new AdRequest.Builder().build();

        // Start loading the ad in the background.
        adView.loadAd(adRequest);

    }

    public void loadAd() {
        AdRequest adRequest = new AdRequest.Builder().build();
        Log.e("hhhhhh", "loadAd: " + getString(R.string.interstitial));
        InterstitialAd.load(
                this,
                getString(R.string.interstitial),
                adRequest,
                new InterstitialAdLoadCallback() {
                    @Override
                    public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {
                        // The mInterstitialAd reference will be null until
                        // an ad is loaded.
                        VideoMakerActivity.this.interstitialAd = interstitialAd;
                        interstitialAd.setFullScreenContentCallback(
                                new FullScreenContentCallback() {
                                    @Override
                                    public void onAdDismissedFullScreenContent() {
                                        // Called when fullscreen content is dismissed.
                                        // Make sure to set your reference to null so you don't
                                        // show it a second time.
                                        VideoMakerActivity.this.interstitialAd = null;
                                        VideoThemeActivity.handler.postDelayed(runnable, 10);

                                        Log.d("TAG", "The ad was dismissed.");
                                    }

                                    @Override
                                    public void onAdFailedToShowFullScreenContent(AdError adError) {
                                        // Called when fullscreen content failed to show.
                                        // Make sure to set your reference to null so you don't
                                        // show it a second time.
                                        VideoMakerActivity.this.interstitialAd = null;
                                        Log.d("TAG", "The ad failed to show.");
                                    }

                                    @Override
                                    public void onAdShowedFullScreenContent() {
                                        // Called when fullscreen content is shown.
                                        Log.d("TAG", "The ad was shown.");
                                    }
                                });
                    }

                    @Override
                    public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                        // Handle the error

                        interstitialAd = null;

//                        String error =
//                                String.format(
//                                        "domain: %s, code: %d, message: %s",
//                                        loadAdError.getDomain(), loadAdError.getCode(), loadAdError.getMessage());

                    }
                });
    }

    private AdSize getAdSize() {
        // Determine the screen width (less decorations) to use for the ad width.
        Display display = getWindowManager().getDefaultDisplay();
        DisplayMetrics outMetrics = new DisplayMetrics();
        display.getMetrics(outMetrics);

        float density = outMetrics.density;

        float adWidthPixels = banner_container.getWidth();

        if (adWidthPixels == 0) {
            adWidthPixels = outMetrics.widthPixels;
        }

        int adWidth = (int) (adWidthPixels / density);
        return AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(this, adWidth);
    }

}
