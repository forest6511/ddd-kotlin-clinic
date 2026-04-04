// ScheduleController.kt
package com.example.clinic.scheduling.presentation

import com.example.clinic.scheduling.application.CreateDayScheduleCommand
import com.example.clinic.scheduling.application.CreateDayScheduleUseCase
import com.example.clinic.scheduling.application.GetDayScheduleUseCase
import com.example.clinic.scheduling.domain.model.DayScheduleId
import com.example.clinic.scheduling.domain.model.DoctorId
import com.example.clinic.scheduling.domain.model.TimeRange
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID

data class CreateScheduleRequest(
    val doctorId: String,
    val date: String,
    val timeSlots: List<TimeSlotRequest> = emptyList(),
)

data class TimeSlotRequest(
    val startTime: String,
    val endTime: String,
)

data class CreateScheduleResponse(
    val scheduleId: UUID,
)

data class ScheduleResponse(
    val scheduleId: UUID,
    val doctorId: UUID,
    val date: LocalDate,
    val totalSlots: Int,
    val availableSlots: Int,
)

@RestController
@RequestMapping("/api/schedules")
class ScheduleController(
    private val createUseCase: CreateDayScheduleUseCase,
    private val getUseCase: GetDayScheduleUseCase,
) {
    @PostMapping
    fun create(
        @RequestBody request: CreateScheduleRequest,
    ): ResponseEntity<CreateScheduleResponse> {
        val command = CreateDayScheduleCommand(
            doctorId = DoctorId(UUID.fromString(request.doctorId)),
            date = LocalDate.parse(request.date),
            timeSlots = request.timeSlots.map { slot ->
                TimeRange(
                    LocalTime.parse(slot.startTime),
                    LocalTime.parse(slot.endTime),
                )
            },
        )
        val result = createUseCase.execute(command)
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(CreateScheduleResponse(result.scheduleId.value))
    }

    @GetMapping("/{scheduleId}")
    fun get(
        @PathVariable scheduleId: UUID,
    ): ResponseEntity<ScheduleResponse> {
        val result = getUseCase.execute(DayScheduleId(scheduleId))
        return ResponseEntity.ok(
            ScheduleResponse(
                scheduleId = result.scheduleId,
                doctorId = result.doctorId,
                date = result.date,
                totalSlots = result.totalSlots,
                availableSlots = result.availableSlots,
            )
        )
    }
}
