// BookAppointmentUseCaseTest.kt
package com.example.clinic.scheduling.application

import com.example.clinic.scheduling.domain.model.DayScheduleFixture
import com.example.clinic.scheduling.domain.model.DayScheduleId
import com.example.clinic.scheduling.domain.model.InMemoryDayScheduleRepository
import com.example.clinic.scheduling.domain.model.PatientId
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.context.ApplicationEventPublisher

class BookAppointmentUseCaseTest {
    private lateinit var repo: InMemoryDayScheduleRepository
    private lateinit var eventPublisher: ApplicationEventPublisher
    private lateinit var useCase: BookAppointmentUseCase

    @BeforeEach
    fun setUp() {
        repo = InMemoryDayScheduleRepository()
        eventPublisher = mockk(relaxed = true)
        useCase = BookAppointmentUseCase(repo, eventPublisher)
    }

    @Test
    fun `存在しないスケジュールで予約するとScheduleNotFoundException`() {
        val command = BookAppointmentCommand(
            scheduleId = DayScheduleId.generate(),
            patientId = PatientId.generate(),
            timeRange = DayScheduleFixture.aTimeRange(),
        )
        assertThrows(ScheduleNotFoundException::class.java) {
            useCase.execute(command)
        }
    }

    @Test
    fun `正常な予約が成功してBookAppointmentResultを返す`() {
        val schedule = DayScheduleFixture.aSchedule(slotCount = 1)
        repo.save(schedule)

        val command = BookAppointmentCommand(
            scheduleId = schedule.id,
            patientId = PatientId.generate(),
            timeRange = DayScheduleFixture.aTimeRange(9),
        )
        val result = useCase.execute(command)

        assertNotNull(result.appointmentId)
        assertNotNull(result.status)
    }

    @Test
    fun `予約成功後にドメインイベントが発行される`() {
        val schedule = DayScheduleFixture.aSchedule(slotCount = 1)
        repo.save(schedule)

        val command = BookAppointmentCommand(
            scheduleId = schedule.id,
            patientId = PatientId.generate(),
            timeRange = DayScheduleFixture.aTimeRange(9),
        )
        useCase.execute(command)

        verify { eventPublisher.publishEvent(any()) }
    }

    @Test
    fun `予約済みの枠に再予約するとIllegalStateException`() {
        val schedule = DayScheduleFixture.aSchedule(slotCount = 1)
        repo.save(schedule)

        val timeRange = DayScheduleFixture.aTimeRange(9)
        val firstCommand = BookAppointmentCommand(
            scheduleId = schedule.id,
            patientId = PatientId.generate(),
            timeRange = timeRange,
        )
        useCase.execute(firstCommand)

        val secondCommand = BookAppointmentCommand(
            scheduleId = schedule.id,
            patientId = PatientId.generate(),
            timeRange = timeRange,
        )
        assertThrows(IllegalStateException::class.java) {
            useCase.execute(secondCommand)
        }
    }
}
