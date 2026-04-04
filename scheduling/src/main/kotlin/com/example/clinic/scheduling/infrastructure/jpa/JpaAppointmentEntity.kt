// JpaAppointmentEntity.kt（インフラ層）
package com.example.clinic.scheduling.infrastructure.jpa

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.LocalTime
import java.util.UUID

@Entity
@Table(name = "appointments")
open class JpaAppointmentEntity(
    @Id
    @Column(columnDefinition = "uuid")
    open val id: UUID = UUID.randomUUID(),

    @Column(name = "patient_id", columnDefinition = "uuid")
    open val patientId: UUID = UUID.randomUUID(),

    @Column(name = "status")
    open var status: String = "PENDING",

    @Column(name = "start_time")
    open var startTime: LocalTime = LocalTime.MIN,

    @Column(name = "end_time")
    open var endTime: LocalTime = LocalTime.MIN,
)
