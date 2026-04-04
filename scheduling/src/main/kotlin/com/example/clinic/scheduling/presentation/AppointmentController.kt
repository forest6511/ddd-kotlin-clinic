// AppointmentController.kt
package com.example.clinic.scheduling.presentation

import com.example.clinic.scheduling.application.BookAppointmentCommand
import com.example.clinic.scheduling.application.BookAppointmentResult
import com.example.clinic.scheduling.application.BookAppointmentUseCase
import com.example.clinic.scheduling.application.CancelAppointmentCommand
import com.example.clinic.scheduling.application.CancelAppointmentUseCase
import com.example.clinic.scheduling.application.GetAppointmentsUseCase
import com.example.clinic.scheduling.application.GetAvailableSlotsUseCase
import com.example.clinic.scheduling.domain.model.AppointmentId
import com.example.clinic.scheduling.domain.model.DayScheduleId
import com.example.clinic.scheduling.domain.model.PatientId
import com.example.clinic.scheduling.domain.model.TimeRange
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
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

data class SlotResponse(
    val startTime: LocalTime,
    val endTime: LocalTime,
    val available: Boolean,
)

data class AppointmentListResponse(
    val appointmentId: UUID,
    val patientId: UUID,
    val startTime: LocalTime,
    val endTime: LocalTime,
    val status: String,
)

data class CancelRequest(
    val reason: String = "患者都合",
)

@RestController
@RequestMapping("/api/schedules")
class AppointmentController(
    private val bookUseCase: BookAppointmentUseCase,
    private val getSlotsUseCase: GetAvailableSlotsUseCase,
    private val getAppointmentsUseCase: GetAppointmentsUseCase,
    private val cancelUseCase: CancelAppointmentUseCase,
) {
    // POST /api/schedules/{scheduleId}/appointments — 予約を作成
    @PostMapping("/{scheduleId}/appointments")
    fun book(
        @PathVariable scheduleId: UUID,
        @RequestBody request: BookAppointmentRequest,
    ): ResponseEntity<AppointmentResponse> {
        val command = BookAppointmentCommand(
            scheduleId = DayScheduleId(scheduleId),
            patientId = PatientId(UUID.fromString(request.patientId)),
            timeRange = TimeRange(
                java.time.LocalTime.parse(request.startTime),
                java.time.LocalTime.parse(request.endTime),
            ),
        )
        val result = bookUseCase.execute(command)
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(AppointmentResponse.from(result))
    }

    // GET /api/schedules/{scheduleId}/slots — 診察枠一覧（空き状況含む）
    @GetMapping("/{scheduleId}/slots")
    fun getSlots(
        @PathVariable scheduleId: UUID,
    ): ResponseEntity<List<SlotResponse>> {
        val results = getSlotsUseCase.execute(DayScheduleId(scheduleId))
        return ResponseEntity.ok(
            results.map { SlotResponse(it.startTime, it.endTime, it.available) }
        )
    }

    // GET /api/schedules/{scheduleId}/appointments — 予約一覧
    @GetMapping("/{scheduleId}/appointments")
    fun getAppointments(
        @PathVariable scheduleId: UUID,
    ): ResponseEntity<List<AppointmentListResponse>> {
        val results = getAppointmentsUseCase.execute(DayScheduleId(scheduleId))
        return ResponseEntity.ok(
            results.map {
                AppointmentListResponse(
                    it.appointmentId, it.patientId,
                    it.startTime, it.endTime, it.status,
                )
            }
        )
    }

    // DELETE /api/schedules/{scheduleId}/appointments/{appointmentId} — 予約をキャンセル
    @DeleteMapping("/{scheduleId}/appointments/{appointmentId}")
    fun cancel(
        @PathVariable scheduleId: UUID,
        @PathVariable appointmentId: UUID,
        @RequestBody(required = false) request: CancelRequest?,
    ): ResponseEntity<Void> {
        cancelUseCase.execute(
            CancelAppointmentCommand(
                scheduleId = DayScheduleId(scheduleId),
                appointmentId = AppointmentId(appointmentId),
                reason = request?.reason ?: "患者都合",
            )
        )
        return ResponseEntity.noContent().build()
    }
}
