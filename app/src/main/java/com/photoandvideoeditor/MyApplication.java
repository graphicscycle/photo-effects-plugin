package com.photoandvideoeditor;

import android.annotation.SuppressLint;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Build;
import android.os.StrictMode;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.util.Log;

import androidx.annotation.NonNull;

import com.google.android.exoplayer2.database.ExoDatabaseProvider;
import com.google.android.exoplayer2.upstream.cache.LeastRecentlyUsedCacheEvictor;
import com.google.android.exoplayer2.upstream.cache.SimpleCache;
import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.android.gms.tasks.Task;
import com.google.firebase.FirebaseApp;
import com.google.firebase.remoteconfig.FirebaseRemoteConfig;
import com.photoandvideoeditor.video_maker.activity.SaveVideoFileActivity;
import com.photoandvideoeditor.video_maker.model.ImageData;
import com.photoandvideoeditor.video_maker.model.MusicData;
import com.photoandvideoeditor.video_maker.theme.mask.AllTheme;
import com.photoandvideoeditor.video_maker.theme.util.EPreferences;
import com.photoandvideoeditor.video_maker.theme.util.FileUtils;
import com.photoandvideoeditor.video_maker.theme.util.PermissionModelUtil;
import com.photoandvideoeditor.video_maker.util.Ads_Preference;
import com.photoandvideoeditor.video_maker.util.Util_StringShared;
import com.photoandvideoeditor.video_maker.util.UtilsShareddata;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;

public class MyApplication extends Application {
    private static MyApplication queShot;
    public static int VIDEO_HEIGHT;
    public static int VIDEO_WIDTH;
    public static boolean isBreak = false;
    public static boolean isImageProcessDone = false;
    HashMap<String, ArrayList<ImageData>> allAlbum;
    ArrayList<String> allFolder;
    int frame = 0;
    public boolean isEditEnable = false;
    public boolean isFromSdCardAudio = false;
    public int minPos = Integer.MAX_VALUE;
    private MusicData pvmwsMusicData;
    private float second = 1.5f;
    String selectedFolderId = "";
    public final ArrayList<ImageData> selectedImages = new ArrayList();
    public final ArrayList<ImageData> selectedImagesstart = new ArrayList();
    public AllTheme selectedTheme = AllTheme.Mixer;
    public ArrayList<String> videoImages = new ArrayList();
    public static String[] startframelist;
    public static String[] endframelist;

    public static boolean click = false;
    public static SimpleCache simpleCache = null;
    Long exoPlayerCacheSize = (long) (90 * 1024 * 1024);
    LeastRecentlyUsedCacheEvictor leastRecentlyUsedCacheEvictor = null;
    ExoDatabaseProvider exoDatabaseProvider = null;
    Context context;
    FirebaseRemoteConfig mFirebaseRemoteConfig;

    public static AdView bannerAdView;
    public static InterstitialAd mInterstitialAd;

    public static String appName = "PhotoVideoMaker";
    public static String pkgName = "";

    public static MyApplication getInstance() {
        return queShot;
    }

