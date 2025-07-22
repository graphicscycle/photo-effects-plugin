package com.photoandvideoeditor.video_maker.activity;


import static com.photoandvideoeditor.utils.AppUtilsKt.isLowEndDevice;
import static com.photoandvideoeditor.video_maker.util.MyAppUtils.setToast;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Display;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.Toast;
import android.widget.VideoView;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.content.FileProvider;
import androidx.core.view.WindowCompat;

import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
//import com.hosseiniseyro.apprating.listener.RatingDialogListener;
import com.photoandvideoeditor.BuildConfig;
import com.photoandvideoeditor.R;
import com.photoandvideoeditor.activities.BaseActivity;
import com.photoandvideoeditor.activities.HomeActivity;
import com.photoandvideoeditor.utils.Helper;
import com.photoandvideoeditor.utils.ReviewDialog;
import com.photoandvideoeditor.video_maker.util.Ads_Preference;
import com.photoandvideoeditor.video_maker.util.SessionManager;

import java.io.File;

public class SaveVideoFileActivity extends BaseActivity {
    ImageView whatsapp;
    ImageView facebook;
    ImageView insta;
    ImageView more;
    ImageView playPuase;
    RelativeLayout rlPlaypause;
    ImageView back;
    SessionManager nvSessionManager;
    VideoView videoView;
    Boolean stopFlag = false;
    private String videoUrl = "";
    Activity context;

    FrameLayout banner_container;
    private AdView adView;
    private InterstitialAd interstitialAd;
    private Boolean backToHome = false;
    private Boolean fromMyStudio = false;


