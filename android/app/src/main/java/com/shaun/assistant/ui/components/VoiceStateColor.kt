package com.shaun.assistant.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.shaun.assistant.voice.VoiceSessionState

@Composable
fun voiceStateColor(state: VoiceSessionState): Color = when (state) {
    VoiceSessionState.Listening -> MaterialTheme.colorScheme.primary
    VoiceSessionState.Speaking -> MaterialTheme.colorScheme.tertiary
    VoiceSessionState.Thinking -> MaterialTheme.colorScheme.secondary
    VoiceSessionState.Connecting, VoiceSessionState.Reconnecting -> MaterialTheme.colorScheme.outline
    VoiceSessionState.Error, VoiceSessionState.Interrupted -> MaterialTheme.colorScheme.error
    VoiceSessionState.Connected, VoiceSessionState.Disconnected -> MaterialTheme.colorScheme.onSurfaceVariant
}
