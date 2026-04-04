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
        // TimeSlotはOneToMany関係でJPAエンティティに変換（TimeSlotMapperで処理）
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
    fun toDomain(jpa: JpaTimeSlotEntity): TimeSlot =
        TimeSlot(
            id = TimeSlotId(jpa.id),
            timeRange = TimeRange(jpa.startTime, jpa.endTime),
        )
}
