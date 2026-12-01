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
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.timbo.note.domain.model.ContentBlock
import com.timbo.note.ui.theme.*
import kotlinx.coroutines.delay
import java.io.File
import java.util.Locale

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
    var recordingSeconds by remember { mutableIntStateOf(0) }
    var playbackProgress by remember { mutableFloatStateOf(0f) }
    var durationText by remember { mutableStateOf("0:00") }
    var showRationaleDialog by remember { mutableStateOf(false) }

    val mediaPlayer = remember { android.media.MediaPlayer() }
    var mediaRecorder: android.media.MediaRecorder? by remember { mutableStateOf(null) }
    var isPrepared by remember { mutableStateOf(false) }
    var recordingFile: File? by remember { mutableStateOf(null) }

    LaunchedEffect(isRecording) {
        if (isRecording) {
            recordingSeconds = 0
            while (isRecording) {
                delay(1000)
                recordingSeconds += 1
            }
        }
    }

    LaunchedEffect(isPlaying, isPrepared) {
        if (isPlaying && isPrepared) {
            try {
                mediaPlayer.start()
                while (isPlaying) {
                    val total = mediaPlayer.duration.coerceAtLeast(1)
                    playbackProgress = (mediaPlayer.currentPosition.toFloat() / total).coerceIn(0f, 1f)
                    delay(100)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                isPlaying = false
            }
        } else {
            try {
                if (mediaPlayer.isPlaying) mediaPlayer.pause()
            } catch (_: Exception) {
            }
        }
    }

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
        if (isGranted) startRecordingInternal()
    }

    val openAppSettingsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { }

    DisposableEffect(block.content) {
        if (block.content.isNotBlank()) {
            try {
                mediaPlayer.reset()
                mediaPlayer.setDataSource(block.content)
                mediaPlayer.prepare()
                isPrepared = true
                playbackProgress = 0f
                val minutes = (mediaPlayer.duration / 1000) / 60
                val seconds = (mediaPlayer.duration / 1000) % 60
                durationText = String.format(Locale.getDefault(), "%d:%02d", minutes, seconds)
                mediaPlayer.setOnCompletionListener {
                    isPlaying = false
                    playbackProgress = 0f
                }
            } catch (e: Exception) {
                e.printStackTrace()
                isPrepared = false
            }
        } else {
            isPrepared = false
        }
        onDispose {
            try {
                mediaPlayer.release()
            } catch (_: Exception) {
            }
            try {
                mediaRecorder?.release()
            } catch (_: Exception) {
            }
        }
    }

    fun checkPermissionAndRecord() {
        when {
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED -> startRecordingInternal()
            activity != null && ActivityCompat.shouldShowRequestPermissionRationale(
                activity, Manifest.permission.RECORD_AUDIO
            ) -> showRationaleDialog = true
            else -> permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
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
        recordingFile?.absolutePath?.let { onVoiceRecorded(it) }
    }

    val shape = RoundedCornerShape(14.dp)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clip(shape)
            .background(PaperSurface)
            .border(1.dp, if (isRecording) AlarmRed.copy(alpha = 0.55f) else PaperBorder, shape)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (block.content.isBlank() || isRecording) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(if (isRecording) AlarmRed else InkAccent)
                    .clickable {
                        if (isRecording) stopRecording() else checkPermissionAndRecord()
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isRecording) Icons.Rounded.Stop else Icons.Rounded.Mic,
                    contentDescription = if (isRecording) "Stop recording" else "Start recording",
                    tint = PaperSurface,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = if (isRecording) {
                    val m = recordingSeconds / 60
                    val s = recordingSeconds % 60
                    String.format(Locale.getDefault(), "Recording · %d:%02d", m, s)
                } else {
                    "Tap microphone to record a voice memo"
                },
                style = TimboBody.copy(
                    fontSize = 14.sp,
                    color = if (isRecording) AlarmRed else InkMuted
                ),
                modifier = Modifier.weight(1f)
            )
        } else {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(if (isPrepared) InkAccent else InkMuted)
                    .clickable(enabled = isPrepared) { isPlaying = !isPlaying },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                    contentDescription = if (isPlaying) "Stop playback" else "Play voice note",
                    tint = PaperSurface,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                LinearProgressIndicator(
                    progress = { playbackProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = if (isPlaying) AlarmRed else InkAccent,
                    trackColor = PaperSurfaceMuted
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (isPlaying) "Playing voice memo" else "Voice memo · $durationText",
                    style = TimboMono.copy(fontSize = 11.sp, color = InkMuted)
                )
            }

            IconButton(
                onClick = {
                    if (isPlaying) isPlaying = false
                    onVoiceRecorded("")
                },
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Re-record",
                    tint = InkMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }

    if (showRationaleDialog) {
        AlertDialog(
            onDismissRequest = { showRationaleDialog = false },
            title = { Text("Microphone Permission Required", style = TimboTitle) },
            text = { Text("This app needs microphone access to record voice notes.", style = TimboBody) },
            confirmButton = {
                TextButton(onClick = {
                    showRationaleDialog = false
                    permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                }) { Text("Grant", color = InkAccent) }
            },
            dismissButton = {
                TextButton(onClick = {
                    showRationaleDialog = false
                    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                        data = Uri.fromParts("package", context.packageName, null)
                    }
                    openAppSettingsLauncher.launch(intent)
                }) { Text("Settings", color = InkPrimary) }
            },
            containerColor = PaperSurface
        )
    }
}
