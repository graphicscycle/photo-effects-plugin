package com.photoandvideoeditor

import android.app.Application
import android.content.Context
import com.google.firebase.FirebaseApp

class MyApp : Application() {
    companion object {
        lateinit var appContext: Context
    }

    override fun onCreate() {
        super.onCreate()
        appContext = applicationContext
        FirebaseApp.initializeApp(appContext)
    }
}