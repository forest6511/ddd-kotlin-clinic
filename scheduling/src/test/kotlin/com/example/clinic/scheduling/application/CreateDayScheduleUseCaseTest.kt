// CreateDayScheduleUseCaseTest.kt
package com.example.clinic.scheduling.application

import com.example.clinic.scheduling.domain.model.DayScheduleFixture
import com.example.clinic.scheduling.domain.model.DoctorId
import com.example.clinic.scheduling.domain.model.InMemoryDayScheduleRepository
import com.example.clinic.scheduling.domain.model.TimeRange
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.time.LocalDate
import java.time.LocalTime

class CreateDayScheduleUseCaseTest {

    private val repository = InMemoryDayScheduleRepository()
    private val useCase = CreateDayScheduleUseCase(repository)

    @Test
    fun `診察日程を作成できる`() {
        val doctorId = DoctorId.generate()
        val command = CreateDayScheduleCommand(
            doctorId = doctorId,
            date = LocalDate.of(2026, 5, 1),
            timeSlots = listOf(
                TimeRange(LocalTime.of(9, 0), LocalTime.of(9, 30)),
                TimeRange(LocalTime.of(10, 0), LocalTime.of(10, 30)),
            ),
        )

        val result = useCase.execute(command)

        val saved = repository.findById(result.scheduleId)
        assertThat(saved).isNotNull
        assertThat(saved!!.doctorId).isEqualTo(doctorId)
        assertThat(saved.getTimeSlots()).hasSize(2)
    }

    @Test
    fun `診察枠なしで日程を作成できる`() {
        val command = CreateDayScheduleCommand(
            doctorId = DoctorId.generate(),
            date = LocalDate.of(2026, 5, 2),
        )

        val result = useCase.execute(command)

        val saved = repository.findById(result.scheduleId)
        assertThat(saved!!.getTimeSlots()).isEmpty()
    }
}
