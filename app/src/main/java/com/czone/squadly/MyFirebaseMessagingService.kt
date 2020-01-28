package com.czone.squadly


import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.app.NotificationChannel
import android.app.TaskStackBuilder
import android.content.Context
import android.media.RingtoneManager
import com.czone.squadly.utils.AppConstants.CHANNEL_ID
import com.czone.squadly.utils.AppConstants.FIREBASE_TOKEN
import com.czone.squadly.utils.AppConstants.MATCHES
import com.czone.squadly.utils.AppConstants.MESSAGES
import com.czone.squadly.utils.AppConstants.OLD_FIREBASE_TOKEN
import com.czone.squadly.utils.Preferences
import com.czone.squadly.views.activities.starting_screens.HomeActivity
import com.czone.squadly.views.activities.starting_screens.SplashActivity
import java.util.*


class MyFirebaseMessagingService : FirebaseMessagingService() {

    private val logTag = "MyFirebaseService"

    lateinit var appPreferences: Preferences

    override fun onCreate() {
        Log.i(logTag, "here for firebase")
        appPreferences = MyApplication.myApplication.appComponent.getPreferences()
        super.onCreate()
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        Log.d(logTag, "From: ${remoteMessage.from}")

        // Check if message contains a data payload.
        remoteMessage.data.isNotEmpty().let {
            Log.d(logTag, "Message data payload: " + remoteMessage.data)
            if (remoteMessage.data["msgType"] == "messages") {

                if (appPreferences.getStateBoolean(MESSAGES)) {

                    showNotification(
                        remoteMessage.data["body"],
                        remoteMessage.data["title"],
                        remoteMessage.data["msgType"]!!
                        /*,"",
                        null*/
                    )
                    Log.d(logTag, "Message data payload: " + remoteMessage.data["msgType"])
                }
            } else if (remoteMessage.data["msgType"] == "match") {
                if (appPreferences.getStateBoolean(MATCHES)) {
                    Log.d(logTag, "Message data payload: " + remoteMessage.data["msgType"])
                    showNotification(
                        remoteMessage.data["body"],
                        remoteMessage.data["title"],
                        remoteMessage.data["msgType"]!!,
                        remoteMessage.data["match_id"]!!
                    )
                    Log.d(logTag, "Message data payload: " + remoteMessage.data["msgType"])
                }
            } else
                showNotification(
                    remoteMessage.data["body"],
                    remoteMessage.data["title"],
                    remoteMessage.data["msgType"]!!
                    /*,"",
                    null*/
                )

        }

        // Check if message contains a notification payload.
        remoteMessage.notification?.let {
            Log.d(logTag, "Message Notification Body: ${it.body}")
        }

        //If this is a message of type 'matches'
        if (appPreferences.getStateBoolean(MATCHES)) {
            // Check if message contains a notification payload.
            remoteMessage.notification?.let {
                Log.d(logTag, "Message Notification Body: ${it.body}")
                //Message Services handle notification
                val notification = NotificationCompat.Builder(this, "default")
                    .setContentTitle(remoteMessage.from)
                    .setContentText(it.body)
                    .setSmallIcon(R.mipmap.ic_launcher_round)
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
//                    .setSmallIcon(R.mipmap.ic_launcher_square)
//                    .build()
//                val manager = NotificationManagerCompat.from(applicationContext)
//                manager.notify(/*notification id*/0, notification)

//            }
//        }

    }

    override fun onNewToken(token: String) {
        Log.i(logTag, "here for firebase2")
        val currentFirebaseToken = appPreferences.getState(FIREBASE_TOKEN)
        if (currentFirebaseToken != token) {
            appPreferences.saveState(OLD_FIREBASE_TOKEN, currentFirebaseToken!!)
            appPreferences.saveState(FIREBASE_TOKEN, token)
        }
    }

    private fun showNotification(
        body: String?,
        title: String?,
        msgType: String,
        matchId: String = ""
    ) {

        var pendingIntent: PendingIntent? = null
        if (msgType == "messages") {
            val intent = Intent(this, HomeActivity::class.java)
            // Construct the PendingIntent for your Notification
            val stackBuilder = TaskStackBuilder.create(this)
            // This uses android:parentActivityName and
            // android.support.PARENT_ACTIVITY meta-userData by default

            // add parents of MainActivity to parent stack
            //stackBuilder.addParentStack(MainActivity::class.java)
            // add intent to the task stack
            stackBuilder.addNextIntent(intent)
            stackBuilder.getPendingIntent(99, PendingIntent.FLAG_UPDATE_CURRENT)
        } else if (msgType.contains("match", ignoreCase = true)) {
            val intent = Intent(this, SplashActivity::class.java)
            intent.putExtra("match_id", matchId)
            pendingIntent =
                PendingIntent.getActivity(this, 99, intent, PendingIntent.FLAG_UPDATE_CURRENT)
        } else if (msgType.contains(
                "onboarding",
                ignoreCase = true
            ) || msgType.contains("invite_code", ignoreCase = true)
        ) {
            val intent = Intent(this, SplashActivity::class.java)
            pendingIntent =
                PendingIntent.getActivity(this, 99, intent, PendingIntent.FLAG_UPDATE_CURRENT)
        }

        val notificationManager =
            getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val notificationBuilder: NotificationCompat.Builder
        notificationBuilder =
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Squadly android",
                    NotificationManager.IMPORTANCE_DEFAULT
                )
                notificationManager.createNotificationChannel(channel)
                NotificationCompat.Builder(this, CHANNEL_ID)
            } else {
                NotificationCompat.Builder(this, "default")
            }

        val defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        notificationBuilder.setSmallIcon(R.mipmap.ic_launcher_round)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().also {
                it.setBigContentTitle(title)
                it.bigText(body)
            })
            .setAutoCancel(true)
            .setSound(defaultSoundUri)

        if (pendingIntent != null)
            notificationBuilder.setContentIntent(pendingIntent)
        /*try {
            if (image != null) {
                notificationBuilder.setLargeIcon(image)
            }
        } catch (e: OutOfMemoryError) {
        }*/

        val msgId: Int = try {
            // generate random integer
            Random().nextInt(Integer.MAX_VALUE)
        } catch (ex: NumberFormatException) {
            1234
        }
        notificationManager.notify(msgId, notificationBuilder.build())
    }

}
