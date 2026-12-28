package com.example.a216645_rimaniza_lab1.data.remote

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import androidx.core.content.ContextCompat
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/** One fresh foreground location fix. No background location tracking. */
class DeviceLocationSource(private val context: Context) {
    private fun hasFinePermission() =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED
    private fun hasPermission() = hasFinePermission() ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED

    @SuppressLint("MissingPermission")
    suspend fun currentLocation(): Location {
        check(hasPermission()) { "Allow location access to search nearby." }
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val gps = hasFinePermission() && manager.isProviderEnabled(LocationManager.GPS_PROVIDER)
        val network = manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
        check(gps || network) { "Turn on device location, then try again." }
        if (gps) {
            withTimeoutOrNull(18_000) {
                getFix(manager, LocationManager.GPS_PROVIDER)
            }?.let { return it }
        }
        if (network) {
            withTimeoutOrNull(12_000) {
                getFix(manager, LocationManager.NETWORK_PROVIDER)
            }?.let { return it }
        }
        error("Location unavailable. Move somewhere with signal or set an emulator location, then retry.")
    }

    @SuppressLint("MissingPermission")
    private suspend fun getFix(manager: LocationManager, provider: String): Location =
        suspendCancellableCoroutine { continuation ->
            val listener = object : LocationListener {
                override fun onLocationChanged(location: Location) {
                    manager.removeUpdates(this)
                    if (continuation.isActive) continuation.resume(location)
                }
                override fun onProviderDisabled(provider: String) {
                    manager.removeUpdates(this)
                    if (continuation.isActive)
                        continuation.resumeWithException(IllegalStateException("Location was turned off."))
                }
                override fun onProviderEnabled(provider: String) = Unit
                @Deprecated("Legacy callback")
                override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit
            }
            try {
                manager.requestLocationUpdates(provider, 0L, 0f, listener, Looper.getMainLooper())
                continuation.invokeOnCancellation { manager.removeUpdates(listener) }
            } catch (error: Exception) {
                if (continuation.isActive) continuation.resumeWithException(error)
            }
        }
}
