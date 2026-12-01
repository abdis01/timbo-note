package com.timbo.note.ui.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.timbo.note.R
import com.timbo.note.ui.theme.InkMuted
import com.timbo.note.ui.theme.PaperBackground
import com.timbo.note.ui.theme.TimboCaption
import com.timbo.note.ui.theme.TimboHeading
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(
    onNavigateToHome: () -> Unit
) {
    val alphaAnim = remember { Animatable(0f) }
    val scaleAnim = remember { Animatable(0.92f) }

    LaunchedEffect(Unit) {
        launch {
            alphaAnim.animateTo(1f, animationSpec = tween(durationMillis = 380))
        }
        launch {
            scaleAnim.animateTo(1f, animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing))
        }
        delay(550)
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
            modifier = Modifier
                .scale(scaleAnim.value)
                .alpha(alphaAnim.value)
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_timbo_logo),
                contentDescription = "Timbo Logo",
                modifier = Modifier.size(120.dp)
            )
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = "Timbo Note",
                style = TimboHeading.copy(fontSize = 32.sp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Quiet local-first notebook",
                style = TimboCaption.copy(color = InkMuted)
            )
        }
    }
}
