package com.timbo.note.ui.timbo.components

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.timbo.note.domain.model.AlarmRepeat
import com.timbo.note.ui.theme.AlarmRed
import com.timbo.note.ui.theme.InkAccent
import com.timbo.note.ui.theme.InkPrimary
import com.timbo.note.ui.theme.PaperSurface
import com.timbo.note.ui.theme.TimboBody
import com.timbo.note.ui.theme.TimboHeading
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmBottomSheet(
    hasExistingAlarm: Boolean,
    onDismiss: () -> Unit,
    onSaveAlarm: (Long, AlarmRepeat) -> Unit,
    onRemoveAlarm: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current

    var repeatOption by remember { mutableStateOf(AlarmRepeat.NONE) }

    // Default to tomorrow
    val initialCal = remember { Calendar.getInstance() }
    initialCal.add(Calendar.DAY_OF_YEAR, 1)

    var selectedDate by remember { mutableStateOf(initialCal.clone() as Calendar) }
    val timePickerState = androidx.compose.material3.rememberTimePickerState(
        initialHour = initialCal.get(Calendar.HOUR_OF_DAY),
        initialMinute = initialCal.get(Calendar.MINUTE),
        is24Hour = false
    )

    var showNotificationRationale by remember { mutableStateOf(false) }
    var showExactAlarmRationale by remember { mutableStateOf(false) }

    val postNotificationsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { }

    val openAppSettingsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { }

    // Date picker dialog
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = androidx.compose.material3.rememberDatePickerState(
        initialSelectedDateMillis = selectedDate.timeInMillis
    )

    fun checkAndRequestPermissions(): Boolean {
        val canScheduleExactAlarms = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager = context.getSystemService(android.content.Context.ALARM_SERVICE) as android.app.AlarmManager
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }

        if (!canScheduleExactAlarms) {
            showExactAlarmRationale = true
            return false
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val permission = androidx.core.content.ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            )
            if (permission != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                if (androidx.core.app.ActivityCompat.shouldShowRequestPermissionRationale(
                        context as? android.app.Activity ?: return false,
                        Manifest.permission.POST_NOTIFICATIONS
                    )) {
                    showNotificationRationale = true
                } else {
                    postNotificationsLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
                return false
            }
        }

        return true
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = PaperSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Set Reminder",
                style = TimboHeading.copy(fontSize = 20.sp, color = InkPrimary)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Date selection
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(InkAccent.copy(alpha = 0.1f))
                    .clickable { showDatePicker = true }
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Date: ${android.text.format.DateFormat.getMediumDateFormat(context).format(selectedDate.time)}",
                        style = TimboBody
                    )
                    Text(
                        text = "Change",
                        style = TimboBody.copy(
                            color = InkAccent,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Time input
            androidx.compose.material3.TimeInput(
                state = timePickerState
            )

            Spacer(modifier = Modifier.height(24.dp))

            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.Start) {
                Text(
                    text = "Repeat:",
                    style = TimboBody.copy(fontSize = 16.sp, color = InkPrimary)
                )

                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { repeatOption = AlarmRepeat.NONE }) {
                    RadioButton(selected = repeatOption == AlarmRepeat.NONE, onClick = { repeatOption = AlarmRepeat.NONE })
                    Text("None", style = TimboBody)
                }
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { repeatOption = AlarmRepeat.DAILY }) {
                    RadioButton(selected = repeatOption == AlarmRepeat.DAILY, onClick = { repeatOption = AlarmRepeat.DAILY })
                    Text("Daily", style = TimboBody)
                }
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { repeatOption = AlarmRepeat.WEEKLY }) {
                    RadioButton(selected = repeatOption == AlarmRepeat.WEEKLY, onClick = { repeatOption = AlarmRepeat.WEEKLY })
                    Text("Weekly", style = TimboBody)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    if (!checkAndRequestPermissions()) return@Button

                    val targetCal = selectedDate.clone() as Calendar
                    targetCal.set(Calendar.HOUR_OF_DAY, timePickerState.hour)
                    targetCal.set(Calendar.MINUTE, timePickerState.minute)
                    targetCal.set(Calendar.SECOND, 0)

                    onSaveAlarm(targetCal.timeInMillis, repeatOption)
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = InkAccent)
            ) {
                Text("Set Alarm")
            }

            if (hasExistingAlarm) {
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { onRemoveAlarm() },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = AlarmRed)
                ) {
                    Text("Remove Alarm")
                }
            }
        }
    }

    // Date picker dialog
    if (showDatePicker) {
        androidx.compose.material3.DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        selectedDate = Calendar.getInstance().apply { timeInMillis = millis }
                    }
                    showDatePicker = false
                }) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            androidx.compose.material3.DatePicker(state = datePickerState)
        }
    }

    // Notification permission rationale
    if (showNotificationRationale) {
        AlertDialog(
            onDismissRequest = { showNotificationRationale = false },
            title = { Text("Notification Permission Required", style = TimboHeading) },
            text = { Text("Notification access is needed to show reminders.", style = TimboBody) },
            confirmButton = {
                TextButton(onClick = {
                    showNotificationRationale = false
                    postNotificationsLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }) {
                    Text("Grant", color = InkAccent)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showNotificationRationale = false
                    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                        data = Uri.fromParts("package", context.packageName, null)
                    }
                    openAppSettingsLauncher.launch(intent)
                }) {
                    Text("Settings", color = InkPrimary)
                }
            },
            containerColor = PaperSurface
        )
    }

    // Exact alarm permission rationale
    if (showExactAlarmRationale) {
        AlertDialog(
            onDismissRequest = { showExactAlarmRationale = false },
            title = { Text("Exact Alarm Permission Required", style = TimboHeading) },
            text = { Text("Exact alarm access is needed to set accurate reminders.", style = TimboBody) },
            confirmButton = {
                TextButton(onClick = {
                    showExactAlarmRationale = false
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                            data = Uri.fromParts("package", context.packageName, null)
                        }
                        openAppSettingsLauncher.launch(intent)
                    }
                }) {
                    Text("Open Settings", color = InkAccent)
                }
            },
            dismissButton = {
                TextButton(onClick = { showExactAlarmRationale = false }) {
                    Text("Cancel", color = InkPrimary)
                }
            },
            containerColor = PaperSurface
        )
    }
}
