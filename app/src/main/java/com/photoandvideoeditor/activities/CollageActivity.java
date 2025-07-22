package com.photoandvideoeditor.activities;

import android.animation.ObjectAnimator;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Point;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.media.ThumbnailUtils;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.provider.MediaStore;
import android.util.Log;
import android.view.Display;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.animation.Animation;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.constraintlayout.widget.ConstraintSet;
import androidx.constraintlayout.widget.Guideline;
import androidx.core.content.ContextCompat;
import androidx.exifinterface.media.ExifInterface;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager.widget.PagerAdapter;
import androidx.viewpager.widget.ViewPager;

import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;
import com.hold1.keyboardheightprovider.KeyboardHeightProvider;
import com.photoandvideoeditor.R;
import com.photoandvideoeditor.adapters.AspectAdapter;
import com.photoandvideoeditor.adapters.CollageBackgroundAdapter;
import com.photoandvideoeditor.adapters.CollageColorAdapter;
import com.photoandvideoeditor.adapters.FilterAdapter;
import com.photoandvideoeditor.adapters.GridAdapter;
import com.photoandvideoeditor.adapters.GridItemToolsAdapter;
import com.photoandvideoeditor.adapters.GridToolsAdapter;
import com.photoandvideoeditor.adapters.RecyclerTabLayout;
import com.photoandvideoeditor.adapters.StickerAdapter;
import com.photoandvideoeditor.adapters.StickersTabAdapter;
import com.photoandvideoeditor.assets.FilterFileAsset;
import com.photoandvideoeditor.assets.StickerFileAsset;
import com.photoandvideoeditor.event.AlignHorizontallyEvent;
import com.photoandvideoeditor.event.DeleteIconEvent;
import com.photoandvideoeditor.event.EditTextIconEvent;
import com.photoandvideoeditor.event.FlipHorizontallyEvent;
import com.photoandvideoeditor.event.ZoomIconEvent;
import com.photoandvideoeditor.fragment.CropFragment;
import com.photoandvideoeditor.fragment.FilterFragment;
import com.photoandvideoeditor.fragment.TextFragment;
import com.photoandvideoeditor.listener.FilterListener;
import com.photoandvideoeditor.model.General;
import com.photoandvideoeditor.module.Module;
import com.photoandvideoeditor.picker.PermissionsUtils;
import com.photoandvideoeditor.polish.PolishGridView;
import com.photoandvideoeditor.polish.PolishStickerIcons;
import com.photoandvideoeditor.polish.PolishStickerView;
import com.photoandvideoeditor.polish.PolishText;
import com.photoandvideoeditor.polish.PolishTextView;
import com.photoandvideoeditor.polish.grid.PolishGrid;
import com.photoandvideoeditor.polish.grid.PolishLayout;
import com.photoandvideoeditor.polish.grid.PolishLayoutParser;
import com.photoandvideoeditor.preference.Preference;
import com.photoandvideoeditor.sticker.DrawableSticker;
import com.photoandvideoeditor.sticker.Sticker;
import com.photoandvideoeditor.utils.AspectRatio;
import com.photoandvideoeditor.utils.CollageUtils;
import com.photoandvideoeditor.utils.FilterUtils;
import com.photoandvideoeditor.utils.Helper;
import com.photoandvideoeditor.utils.NetworkHelper;
import com.photoandvideoeditor.utils.SaveFileUtils;
import com.photoandvideoeditor.utils.SystemUtil;
import com.photoandvideoeditor.video_maker.activity.MainActivity;
import com.squareup.picasso.Picasso;
import com.squareup.picasso.Target;

import org.jetbrains.annotations.NotNull;
import org.wysaid.nativePort.CGENativeLibrary;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

