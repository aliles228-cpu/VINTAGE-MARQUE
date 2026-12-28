package com.example.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.example.R

enum class RetroFilter(
    @StringRes val labelRes: Int,
    val saturation: Float,
    val contrast: Float,
    val warmth: Float,
    val grainAlpha: Float,
    val vignetteAlpha: Float,
    val tintColorAlpha: Float,
    val scanlineAlpha: Float
) {
    KODACHROME_74(
        labelRes = R.string.label_filter_kodachrome,
        saturation = 0.88f,
        contrast = 1.06f,
        warmth = 1.0f,
        grainAlpha = 0.14f,
        vignetteAlpha = 0.56f,
        tintColorAlpha = 0.14f,
        scanlineAlpha = 0.055f
    ),
    TECHNICOLOR(
        labelRes = R.string.label_filter_technicolor,
        saturation = 1.32f,
        contrast = 1.12f,
        warmth = 0.72f,
        grainAlpha = 0.11f,
        vignetteAlpha = 0.48f,
        tintColorAlpha = 0.10f,
        scanlineAlpha = 0.04f
    ),
    MATINEE_NOIR(
        labelRes = R.string.label_filter_noir,
        saturation = 0.0f,
        contrast = 1.24f,
        warmth = 0.35f,
        grainAlpha = 0.19f,
        vignetteAlpha = 0.68f,
        tintColorAlpha = 0.08f,
        scanlineAlpha = 0.075f
    ),
    CLEAN_PRINT(
        labelRes = R.string.label_filter_clean,
        saturation = 1.0f,
        contrast = 1.0f,
        warmth = 0.0f,
        grainAlpha = 0.0f,
        vignetteAlpha = 0.18f,
        tintColorAlpha = 0.0f,
        scanlineAlpha = 0.0f
    );

    fun next(): RetroFilter {
        val items = entries
        return items[(ordinal + 1) % items.size]
    }
}

enum class MarqueeSpeed(
    @StringRes val labelRes: Int,
    val dpPerSecond: Float
) {
    CRUISE(R.string.label_marquee_cruise, 48f),
    EXPRESS(R.string.label_marquee_express, 86f),
    STATIC(R.string.label_marquee_static, 0f);

    fun next(): MarqueeSpeed {
        val items = entries
        return items[(ordinal + 1) % items.size]
    }
}

enum class TrailerSource(@StringRes val labelRes: Int) {
    AUTO(R.string.label_trailer_source_auto),
    ITUNES(R.string.label_trailer_source_itunes),
    ARCHIVE(R.string.label_trailer_source_archive)
}

data class MovieFeature(
    val id: String,
    val title: String,
    val releaseYear: String,
    val retroEditionLabel: String,
    val genre: String,
    val rating: String,
    val runtime: String,
    val director: String,
    val cast: List<String>,
    val tagline: String,
    val synopsis: String,
    val showtimes: List<String>,
    @DrawableRes val posterRes: Int? = null,
    val posterUrl: String? = null,
    val trailerUrl: String? = null,
    val fallbackTrailerUrl: String? = null,
    val marqueeBlurb: String,
    val reelCode: String,
    val firestoreDocId: String? = null,
    val isUserSaved: Boolean = false
) {
    val posterModel: Any?
        get() = posterUrl?.takeIf { it.isNotBlank() } ?: posterRes

    val hasTrailer: Boolean
        get() = !trailerUrl.isNullOrBlank()

    val isArchiveTrailer: Boolean
        get() = trailerUrl?.contains("archive.org/", ignoreCase = true) == true
}

