// TimeSlot.kt（DaySchedule内部のEntity）
package com.example.clinic.scheduling.domain.model

class TimeSlot(
    val id: TimeSlotId,
    val timeRange: TimeRange,
    private var appointment: Appointment? = null,
) {
    val isAvailable: Boolean
        get() = appointment == null
    fun getAppointment(): Appointment? = appointment
    internal fun assignAppointment(newAppointment: Appointment) {
        check(isAvailable) { "この診察枠はすでに予約済みです" }
        appointment = newAppointment
    }
    internal fun clearAppointment() { appointment = null }
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is TimeSlot) return false
        return id == other.id
    }
    override fun hashCode(): Int = id.hashCode()
}
