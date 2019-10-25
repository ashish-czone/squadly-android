package com.czone.squadly;


import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.czone.squadly.utils.AppState
import com.czone.squadly.utils.Utils
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

class MyFirebaseMessagingService : FirebaseMessagingService() {

    val TAG = "MyFirebaseService"

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        Log.d(TAG, "From: ${remoteMessage?.from}")
        Log.d(TAG, remoteMessage.data.getValue("type"))

        //If this is a message of type 'matches'
        if(AppState.prefs.getBoolean("matches", false)){
            // Check if message contains a notification payload.
            remoteMessage?.notification?.let {
                Log.d(TAG, "Message Notification Body: ${it.body}")
                //Message Services handle notification
                val notification = NotificationCompat.Builder(this)
                    .setContentTitle(remoteMessage.from)
                    .setContentText(it.body)
                    .setSmallIcon(R.mipmap.ic_launcher)
                    .build()
                val manager = NotificationManagerCompat.from(applicationContext)
                manager.notify(/*notification id*/0, notification)

            }
        }

        if(AppState.prefs.getBoolean("messages", false)){
            // Check if message contains a notification payload.
            remoteMessage?.notification?.let {
                Log.d(TAG, "Message Notification Body: ${it.body}")
                //Message Services handle notification
                val notification = NotificationCompat.Builder(this)
                    .setContentTitle(remoteMessage.from)
                    .setContentText(it.body)
                    .setSmallIcon(R.mipmap.ic_launcher)
                    .build()
                val manager = NotificationManagerCompat.from(applicationContext)
                manager.notify(/*notification id*/0, notification)

            }
        }

    }

    override fun onNewToken(token: String) {
        Utils.sendFCMTokenToServer(token)
    }

}
