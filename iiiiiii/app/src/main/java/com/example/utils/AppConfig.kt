package com.example.utils

object AppConfig {
    const val APP_NAME = "ReConnect AI"
    const val APP_TAGLINE = "Together, we can bring them home."
    const val APP_VERSION = "1.0.0"

    // Geo Alert Radius in Kilometers
    const val GEO_ALERT_RADIUS_KM = 10.0

    // Similarity Thresholds
    const val HIGH_MATCH_THRESHOLD = 85
    const val POSSIBLE_MATCH_THRESHOLD = 70

    // Cloudinary Defaults (Unsigned Preset for easy college demo)
    const val DEFAULT_CLOUDINARY_CLOUD_NAME = "reconnect-ai"
    const val DEFAULT_CLOUDINARY_PRESET = "reconnect_unsigned"
    
    // Default fallback coordinates (e.g. Center City / Demo location)
    const val DEFAULT_LATITUDE = 13.0827
    const val DEFAULT_LONGITUDE = 80.2707
}
