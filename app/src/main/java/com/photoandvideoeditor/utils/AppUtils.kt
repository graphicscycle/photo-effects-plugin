package com.photoandvideoeditor.utils

import android.app.Activity
import android.os.Build
import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding


class AppUtils {
}

fun Activity.setStatusBarDarkText(dark: Boolean){
    val controller = WindowCompat.getInsetsController(window, window.decorView)
    controller.isAppearanceLightStatusBars = dark // ✅ Dark icons (on light bg)
}

fun Activity.setSafetyPadding(view: View){
    ViewCompat.setOnApplyWindowInsetsListener(view) { v, insets ->
        val systemBars = insets.getInsets(
            WindowInsetsCompat.Type.systemBars()
                    or WindowInsetsCompat.Type.displayCutout()
        )
        v.updatePadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
        insets
    }
}

// Helper method to detect low-end devices
fun isLowEndDevice(): Boolean {
    // Criteria for low-end devices
    return (Runtime.getRuntime().maxMemory() <= 100663296 ||  // <= 96MB
            // Old devices
            Build.MODEL.contains("SM-J") ||  // Samsung J series
            Build.MODEL.contains("Redmi Go") ||
            Build.MODEL.contains("Moto E"))
}