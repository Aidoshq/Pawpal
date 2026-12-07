package com.example.pawpal

import com.example.pawpal.domain.model.Pet

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class PawPalMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)

        Log.d("PawPalFCM", "FCM Token: $token")

        val uid = FirebaseAuth.getInstance()
            .currentUser?.uid ?: return

        FirebaseFirestore.getInstance()
            .collection("users")
            .document(uid)
            .set(
                mapOf("fcmToken" to token),
                SetOptions.merge()
            )
            .addOnSuccessListener {
                Log.d("PawPalFCM", "Token saved")
            }
            .addOnFailureListener {
                Log.e("PawPalFCM", "Token save failed", it)
            }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)

        val title = message.notification?.title
            ?: message.data["title"]
            ?: "PawPal"

        val body = message.notification?.body
            ?: message.data["body"]
            ?: "You have a new notification"

        showNotification(title, body)
    }

    private fun showNotification(
        title: String,
        body: String
    ) {

        if (Build.VERSION.SDK_INT >= 26) {

            val channel = android.app.NotificationChannel(
                NotificationWorker.CHANNEL_ID,
                "Pet Care Reminders",
                android.app.NotificationManager.IMPORTANCE_HIGH
            )

            val manager = getSystemService(
                android.app.NotificationManager::class.java
            )

            manager.createNotificationChannel(channel)
        }

        if (
            Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val notification = NotificationCompat.Builder(
            this,
            NotificationWorker.CHANNEL_ID
        )
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(this)
            .notify(
                System.currentTimeMillis().toInt(),
                notification
            )
    }
}
