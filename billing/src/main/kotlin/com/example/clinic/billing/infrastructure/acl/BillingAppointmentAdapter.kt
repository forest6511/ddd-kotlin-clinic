// BillingAppointmentAdapter.kt
package com.example.clinic.billing.infrastructure.acl

import com.example.clinic.scheduling.domain.event.AppointmentConfirmed
import java.time.Instant
import java.util.UUID

class BillingAppointmentAdapter {

    fun fromSchedulingEvent(
        event: AppointmentConfirmed,
    ): BillableAppointment =
        BillableAppointment(
            appointmentId = event.appointmentId.value,
            patientId = event.patientId.value,
            doctorId = event.doctorId.value,
            scheduledAt = event.occurredAt,
        )
}

// 請求BCの独自モデル
data class BillableAppointment(
    val appointmentId: UUID,
    val patientId: UUID,
    val doctorId: UUID,
    val scheduledAt: Instant,
)
