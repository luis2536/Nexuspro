package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.BuildConfig
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

object GeoTrackingUtils {
    const val STORE_ORIGIN_LAT = 10.4880
    const val STORE_ORIGIN_LNG = -66.8790
    const val STORE_ORIGIN_LABEL = "Sede Central Nexus Ops"

    fun isGoogleMapsKeyConfigured(): Boolean {
        val key = BuildConfig.MAPS_API_KEY.trim()
        return key.startsWith("AIza", ignoreCase = false) &&
            key.length >= 25 &&
            !key.contains("MY_MAPS_API_KEY", ignoreCase = true)
    }

    fun haversineDistanceKm(
        lat1: Double,
        lng1: Double,
        lat2: Double,
        lng2: Double
    ): Double {
        val earthRadiusKm = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLng = Math.toRadians(lng2 - lng1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLng / 2) * sin(dLng / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return earthRadiusKm * c
    }

    fun interpolateCoordinate(
        startLat: Double,
        startLng: Double,
        endLat: Double,
        endLng: Double,
        fraction: Float
    ): Pair<Double, Double> {
        val t = fraction.coerceIn(0f, 1f).toDouble()
        return (startLat + (endLat - startLat) * t) to (startLng + (endLng - startLng) * t)
    }

    fun estimateEtaMinutes(distanceKm: Double, speedKmh: Double = 28.0): Int {
        if (distanceKm <= 0.05) return 1
        return ((distanceKm / speedKmh.coerceAtLeast(5.0)) * 60.0).roundToInt().coerceAtLeast(2)
    }

    fun formatCoords(lat: Double, lng: Double): String =
        String.format(Locale.US, "%.4f, %.4f", lat, lng)

    fun buildGoogleMapsDirectionsUri(destLat: Double, destLng: Double, label: String): Uri {
        val encodedLabel = Uri.encode(label.ifBlank { "Destino Cliente" })
        return Uri.parse("geo:$destLat,$destLng?q=$destLat,$destLng($encodedLabel)")
    }

    fun launchExternalGoogleMaps(
        context: Context,
        destLat: Double,
        destLng: Double,
        label: String
    ): Boolean {
        val geoUri = buildGoogleMapsDirectionsUri(destLat, destLng, label)
        val geoIntent = Intent(Intent.ACTION_VIEW, geoUri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(geoIntent)
            true
        }.getOrElse {
            val webUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=$destLat,$destLng")
            runCatching {
                context.startActivity(
                    Intent(Intent.ACTION_VIEW, webUri).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                )
                true
            }.getOrDefault(false)
        }
    }

    fun launchExternalGoogleMapsDirections(
        context: Context,
        destLat: Double,
        destLng: Double
    ): Boolean {
        val uri = Uri.parse("https://www.google.com/maps/dir/?api=1&destination=$destLat,$destLng&travelmode=driving")
        return runCatching {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, uri).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            )
            true
        }.getOrDefault(false)
    }

    // Dark obsidian corporate map styling for Google Maps SDK
    val MAP_STYLE_DARK_JSON = """
        [
          {"elementType":"geometry","stylers":[{"color":"#0B1120"}]},
          {"elementType":"labels.icon","stylers":[{"visibility":"off"}]},
          {"elementType":"labels.text.fill","stylers":[{"color":"#94A3B8"}]},
          {"elementType":"labels.text.stroke","stylers":[{"color":"#070B14"}]},
          {"featureType":"administrative","elementType":"geometry","stylers":[{"color":"#1E293B"}]},
          {"featureType":"poi","elementType":"geometry","stylers":[{"color":"#111827"}]},
          {"featureType":"road","elementType":"geometry.fill","stylers":[{"color":"#1E293B"}]},
          {"featureType":"road","elementType":"geometry.stroke","stylers":[{"color":"#0F172A"}]},
          {"featureType":"road.arterial","elementType":"geometry","stylers":[{"color":"#273549"}]},
          {"featureType":"road.highway","elementType":"geometry","stylers":[{"color":"#0EA5E9"},{"lightness":-55}]},
          {"featureType":"transit","elementType":"geometry","stylers":[{"color":"#17223B"}]},
          {"featureType":"water","elementType":"geometry","stylers":[{"color":"#050912"}]}
        ]
    """.trimIndent()
}
