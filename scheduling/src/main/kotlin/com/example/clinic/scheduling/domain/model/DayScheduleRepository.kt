// DayScheduleRepository.kt（ドメイン層）
package com.example.clinic.scheduling.domain.model

import java.time.LocalDate

interface DayScheduleRepository {
    fun save(daySchedule: DaySchedule): DaySchedule
    fun findById(id: DayScheduleId): DaySchedule?
    fun findByDoctorIdAndDate(
        doctorId: DoctorId,
        date: LocalDate,
    ): DaySchedule?
    fun delete(daySchedule: DaySchedule)
}
