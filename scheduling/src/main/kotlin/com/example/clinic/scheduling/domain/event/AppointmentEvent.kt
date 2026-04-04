// AppointmentEvent.kt
package com.example.clinic.scheduling.domain.event

import com.example.clinic.scheduling.domain.model.AppointmentId
import com.example.clinic.scheduling.domain.model.DoctorId
import com.example.clinic.scheduling.domain.model.PatientId
import com.example.clinic.scheduling.domain.model.TimeRange
import java.time.Instant

sealed interface AppointmentEvent {
    val appointmentId: AppointmentId
    val occurredAt: Instant
}

data class AppointmentConfirmed(
    override val appointmentId: AppointmentId,
    val patientId: PatientId,
    val doctorId: DoctorId,
    val timeRange: TimeRange,
    override val occurredAt: Instant = Instant.now(),
) : AppointmentEvent

data class AppointmentCancelled(
    override val appointmentId: AppointmentId,
    val reason: String,
    override val occurredAt: Instant = Instant.now(),
) : AppointmentEvent
