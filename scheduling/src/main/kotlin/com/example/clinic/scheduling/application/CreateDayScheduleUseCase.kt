// CreateDayScheduleUseCase.kt
package com.example.clinic.scheduling.application

import com.example.clinic.scheduling.domain.model.DaySchedule
import com.example.clinic.scheduling.domain.model.DayScheduleId
import com.example.clinic.scheduling.domain.model.DayScheduleRepository
import com.example.clinic.scheduling.domain.model.DoctorId
import com.example.clinic.scheduling.domain.model.TimeRange
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate

data class CreateDayScheduleCommand(
    val doctorId: DoctorId,
    val date: LocalDate,
    val timeSlots: List<TimeRange> = emptyList(),
)

data class CreateDayScheduleResult(
    val scheduleId: DayScheduleId,
)

@Service
class CreateDayScheduleUseCase(
    private val repository: DayScheduleRepository,
) {
    @Transactional
    fun execute(
        command: CreateDayScheduleCommand,
    ): CreateDayScheduleResult {
        val schedule = DaySchedule.create(
            doctorId = command.doctorId,
            date = command.date,
        )
        command.timeSlots.forEach { timeRange ->
            schedule.addTimeSlot(timeRange)
        }
        val saved = repository.save(schedule)
        return CreateDayScheduleResult(scheduleId = saved.id)
    }
}
