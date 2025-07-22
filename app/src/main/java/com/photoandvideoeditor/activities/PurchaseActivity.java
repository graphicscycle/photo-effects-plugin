package com.photoandvideoeditor.activities;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.util.Log;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.Animation;
import android.view.animation.ScaleAnimation;
import android.widget.Button;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.anjlab.android.iab.v3.BillingProcessor;
import com.anjlab.android.iab.v3.PurchaseInfo;
import com.photoandvideoeditor.R;
import com.photoandvideoeditor.adapters.BillingSliderAdapter;
import com.photoandvideoeditor.utils.Helper;
import com.smarteist.autoimageslider.SliderAnimations;
import com.smarteist.autoimageslider.SliderView;

import java.util.Timer;
import java.util.TimerTask;


public class PurchaseActivity extends BaseActivity
       implements BillingProcessor.IBillingHandler
{

    public static final int BILLING_REQ_CODE = 0x3419;
    private final String TAG = getClass().getName();
    LinearLayout btnPurchase;
    TextView imageViewClose;
    private PurchaseInfo purchaseTransactionDetails = null;
    private BillingProcessor billProcessor;
    private Context mContext;
    private int scrollMax;
    private int scrollPos = 0;
    private TimerTask clickSchedule;
    private TimerTask scrollerSchedule;
    private TimerTask faceAnimationSchedule;
    private Button clickedButton = null;
    private Timer scrollTimer = null;
    private Timer clickTimer = null;
    private Timer faceTimer = null;
    private Boolean isFaceDown = true;
    private Handler faceScaleHandler = new Handler(Looper.getMainLooper()) {
        @Override
        public void handleMessage(Message msg) {
            if (clickedButton.isSelected() == true)
                clickedButton.startAnimation(scaleFaceDownAnimation(500));
        }
    };

    private LinearLayout horizontalOuterLayout;
    private HorizontalScrollView horizontalScrollview;
    private String[] imageNameArray = {"slide_01", "slide_02", "slide_03", "slide_04", "slide_05", "slide_06", "slide_01", "slide_02", "slide_03", "slide_04", "slide_05", "slide_06", "slide_01", "slide_02", "slide_03", "slide_04", "slide_05", "slide_06", "slide_01", "slide_02", "slide_03", "slide_04", "slide_05", "slide_06", "slide_01", "slide_02", "slide_03", "slide_04", "slide_05", "slide_06", "slide_01", "slide_02", "slide_03", "slide_04", "slide_05", "slide_06", "slide_01", "slide_02", "slide_03", "slide_04", "slide_05", "slide_06"};

    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.fragment_purchase);//
        setEdgeToEdgeEnable(findViewById(R.id.purchase_root));

        getWindow().getAttributes().windowAnimations = R.style.DialogAnimation;

        BillingSliderAdapter sliderAdapter = new BillingSliderAdapter(this);
        sliderAdapter.addItem(R.drawable.slide_01);
        sliderAdapter.addItem(R.drawable.slide_02);
        //sliderAdapter.addItem(R.drawable.slide_03);
        sliderAdapter.addItem(R.drawable.slide_04);
//        sliderAdapter.addItem(R.drawable.slide_05);
//        sliderAdapter.addItem(R.drawable.slide_06);

        SliderView sliderView = findViewById(R.id.imageSlider);
        sliderView.setSliderAdapter(sliderAdapter);
        sliderView.setSliderTransformAnimation(SliderAnimations.FADETRANSFORMATION);
        sliderView.setAutoCycleDirection(SliderView.AUTO_CYCLE_DIRECTION_BACK_AND_FORTH);
        sliderView.setScrollTimeInSec(2); //set scroll delay in seconds :
        sliderView.startAutoCycle();
        sliderView.getSliderPager().setOnTouchListener((v, event) -> true);

        billProcessor = new BillingProcessor(getApplicationContext(), getResources().getString(R.string.play_console_license), this);
        billProcessor.initialize();

        btnPurchase = findViewById(R.id.linearLayoutPurchase);
        imageViewClose = findViewById(R.id.imageViewBack);
        imageViewClose.setOnClickListener(v -> {
            finish();
        });

        findViewById(R.id.text_restore).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                boolean success = billProcessor.isConnected();
                Log.d(TAG, "isConnected: " + success);
