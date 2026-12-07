package com.example.pawpal

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.tasks.await

class FcmRepository(
    private val messaging: FirebaseMessaging,
    private val firestore: FirebaseFirestore
) {

    suspend fun saveToken(uid: String) {

        val token = messaging.token.await()

        Log.d("PawPalFCM", "FCM Token: $token")

        firestore.collection("users")
            .document(uid)
            .set(
                mapOf("fcmToken" to token),
                SetOptions.merge()
            )
            .await()

        Log.d("PawPalFCM", "Token saved successfully")
    }
}