    public void onCreate() {
        super.onCreate();

        FirebaseApp.initializeApp(this);

        queShot = this;
        pkgName = getPackageName();

        // initialize WorkManager
//       Configuration  myConfig = new Configuration.Builder()
//                .setMinimumLoggingLevel(Log.INFO)
//                .build();
//        WorkManager.initialize(this, myConfig);

        if (Build.VERSION.SDK_INT >= 28) {
            try {
                StrictMode.class.getMethod("disableDeathOnFileUriExposure", new Class[0]).invoke(null, new Object[0]);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        // video maker
        UtilsShareddata.init(this);

        MobileAds.initialize(this);
//                initializationStatus -> {
//                });

        try {
            context = this;
        } catch (Exception e) {
            e.printStackTrace();
        }

        try {
            startframelist = getAssets().list("startframe");

        } catch (IOException e) {
            e.printStackTrace();
        }

        try {
            endframelist = getAssets().list("endframe");

        } catch (IOException e) {

            e.printStackTrace();
        }

        init();
    }

    public static Context getContext() {
        return queShot.getContext();
    }

    private void init() {
        if (!new PermissionModelUtil(this).needPermissionCheck()) {
            getFolderList();
            if (!FileUtils.appDirectory.exists()) {
                FileUtils.appDirectory.mkdirs();
            }

        }
        try {
            setVideoHeightWidth();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        loadBanner();
    }

    public static void loadAd() {
        AdRequest adRequest = new AdRequest.Builder().build();
        Log.e("hhhhhh", "loadAd: " + getContext().getString(R.string.interstitial));
        InterstitialAd.load(
                getContext(),
                getContext().getString(R.string.interstitial),
//                new Ads_Preference(this).get_admob_interstitial_id(),
                adRequest,
                new InterstitialAdLoadCallback() {
                    @Override
                    public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {
                        // The mInterstitialAd reference will be null until
                        // an ad is loaded.
                        mInterstitialAd = interstitialAd;

                        interstitialAd.setFullScreenContentCallback(
                                new FullScreenContentCallback() {
                                    @Override
                                    public void onAdDismissedFullScreenContent() {
                                        // Called when fullscreen content is dismissed.
                                        // Make sure to set your reference to null so you don't
                                        // show it a second time.


                                        Log.d("TAG", "The ad was dismissed.");
                                    }

                                    @Override
                                    public void onAdFailedToShowFullScreenContent(AdError adError) {
                                        // Called when fullscreen content failed to show.
                                        // Make sure to set your reference to null so you don't
                                        // show it a second time.
                                        mInterstitialAd = null;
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

                        mInterstitialAd = null;

                        String error =
                                String.format(
                                        "domain: %s, code: %d, message: %s",
                                        loadAdError.getDomain(), loadAdError.getCode(), loadAdError.getMessage());

                    }
                }
                );
    }

    private void loadBanner() {

        bannerAdView = new AdView(this);
        bannerAdView.setAdUnitId(getString(R.string.banner_id));
//        bannerAdView.setAdUnitId("ca-app-pub-3940256099942544/9214589741");

//        AdSize adSize = getAdSize();
//        adView.setAdSize(adSize);

        // Set a fixed ad size (choose one)
        bannerAdView.setAdSize(AdSize.BANNER); // Standard 320x50 banner
        // OR
//        adView.setAdSize(AdSize.LARGE_BANNER); // 320x100
        // OR
//        adView.setAdSize(AdSize.MEDIUM_RECTANGLE); // 300x250

        AdRequest adRequest = new AdRequest.Builder().build();

        // Start loading the ad in the background.
        bannerAdView.loadAd(adRequest);
        bannerAdView.setAdListener(new AdListener() {
            @Override
            public void onAdLoaded() {
                // Ad finished loading
                Log.d("AdMob_tag", "Banner ad loaded successfully");
                // You can show/hide views based on ad load status
            }

            @Override
            public void onAdFailedToLoad(LoadAdError adError) {
                // Ad failed to load
                Log.e("AdMob_tag", "Banner ad failed to load: " + adError.getMessage());
                // You can retry loading or handle the error
            }

            @Override
            public void onAdOpened() {
                // User clicked on the ad
                Log.d("AdMob_tag", "Banner ad opened successfully");
            }

            @Override
            public void onAdClosed() {
                // User returned from the ad
                Log.d("AdMob_tag", "Banner ad closed successfully");
            }
        });
    }

    /*private AdSize getAdSize() {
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
    }*/

    private void setVideoHeightWidth() {
        String s = getResources().getStringArray(R.array.video_height_width)
                [EPreferences.getInstance(getApplicationContext()).getInt(EPreferences.PREF_KEY_VIDEO_QUALITY, 2)];
        StringBuilder sb = new StringBuilder();
        sb.append("Application VideoQuality value  is:- ");
        sb.append(s);
        Log.d("TAG", sb.toString());

    }

    public String getCurrentTheme() {
        return getSharedPreferences("theme", 0).getString("current_theme", AllTheme.Mixer.toString());
    }

    @SuppressLint("Range")
    public void getFolderList() {
        this.allFolder = new ArrayList<>();
        this.allAlbum = new HashMap<>();
        Cursor query = getContentResolver().query(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, new String[]{"_data", "_id", "bucket_display_name", "bucket_id", "datetaken", "_data"}, (String) null, (String[]) null, "_data DESC");
        if (query.moveToFirst()) {
            int columnIndex = query.getColumnIndex("bucket_display_name");
            int columnIndex2 = query.getColumnIndex("bucket_id");
            setSelectedFolderId(query.getString(columnIndex2));
            do {
                ImageData pvmwsImageData = new ImageData();
                pvmwsImageData.imagePath = query.getString(query.getColumnIndex("_data"));
                pvmwsImageData.imageThumbnail = query.getString(query.getColumnIndex("_data"));
                if (!pvmwsImageData.imagePath.endsWith(".gif")) {
                    String string = query.getString(columnIndex);
                    String string2 = query.getString(columnIndex2);
                    if (!this.allFolder.contains(string2)) {
                        this.allFolder.add(string2);
                    }
                    ArrayList<ImageData> list = this.allAlbum.get(string2);
                    if (list == null) {
                        list = new ArrayList<>();
                    }
                    pvmwsImageData.folderName = string;
                    list.add(pvmwsImageData);
                    this.allAlbum.put(string2, list);
                }
            } while (query.moveToNext());
        }
    }

    public int getFrame() {
        return this.frame;
    }

    public MusicData getMusicData() {
        return this.pvmwsMusicData;
    }

    public float getSecond() {
        return this.second;
    }

    public ArrayList<ImageData> getSelectedImages() {
        return this.selectedImages;
    }

    public void initArray() {
        this.videoImages = new ArrayList<>();
    }

    public void setCurrentTheme(String s) {
        SharedPreferences.Editor edit = getSharedPreferences("theme", 0).edit();
        edit.putString("current_theme", s);
        edit.apply();
    }

    public void setFrame(int frame) {
        this.frame = frame;
    }

    public void setMusicData(MusicData pvmwsMusicData) {
        this.pvmwsMusicData = pvmwsMusicData;
    }

    public void setSecond(float second) {
        this.second = second;
    }

    public void setSelectedFolderId(String selectedFolderId) {
        this.selectedFolderId = selectedFolderId;
    }

    public void cacheClear() {

        try {
            File dir = getCacheDir();
            deleteDir(dir);
        } catch (Exception e) {
            e.printStackTrace();
        }
        System.runFinalization();
        Runtime.getRuntime().gc();
        System.gc();
    }

    public void setupFirebaseConfig(Task task) {
        if (task.isSuccessful()) {
            String string = mFirebaseRemoteConfig.getString(getResources().getString(R.string.Kotlins_api));
            String string2 = mFirebaseRemoteConfig.getString(getResources().getString(R.string.Kotlins_key));
            if (TextUtils.isEmpty(UtilsShareddata.get(Util_StringShared.MYGST_API))) {
                UtilsShareddata.set(Util_StringShared.MYGST_API, string);
            }
            if (TextUtils.isEmpty(UtilsShareddata.get(Util_StringShared.MYGST_KEY))) {
                UtilsShareddata.set(Util_StringShared.MYGST_KEY, string2);
            }
        }


        if (leastRecentlyUsedCacheEvictor == null) {
            leastRecentlyUsedCacheEvictor = new LeastRecentlyUsedCacheEvictor(exoPlayerCacheSize);
        }

        if (exoDatabaseProvider != null) {
            exoDatabaseProvider = new ExoDatabaseProvider(this);
        }

        if (simpleCache == null) {
            simpleCache = new SimpleCache(getCacheDir(), leastRecentlyUsedCacheEvictor, exoDatabaseProvider);
            if (simpleCache.getCacheSpace() >= 400207768) {
                cacheClear();
            }
            Log.i("TAG", "onCreate: " + simpleCache.getCacheSpace());
        }


    }

    public boolean deleteDir(File dir) {
        if (dir != null && dir.isDirectory()) {
            String[] children = dir.list();
            for (int i = 0; i < children.length; i++) {
                boolean success = deleteDir(new File(dir, children[i]));
                if (!success) {
                    return false;
                }
            }
            return dir.delete();
        } else if (dir != null && dir.isFile()) {
            return dir.delete();
        } else {
            return false;
        }
    }
}
