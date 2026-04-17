package com.neuro.collectivuschallenge.presentation.mapper.util

enum class ImageQuality(
    val value: String,
) {
    LOW("low"),
    HIGH("high"),
}

fun buildImageUrl(
    image: String?,
    quality: ImageQuality,
): String = "$image/${quality.value}.png"