//                boolean success = billProcessor.loadOwnedPurchasesFromGoogleAsync();
                if (!billProcessor.listOwnedProducts().isEmpty()) {
                    setResult(Activity.RESULT_OK);
                    Helper.setPremiumState(true);
                    finish();
                }else {
                    Toast.makeText(PurchaseActivity.this, "No purchase found.", Toast.LENGTH_SHORT).show();
                }
                if (!success) {
                    Toast.makeText(PurchaseActivity.this, "Request failed, please try again.", Toast.LENGTH_SHORT).show();
                }
            }
        });


//        findViewById(R.id.text_restore).setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                boolean success = billProcessor.isConnected();
//                //boolean success = billProcessor.loadOwnedPurchasesFromGoogleAsync();
//                if (!billProcessor.listOwnedProducts().isEmpty()) {
//                    setResult(Activity.RESULT_OK);
//                    Helper.setPremiumState(true);
//                    finish();
//                }
//                if (!success) {
//                    Toast.makeText(PolishBillingActivity.this, "Request failed, please try again.", Toast.LENGTH_SHORT).show();
//                    return;
//                }
//            }
//        });

        horizontalScrollview = findViewById(R.id.horiztonal_scrollview_id);
        horizontalOuterLayout = findViewById(R.id.horiztonal_outer_layout_id);

        horizontalScrollview.setHorizontalScrollBarEnabled(false);
        addImagesToView();

        ViewTreeObserver viewTreeObserver = horizontalOuterLayout.getViewTreeObserver();
        viewTreeObserver.addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                horizontalOuterLayout.getViewTreeObserver().removeGlobalOnLayoutListener(this);
                getScrollMaxAmount();
                startAutoScrolling();
            }
        });

    }

    public void getScrollMaxAmount() {
        int actualWidth = (horizontalOuterLayout.getMeasuredWidth() - 512);
        scrollMax = actualWidth;
    }

