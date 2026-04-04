// InMemoryDayScheduleRepository.kt（テスト用）
package com.example.clinic.scheduling.domain.model

import java.time.LocalDate

class InMemoryDayScheduleRepository :
    DayScheduleRepository {
    private val store =
        mutableMapOf<DayScheduleId, DaySchedule>()

    override fun save(s: DaySchedule): DaySchedule {
        store[s.id] = s; return s
    }
    override fun findById(id: DayScheduleId) = store[id]
    override fun findByDoctorIdAndDate(
        doctorId: DoctorId, date: LocalDate,
    ) = store.values.find {
        it.doctorId == doctorId && it.date == date
    }
    override fun delete(s: DaySchedule) {
        store.remove(s.id)
    }
    fun clear() = store.clear()
}
