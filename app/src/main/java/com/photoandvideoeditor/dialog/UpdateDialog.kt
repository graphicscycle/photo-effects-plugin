package com.photoandvideoeditor.dialog

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.net.Uri

class UpdateDialog(val context: Context) {


    private lateinit var dialog: AlertDialog
    private var forceUpdate: Boolean = true
    private var title: String = "Available update"
    private var message: String = "A new version of Photo Video Editor & Maker App is available. Please update the app and enjoy new feature."
    private var updateUrl: String = "https://play.google.com/store/apps/details?id=" + context.applicationContext.packageName

    fun show() {
        val builder = AlertDialog.Builder(context)
        builder.setTitle(title)
        builder.setMessage(message)

        builder.setPositiveButton("Update") { _, _ ->
            openPlayStore()
        }

        if (!forceUpdate) {
            builder.setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
            }
        } else {
            builder.setCancelable(false)
        }

        dialog = builder.create()
        dialog.show()
    }

    private fun openPlayStore() {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(updateUrl))
            intent.setPackage("com.android.vending") // opens Play Store
            context.startActivity(intent)
        } catch (e: Exception) {
            // fallback to browser
            val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(updateUrl))
            context.startActivity(browserIntent)
        }
    }
}