package com.fretbook.app.work

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.fretbook.core.domain.usecase.GetSongsUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first

@HiltWorker
class PracticeReminderWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val getSongsUseCase: GetSongsUseCase
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val songs = getSongsUseCase().first()
        val text = if (songs.isEmpty()) {
            "Добавь первый разбор и начни заниматься 🎸"
        } else {
            "Пора позаниматься 🎸 У тебя ${songs.size} разбор(ов)"
        }
        showNotification(text)
        return Result.success()
    }

    private fun showNotification(text: String) {
        val ctx = applicationContext
        val mgr = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            mgr.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_ID, "Напоминания",
                    NotificationManager.IMPORTANCE_DEFAULT
                )
            )
        }
        val notif = NotificationCompat.Builder(ctx, CHANNEL_ID)
            .setContentTitle("Fretbook")
            .setContentText(text)
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setAutoCancel(true)
            .build()
        mgr.notify(NOTIF_ID, notif)
    }

    companion object {
        const val CHANNEL_ID = "reminder_channel"
        const val NOTIF_ID = 2001
        const val WORK_NAME = "practice_reminder_work"
    }
}