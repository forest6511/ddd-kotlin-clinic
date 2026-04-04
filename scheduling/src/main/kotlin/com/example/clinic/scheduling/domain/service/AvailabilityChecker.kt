// AvailabilityChecker.kt（ドメイン層）
package com.example.clinic.scheduling.domain.service

import com.example.clinic.scheduling.domain.model.DaySchedule
import com.example.clinic.scheduling.domain.model.DayScheduleId
import com.example.clinic.scheduling.domain.model.DoctorId
import com.example.clinic.scheduling.domain.model.TimeRange
import java.time.Duration
import java.time.LocalDate

class AvailabilityChecker {
    fun findAvailableSlots(
        schedules: List<DaySchedule>,
        minDuration: Duration,
    ): List<AvailableSlot> = schedules.flatMap { s ->
        s.getTimeSlots()
            .filter { it.isAvailable }
            .filter { it.timeRange.duration >= minDuration }
            .map { slot ->
                AvailableSlot(
                    scheduleId = s.id,
                    doctorId = s.doctorId,
                    date = s.date,
                    timeRange = slot.timeRange,
                )
            }
    }
}

data class AvailableSlot(
    val scheduleId: DayScheduleId,
    val doctorId: DoctorId,
    val date: LocalDate,
    val timeRange: TimeRange,
)
