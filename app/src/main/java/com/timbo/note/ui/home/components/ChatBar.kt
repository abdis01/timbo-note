package com.timbo.note.ui.home.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.timbo.note.R
import com.timbo.note.ui.theme.InkAccent
import com.timbo.note.ui.theme.InkAccentSoft
import com.timbo.note.ui.theme.InkMuted
import com.timbo.note.ui.theme.PaperBorder
import com.timbo.note.ui.theme.PaperSurface
import com.timbo.note.ui.theme.TimboBody

import com.timbo.note.ui.theme.TimboHeading
import com.timbo.note.ui.theme.bounceClick

@Composable
fun ChatBar(
    onChatClicked: () -> Unit,
    lastMessagePreview: String? = null,
    modifier: Modifier = Modifier
) {
    androidx.compose.foundation.layout.Column(
        modifier = modifier
            .fillMaxWidth()
            .drawBehind {
                drawLine(
                    color = PaperBorder,
                    start = Offset(0f, 0f),
                    end = Offset(size.width, 0f),
                    strokeWidth = 2f
                )
            }
            .background(PaperSurface)
            .bounceClick { onChatClicked() }
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .animateContentSize()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .background(InkMuted.copy(alpha = 0.1f), RoundedCornerShape(20.dp))
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Timbo mascot
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(InkAccentSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_timbo_ai),
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Ask Timbo anything...",
                    style = TimboBody.copy(fontSize = 14.sp, color = InkMuted)
                )
            }
            
            // Mic icon
            Icon(
                imageVector = Icons.Default.Mic,
                contentDescription = "Voice Input",
                tint = com.timbo.note.ui.theme.InkPrimary,
                modifier = Modifier.size(20.dp)
            )
        }
        
        if (lastMessagePreview != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Replying: ", style = TimboHeading.copy(fontSize = 12.sp, color = com.timbo.note.ui.theme.InkPrimary))
                Text(
                    text = lastMessagePreview,
                    style = TimboBody.copy(fontSize = 12.sp, color = InkMuted),
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
            }
        }
    }
}
