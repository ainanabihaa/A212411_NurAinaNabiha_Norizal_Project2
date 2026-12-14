package com.example.a212411_nurainanabiha_norizal_Project2.data.repository

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.example.a212411_nurainanabiha_norizal_Project2.data.LocationPoint
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class LocationRepository(context: Context) {

    private val appContext = context.applicationContext

    private val fusedLocationClient =
        LocationServices.getFusedLocationProviderClient(
            appContext
        )

    fun hasFineLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun hasLocationPermission(): Boolean {

        val coarseGranted =
            ContextCompat.checkSelfPermission(
                appContext,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

        return hasFineLocationPermission() || coarseGranted
    }

    @Suppress("MissingPermission")
    suspend fun getCurrentLocation(): LocationPoint? {

        if (!hasLocationPermission()) {
            throw SecurityException(
                "Location permission is not granted."
            )
        }

        val cancellationSource = CancellationTokenSource()

        val priority = if (hasFineLocationPermission()) {
            Priority.PRIORITY_HIGH_ACCURACY
        } else {
            Priority.PRIORITY_BALANCED_POWER_ACCURACY
        }

        val request = CurrentLocationRequest.Builder()
            .setPriority(priority)
            .setMaxUpdateAgeMillis(0L)
            .setDurationMillis(15000L)
            .build()

        return suspendCancellableCoroutine { continuation ->

            continuation.invokeOnCancellation {
                cancellationSource.cancel()
            }

            fusedLocationClient.getCurrentLocation(
                request,
                cancellationSource.token
            ).addOnSuccessListener { location ->

                val result = location?.let {
                    LocationPoint(
                        latitude = it.latitude,
                        longitude = it.longitude,
                        accuracyMeters = if (it.hasAccuracy()) {
                            it.accuracy
                        } else {
                            null
                        }
                    )
                }

                if (continuation.isActive) {
                    continuation.resume(result)
                }

            }.addOnFailureListener { error ->

                if (continuation.isActive) {
                    continuation.resumeWithException(error)
                }

            }.addOnCanceledListener {

                continuation.cancel()
            }
        }
    }
}