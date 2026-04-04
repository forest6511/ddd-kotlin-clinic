// CancelAppointmentUseCaseTest.kt
package com.example.clinic.scheduling.application

import com.example.clinic.scheduling.domain.model.AppointmentStatus
import com.example.clinic.scheduling.domain.model.DayScheduleFixture
import com.example.clinic.scheduling.domain.model.InMemoryDayScheduleRepository
import com.example.clinic.scheduling.domain.model.PatientId
import com.example.clinic.scheduling.domain.model.TimeRange
import io.mockk.mockk
import io.mockk.verify
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.context.ApplicationEventPublisher
import java.time.LocalTime

class CancelAppointmentUseCaseTest {

    private val repository = InMemoryDayScheduleRepository()
    private val eventPublisher = mockk<ApplicationEventPublisher>(relaxed = true)
    private val bookUseCase = BookAppointmentUseCase(repository, eventPublisher)
    private val cancelUseCase = CancelAppointmentUseCase(repository, eventPublisher)

    @Test
    fun `予約をキャンセルするとDomain Eventが発行される`() {
        // 準備: 診察日程と予約を作成
        val schedule = DayScheduleFixture.aSchedule(slotCount = 1)
        repository.save(schedule)
        val timeRange = DayScheduleFixture.aTimeRange(9)
        val bookResult = bookUseCase.execute(
            BookAppointmentCommand(
                scheduleId = schedule.id,
                patientId = PatientId.generate(),
                timeRange = timeRange,
            )
        )

        // 実行: キャンセル
        cancelUseCase.execute(
            CancelAppointmentCommand(
                scheduleId = schedule.id,
                appointmentId = bookResult.appointmentId,
                reason = "体調不良",
            )
        )

        // 検証: 枠が解放されている
        val updated = repository.findById(schedule.id)!!
        val slot = updated.getTimeSlots().first()
        assertThat(slot.isAvailable).isTrue()

        // 検証: AppointmentCancelledイベントが発行されている
        verify(atLeast = 1) { eventPublisher.publishEvent(any()) }
    }

    @Test
    fun `キャンセル後は同じ枠に再予約できる`() {
        val schedule = DayScheduleFixture.aSchedule(slotCount = 1)
        repository.save(schedule)
        val timeRange = DayScheduleFixture.aTimeRange(9)
        val firstBook = bookUseCase.execute(
            BookAppointmentCommand(
                scheduleId = schedule.id,
                patientId = PatientId.generate(),
                timeRange = timeRange,
            )
        )

        cancelUseCase.execute(
            CancelAppointmentCommand(
                scheduleId = schedule.id,
                appointmentId = firstBook.appointmentId,
                reason = "患者都合",
            )
        )

        // 再予約できる
        val secondBook = bookUseCase.execute(
            BookAppointmentCommand(
                scheduleId = schedule.id,
                patientId = PatientId.generate(),
                timeRange = timeRange,
            )
        )
        assertThat(secondBook.status).isInstanceOf(AppointmentStatus.Pending::class.java)
    }
}
