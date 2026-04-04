// GetAppointmentsUseCase.kt
package com.example.clinic.scheduling.application

import com.example.clinic.scheduling.domain.model.DayScheduleId
import com.example.clinic.scheduling.domain.model.DayScheduleRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalTime
import java.util.UUID

data class AppointmentSummary(
    val appointmentId: UUID,
    val patientId: UUID,
    val startTime: LocalTime,
    val endTime: LocalTime,
    val status: String,
)

@Service
class GetAppointmentsUseCase(
    private val repository: DayScheduleRepository,
) {
    @Transactional(readOnly = true)
    fun execute(scheduleId: DayScheduleId): List<AppointmentSummary> {
        val schedule = repository.findById(scheduleId)
            ?: throw ScheduleNotFoundException(scheduleId)
        return schedule.getTimeSlots()
            .mapNotNull { slot -> slot.getAppointment() }
            .map { appointment ->
                AppointmentSummary(
                    appointmentId = appointment.id.value,
                    patientId = appointment.patientId.value,
                    startTime = appointment.getTimeRange().start,
                    endTime = appointment.getTimeRange().end,
                    status = appointment.getStatus().toDbValue(),
                )
            }
    }
}
