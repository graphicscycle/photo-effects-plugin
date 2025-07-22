package com.photoandvideoeditor.activities;

import static com.photoandvideoeditor.video_maker.util.MyAppUtils.setToast;

import android.annotation.SuppressLint;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.os.ParcelFileDescriptor;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdLoader;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.nativead.MediaView;
import com.google.android.gms.ads.nativead.NativeAd;
import com.google.android.gms.ads.nativead.NativeAdView;
import com.photoandvideoeditor.R;
import com.photoandvideoeditor.constants.Constants;
import com.photoandvideoeditor.picker.ImageCaptureManager;
import com.photoandvideoeditor.preference.Preference;
import com.photoandvideoeditor.utils.Helper;
import com.photoandvideoeditor.utils.ReviewDialog;

import java.io.File;
import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.IOException;

public class ShareActivity extends BaseActivity implements View.OnClickListener {
    NativeAd nativeAds;
    ImageCaptureManager createImageFile1;
     File file;
    private String path;
    private ImageView preview;
    private ParcelFileDescriptor parcelFileDescriptor;

    @SuppressLint("WrongConstant")
    public static boolean isPackageInstalled(Context context, String str) {
        try {
            context.getPackageManager().getPackageInfo(str, 128);
            return true;
        } catch (PackageManager.NameNotFoundException unused) {
            return false;
        }
    }

    public void onCreate(@Nullable Bundle bundle) {
        super.onCreate(bundle);

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        setContentView(R.layout.activity_share_photo);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.photo_share_root), (v, insets) -> {
            Insets bars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars()
                            | WindowInsetsCompat.Type.displayCutout()
            );
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });

        createImageFile1 = new ImageCaptureManager(this);


//        if (!Helper.isPremium())
//            loadNativeAd();

        path = getIntent().getExtras().getString("path");
        preview = findViewById(R.id.image_view_preview);
        file = new File(path);
        Glide.with(getApplicationContext()).load(this.file).into(preview);
        findViewById(R.id.image_view_preview).setOnClickListener(new View.OnClickListener() {
            public final void onClick(View view) {
                ShareActivity.this.onClick(view);
            }
        });

        findViewById(R.id.imageViewBack).setOnClickListener(new View.OnClickListener() {
            public final void onClick(View view) {
                onBackPressed();
            }
        });

        findViewById(R.id.imageViewHome).setOnClickListener(new View.OnClickListener() {
            @SuppressLint("WrongConstant")
            public final void onClick(View view) {
                Intent intent = new Intent(ShareActivity.this, HomeActivity.class);
                startActivity(intent);
                finish();
            }
        });

        findViewById(R.id.btn_home).setOnClickListener(new View.OnClickListener() {
            @SuppressLint("WrongConstant")
            public final void onClick(View view) {
                Intent intent = new Intent(ShareActivity.this, HomeActivity.class);
                startActivity(intent);
                finish();
            }
        });

