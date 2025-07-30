package com.photoandvideoeditor.activities

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import com.balysv.materialripple.MaterialRippleLayout
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import com.karumi.dexter.Dexter
import com.karumi.dexter.MultiplePermissionsReport
import com.karumi.dexter.PermissionToken
import com.karumi.dexter.listener.DexterError
import com.karumi.dexter.listener.PermissionRequest
import com.karumi.dexter.listener.multi.MultiplePermissionsListener
import com.photoandvideoeditor.BuildConfig
import com.photoandvideoeditor.MyApplication
import com.photoandvideoeditor.R
import com.photoandvideoeditor.adapters.SliderAdapter
import com.photoandvideoeditor.dialog.DetailsDialog
import com.photoandvideoeditor.dialog.UpdateDialog
import com.photoandvideoeditor.picker.ImageCaptureManager
import com.photoandvideoeditor.utils.Helper
import com.photoandvideoeditor.utils.HomeKeys
import com.photoandvideoeditor.utils.setSafetyPadding
import com.photoandvideoeditor.video_maker.activity.MainActivity
import com.smarteist.autoimageslider.SliderAnimations
import com.smarteist.autoimageslider.SliderView
import java.io.IOException
import java.util.Objects

class HomeActivity : BaseActivity() {

    //    private lateinit var binding: ActivityPolishHomeBinding
    private var imageCaptureManager: ImageCaptureManager? = null

    //    private var mInterstitialAd: InterstitialAd? = null
    companion object {
        @JvmField
        var mInterstitialAd: InterstitialAd? = null
    }

    private var adRequest: AdRequest? = null
    private lateinit var rleVideo: LinearLayout
    private lateinit var rleCollage: LinearLayout
    private lateinit var rleCamera: LinearLayout
    private lateinit var rleGallery: LinearLayout

    //    private lateinit var btnTryNow: MaterialRippleLayout
    private lateinit var btnBuyNow: MaterialRippleLayout
    private lateinit var proVersion: ImageView
    private lateinit var btnSetting: ImageView
    private lateinit var imgSlider: SliderView
    private var checkVersionFlag: Boolean = false
    private var updateFlag: Boolean = false

    private lateinit var adView: FrameLayout

    // private final int MANAGE_FILE_ACCESS_REQ_CODE = 6237;
//    var appContext: Context? = null

    private var storge_permissions = arrayOf<String?>(
        Manifest.permission.CAMERA,
        Manifest.permission.WRITE_EXTERNAL_STORAGE,
        Manifest.permission.READ_EXTERNAL_STORAGE,
//        Manifest.permission.READ_PHONE_STATE,
    )

    @RequiresApi(api = Build.VERSION_CODES.TIRAMISU)
    var storge_permissions_33 = arrayOf<String?>(
        Manifest.permission.CAMERA,
        Manifest.permission.READ_MEDIA_IMAGES,
        Manifest.permission.READ_MEDIA_AUDIO,
        Manifest.permission.POST_NOTIFICATIONS,
//        Manifest.permission.READ_PHONE_STATE,
    )

    @SuppressLint("ClickableViewAccessibility")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
//        binding = ActivityPolishHomeBinding.inflate(layoutInflater)
        setContentView(R.layout.activity_polish_home)
        this.setSafetyPadding(findViewById(R.id.home_sub_root))

        // get version check flag
        checkVersionFlag = intent.getBooleanExtra("checkVersion", false)

        val sliderAdapter = SliderAdapter(this)
        sliderAdapter.addItem(R.drawable.home_done_01)
        sliderAdapter.addItem(R.drawable.home_done_02)
        sliderAdapter.addItem(R.drawable.home_done_03)

        initView()

        imgSlider.apply {
            setSliderAdapter(sliderAdapter)
            setSliderTransformAnimation(SliderAnimations.FADETRANSFORMATION)
            autoCycleDirection = SliderView.AUTO_CYCLE_DIRECTION_BACK_AND_FORTH
            scrollTimeInSec = 3 //set scroll delay in seconds :
            startAutoCycle()
//            sliderPager.setOnTouchListener { v: View?, event: MotionEvent? -> true }
        }

        rleVideo.setOnClickListener(this.onClickListener)
        rleCollage.setOnClickListener(this.onClickListener)
        rleCamera.setOnClickListener(this.onClickListener)
        rleGallery.setOnClickListener(this.onClickListener)
        btnSetting.setOnClickListener(this.onClickListener)
        proVersion.setOnClickListener(this.onClickListener)

        this.imageCaptureManager = ImageCaptureManager(this)

//        MobileAds.initialize(this)

