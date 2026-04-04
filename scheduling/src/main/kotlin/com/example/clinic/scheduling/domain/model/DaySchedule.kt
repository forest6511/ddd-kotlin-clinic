// DaySchedule.kt
package com.example.clinic.scheduling.domain.model

import com.example.clinic.scheduling.domain.event.AppointmentConfirmed
import com.example.clinic.scheduling.domain.event.AppointmentEvent
import java.time.LocalDate

class DaySchedule private constructor(
    val id: DayScheduleId,
    val doctorId: DoctorId,
    val date: LocalDate,
    private val timeSlots: MutableList<TimeSlot>,
    private var version: Long,
    private val events: MutableList<AppointmentEvent> =
        mutableListOf(),
) {
    companion object {
        private const val MAX_SLOTS = 16
        private const val MAX_APPOINTMENTS = 8

        fun create(
            doctorId: DoctorId,
            date: LocalDate,
        ): DaySchedule = DaySchedule(
            id = DayScheduleId.generate(),
            doctorId = doctorId,
            date = date,
            timeSlots = mutableListOf(),
            version = 0,
        )

        fun reconstitute(
            id: DayScheduleId,
            doctorId: DoctorId,
            date: LocalDate,
            timeSlots: List<TimeSlot>,
            version: Long,
        ): DaySchedule = DaySchedule(
            id = id, doctorId = doctorId, date = date,
            timeSlots = timeSlots.toMutableList(),
            version = version,
        )
    }

    fun getTimeSlots(): List<TimeSlot> =
        timeSlots.toList()

    fun getVersion(): Long = version

    fun getDomainEvents(): List<AppointmentEvent> =
        events.toList()

    fun clearDomainEvents() = events.clear()

    fun addTimeSlot(timeRange: TimeRange): TimeSlot {
        require(timeSlots.size < MAX_SLOTS) {
            "診察枠は最大${MAX_SLOTS}個です"
        }
        require(timeSlots.none {
            it.timeRange.overlapsWith(timeRange)
        }) {
            "時間帯が既存の枠と重複しています"
        }
        val slot = TimeSlot(
            id = TimeSlotId.generate(),
            timeRange = timeRange,
        )
        timeSlots.add(slot)
        return slot
    }

    fun bookAppointment(
        patientId: PatientId,
        timeRange: TimeRange,
    ): Appointment {
        // ルール1: 該当する診察枠が存在すること
        val slot = timeSlots.find { it.timeRange == timeRange }
            ?: throw IllegalArgumentException(
                "該当する診察枠がありません: $timeRange"
            )
        // ルール2: 診察枠が空いていること
        check(slot.isAvailable) {
            "診察枠 $timeRange はすでに予約済みです"
        }
        // ルール3: 1日の予約上限を超えないこと
        val currentCount = timeSlots.count { !it.isAvailable }
        check(currentCount < MAX_APPOINTMENTS) {
            "1日の予約上限(${MAX_APPOINTMENTS}件)に達しています"
        }
        val appointment = Appointment.create(
            patientId = patientId,
            timeRange = timeRange,
        )
        slot.assignAppointment(appointment)
        events.add(AppointmentConfirmed(
            appointmentId = appointment.id,
            patientId = patientId,
            doctorId = doctorId,
            timeRange = timeRange,
        ))
        return appointment
    }

    fun cancelAppointment(
        appointmentId: AppointmentId,
        reason: String,
    ) {
        val slot = timeSlots.find {
            it.getAppointment()?.id == appointmentId
        } ?: throw IllegalArgumentException(
            "予約が見つかりません: ${appointmentId.value}"
        )
        val appointment = slot.getAppointment()!!
        appointment.cancel(reason)
        slot.clearAppointment()
        events.add(
            com.example.clinic.scheduling.domain.event.AppointmentCancelled(
                appointmentId = appointmentId,
                reason = reason,
            )
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is DaySchedule) return false
        return id == other.id
    }

    override fun hashCode(): Int = id.hashCode()
}
