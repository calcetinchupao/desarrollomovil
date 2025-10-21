package cl.gallardo.luminapro.notify

import android.content.Context
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

fun scheduleReminder(ctx: Context, delayMinutes: Long = 60) {
    val req = OneTimeWorkRequestBuilder<ReminderWorker>()
        .setInitialDelay(delayMinutes, TimeUnit.MINUTES)
        .build()
    WorkManager.getInstance(ctx).enqueue(req)
}