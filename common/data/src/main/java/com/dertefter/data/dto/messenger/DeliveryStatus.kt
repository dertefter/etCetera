package com.dertefter.data.dto.messenger

import kotlinx.serialization.Serializable

@Serializable
sealed class DeliveryStatus {
    @Serializable
    data object Sent : DeliveryStatus()

    @Serializable
    data class Sending(
        val progress: Float
    ) : DeliveryStatus()

    @Serializable
    data class Failed(
        val errorString: String? = null
    ) : DeliveryStatus() {
        val error: Throwable?
            get() = errorString?.let { Throwable(it) }

        constructor(error: Throwable? = null) : this(error?.message)
    }
}
