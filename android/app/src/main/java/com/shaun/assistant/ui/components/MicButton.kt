package com.shaun.assistant.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shaun.assistant.voice.VoiceSessionState

@Composable
fun MicButton(state: VoiceSessionState, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val isActive = state == VoiceSessionState.Listening || state == VoiceSessionState.Speaking
    val transition = rememberInfiniteTransition(label = "mic-pulse")
    val pulse by transition.animateFloat(
        initialValue = 1f,
        targetValue = if (isActive) 1.12f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(700, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mic-pulse-scale"
    )

    FloatingActionButton(
        onClick = onClick,
        modifier = modifier
            .size(84.dp)
            .graphicsLayer(scaleX = pulse, scaleY = pulse),
        shape = CircleShape,
        containerColor = voiceStateColor(state)
    ) {
        Text("🎤", fontSize = 32.sp)
    }
}
