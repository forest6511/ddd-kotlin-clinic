// AppointmentController.kt
package com.example.clinic.scheduling.presentation

import com.example.clinic.scheduling.application.BookAppointmentCommand
import com.example.clinic.scheduling.application.BookAppointmentResult
import com.example.clinic.scheduling.application.BookAppointmentUseCase
import com.example.clinic.scheduling.domain.model.DayScheduleId
import com.example.clinic.scheduling.domain.model.PatientId
import com.example.clinic.scheduling.domain.model.TimeRange
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.time.LocalTime
import java.util.UUID

data class BookAppointmentRequest(
    val patientId: String,
    val startTime: String,
    val endTime: String,
)

data class AppointmentResponse(
    val appointmentId: UUID,
    val status: String,
) {
    companion object {
        fun from(result: BookAppointmentResult): AppointmentResponse =
            AppointmentResponse(
                appointmentId = result.appointmentId.value,
                status = result.status.toDbValue(),
            )
    }
}

@RestController
@RequestMapping("/api/schedules")
class AppointmentController(
    private val bookUseCase: BookAppointmentUseCase,
) {
    @PostMapping("/{scheduleId}/appointments")
    fun book(
        @PathVariable scheduleId: UUID,
        @RequestBody request: BookAppointmentRequest,
    ): ResponseEntity<AppointmentResponse> {
        val command = BookAppointmentCommand(
            scheduleId = DayScheduleId(scheduleId),
            patientId = PatientId(
                UUID.fromString(request.patientId)
            ),
            timeRange = TimeRange(
                LocalTime.parse(request.startTime),
                LocalTime.parse(request.endTime),
            ),
        )
        val result = bookUseCase.execute(command)
        return ResponseEntity.status(
            HttpStatus.CREATED
        ).body(
            AppointmentResponse.from(result)
        )
    }
}
