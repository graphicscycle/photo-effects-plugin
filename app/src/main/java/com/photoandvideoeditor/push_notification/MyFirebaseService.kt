package com.photoandvideoeditor.push_notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresPermission
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.photoandvideoeditor.BuildConfig
import com.photoandvideoeditor.R
import com.photoandvideoeditor.activities.SplashActivity

class MyFirebaseService() : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)

        message.notification?.let { notify ->

            val title = notify.title.toString()
            val desc = notify.body.toString()
            Log.d("notify_tag", "onMessageReceived: $title")

            if (BuildConfig.DEBUG) {
                showNotification(title, desc)
                Log.d("notify_tag", "onMessageReceived: DEBUG: $title")

            } else if (title != "test") {
                showNotification(title, desc)
                Log.d("notify_tag", "onMessageReceived: Release: go: $title")
            } else {
                Log.d("notify_tag", "onMessageReceived: Release: not go: $title")
            }
        }
    }

    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    private fun showNotification(title: String, message: String) {
        createNotificationChannel()

        val intent = Intent(
            this,
            SplashActivity::class.java
        ) // change to your target Activity
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)

        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_IMMUTABLE
        )

        val notificationBuilder: NotificationCompat.Builder =
            NotificationCompat.Builder(this, "CHANNEL_ID")
                .setSmallIcon(R.drawable.ic_logo) // Replace with your icon
                .setLargeIcon(BitmapFactory.decodeResource(resources, R.drawable.ic_logo))
                .setContentTitle(title)
                .setContentText(message)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)

        val notificationManager = NotificationManagerCompat.from(this)

        notificationManager?.notify(0, notificationBuilder.build())
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name: CharSequence = "FirebaseChannel"
            val description = "Channel for Firebase messages"
            val importance = NotificationManager.IMPORTANCE_DEFAULT
            val channel = NotificationChannel("CHANNEL_ID", name, importance)
            channel.description = description

            val notificationManager = NotificationManagerCompat.from(this)
            notificationManager.createNotificationChannel(channel)
        }
    }
}
