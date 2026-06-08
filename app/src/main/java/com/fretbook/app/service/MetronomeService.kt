package com.fretbook.app.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.fretbook.app.R
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow

class MetronomeService : Service() {

    companion object {
        const val CHANNEL_ID = "metronome_channel"
        const val NOTIF_ID = 1001
        const val EXTRA_BPM = "extra_bpm"
        const val ACTION_START = "action_start"
        const val ACTION_STOP = "action_stop"

        // состояние, на которое подпишется UI
        val isRunning = MutableStateFlow(false)
        val currentBpm = MutableStateFlow(120)
        // тик-счётчик: каждый удар инкрементируется — UI ловит для анимации
        val beat = MutableStateFlow(0)

        fun start(context: Context, bpm: Int) {
            val i = Intent(context, MetronomeService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_BPM, bpm)
            }
            context.startForegroundService(i)
        }

        fun stop(context: Context) {
            val i = Intent(context, MetronomeService::class.java).apply { action = ACTION_STOP }
            context.startService(i)
        }

        const val ACTION_PRELOAD = "action_preload"

        fun preload(context: Context) {
            val i = Intent(context, MetronomeService::class.java).apply {
                action = ACTION_PRELOAD
            }
            context.startService(i)
        }
    }

    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private var tickJob: Job? = null

    private var soundPool: SoundPool? = null

    private var lastStreamId: Int? = null
    private var clickSoundId: Int = 0
    private var soundLoaded = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_PRELOAD -> initSoundPool()
            ACTION_START -> {
                val bpm = intent.getIntExtra(EXTRA_BPM, 120).coerceIn(40, 300)
                startMetronome(bpm)
            }
            ACTION_STOP -> stopSelfClean()
        }
        return START_NOT_STICKY
    }

    private fun startMetronome(bpm: Int) {
        currentBpm.value = bpm
        isRunning.value = true

        createChannel()
        startForeground(NOTIF_ID, buildNotification(bpm))

        initSoundPool()
        val intervalMs = (60_000L / bpm)

        tickJob?.cancel()
        tickJob = scope.launch {
            // ждём, пока звук точно загрузится (фикс "пропадает")
            var waited = 0
            while (!soundLoaded && waited < 1000) {
                delay(20); waited += 20
            }
            while (isActive) {
                if (soundLoaded) {
                    lastStreamId?.let { soundPool?.stop(it) }
                    lastStreamId = soundPool?.play(clickSoundId, 0.9f, 0.9f, 1, 0, 1f)
                }
                delay(intervalMs)
                beat.value = beat.value + 1
            }
        }
    }

    private fun initSoundPool() {
        if (soundPool != null) return
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        soundPool = SoundPool.Builder()
            .setMaxStreams(4)
            .setAudioAttributes(attrs)
            .build()
            .apply {
                setOnLoadCompleteListener { _, _, status ->
                    soundLoaded = (status == 0)
                }
                clickSoundId = load(this@MetronomeService, R.raw.tick, 1)
            }
    }

    private fun stopSelfClean() {
        isRunning.value = false
        tickJob?.cancel()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun createChannel() {
        val mgr = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID, "Метроном", NotificationManager.IMPORTANCE_LOW
            )
            mgr.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(bpm: Int): Notification {
        // кнопка Stop через BroadcastReceiver
        val stopIntent = Intent(this, MetronomeActionReceiver::class.java).apply {
            action = ACTION_STOP
        }
        val stopPending = PendingIntent.getBroadcast(
            this, 0, stopIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Метроном")
            .setContentText("Идёт практика · $bpm BPM")
            .setSmallIcon(android.R.drawable.ic_media_play)
            .addAction(android.R.drawable.ic_media_pause, "Стоп", stopPending)
            .setOngoing(true)
            .build()
    }

    override fun onDestroy() {
        super.onDestroy()
        scope.cancel()
        soundPool?.release()
        soundPool = null
        isRunning.value = false
    }
}