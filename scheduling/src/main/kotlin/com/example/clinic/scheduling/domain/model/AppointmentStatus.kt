// AppointmentStatus.kt
package com.example.clinic.scheduling.domain.model

import java.time.Instant

sealed class AppointmentStatus {
    data object Pending : AppointmentStatus()

    data class Confirmed(
        val confirmedAt: Instant,
    ) : AppointmentStatus()

    data class Cancelled(
        val cancelledAt: Instant,
        val reason: String,
    ) : AppointmentStatus()

    fun toDbValue(): String = when (this) {
        is Pending -> "PENDING"
        is Confirmed -> "CONFIRMED"
        is Cancelled -> "CANCELLED"
    }

    companion object {
        fun fromDbValue(value: String): AppointmentStatus =
            when (value) {
                "PENDING" -> Pending
                "CONFIRMED" -> Confirmed(Instant.now())
                "CANCELLED" -> Cancelled(Instant.now(), "")
                else -> throw IllegalArgumentException(
                    "不明なステータス: $value"
                )
            }
    }
}