        if (!BuildConfig.DEBUG) {
            initializedRemoteConfig()
        } else {
            fcmToken()
        }
    }

    @SuppressLint("CutPasteId")
    private fun initView() {
        rleVideo = findViewById(R.id.relative_layout_edit_video)
        rleCollage = findViewById(R.id.relative_layout_edit_collage)
        rleCamera = findViewById(R.id.relative_layout_edit_camera)
        rleGallery = findViewById(R.id.relative_layout_edit_photo)
        btnBuyNow = findViewById(R.id.btn_buy_now)
        adView = findViewById(R.id.ads_view)

        val tryEditNow = findViewById<MaterialRippleLayout>(R.id.btn_try_now)
        val buyNow = findViewById<MaterialRippleLayout>(R.id.btn_buy_now)

        tryEditNow.setOnClickListener {
            goToNext(HomeKeys.Gallery.name)
        }
        buyNow.setOnClickListener {
            startActivityForResult(
                Intent(
                    this@HomeActivity,
                    PurchaseActivity::class.java
                ), PurchaseActivity.BILLING_REQ_CODE
            )
        }
        proVersion = findViewById(R.id.pro_version)
        btnSetting = findViewById(R.id.imageViewSettings)
        imgSlider = findViewById(R.id.imageSlider)
    }

    @SuppressLint("NonConstantResourceId")
    var onClickListener =
        View.OnClickListener { view: View ->
            when (view.id) {
                R.id.relative_layout_edit_collage -> {
                    goToNext(HomeKeys.Collage.name)
                    return@OnClickListener
                }

                R.id.relative_layout_edit_camera -> {
                    goToNext(HomeKeys.Camera.name)
                    return@OnClickListener
                }

                R.id.relative_layout_edit_photo -> {
                    goToNext(HomeKeys.Gallery.name)
                    return@OnClickListener
                }

                R.id.relative_layout_edit_video -> {
                    goToNext(HomeKeys.Video.name)
                    return@OnClickListener
                }

                R.id.imageViewSettings -> {
                    val intent = Intent(
                        this@HomeActivity,
                        SettingsActivity::class.java
                    )
                    startActivity(intent)
                }
                /* R.id.btn_buy_now -> {
                     startActivityForResult(
                         Intent(
                             this@PolishHomeActivity,
                             PolishBillingActivity::class.java
                         ), PolishBillingActivity.BILLING_REQ_CODE
                     )
                 }*/
                R.id.pro_version -> {
                    startActivityForResult(
                        Intent(
                            this@HomeActivity,
                            PurchaseActivity::class.java
                        ), PurchaseActivity.BILLING_REQ_CODE
                    )
                }

                else -> {}
            }
        }

    private fun goToNext(type: String) {
        val arrPermissions: Array<String?> =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                storge_permissions_33
            } else {
                storge_permissions
            }
        Dexter.withContext(this@HomeActivity).withPermissions(*arrPermissions)
            .withListener(object : MultiplePermissionsListener {
                override fun onPermissionsChecked(multiplePermissionsReport: MultiplePermissionsReport) {
                    if (multiplePermissionsReport.areAllPermissionsGranted()) {
                        when (type) {
                            HomeKeys.Gallery.name -> {
                                val intent = Intent(
                                    this@HomeActivity,
                                    GridPickerActivity::class.java
                                )
                                intent.putExtra(GridPickerActivity.KEY_LIMIT_MAX_IMAGE, 1)
                                intent.putExtra(GridPickerActivity.KEY_LIMIT_MIN_IMAGE, 1)
                                startActivity(intent)
//                                PolishPickerView.builder().setPhotoCount(1)
//                                    .setPreviewEnabled(false).setShowCamera(false)
//                                    .start(this@PolishHomeActivity)
                            }

                            HomeKeys.Camera.name -> {
                                takePhotoFromCamera()
                            }

                            HomeKeys.Collage.name -> {
                                val intent = Intent(
                                    this@HomeActivity,
                                    GridPickerActivity::class.java
                                )
                                intent.putExtra(GridPickerActivity.KEY_LIMIT_MAX_IMAGE, 9)
                                intent.putExtra(GridPickerActivity.KEY_LIMIT_MIN_IMAGE, 2)
                                startActivityForResult(intent, 1001)
                            }

                            HomeKeys.Video.name -> {
                                goToEditVideo()
                            }
                        }
                    }
                    if (multiplePermissionsReport.isAnyPermissionPermanentlyDenied) {
                        DetailsDialog.showDetailsDialog(this@HomeActivity)
                    }
                }

                override fun onPermissionRationaleShouldBeShown(
                    list: List<PermissionRequest>,
                    permissionToken: PermissionToken
                ) {
                    permissionToken.continuePermissionRequest()
                }
            }).withErrorListener { dexterError: DexterError? ->
                Toast.makeText(
                    this@HomeActivity,
                    "Error occurred! ",
                    Toast.LENGTH_SHORT
                ).show()
            }.onSameThread().check()
    }

    private fun goToEditVideo() {
        val intent = Intent(this@HomeActivity, MainActivity::class.java)
        startActivity(intent)
    }

    override fun onPostCreate(bundle: Bundle?) {
        super.onPostCreate(bundle)
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(i: Int, i2: Int, intent: Intent?) {
        if (i == PurchaseActivity.BILLING_REQ_CODE) {
            if (i2 == Activity.RESULT_OK) {
                mInterstitialAd = null
                proVersion.visibility = View.GONE
                btnBuyNow.visibility = View.GONE
            }
            return
        }
        if (i2 != -1) {
            super.onActivityResult(i, i2, intent)
        } else if (i == 1) {
            if (this.imageCaptureManager == null) {
                this.imageCaptureManager = ImageCaptureManager(this)
            }
            Handler(Looper.getMainLooper()).post { this@HomeActivity.imageCaptureManager?.galleryAddPic() }
            val intent2 = Intent(applicationContext, EditorActivity::class.java)
            intent2.putExtra(
                GridPickerActivity.KEY_SELECTED_PHOTOS,
                this.imageCaptureManager?.currentPhotoPath
            )
            startActivity(intent2)
        }
    }

    override fun onStart() {
        super.onStart()
    }

    override fun onRestart() {
        super.onRestart()

        if (updateFlag) {
            showUpdateDialog()
        }
    }

    override fun onResume() {
        super.onResume()
        if (Helper.isPremium()) {
            proVersion.visibility = View.GONE
            btnBuyNow.visibility = View.GONE
        } else {
//            initInterstitialAd()
            adView.removeAllViews()
            adView.addView(MyApplication.bannerAdView)
        }
    }

    override fun onStop() {
        super.onStop()
//        if(::adView.isInitialized) {
        adView.removeAllViews()
//        }
    }

    private fun initializedRemoteConfig() {
        if (checkVersionFlag) {
            if (FirebaseApp.getApps(this).isNotEmpty()) {
//                Handler(Looper.getMainLooper()).postDelayed({
                    // Your config code...
                    Log.e(
                        "RemoteConfig",
                        "initializedRemoteConfig: ${FirebaseApp.getInstance().name}"
                    )

                    try {
                        val remoteConfig = FirebaseRemoteConfig.getInstance()

                        // Optional: Configure settings
                        val configSettings = FirebaseRemoteConfigSettings.Builder()
                            .setMinimumFetchIntervalInSeconds(3600) // For production
                            .build()

                        remoteConfig.setConfigSettingsAsync(configSettings)

                        remoteConfig.fetchAndActivate()
                            .addOnCompleteListener { task ->
                                if (task.isSuccessful) {
                                    val updated = task.result
                                    Log.d(
                                        "RemoteConfig",
                                        "Fetch successful: $updated ${task.exception}"
                                    )

                                    // ✅ Get your key value here
                                    val myValue = try {
                                        remoteConfig.getString("version").toInt()
                                    } catch (e: Exception) {
                                        0
                                    }

                                    if (myValue > BuildConfig.VERSION_CODE) {
                                        Log.d(
                                            "RemoteConfig",
                                            "Value for key: $myValue code:${BuildConfig.VERSION_CODE} update available"
                                        )
                                        updateFlag = true
                                        showUpdateDialog()
                                    } else {
                                        Log.d(
                                            "RemoteConfig",
                                            "Value for key: $myValue code:${BuildConfig.VERSION_CODE} no update"
                                        )
                                    }
                                } else {
                                    Log.e("RemoteConfig", "Fetch failed", task.exception)
                                }
                            }
                    } catch (e: Exception) {
                        Log.e("RemoteConfig", "initializedRemoteConfig: $e")
                    }
//                }, 3000)
            } else {
                Log.e("RemoteConfig", "initializedRemoteConfig: false")
            }
        }
    }

    private fun fcmToken() {
        FirebaseMessaging.getInstance().token
            .addOnCompleteListener { task ->
                if (!task.isSuccessful) {
                    Log.w("notify_tag", "Fetching FCM registration token failed", task.exception)
                    return@addOnCompleteListener
                }

                // ✅ Get new FCM registration token
                val token = task.result
                Log.d("notify_tag", "FCM packageName: ${application.packageName}")
                Log.d("notify_tag", "FCM Token: $token")
                // token
                // symphony = f4UmZYQKRiGo4GV0KUYJDv:APA91bFJZFN3oZdvkaiJRSMTu-Le5Fh0H9zMcruHony24ZXayKkqiKN8g7hZ9PN3yOJmxtAA2qDNUAAWeVmgZhOF8akb0EKVMqDVPrS25GPCL1tcYPhKVOM
                // Send to your server if needed
            }
    }

    private fun showUpdateDialog() {
        UpdateDialog(this).show()
    }

    fun takePhotoFromCamera() {
        try {
            this.imageCaptureManager?.dispatchTakePictureIntent()
                ?.let { startActivityForResult(it, 1) }
        } catch (e: IOException) {
            e.printStackTrace()
        } catch (e: ActivityNotFoundException) {
            e.printStackTrace()
        }
    }

    override fun onDestroy() {
        Helper.clean()
        super.onDestroy()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        super.onBackPressed()
        finish()
    }

    private fun initInterstitialAd() {
        adRequest = AdRequest.Builder().build()

        InterstitialAd.load(
            Objects.requireNonNull<HomeActivity>(this),
            getResources().getString(R.string.interstitial),
            adRequest!!,
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(interstitialAd: InterstitialAd) {
                    // The mInterstitialAd reference will be null until
                    // an ad is loaded.
                    mInterstitialAd = interstitialAd
                }

                override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                    // Handle the error

                    mInterstitialAd = null
                }
            })
    }
}
