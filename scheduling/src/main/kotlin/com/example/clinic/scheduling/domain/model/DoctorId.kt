// DoctorId.kt
package com.example.clinic.scheduling.domain.model

import java.util.UUID

@JvmInline
value class DoctorId(val value: UUID) {
    companion object {
        fun generate(): DoctorId =
            DoctorId(UUID.randomUUID())
    }
}

// PatientId.kt
@JvmInline
value class PatientId(val value: UUID) {
    companion object {
        fun generate(): PatientId =
            PatientId(UUID.randomUUID())
    }
}
