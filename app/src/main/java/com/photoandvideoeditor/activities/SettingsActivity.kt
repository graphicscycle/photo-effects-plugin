package com.photoandvideoeditor.activities

import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.MenuItem
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdView
import com.google.android.gms.tasks.Task
import com.google.android.play.core.review.ReviewInfo
import com.google.android.play.core.review.ReviewManagerFactory
import com.photoandvideoeditor.BuildConfig
import com.photoandvideoeditor.R
import com.photoandvideoeditor.dialog.RateDialog
import com.photoandvideoeditor.utils.Helper
import com.photoandvideoeditor.utils.setSafetyPadding


class SettingsActivity : AppCompatActivity() {

//    var relativeLayoutShare: LinearLayout? = null
//    var relativeLayoutRate: LinearLayout? = null
//    var relativeLayoutFeedBack: LinearLayout? = null
//    var relativeLayoutPrivacy: LinearLayout? = null
//    var linearLayoutTerms: LinearLayout? = null
//    var relativeLayoutApps: LinearLayout? = null
//    private var adView: AdView? = null
//    private var adRequest: AdRequest? = null

    @SuppressLint("UseKtx")
    public override fun onCreate(bundle: Bundle?) {
        super.onCreate(bundle)

        enableEdgeToEdge()
        setContentView(R.layout.activity_polish_settings)
        this.setSafetyPadding(findViewById(R.id.linearLayoutEditorContent))

        setSupportActionBar(findViewById(R.id.toolbar))
        supportActionBar!!.setDisplayHomeAsUpEnabled(true)
        supportActionBar!!.title = "Settings"

        if (!Helper.isPremium()) {
            //init Ads
            // MobileAds.initialize(PolishSettingsActivity.this, (OnInitializationCompleteListener) initializationStatus -> { });
            val adView: AdView = findViewById(R.id.adView)
            val adRequest = AdRequest.Builder().build()
            adView.loadAd(adRequest)
        }


        val relativeLayoutShare = findViewById<LinearLayout>(R.id.linearLayoutShare)
        val relativeLayoutRate = findViewById<LinearLayout>(R.id.linearLayoutRate)
        val relativeLayoutFeedBack = findViewById<LinearLayout>(R.id.linearLayoutFeedback)
        val relativeLayoutPrivacy = findViewById<LinearLayout>(R.id.linearLayoutPrivacy)
        val linearLayoutTerms = findViewById<LinearLayout>(R.id.linearLayoutTerms)
        val relativeLayoutApps = findViewById<LinearLayout>(R.id.linearLayoutApps)

        supportActionBar?.setHomeAsUpIndicator(R.drawable.ic_back_dark)

        relativeLayoutShare.setOnClickListener {
            val myapp = Intent(Intent.ACTION_SEND)
            myapp.setType("text/plain")
            myapp.putExtra(
                Intent.EXTRA_TEXT,
                """Download this awesome Photo Video Editor & Maker app
 https://play.google.com/store/apps/details?id=${BuildConfig.APPLICATION_ID}
  """
            )
            startActivity(myapp)
        }

        relativeLayoutRate.setOnClickListener {
            try {
                // Try to open Play Store app
                startActivity(
                    Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("https://play.google.com/store/apps/details?id=$packageName")
                    )
                )
            } catch (e: ActivityNotFoundException) {
                // Fallback to browser if Play Store is not installed
                startActivity(
                    Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("market://details?id=$packageName")
                    )
                )
            }
        }

        relativeLayoutFeedBack.setOnClickListener {
            val recipients = arrayOf<String>(
                resources.getString(R.string.email_feedback)
            )
            val subject = "Feedback on " + getString(R.string.app_name)
            val body = "Write your feedback here"

            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("mailto:"))
            intent.putExtra(Intent.EXTRA_EMAIL, recipients)
            intent.putExtra(Intent.EXTRA_SUBJECT, subject)
            intent.putExtra(Intent.EXTRA_TEXT, body)
            try {
                startActivity(intent)
            } catch (ex: ActivityNotFoundException) {
                Toast.makeText(this, R.string.email_app_not_installed, Toast.LENGTH_SHORT).show()
            }
        }

        relativeLayoutPrivacy.setOnClickListener {
            try {
                this@SettingsActivity.startActivity(
                    Intent(
                        "android.intent.action.VIEW",
                        Uri.parse(getString(R.string.policy_url))
                    )
                )
            } catch (ignored: Exception) {
            }
        }
        linearLayoutTerms.setOnClickListener {
            try {
                this@SettingsActivity.startActivity(
                    Intent(
                        "android.intent.action.VIEW",
                        Uri.parse(getString(R.string.terms_url))
                    )
                )
            } catch (ignored: Exception) {
            }
        }

        relativeLayoutApps.setOnClickListener {
            Log.d("qq", "moreApp")
            try {
                startActivity(
                    Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse(getString(R.string.developer_account_link))
                    )
                )
            } catch (anfe: ActivityNotFoundException) {
                startActivity(
                    Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("market://search?q=pub:Photo Collage Social")
                    )
                )
            }
        }
    }

    fun askRatings() {
        val manager = ReviewManagerFactory.create(this)
        val request = manager.requestReviewFlow()
        request.addOnCompleteListener { task: Task<ReviewInfo?> ->
            if (task.isSuccessful) {
                // We can get the ReviewInfo object
                val reviewInfo = task.result
                val flow = manager.launchReviewFlow(
                    this,
                    reviewInfo!!
                )
                flow.addOnCompleteListener { task2: Task<Void?>? ->
                    RateDialog(this, false).show()
                }
            } else {
                // There was some problem, continue regardless of the result.
            }
        }
    }

    override fun onOptionsItemSelected(menuItem: MenuItem): Boolean {
        if (menuItem.itemId == 16908332) {
            onBackPressed()
        }
        return super.onOptionsItemSelected(menuItem)
    }


    override fun onDestroy() {
        super.onDestroy()
    }
}
