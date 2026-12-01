package com.timbo.note.ui.timbo.blocks

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.timbo.note.domain.model.ContentBlock
import com.timbo.note.ui.theme.*
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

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
    val initialLabel = json?.optString("label", "Reminder") ?: run {
        val parts = block.content.split(":", limit = 2)
        parts.getOrNull(1) ?: "Reminder"
    }

    var labelText by remember(block.id, initialLabel) { mutableStateOf(initialLabel) }

    val timeString = if (timeMillis > 0L) {
        SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(Date(timeMillis))
    } else {
        "Pick date & time"
    }

    val isPastDue = timeMillis > 0L && timeMillis < System.currentTimeMillis()
    val shape = RoundedCornerShape(14.dp)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clip(shape)
            .background(PaperSurface)
            .border(1.dp, if (isPastDue) AlarmRed.copy(alpha = 0.45f) else PaperBorder, shape)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(if (timeMillis > 0L) AlarmRed.copy(alpha = 0.12f) else PaperSurfaceMuted),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Alarm,
                contentDescription = null,
                tint = if (timeMillis > 0L) AlarmRed else InkMuted,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            BasicTextField(
                value = labelText,
                onValueChange = { updated ->
                    labelText = updated
                    if (timeMillis > 0L) {
                        onReminderSet(timeMillis, updated)
                    }
                },
                textStyle = TimboBody.copy(fontWeight = FontWeight.Medium, color = InkPrimary),
                cursorBrush = SolidColor(InkAccent),
                singleLine = true,
                decorationBox = { innerTextField ->
                    if (labelText.isEmpty()) {
                        Text("Reminder title", style = TimboBody.copy(color = InkMuted.copy(alpha = 0.6f)))
                    }
                    innerTextField()
                }
            )
            Spacer(Modifier.height(2.dp))
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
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
                                        selected.set(year, month, dayOfMonth, hourOfDay, minute, 0)
                                        onReminderSet(selected.timeInMillis, labelText.ifBlank { "Reminder" })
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
                    .padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = if (timeMillis > 0L) InkAccent else InkMuted,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = if (isPastDue) "$timeString (Due)" else timeString,
                    style = TimboCaption.copy(
                        fontSize = 12.sp,
                        color = if (isPastDue) AlarmRed else if (timeMillis > 0L) InkAccent else InkMuted,
                        fontWeight = FontWeight.Medium
                    )
                )
            }
        }
    }
}
