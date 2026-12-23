package com.example.util

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.model.formatNumber

class JobsiteAlertReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        JobsiteNotificationScheduler.ensureChannel(context)
        val alertId = intent.getIntExtra(JobsiteNotificationScheduler.EXTRA_ALERT_ID, 1001)
        val title = intent.getStringExtra(JobsiteNotificationScheduler.EXTRA_TITLE)
            ?: "My Mastermind"
        val body = intent.getStringExtra(JobsiteNotificationScheduler.EXTRA_BODY)
            ?: "Jobsite alert ready."

        JobsiteNotificationScheduler.markFired(context, alertId)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val tapPending = PendingIntent.getActivity(
            context,
            alertId,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, JobsiteNotificationScheduler.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_alert)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(tapPending)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(alertId, notification)
        } catch (_: SecurityException) {
            // Permission revoked concurrently
        }
    }
}

object JobsiteNotificationScheduler {
    const val CHANNEL_ID = "jobsite_alerts_v1"
    const val EXTRA_ALERT_ID = "alert_id"
    const val EXTRA_TITLE = "alert_title"
    const val EXTRA_BODY = "alert_body"
    private const val PREFS_NAME = "jobsite_alert_prefs"

    fun hasNotificationPermission(context: Context): Boolean {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
    }

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            val existing = nm.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val ch = NotificationChannel(
                    CHANNEL_ID,
                    "Cure Timers & Invoice Alerts",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Alerts when concrete/paint cure windows finish or unpaid invoices are due for follow-up."
                }
                nm.createNotificationChannel(ch)
            }
        }
    }

    fun timerRequestCode(timerId: Long): Int =
        100_000 + ((timerId and 0x00FFFFFFL).toInt())

    fun invoiceRequestCode(invoiceId: Long): Int =
        200_000 + ((invoiceId and 0x00FFFFFFL).toInt())

    fun scheduledTriggerAt(context: Context, requestCode: Int): Long {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val triggerAt = prefs.getLong("alert_$requestCode", 0L)
        if (triggerAt <= System.currentTimeMillis()) return 0L
        val intent = Intent(context, JobsiteAlertReceiver::class.java)
        val existing = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        return if (existing != null) triggerAt else 0L
    }

    fun isScheduled(context: Context, requestCode: Int): Boolean =
        scheduledTriggerAt(context, requestCode) > 0L

    fun markFired(context: Context, requestCode: Int) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .remove("alert_$requestCode")
            .apply()
    }

    fun scheduleCureTimerAlert(
        context: Context,
        timerId: Long,
        timerTitle: String,
        jobName: String,
        triggerAtMillis: Long,
        langCode: String = "en"
    ): Boolean {
        ensureChannel(context)
        if (triggerAtMillis <= System.currentTimeMillis()) return false
        val requestCode = timerRequestCode(timerId)
        val site = jobName.ifBlank { "Jobsite" }
        val (title, body) = when (langCode) {
            "es" -> "Listo: $timerTitle" to "$site — terminó el tiempo de fraguado o secado."
            "fr" -> "Prêt : $timerTitle" to "$site — le délai de séchage est terminé."
            "de" -> "Bereit: $timerTitle" to "$site — Trocknungs-/Aushärtezeit ist abgelaufen."
            "pt" -> "Pronto: $timerTitle" to "$site — tempo de cura ou secagem concluído."
            "vi" -> "Hoàn tất: $timerTitle" to "$site — đã đủ thời gian khô/bảo dưỡng."
            "zh" -> "已就绪：$timerTitle" to "$site — 养护/重涂时间已到。"
            "tl" -> "Handa na: $timerTitle" to "$site — tapos na ang cure / recoat window."
            "pl" -> "Gotowe: $timerTitle" to "$site — czas wiązania lub schnięcia dobiegł końca."
            "it" -> "Pronto: $timerTitle" to "$site — tempo di maturazione/asciugatura completato."
            "ja" -> "完了：$timerTitle" to "$site — 養生・乾燥時間が完了しました。"
            else -> "Ready: $timerTitle" to "$site — cure / recoat window is complete."
        }
        return scheduleAt(context, requestCode, title, body, triggerAtMillis)
    }

    fun scheduleInvoiceReminder(
        context: Context,
        invoiceId: Long,
        invoiceTitle: String,
        jobName: String,
        balanceDue: Double,
        delayHours: Int = 48,
        langCode: String = "en"
    ): Boolean {
        ensureChannel(context)
        val requestCode = invoiceRequestCode(invoiceId)
        val triggerAt = System.currentTimeMillis() + delayHours.coerceAtLeast(1) * 3_600_000L
        val amt = "$${formatNumber(balanceDue, 2)}"
        val site = jobName.ifBlank { "Project" }
        val (title, body) = when (langCode) {
            "es" -> "Seguimiento factura: $invoiceTitle" to "$site — saldo pendiente $amt. Toca para enviar recordatorio."
            "fr" -> "Relance facture : $invoiceTitle" to "$site — solde ouvert $amt. Touchez pour relancer."
            "de" -> "Rechnungserinnerung: $invoiceTitle" to "$site — offen: $amt. Tippen zum Erinnern."
            "pt" -> "Lembrete fatura: $invoiceTitle" to "$site — saldo em aberto $amt. Toque para cobrar."
            "vi" -> "Nhắc hóa đơn: $invoiceTitle" to "$site — còn lại $amt. Chạm để gửi nhắc nhở."
            "zh" -> "账单跟进：$invoiceTitle" to "$site — 未结余额 $amt，点击发送提醒。"
            "tl" -> "Invoice Follow-Up: $invoiceTitle" to "$site — balanseng $amt. I-tap para mag-text."
            "pl" -> "Przypomnienie faktury: $invoiceTitle" to "$site — do zapłaty $amt. Dotknij, aby wysłać."
            "it" -> "Sollecito fattura: $invoiceTitle" to "$site — saldo aperto $amt. Tocca per inviare."
            "ja" -> "請求フォロー：$invoiceTitle" to "$site — 未払残高 $amt。タップして連絡。"
            else -> "Invoice Follow-Up: $invoiceTitle" to "$site — $amt balance open. Tap to send draw reminder."
        }
        return scheduleAt(context, requestCode, title, body, triggerAt)
    }

    fun cancelAlert(context: Context, requestCode: Int) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
        val intent = Intent(context, JobsiteAlertReceiver::class.java)
        val pending = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pending != null) {
            am?.cancel(pending)
            pending.cancel()
        }
        markFired(context, requestCode)
    }

    private fun scheduleAt(
        context: Context,
        requestCode: Int,
        title: String,
        body: String,
        triggerAtMillis: Long
    ): Boolean {
        val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return false
        val intent = Intent(context, JobsiteAlertReceiver::class.java).apply {
            putExtra(EXTRA_ALERT_ID, requestCode)
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_BODY, body)
        }
        val pending = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        runCatching {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pending)
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putLong("alert_$requestCode", triggerAtMillis)
                .apply()
            return true
        }
        return false
    }
}
