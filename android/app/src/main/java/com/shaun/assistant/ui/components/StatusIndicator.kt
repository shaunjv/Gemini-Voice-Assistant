
// TODO: Milestone 1.5 — connection/voice-state indicator composable.
package com.shaun.assistant.ui.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.shaun.assistant.voice.VoiceSessionState

@Composable
fun StatusIndicator(state: VoiceSessionState, modifier: Modifier = Modifier) {
    Text(text = "Status: $state", modifier = modifier)
}