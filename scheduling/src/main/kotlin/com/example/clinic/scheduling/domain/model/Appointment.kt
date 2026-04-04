// Appointment.kt
package com.example.clinic.scheduling.domain.model

import java.time.Instant

class Appointment private constructor(
    val id: AppointmentId,
    val patientId: PatientId,
    private var status: AppointmentStatus,
    private var timeRange: TimeRange,
) {
    companion object {
        fun create(
            patientId: PatientId,
            timeRange: TimeRange,
        ): Appointment = Appointment(
            id = AppointmentId.generate(),
            patientId = patientId,
            status = AppointmentStatus.Pending,
            timeRange = timeRange,
        )

        fun reconstitute(
            id: AppointmentId,
            patientId: PatientId,
            status: AppointmentStatus,
            timeRange: TimeRange,
        ): Appointment = Appointment(
            id = id,
            patientId = patientId,
            status = status,
            timeRange = timeRange,
        )
    }

    fun getStatus(): AppointmentStatus = status

    fun getTimeRange(): TimeRange = timeRange

    fun confirm() {
        check(status is AppointmentStatus.Pending) {
            "仮予約状態でなければ確定できません"
        }
        status = AppointmentStatus.Confirmed(
            confirmedAt = Instant.now()
        )
    }

    fun cancel(reason: String) {
        check(status !is AppointmentStatus.Cancelled) {
            "すでにキャンセル済みです"
        }
        status = AppointmentStatus.Cancelled(
            cancelledAt = Instant.now(),
            reason = reason,
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Appointment) return false
        return id == other.id
    }

    override fun hashCode(): Int = id.hashCode()
}
