package com.timbo.note.ui.timbo.blocks

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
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
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.timbo.note.domain.model.ContentBlock
import com.timbo.note.ui.theme.AlarmRed
import com.timbo.note.ui.theme.InkAccent
import com.timbo.note.ui.theme.InkMuted
import com.timbo.note.ui.theme.InkPrimary
import com.timbo.note.ui.theme.PaperSurface
import com.timbo.note.ui.theme.TimboBody
import com.timbo.note.ui.theme.sketchBorder
import java.io.File

@Composable
fun VoiceBlock(
    block: ContentBlock,
    onVoiceRecorded: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = context as? Activity
    var isRecording by remember { mutableStateOf(false) }
    var isPlaying by remember { mutableStateOf(false) }
    var durationText by remember { mutableStateOf("0:00") }
    var showRationaleDialog by remember { mutableStateOf(false) }

    val mediaPlayer = remember { android.media.MediaPlayer() }
    var mediaRecorder: android.media.MediaRecorder? by remember { mutableStateOf(null) }
    var isPrepared by remember { mutableStateOf(false) }
    var recordingFile: File? by remember { mutableStateOf(null) }

    fun startRecordingInternal() {
        val outputDir = File(context.filesDir, "voice_notes")
        if (!outputDir.exists()) outputDir.mkdirs()
        val outputFile = File(outputDir, "voice_note_${System.currentTimeMillis()}.3gp")
        recordingFile = outputFile

        mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            android.media.MediaRecorder(context)
        } else {
            @Suppress("DEPRECATION")
            android.media.MediaRecorder()
        }.apply {
            setAudioSource(android.media.MediaRecorder.AudioSource.MIC)
            setOutputFormat(android.media.MediaRecorder.OutputFormat.THREE_GPP)
            setAudioEncoder(android.media.MediaRecorder.AudioEncoder.AMR_NB)
            setOutputFile(outputFile.absolutePath)

            try {
                prepare()
                start()
                isRecording = true
            } catch (e: Exception) {
                Log.e("VoiceBlock", "Recording failed", e)
                release()
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            startRecordingInternal()
        }
    }

    val openAppSettingsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { }

    // Handle media player state for playback
    DisposableEffect(block.content) {
        if (block.content.isNotBlank()) {
            try {
                mediaPlayer.reset()
                mediaPlayer.setDataSource(block.content)
                mediaPlayer.prepare()
                isPrepared = true
                val minutes = (mediaPlayer.duration / 1000) / 60
                val seconds = (mediaPlayer.duration / 1000) % 60
                durationText = String.format("%d:%02d", minutes, seconds)
                mediaPlayer.setOnCompletionListener {
                    isPlaying = false
                }
            } catch (e: Exception) {
                e.printStackTrace()
                isPrepared = false
            }
        } else {
            isPrepared = false
        }
        onDispose {
            mediaPlayer.release()
            mediaRecorder?.release()
        }
    }

    // Playback control
    LaunchedEffect(isPlaying) {
        if (isPlaying && isPrepared) {
            try {
                mediaPlayer.start()
            } catch (e: Exception) {
                e.printStackTrace()
                isPlaying = false
            }
        } else {
            try {
                if (mediaPlayer.isPlaying) mediaPlayer.pause()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun checkPermissionAndRecord() {
        when {
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED -> {
                startRecordingInternal()
            }
            activity != null && ActivityCompat.shouldShowRequestPermissionRationale(
                activity, Manifest.permission.RECORD_AUDIO
            ) -> {
                showRationaleDialog = true
            }
            else -> {
                permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }

    fun stopRecording() {
        mediaRecorder?.apply {
            try {
                stop()
            } catch (e: Exception) {
                Log.e("VoiceBlock", "Stop recording failed", e)
            }
            release()
        }
        mediaRecorder = null
        isRecording = false

        recordingFile?.absolutePath?.let {
            onVoiceRecorded(it)
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .sketchBorder(InkAccent.copy(alpha = 0.5f), 1f)
                .clip(RoundedCornerShape(24.dp))
                .background(PaperSurface)
                .padding(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (block.content.isBlank()) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(if (isRecording) AlarmRed else InkAccent)
                            .clickable {
                                if (isRecording) {
                                    stopRecording()
                                } else {
                                    checkPermissionAndRecord()
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isRecording) Icons.Default.Stop else Icons.Default.Mic,
                            contentDescription = if (isRecording) "Stop recording" else "Start recording",
                            tint = PaperSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.size(12.dp))
                    Text(
                        text = if (isRecording) "Recording..." else "Tap to record",
                        style = TimboBody.copy(color = if (isRecording) AlarmRed else InkMuted)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(if (isPrepared) InkAccent else InkMuted)
                            .clickable(enabled = isPrepared) { isPlaying = !isPlaying },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Stop else Icons.Default.PlayArrow,
                            contentDescription = "Play/Stop",
                            tint = PaperSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.size(12.dp))

                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(15) { index ->
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 2.dp)
                                    .size(width = 3.dp, height = (10 + (index % 4) * 5).dp)
                                    .background(if (isPlaying) AlarmRed else InkMuted, RoundedCornerShape(1.dp))
                            )
                        }
                    }

                    Text(
                        text = durationText,
                        style = TimboBody.copy(fontSize = 12.sp, color = InkMuted),
                        modifier = Modifier.padding(start = 8.dp, end = 8.dp)
                    )
                }
            }
        }
    }

    if (showRationaleDialog) {
        AlertDialog(
            onDismissRequest = { showRationaleDialog = false },
            title = { Text("Microphone Permission Required", style = TimboBody.copy(color = InkPrimary, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)) },
            text = { Text("This app needs microphone access to record voice notes.", style = TimboBody) },
            confirmButton = {
                TextButton(onClick = {
                    showRationaleDialog = false
                    permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                }) {
                    Text("Grant", color = InkAccent)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showRationaleDialog = false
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
}