//       findViewById(R.id.btn_open).setOnClickListener(new View.OnClickListener() {
//           @Override
//           public void onClick(View v) {
//               Intent intent4 = new Intent();
//               intent4.setAction("android.intent.action.VIEW");
//               intent4.setDataAndType(FileProvider.getUriForFile(getApplicationContext(), getResources().getString(R.string.file_provider), file), "image/*");
//               intent4.addFlags(Intent.FLAG_ACTIVITY_MATCH_EXTERNAL);
//               startActivity(intent4);
//           }
//       });

        if (!Preference.isRated(this)) {
            new ReviewDialog().launchReviewDialog(this);
        }
    }

    public void onResume() {
        super.onResume();
        if (!Helper.isPremium() && HomeActivity.mInterstitialAd != null){
            HomeActivity.mInterstitialAd.show(this);
        }
    }

    @Override
    protected void onStop() {
        super.onStop();

        HomeActivity.mInterstitialAd = null;
    }

    private void loadNativeAd() {
        AdLoader.Builder builder = new AdLoader.Builder(this, getString(R.string.native_ads))
                .forNativeAd(new NativeAd.OnNativeAdLoadedListener() {
                    @Override
                    public void onNativeAdLoaded(@NonNull NativeAd nativeAd) {
                        if (nativeAds != null)
                            nativeAds = nativeAd;


                        FrameLayout frameLayout = findViewById(R.id.ad_container);
                        NativeAdView adView;
                        try {
                            adView = (NativeAdView) getLayoutInflater().inflate(R.layout.native_ad_layout, null);
                            populateNativeAd(nativeAd, adView);
                            frameLayout.removeAllViews();
                            frameLayout.addView(adView);
                        } catch (Exception e) {
//                            Toast.makeText(ShareActivity.this, "Failed to load Ad.", Toast.LENGTH_SHORT).show();
                        }


                    }

                });
        AdLoader adLoader = builder.withAdListener(new AdListener() {
            @Override
            public void onAdFailedToLoad(LoadAdError adError) {
                // Handle the failure by logging, altering the UI, and so on.
                Toast.makeText(ShareActivity.this, "Failed to load Ad.", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onAdClicked() {
                // Log the click event or other custom behavior.
            }
        }).build();
        adLoader.loadAd(new AdRequest.Builder().build());
    }

    public void onDestroy() {
        super.onDestroy();
    }

    @SuppressLint("WrongConstant")
    public void startAcitivity(ShareActivity saveAndShareActivity, View view) {
        Intent intent = new Intent("android.intent.action.SEND");
        intent.setType("image/*");
        intent.putExtra("android.intent.extra.STREAM", FileProvider.getUriForFile(saveAndShareActivity.getApplicationContext(), getResources().getString(R.string.file_provider), saveAndShareActivity.file));
        intent.addFlags(3);
        saveAndShareActivity.startActivity(Intent.createChooser(intent, "Share"));
    }

    @SuppressLint("WrongConstant")
    public void onClick(View view) {
        if (view != null) {
            int id = view.getId();
            if (id != R.id.image_view_preview) {
                switch (id) {
                    case R.id.linearLayoutShareOne:
//                        startAcitivity(PhotoShareActivity.this, view);
                        return;
                    case R.id.linear_layout_facebook:
                        extracted1();
                        return;
                    case R.id.linear_layout_instagram:
                        instra();
                        return;
                    case R.id.linear_layout_messenger:
//                        sharePhoto(Constants.MESSEGER);
                        //sharephotosocialplateforms(Uri.parse(file.getAbsolutePath().toString()), Constants.MESSEGER);
                        return;
                    case R.id.linear_layout_share_more:
//                        more();
                        share();
                        return;
                    default:
                        switch (id) {
                            case R.id.linear_layout_twitter:
//                                sharePhoto(Constants.TWITTER);
                                sharephotosocialplateforms(Uri.parse(file.getAbsolutePath().toString()), Constants.TWITTER);
                                return;
                            case R.id.linear_layout_whatsapp:
                                extracted();
                                return;
                            default:
                                return;
                        }
                }
            } else {
//                Intent intent4 = new Intent();
//                intent4.setAction("android.intent.action.VIEW");
//                intent4.setDataAndType(FileProvider.getUriForFile(getApplicationContext(), getResources().getString(R.string.file_provider), this.file), "image/*");
//                intent4.addFlags(3);
//                startActivity(intent4);
            }
        }
    }

    private void more() {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("image/*");
        Uri uriForFile = Uri.fromFile(file);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        intent.putExtra(Intent.EXTRA_STREAM, uriForFile);
        intent.putExtra(Intent.EXTRA_TEXT, getString(R.string.share1) + getPackageName());
        startActivity(Intent.createChooser(intent, "Share Your Photo!"));
    }

    private void share() {
        Intent share = new Intent(Intent.ACTION_SEND);
        share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        share.setType("image/*");
        Uri photoURI = FileProvider.getUriForFile(
                getApplicationContext(),
                getApplicationContext()
                        .getPackageName() + ".provider", new File(path));
        share.putExtra(Intent.EXTRA_STREAM,
                photoURI);
        startActivity(Intent.createChooser(share, "Share via"));
    }

    private void instra() {

        Intent share = new Intent(Intent.ACTION_SEND);
        share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        share.setType("image/*");
        share.setPackage("com.instagram.android");

        Uri photoURI = FileProvider.getUriForFile(
                getApplicationContext(),
                getApplicationContext()
                        .getPackageName() + ".provider", new File(path));
        share.putExtra(Intent.EXTRA_STREAM,
                photoURI);
        startActivity(Intent.createChooser(share, "Share via"));
    }

    public static void shareToInstagramStories(Context context, Uri imageUri) {
        try {
            // Check if Instagram is installed
            PackageManager packageManager = context.getPackageManager();
            String instagramPackage = "com.instagram.android";

            try {
                packageManager.getPackageInfo(instagramPackage, 1);
            } catch (PackageManager.NameNotFoundException e) {
                Toast.makeText(context, "Instagram not installed", Toast.LENGTH_SHORT).show();
                return;
            }

            // Create intent
            Intent intent = new Intent("com.instagram.share.ADD_TO_STORY");
            intent.setPackage(instagramPackage);
            intent.setFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            intent.putExtra("interactive_asset_uri", imageUri);

            // For background color (optional)
            intent.putExtra("top_background_color", "#33FF33");
            intent.putExtra("bottom_background_color", "#FF00FF");

            // Verify the intent resolves
            if (intent.resolveActivity(packageManager) != null) {
                context.startActivity(intent);
            } else {
                Toast.makeText(context, "Can't share to Instagram", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(context, "Error sharing to Instagram", Toast.LENGTH_SHORT).show();
        }
    }

    private void extracted1() {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("image/*");
        Uri uriForFile = FileProvider.getUriForFile(
                getApplicationContext(),
                getApplicationContext()
                        .getPackageName() + ".provider", new File(path));
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        intent.putExtra(Intent.EXTRA_STREAM, uriForFile);
        String stringBuilder2 = getString(R.string.share1) + getPackageName();
        intent.putExtra(Intent.EXTRA_TEXT, stringBuilder2);
        intent.setPackage("com.facebook.katana");
        try {
            startActivity(Intent.createChooser(intent, "Share Photo..."));
        } catch (ActivityNotFoundException unused) {
            Toast.makeText(this, R.string.install_fb, Toast.LENGTH_LONG).show();
        }
    }

    private void extracted() {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("image/*");
        Uri uriForFile = Uri.fromFile(file);
        intent.setAction(Intent.ACTION_SEND);
        intent.setPackage("com.whatsapp");
        intent.putExtra(Intent.EXTRA_TEXT, this.getString(R.string.share1) + this.getPackageName());
        intent.putExtra(Intent.EXTRA_STREAM, uriForFile);
        intent.setType("image/*");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            this.startActivity(intent);
        } catch (Exception e) {
            setToast(this, "Whtasapp not installed.");
        }
    }

    public void sharephotosocialplateforms(Uri contentUri, String packagestr) {

        Uri uriForFile = Uri.fromFile(file);
        Intent shareIntent = new Intent();
        shareIntent.setAction(Intent.ACTION_SEND);
        shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        // temp permission for receiving app to read this file
        shareIntent.setDataAndType(uriForFile, getContentResolver().getType(uriForFile));
        shareIntent.putExtra(Intent.EXTRA_STREAM, uriForFile);
        shareIntent.setType("image/*");
        shareIntent.setPackage(packagestr);
        if (packagestr.equals("com.instagram.android")) {
            shareIntent.setType("image/jpeg");

        }
        startActivity(shareIntent);
    }

    @SuppressLint("WrongConstant")
    public void sharePhoto(String str) {
        if (isPackageInstalled(this, str)) {
            Uri createCacheFile = createCacheFile();
            if (createCacheFile != null) {
                Intent intent = new Intent();
                intent.setAction("android.intent.action.SEND");
                intent.addFlags(1);
                intent.setDataAndType(createCacheFile, getContentResolver().getType(createCacheFile));
                intent.putExtra("android.intent.extra.STREAM", createCacheFile);
                intent.setPackage(str);
                startActivity(intent);
                return;
            }
            Toast.makeText(this, "Fail to sharing", 0).show();
            return;
        }
        Toast.makeText(this, "Can't find this App, please download and try it again", 0).show();
        Intent intent2 = new Intent("android.intent.action.VIEW");
        intent2.setData(Uri.parse("market://details?id=" + str));
        startActivity(intent2);
    }

    private Uri createCacheFile() {
//        return FileProvider.getUriForFile(getApplicationContext(), getResources().getString(R.string.file_provider), this.file);
        File createImageFile = null;
        try {
            createImageFile = createImageFile1.createImageFile();
            return Uri.fromFile(new File(createImageFile.getAbsolutePath()));
        } catch (IOException e) {
            e.printStackTrace();
        }
//        return FileProvider.getUriForFile(this.getApplicationContext().getApplicationContext(), this.getApplicationContext().getApplicationInfo().packageName + ".provider", this.file.getAbsoluteFile());
//   return FileProvider.getUriForFile(this.getApplicationContext().getApplicationContext(), this.getApplicationContext().getApplicationInfo().packageName + ".provider",createImageFile);
        return null;

    }

    private void populateNativeAd(NativeAd nativeAd, NativeAdView adView) {
        adView.setHeadlineView(adView.findViewById(R.id.ad_headline));
        adView.setAdvertiserView(adView.findViewById(R.id.ad_advertiser));
        adView.setBodyView(adView.findViewById(R.id.ad_body_text));
        adView.setStarRatingView(adView.findViewById(R.id.star_rating));
        adView.setMediaView((MediaView) adView.findViewById(R.id.media_view));
        adView.setIconView(adView.findViewById(R.id.adv_icon));

        adView.getMediaView().setMediaContent(nativeAd.getMediaContent());
        ((TextView) adView.getHeadlineView()).setText(nativeAd.getHeadline());

        if (nativeAd.getBody() == null)
            adView.getBodyView().setVisibility(View.INVISIBLE);
        else {
            ((TextView) adView.getBodyView()).setText(nativeAd.getBody());
            adView.getBodyView().setVisibility(View.VISIBLE);
        }

        if (nativeAd.getAdvertiser() == null)
            adView.getAdvertiserView().setVisibility(View.INVISIBLE);
        else {
            ((TextView) adView.getAdvertiserView()).setText(nativeAd.getAdvertiser());
            adView.getAdvertiserView().setVisibility(View.VISIBLE);
        }
        if (nativeAd.getStarRating() == null)
            adView.getStarRatingView().setVisibility(View.INVISIBLE);
        else {
            ((RatingBar) adView.getStarRatingView()).setRating(nativeAd.getStarRating().floatValue());
            adView.getStarRatingView().setVisibility(View.VISIBLE);
        }

        if (nativeAd.getIcon() == null)
            adView.getIconView().setVisibility(View.INVISIBLE);
        else {
            ((ImageView) adView.getIconView()).setImageDrawable(nativeAd.getIcon().getDrawable());
            adView.getIconView().setVisibility(View.VISIBLE);
        }
        adView.setNativeAd(nativeAd);

    }

    // Returns the URI path to the Bitmap displayed in specified ImageView
    public Uri getLocalBitmapUri() {
        // Extract Bitmap from ImageView drawable
        Drawable drawable = preview.getDrawable();
        Bitmap bmp = null;
        if (drawable instanceof BitmapDrawable) {
            bmp = ((BitmapDrawable) preview.getDrawable()).getBitmap();
        } else {
            return null;
        }
        // Store image to default external storage directory
        Uri bmpUri = null;
        try {
            // Use methods on Context to access package-specific directories on external storage.
            // This way, you don't need to request external read/write permission.
            // See https://youtu.be/5xVh-7ywKpE?t=25m25s
            File file = new File(getExternalFilesDir(Environment.DIRECTORY_PICTURES), "share_image_" + System.currentTimeMillis() + ".png");
            FileOutputStream out = new FileOutputStream(file);
            bmp.compress(Bitmap.CompressFormat.PNG, 90, out);
            out.close();
            // **Warning:** This will fail for API >= 24, use a FileProvider as shown below instead.
            bmpUri = Uri.fromFile(file);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return bmpUri;
    }

    // Method when launching drawable within Glide
    public Uri getBitmapFromDrawable(Bitmap bmp) {

        // Store image to default external storage directory
        Uri bmpUri = null;
        try {
            // Use methods on Context to access package-specific directories on external storage.
            // This way, you don't need to request external read/write permission.
            // See https://youtu.be/5xVh-7ywKpE?t=25m25s
            File file = new File(getExternalFilesDir(Environment.DIRECTORY_PICTURES), "share_image_" + System.currentTimeMillis() + ".png");
            FileOutputStream out = new FileOutputStream(file);
            bmp.compress(Bitmap.CompressFormat.PNG, 90, out);
            out.close();

            // wrap File object into a content provider. NOTE: authority here should match authority in manifest declaration
            bmpUri = FileProvider.getUriForFile(ShareActivity.this, "com.codepath.fileprovider", file);  // use this version for API >= 24

            // **Note:** For API < 24, you may use bmpUri = Uri.fromFile(file);

        } catch (IOException e) {
            e.printStackTrace();
        }
        return bmpUri;
    }

    private Bitmap uriToBitmap() throws IOException {
        try {
            parcelFileDescriptor =
                    getContentResolver().openFileDescriptor(Uri.parse(path), "r");
            FileDescriptor fileDescriptor = parcelFileDescriptor.getFileDescriptor();
            Bitmap image = BitmapFactory.decodeFileDescriptor(fileDescriptor);
            return image;
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            parcelFileDescriptor.close();
            parcelFileDescriptor = null;
        }

        return null;
    }
}
