package com.timbo.note.ui.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.painterResource
import kotlinx.coroutines.launch
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.timbo.note.R
import com.timbo.note.ui.theme.PaperBackground
import com.timbo.note.ui.theme.TimboHeading
import com.timbo.note.ui.theme.TimboCaption
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onNavigateToHome: () -> Unit
) {
    val alphaAnim = remember { Animatable(0f) }
    val scaleAnim = remember { Animatable(0.8f) }

    LaunchedEffect(key1 = true) {
        launch {
            alphaAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1000)
            )
        }
        launch {
            scaleAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1200, easing = androidx.compose.animation.core.FastOutSlowInEasing)
            )
        }

        delay(1200)

        onNavigateToHome()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PaperBackground),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.scale(scaleAnim.value)
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_timbo_logo),
                contentDescription = "Timbo Logo",
                modifier = Modifier
                    .size(140.dp)
                    .alpha(alphaAnim.value)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Timbo Note",
                style = TimboHeading.copy(fontSize = 34.sp),
                modifier = Modifier.alpha(alphaAnim.value)
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "your quiet notebook",
                style = TimboCaption,
                modifier = Modifier.alpha(alphaAnim.value)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 48.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.alpha(alphaAnim.value)
            ) {
                Text(
                    text = "open source",
                    style = TimboCaption.copy(
                        fontSize = 11.sp,
                        color = com.timbo.note.ui.theme.InkMuted.copy(alpha = 0.6f)
                    )
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "MIT · 2026",
                    style = TimboHeading.copy(
                        fontSize = 15.sp,
                        color = com.timbo.note.ui.theme.InkAccent
                    )
                )
            }
        }
    }
}
