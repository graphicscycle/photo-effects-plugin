package com.photoandvideoeditor.layout;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Bitmap.Config;
import android.graphics.Canvas;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.palette.graphics.Palette;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.photoandvideoeditor.R;
import com.photoandvideoeditor.activities.BaseActivity;
import com.photoandvideoeditor.activities.PurchaseActivity;
import com.photoandvideoeditor.activities.EditorActivity;
import com.photoandvideoeditor.adapters.DripAdapter;
import com.photoandvideoeditor.adapters.DripBackgroundAdapter;
import com.photoandvideoeditor.adapters.DripColorAdapter;
import com.photoandvideoeditor.assets.BrushColorAsset;
import com.photoandvideoeditor.crop.MLCropAsyncTask;
import com.photoandvideoeditor.crop.MLOnCropTaskCompleted;
import com.photoandvideoeditor.drip.imagescale.TouchListener;
import com.photoandvideoeditor.eraser.StickerEraseActivity;
import com.photoandvideoeditor.listener.BackgroundItemListener;
import com.photoandvideoeditor.listener.LayoutItemListener;
import com.photoandvideoeditor.listener.MultiTouchListener;
import com.photoandvideoeditor.polish.PolishDripView;
import com.photoandvideoeditor.support.Constants;
import com.photoandvideoeditor.support.MyExceptionHandlerPix;
import com.photoandvideoeditor.utils.BitmapTransfer;
import com.photoandvideoeditor.utils.DripUtils;
import com.photoandvideoeditor.utils.Helper;
import com.photoandvideoeditor.utils.ImageUtils;
import com.photoandvideoeditor.widget.DripFrameLayout;

import java.util.ArrayList;
import java.util.List;

