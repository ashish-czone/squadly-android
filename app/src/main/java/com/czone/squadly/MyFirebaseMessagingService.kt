package com.czone.squadly;


import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.czone.squadly.utils.AppState
import com.czone.squadly.utils.Utils
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.app.NotificationChannel
import android.app.TaskStackBuilder
import android.content.Context
import android.graphics.Bitmap
import android.media.RingtoneManager
import com.czone.squadly.view.activities.main_activity.MainActivity
import com.czone.squadly.view.activities.splash_activity_screen.SplashActivity
import java.util.*


class MyFirebaseMessagingService : FirebaseMessagingService() {

    val TAG = "MyFirebaseService"

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        // TODO(developer): Handle FCM messages here.
        // Not getting messages here? See why this may be: https://goo.gl/39bRNJ
        Log.d(TAG, "From: ${remoteMessage.from}")

        // Check if message contains a data payload.
        remoteMessage.data.isNotEmpty().let {
            Log.d(TAG, "Message data payload: " + remoteMessage.data)
            Log.d(TAG, "yo" + AppState.prefs.getBoolean("matches", true))
            Log.d(TAG, "yo" + AppState.prefs.getBoolean("messages", true))
            Log.d(TAG, "yo" + AppState.prefs.getBoolean("messages", true))
            if (remoteMessage.data["msgType"] == "messages") {

                if (AppState.prefs.getBoolean("messages", true)) {

                    showNotification(
                        remoteMessage.data["body"]/*"body_rht"*/,
                        remoteMessage.data["title"]/*rohit*/,
                        "",
                        null
                    )
                    Log.d(TAG, "Message data payload: " + remoteMessage.data["msgType"])
                    /*val notification = NotificationCompat.Builder(this, "default")
                        .setContentTitle("demo")
                        .setContentText("demo11")
                        .setSmallIcon(R.mipmap.ic_launcher_round)
                        .build()
                    val manager = NotificationManagerCompat.from(applicationContext)
                    manager.notify(*//*notification id*//*12345, notification)*/
                }
            } else {
                if (AppState.prefs.getBoolean("matches", true)) {
                    Log.d(TAG, "Message data payload: " + remoteMessage.data.get("msgType"))
                    val notification = NotificationCompat.Builder(this, "default")
                        .setContentTitle(remoteMessage.from)
                        .setContentText(remoteMessage.notification?.body)
                        .setSmallIcon(R.drawable.splash_logo)
                        .build()
                    val manager = NotificationManagerCompat.from(applicationContext)
                    manager.notify(/*notification id*/0, notification)
                }
            }

        }

        // Check if message contains a notification payload.
        remoteMessage.notification?.let {
            Log.d(TAG, "Message Notification Body: ${it.body}")
        }

        //If this is a message of type 'matches'
        if (AppState.prefs.getBoolean("matches", true)) {
            // Check if message contains a notification payload.
            remoteMessage.notification?.let {
                Log.d(TAG, "Message Notification Body: ${it.body}")
                //Message Services handle notification
                val notification = NotificationCompat.Builder(this, "default")
                    .setContentTitle(remoteMessage.from)
                    .setContentText(it.body)
                    .setSmallIcon(R.drawable.splash_logo)
                    .build()
                val manager = NotificationManagerCompat.from(applicationContext)
                manager.notify(/*notification id*/0, notification)

            }
        }
//
//        if(AppState.prefs.getBoolean("messages", false)){
//            // Check if message contains a notification payload.
//            remoteMessage?.notification?.let {
//                Log.d(TAG, "Message Notification Body: ${it.body}")
//                //Message Services handle notification
//                val notification = NotificationCompat.Builder(this)
//                    .setContentTitle(remoteMessage.from)
//                    .setContentText(it.body)
//                    .setSmallIcon(R.mipmap.ic_launcher)
//                    .build()
//                val manager = NotificationManagerCompat.from(applicationContext)
//                manager.notify(/*notification id*/0, notification)

//            }
//        }

    }

    override fun onNewToken(token: String) {

        val currentFirebaseToken = AppState.create().getState("firebase_token")
        if (currentFirebaseToken != token) {
            AppState.create().saveState("old_firebase_token", currentFirebaseToken!!)
            AppState.create().saveState("firebase_token", token)
        }
    }

    private fun showNotification(body: String?, title: String?, msgType: String, image: Bitmap?) {

        val onboardingIntent = Intent(this, SplashActivity::class.java)
        val intent = Intent(this, MainActivity::class.java)
        // Construct the PendingIntent for your Notification
        val stackBuilder = TaskStackBuilder.create(this)
        // This uses android:parentActivityName and
        // android.support.PARENT_ACTIVITY meta-userData by default
        if (true) {
            stackBuilder.addNextIntentWithParentStack(onboardingIntent)
        } else {
            stackBuilder.addNextIntentWithParentStack(intent)
        }
        val pendingIntent = stackBuilder.getPendingIntent(99, PendingIntent.FLAG_UPDATE_CURRENT)
        val notificationManager =
            getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val notificationBuilder: NotificationCompat.Builder
        notificationBuilder =
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    "12345678",
                    "Profoundly android",
                    NotificationManager.IMPORTANCE_DEFAULT
                )
                notificationManager.createNotificationChannel(channel)
                NotificationCompat.Builder(this, "12345678")
            } else {
                NotificationCompat.Builder(this, "default")
            }

        val defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        notificationBuilder.setSmallIcon(R.drawable.splash_logo)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().also {
                it.setBigContentTitle(title)
                it.bigText(body)
            })
            .setAutoCancel(true)
            .setSound(defaultSoundUri)
            .setContentIntent(pendingIntent)
        try {
            if (image != null) {
                notificationBuilder.setLargeIcon(image)
            }
        } catch (e: OutOfMemoryError) {
        }

        val msgId: Int = try {
            generateRandomInt(Integer.MAX_VALUE)
        } catch (ex: NumberFormatException) {
            1234
        }
        notificationManager.notify(msgId, notificationBuilder.build())
    }

    private fun generateRandomInt(upperRange: Int): Int {
        val random = Random()
        return random.nextInt(upperRange)
    }
}
