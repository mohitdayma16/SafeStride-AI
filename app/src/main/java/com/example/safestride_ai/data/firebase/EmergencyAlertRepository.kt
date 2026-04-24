package com.example.safestride_ai.data.firebase

import android.content.Context
import com.example.safestride_ai.model.EmergencyAlert
import com.google.firebase.FirebaseApp
import com.google.firebase.database.FirebaseDatabase

object EmergencyAlertRepository {

    fun sendAlert(
        context: Context,
        alert: EmergencyAlert,
        onResult: (success: Boolean, message: String) -> Unit
    ) {
        if (FirebaseApp.getApps(context).isEmpty()) {
            onResult(false, "Firebase is not configured yet. Connect a Firebase project to send SOS alerts.")
            return
        }

        FirebaseDatabase.getInstance()
            .reference
            .child("emergency_alerts")
            .push()
            .setValue(alert)
            .addOnSuccessListener {
                onResult(true, "Emergency alert saved to Firebase Realtime Database.")
            }
            .addOnFailureListener { error: Exception ->
                onResult(false, error.localizedMessage ?: "Unable to save alert.")
            }
    }
}


