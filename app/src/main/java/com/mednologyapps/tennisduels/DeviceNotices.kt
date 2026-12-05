package com.mednologyapps.tennisduels

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import java.time.Instant

internal data class DuelNotice(
    val id: String,
    val title: String,
    val message: String,
    val duelId: Int?,
    val time: Instant = Instant.now(),
    val read: Boolean = false,
) {
    companion object {
        val samples = listOf(
            "Nuevo reto" to "Lucía te invitó a un duelo rankeado.",
            "Resultado por confirmar" to "Diego registró el marcador. Revísalo y confirma el resultado.",
            "Reto aceptado" to "Valeria aceptó tu reto.",
            "Marcador en disputa" to "Tu rival propuso otro marcador. Revisa los sets.",
            "Duelo finalizado" to "El resultado quedó confirmado y ya está en el historial.",
        )

        fun fingerprint(duel: Duel) = "${duel.status}|${duel.updated}|${"confirm" in duel.actions}"

        fun incoming(duel: Duel, old: String?): DuelNotice? {
            val rival = duel.rival?.name ?: "Tu rival"
            val (title, detail) = when (duel.status) {
                "pending" -> if (old == null && duel.received && "accept" in duel.actions)
                    "Nuevo reto" to "$rival te invitó a un duelo." else return null
                "accepted" -> if (old?.startsWith("pending|") == true && !duel.received)
                    "Reto aceptado" to "$rival aceptó tu reto." else return null
                "reported", "disputed" -> if ("confirm" in duel.actions)
                    (if (duel.status == "disputed") "Marcador en disputa" else "Resultado por confirmar") to
                        "$rival envió un marcador. Revísalo en Mis retos." else return null
                "completed" -> if (old != null && !old.startsWith("completed|"))
                    "Duelo finalizado" to "El resultado con $rival quedó confirmado." else return null
                "rejected" -> if (old != null && !duel.received)
                    "Reto rechazado" to "$rival rechazó el reto." else return null
                "cancelled" -> if (old != null && duel.received)
                    "Reto cancelado" to "$rival canceló el reto." else return null
                else -> return null
            }
            return DuelNotice("duel-${duel.id}-${fingerprint(duel)}", title, detail, duel.id)
        }
    }
}

internal object DeviceNotices {
    const val EXTRA_NOTICE = "tennis_duels_notice"
    private const val CHANNEL = "duel_updates"

    fun enabled(context: Context): Boolean {
        val manager = context.getSystemService(NotificationManager::class.java)
        return manager.areNotificationsEnabled() &&
            (Build.VERSION.SDK_INT < 33 ||
                context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) &&
            manager.getNotificationChannel(CHANNEL)?.importance != NotificationManager.IMPORTANCE_NONE
    }

    fun post(context: Context, notice: DuelNotice) {
        val app = context.applicationContext
        val delay = if (notice.duelId == null) 3000L else 0L
        Handler(Looper.getMainLooper()).postDelayed({
            if (!enabled(app)) return@postDelayed
            val manager = app.getSystemService(NotificationManager::class.java)
            val channel = NotificationChannel(CHANNEL, "Retos y resultados", NotificationManager.IMPORTANCE_HIGH)
            manager.createNotificationChannel(channel)
            val intent = Intent(app, MainActivity::class.java)
                .setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                .putExtra(EXTRA_NOTICE, notice.id)
            val open = PendingIntent.getActivity(app, notice.id.hashCode(), intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            val message = Notification.Builder(app, CHANNEL)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(notice.title).setContentText(notice.message)
                .setStyle(Notification.BigTextStyle().bigText(notice.message))
                .setContentIntent(open).setAutoCancel(true).build()
            try {
                manager.notify(notice.id.hashCode(), message)
            } catch (_: SecurityException) {
                // Permission may have been revoked while the demo was waiting.
            }
        }, delay)
    }
}
