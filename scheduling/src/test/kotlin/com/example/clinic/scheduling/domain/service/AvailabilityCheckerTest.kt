// AvailabilityCheckerTest.kt
package com.example.clinic.scheduling.domain.service

import com.example.clinic.scheduling.domain.model.DayScheduleFixture
import com.example.clinic.scheduling.domain.model.PatientId
import com.example.clinic.scheduling.domain.model.TimeRange
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import java.time.Duration
import java.time.LocalTime

class AvailabilityCheckerTest {
    private val checker = AvailabilityChecker()

    @Test
    fun `予約済みの枠は空き枠に含まれない`() {
        val schedule = DayScheduleFixture.aSchedule(slotCount = 1)
        // 9:00-9:30 の枠を予約済みにする
        schedule.bookAppointment(
            PatientId.generate(),
            DayScheduleFixture.aTimeRange(9),
        )
        val available = checker.findAvailableSlots(
            listOf(schedule),
            Duration.ofMinutes(1),
        )
        assertTrue(available.isEmpty())
    }

    @Test
    fun `空のスケジュールリストは空きなし`() {
        val available = checker.findAvailableSlots(
            emptyList(),
            Duration.ofMinutes(30),
        )
        assertTrue(available.isEmpty())
    }

    @Test
    fun `全枠予約済みは空きなし`() {
        val schedule = DayScheduleFixture.aSchedule(slotCount = 3)
        for (i in 0 until 3) {
            schedule.bookAppointment(
                PatientId.generate(),
                DayScheduleFixture.aTimeRange(9 + i),
            )
        }
        val available = checker.findAvailableSlots(
            listOf(schedule),
            Duration.ofMinutes(1),
        )
        assertTrue(available.isEmpty())
    }

    @Test
    fun `minDuration以上の枠のみ返す`() {
        // 9:00-9:30（30分）と 10:00-10:15（15分）を追加
        val schedule = DayScheduleFixture.aSchedule(slotCount = 0)
        schedule.addTimeSlot(
            TimeRange(LocalTime.of(9, 0), LocalTime.of(9, 30))
        )
        schedule.addTimeSlot(
            TimeRange(LocalTime.of(10, 0), LocalTime.of(10, 15))
        )
        // 30分以上でフィルタ → 15分枠は除外される
        val available = checker.findAvailableSlots(
            listOf(schedule),
            Duration.ofMinutes(30),
        )
        assertEquals(1, available.size)
        assertEquals(
            TimeRange(LocalTime.of(9, 0), LocalTime.of(9, 30)),
            available.first().timeRange,
        )
    }

    @Test
    fun `複数スケジュールの空き枠を集約できる`() {
        val schedule1 = DayScheduleFixture.aSchedule(slotCount = 1)
        val schedule2 = DayScheduleFixture.aSchedule(slotCount = 2)
        val available = checker.findAvailableSlots(
            listOf(schedule1, schedule2),
            Duration.ofMinutes(1),
        )
        assertEquals(3, available.size)
    }
}
