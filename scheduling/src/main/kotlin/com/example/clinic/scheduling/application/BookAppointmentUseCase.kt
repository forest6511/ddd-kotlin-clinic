// BookAppointmentUseCase.kt（アプリケーション層）
package com.example.clinic.scheduling.application

import com.example.clinic.scheduling.domain.model.AppointmentId
import com.example.clinic.scheduling.domain.model.AppointmentStatus
import com.example.clinic.scheduling.domain.model.DayScheduleId
import com.example.clinic.scheduling.domain.model.DayScheduleRepository
import com.example.clinic.scheduling.domain.model.PatientId
import com.example.clinic.scheduling.domain.model.TimeRange
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

data class BookAppointmentCommand(
    val scheduleId: DayScheduleId,
    val patientId: PatientId,
    val timeRange: TimeRange,
)

data class BookAppointmentResult(
    val appointmentId: AppointmentId,
    val status: AppointmentStatus,
)

class ScheduleNotFoundException(id: DayScheduleId) :
    RuntimeException("スケジュールが見つかりません: ${id.value}")

@Service
class BookAppointmentUseCase(
    private val repository: DayScheduleRepository,
    private val eventPublisher: ApplicationEventPublisher,
) {
    @Transactional
    fun execute(
        command: BookAppointmentCommand,
    ): BookAppointmentResult {
        // 1. 集約をロード
        val schedule = repository.findById(command.scheduleId)
            ?: throw ScheduleNotFoundException(command.scheduleId)
        // 2. ドメインに委譲（ロジックはここにない）
        val appointment = schedule.bookAppointment(
            patientId = command.patientId,
            timeRange = command.timeRange,
        )
        // 3. 保存
        repository.save(schedule)

        // 4. ドメインイベントの発行
        schedule.getDomainEvents().forEach {
            eventPublisher.publishEvent(it)
        }
        schedule.clearDomainEvents()

        return BookAppointmentResult(
            appointmentId = appointment.id,
            status = appointment.getStatus(),
        )
    }
}
