// DayScheduleRepositoryImpl.kt（インフラ層）
package com.example.clinic.scheduling.infrastructure.jpa

import com.example.clinic.scheduling.domain.model.DaySchedule
import com.example.clinic.scheduling.domain.model.DayScheduleId
import com.example.clinic.scheduling.domain.model.DayScheduleRepository
import com.example.clinic.scheduling.domain.model.DoctorId
import org.springframework.stereotype.Repository
import java.time.LocalDate

@Repository
class DayScheduleRepositoryImpl(
    private val jpaRepository: JpaDayScheduleRepository,
) : DayScheduleRepository {

    override fun save(schedule: DaySchedule): DaySchedule {
        val jpa = DayScheduleMapper.toJpa(schedule)
        return DayScheduleMapper.toDomain(
            jpaRepository.save(jpa)
        )
    }

    override fun findById(id: DayScheduleId): DaySchedule? =
        jpaRepository.findById(id.value)
            .map { DayScheduleMapper.toDomain(it) }
            .orElse(null)

    override fun findByDoctorIdAndDate(
        doctorId: DoctorId,
        date: LocalDate,
    ): DaySchedule? =
        jpaRepository.findByDoctorIdAndDate(
            doctorId.value, date
        )?.let { DayScheduleMapper.toDomain(it) }

    override fun delete(schedule: DaySchedule) {
        jpaRepository.deleteById(schedule.id.value)
    }
}
