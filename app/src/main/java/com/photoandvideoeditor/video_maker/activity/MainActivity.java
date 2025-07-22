package com.photoandvideoeditor.video_maker.activity;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Display;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.view.WindowCompat;

import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.gson.JsonObject;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.MultiplePermissionsReport;
import com.karumi.dexter.PermissionToken;
import com.karumi.dexter.listener.PermissionRequest;
import com.karumi.dexter.listener.multi.MultiplePermissionsListener;
import com.photoandvideoeditor.BuildConfig;
import com.photoandvideoeditor.MyApplication;
import com.photoandvideoeditor.R;
import com.photoandvideoeditor.activities.BaseActivity;
import com.photoandvideoeditor.adapters.SliderAdapter;
import com.photoandvideoeditor.dialog.DetailsDialog;
import com.photoandvideoeditor.utils.Helper;
import com.photoandvideoeditor.video_maker.model.ModelAdmanger;
import com.photoandvideoeditor.video_maker.retrofit.APIClientData;
import com.photoandvideoeditor.video_maker.util.Ads_Preference;
import com.photoandvideoeditor.video_maker.util.Animatee;
import com.photoandvideoeditor.video_maker.util.KSUtil;
import com.smarteist.autoimageslider.SliderAnimations;
import com.smarteist.autoimageslider.SliderView;

import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends BaseActivity implements View.OnClickListener {

    String[] permissionsList = new String[]{Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.WRITE_EXTERNAL_STORAGE};
    ImageView linearStart;
    ImageView llAlbum;
    String link;
    String status;
    private FrameLayout adContainerView;
    //   ll_share_now,ll_rating_us;
    private AdView adView;
//    public static InterstitialAd interstitialAd;
    public static String[] storge_permissions = {
            Manifest.permission.CAMERA,
            Manifest.permission.WRITE_EXTERNAL_STORAGE,
            Manifest.permission.READ_EXTERNAL_STORAGE,
    };

    @RequiresApi(api = Build.VERSION_CODES.TIRAMISU)
    public static String[] storge_permissions_33 = {
            Manifest.permission.READ_MEDIA_IMAGES,
            Manifest.permission.READ_MEDIA_AUDIO,
            Manifest.permission.POST_NOTIFICATIONS,
    };

    public static boolean checkPermissions(Context context, String... permissions) {
        if (context != null && permissions != null) {
            for (String permission : permissions) {
                if (ActivityCompat.checkSelfPermission(context, permission) != PackageManager.PERMISSION_GRANTED) {
                    return false;
                }
            }
        }
        return true;
    }

    @SuppressLint("WrongViewCast")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        setEdgeToEdgeEnable(findViewById(R.id.layoutBody));

        SliderAdapter sliderAdapter = new SliderAdapter(this);
        sliderAdapter.addItem(R.drawable.video_slide_01);
        sliderAdapter.addItem(R.drawable.video_slide_02);
        sliderAdapter.addItem(R.drawable.video_slide_03);
        sliderAdapter.addItem(R.drawable.video_slide_04);

        SliderView sliderView = findViewById(R.id.imageSlider);
        sliderView.setSliderAdapter(sliderAdapter);
        sliderView.setSliderTransformAnimation(SliderAnimations.FADETRANSFORMATION);
        sliderView.setAutoCycleDirection(SliderView.AUTO_CYCLE_DIRECTION_BACK_AND_FORTH);
        sliderView.setScrollTimeInSec(3); //set scroll delay in seconds :
        sliderView.startAutoCycle();
        sliderView.getSliderPager().setOnTouchListener((v, event) -> true);

        adContainerView = findViewById(R.id.banner_container);
        if (!Helper.isPremium()) {
            adContainerView.setVisibility(View.VISIBLE);
//            loadAd();
            adContainerView.post(new Runnable() {
                @Override
                public void run() {
                    loadBanner();
                }
            });
        } else adContainerView.setVisibility(View.GONE);

        File f1 = new File(Environment.getExternalStorageDirectory(), MyApplication.appName);
        if (!f1.exists()) {
            f1.mkdirs();
        }

        SharedPreferences prefs = getSharedPreferences("MY_PREFS_NAME", MODE_PRIVATE);
        link = prefs.getString("link", "No name defined");

        getAdsid();
        init();
    }

    void init() {
        DisplayMetrics displaymetrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(displaymetrics);
        MyApplication.VIDEO_HEIGHT = displaymetrics.widthPixels;
        MyApplication.VIDEO_WIDTH = displaymetrics.widthPixels;


        linearStart = findViewById(R.id.linearStart);
        linearStart.setOnClickListener(this);

        llAlbum = findViewById(R.id.llAlbum);
        llAlbum.setOnClickListener(this);

    }

    @SuppressLint("NonConstantResourceId")
    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.linearStart:

                status = "photovideo";

