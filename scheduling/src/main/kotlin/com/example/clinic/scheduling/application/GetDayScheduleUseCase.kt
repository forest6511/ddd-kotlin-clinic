// GetDayScheduleUseCase.kt
package com.example.clinic.scheduling.application

import com.example.clinic.scheduling.domain.model.DayScheduleId
import com.example.clinic.scheduling.domain.model.DayScheduleRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.util.UUID

data class DayScheduleResult(
    val scheduleId: UUID,
    val doctorId: UUID,
    val date: LocalDate,
    val totalSlots: Int,
    val availableSlots: Int,
)

@Service
class GetDayScheduleUseCase(
    private val repository: DayScheduleRepository,
) {
    @Transactional(readOnly = true)
    fun execute(scheduleId: DayScheduleId): DayScheduleResult {
        val schedule = repository.findById(scheduleId)
            ?: throw ScheduleNotFoundException(scheduleId)
        val slots = schedule.getTimeSlots()
        return DayScheduleResult(
            scheduleId = schedule.id.value,
            doctorId = schedule.doctorId.value,
            date = schedule.date,
            totalSlots = slots.size,
            availableSlots = slots.count { it.isAvailable },
        )
    }
}
