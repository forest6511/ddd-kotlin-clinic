// DayScheduleMapper.kt（インフラ層）
package com.example.clinic.scheduling.infrastructure.jpa

import com.example.clinic.scheduling.domain.model.DaySchedule
import com.example.clinic.scheduling.domain.model.DayScheduleId
import com.example.clinic.scheduling.domain.model.DoctorId
import com.example.clinic.scheduling.domain.model.TimeRange
import com.example.clinic.scheduling.domain.model.TimeSlot
import com.example.clinic.scheduling.domain.model.TimeSlotId

object DayScheduleMapper {
    fun toJpa(
        domain: DaySchedule,
    ): JpaDayScheduleEntity {
        val entity = JpaDayScheduleEntity(
            id = domain.id.value,
            doctorId = domain.doctorId.value,
            date = domain.date,
            version = domain.getVersion(),
        )
        // TimeSlotをOneToMany関係でJPAエンティティに変換
        domain.getTimeSlots()
            .map { TimeSlotMapper.toJpa(it, entity) }
            .forEach { entity.timeSlots.add(it) }
        return entity
    }

    fun toDomain(
        jpa: JpaDayScheduleEntity,
    ): DaySchedule = DaySchedule.reconstitute(
        id = DayScheduleId(jpa.id),
        doctorId = DoctorId(jpa.doctorId),
        date = jpa.date,
        timeSlots = jpa.timeSlots.map {
            TimeSlotMapper.toDomain(it)
        },
        version = jpa.version,
    )
}

object TimeSlotMapper {
    fun toJpa(
        domain: TimeSlot,
        parent: JpaDayScheduleEntity,
    ): JpaTimeSlotEntity = JpaTimeSlotEntity(
        id = domain.id.value,
        daySchedule = parent,
        startTime = domain.timeRange.start,
        endTime = domain.timeRange.end,
        appointmentId = domain.getAppointment()?.id?.value,
    )

    fun toDomain(
        jpa: JpaTimeSlotEntity,
    ): TimeSlot = TimeSlot(
        id = TimeSlotId(jpa.id),
        timeRange = TimeRange(jpa.startTime, jpa.endTime),
    )
}
