// DoctorIdTest.kt
package com.example.clinic.scheduling.domain.model

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import java.util.UUID

class DoctorIdTest {

    @Test
    fun `同じUUIDのDoctorIdは等しい`() {
        val uuid = UUID.randomUUID()
        val id1 = DoctorId(uuid)
        val id2 = DoctorId(uuid)
        assertEquals(id1, id2)
    }

    @Test
    fun `異なるUUIDのDoctorIdは等しくない`() {
        val id1 = DoctorId(UUID.randomUUID())
        val id2 = DoctorId(UUID.randomUUID())
        assertNotEquals(id1, id2)
    }

    @Test
    fun `generateは毎回異なるIDを生成する`() {
        val id1 = DoctorId.generate()
        val id2 = DoctorId.generate()
        assertNotEquals(id1, id2)
    }

    @Test
    fun `同じUUIDのPatientIdは等しい`() {
        val uuid = UUID.randomUUID()
        val id1 = PatientId(uuid)
        val id2 = PatientId(uuid)
        assertEquals(id1, id2)
    }

    @Test
    fun `generateは毎回異なるPatientIdを生成する`() {
        val id1 = PatientId.generate()
        val id2 = PatientId.generate()
        assertNotEquals(id1, id2)
    }
}
