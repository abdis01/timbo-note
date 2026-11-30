package com.timbo.note.domain.alarm

import android.app.AlarmManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.timbo.note.domain.model.AlarmRepeat

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val timboId = intent.getStringExtra("timboId") ?: return
        val title = intent.getStringExtra("title") ?: "Reminder"
        val repeatName = intent.getStringExtra("repeat") ?: AlarmRepeat.NONE.name
        val repeat = try { AlarmRepeat.valueOf(repeatName) } catch (_: Exception) { AlarmRepeat.NONE }

        NotificationHelper.showNotification(context, timboId, title)

        if (repeat != AlarmRepeat.NONE) {
            val intervalMillis = when (repeat) {
                AlarmRepeat.DAILY -> AlarmManager.INTERVAL_DAY
                AlarmRepeat.WEEKLY -> AlarmManager.INTERVAL_DAY * 7
                else -> return
            }
            // Anchor to the original trigger so repeating alarms do not drift
            // when Android delivers the broadcast slightly late.
            val previousTrigger = intent.getLongExtra("triggerAt", System.currentTimeMillis())
            val now = System.currentTimeMillis()
            var nextTrigger = previousTrigger + intervalMillis
            while (nextTrigger <= now) nextTrigger += intervalMillis
            val scheduler = AlarmScheduler(context)
            scheduler.scheduleAlarm(timboId, title, nextTrigger, repeat)
        }
    }
}
