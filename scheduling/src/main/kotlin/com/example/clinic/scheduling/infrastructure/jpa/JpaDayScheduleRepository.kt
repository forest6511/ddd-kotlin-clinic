// JpaDayScheduleRepository.kt（インフラ層）
package com.example.clinic.scheduling.infrastructure.jpa

import org.springframework.data.jpa.repository.JpaRepository
import java.time.LocalDate
import java.util.UUID

interface JpaDayScheduleRepository :
    JpaRepository<JpaDayScheduleEntity, UUID> {

    fun findByDoctorIdAndDate(
        doctorId: UUID,
        date: LocalDate,
    ): JpaDayScheduleEntity?
}