//    @Override
//    public void onProductPurchased(String productId,  details) {
//
//    }

    @Override
    public void onProductPurchased(@NonNull String productId, @Nullable PurchaseInfo details) {
        Log.e(TAG, "onProductPurchased:" + productId);
        setResult(Activity.RESULT_OK);
        Helper.setPremiumState(true);
        finish();
    }

    @Override
    public void onPurchaseHistoryRestored() {
        setResult(Activity.RESULT_OK);
        Helper.setPremiumState(true);
        finish();
        Log.e(TAG, "onPurchaseHistoryRestored");
    }

    @Override
    public void onBillingError(int errorCode, Throwable error) {
        Log.e(TAG, errorCode + "onBillingError ");
    }

    @Override
    public void onBillingInitialized() {
        Log.e(TAG, "onBillingInitialized");
        String premium = getResources().getString(R.string.product_id);
      //  purchaseTransactionDetails = billProcessor.getPurchaseTransactionDetails(premium);
        purchaseTransactionDetails = billProcessor.getPurchaseInfo(premium);
        // Log.e("Purchase Details",  Objects.requireNonNull(purchaseTransactionDetails).purchaseInfo.purchaseData.productId);

        if (purchaseTransactionDetails != null) {
            setResult(Activity.RESULT_OK);
            Helper.setPremiumState(true);
            finish();
        } else {
            btnPurchase.setOnClickListener(view -> billProcessor.purchase(this, premium));
        }

    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (!billProcessor.isInitialized()) {
            super.onActivityResult(requestCode, resultCode, data);
        }
    }

    public void onDestroy() {
        clearTimerTaks(clickSchedule);
        clearTimerTaks(scrollerSchedule);
        clearTimerTaks(faceAnimationSchedule);
        clearTimers(scrollTimer);
        clearTimers(clickTimer);
        clearTimers(faceTimer);

        clickSchedule = null;
        scrollerSchedule = null;
        faceAnimationSchedule = null;
        scrollTimer = null;
        clickTimer = null;
        faceTimer = null;
        super.onDestroy();
    }

    private void clearTimers(Timer timer) {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
    }

    private void clearTimerTaks(TimerTask timerTask) {
        if (timerTask != null) {
            timerTask.cancel();
            timerTask = null;
        }
    }

    public void addImagesToView() {

        for (int i = 0; i < this.imageNameArray.length; i++) {
            Button imageButton = new Button(this);
            imageButton.setBackgroundResource(getResources().getIdentifier(imageNameArray[i], "drawable", getPackageName()));
            imageButton.setTag(i);
            imageButton.setOnClickListener(new View.OnClickListener() {
                public void onClick(View arg0) {
                    if (isFaceDown) {
                        if (clickTimer != null) {
                            clickTimer.cancel();
                            Timer unused = clickTimer = null;
                        }
                        Button unused2 = clickedButton = (Button) arg0;
                        stopAutoScrolling();
                        clickedButton.startAnimation(scaleFaceUpAnimation());
                        clickedButton.setSelected(true);
                        Timer unused3 = clickTimer = new Timer();
                        if (clickSchedule != null) {
                            clickSchedule.cancel();
                            TimerTask unused4 = clickSchedule = null;
                        }
                        TimerTask unused5 = clickSchedule = new TimerTask() {
                            public void run() {
                                startAutoScrolling();
                            }
                        };
                        clickTimer.schedule(clickSchedule, 1500);
                    }
                }
            });
            int width = (int) (getWindowManager().getDefaultDisplay().getWidth() * .9);
            int height = (int) (width * .5);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(width, height);
            params.setMargins(16, 0, 16, 0);
            imageButton.setLayoutParams(params);
            this.horizontalOuterLayout.addView(imageButton);
        }
    }

    public void startAutoScrolling() {
        if (scrollTimer == null) {
            scrollTimer = new Timer();
            final Runnable Timer_Tick = new Runnable() {
                public void run() {
                    moveScrollView();
                }
            };

            if (scrollerSchedule != null) {
                scrollerSchedule.cancel();
                scrollerSchedule = null;
            }
            scrollerSchedule = new TimerTask() {
                @Override
                public void run() {
                    runOnUiThread(Timer_Tick);
                }
            };
            scrollTimer.schedule(scrollerSchedule, 30, 30);
        }
    }

    public void moveScrollView() {
        scrollPos = (int) (horizontalScrollview.getScrollX() + 1.0);
        if (scrollPos >= scrollMax) {
            scrollPos = 0;
        }
        horizontalScrollview.scrollTo(scrollPos, 0);
    }

    public Animation scaleFaceUpAnimation() {
        Animation scaleFace = new ScaleAnimation(1.0f, 1.2f, 1.0f, 1.2f, Animation.RELATIVE_TO_SELF, 0.5f, Animation.RELATIVE_TO_SELF, 0.5f);
        scaleFace.setDuration(500);
        scaleFace.setFillAfter(true);
        scaleFace.setInterpolator(new AccelerateInterpolator());
        Animation.AnimationListener scaleFaceAnimationListener = new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation arg0) {
                isFaceDown = false;
            }

            @Override
            public void onAnimationRepeat(Animation arg0) {
            }

            @Override
            public void onAnimationEnd(Animation arg0) {
                if (faceTimer != null) {
                    faceTimer.cancel();
                    faceTimer = null;
                }

                faceTimer = new Timer();
                if (faceAnimationSchedule != null) {
                    faceAnimationSchedule.cancel();
                    faceAnimationSchedule = null;
                }
                faceAnimationSchedule = new TimerTask() {
                    @Override
                    public void run() {
                        faceScaleHandler.sendEmptyMessage(0);
                    }
                };
                faceTimer.schedule(faceAnimationSchedule, 750);
            }
        };
        scaleFace.setAnimationListener(scaleFaceAnimationListener);
        return scaleFace;
    }

    public Animation scaleFaceDownAnimation(int duration) {
        Animation scaleFace = new ScaleAnimation(1.2f, 1.0f, 1.2f, 1.0f, Animation.RELATIVE_TO_SELF, 0.5f, Animation.RELATIVE_TO_SELF, 0.5f);
        scaleFace.setDuration(duration);
        scaleFace.setFillAfter(true);
        scaleFace.setInterpolator(new AccelerateInterpolator());
        Animation.AnimationListener scaleFaceAnimationListener = new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation arg0) {
            }

            @Override
            public void onAnimationRepeat(Animation arg0) {
            }

            @Override
            public void onAnimationEnd(Animation arg0) {
                isFaceDown = true;
            }
        };
        scaleFace.setAnimationListener(scaleFaceAnimationListener);
        return scaleFace;
    }

    public void stopAutoScrolling() {
        if (scrollTimer != null) {
            scrollTimer.cancel();
            scrollTimer = null;
        }
    }


}
