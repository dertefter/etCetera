package com.dertefter.data.dto.messenger

import kotlinx.serialization.Serializable

@Serializable
data class MediaUploadInitRequestDto(
    val mime: String,
    val size: Long,
    val totalParts: Int
)

@Serializable
data class MediaUploadInitResponseDto(
    val uploadId: String
)

@Serializable
data class MediaUploadFinalizeRequestDto(
    val filename: String,
    val width: Int? = null,
    val height: Int? = null,
    val thumbhash: String? = null,
    val thumb: MediaThumbDto? = null
)

@Serializable
data class MediaThumbDto(
    val bytes: String,
    val width: Int,
    val height: Int
)

@Serializable
data class MediaUploadFinalizeResponseDto(
    val fileId: String,
    val sizeCipher: Long? = null
)
