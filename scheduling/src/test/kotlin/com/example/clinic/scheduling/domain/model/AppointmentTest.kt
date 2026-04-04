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

    // --- 追加テスト ---

    @Test
    fun `キャンセル済みの予約を確定するとエラー`() {
        val appointment = createPending()
        appointment.cancel("体調不良")
        assertThrows(IllegalStateException::class.java) {
            appointment.confirm()
        }
    }

    @Test
    fun `キャンセルにreasonが保存される`() {
        val appointment = createPending()
        val reason = "都合が悪くなりました"
        appointment.cancel(reason)
        val status = appointment.getStatus()
        assertInstanceOf(AppointmentStatus.Cancelled::class.java, status)
        assertEquals(reason, (status as AppointmentStatus.Cancelled).reason)
    }

    @Test
    fun `確定済みの予約もキャンセルできる`() {
        val appointment = createPending()
        appointment.confirm()
        appointment.cancel("日程変更")
        assertInstanceOf(
            AppointmentStatus.Cancelled::class.java,
            appointment.getStatus(),
        )
    }

    @Test
    fun `既にキャンセル済みの予約を再キャンセルするとエラー`() {
        val appointment = createPending()
        appointment.cancel("最初のキャンセル")
        assertThrows(IllegalStateException::class.java) {
            appointment.cancel("二回目のキャンセル")
        }
    }
}
