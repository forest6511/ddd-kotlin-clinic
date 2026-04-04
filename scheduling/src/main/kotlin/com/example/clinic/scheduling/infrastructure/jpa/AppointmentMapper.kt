// AppointmentMapper.kt（インフラ層）
package com.example.clinic.scheduling.infrastructure.jpa

import com.example.clinic.scheduling.domain.model.Appointment
import com.example.clinic.scheduling.domain.model.AppointmentId
import com.example.clinic.scheduling.domain.model.AppointmentStatus
import com.example.clinic.scheduling.domain.model.PatientId
import com.example.clinic.scheduling.domain.model.TimeRange

object AppointmentMapper {
    fun toJpa(
        domain: Appointment,
    ): JpaAppointmentEntity =
        JpaAppointmentEntity(
            id = domain.id.value,
            patientId = domain.patientId.value,
            status = domain.getStatus().toDbValue(),
            startTime = domain.getTimeRange().start,
            endTime = domain.getTimeRange().end,
        )

    fun toDomain(
        jpa: JpaAppointmentEntity,
    ): Appointment = Appointment.reconstitute(
        id = AppointmentId(jpa.id),
        patientId = PatientId(jpa.patientId),
        status = AppointmentStatus.fromDbValue(
            jpa.status
        ),
        timeRange = TimeRange(
            jpa.startTime, jpa.endTime
        ),
    )
}