//                if (!Helper.isPremium()) {
//                   showInterstitial();
//                } else {
                gotonext();
                // }

                break;

            case R.id.llAlbum:
                String[] arrPermissions;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    arrPermissions = storge_permissions_33;
                } else {
                    arrPermissions = storge_permissions;
                }
                if (!checkPermissions(this, arrPermissions)) {
                    ActivityCompat.requestPermissions(this, arrPermissions, 21);
                } else {
                    KSUtil.fromAlbum = true;
                    Intent i2 = new Intent(MainActivity.this, MyVideo.class);
                    startActivityForResult(i2, 0);
                    Animatee.animateSlideUp(MainActivity.this);
                }

                break;

            default:
                break;
        }
    }

    private void getAdsid() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("app", BuildConfig.APPLICATION_ID);
        jsonObject.addProperty("cat", "Latest");

        APIClientData.getInterface().getAdsid(jsonObject).enqueue(new Callback<ModelAdmanger>() {
            public void onFailure(@NotNull Call<ModelAdmanger> call, @NotNull Throwable th) {
                Log.e("modelll", "onResponse: " + "nooo");
            }

            public void onResponse(@NotNull Call<ModelAdmanger> call, @NotNull Response<ModelAdmanger> response) {
                ModelAdmanger modelCategoryResponse = response.body();


                SharedPreferences pref = getApplicationContext().getSharedPreferences("MyPref", MODE_PRIVATE);
                SharedPreferences.Editor editor = pref.edit();


                editor.putString("status", "1");  // status
//                editor.putString("google_banner", modelCategoryResponse.getMsg().get(0).getGoogleBannerAdId());  // google banner
                editor.putString("google_banner", getString(R.string.banner_id));  // google banner
                editor.putString("google_interstitial", getString(R.string.interstitial));  // google interstitial

                editor.apply();

            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK && requestCode == ImagePickerActivity.PICKER_REQUEST_CODE) {
            KSUtil.videoPathList.clear();
            KSUtil.videoPathList = data.getExtras().getStringArrayList(ImagePickerActivity.KEY_DATA_RESULT);
            if (KSUtil.videoPathList != null && !KSUtil.videoPathList.isEmpty()) {
                StringBuilder sb = new StringBuilder("");
                for (int i = 0; i < KSUtil.videoPathList.size(); i++) {
                    sb.append("Image Path" + (i + 1) + ":" + KSUtil.videoPathList.get(i));
                    sb.append("\n");

                }
                Log.e("Image", sb.toString());

                Intent i2 = new Intent(MainActivity.this, SwapImageActivity.class);
                startActivityForResult(i2, 0);

            }
        }
    }

    private void loadBanner() {
        adView = new AdView(this);
        Log.e("klklkk", "loadBanner: " + this.getString(R.string.banner_id));
//        adView.setAdUnitId(new Ads_Preference(this).get_admob_banner_id());
        adView.setAdUnitId(this.getString(R.string.banner_id));
        adContainerView.removeAllViews();
        adContainerView.addView(adView);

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

        float adWidthPixels = adContainerView.getWidth();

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
//                "ca-app-pub-3940256099942544/9214589741",
                getString(R.string.interstitial),
                adRequest,
                new InterstitialAdLoadCallback() {
                    @Override
                    public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {
                        // The mInterstitialAd reference will be null until
                        // an ad is loaded.
//                        MainActivity.this.interstitialAd = interstitialAd;

                        interstitialAd.setFullScreenContentCallback(
                                new FullScreenContentCallback() {
                                    @Override
                                    public void onAdDismissedFullScreenContent() {
                                        // Called when fullscreen content is dismissed.
                                        // Make sure to set your reference to null so you don't
                                        // show it a second time.

                                        gotonext();

                                        Log.d("TAG", "The ad was dismissed.");
                                    }

                                    @Override
                                    public void onAdFailedToShowFullScreenContent(AdError adError) {
                                        // Called when fullscreen content failed to show.
                                        // Make sure to set your reference to null so you don't
                                        // show it a second time.
//                                        MainActivity.this.interstitialAd = null;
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

//                        interstitialAd = null;

                        String error =
                                String.format(
                                        "domain: %s, code: %d, message: %s",
                                        loadAdError.getDomain(), loadAdError.getCode(), loadAdError.getMessage());

                    }
                });
    }

    private void gotonext() {
        String[] arrPermissions;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arrPermissions = storge_permissions_33;
        } else {
            arrPermissions = storge_permissions;
        }
        Dexter.withContext(MainActivity.this).withPermissions(arrPermissions).withListener(new MultiplePermissionsListener() {
            public void onPermissionsChecked(MultiplePermissionsReport multiplePermissionsReport) {
                if (multiplePermissionsReport.areAllPermissionsGranted()) {
                    KSUtil.fromAlbum = false;
                    Intent mIntent = new Intent(MainActivity.this, ImagePickerActivity.class);
                    mIntent.putExtra(ImagePickerActivity.KEY_LIMIT_MAX_IMAGE, 30);
                    mIntent.putExtra(ImagePickerActivity.KEY_LIMIT_MIN_IMAGE, 4);
                    startActivityForResult(mIntent, ImagePickerActivity.PICKER_REQUEST_CODE);
                }
                if (multiplePermissionsReport.isAnyPermissionPermanentlyDenied()) {
                    DetailsDialog.showDetailsDialog(MainActivity.this);
                }
            }

            public void onPermissionRationaleShouldBeShown(List<PermissionRequest> list, PermissionToken permissionToken) {
                permissionToken.continuePermissionRequest();
            }
        }).withErrorListener(dexterError -> Toast.makeText(MainActivity.this, "Error occurred! ", Toast.LENGTH_SHORT).show()).onSameThread().check();
    }

    @Override
    public void onResume() {
        super.onResume();

        if (!Helper.isPremium()) {
//            loadAd();
        }
    }

}

