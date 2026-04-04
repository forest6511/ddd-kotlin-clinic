// JpaDayScheduleEntity.kt（インフラ層）
package com.example.clinic.scheduling.infrastructure.jpa

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.OneToMany
import jakarta.persistence.Table
import jakarta.persistence.Version
import org.springframework.data.domain.Persistable
import java.time.LocalDate
import java.util.UUID

@Entity
@Table(name = "day_schedules")
open class JpaDayScheduleEntity(
    @Id
    @Column(columnDefinition = "uuid")
    open val id: UUID = UUID.randomUUID(),

    @Column(name = "doctor_id", columnDefinition = "uuid")
    open val doctorId: UUID = UUID.randomUUID(),

    @Column(name = "schedule_date")
    open val date: LocalDate = LocalDate.now(),

    @Version
    open var version: Long = 0,

    @OneToMany(mappedBy = "daySchedule",
        cascade = [jakarta.persistence.CascadeType.ALL],
        orphanRemoval = true)
    open val timeSlots: MutableList<JpaTimeSlotEntity> =
        mutableListOf(),
) : Persistable<UUID> {

    override fun getId(): UUID = id

    override fun isNew(): Boolean = version == 0L
}
