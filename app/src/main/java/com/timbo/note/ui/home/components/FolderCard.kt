package com.timbo.note.ui.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.timbo.note.domain.model.Folder
import com.timbo.note.domain.model.Timbo
import com.timbo.note.ui.theme.AlarmRed
import com.timbo.note.ui.theme.InkAccent
import com.timbo.note.ui.theme.InkAccentSoft
import com.timbo.note.ui.theme.InkMuted
import com.timbo.note.ui.theme.InkPrimary
import com.timbo.note.ui.theme.PaperBorder
import com.timbo.note.ui.theme.PaperSurface
import com.timbo.note.ui.theme.TimboBody
import com.timbo.note.ui.theme.TimboHeading
import com.timbo.note.ui.theme.bounceClick
import com.timbo.note.ui.theme.sketchBorder

@Composable
fun FolderCard(
    folder: Folder,
    timbos: List<Timbo>,
    onClick: () -> Unit
) {
    val hasAlarm = timbos.any { it.alarm != null }
    val timboCount = timbos.size

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 6.dp)
            .bounceClick { onClick() }
            .sketchBorder(PaperBorder, 1f)
            .clip(RoundedCornerShape(16.dp))
            .background(PaperSurface)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            // Left side
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = folder.dayLabel,
                    style = TimboHeading.copy(fontSize = 18.sp, color = InkPrimary)
                )
                Text(
                    text = folder.date,
                    style = TimboBody.copy(fontSize = 12.sp, color = InkMuted)
                )
                Spacer(modifier = Modifier.padding(top = 8.dp))
                // Timbo count badge
                Box(
                    modifier = Modifier
                        .background(InkAccentSoft, RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "$timboCount Timbo${if (timboCount != 1) "s" else ""}",
                        style = TimboBody.copy(fontSize = 10.sp, color = InkAccent)
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Right side
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.End
            ) {
                if (hasAlarm) {
                    Text(
                        text = "🔔",
                        fontSize = 14.sp,
                        color = AlarmRed,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }
                
                val previewTimbos = timbos.take(2)
                if (previewTimbos.isEmpty()) {
                    Text(
                        text = "Empty folder",
                        style = TimboBody.copy(fontSize = 12.sp, color = InkMuted)
                    )
                } else {
                    previewTimbos.forEach { timbo ->
                        Text(
                            text = "- ${timbo.title}",
                            style = TimboBody.copy(fontSize = 12.sp, color = InkPrimary),
                            maxLines = 1,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }
                    if (timbos.size > 2) {
                        Text(
                            text = "...",
                            style = TimboBody.copy(fontSize = 12.sp, color = InkMuted)
                        )
                    }
                }
            }
        }
    }
}