@SuppressLint("StaticFieldLeak")
public class CollageActivity extends BaseActivity implements GridToolsAdapter.OnItemSelected,
        AspectAdapter.OnNewSelectedListener, StickerAdapter.OnClickSplashListener,
        CollageBackgroundAdapter.BackgroundGridListener, FilterListener,
        CropFragment.OnCropPhoto, CollageColorAdapter.BackgroundColorListener,
        FilterFragment.OnFilterSavePhoto, GridItemToolsAdapter.OnPieceFuncItemSelected,
        GridAdapter.OnItemClickListener {
    private static CollageActivity QueShotGridActivityInstance;
    public static CollageActivity QueShotGridActivityCollage;
    public PolishLayout queShotLayout;
    public PolishGridView queShotGridView;
    public AspectRatio aspectRatio;
    public CollageBackgroundAdapter.SquareView currentBackgroundState;
    private RelativeLayout relativeLayoutLoading;
    public GridToolsAdapter gridToolsAdapter = new GridToolsAdapter(this, true);
    public LinearLayout linear_layout_wrapper_sticker_list;
    public Module moduleToolsId;
    public ImageView imageViewAddSticker;
    public float BorderRadius;
    public float Padding;
    private int deviceHeight = 0;
    public int deviceWidth = 0;
    Target r4;
    // Guideline
    private Guideline guidelineTools;
    private Guideline guideline;
    public TextFragment.TextEditor textEditor;
    public TextFragment addTextFragment;
    private KeyboardHeightProvider keyboardHeightProvider;
    // ConstraintLayout
    public ConstraintLayout constraint_layout_change_background;
    public ConstraintLayout constrant_layout_change_Layout;
    public ConstraintLayout constraint_layout_filter_layout;
    private ConstraintLayout constraint_layout_collage_layout;
    private ConstraintLayout constraint_save_control;
    private ConstraintLayout constraint_layout_wrapper_collage_view;
    public ConstraintLayout constraint_layout_sticker;
    private ConstraintLayout constraintLayoutSaveText;
    private ConstraintLayout constraintLayoutSaveSticker;
    private ConstraintLayout constraintLayoutAddText;
    // RecyclerView
    public RecyclerView recyclerViewTools;
    public RecyclerView recyclerViewFilter;
    private RecyclerView recycler_view_collage;
    private RecyclerView recycler_view_ratio;
    private RecyclerView recycler_view_blur;
    private RecyclerView recycler_view_color;
    private RecyclerView recycler_view_gradient;
    public RecyclerView recyclerViewToolsCollage;
    // ArrayList
    public ArrayList listFilterAll = new ArrayList<>();
    public List<Drawable> drawableList = new ArrayList<>();
    public List<String> stringList;
    public List<Target> targets = new ArrayList();
    // TextView
    private LinearLayout linearLayoutBorder;
    private RelativeLayout relativeLayoutAddText;
    private TextView text_view_save;
    private TextView textViewTitle;
    private TextView textViewSeekBarPadding;
    private TextView textViewSeekBarRadius;
    public TextView textViewCancel;
    public TextView textViewDiscard;
    // SeekBar
    private SeekBar seekBarRadius;
    private SeekBar seekBarPadding;
    public SeekBar seekbarSticker;
    // Ads
    private LinearLayout bannerContainer;

    private Animation slideUpAnimation, slideDownAnimation;

    private LinearLayout linearLayoutLayer;
    private LinearLayout linearLayoutRatio;
    private LinearLayout linearLayoutBorde;
    private TextView textViewListLayer;
    private TextView textViewListRatio;
    private TextView textViewListBorder;
    private View viewCollage;
    private View viewBorder;
    private View viewRatio;

    private LinearLayout linearLayoutColor;
    private LinearLayout linearLayoutGradient;
    private LinearLayout linearLayoutBlur;
    private TextView textViewListColor;
    private TextView textViewListGradient;
    private TextView textViewListBlur;
    private View viewColor;
    private View viewGradient;
    private View viewBlur;
    private InterstitialAd mInterstitialAd;
    private AdRequest adRequest;
    private AdView adView;
    private General generalModel;

    public void onCreate(@Nullable Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.activity_polish_collage);

        setEdgeToEdgeEnable(findViewById(R.id.collage_root));

        if (Build.VERSION.SDK_INT < 30) {
            getWindow().setSoftInputMode(72);
        }
        this.deviceWidth = getResources().getDisplayMetrics().widthPixels;
        this.deviceHeight = getResources().getDisplayMetrics().heightPixels;
        QueShotGridActivityCollage = this;
        QueShotGridActivityInstance = this;


        findViewById(R.id.image_view_exit).setOnClickListener(view -> CollageActivity.this.onBackPressed());
        this.queShotGridView = findViewById(R.id.collage_view);
        this.bannerContainer = findViewById(R.id.bannerContainer);
        this.constraintLayoutSaveText = findViewById(R.id.constraint_layout_confirm_save_text);
        this.constraintLayoutSaveSticker = findViewById(R.id.constraint_layout_confirm_save_sticker);
        this.constraint_layout_wrapper_collage_view = findViewById(R.id.constraint_layout_wrapper_collage_view);
        this.constraint_layout_filter_layout = findViewById(R.id.constraint_layout_filter_layout);
        this.recyclerViewTools = findViewById(R.id.recycler_view_tools);
        this.recyclerViewTools.setLayoutManager(new LinearLayoutManager(this, RecyclerView.HORIZONTAL, false));
        this.recyclerViewTools.setAdapter(this.gridToolsAdapter);
        this.recyclerViewToolsCollage = findViewById(R.id.recycler_view_tools_collage);
        this.recyclerViewToolsCollage.setLayoutManager(new LinearLayoutManager(this, RecyclerView.HORIZONTAL, false));
        GridItemToolsAdapter gridItemToolsAdapter = new GridItemToolsAdapter(this);
        this.recyclerViewToolsCollage.setAdapter(gridItemToolsAdapter);
        this.seekBarPadding = findViewById(R.id.seekbar_border);
        this.seekBarPadding.setOnSeekBarChangeListener(this.onSeekBarChangeListener);
        this.seekBarRadius = findViewById(R.id.seekbar_radius);
        this.seekBarRadius.setOnSeekBarChangeListener(this.onSeekBarChangeListener);
        this.stringList = getIntent().getStringArrayListExtra(GridPickerActivity.KEY_DATA_RESULT);
        this.relativeLayoutLoading = findViewById(R.id.relative_layout_loading);
        this.recyclerViewFilter = findViewById(R.id.recycler_view_filter);
        this.linearLayoutBorder = findViewById(R.id.linearLayoutPadding);
        this.guidelineTools = findViewById(R.id.guidelineTools);
        this.guideline = findViewById(R.id.guideline);
        this.relativeLayoutAddText = findViewById(R.id.relative_layout_add_text);
        this.relativeLayoutAddText.setVisibility(View.GONE);
        this.constraintLayoutAddText = findViewById(R.id.constraint_layout_confirm_text);
        this.queShotLayout = CollageUtils.getCollageLayouts(CollageActivity.this.stringList.size()).get(0);
        this.queShotGridView.setQueShotLayout(CollageActivity.this.queShotLayout);
        this.queShotGridView.setTouchEnable(true);
        this.queShotGridView.setNeedDrawLine(false);
        this.queShotGridView.setNeedDrawOuterLine(false);
        this.queShotGridView.setLineSize(4);
        this.queShotGridView.setCollagePadding(6.0f);
        this.queShotGridView.setCollageRadian(15.0f);
        this.queShotGridView.setLineColor(ContextCompat.getColor(CollageActivity.this, R.color.dark_grey));
        this.queShotGridView.setSelectedLineColor(ContextCompat.getColor(CollageActivity.this, R.color.icon_active_color));
        this.queShotGridView.setHandleBarColor(ContextCompat.getColor(CollageActivity.this, R.color.icon_active_color));
        this.queShotGridView.setAnimateDuration(300);
        this.queShotGridView.setOnQueShotSelectedListener((collage, i) -> {
            CollageActivity.this.recyclerViewTools.setVisibility(View.GONE);
            CollageActivity.this.recyclerViewToolsCollage.setVisibility(View.VISIBLE);
            CollageActivity.this.slideUp(CollageActivity.this.recyclerViewToolsCollage);
            CollageActivity.this.setGoneSave();
            ConstraintLayout.LayoutParams layoutParams = (ConstraintLayout.LayoutParams) CollageActivity.this.recyclerViewToolsCollage.getLayoutParams();
            layoutParams.bottomMargin = SystemUtil.dpToPx(CollageActivity.this.getApplicationContext(), 10);
            CollageActivity.this.recyclerViewToolsCollage.setLayoutParams(layoutParams);
            CollageActivity.this.moduleToolsId = Module.COLLAGE;
        });
        CollageActivity.this.queShotGridView.setOnQueShotUnSelectedListener(() -> {
            CollageActivity.this.recyclerViewToolsCollage.setVisibility(View.GONE);
            CollageActivity.this.recyclerViewTools.setVisibility(View.VISIBLE);
            setVisibleSave();
            ConstraintLayout.LayoutParams layoutParams = (ConstraintLayout.LayoutParams) recyclerViewToolsCollage.getLayoutParams();
            layoutParams.bottomMargin = 0;
            recyclerViewToolsCollage.setLayoutParams(layoutParams);
            moduleToolsId = Module.NONE;
        });

        this.constraint_save_control = findViewById(R.id.constraint_save_control);
        CollageActivity.this.queShotGridView.post(() -> CollageActivity.this.loadPhoto());
        findViewById(R.id.imageViewSaveLayer).setOnClickListener(this.onClickListener);
        findViewById(R.id.imageViewCloseLayer).setOnClickListener(this.onClickListener);
        findViewById(R.id.imageViewSaveText).setOnClickListener(this.onClickListener);
        findViewById(R.id.imageViewCloseText).setOnClickListener(this.onClickListener);
        findViewById(R.id.imageViewClosebackground).setOnClickListener(this.onClickListener);
        findViewById(R.id.image_view_close_sticker).setOnClickListener(this.onClickListener);
        findViewById(R.id.imageViewSaveFilter).setOnClickListener(this.onClickListener);
        findViewById(R.id.imageViewSavebackground).setOnClickListener(this.onClickListener);
        findViewById(R.id.image_view_save_sticker).setOnClickListener(this.onClickListener);
        findViewById(R.id.imageViewCloseFilter).setOnClickListener(this.onClickListener);
        this.linearLayoutLayer = findViewById(R.id.linearLayoutCollage);
        this.linearLayoutBorde = findViewById(R.id.linearLayoutBorder);
        this.linearLayoutRatio = findViewById(R.id.linearLayoutRatio);
        this.textViewListLayer = findViewById(R.id.text_view_collage);
        this.textViewListBorder = findViewById(R.id.text_view_border);
        this.textViewListRatio = findViewById(R.id.text_view_ratio);
        this.viewCollage = findViewById(R.id.view_collage);
        this.viewBorder = findViewById(R.id.view_border);
        this.viewRatio = findViewById(R.id.view_ratio);
        this.linearLayoutLayer.setOnClickListener(view -> CollageActivity.this.setLayer());
        this.linearLayoutBorde.setOnClickListener(view -> CollageActivity.this.setBorder());
        this.linearLayoutRatio.setOnClickListener(view -> CollageActivity.this.setRatio());

        this.linearLayoutColor = findViewById(R.id.linearLayoutColor);
        this.linearLayoutGradient = findViewById(R.id.linearLayoutGradient);
        this.linearLayoutBlur = findViewById(R.id.linearLayoutBlur);
        this.textViewListColor = findViewById(R.id.text_view_color);
        this.textViewListGradient = findViewById(R.id.text_view_gradient);
        this.textViewListBlur = findViewById(R.id.text_view_blur);
        this.viewGradient = findViewById(R.id.view_gradient);
        this.viewBlur = findViewById(R.id.view_blur);
        this.viewColor = findViewById(R.id.view_color);
        this.linearLayoutColor.setOnClickListener(view -> CollageActivity.this.setBackgroundColor());
        this.linearLayoutGradient.setOnClickListener(view -> CollageActivity.this.setBackgroundGradient());
        this.linearLayoutBlur.setOnClickListener(view -> CollageActivity.this.selectBackgroundBlur());

        this.constrant_layout_change_Layout = findViewById(R.id.constrant_layout_change_Layout);
//        this.textViewTitle = findViewById(R.id.textViewTitle);
        this.textViewSeekBarPadding = findViewById(R.id.seekbarPadding);
        this.textViewSeekBarRadius = findViewById(R.id.seekbarRadius);
        GridAdapter collageAdapter = new GridAdapter();
        this.recycler_view_collage = findViewById(R.id.recycler_view_collage);
        this.recycler_view_collage.setLayoutManager(new LinearLayoutManager(this, RecyclerView.HORIZONTAL, false));
        this.recycler_view_collage.setAdapter(collageAdapter);
        collageAdapter.refreshData(CollageUtils.getCollageLayouts(this.stringList.size()), null);
        collageAdapter.setOnItemClickListener(this);
        AspectAdapter aspectRatioPreviewAdapter = new AspectAdapter(true);
        aspectRatioPreviewAdapter.setListener(this);
        this.recycler_view_ratio = findViewById(R.id.recycler_view_ratio);
        this.recycler_view_ratio.setLayoutManager(new LinearLayoutManager(this, RecyclerView.HORIZONTAL, false));
        this.recycler_view_ratio.setAdapter(aspectRatioPreviewAdapter);
        this.linear_layout_wrapper_sticker_list = findViewById(R.id.linear_layout_wrapper_sticker_list);
        ViewPager stickerViewPager = findViewById(R.id.stickerViewpaper);
        this.constraint_layout_sticker = findViewById(R.id.constraint_layout_sticker);
        this.seekbarSticker = findViewById(R.id.seekbarStickerAlpha);
        this.seekbarSticker.setVisibility(View.GONE);
        this.seekbarSticker.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            public void onStopTrackingTouch(SeekBar seekBar) {
            }

            public void onProgressChanged(SeekBar seekBar, int i, boolean z) {
                Sticker currentSticker = CollageActivity.this.queShotGridView.getCurrentSticker();
                if (currentSticker != null) {
                    currentSticker.setAlpha(i);
                }
            }
        });

        this.relativeLayoutAddText.setOnClickListener(view -> {
            CollageActivity.this.queShotGridView.setHandlingSticker(null);
            CollageActivity.this.openTextFragment();
        });

        if (!Helper.isPremium()) {
            //init Ads
            if(HomeActivity.mInterstitialAd == null) {
                initInterstitialAd();
            }
            adView = findViewById(R.id.adView);
            adRequest = new AdRequest.Builder().build();
            adView.loadAd(adRequest);


        } else {
            recyclerViewTools.setVisibility(View.VISIBLE);
        }

        this.text_view_save = findViewById(R.id.text_view_save);
        this.text_view_save.setOnClickListener(view -> {
            if (mInterstitialAd != null && !Helper.isPremium()) {
//                mInterstitialAd.show(Objects.requireNonNull(CollageActivity.this));
                mInterstitialAd.setFullScreenContentCallback(new FullScreenContentCallback() {
                    @Override
                    public void onAdDismissedFullScreenContent() {
                        // Called when fullscreen content is dismissed.
                        SaveView();
                    }

                    @Override
                    public void onAdFailedToShowFullScreenContent(AdError adError) {
                        // Called when fullscreen content failed to show.
                        SaveView();
                    }

                    @Override
                    public void onAdShowedFullScreenContent() {
                        // Called when fullscreen content is shown.
                        // Make sure to set your reference to null so you don't
                        // show it a second time.
                        mInterstitialAd = null;
                    }

                });
            } else {
                SaveView();
//                if (!Helper.isPremium())
//                    initInterstitialAd();
            }
        });
        this.imageViewAddSticker = findViewById(R.id.imageViewAddSticker);
        this.imageViewAddSticker.setVisibility(View.GONE);
        this.imageViewAddSticker.setOnClickListener(view -> {
            imageViewAddSticker.setVisibility(View.GONE);
            linear_layout_wrapper_sticker_list.setVisibility(View.VISIBLE);
        });

        PolishStickerIcons quShotStickerIconClose = new PolishStickerIcons(ContextCompat.getDrawable(this, R.drawable.ic_outline_close), 0, PolishStickerIcons.DELETE);
        quShotStickerIconClose.setIconEvent(new DeleteIconEvent());
        PolishStickerIcons quShotStickerIconScale = new PolishStickerIcons(ContextCompat.getDrawable(this, R.drawable.ic_outline_scale), 3, PolishStickerIcons.SCALE);
        quShotStickerIconScale.setIconEvent(new ZoomIconEvent());
        PolishStickerIcons quShotStickerIconFlip = new PolishStickerIcons(ContextCompat.getDrawable(this, R.drawable.ic_outline_flip), 1, PolishStickerIcons.FLIP);
        quShotStickerIconFlip.setIconEvent(new FlipHorizontallyEvent());
        PolishStickerIcons quShotStickerIconCenter = new PolishStickerIcons(ContextCompat.getDrawable(this, R.drawable.ic_outline_center), 2, PolishStickerIcons.ALIGN);
        quShotStickerIconCenter.setIconEvent(new AlignHorizontallyEvent());
        PolishStickerIcons quShotStickerIconRotate = new PolishStickerIcons(ContextCompat.getDrawable(this, R.drawable.ic_outline_rotate), 3, PolishStickerIcons.ROTATE);
        quShotStickerIconRotate.setIconEvent(new ZoomIconEvent());
        PolishStickerIcons quShotStickerIconEdit = new PolishStickerIcons(ContextCompat.getDrawable(this, R.drawable.ic_outline_edit), 1, PolishStickerIcons.EDIT);
        quShotStickerIconEdit.setIconEvent(new EditTextIconEvent());
        CollageActivity.this.queShotGridView.setIcons(Arrays.asList(new PolishStickerIcons[]{quShotStickerIconClose, quShotStickerIconScale, quShotStickerIconFlip, quShotStickerIconEdit, quShotStickerIconRotate, quShotStickerIconCenter}));
        CollageActivity.this.queShotGridView.setConstrained(true);
        CollageActivity.this.queShotGridView.setOnStickerOperationListener(this.onStickerOperationListener);
        stickerViewPager.setAdapter(new PagerAdapter() {
            public int getCount() {
                return 23;
            }

            public boolean isViewFromObject(@NonNull View view, @NonNull Object obj) {
                return view.equals(obj);
            }

            @Override
            public void destroyItem(@NonNull @NotNull ViewGroup container, int position, @NonNull @NotNull Object object) {
                (container).removeView((View) object);

            }

            @NonNull
            public Object instantiateItem(@NonNull ViewGroup viewGroup, int i) {
                View inflate = LayoutInflater.from(CollageActivity.this.getBaseContext()).inflate(R.layout.list_sticker, null, false);
                RecyclerView recycler_view_sticker = inflate.findViewById(R.id.recyclerViewSticker);
                recycler_view_sticker.setHasFixedSize(true);
                recycler_view_sticker.setLayoutManager(new GridLayoutManager(CollageActivity.this.getApplicationContext(), 7));
                switch (i) {
                    case 0:
                        recycler_view_sticker.setAdapter(new StickerAdapter(CollageActivity.this.getApplicationContext(), StickerFileAsset.bubbleList(), i, CollageActivity.this));
                        break;
                    case 1:
                        recycler_view_sticker.setAdapter(new StickerAdapter(CollageActivity.this.getApplicationContext(), StickerFileAsset.cartoonList(), i, CollageActivity.this));
                        break;
                    case 2:
                        recycler_view_sticker.setAdapter(new StickerAdapter(CollageActivity.this.getApplicationContext(), StickerFileAsset.childList(), i, CollageActivity.this));
                        break;
                    case 3:
                        recycler_view_sticker.setAdapter(new StickerAdapter(CollageActivity.this.getApplicationContext(), StickerFileAsset.flowerList(), i, CollageActivity.this));
                        break;
                    case 4:
                        recycler_view_sticker.setAdapter(new StickerAdapter(CollageActivity.this.getApplicationContext(), StickerFileAsset.amojiList(), i, CollageActivity.this));
                        break;
                    case 5:
                        recycler_view_sticker.setAdapter(new StickerAdapter(CollageActivity.this.getApplicationContext(), StickerFileAsset.deliciousList(), i, CollageActivity.this));
                        break;
                    case 6:
                        recycler_view_sticker.setAdapter(new StickerAdapter(CollageActivity.this.getApplicationContext(), StickerFileAsset.newyearList(), i, CollageActivity.this));
                        break;
                    case 7:
                        recycler_view_sticker.setAdapter(new StickerAdapter(CollageActivity.this.getApplicationContext(), StickerFileAsset.popularList(), i, CollageActivity.this));
                        break;
                    case 8:
                        recycler_view_sticker.setAdapter(new StickerAdapter(CollageActivity.this.getApplicationContext(), StickerFileAsset.emojList(), i, CollageActivity.this));
                        break;
                    case 9:
                        recycler_view_sticker.setAdapter(new StickerAdapter(CollageActivity.this.getApplicationContext(), StickerFileAsset.rageList(), i, CollageActivity.this));
                        break;
                    case 10:
                        recycler_view_sticker.setAdapter(new StickerAdapter(CollageActivity.this.getApplicationContext(), StickerFileAsset.christmasList(), i, CollageActivity.this));
                        break;
                    case 11:
                        recycler_view_sticker.setAdapter(new StickerAdapter(CollageActivity.this.getApplicationContext(), StickerFileAsset.unicornList(), i, CollageActivity.this));
                        break;
                    case 12:
                        recycler_view_sticker.setAdapter(new StickerAdapter(CollageActivity.this.getApplicationContext(), StickerFileAsset.stickerList(), i, CollageActivity.this));
                        break;
                    case 13:
                        recycler_view_sticker.setAdapter(new StickerAdapter(CollageActivity.this.getApplicationContext(), StickerFileAsset.plantList(), i, CollageActivity.this));
                        break;
                    case 14:
                        recycler_view_sticker.setAdapter(new StickerAdapter(CollageActivity.this.getApplicationContext(), StickerFileAsset.birthdayList(), i, CollageActivity.this));
                        break;
                    case 15:
                        recycler_view_sticker.setAdapter(new StickerAdapter(CollageActivity.this.getApplicationContext(), StickerFileAsset.lovedayList(), i, CollageActivity.this));
                        break;
                    case 16:
                        recycler_view_sticker.setAdapter(new StickerAdapter(CollageActivity.this.getApplicationContext(), StickerFileAsset.chickenList(), i, CollageActivity.this));
                        break;
                    case 17:
                        recycler_view_sticker.setAdapter(new StickerAdapter(CollageActivity.this.getApplicationContext(), StickerFileAsset.textneonList(), i, CollageActivity.this));
                        break;
                    case 18:
                        recycler_view_sticker.setAdapter(new StickerAdapter(CollageActivity.this.getApplicationContext(), StickerFileAsset.thuglifeList(), i, CollageActivity.this));
                        break;
                    case 19:
                        recycler_view_sticker.setAdapter(new StickerAdapter(CollageActivity.this.getApplicationContext(), StickerFileAsset.sweetList(), i, CollageActivity.this));
                        break;
                    case 20:
                        recycler_view_sticker.setAdapter(new StickerAdapter(CollageActivity.this.getApplicationContext(), StickerFileAsset.celebrateList(), i, CollageActivity.this));
                        break;
                    case 21:
                        recycler_view_sticker.setAdapter(new StickerAdapter(CollageActivity.this.getApplicationContext(), StickerFileAsset.happyList(), i, CollageActivity.this));
                        break;
                    case 22:
                        recycler_view_sticker.setAdapter(new StickerAdapter(CollageActivity.this.getApplicationContext(), StickerFileAsset.textcolorList(), i, CollageActivity.this));
                        break;

                }
                viewGroup.addView(inflate);
                return inflate;
            }
        });
        RecyclerTabLayout recycler_tab_layout = findViewById(R.id.recycler_tab_layout);
        recycler_tab_layout.setUpWithAdapter(new StickersTabAdapter(stickerViewPager, getApplicationContext()));
        recycler_tab_layout.setPositionThreshold(0.5f);
        recycler_tab_layout.setBackgroundColor(ContextCompat.getColor(this, R.color.grey_200));

        Preference.setKeyboard(getApplicationContext(), 0);
        this.keyboardHeightProvider = new KeyboardHeightProvider(this);
        this.keyboardHeightProvider.addKeyboardListener(i -> {
            if (i <= 0) {
                Preference.setHeightOfNotch(getApplicationContext(), -i);
            } else if (addTextFragment != null) {
                addTextFragment.updateAddTextBottomToolbarHeight(Preference.getHeightOfNotch(getApplicationContext()) + i);
                Preference.setKeyboard(getApplicationContext(), i + Preference.getHeightOfNotch(getApplicationContext()));
            }
        });

        setLoading(false);
        this.constraint_layout_change_background = findViewById(R.id.constrant_layout_change_background);
        this.constraint_layout_collage_layout = findViewById(R.id.constraint_layout_collage_layout);
        this.currentBackgroundState = new CollageBackgroundAdapter.SquareView(Color.parseColor("#ffffff"), "", true);
        this.recycler_view_color = findViewById(R.id.recycler_view_color);
        this.recycler_view_color.setLayoutManager(new LinearLayoutManager(getApplicationContext(), RecyclerView.HORIZONTAL, false));
        this.recycler_view_color.setHasFixedSize(true);
        this.recycler_view_color.setAdapter(new CollageColorAdapter(getApplicationContext(), this));
        this.recycler_view_gradient = findViewById(R.id.recycler_view_gradient);
        this.recycler_view_gradient.setLayoutManager(new LinearLayoutManager(getApplicationContext(), RecyclerView.HORIZONTAL, false));
        this.recycler_view_gradient.setHasFixedSize(true);
        this.recycler_view_gradient.setAdapter(new CollageBackgroundAdapter(getApplicationContext(), (CollageBackgroundAdapter.BackgroundGridListener) this, true));
        this.recycler_view_blur = findViewById(R.id.recycler_view_blur);
        this.recycler_view_blur.setLayoutManager(new LinearLayoutManager(getApplicationContext(), RecyclerView.HORIZONTAL, false));
        this.recycler_view_blur.setHasFixedSize(true);
        this.recycler_view_blur.setAdapter(new CollageBackgroundAdapter(getApplicationContext(), (CollageBackgroundAdapter.BackgroundGridListener) this, true));
        Display defaultDisplay = getWindowManager().getDefaultDisplay();
        Point point = new Point();
        defaultDisplay.getSize(point);
        ConstraintLayout.LayoutParams layoutParams = (ConstraintLayout.LayoutParams) CollageActivity.this.queShotGridView.getLayoutParams();
        layoutParams.height = point.x;
        layoutParams.width = point.x;
        CollageActivity.this.queShotGridView.setLayoutParams(layoutParams);
        this.aspectRatio = new AspectRatio(1, 1);
        CollageActivity.this.queShotGridView.setAspectRatio(new AspectRatio(1, 1));
        this.moduleToolsId = Module.NONE;
        CGENativeLibrary.setLoadImageCallback(this.loadImageCallback, (Object) null);

        this.recyclerViewToolsCollage.setAlpha(0.0f);
        this.constraint_layout_collage_layout.post(() -> {
            slideDown(recyclerViewToolsCollage);
        });
        new Handler().postDelayed(() -> {
            recyclerViewToolsCollage.setAlpha(1.0f);
        }, 1000);

    }

    ActivityResultLauncher<Intent> paymentResultLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK) {
                    // There are no request codes
                    /*if(recyclerViewFilter!=null)recyclerViewFilter.getAdapter().notifyDataSetChanged();
                    if(recycler_view_color!=null)recycler_view_color.getAdapter().notifyDataSetChanged();
                    if(recycler_view_collage!=null)recycler_view_collage.getAdapter().notifyDataSetChanged();*/

                    recyclerViewTools.setVisibility(View.VISIBLE);
                    adView = findViewById(R.id.adView);
                    adView.setVisibility(View.GONE);
                    mInterstitialAd = null;
                }
            });

    private void SaveView() {
        if (PermissionsUtils.checkWriteStoragePermission(CollageActivity.this)) {
            Bitmap createBitmap = SaveFileUtils.createBitmap(CollageActivity.this.queShotGridView, 1920);
            Bitmap createBitmap2 = CollageActivity.this.queShotGridView.createBitmap();
            new SaveCollageAsFile().execute(new Bitmap[]{createBitmap, createBitmap2});
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        try {
            CollageActivity.this.queShotGridView.reset();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void onPause() {
        super.onPause();
        this.keyboardHeightProvider.onPause();
    }

    public void onResume() {
        super.onResume();
        this.keyboardHeightProvider.onResume();
        checkData();
    }

    public void slideDown(View view) {
        ObjectAnimator.ofFloat(view, "translationY", 0.0f, (float) view.getHeight()).start();
    }

    public void slideUp(View view) {
        ObjectAnimator.ofFloat(view, "translationY", new float[]{(float) view.getHeight(), 0.0f}).start();
    }

    private void openTextFragment() {
        this.addTextFragment = TextFragment.show(this);
        this.textEditor = new TextFragment.TextEditor() {
            public void onDone(PolishText addTextProperties, int mTextAlign) {
                Log.d("align", "onDone: "+mTextAlign);

                CollageActivity.this.queShotGridView.addSticker(
                        new PolishTextView(CollageActivity.this.getApplicationContext(),
                                addTextProperties),
                        mTextAlign);
            }

            public void onBackButton() {
                if (CollageActivity.this.queShotGridView.getStickers().isEmpty()) {
                    CollageActivity.this.onBackPressed();
                }
            }
        };
        this.addTextFragment.setOnTextEditorListener(this.textEditor);
    }


    @SuppressLint("NonConstantResourceId")
    public View.OnClickListener onClickListener = view -> {
        switch (view.getId()) {
            case R.id.imageViewClosebackground:
            case R.id.imageViewCloseFilter:
            case R.id.imageViewCloseLayer:
            case R.id.image_view_close_sticker:
            case R.id.imageViewCloseText:
                CollageActivity.this.setVisibleSave();
                CollageActivity.this.onBackPressed();
                return;
            case R.id.imageViewSavebackground:
                setGuideLineTools();
                CollageActivity.this.recyclerViewTools.setVisibility(View.VISIBLE);
                CollageActivity.this.constraint_layout_change_background.setVisibility(View.GONE);
                CollageActivity.this.recyclerViewToolsCollage.setVisibility(View.VISIBLE);
                CollageActivity.this.setVisibleSave();
                CollageActivity.this.queShotGridView.setLocked(true);
                CollageActivity.this.queShotGridView.setTouchEnable(true);
                if (CollageActivity.this.queShotGridView.getBackgroundResourceMode() == 0) {
                    CollageActivity.this.currentBackgroundState.isColor = true;
                    CollageActivity.this.currentBackgroundState.isBitmap = false;
                    CollageActivity.this.currentBackgroundState.drawableId = ((ColorDrawable) CollageActivity.this.queShotGridView.getBackground()).getColor();
                    CollageActivity.this.currentBackgroundState.drawable = null;
                } else if (CollageActivity.this.queShotGridView.getBackgroundResourceMode() == 1) {
                    CollageActivity.this.currentBackgroundState.isColor = false;
                    CollageActivity.this.currentBackgroundState.isBitmap = false;
                    CollageActivity.this.currentBackgroundState.drawable = CollageActivity.this.queShotGridView.getBackground();
                } else {
                    CollageActivity.this.currentBackgroundState.isColor = false;
                    CollageActivity.this.currentBackgroundState.isBitmap = true;
                    CollageActivity.this.currentBackgroundState.drawable = CollageActivity.this.queShotGridView.getBackground();
                }
                CollageActivity.this.moduleToolsId = Module.NONE;
                return;
            case R.id.imageViewSaveFilter:
                setGuideLineTools();
                CollageActivity.this.recyclerViewTools.setVisibility(View.VISIBLE);
                CollageActivity.this.constraint_layout_filter_layout.setVisibility(View.GONE);
                CollageActivity.this.recyclerViewToolsCollage.setVisibility(View.VISIBLE);
                CollageActivity.this.moduleToolsId = Module.NONE;
                return;
            case R.id.imageViewSaveText:
                setGuideLineTools();
                CollageActivity.this.recyclerViewTools.setVisibility(View.VISIBLE);
                CollageActivity.this.constraintLayoutAddText.setVisibility(View.GONE);
                CollageActivity.this.constraintLayoutSaveText.setVisibility(View.GONE);
                CollageActivity.this.queShotGridView.setHandlingSticker(null);
                CollageActivity.this.queShotGridView.setLocked(true);
                CollageActivity.this.relativeLayoutAddText.setVisibility(View.GONE);
                setVisibleSave();
                this.moduleToolsId = Module.NONE;
                return;
            case R.id.imageViewSaveLayer:
                setGuideLineTools();
                CollageActivity.this.recyclerViewTools.setVisibility(View.VISIBLE);
                CollageActivity.this.constrant_layout_change_Layout.setVisibility(View.GONE);
                CollageActivity.this.setVisibleSave();
                CollageActivity.this.recyclerViewToolsCollage.setVisibility(View.VISIBLE);
                CollageActivity.this.queShotLayout = CollageActivity.this.queShotGridView.getQueShotLayout();
                CollageActivity.this.BorderRadius = CollageActivity.this.queShotGridView.getCollageRadian();
                CollageActivity.this.Padding = CollageActivity.this.queShotGridView.getCollagePadding();
                CollageActivity.this.queShotGridView.setLocked(true);
                CollageActivity.this.queShotGridView.setTouchEnable(true);
                CollageActivity.this.aspectRatio = CollageActivity.this.queShotGridView.getAspectRatio();
                CollageActivity.this.moduleToolsId = Module.NONE;
                return;
            case R.id.image_view_save_sticker:
                setGuideLineTools();
                CollageActivity.this.recyclerViewTools.setVisibility(View.VISIBLE);
                CollageActivity.this.constraint_layout_sticker.setVisibility(View.GONE);
                CollageActivity.this.constraintLayoutSaveSticker.setVisibility(View.GONE);
                CollageActivity.this.queShotGridView.setHandlingSticker(null);
                CollageActivity.this.seekbarSticker.setVisibility(View.GONE);
                CollageActivity.this.imageViewAddSticker.setVisibility(View.GONE);
                CollageActivity.this.linear_layout_wrapper_sticker_list.setVisibility(View.VISIBLE);
                CollageActivity.this.setVisibleSave();
                CollageActivity.this.queShotGridView.setLocked(true);
                CollageActivity.this.queShotGridView.setTouchEnable(true);
                CollageActivity.this.moduleToolsId = Module.NONE;

                CollageActivity.this.linear_layout_wrapper_sticker_list.setVisibility(View.VISIBLE);
                CollageActivity.this.recyclerViewToolsCollage.setVisibility(View.VISIBLE);
                setVisibleSave();
                return;
            default:
        }
    };


    public SeekBar.OnSeekBarChangeListener onSeekBarChangeListener = new SeekBar.OnSeekBarChangeListener() {
        public void onStartTrackingTouch(SeekBar seekBar) {
        }

        public void onStopTrackingTouch(SeekBar seekBar) {
        }

        public void onProgressChanged(SeekBar seekBar, int i, boolean z) {
            switch (seekBar.getId()) {
                case R.id.seekbar_border:
                    CollageActivity.this.queShotGridView.setCollagePadding((float) i);
                    String valuePadding = String.valueOf(i);
                    textViewSeekBarPadding.setText(valuePadding);
                    break;
                case R.id.seekbar_radius:
                    CollageActivity.this.queShotGridView.setCollageRadian((float) i);
                    String valueRadius = String.valueOf(i);
                    textViewSeekBarRadius.setText(valueRadius);
                    break;
            }
            CollageActivity.this.queShotGridView.invalidate();
        }
    };
    PolishStickerView.OnStickerOperationListener onStickerOperationListener = new PolishStickerView.OnStickerOperationListener() {
        public void onStickerDrag(@NonNull Sticker sticker) {
        }

        public void onStickerFlip(@NonNull Sticker sticker) {
        }

        public void onStickerTouchedDown(@NonNull Sticker sticker) {
        }

        public void onStickerZoom(@NonNull Sticker sticker) {
        }

        public void onTouchDownBeauty(float f, float f2) {
        }

        public void onTouchDragBeauty(float f, float f2) {
        }

        public void onTouchUpBeauty(float f, float f2) {
        }

        public void onAddSticker(@NonNull Sticker sticker) {
            CollageActivity.this.seekbarSticker.setVisibility(View.VISIBLE);
            CollageActivity.this.seekbarSticker.setProgress(sticker.getAlpha());
        }

        public void onStickerSelected(@NonNull Sticker sticker) {
            CollageActivity.this.seekbarSticker.setVisibility(View.VISIBLE);
            CollageActivity.this.seekbarSticker.setProgress(sticker.getAlpha());
        }

        public void onStickerDeleted(@NonNull Sticker sticker) {
            CollageActivity.this.seekbarSticker.setVisibility(View.GONE);
        }

        public void onStickerTouchOutside() {
            CollageActivity.this.seekbarSticker.setVisibility(View.GONE);
        }

        public void onStickerDoubleTap(@NonNull Sticker sticker) {
            if (sticker instanceof PolishTextView) {
                sticker.setShow(false);
                CollageActivity.this.queShotGridView.setHandlingSticker(null);
                CollageActivity.this.addTextFragment = TextFragment.show(CollageActivity.this, ((PolishTextView) sticker).getPolishText());
                CollageActivity.this.textEditor = new TextFragment.TextEditor() {
                    public void onDone(PolishText addTextProperties, int mTextAlign) {
                        CollageActivity.this.queShotGridView.getStickers().remove(CollageActivity.this.queShotGridView.getLastHandlingSticker());
                        CollageActivity.this.queShotGridView.addSticker(new PolishTextView(CollageActivity.this, addTextProperties), mTextAlign);
                    }

                    public void onBackButton() {
                        CollageActivity.this.queShotGridView.showLastHandlingSticker();
                    }
                };
                CollageActivity.this.addTextFragment.setOnTextEditorListener(CollageActivity.this.textEditor);
            }
        }
    };


    public static CollageActivity getQueShotGridActivityInstance() {
        return QueShotGridActivityInstance;
    }

    public void isPermissionGranted(boolean z, String str) {
        if (z) {
            Bitmap createBitmap = SaveFileUtils.createBitmap(CollageActivity.this.queShotGridView, 1920);
            Bitmap createBitmap2 = CollageActivity.this.queShotGridView.createBitmap();
            new SaveCollageAsFile().execute(createBitmap, createBitmap2);
        }
    }

    public CGENativeLibrary.LoadImageCallback loadImageCallback = new CGENativeLibrary.LoadImageCallback() {
        public Bitmap loadImage(String string, Object object) {
            try {
                return BitmapFactory.decodeStream(CollageActivity.this.getAssets().open(string));
            } catch (IOException ioException) {
                return null;
            }
        }

        public void loadImageOK(Bitmap bitmap, Object object) {
            bitmap.recycle();
        }
    };

    public void setBackgroundColor() {
        this.recycler_view_color.scrollToPosition(0);
        ((CollageColorAdapter) this.recycler_view_color.getAdapter()).setSelectedIndex(-1);
        CollageActivity.this.recycler_view_color.getAdapter().notifyDataSetChanged();
        CollageActivity.this.recycler_view_color.setVisibility(View.VISIBLE);
        CollageActivity.this.recycler_view_gradient.setVisibility(View.GONE);
        CollageActivity.this.recycler_view_blur.setVisibility(View.GONE);
        CollageActivity.this.textViewListColor.setTextColor(ContextCompat.getColor(this, R.color.icon_active_color));
        CollageActivity.this.textViewListGradient.setTextColor(ContextCompat.getColor(this, R.color.grayText));
        CollageActivity.this.textViewListBlur.setTextColor(ContextCompat.getColor(this, R.color.grayText));
        CollageActivity.this.viewColor.setVisibility(View.VISIBLE);
        CollageActivity.this.viewGradient.setVisibility(View.INVISIBLE);
        CollageActivity.this.viewBlur.setVisibility(View.INVISIBLE);
    }

    public void setBackgroundGradient() {
        this.recycler_view_gradient.scrollToPosition(0);
        ((CollageBackgroundAdapter) this.recycler_view_gradient.getAdapter()).setSelectedIndex(-1);
        CollageActivity.this.recycler_view_gradient.getAdapter().notifyDataSetChanged();
        CollageActivity.this.recycler_view_color.setVisibility(View.GONE);
        CollageActivity.this.recycler_view_gradient.setVisibility(View.VISIBLE);
        CollageActivity.this.recycler_view_blur.setVisibility(View.GONE);
        CollageActivity.this.textViewListColor.setTextColor(ContextCompat.getColor(this, R.color.grayText));
        CollageActivity.this.textViewListGradient.setTextColor(ContextCompat.getColor(this, R.color.icon_active_color));
        CollageActivity.this.textViewListBlur.setTextColor(ContextCompat.getColor(this, R.color.grayText));
        CollageActivity.this.viewColor.setVisibility(View.INVISIBLE);
        CollageActivity.this.viewGradient.setVisibility(View.VISIBLE);
        CollageActivity.this.viewBlur.setVisibility(View.INVISIBLE);
    }

    public void selectBackgroundBlur() {
        ArrayList arrayList = new ArrayList();
        for (PolishGrid drawable : CollageActivity.this.queShotGridView.getQueShotGrids()) {
            arrayList.add(drawable.getDrawable());
        }
        CollageBackgroundAdapter backgroundGridAdapter = new CollageBackgroundAdapter(getApplicationContext(), this, (List<Drawable>) arrayList);
        backgroundGridAdapter.setSelectedIndex(-1);
        CollageActivity.this.recycler_view_blur.setAdapter(backgroundGridAdapter);
        CollageActivity.this.recycler_view_color.setVisibility(View.GONE);
        CollageActivity.this.recycler_view_gradient.setVisibility(View.GONE);
        CollageActivity.this.recycler_view_blur.setVisibility(View.VISIBLE);
        CollageActivity.this.textViewListColor.setTextColor(ContextCompat.getColor(this, R.color.grayText));
        CollageActivity.this.textViewListGradient.setTextColor(ContextCompat.getColor(this, R.color.grayText));
        CollageActivity.this.textViewListBlur.setTextColor(ContextCompat.getColor(this, R.color.icon_active_color));
        CollageActivity.this.viewColor.setVisibility(View.INVISIBLE);
        CollageActivity.this.viewGradient.setVisibility(View.INVISIBLE);
        CollageActivity.this.viewBlur.setVisibility(View.VISIBLE);
    }

    public void setLayer() {
        CollageActivity.this.recycler_view_collage.setVisibility(View.VISIBLE);
        CollageActivity.this.recycler_view_ratio.setVisibility(View.GONE);
        CollageActivity.this.linearLayoutBorder.setVisibility(View.GONE);
        CollageActivity.this.textViewListLayer.setTextColor(ContextCompat.getColor(this, R.color.icon_active_color));
        CollageActivity.this.textViewListBorder.setTextColor(ContextCompat.getColor(this, R.color.grayText));
        CollageActivity.this.textViewListRatio.setTextColor(ContextCompat.getColor(this, R.color.grayText));
        CollageActivity.this.viewCollage.setVisibility(View.VISIBLE);
        CollageActivity.this.viewBorder.setVisibility(View.INVISIBLE);
        CollageActivity.this.viewRatio.setVisibility(View.INVISIBLE);
    }

    public void setBorder() {
        CollageActivity.this.recycler_view_collage.setVisibility(View.GONE);
        CollageActivity.this.recycler_view_ratio.setVisibility(View.GONE);
        CollageActivity.this.linearLayoutBorder.setVisibility(View.VISIBLE);
        CollageActivity.this.textViewListLayer.setTextColor(ContextCompat.getColor(this, R.color.grayText));
        CollageActivity.this.textViewListBorder.setTextColor(ContextCompat.getColor(this, R.color.icon_active_color));
        CollageActivity.this.textViewListRatio.setTextColor(ContextCompat.getColor(this, R.color.grayText));
        CollageActivity.this.viewCollage.setVisibility(View.INVISIBLE);
        CollageActivity.this.viewBorder.setVisibility(View.VISIBLE);
        CollageActivity.this.viewRatio.setVisibility(View.INVISIBLE);
        CollageActivity.this.seekBarPadding.setProgress((int) CollageActivity.this.queShotGridView.getCollagePadding());
        CollageActivity.this.seekBarRadius.setProgress((int) CollageActivity.this.queShotGridView.getCollageRadian());

    }

    public void setRatio() {
        CollageActivity.this.recycler_view_collage.setVisibility(View.GONE);
        CollageActivity.this.recycler_view_ratio.setVisibility(View.VISIBLE);
        CollageActivity.this.linearLayoutBorder.setVisibility(View.GONE);
        CollageActivity.this.textViewListLayer.setTextColor(ContextCompat.getColor(this, R.color.grayText));
        CollageActivity.this.textViewListBorder.setTextColor(ContextCompat.getColor(this, R.color.grayText));
        CollageActivity.this.textViewListRatio.setTextColor(ContextCompat.getColor(this, R.color.icon_active_color));
        CollageActivity.this.viewCollage.setVisibility(View.INVISIBLE);
        CollageActivity.this.viewBorder.setVisibility(View.INVISIBLE);
        CollageActivity.this.viewRatio.setVisibility(View.VISIBLE);

    }

    public void onToolSelected(Module module) {
        this.moduleToolsId = module;
        switch (module) {
            case LAYER:
                setLayer();
                setGuideLine();
                CollageActivity.this.constrant_layout_change_Layout.setVisibility(View.VISIBLE);
                CollageActivity.this.recyclerViewTools.setVisibility(View.GONE);
                CollageActivity.this.recyclerViewToolsCollage.setVisibility(View.GONE);
                CollageActivity.this.queShotLayout = CollageActivity.this.queShotGridView.getQueShotLayout();
                CollageActivity.this.aspectRatio = CollageActivity.this.queShotGridView.getAspectRatio();
                CollageActivity.this.BorderRadius = CollageActivity.this.queShotGridView.getCollageRadian();
                CollageActivity.this.Padding = CollageActivity.this.queShotGridView.getCollagePadding();
                CollageActivity.this.recycler_view_collage.scrollToPosition(0);
                ((GridAdapter) this.recycler_view_collage.getAdapter()).setSelectedIndex(-1);
                CollageActivity.this.recycler_view_collage.getAdapter().notifyDataSetChanged();
                CollageActivity.this.recycler_view_ratio.scrollToPosition(0);
                ((AspectAdapter) this.recycler_view_ratio.getAdapter()).setLastSelectedView(-1);
                CollageActivity.this.recycler_view_ratio.getAdapter().notifyDataSetChanged();
                CollageActivity.this.queShotGridView.setLocked(false);
                CollageActivity.this.queShotGridView.setTouchEnable(false);
                setGoneSave();
                return;
            case PADDING:
                setBorder();
                setGuideLine();
                CollageActivity.this.constrant_layout_change_Layout.setVisibility(View.VISIBLE);
                CollageActivity.this.recyclerViewTools.setVisibility(View.GONE);
                CollageActivity.this.recyclerViewToolsCollage.setVisibility(View.GONE);
                CollageActivity.this.queShotLayout = CollageActivity.this.queShotGridView.getQueShotLayout();
                CollageActivity.this.aspectRatio = CollageActivity.this.queShotGridView.getAspectRatio();
                CollageActivity.this.BorderRadius = CollageActivity.this.queShotGridView.getCollageRadian();
                CollageActivity.this.Padding = CollageActivity.this.queShotGridView.getCollagePadding();
                CollageActivity.this.recycler_view_collage.scrollToPosition(0);
                ((GridAdapter) this.recycler_view_collage.getAdapter()).setSelectedIndex(-1);
                CollageActivity.this.recycler_view_collage.getAdapter().notifyDataSetChanged();
                CollageActivity.this.recycler_view_ratio.scrollToPosition(0);
                ((AspectAdapter) this.recycler_view_ratio.getAdapter()).setLastSelectedView(-1);
                CollageActivity.this.recycler_view_ratio.getAdapter().notifyDataSetChanged();
                CollageActivity.this.queShotGridView.setLocked(false);
                CollageActivity.this.queShotGridView.setTouchEnable(false);
                setGoneSave();
                return;
            case RATIO:
                setRatio();
                setGuideLine();
                CollageActivity.this.constrant_layout_change_Layout.setVisibility(View.VISIBLE);
                CollageActivity.this.recyclerViewTools.setVisibility(View.GONE);
                CollageActivity.this.recyclerViewToolsCollage.setVisibility(View.GONE);
                CollageActivity.this.queShotLayout = CollageActivity.this.queShotGridView.getQueShotLayout();
                CollageActivity.this.aspectRatio = CollageActivity.this.queShotGridView.getAspectRatio();
                CollageActivity.this.BorderRadius = CollageActivity.this.queShotGridView.getCollageRadian();
                CollageActivity.this.Padding = CollageActivity.this.queShotGridView.getCollagePadding();
                CollageActivity.this.recycler_view_collage.scrollToPosition(0);
                ((GridAdapter) this.recycler_view_collage.getAdapter()).setSelectedIndex(-1);
                CollageActivity.this.recycler_view_collage.getAdapter().notifyDataSetChanged();
                CollageActivity.this.recycler_view_ratio.scrollToPosition(0);
                ((AspectAdapter) this.recycler_view_ratio.getAdapter()).setLastSelectedView(-1);
                this.recycler_view_ratio.getAdapter().notifyDataSetChanged();
                CollageActivity.this.queShotGridView.setLocked(false);
                CollageActivity.this.queShotGridView.setTouchEnable(false);
                setGoneSave();
                return;
            case FILTER:
                if (this.drawableList.isEmpty()) {
                    for (PolishGrid drawable : CollageActivity.this.queShotGridView.getQueShotGrids()) {
                        CollageActivity.this.drawableList.add(drawable.getDrawable());
                    }
                }
                new allFilters().execute();
                setGoneSave();
                return;
            case TEXT:
                CollageActivity.this.queShotGridView.setTouchEnable(false);
                setGoneSave();
                setGuideLine();
                CollageActivity.this.queShotGridView.setLocked(false);
                openTextFragment();
                CollageActivity.this.constraintLayoutAddText.setVisibility(View.VISIBLE);
                CollageActivity.this.recyclerViewTools.setVisibility(View.GONE);
                CollageActivity.this.constraintLayoutSaveText.setVisibility(View.VISIBLE);
                CollageActivity.this.relativeLayoutAddText.setVisibility(View.VISIBLE);
                return;
            case STICKER:
                setGuideLine();
                CollageActivity.this.constraint_layout_sticker.setVisibility(View.VISIBLE);
                CollageActivity.this.recyclerViewTools.setVisibility(View.GONE);
                CollageActivity.this.constraintLayoutSaveSticker.setVisibility(View.VISIBLE);
                CollageActivity.this.recyclerViewToolsCollage.setVisibility(View.GONE);
                CollageActivity.this.queShotGridView.updateLayout(this.queShotLayout);
                CollageActivity.this.queShotGridView.setCollagePadding(this.Padding);
                CollageActivity.this.queShotGridView.setCollageRadian(this.BorderRadius);
                getWindowManager().getDefaultDisplay().getSize(new Point());
                onNewAspectRatioSelected(this.aspectRatio);
                CollageActivity.this.queShotGridView.setAspectRatio(this.aspectRatio);
                for (int i = 0; i < this.drawableList.size(); i++) {
                    CollageActivity.this.queShotGridView.getQueShotGrids().get(i).setDrawable(this.drawableList.get(i));
                }
                CollageActivity.this.queShotGridView.invalidate();
                if (CollageActivity.this.currentBackgroundState.isColor) {
                    CollageActivity.this.queShotGridView.setBackgroundResourceMode(0);
                    CollageActivity.this.queShotGridView.setBackgroundColor(this.currentBackgroundState.drawableId);
                } else {
                    CollageActivity.this.queShotGridView.setBackgroundResourceMode(1);
                    if (this.currentBackgroundState.drawable != null) {
                        CollageActivity.this.queShotGridView.setBackground(this.currentBackgroundState.drawable);
                    } else {
                        CollageActivity.this.queShotGridView.setBackgroundResource(this.currentBackgroundState.drawableId);
                    }
                }
                setGoneSave();
                CollageActivity.this.queShotGridView.setLocked(false);
                CollageActivity.this.queShotGridView.setTouchEnable(false);
                this.linear_layout_wrapper_sticker_list.setVisibility(View.VISIBLE);

                return;
            case GRADIENT:
                setGuideLine();
                CollageActivity.this.constraint_layout_change_background.setVisibility(View.VISIBLE);
                CollageActivity.this.recyclerViewTools.setVisibility(View.GONE);
                CollageActivity.this.recyclerViewToolsCollage.setVisibility(View.GONE);
                CollageActivity.this.queShotGridView.setLocked(false);
                CollageActivity.this.queShotGridView.setTouchEnable(false);
                setGoneSave();
                setBackgroundColor();
                if (CollageActivity.this.queShotGridView.getBackgroundResourceMode() == 0) {
                    CollageActivity.this.currentBackgroundState.isColor = true;
                    CollageActivity.this.currentBackgroundState.isBitmap = false;
                    CollageActivity.this.currentBackgroundState.drawableId = ((ColorDrawable) CollageActivity.this.queShotGridView.getBackground()).getColor();
                    return;
                } else if (CollageActivity.this.queShotGridView.getBackgroundResourceMode() == 2 || (CollageActivity.this.queShotGridView.getBackground() instanceof ColorDrawable)) {
                    CollageActivity.this.currentBackgroundState.isBitmap = true;
                    CollageActivity.this.currentBackgroundState.isColor = false;
                    CollageActivity.this.currentBackgroundState.drawable = CollageActivity.this.queShotGridView.getBackground();
                    return;
                } else if (CollageActivity.this.queShotGridView.getBackground() instanceof GradientDrawable) {
                    CollageActivity.this.currentBackgroundState.isBitmap = false;
                    CollageActivity.this.currentBackgroundState.isColor = false;
                    CollageActivity.this.currentBackgroundState.drawable = CollageActivity.this.queShotGridView.getBackground();
                    return;
                } else {
                    return;
                }
            default:
        }
    }

    public void loadPhoto() {
        final int i;
        final ArrayList arrayList = new ArrayList();
        if (CollageActivity.this.stringList.size() > CollageActivity.this.queShotLayout.getAreaCount()) {
            i = CollageActivity.this.queShotLayout.getAreaCount();
        } else {
            i = CollageActivity.this.stringList.size();
        }
        for (int i2 = 0; i2 < i; i2++) {
            r4 = new Target() {
                public void onBitmapFailed(Exception exc, Drawable drawable) {
                    Log.d("tag_bitmap_fail", "Bitmap Failed");
                }

                public void onPrepareLoad(Drawable drawable) {
                    Log.d("tag_bitmap_prepare", "Bitmap Prepare");

                }

                public void onBitmapLoaded(Bitmap bitmap, Picasso.LoadedFrom loadedFrom) {
                    int width = bitmap.getWidth();
                    Log.d("tag_bitmap_load", "Bitmap Loaded");
                    float f = (float) width;
                    float height = (float) bitmap.getHeight();
                    float max = Math.max(1.0f, height / f);
                    if (max > 1.0f) {
                        bitmap = Bitmap.createScaledBitmap(bitmap, (int) (f / max), (int) (height / max), false);
                    }
                    arrayList.add(bitmap);
                    if (arrayList.size() == i) {
                        if (CollageActivity.this.stringList.size() < CollageActivity.this.queShotLayout.getAreaCount()) {
                            for (int i = 0; i < CollageActivity.this.queShotLayout.getAreaCount(); i++) {
                                CollageActivity.this.queShotGridView.addQuShotCollage((Bitmap) arrayList.get(i % i));
                            }
                        } else {
                            CollageActivity.this.queShotGridView.addPieces(arrayList);
                        }
                    }
                    CollageActivity.this.targets.remove(CollageActivity.this);
                }
            };
            Picasso picasso = Picasso.get();
            picasso.load("file:///" + CollageActivity.this.stringList.get(i2)).resize(CollageActivity.this.deviceWidth, CollageActivity.this.deviceWidth).centerInside().config(Bitmap.Config.RGB_565).into(r4);

            CollageActivity.this.targets.add(r4);


        }
    }

    private void setOnBackPressDialog() {
        final Dialog dialogOnBackPressed = new Dialog(CollageActivity.this, R.style.UploadDialog);
        dialogOnBackPressed.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialogOnBackPressed.setContentView(R.layout.dialog_exit);
        dialogOnBackPressed.setCancelable(true);
        dialogOnBackPressed.show();
        this.textViewCancel = dialogOnBackPressed.findViewById(R.id.textViewCancel);
        this.textViewDiscard = dialogOnBackPressed.findViewById(R.id.textViewDiscard);

        this.textViewDiscard.setOnClickListener(view -> {
            dialogOnBackPressed.dismiss();
            CollageActivity.this.moduleToolsId = null;
            CollageActivity.this.finish();
            finish();
        });

        this.textViewCancel.setOnClickListener(view -> {
            dialogOnBackPressed.dismiss();
        });
    }

    public void setGuideLineTools() {
        ConstraintSet constraintSet = new ConstraintSet();
        constraintSet.clone(this.constraint_layout_collage_layout);
        constraintSet.connect(this.constraint_layout_wrapper_collage_view.getId(), 1, this.constraint_layout_collage_layout.getId(), 1, 0);
        constraintSet.connect(this.constraint_layout_wrapper_collage_view.getId(), 4, this.guidelineTools.getId(), 3, 0);
        constraintSet.connect(this.constraint_layout_wrapper_collage_view.getId(), 2, this.constraint_layout_collage_layout.getId(), 2, 0);
        constraintSet.applyTo(this.constraint_layout_collage_layout);
    }

    public void setGuideLine() {
        ConstraintSet constraintSet = new ConstraintSet();
        constraintSet.clone(this.constraint_layout_collage_layout);
        constraintSet.connect(this.constraint_layout_wrapper_collage_view.getId(), 1, this.constraint_layout_collage_layout.getId(), 1, 0);
        constraintSet.connect(this.constraint_layout_wrapper_collage_view.getId(), 4, this.guideline.getId(), 3, 0);
        constraintSet.connect(this.constraint_layout_wrapper_collage_view.getId(), 2, this.constraint_layout_collage_layout.getId(), 2, 0);
        constraintSet.applyTo(this.constraint_layout_collage_layout);
    }

    public void setGoneSave() {
        this.constraint_save_control.setVisibility(View.GONE);
    }

    public void setVisibleSave() {
        this.constraint_save_control.setVisibility(View.VISIBLE);
    }

    public void onBackPressed() {
        if (this.moduleToolsId == null) {
            super.onBackPressed();
            return;
        }
        try {
            switch (this.moduleToolsId) {
                case PADDING:
                case RATIO:
                case LAYER:
                    setGuideLineTools();
                    this.recyclerViewTools.setVisibility(View.VISIBLE);
                    this.constrant_layout_change_Layout.setVisibility(View.GONE);
                    this.recyclerViewToolsCollage.setVisibility(View.VISIBLE);
                    setVisibleSave();
                    CollageActivity.this.queShotGridView.updateLayout(this.queShotLayout);
                    CollageActivity.this.queShotGridView.setCollagePadding(this.Padding);
                    CollageActivity.this.queShotGridView.setCollageRadian(this.BorderRadius);
                    CollageActivity.this.moduleToolsId = Module.NONE;
                    getWindowManager().getDefaultDisplay().getSize(new Point());
                    onNewAspectRatioSelected(this.aspectRatio);
                    CollageActivity.this.queShotGridView.setAspectRatio(this.aspectRatio);
                    CollageActivity.this.queShotGridView.setLocked(true);
                    CollageActivity.this.queShotGridView.setTouchEnable(true);
                    return;
                case TEXT:
                    setGuideLineTools();
                    this.recyclerViewTools.setVisibility(View.VISIBLE);
                    this.constraintLayoutAddText.setVisibility(View.GONE);
                    this.constraintLayoutSaveText.setVisibility(View.GONE);
                    if (!CollageActivity.this.queShotGridView.getStickers().isEmpty()) {
                        CollageActivity.this.queShotGridView.getStickers().clear();
                        CollageActivity.this.queShotGridView.setHandlingSticker(null);
                    }
                    this.moduleToolsId = Module.NONE;
                    this.relativeLayoutAddText.setVisibility(View.GONE);
                    CollageActivity.this.queShotGridView.setHandlingSticker(null);
                    setVisibleSave();
                    CollageActivity.this.queShotGridView.setLocked(true);
                    CollageActivity.this.queShotGridView.setTouchEnable(true);
                    return;
                case FILTER:
                    setGuideLineTools();
                    this.recyclerViewTools.setVisibility(View.VISIBLE);
                    this.constraint_layout_filter_layout.setVisibility(View.GONE);
                    this.recyclerViewToolsCollage.setVisibility(View.VISIBLE);
                    CollageActivity.this.queShotGridView.setLocked(true);
                    CollageActivity.this.queShotGridView.setTouchEnable(true);
                    for (int i = 0; i < this.drawableList.size(); i++) {
                        CollageActivity.this.queShotGridView.getQueShotGrids().get(i).setDrawable(this.drawableList.get(i));
                    }
                    CollageActivity.this.queShotGridView.invalidate();
                    setVisibleSave();
                    this.moduleToolsId = Module.NONE;
                    return;
                case STICKER:
                    setGuideLineTools();
                    this.constraintLayoutSaveSticker.setVisibility(View.GONE);
                    if (CollageActivity.this.queShotGridView.getStickers().size() <= 0) {
                        CollageActivity.this.linear_layout_wrapper_sticker_list.setVisibility(View.VISIBLE);
                        CollageActivity.this.imageViewAddSticker.setVisibility(View.GONE);
                        CollageActivity.this.queShotGridView.setHandlingSticker((Sticker) null);
                        CollageActivity.this.recyclerViewTools.setVisibility(View.VISIBLE);
                        CollageActivity.this.constraint_layout_sticker.setVisibility(View.GONE);
                        CollageActivity.this.recyclerViewToolsCollage.setVisibility(View.VISIBLE);
                        CollageActivity.this.queShotGridView.setLocked(true);
                        this.moduleToolsId = Module.NONE;
                    } else if (this.imageViewAddSticker.getVisibility() == View.VISIBLE) {
                        CollageActivity.this.queShotGridView.getStickers().clear();
                        CollageActivity.this.imageViewAddSticker.setVisibility(View.GONE);
                        CollageActivity.this.queShotGridView.setHandlingSticker(null);
                        CollageActivity.this.linear_layout_wrapper_sticker_list.setVisibility(View.VISIBLE);
                        CollageActivity.this.recyclerViewToolsCollage.setVisibility(View.VISIBLE);
                        CollageActivity.this.recyclerViewTools.setVisibility(View.VISIBLE);
                        CollageActivity.this.constraint_layout_sticker.setVisibility(View.GONE);
                        CollageActivity.this.queShotGridView.setLocked(true);
                        CollageActivity.this.queShotGridView.setTouchEnable(true);
                        CollageActivity.this.moduleToolsId = Module.NONE;
                    } else {
                        this.linear_layout_wrapper_sticker_list.setVisibility(View.GONE);
                        this.imageViewAddSticker.setVisibility(View.VISIBLE);
                        this.recyclerViewToolsCollage.setVisibility(View.VISIBLE);
                        this.recyclerViewTools.setVisibility(View.VISIBLE);
                    }
                    this.linear_layout_wrapper_sticker_list.setVisibility(View.VISIBLE);
                    this.recyclerViewTools.setVisibility(View.VISIBLE);
                    this.constraint_layout_sticker.setVisibility(View.GONE);
                    setVisibleSave();
                    return;
                case GRADIENT:
                    setGuideLineTools();
                    this.recyclerViewTools.setVisibility(View.VISIBLE);
                    this.constraint_layout_change_background.setVisibility(View.GONE);
                    this.recyclerViewToolsCollage.setVisibility(View.VISIBLE);
                    CollageActivity.this.queShotGridView.setLocked(true);
                    CollageActivity.this.queShotGridView.setTouchEnable(true);
                    if (this.currentBackgroundState.isColor) {
                        CollageActivity.this.queShotGridView.setBackgroundResourceMode(0);
                        CollageActivity.this.queShotGridView.setBackgroundColor(this.currentBackgroundState.drawableId);
                    } else if (this.currentBackgroundState.isBitmap) {
                        CollageActivity.this.queShotGridView.setBackgroundResourceMode(2);
                        CollageActivity.this.queShotGridView.setBackground(this.currentBackgroundState.drawable);
                    } else {
                        CollageActivity.this.queShotGridView.setBackgroundResourceMode(1);
                        if (this.currentBackgroundState.drawable != null) {
                            CollageActivity.this.queShotGridView.setBackground(this.currentBackgroundState.drawable);
                        } else {
                            CollageActivity.this.queShotGridView.setBackgroundResource(this.currentBackgroundState.drawableId);
                        }
                    }
                    setVisibleSave();
                    this.moduleToolsId = Module.NONE;
                    return;
                case COLLAGE:
                    setVisibleSave();
                    setGuideLineTools();
                    this.recyclerViewTools.setVisibility(View.VISIBLE);
                    this.recyclerViewToolsCollage.setVisibility(View.GONE);
                    this.moduleToolsId = Module.NONE;
                    CollageActivity.this.queShotGridView.setQueShotGrid(null);
                    CollageActivity.this.queShotGridView.setPrevHandlingQueShotGrid(null);
                    CollageActivity.this.queShotGridView.invalidate();
                    this.moduleToolsId = Module.NONE;
                    return;
                case NONE:
                    setOnBackPressDialog();
                    return;
                default:
                    super.onBackPressed();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void onItemClick(PolishLayout puzzleLayout2, int i) {
        PolishLayout parse = PolishLayoutParser.parse(puzzleLayout2.generateInfo());
        puzzleLayout2.setRadian(CollageActivity.this.queShotGridView.getCollageRadian());
        puzzleLayout2.setPadding(CollageActivity.this.queShotGridView.getCollagePadding());
        CollageActivity.this.queShotGridView.updateLayout(parse);
    }

    public void onNewAspectRatioSelected(AspectRatio aspectRatio) {
        Display defaultDisplay = getWindowManager().getDefaultDisplay();
        Point point = new Point();
        defaultDisplay.getSize(point);
        int[] calculateWidthAndHeight = calculateWidthAndHeight(aspectRatio, point);
        CollageActivity.this.queShotGridView.setLayoutParams(new ConstraintLayout.LayoutParams(calculateWidthAndHeight[0], calculateWidthAndHeight[1]));
        ConstraintSet constraintSet = new ConstraintSet();
        constraintSet.clone(this.constraint_layout_wrapper_collage_view);
        constraintSet.connect(CollageActivity.this.queShotGridView.getId(), 3, this.constraint_layout_wrapper_collage_view.getId(), 3, 0);
        constraintSet.connect(CollageActivity.this.queShotGridView.getId(), 1, this.constraint_layout_wrapper_collage_view.getId(), 1, 0);
        constraintSet.connect(CollageActivity.this.queShotGridView.getId(), 4, this.constraint_layout_wrapper_collage_view.getId(), 4, 0);
        constraintSet.connect(CollageActivity.this.queShotGridView.getId(), 2, this.constraint_layout_wrapper_collage_view.getId(), 2, 0);
        constraintSet.applyTo(CollageActivity.this.constraint_layout_wrapper_collage_view);
        CollageActivity.this.queShotGridView.setAspectRatio(aspectRatio);
    }

    public void replaceCurrentPiece(String str) {
        new OnLoadBitmapFromUri().execute(str);
    }

    private int[] calculateWidthAndHeight(AspectRatio aspectRatio, Point point) {
        int height = this.constraint_layout_wrapper_collage_view.getHeight();
        if (aspectRatio.getHeight() > aspectRatio.getWidth()) {
            int ratio = (int) (aspectRatio.getRatio() * ((float) height));
            if (ratio < point.x) {
                return new int[]{ratio, height};
            }
            return new int[]{point.x, (int) (((float) point.x) / aspectRatio.getRatio())};
        }
        int ratio2 = (int) (((float) point.x) / aspectRatio.getRatio());
        if (ratio2 > height) {
            return new int[]{(int) (((float) height) * aspectRatio.getRatio()), height};
        }
        return new int[]{point.x, ratio2};
    }

    public void addSticker(int item, Bitmap bitmap) {

        if (!Helper.isPremium() && Helper.viewLockedStickerList.contains(item)) {
            //PurchaseFragment.newInstance("Collage" , getApplicationContext()).show(getSupportFragmentManager(), "goToCollage");
            paymentResultLauncher.launch(new Intent(this, PurchaseActivity.class));
        } else {
            CollageActivity.this.queShotGridView.addSticker(new DrawableSticker(new BitmapDrawable(getResources(), bitmap)));
            this.linear_layout_wrapper_sticker_list.setVisibility(View.GONE);
            this.imageViewAddSticker.setVisibility(View.VISIBLE);
        }
    }

    public void onBackgroundSelected(int item, final CollageBackgroundAdapter.SquareView squareView) {
        if (!Helper.isPremium() && Helper.viewLockedGradientList.contains(item)) {
            paymentResultLauncher.launch(new Intent(this, PurchaseActivity.class));
            //  PurchaseFragment.newInstance("Editor" , getApplicationContext()).show(getSupportFragmentManager(), "goToCollage");
        } else {

            if (squareView.isColor) {
                CollageActivity.this.queShotGridView.setBackgroundColor(squareView.drawableId);
                CollageActivity.this.queShotGridView.setBackgroundResourceMode(0);
            } else if (squareView.drawable != null) {
                CollageActivity.this.queShotGridView.setBackgroundResourceMode(2);
                new AsyncTask<Void, Bitmap, Bitmap>() {

                    public Bitmap doInBackground(Void... voidArr) {
                        return FilterUtils.getBlurImageFromBitmap(((BitmapDrawable) squareView.drawable).getBitmap(), 5.0f);
                    }


                    public void onPostExecute(Bitmap bitmap) {
                        CollageActivity.this.queShotGridView.setBackground(new BitmapDrawable(CollageActivity.this.getResources(), bitmap));
                    }
                }.execute();
            } else {
                CollageActivity.this.queShotGridView.setBackgroundResource(squareView.drawableId);
                CollageActivity.this.queShotGridView.setBackgroundResourceMode(1);
            }
        }
    }

    public void onBackgroundColorSelected(int item, CollageColorAdapter.SquareView squareView) {
        if (!Helper.isPremium() && Helper.viewLockedColorList.contains(Integer.valueOf(item))) {
            paymentResultLauncher.launch(new Intent(this, PurchaseActivity.class));
            // PurchaseFragment.newInstance("Editor", getApplicationContext()).show(getSupportFragmentManager(), "goToCollage");
        } else if (squareView.isColor) {
            CollageActivity.this.queShotGridView.setBackgroundColor(squareView.drawableId);
            CollageActivity.this.queShotGridView.setBackgroundResourceMode(0);
        }
    }

    public void onFilterSelected(int item, String str) {
        if (!Helper.isPremium() && Helper.viewLockedFilterList.contains(item)) {
            //PurchaseFragment.newInstance("Editor" , this).show(getSupportFragmentManager(), "goToCollage");
            paymentResultLauncher.launch(new Intent(this, PurchaseActivity.class));
        } else
            new LoadBitmapWithFilter().execute(new String[]{str});

    }

    public void finishCrop(Bitmap bitmap) {
        CollageActivity.this.queShotGridView.replace(bitmap, "");
    }

    public void onSaveFilter(Bitmap bitmap) {
        CollageActivity.this.queShotGridView.replace(bitmap, "");
    }

    private void navigate() {
        Intent intent = new Intent(
                this,
                GridPickerActivity.class
        );
    }

    @Override
    public void onPieceFuncSelected(Module toolType) {
        switch (toolType) {
            case REPLACE:
                Intent intent = new Intent(
                        this,
                        GridPickerActivity.class
                );
                intent.putExtra(GridPickerActivity.KEY_LIMIT_MAX_IMAGE, 1);
                intent.putExtra(GridPickerActivity.KEY_LIMIT_MIN_IMAGE, 1);
                intent.putExtra(GridPickerActivity.REPLACE_COLLAGE, true);
                startActivity(intent);
                return;
//                PolishPickerView.builder().setPhotoCount(1).setPreviewEnabled(false).setShowCamera(false).setForwardMain(true).start(this);
            case H_FLIP:
                CollageActivity.this.queShotGridView.flipHorizontally();
                return;
            case V_FLIP:
                CollageActivity.this.queShotGridView.flipVertically();
                return;
            case ROTATE:
                CollageActivity.this.queShotGridView.rotate(90.0f);
                return;
            case CROP:
                CropFragment.show(this, this, ((BitmapDrawable) CollageActivity.this.queShotGridView.getQueShotGrid().getDrawable()).getBitmap());
                return;
            case FILTER:
                new LoadFilterBitmapForCurrentPiece().execute();
                return;

        }
    }


    class allFilters extends AsyncTask<Void, Void, Void> {
        allFilters() {
        }

        public void onPreExecute() {
            CollageActivity.this.setLoading(true);
        }

        @SuppressLint("WrongThread")
        public Void doInBackground(Void... voidArr) {
            CollageActivity.this.listFilterAll.clear();
            CollageActivity.this.listFilterAll.addAll(FilterFileAsset.getListBitmapFilter(ThumbnailUtils.extractThumbnail(((BitmapDrawable) CollageActivity.this.queShotGridView.getQueShotGrids().get(0).getDrawable()).getBitmap(), 100, 100)));
            return null;
        }

        public void onPostExecute(Void voidR) {
            CollageActivity.this.recyclerViewFilter.setAdapter(new FilterAdapter(CollageActivity.this.listFilterAll, CollageActivity.this, CollageActivity.this.getApplicationContext(), Arrays.asList(FilterFileAsset.FILTERS)));
            CollageActivity.this.recyclerViewToolsCollage.setVisibility(View.GONE);
            CollageActivity.this.queShotGridView.setLocked(false);
            CollageActivity.this.queShotGridView.setTouchEnable(false);
            setGuideLine();
            CollageActivity.this.constraint_layout_filter_layout.setVisibility(View.VISIBLE);
            CollageActivity.this.recyclerViewTools.setVisibility(View.GONE);
            CollageActivity.this.setLoading(false);
        }
    }

    class LoadFilterBitmapForCurrentPiece extends AsyncTask<Void, List<Bitmap>, List<Bitmap>> {
        LoadFilterBitmapForCurrentPiece() {
        }

        public void onPreExecute() {
            CollageActivity.this.setLoading(true);
        }

        @SuppressLint("WrongThread")
        public List<Bitmap> doInBackground(Void... voidArr) {
            return FilterFileAsset.getListBitmapFilter(ThumbnailUtils.extractThumbnail(((BitmapDrawable) CollageActivity.this.queShotGridView.getQueShotGrid().getDrawable()).getBitmap(), 100, 100));
        }

        public void onPostExecute(List<Bitmap> list) {
            CollageActivity.this.setLoading(false);
            if (CollageActivity.this.queShotGridView.getQueShotGrid() != null) {
                FilterFragment.show(CollageActivity.this, CollageActivity.this, ((BitmapDrawable) CollageActivity.this.queShotGridView.getQueShotGrid().getDrawable()).getBitmap(), list);
            }
        }
    }

    class LoadBitmapWithFilter extends AsyncTask<String, List<Bitmap>, List<Bitmap>> {
        LoadBitmapWithFilter() {
        }

        public void onPreExecute() {
            CollageActivity.this.setLoading(true);
        }

        public List<Bitmap> doInBackground(String... strArr) {
            ArrayList arrayList = new ArrayList();
            for (Drawable drawable : CollageActivity.this.drawableList) {
                arrayList.add(FilterUtils.getBitmapWithFilter(((BitmapDrawable) drawable).getBitmap(), strArr[0]));
            }
            return arrayList;
        }


        public void onPostExecute(List<Bitmap> list) {
            for (int i = 0; i < list.size(); i++) {
                BitmapDrawable bitmapDrawable = new BitmapDrawable(CollageActivity.this.getResources(), list.get(i));
                bitmapDrawable.setAntiAlias(true);
                bitmapDrawable.setFilterBitmap(true);
                CollageActivity.this.queShotGridView.getQueShotGrids().get(i).setDrawable(bitmapDrawable);
            }
            CollageActivity.this.queShotGridView.invalidate();
            CollageActivity.this.setLoading(false);
        }
    }

    class OnLoadBitmapFromUri extends AsyncTask<String, Bitmap, Bitmap> {
        OnLoadBitmapFromUri() {
        }

        public void onPreExecute() {
            CollageActivity.this.setLoading(true);
        }

        public Bitmap doInBackground(String... strArr) {
            try {
                Uri fromFile = Uri.fromFile(new File(strArr[0]));

                Bitmap rotateBitmap = SystemUtil.rotateBitmap(MediaStore.Images.Media.getBitmap(CollageActivity.this.getContentResolver(), fromFile), new ExifInterface(CollageActivity.this.getContentResolver().openInputStream(fromFile)).getAttributeInt(ExifInterface.TAG_ORIENTATION, 1));

                float width = (float) rotateBitmap.getWidth();
                float height = (float) rotateBitmap.getHeight();
                float max = Math.max(width / 1280.0f, height / 1280.0f);
                return max > 1.0f ? Bitmap.createScaledBitmap(rotateBitmap, (int) (width / max), (int) (height / max), false) : rotateBitmap;
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }

        public void onPostExecute(Bitmap bitmap) {
            CollageActivity.this.setLoading(false);
            CollageActivity.this.queShotGridView.replace(bitmap, "");
        }
    }


    class SaveCollageAsFile extends AsyncTask<Bitmap, String, String> {
        SaveCollageAsFile() {
        }

        public void onPreExecute() {
            CollageActivity.this.setLoading(true);
        }

        public String doInBackground(Bitmap... bitmapArr) {
            Bitmap bitmap = bitmapArr[0];
            Bitmap bitmap2 = bitmapArr[1];
            Bitmap createBitmap = Bitmap.createBitmap(bitmap.getWidth(), bitmap.getHeight(), Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(createBitmap);
            Paint paint = null;
            canvas.drawBitmap(bitmap, (Rect) null, new RectF(0.0f, 0.0f, (float) bitmap.getWidth(), (float) bitmap.getHeight()), paint);
            canvas.drawBitmap(bitmap2, (Rect) null, new RectF(0.0f, 0.0f, (float) bitmap.getWidth(), (float) bitmap.getHeight()), paint);
            bitmap.recycle();
            bitmap2.recycle();
            try {
                File image = SaveFileUtils.saveBitmapFileCollage(CollageActivity.this, createBitmap, new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.ENGLISH).format(new Date()), null);
                createBitmap.recycle();
                return image.getAbsolutePath();
            } catch (IOException e) {
                e.printStackTrace();
                return null;
            }
        }

        public void onPostExecute(String str) {
            CollageActivity.this.setLoading(false);
            Intent intent = new Intent(CollageActivity.this, ShareActivity.class);
            intent.putExtra("path", str);
            CollageActivity.this.startActivity(intent);
        }
    }

    public void setLoading(boolean z) {
        if (z) {
            getWindow().setFlags(16, 16);
            this.relativeLayoutLoading.setVisibility(View.VISIBLE);
            return;
        }
        getWindow().clearFlags(16);
        this.relativeLayoutLoading.setVisibility(View.GONE);
    }

    private void initInterstitialAd() {
        adRequest = new AdRequest.Builder().build();

        InterstitialAd.load(this, getResources().getString(R.string.interstitial), adRequest, new InterstitialAdLoadCallback() {
            @Override
            public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {
                // The mInterstitialAd reference will be null until
                // an ad is loaded.
                Log.i("ads_tag", "onAdLoaded: successfull ");

                HomeActivity.mInterstitialAd = interstitialAd;
            }

            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                // Handle the error

                Log.e("ads_tag", "onAdFailedToLoad: error: " + loadAdError.getMessage().toString() );
                HomeActivity.mInterstitialAd = null;
            }
        });
    }

    private void checkData() {

        if (NetworkHelper.isConnectedWifi(this) || NetworkHelper.isConnectedMobile(this) && !Helper.isPremium()) {
            Helper.generalRef.addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    generalModel = snapshot.getValue(General.class);
                    recyclerViewTools.setVisibility(View.VISIBLE);
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {

                }
            });
        }

    }
}
