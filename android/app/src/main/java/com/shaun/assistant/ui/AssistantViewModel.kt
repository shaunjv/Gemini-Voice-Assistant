package com.shaun.assistant.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shaun.assistant.config.AppConfig
import com.shaun.assistant.voice.GeminiLiveVoiceClient
import com.shaun.assistant.voice.RealtimeVoiceClient
import com.shaun.assistant.voice.TranscriptEntry
import com.shaun.assistant.voice.VoiceSessionState
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AssistantViewModel : ViewModel() {

    private val client: RealtimeVoiceClient = GeminiLiveVoiceClient(viewModelScope)

    val state: StateFlow<VoiceSessionState> = client.state
    val transcript: StateFlow<List<TranscriptEntry>> = client.transcript

    init {
        viewModelScope.launch {
            client.connect(systemPrompt = AppConfig.SYSTEM_PROMPT)
        }
    }

    fun onMicTapped() {
        when (state.value) {
            VoiceSessionState.Connected -> client.beginTurn()
            VoiceSessionState.Speaking, VoiceSessionState.Listening, VoiceSessionState.Thinking -> client.interrupt()
            VoiceSessionState.Error, VoiceSessionState.Disconnected -> {
                viewModelScope.launch { client.connect(systemPrompt = AppConfig.SYSTEM_PROMPT) }
            }
            else -> Unit
        }
    }

    fun onAppBackgrounded() {
        when (state.value) {
            VoiceSessionState.Speaking, VoiceSessionState.Listening, VoiceSessionState.Thinking -> client.interrupt()
            else -> Unit
        }
    }
}
