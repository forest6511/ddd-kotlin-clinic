// JpaTimeSlotEntity.kt（インフラ層）
package com.example.clinic.scheduling.infrastructure.jpa

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import java.time.LocalTime
import java.util.UUID

@Entity
@Table(name = "time_slots")
open class JpaTimeSlotEntity(
    @Id
    @Column(columnDefinition = "uuid")
    open val id: UUID = UUID.randomUUID(),

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "day_schedule_id")
    open var daySchedule: JpaDayScheduleEntity? = null,

    @Column(name = "start_time")
    open val startTime: LocalTime = LocalTime.MIN,

    @Column(name = "end_time")
    open val endTime: LocalTime = LocalTime.MIN,

    @Column(name = "appointment_id", columnDefinition = "uuid")
    open var appointmentId: UUID? = null,
)
