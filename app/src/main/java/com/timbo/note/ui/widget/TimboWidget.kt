package com.timbo.note.ui.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.ActionParameters
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.timbo.note.MainActivity
import com.timbo.note.domain.model.Timbo
import com.timbo.note.domain.model.ContentBlock
import android.content.Intent

class TimboWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val (timbo, blockPreview) = WidgetRepository.getWidgetTimboData(context)

        provideContent {
            GlanceTheme {
                WidgetContent(timbo, blockPreview)
            }
        }
    }

    @Composable
    private fun WidgetContent(timbo: Timbo?, blockPreview: String?) {
        val bgColors = androidx.compose.ui.graphics.Color(0xFFFDFAF4)
        val textColors = androidx.compose.ui.graphics.Color(0xFF1B1A1E)
        val mutedColors = androidx.compose.ui.graphics.Color(0xFF71717A)
        
        val backgroundColor = androidx.glance.color.ColorProvider(day = bgColors, night = bgColors)
        val primaryColor = androidx.glance.color.ColorProvider(day = textColors, night = textColors)
        val mutedColor = androidx.glance.color.ColorProvider(day = mutedColors, night = mutedColors)

        val intent = Intent(androidx.glance.LocalContext.current, MainActivity::class.java).apply {
            if (timbo != null) {
                putExtra("openTimboId", timbo.id)
            }
        }

        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(backgroundColor)
                .padding(16.dp)
                .clickable(androidx.glance.appwidget.action.actionStartActivity(intent)),
            horizontalAlignment = Alignment.Horizontal.Start
        ) {
            if (timbo != null) {
                Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.Vertical.CenterVertically) {
                    Text(
                        text = timbo.title.ifEmpty { "Untitled" },
                        style = TextStyle(
                            color = primaryColor,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = GlanceModifier.defaultWeight()
                    )
                    
                    Image(
                        provider = ImageProvider(android.R.drawable.ic_popup_sync),
                        contentDescription = "Refresh",
                        modifier = GlanceModifier.size(24.dp).clickable(actionRunCallback<RefreshAction>())
                    )
                }

                Spacer(modifier = GlanceModifier.size(8.dp))

                Text(
                    text = blockPreview ?: "No content",
                    style = TextStyle(
                        color = primaryColor,
                        fontSize = 14.sp
                    ),
                    modifier = GlanceModifier.defaultWeight(),
                    maxLines = 4
                )

                Spacer(modifier = GlanceModifier.size(8.dp))

                Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.Vertical.CenterVertically) {
                    Text(
                        text = "Updated recently",
                        style = TextStyle(
                            color = mutedColor,
                            fontSize = 12.sp
                        ),
                        modifier = GlanceModifier.defaultWeight()
                    )
                    if (timbo.alarm != null) {
                        Image(
                            provider = ImageProvider(android.R.drawable.ic_popup_reminder),
                            contentDescription = "Alarm",
                            modifier = GlanceModifier.size(16.dp)
                        )
                    }
                }
            } else {
                Text(
                    text = "No Pinned Timbos",
                    style = TextStyle(color = primaryColor, fontSize = 16.sp),
                    modifier = GlanceModifier.fillMaxSize()
                )
            }
        }
    }
}

class RefreshAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        TimboWidget().update(context, glanceId)
    }
}
