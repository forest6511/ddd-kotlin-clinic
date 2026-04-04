// DayScheduleRepositoryIntegrationTest.kt
package com.example.clinic.scheduling.infrastructure.jpa

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.testcontainers.containers.PostgreSQLContainer
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import org.springframework.boot.testcontainers.service.connection.ServiceConnection
import java.time.LocalDate
import java.util.UUID

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
class DayScheduleRepositoryIntegrationTest {

    companion object {
        @Container
        @ServiceConnection
        val postgres: PostgreSQLContainer<*> =
            PostgreSQLContainer("postgres:16")
    }

    @Autowired
    lateinit var jpaRepo: JpaDayScheduleRepository

    @Test
    fun `DayScheduleEntityを保存して取得できる`() {
        val id = UUID.randomUUID()
        val doctorId = UUID.randomUUID()
        val date = LocalDate.of(2026, 4, 10)

        val entity = JpaDayScheduleEntity(
            id = id,
            doctorId = doctorId,
            date = date,
            version = 0,
        )
        jpaRepo.save(entity)

        val found = jpaRepo.findById(id)
        assertTrue(found.isPresent)
        assertEquals(id, found.get().id)
        assertEquals(doctorId, found.get().doctorId)
        assertEquals(date, found.get().date)
    }

    @Test
    fun `医師IDと日付で検索できる`() {
        val doctorId = UUID.randomUUID()
        val date = LocalDate.of(2026, 4, 15)

        val entity = JpaDayScheduleEntity(
            id = UUID.randomUUID(),
            doctorId = doctorId,
            date = date,
            version = 0,
        )
        jpaRepo.save(entity)

        val found = jpaRepo.findByDoctorIdAndDate(doctorId, date)
        assertNotNull(found)
        assertEquals(doctorId, found!!.doctorId)
        assertEquals(date, found.date)
    }

    @Test
    fun `存在しないIDはemptyを返す`() {
        val nonExistentId = UUID.randomUUID()
        val found = jpaRepo.findById(nonExistentId)
        assertFalse(found.isPresent)
    }
}
