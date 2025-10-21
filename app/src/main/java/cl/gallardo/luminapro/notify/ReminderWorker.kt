package cl.gallardo.luminapro.notify

import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import cl.gallardo.luminapro.R

class ReminderWorker(ctx: Context, params: WorkerParameters): CoroutineWorker(ctx, params) {
    override suspend fun doWork(): Result {
        val notif = NotificationCompat.Builder(applicationContext, "reminders")
            .setSmallIcon(R.drawable.ic_notification) // crea un vector sencillo en /res/drawable
            .setContentTitle("Sesión próxima")
            .setContentText("Tienes una sesión agendada. Revisa LUMINA PRO.")
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(applicationContext).notify(1001, notif)
        return Result.success()
    }
}