    @SuppressLint({"ClickableViewAccessibility"})
    @Override
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.activity_saved);
        setEdgeToEdgeEnable(findViewById(R.id.save_root));

        banner_container = findViewById(R.id.banner_container);
        if (!Helper.isPremium()) {
            banner_container.setVisibility(View.VISIBLE);
//            loadAd();
//            loadBanner();
            banner_container.post(new Runnable() {
                @Override
                public void run() {
                    loadBanner();
                }
            });
        } else banner_container.setVisibility(View.GONE);

        back = findViewById(R.id.back);
        videoView = findViewById(R.id.videoview);
        playPuase = findViewById(R.id.play_pause);
        rlPlaypause = findViewById(R.id.playing_status);
        whatsapp = findViewById(R.id.whatsapp);
        facebook = findViewById(R.id.facebook);
        insta = findViewById(R.id.insta);
        more = findViewById(R.id.more);
        context = this;

        nvSessionManager = new SessionManager(this);

        Intent intent1 = getIntent();
        if (intent1.getExtras() != null) {
            videoUrl = intent1.getStringExtra("videourl");
            fromMyStudio = intent1.getBooleanExtra("studio", false);
            Log.e("hhhh", "onCreate: " + videoUrl);
        }


        back.setOnClickListener(view -> {
            backToHome = true;
            gotoNext();
        });

        CardView backHome = findViewById(R.id.home);

        if (!nvSessionManager.getBooleanData(SessionManager.prefAppRated)) {
            new ReviewDialog().launchReviewDialog(this);
        }
        backHome.setOnClickListener(view -> {
            showInterstitial();
        });

        initVideo();

        whatsapp.setOnClickListener(view -> {

            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("video/*");
            Uri uriForFile = FileProvider.getUriForFile(getApplicationContext(), BuildConfig.APPLICATION_ID + ".provider", new File(videoUrl));

            intent.setAction(Intent.ACTION_SEND);
            intent.setPackage("com.whatsapp");
            intent.putExtra(Intent.EXTRA_TEXT, context.getString(R.string.share) + context.getPackageName());
            intent.putExtra(Intent.EXTRA_STREAM, uriForFile);
            intent.setType("video/*");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            try {
                context.startActivity(intent);
            } catch (Exception e) {
                setToast(context, "Whtasapp not installed.");
            }


        });

        facebook.setOnClickListener(view -> {
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("video/*");
            Uri uriForFile = FileProvider.getUriForFile(getApplicationContext(), BuildConfig.APPLICATION_ID + ".provider", new File(videoUrl));
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            intent.putExtra(Intent.EXTRA_STREAM, uriForFile);
            String stringBuilder2 = getString(R.string.share) + getPackageName();
            intent.putExtra(Intent.EXTRA_TEXT, stringBuilder2);
            intent.setPackage("com.facebook.katana");
            try {
                startActivity(Intent.createChooser(intent, "Share Video..."));

            } catch (ActivityNotFoundException unused) {
                Toast.makeText(SaveVideoFileActivity.this, R.string.install_fb, Toast.LENGTH_LONG).show();
            }
        });

        this.insta.setOnClickListener(view -> {
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("video/*");
            Uri uriForFile = FileProvider.getUriForFile(getApplicationContext(), BuildConfig.APPLICATION_ID + ".provider", new File(videoUrl));
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            intent.putExtra(Intent.EXTRA_STREAM, uriForFile);
            String stringBuilder2 = getString(R.string.share) +
                    getPackageName();
            intent.putExtra(Intent.EXTRA_TEXT, stringBuilder2);
            intent.setPackage("com.instagram.android");
            try {
                startActivity(Intent.createChooser(intent, "Share Video..."));


            } catch (ActivityNotFoundException unused) {
                Toast.makeText(SaveVideoFileActivity.this, "Please Install Instagram", Toast.LENGTH_LONG).show();
            }
        });

        this.more.setOnClickListener(view -> {

            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("video/*");
            Log.e("vvvvv", "onCreate: " + videoUrl);
            Uri uriForFile = FileProvider.getUriForFile(getApplicationContext(), BuildConfig.APPLICATION_ID + ".provider", new File(videoUrl));
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            intent.putExtra(Intent.EXTRA_STREAM, uriForFile);
            intent.putExtra(Intent.EXTRA_TEXT, getString(R.string.share) + getPackageName());
            startActivity(Intent.createChooser(intent, "Share Your Video!"));


        });
    }

    @SuppressLint("ClickableViewAccessibility")
    private void initVideo() {

        if (getIntent() != null) {

            try {
                this.videoView.setVideoURI(Uri.parse(videoUrl));
                this.rlPlaypause.setVisibility(View.GONE);
                this.videoView.requestFocus();
                this.videoView.start();
            } catch (Exception e) {
                e.printStackTrace();

            }
        }
        this.videoView.setOnCompletionListener(mediaPlayer -> videoView.start());
        this.videoView.setOnTouchListener((view, motionEvent) -> {
            if (videoView.isPlaying()) {
                videoView.pause();
                rlPlaypause.setVisibility(View.VISIBLE);
                playPuase.setImageResource(R.drawable.ic_play_new);
                return false;
            }
            playPuase.setImageResource(R.drawable.ic_pause_new);
            videoView.start();
            new Handler(Looper.getMainLooper()).postDelayed(() -> rlPlaypause.setVisibility(View.GONE), 2000);
            return false;
        });
    }


    @Override
    public void onPause() {
        super.onPause();
        this.videoView.pause();
    }

    @Override
    public void onResume() {
        super.onResume();

//        if (!Helper.isPremium()){
//            loadAd();
//        }
        this.rlPlaypause.setVisibility(View.GONE);
        if (!stopFlag) {
            this.videoView.start();
        }
    }

    @Override
    public void onBackPressed() {
//        super.onBackPressed();
        backToHome = true;
        gotoNext();
    }

    private void backPressed() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {

            }
        });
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

    public void loadAd() {
        AdRequest adRequest = new AdRequest.Builder().build();
        Log.e("hhhhhh", "loadAd: " + getString(R.string.interstitial));
        InterstitialAd.load(
                this,
                getString(R.string.interstitial),
//                new Ads_Preference(this).get_admob_interstitial_id(),
                adRequest,
                new InterstitialAdLoadCallback() {
                    @Override
                    public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {
                        // The mInterstitialAd reference will be null until
                        // an ad is loaded.
                        SaveVideoFileActivity.this.interstitialAd = interstitialAd;

                        interstitialAd.setFullScreenContentCallback(
                                new FullScreenContentCallback() {
                                    @Override
                                    public void onAdDismissedFullScreenContent() {
                                        // Called when fullscreen content is dismissed.
                                        // Make sure to set your reference to null so you don't
                                        // show it a second time.
                                        SaveVideoFileActivity.this.interstitialAd = null;
                                        gotoNext();

                                        Log.d("TAG", "The ad was dismissed.");
                                    }

                                    @Override
                                    public void onAdFailedToShowFullScreenContent(AdError adError) {
                                        // Called when fullscreen content failed to show.
                                        // Make sure to set your reference to null so you don't
                                        // show it a second time.
                                        SaveVideoFileActivity.this.interstitialAd = null;
                                        gotoNext();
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
                        gotoNext();

                        String error =
                                String.format(
                                        "domain: %s, code: %d, message: %s",
                                        loadAdError.getDomain(), loadAdError.getCode(), loadAdError.getMessage());

                    }
                });
    }

    private void gotoNext() {
        if (backToHome) {
            if (fromMyStudio) {
                finish();
            } else {
                Intent intent = new Intent(SaveVideoFileActivity.this, HomeActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
            }
        }
    }

    private void showInterstitial() {
        SharedPreferences prefs = getSharedPreferences("click_counter", MODE_PRIVATE);
        int cc_count = prefs.getInt("count", 0);

        cc_count = cc_count + 1;
        int ads_click = Integer.parseInt(new Ads_Preference(this).getADMOB_ADS_CLICK_COUNT());

        SharedPreferences.Editor editor11 = getSharedPreferences("click_counter", MODE_PRIVATE).edit();
        editor11.putInt("count", cc_count);
        editor11.apply();
        backToHome = true;
        if (ads_click <= cc_count) {

            editor11.putInt("count", 0);
            editor11.apply();
            if (interstitialAd != null) {
                this.videoView.pause();
                stopFlag = true;
                interstitialAd.show(this);
            } else {
                gotoNext();
            }
        } else {
            gotoNext();
        }
    }
}
