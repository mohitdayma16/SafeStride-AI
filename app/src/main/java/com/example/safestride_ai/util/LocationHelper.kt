package com.example.safestride_ai.util

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.tasks.CancellationTokenSource

object LocationHelper {

    @SuppressLint("MissingPermission")
    fun fetchCurrentLocation(context: Context, onResult: (String) -> Unit) {
        val client = LocationServices.getFusedLocationProviderClient(context)
        val cancellationTokenSource = CancellationTokenSource()
        client.getCurrentLocation(LocationRequest.PRIORITY_HIGH_ACCURACY, cancellationTokenSource.token)
            .addOnSuccessListener { location: Location? ->
                onResult(location?.toReadableString() ?: "Location unavailable yet")
            }
            .addOnFailureListener { error: Exception ->
                onResult(error.localizedMessage ?: "Unable to read location")
            }
    }

    fun Location.toReadableString(): String {
        val lat = String.format(java.util.Locale.US, "%.5f", latitude)
        val lon = String.format(java.util.Locale.US, "%.5f", longitude)
        return "$lat, $lon"
    }
}


