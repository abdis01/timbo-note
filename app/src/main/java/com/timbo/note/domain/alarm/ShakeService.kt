package com.timbo.note.domain.alarm

import android.app.ActivityManager
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log
import androidx.core.app.NotificationCompat
import com.timbo.note.MainActivity
import com.timbo.note.TimboApplication
import com.timbo.note.domain.model.BlockType
import com.timbo.note.domain.model.ContentBlock
import com.timbo.note.domain.model.Timbo
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.util.UUID

class ShakeService : Service() {

    private var shakeDetector: ShakeDetector? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private fun isAppInForeground(): Boolean {
        val activityManager = getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager ?: return false
        val appProcesses = activityManager.runningAppProcesses ?: return false
        return appProcesses.any {
            it.importance == ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND &&
            it.processName == packageName
        }
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()

        val contentIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Timbo is listening")
            .setContentText("Shake to capture a quick Timbo")
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(contentIntent)
            .build()

        startForeground(NOTIFICATION_ID, notification)

        shakeDetector = ShakeDetector(this) {
            if (isAppInForeground()) return@ShakeDetector

            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                vibratorManager.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK))
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(50)
            }

            scope.launch {
                try {
                    val app = applicationContext as TimboApplication
                    val userId = com.timbo.note.domain.LocalUser.ID

                    val folder = app.folderManager.getOrCreateTodayFolder(userId)
                    val timboId = UUID.randomUUID().toString()

                    val newTimbo = Timbo(
                        id = timboId,
                        folderId = folder.id,
                        userId = userId,
                        title = "Quick Timbo",
                        createdAt = System.currentTimeMillis(),
                        updatedAt = System.currentTimeMillis()
                    )
                    app.timboRepository.createTimbo(newTimbo)

                    val blockId = UUID.randomUUID().toString()
                    val newBlock = ContentBlock(
                        id = blockId,
                        timboId = timboId,
                        type = BlockType.TEXT,
                        content = "",
                        position = 0
                    )
                    app.contentBlockRepository.addBlock(newBlock)

                    val activityIntent = Intent(this@ShakeService, MainActivity::class.java).apply {
                        putExtra("openTimboId", timboId)
                        putExtra("wakeAndUnlock", true)
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                    }
                    startActivity(activityIntent)
                } catch (e: Exception) {
                    Log.e("ShakeService", "Failed to create shake Timbo", e)
                }
            }
        }
        shakeDetector?.start()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        val restartIntent = Intent(this, ShakeService::class.java)
        val pendingIntent = PendingIntent.getService(
            this, 0, restartIntent,
            PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_IMMUTABLE
        )
        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.set(AlarmManager.RTC, System.currentTimeMillis() + 1000, pendingIntent)
        super.onTaskRemoved(rootIntent)
    }

    override fun onDestroy() {
        super.onDestroy()
        shakeDetector?.stop()
        scope.cancel()
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Shake to Capture",
                NotificationManager.IMPORTANCE_LOW
            )
            channel.description = "Persistent notification indicating the app is listening for shakes"
            channel.setSound(null, null)
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    companion object {
        private const val CHANNEL_ID = "timbo_shake"
        private const val NOTIFICATION_ID = 2
    }
}
