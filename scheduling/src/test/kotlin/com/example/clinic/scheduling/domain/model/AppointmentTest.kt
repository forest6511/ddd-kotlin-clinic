// AppointmentTest.kt（生成・状態チェック）
package com.example.clinic.scheduling.domain.model

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import java.time.LocalTime
import java.util.UUID

class AppointmentTest {
    private fun createPending() = Appointment.create(
        patientId = PatientId(UUID.randomUUID()),
        timeRange = TimeRange(
            LocalTime.of(9, 0), LocalTime.of(9, 30)
        ),
    )

    @Test
    fun `新規作成の予約はPending状態`() {
        val appointment = createPending()
        assertInstanceOf(
            AppointmentStatus.Pending::class.java,
            appointment.getStatus(),
        )
    }

    @Test
    fun `Pending状態の予約を確定できる`() {
        val appointment = createPending()
        appointment.confirm()
        assertInstanceOf(
            AppointmentStatus.Confirmed::class.java,
            appointment.getStatus(),
        )
    }

    @Test
    fun `確定済みの予約を再確定するとエラー`() {
        val appointment = Appointment.create(
            patientId = PatientId(UUID.randomUUID()),
            timeRange = TimeRange(
                LocalTime.of(9, 0), LocalTime.of(9, 30)
            ),
        )
        appointment.confirm()
        assertThrows(IllegalStateException::class.java) {
            appointment.confirm()
        }
    }
}
