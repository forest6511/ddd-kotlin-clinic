// DayScheduleTest.kt（空枠への予約）
package com.example.clinic.scheduling.domain.model

import com.example.clinic.scheduling.domain.event.AppointmentConfirmed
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

    // --- 追加テスト ---

    @Test
    fun `重複する時間帯の枠は追加できない`() {
        val schedule = DaySchedule.create(
            doctorId = DoctorId.generate(),
            date = LocalDate.of(2026, 4, 10),
        )
        val range = TimeRange(LocalTime.of(9, 0), LocalTime.of(10, 0))
        schedule.addTimeSlot(range)
        // 9:30-10:30 は 9:00-10:00 と重複する
        val overlapping = TimeRange(LocalTime.of(9, 30), LocalTime.of(10, 30))
        assertThrows(IllegalArgumentException::class.java) {
            schedule.addTimeSlot(overlapping)
        }
    }

    @Test
    fun `8件目の予約は成功する（境界値）`() {
        val schedule = DayScheduleFixture.aSchedule(slotCount = 8)
        // 7件予約してから8件目を予約
        for (i in 0 until 7) {
            schedule.bookAppointment(
                PatientId.generate(),
                DayScheduleFixture.aTimeRange(9 + i),
            )
        }
        val appointment = schedule.bookAppointment(
            PatientId.generate(),
            DayScheduleFixture.aTimeRange(16),
        )
        assertNotNull(appointment)
    }

    @Test
    fun `9件目の予約はエラーになる（境界値）`() {
        val schedule = DayScheduleFixture.aSchedule(slotCount = 8)
        for (i in 0 until 8) {
            schedule.bookAppointment(
                PatientId.generate(),
                DayScheduleFixture.aTimeRange(9 + i),
            )
        }
        // 9件目の枠を追加
        schedule.addTimeSlot(
            TimeRange(LocalTime.of(17, 0), LocalTime.of(17, 30))
        )
        assertThrows(IllegalStateException::class.java) {
            schedule.bookAppointment(
                PatientId.generate(),
                TimeRange(LocalTime.of(17, 0), LocalTime.of(17, 30)),
            )
        }
    }

    @Test
    fun `予約時にAppointmentConfirmedが発行される`() {
        val schedule = createSchedule()
        schedule.bookAppointment(PatientId.generate(), range09)
        val events = schedule.getDomainEvents()
        assertEquals(1, events.size)
        assertInstanceOf(AppointmentConfirmed::class.java, events.first())
    }

    @Test
    fun `clearDomainEventsでイベントがクリアされる`() {
        val schedule = createSchedule()
        schedule.bookAppointment(PatientId.generate(), range09)
        assertFalse(schedule.getDomainEvents().isEmpty())
        schedule.clearDomainEvents()
        assertTrue(schedule.getDomainEvents().isEmpty())
    }

    @Test
    fun `getTimeSlotsは防御的コピーを返す`() {
        val schedule = createSchedule()
        val slotsSnapshot = schedule.getTimeSlots()
        // 新たな枠を追加しても、以前に取得したスナップショットのサイズは変わらない
        schedule.addTimeSlot(
            TimeRange(LocalTime.of(20, 0), LocalTime.of(20, 30))
        )
        assertEquals(1, slotsSnapshot.size)
        assertEquals(2, schedule.getTimeSlots().size)
    }

    @Test
    fun `存在しない枠への予約はエラー`() {
        val schedule = createSchedule()
        val nonExistentRange = TimeRange(
            LocalTime.of(15, 0), LocalTime.of(15, 30)
        )
        assertThrows(IllegalArgumentException::class.java) {
            schedule.bookAppointment(PatientId.generate(), nonExistentRange)
        }
    }
}
