// AppointmentNotificationListener.kt
package com.example.clinic.notification.application

import com.example.clinic.scheduling.domain.event.AppointmentConfirmed
import org.springframework.stereotype.Component
import org.springframework.transaction.event.TransactionPhase
import org.springframework.transaction.event.TransactionalEventListener

@Component
class AppointmentNotificationListener {

    @TransactionalEventListener(
        phase = TransactionPhase.AFTER_COMMIT,
    )
    fun onAppointmentConfirmed(
        event: AppointmentConfirmed,
    ) {
        // 予約確定の通知を送る
        println(
            "通知: 患者${event.patientId}の" +
            "予約が確定しました"
        )
    }
}
