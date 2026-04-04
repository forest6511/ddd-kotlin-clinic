// DayScheduleFixture.kt
package com.example.clinic.scheduling.domain.model

import java.time.LocalDate
import java.time.LocalTime

object DayScheduleFixture {
    fun aSchedule(
        doctorId: DoctorId = DoctorId.generate(),
        date: LocalDate = LocalDate.of(2026, 4, 10),
        slotCount: Int = 1,
    ): DaySchedule {
        val schedule = DaySchedule.create(doctorId, date)
        repeat(slotCount) { i ->
            schedule.addTimeSlot(
                TimeRange(
                    LocalTime.of(9 + i, 0),
                    LocalTime.of(9 + i, 30),
                )
            )
        }
        return schedule
    }

    fun aTimeRange(hour: Int = 9): TimeRange =
        TimeRange(LocalTime.of(hour, 0), LocalTime.of(hour, 30))
}
