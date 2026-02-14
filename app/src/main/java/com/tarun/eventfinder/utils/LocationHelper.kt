package com.tarun.eventfinder.utils

import android.content.Context
import android.location.Geocoder
import android.location.Location
import android.annotation.SuppressLint
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume

object LocationHelper {

    suspend fun geocodeLocation(context: Context, locationText: String): String? {
        return withContext(Dispatchers.IO) {
            try {
                val geocoder = Geocoder(context, Locale.getDefault())
                @Suppress("DEPRECATION")
                val addresses = geocoder.getFromLocationName(locationText, 1)
                
                addresses?.firstOrNull()?.let { address ->
                    "${address.latitude},${address.longitude}"
                }
            } catch (e: Exception) {
                null
            }
        }
    }

    fun isLatLongFormat(input: String): Boolean {
        val parts = input.split(",")
        if (parts.size != 2) return false
        return try {
            parts[0].trim().toDouble()
            parts[1].trim().toDouble()
            true
        } catch (_: NumberFormatException) {
            false
        }
    }

    suspend fun getCurrentLatLong(context: Context): String? {
        return withContext(Dispatchers.IO) {
            val client = LocationServices.getFusedLocationProviderClient(context)
            try {
                val current = client.awaitCurrentLocation()
                val location = current ?: client.awaitLastLocation()
                location?.let { "${it.latitude},${it.longitude}" }
            } catch (_: SecurityException) {
                null
            }
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun FusedLocationProviderClient.awaitCurrentLocation(): Location? {
        val tokenSource = CancellationTokenSource()
        return suspendCancellableCoroutine { cont ->
            getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, tokenSource.token)
                .addOnSuccessListener { cont.resume(it) }
                .addOnFailureListener { cont.resume(null) }
            cont.invokeOnCancellation { tokenSource.cancel() }
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun FusedLocationProviderClient.awaitLastLocation(): Location? {
        return suspendCancellableCoroutine { cont ->
            lastLocation
                .addOnSuccessListener { cont.resume(it) }
                .addOnFailureListener { cont.resume(null) }
        }
    }

    suspend fun getCurrentLatLongFast(context: Context): String? {
        return withContext(Dispatchers.IO) {
            val client = LocationServices.getFusedLocationProviderClient(context)
            try {
                val last = client.awaitLastLocation()
                if (last != null) {
                    return@withContext "${last.latitude},${last.longitude}"
                }
                
                val current = withTimeoutOrNull(1500L) {
                    client.awaitCurrentLocation()
                }
                
                if (current != null) {
                    return@withContext "${current.latitude},${current.longitude}"
                }
                
                null
            } catch (e: SecurityException) {
                null
            }
        }
    }
}
