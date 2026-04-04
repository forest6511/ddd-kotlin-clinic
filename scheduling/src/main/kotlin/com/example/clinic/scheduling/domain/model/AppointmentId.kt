// AppointmentId.kt
package com.example.clinic.scheduling.domain.model

import java.util.UUID

@JvmInline
value class AppointmentId(val value: UUID) {
    companion object {
        fun generate(): AppointmentId =
            AppointmentId(UUID.randomUUID())
    }
}

// TimeSlotId.kt
@JvmInline
value class TimeSlotId(val value: UUID) {
    companion object {
        fun generate(): TimeSlotId =
            TimeSlotId(UUID.randomUUID())
    }
}

// DayScheduleId.kt
@JvmInline
value class DayScheduleId(val value: UUID) {
    companion object {
        fun generate(): DayScheduleId =
            DayScheduleId(UUID.randomUUID())
    }
}
