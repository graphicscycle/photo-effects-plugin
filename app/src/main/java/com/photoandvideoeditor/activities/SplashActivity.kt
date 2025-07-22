package com.photoandvideoeditor.activities

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.animation.AnimationUtils
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.anjlab.android.iab.v3.BillingProcessor
import com.anjlab.android.iab.v3.BillingProcessor.IBillingHandler
import com.anjlab.android.iab.v3.PurchaseInfo
import com.photoandvideoeditor.R
import com.photoandvideoeditor.utils.Helper
import com.photoandvideoeditor.utils.setStatusBarDarkText
import com.photoandvideoeditor.video_maker.util.Ads_Preference

@SuppressLint("CustomSplashScreen")
class SplashActivity : AppCompatActivity(), IBillingHandler {
    private var billProcessor: BillingProcessor? = null

    public override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_polish_splash)
        this.setStatusBarDarkText(false)

        val ads_preference = Ads_Preference(this)
        ads_preference.admoB_ADS_CLICK_COUNT = getString(R.string.adsCount)
//        ads_preference._admob_banner_id = getString(R.string.banner_id)
//        ads_preference._admob_interstitial_id = getString(R.string.interstitial)

        Helper.initInstance(applicationContext)

        val animation = AnimationUtils.loadAnimation(this, R.anim.enter_from_bottom)
//        val animation1 = AnimationUtils.loadAnimation(this, R.anim.enter_from_bottom_delay)

        findViewById<View>(R.id.imageViewLogo).startAnimation(animation)
        Handler(Looper.getMainLooper()).postDelayed({
            startToMainActivity()
        }, 2000)

        billProcessor = BillingProcessor(
            applicationContext, resources.getString(R.string.play_console_license),
            this
        )
        billProcessor!!.initialize()
    }

    public override fun onDestroy() {
        super.onDestroy()
        Runtime.getRuntime().gc()
    }

    private fun startToMainActivity() {
        startActivity(Intent(this, HomeActivity::class.java).apply {
            putExtra("checkVersion", true)
        })
        finish()
    }


    override fun onProductPurchased(productId: String, details: PurchaseInfo?) {
    }

    override fun onPurchaseHistoryRestored() {
    }

    override fun onBillingError(errorCode: Int, error: Throwable?) {
    }

    override fun onBillingInitialized() {
        val premium = resources.getString(R.string.product_id)
        val purchaseTransactionDetails = billProcessor!!.getPurchaseInfo(premium)

        // Log.e("Purchase Details",  Objects.requireNonNull(purchaseTransactionDetails).purchaseInfo.purchaseData.productId);
        if (purchaseTransactionDetails != null) {
            Helper.setPremiumState(true)
        }

        Handler(Looper.getMainLooper()).postDelayed(
            { this@SplashActivity.startToMainActivity() },
            2000
        )
    }
}
