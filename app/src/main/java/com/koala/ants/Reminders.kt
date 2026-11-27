package com.koala.ants

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import java.util.Calendar
import java.util.concurrent.TimeUnit

/** Vérifie une fois par jour (vers 18 h) les soins à faire et envoie une notification. */
class CareWorker(ctx: Context, params: WorkerParameters) : Worker(ctx, params) {
    override fun doWork(): Result {
        Reminders.notifyDue(applicationContext)
        return Result.success()
    }
}

object Reminders {
    private const val CHANNEL = "soins"
    private const val WORK = "soins-quotidiens"
    const val HOUR = 18

    fun schedule(ctx: Context) {
        val now = Calendar.getInstance()
        val next = (now.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, HOUR); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            if (!after(now)) add(Calendar.DAY_OF_MONTH, 1)
        }
        val req = PeriodicWorkRequestBuilder<CareWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(next.timeInMillis - now.timeInMillis, TimeUnit.MILLISECONDS)
            .build()
        WorkManager.getInstance(ctx).enqueueUniquePeriodicWork(WORK, ExistingPeriodicWorkPolicy.UPDATE, req)
    }

    fun canNotify(ctx: Context) = Build.VERSION.SDK_INT < 33 ||
        ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    private fun channel(ctx: Context) {
        val nm = ctx.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel(CHANNEL, "Soins des colonies", NotificationManager.IMPORTANCE_DEFAULT).apply {
            description = "Nourrissage, eau et hivernage"
        })
    }

    /** Une notification par colonie qui a quelque chose à faire aujourd'hui. Renvoie le nombre envoyé. */
    fun notifyDue(ctx: Context, now: Long = System.currentTimeMillis()): Int {
        if (!canNotify(ctx)) return 0
        channel(ctx)
        val store = Store(ctx)
        var n = 0
        store.db.colonies.forEach { c ->
            val todo = Care.todo(c, now)
            if (todo.isEmpty()) return@forEach
            val open = PendingIntent.getActivity(
                ctx, c.id.hashCode(),
                Intent(ctx, MainActivity::class.java).putExtra("colony", c.id).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            val text = todo.joinToString(", ").replaceFirstChar { it.uppercase() }
            val notif = NotificationCompat.Builder(ctx, CHANNEL)
                .setSmallIcon(R.drawable.ic_notif)
                .setContentTitle(c.name)
                .setContentText(text)
                .setContentIntent(open)
                .setAutoCancel(true)
                .build()
            try {
                NotificationManagerCompat.from(ctx).notify(c.id.hashCode(), notif)
                n++
            } catch (_: SecurityException) {
            }
        }
        return n
    }
}
