// DayScheduleTest.kt（空枠への予約）
package com.example.clinic.scheduling.domain.model

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import java.time.LocalDate
import java.time.LocalTime

class DayScheduleTest {
    private val range09 = TimeRange(
        LocalTime.of(9, 0), LocalTime.of(9, 30)
    )
    private fun createSchedule(): DaySchedule {
        val s = DaySchedule.create(
            doctorId = DoctorId.generate(),
            date = LocalDate.of(2026, 4, 10),
        )
        s.addTimeSlot(range09)
        return s
    }

    @Test
    fun `空いている枠に予約できる`() {
        val schedule = createSchedule()
        val appointment = schedule.bookAppointment(
            patientId = PatientId.generate(),
            timeRange = range09,
        )
        assertNotNull(appointment)
    }

    @Test
    fun `予約済みの枠に二重予約するとエラー`() {
        val range = TimeRange(
            LocalTime.of(9, 0), LocalTime.of(9, 30)
        )
        val schedule = DaySchedule.create(
            doctorId = DoctorId.generate(),
            date = LocalDate.of(2026, 4, 10),
        )
        schedule.addTimeSlot(range)
        schedule.bookAppointment(PatientId.generate(), range)
        assertThrows(IllegalStateException::class.java) {
            schedule.bookAppointment(PatientId.generate(), range)
        }
    }
}
