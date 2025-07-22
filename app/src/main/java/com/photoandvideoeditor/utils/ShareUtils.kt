package com.photoandvideoeditor.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import com.photoandvideoeditor.BuildConfig
import java.io.File

object ShareUtils {
    interface FileUriCreator {
        val uri: Uri
    }

    @JvmStatic
    fun shareImage(context: Context, imagePath: String, packageId: String) {

        if (packageId != "com.photoandvideoeditor" && context.packageManager.getLaunchIntentForPackage(
                packageId
            ) == null
        ) {
            Toast.makeText(context, "Please first install the app", Toast.LENGTH_SHORT).show()
            context.startActivity(
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id=$packageId")
                )
            )
        } else {
            val fileUriCreator = object : FileUriCreator {
                override val uri: Uri
                    get() = FileProvider.getUriForFile(
                        context,
                        BuildConfig.APPLICATION_ID + ".fileprovider", File(imagePath)
                    )
            }
            try {
                val intent = Intent(Intent.ACTION_SEND)
                if (packageId != "com.photoandvideoeditor") intent.setPackage(packageId)
                intent.type = "image/jpeg"
                intent.putExtra(Intent.EXTRA_STREAM, fileUriCreator.uri)
                context.startActivity(Intent.createChooser(intent, "Share Image"))
            } catch (ex: Exception) {
                Toast.makeText(context, "Please first install the app", Toast.LENGTH_SHORT).show()
                context.startActivity(
                    Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("https://play.google.com/store/apps/details?id=$packageId")
                    )
                )
            }
        }
    }
}