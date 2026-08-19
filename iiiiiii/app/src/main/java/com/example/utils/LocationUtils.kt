package com.example.utils

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationManager
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

object LocationUtils {

    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(context: Context): Pair<Double, Double> {
        try {
            val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            if (locationManager != null) {
                val providers = locationManager.getProviders(true)
                var bestLocation: Location? = null
                
                for (provider in providers) {
                    val l = try {
                        locationManager.getLastKnownLocation(provider)
                    } catch (e: Exception) {
                        null
                    }
                    if (l == null) continue
                    if (bestLocation == null || l.accuracy < bestLocation.accuracy) {
                        bestLocation = l
                    }
                }
                
                if (bestLocation != null) {
                    return Pair(bestLocation.latitude, bestLocation.longitude)
                }
            }
        } catch (e: Throwable) {
            // Fallback to default location
        }

        // Return default city coordinates (e.g. New Delhi/Central City demo baseline)
        return Pair(AppConfig.DEFAULT_LATITUDE, AppConfig.DEFAULT_LONGITUDE)
    }

    /**
     * Calculates distance in kilometers between two GPS coordinates using Haversine formula.
     */
    fun calculateDistanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val earthRadiusKm = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)

        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2) * sin(dLon / 2)

        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return earthRadiusKm * c
    }
}
