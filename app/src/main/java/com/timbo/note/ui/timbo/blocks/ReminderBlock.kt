package com.timbo.note.ui.timbo.blocks

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.timbo.note.domain.model.ContentBlock
import com.timbo.note.ui.theme.AlarmRed
import com.timbo.note.ui.theme.InkMuted
import com.timbo.note.ui.theme.InkPrimary
import com.timbo.note.ui.theme.PaperSurface
import com.timbo.note.ui.theme.TimboBody
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import org.json.JSONObject

@Composable
fun ReminderBlock(
    block: ContentBlock,
    onReminderSet: (Long, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val json = try {
        JSONObject(block.content)
    } catch (_: Exception) {
        null
    }
    val timeMillis = json?.optLong("timestamp", 0L) ?: run {
        val parts = block.content.split(":", limit = 2)
        parts.getOrNull(0)?.toLongOrNull() ?: 0L
    }
    val label = json?.optString("label", "Reminder") ?: run {
        val parts = block.content.split(":", limit = 2)
        parts.getOrNull(1) ?: "Reminder"
    }

    val timeString = if (timeMillis > 0L) {
        SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(Date(timeMillis))
    } else {
        "Tap to set time"
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(PaperSurface)
                .clickable {
                    val calendar = Calendar.getInstance()
                    if (timeMillis > 0) {
                        calendar.timeInMillis = timeMillis
                    }

                    DatePickerDialog(
                        context,
                        { _, year, month, dayOfMonth ->
                            TimePickerDialog(
                                context,
                                { _, hourOfDay, minute ->
                                    val selected = Calendar.getInstance()
                                    selected.set(year, month, dayOfMonth, hourOfDay, minute)
                                    onReminderSet(selected.timeInMillis, label)
                                },
                                calendar.get(Calendar.HOUR_OF_DAY),
                                calendar.get(Calendar.MINUTE),
                                false
                            ).show()
                        },
                        calendar.get(Calendar.YEAR),
                        calendar.get(Calendar.MONTH),
                        calendar.get(Calendar.DAY_OF_MONTH)
                    ).show()
                }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Alarm,
                contentDescription = null,
                tint = AlarmRed,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = timeString,
                style = TimboBody.copy(color = if (timeMillis > 0) InkPrimary else InkMuted, fontWeight = FontWeight.Medium)
            )
        }
    }
}
