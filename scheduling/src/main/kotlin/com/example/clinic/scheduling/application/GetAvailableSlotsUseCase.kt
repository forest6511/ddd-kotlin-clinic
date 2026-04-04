// GetAvailableSlotsUseCase.kt
package com.example.clinic.scheduling.application

import com.example.clinic.scheduling.domain.model.DayScheduleId
import com.example.clinic.scheduling.domain.model.DayScheduleRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalTime

data class SlotResult(
    val startTime: LocalTime,
    val endTime: LocalTime,
    val available: Boolean,
)

@Service
class GetAvailableSlotsUseCase(
    private val repository: DayScheduleRepository,
) {
    // コマンド（POST）と違い、読み取り専用の投影（クエリ）
    @Transactional(readOnly = true)
    fun execute(scheduleId: DayScheduleId): List<SlotResult> {
        val schedule = repository.findById(scheduleId)
            ?: throw ScheduleNotFoundException(scheduleId)
        return schedule.getTimeSlots().map { slot ->
            SlotResult(
                startTime = slot.timeRange.start,
                endTime = slot.timeRange.end,
                available = slot.isAvailable,
            )
        }
    }
}
