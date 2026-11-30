package com.timbo.note.receiver

import android.app.AlarmManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import com.timbo.note.TimboApplication
import com.timbo.note.domain.model.AlarmRepeat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val result = goAsync()
            val app = context.applicationContext as TimboApplication
            val timboRepo = app.timboRepository
            val alarmScheduler = app.alarmScheduler

            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val userId = com.timbo.note.domain.LocalUser.ID
                    val allTimbos = timboRepo.searchTimbos(userId, "").firstOrNull() ?: emptyList()
                    val now = System.currentTimeMillis()
                    for (timbo in allTimbos) {
                        val alarmInfo = timbo.alarm ?: continue

                        var triggerAt = alarmInfo.time
                        if (triggerAt <= now) {
                            when (alarmInfo.repeat) {
                                AlarmRepeat.NONE -> continue
                                AlarmRepeat.DAILY -> {
                                    while (triggerAt <= now) {
                                        triggerAt += AlarmManager.INTERVAL_DAY
                                    }
                                }
                                AlarmRepeat.WEEKLY -> {
                                    while (triggerAt <= now) {
                                        triggerAt += AlarmManager.INTERVAL_DAY * 7
                                    }
                                }
                            }
                        }

                        alarmScheduler.scheduleAlarm(
                            timboId = timbo.id,
                            title = timbo.title,
                            triggerAtMillis = triggerAt,
                            repeat = alarmInfo.repeat
                        )
                    }

                    val shakeEnabled = app.settingsRepository.shakeToCaptureEnabled.firstOrNull() ?: false
                    if (shakeEnabled) {
                        val shakeIntent = Intent(context, com.timbo.note.domain.alarm.ShakeService::class.java)
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            context.startForegroundService(shakeIntent)
                        } else {
                            context.startService(shakeIntent)
                        }
                    }
                } finally {
                    result.finish()
                }
            }
        }
    }
}