public class DripLayout extends BaseActivity implements LayoutItemListener, BackgroundItemListener,
        DripColorAdapter.ColorListener {
    public static Bitmap resultBmp;
    private static Bitmap faceBitmap;
    private Bitmap selectedBitmap;
    private Bitmap cutBitmap;
    private Bitmap mainBitmap = null;
    private Bitmap OverLayBackground = null;
    private Bitmap bitmapColor = null;
    private boolean isFirst = true;
    private boolean isReady = false;
    public int count = 0;
    private PolishDripView dripViewColor;
    private PolishDripView dripViewStyle;
    private PolishDripView dripViewImage;
    private DripFrameLayout frameLayoutBackground;
    private PolishDripView dripViewBackground;
    private RecyclerView recyclerViewStyle;
    private RecyclerView recyclerViewColor;
    private RecyclerView recyclerViewBackground;
    private LinearLayout linearLayoutStyle;
    private View lastSelectedColor = null;
    private DripAdapter dripItemAdapter;
    private DripBackgroundAdapter dripBackgroundAdapter;
    private List<String> dripColorList = BrushColorAsset.listColorBrush();
    private ArrayList<String> dripEffectList = new ArrayList<String>();
    private ArrayList<String> dripBackgroundList = new ArrayList<String>();

    private TextView t1, t2, t3;
    private ImageView i1, i2;

    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);

        setContentView(R.layout.layout_drip);
        setEdgeToEdgeEnable(findViewById(R.id.layout_drip_root));

        Thread.setDefaultUncaughtExceptionHandler(new MyExceptionHandlerPix(DripLayout.this));

        this.dripViewColor = findViewById(R.id.dripViewColor);
        this.dripViewStyle = findViewById(R.id.dripViewStyle);
        this.dripViewImage = findViewById(R.id.dripViewImage);
        this.dripViewBackground = findViewById(R.id.dripViewBackground);
        this.frameLayoutBackground = findViewById(R.id.frameLayoutBackground);

        this.linearLayoutStyle = findViewById(R.id.linearLayoutStyle);
        this.linearLayoutStyle.setVisibility(View.VISIBLE);
        this.dripViewStyle.setOnTouchListenerCustom(new TouchListener());
        this.dripViewImage.setOnTouchListenerCustom(new TouchListener());

        t1 = findViewById(R.id.text_view_tool_name);
        t2 = findViewById(R.id.t2);
        t3 = findViewById(R.id.t3);
        i1 = findViewById(R.id.image_view_tool_h);
        i2 = findViewById(R.id.image_view_tool_icon);

        new Handler().postDelayed(new Runnable() {
            public void run() {
                dripViewImage.post(new Runnable() {
                    public void run() {
                        if (isFirst) {
                            isFirst = false;
                            initBitmap();
                        }
                    }
                });
            }
        }, 1000);


        findViewById(R.id.imageViewCloseDrip).setOnClickListener(new OnClickListener() {
            public void onClick(View view) {
                onBackPressed();
            }
        });
        findViewById(R.id.imageViewSaveDrip).setOnClickListener(new OnClickListener() {
            public void onClick(View view) {
                new saveFile().execute();
            }
        });

        for (int i = 1; i <= 20; i++) {
            dripEffectList.add("drip_" + i);
        }


        dripBackgroundList.add("background_" + 0);
        for (int i = 1; i <= 60; i++) {
            dripBackgroundList.add("background_" + i);
        }

        this.recyclerViewColor = findViewById(R.id.recyclerViewColor);
        this.recyclerViewColor.setLayoutManager(new LinearLayoutManager(this, RecyclerView.HORIZONTAL, false));
        this.recyclerViewColor.setAdapter(new DripColorAdapter(this, this));
        this.recyclerViewColor.setVisibility(View.VISIBLE);

        recyclerViewStyle = findViewById(R.id.recyclerViewStyle);
        recyclerViewStyle.setLayoutManager(new LinearLayoutManager(this, RecyclerView.HORIZONTAL, false));

        recyclerViewBackground = findViewById(R.id.recyclerViewBackground);
        recyclerViewBackground.setLayoutManager(new LinearLayoutManager(this, RecyclerView.HORIZONTAL, false));
        setDripList();
        setBgList();

        dripViewImage.post(new Runnable() {
            public void run() {
                initBitmap();
            }
        });

        this.findViewById(R.id.relativeLayoutStyle).setOnClickListener(new OnClickListener() {
            public void onClick(View view) {
                t1.setTextColor(getResources().getColor(R.color.icon_active_color));
                t2.setTextColor(getResources().getColor(R.color.tintCol));
                t3.setTextColor(getResources().getColor(R.color.tintCol));
                i2.setColorFilter(ContextCompat.getColor(getApplicationContext(), R.color.icon_active_color), android.graphics.PorterDuff.Mode.MULTIPLY);
                i1.setColorFilter(ContextCompat.getColor(getApplicationContext(), R.color.tintCol), android.graphics.PorterDuff.Mode.MULTIPLY);
                recyclerViewStyle.setVisibility(View.VISIBLE);
                recyclerViewBackground.setVisibility(View.GONE);
            }
        });

        this.findViewById(R.id.relativeLayoutEraser).setOnClickListener(new OnClickListener() {
            public void onClick(View view) {
                StickerEraseActivity.b = cutBitmap;
                Intent intent = new Intent(DripLayout.this, StickerEraseActivity.class);
                intent.putExtra(Constants.KEY_OPEN_FROM, Constants.VALUE_OPEN_FROM_DRIP);
                startActivityForResult(intent, 1024);
            }
        });

        this.findViewById(R.id.relativeLayoutBackground).setOnClickListener(new OnClickListener() {
            public void onClick(View view) {
                t1.setTextColor(getResources().getColor(R.color.tintCol));
                t2.setTextColor(getResources().getColor(R.color.icon_active_color));
                t3.setTextColor(getResources().getColor(R.color.tintCol));
                i1.setColorFilter(ContextCompat.getColor(getApplicationContext(), R.color.icon_active_color), android.graphics.PorterDuff.Mode.MULTIPLY);
                i2.setColorFilter(ContextCompat.getColor(getApplicationContext(), R.color.tintCol), android.graphics.PorterDuff.Mode.MULTIPLY);
                recyclerViewStyle.setVisibility(View.GONE);
                recyclerViewBackground.setVisibility(View.VISIBLE);
            }
        });

        try {
            this.findViewById(R.id.relativeLayoutBackground).callOnClick();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && requestCode == 1024) {
            if (resultBmp != null) {
                cutBitmap = resultBmp;
                dripViewImage.setImageBitmap(cutBitmap);
                isReady = true;
                Bitmap bitmapFromAsset = DripUtils.getBitmapFromAsset(DripLayout.this, "drip/style/" + dripItemAdapter.getItemList().get(dripItemAdapter.selectedPos) + ".webp");
                if (!"none".equals(dripItemAdapter.getItemList().get(0))) {
                    OverLayBackground = bitmapFromAsset;
                }
            }
        }
    }

    public static void setFaceBitmap(Bitmap bitmap) {
        faceBitmap = bitmap;
    }

    private void initBitmap() {
        if (faceBitmap != null) {
            selectedBitmap = ImageUtils.getBitmapResize(DripLayout.this, faceBitmap, 1024, 1024);
            mainBitmap = Bitmap.createScaledBitmap(DripUtils.getBitmapFromAsset(DripLayout.this, "drip/style/white.webp"), selectedBitmap.getWidth(), selectedBitmap.getHeight(), true);
            bitmapColor = mainBitmap;
            Glide.with(this).load(Integer.valueOf(R.drawable.drip_1)).into(dripViewStyle);
            setStartDrip();
        }
    }

    public void setStartDrip() {
        ProgressBar progressBar = (ProgressBar) findViewById(R.id.crop_progress_bar);
        progressBar.setVisibility(View.VISIBLE);
        final ProgressBar progressBar2 = progressBar;
        new CountDownTimer(5000, 1000) {
            public void onFinish() {
            }

            public void onTick(long j) {
                int unused = count = count + 1;
                if (progressBar2.getProgress() <= 90) {
                    progressBar2.setProgress(count * 5);
                }
            }
        }.start();

        new MLCropAsyncTask(new MLOnCropTaskCompleted() {
            public void onTaskCompleted(Bitmap bitmap, Bitmap bitmap2, int left, int top) {
                int[] iArr = {0, 0, selectedBitmap.getWidth(), selectedBitmap.getHeight()};
                int width = selectedBitmap.getWidth();
                int height = selectedBitmap.getHeight();
                int i = width * height;
                selectedBitmap.getPixels(new int[i], 0, width, 0, 0, width, height);
                int[] iArr2 = new int[i];
                Bitmap createBitmap = Bitmap.createBitmap(width, height, Config.ARGB_8888);
                createBitmap.setPixels(iArr2, 0, width, 0, 0, width, height);
                cutBitmap = ImageUtils.getMask(DripLayout.this, selectedBitmap, createBitmap, width, height);
                Bitmap resizedBitmap = Bitmap.createScaledBitmap(
                        bitmap, cutBitmap.getWidth(), cutBitmap.getHeight(), false);
                cutBitmap = resizedBitmap;

                runOnUiThread(new Runnable() {
                    public void run() {
                        Palette p = Palette.from(cutBitmap).generate();
                        if (p.getDominantSwatch() == null) {
                            Toast.makeText(DripLayout.this, getString(R.string.txt_not_detect_human), Toast.LENGTH_SHORT).show();
                        }
                        dripViewImage.setImageBitmap(cutBitmap);
                        isReady = true;
                        Bitmap bitmapFromAsset = DripUtils.getBitmapFromAsset(DripLayout.this, "drip/style/" + dripItemAdapter.getItemList().get(0) + ".webp");
                        if (!"none".equals(dripItemAdapter.getItemList().get(0))) {
                            OverLayBackground = bitmapFromAsset;
                        }

                    }
                });
            }
        }, this, progressBar).execute(new Void[0]);

    }

    public void onLayoutListClick(View view, int i) {
        if (Helper.isPremium() || !Helper.viewLockedDripStyleList.contains(Integer.valueOf(i))) {
            Bitmap bitmapFromAsset = DripUtils.getBitmapFromAsset(this, "drip/style/" + this.dripItemAdapter.getItemList().get(i) + ".webp");
            if (!"none".equals(dripItemAdapter.getItemList().get(i))) {
                OverLayBackground = bitmapFromAsset;
                dripViewStyle.setImageBitmap(OverLayBackground);
                return;
            }
            this.OverLayBackground = null;
            return;
        }
        //PurchaseFragment.newInstance("Editor", getApplicationContext()).show(getSupportFragmentManager(), "goToCollage");
        startActivityForResult(new Intent(this, PurchaseActivity.class), PurchaseActivity.BILLING_REQ_CODE);
    }

    @Override
    public void onBackgroundListClick(View view, int i) {

        if (!Helper.isPremium() && Helper.viewLockedDripBackgroundList.contains(i)) {
            // PurchaseFragment.newInstance("Editor" , getApplicationContext()).show(getSupportFragmentManager(), "goToCollage");
            startActivityForResult(new Intent(this, PurchaseActivity.class), PurchaseActivity.BILLING_REQ_CODE);
        } else {
            if (i != 0) {
                Bitmap assetBitmapBack = ImageUtils.getBitmapFromAsset(DripLayout.this, "drip/background/" + dripBackgroundAdapter.getItemList().get(i) + ".webp");
                dripViewBackground.setImageBitmap(assetBitmapBack);
            } else {
                dripViewBackground.setImageResource(0);
            }
            dripViewBackground.setOnTouchListener(new MultiTouchListener(this, true));
        }
    }

    public void setDripList() {
        dripItemAdapter = new DripAdapter(DripLayout.this);
        dripItemAdapter.setClickListener(this);
        recyclerViewStyle.setAdapter(dripItemAdapter);
        dripItemAdapter.addData(dripEffectList);
    }

    public void setBgList() {
        dripBackgroundAdapter = new DripBackgroundAdapter(DripLayout.this);
        dripBackgroundAdapter.setClickListener(this);
        recyclerViewBackground.setAdapter(dripBackgroundAdapter);
        dripBackgroundAdapter.addData(dripBackgroundList);
    }

    @Override
    public void onColorSelected(DripColorAdapter.SquareView squareView) {
        bitmapColor = DripUtils.changeBitmapColor(mainBitmap, squareView.drawableId);
        dripViewColor.setImageBitmap(bitmapColor);
        frameLayoutBackground.setBackgroundColor(squareView.drawableId);
        dripViewColor.setBackgroundColor(squareView.drawableId);
        dripViewStyle.setColorFilter(squareView.drawableId);
    }

    private class saveFile extends android.os.AsyncTask<String, Bitmap, Bitmap> {

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
        }

        public Bitmap getBitmapFromView(View view) {
            Bitmap bitmap = Bitmap.createBitmap(view.getWidth(), view.getHeight(), Config.ARGB_8888);
            Canvas canvas = new Canvas(bitmap);
            view.draw(canvas);
            return bitmap;
        }

        @Override
        protected Bitmap doInBackground(String... strings) {
            frameLayoutBackground.setDrawingCacheEnabled(true);
            try {
                return getBitmapFromView(frameLayoutBackground);
            } catch (Exception e) {
//            Exception e = new UnsupportedOperationException();
                return null;
            } finally {
                frameLayoutBackground.setDrawingCacheEnabled(false);
            }

        }

        @Override
        protected void onPostExecute(Bitmap bitmap) {
            super.onPostExecute(bitmap);
            if (bitmap != null) {
                BitmapTransfer.bitmap = bitmap;
            }
            Intent intent = new Intent(DripLayout.this, EditorActivity.class);
            intent.putExtra("MESSAGE", "done");
            setResult(RESULT_OK, intent);
            finish();
        }
    }

}
