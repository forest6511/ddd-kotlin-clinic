// CancelAppointmentUseCase.kt
package com.example.clinic.scheduling.application

import com.example.clinic.scheduling.domain.model.AppointmentId
import com.example.clinic.scheduling.domain.model.DayScheduleId
import com.example.clinic.scheduling.domain.model.DayScheduleRepository
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

data class CancelAppointmentCommand(
    val scheduleId: DayScheduleId,
    val appointmentId: AppointmentId,
    val reason: String = "患者都合",
)

class AppointmentNotFoundException(id: AppointmentId) :
    RuntimeException("予約が見つかりません: ${id.value}")

@Service
class CancelAppointmentUseCase(
    private val repository: DayScheduleRepository,
    private val eventPublisher: ApplicationEventPublisher,
) {
    @Transactional
    fun execute(command: CancelAppointmentCommand) {
        val schedule = repository.findById(command.scheduleId)
            ?: throw ScheduleNotFoundException(command.scheduleId)
        schedule.cancelAppointment(
            appointmentId = command.appointmentId,
            reason = command.reason,
        )
        repository.save(schedule)
        schedule.getDomainEvents().forEach {
            eventPublisher.publishEvent(it)
        }
        schedule.clearDomainEvents()
    }
}
