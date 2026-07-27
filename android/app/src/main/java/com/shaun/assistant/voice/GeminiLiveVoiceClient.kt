@file:OptIn(PublicPreviewAPI::class)

package com.shaun.assistant.voice

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.AudioTranscriptionConfig
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.LiveSession
import com.google.firebase.ai.type.PublicPreviewAPI
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.liveGenerationConfig
import com.shaun.assistant.config.AppConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.UUID

class GeminiLiveVoiceClient(private val scope: CoroutineScope) : RealtimeVoiceClient {

    private val _state = MutableStateFlow(VoiceSessionState.Disconnected)
    override val state: StateFlow<VoiceSessionState> = _state

    private val _transcript = MutableStateFlow<List<TranscriptEntry>>(emptyList())
    override val transcript: StateFlow<List<TranscriptEntry>> = _transcript

    private var session: LiveSession? = null
    private var toolCallHandler: (suspend (String, Map<String, Any?>) -> Map<String, Any?>)? = null
    private var idleResetJob: Job? = null
    private var monitorJob: Job? = null
    private var hasConnectedBefore = false

    override suspend fun connect(systemPrompt: String) {
        val isReconnect = hasConnectedBefore
        _state.value = if (isReconnect) VoiceSessionState.Reconnecting else VoiceSessionState.Connecting
        addSystemEvent(if (isReconnect) "Reconnecting..." else "Connecting...")
        try {
            val model = Firebase.ai(backend = GenerativeBackend.googleAI())
                .liveModel(
                    modelName = AppConfig.GEMINI_LIVE_MODEL_NAME,
                    generationConfig = liveGenerationConfig {
                        responseModality = ResponseModality.AUDIO
                        inputAudioTranscription = AudioTranscriptionConfig()
                        outputAudioTranscription = AudioTranscriptionConfig()
                    },
                    systemInstruction = content { text(systemPrompt) }
                )
            session = model.connect()
            hasConnectedBefore = true
            _state.value = VoiceSessionState.Connected
            addSystemEvent("Connected")
            monitorConnection()
        } catch (e: Exception) {
            Log.e(TAG, "Connect failed", e)
            _state.value = VoiceSessionState.Error
            addSystemEvent("Connect failed: ${e.message}")
        }
    }

    override fun beginTurn() {
        val currentSession = session ?: return
        _state.value = VoiceSessionState.Listening
        scope.launch {
            try {
                currentSession.startAudioConversation(
                    transcriptHandler = { input, output ->
                        input?.text?.let {
                            _state.value = VoiceSessionState.Listening
                            addUtterance(TranscriptEntry.Speaker.User, it)
                            scheduleIdleReset()
                        }
                        output?.text?.let {
                            _state.value = VoiceSessionState.Speaking
                            addUtterance(TranscriptEntry.Speaker.Assistant, it)
                            scheduleIdleReset()
                        }
                    },
                    enableInterruptions = true
                )
            } catch (e: Exception) {
                Log.e(TAG, "startAudioConversation failed", e)
                _state.value = VoiceSessionState.Error
                addSystemEvent("Audio conversation failed: ${e.message}")
            }
        }
    }

    override fun endTurn() {
        // No-op — startAudioConversation()'s built-in voice-activity-detection decides turn
        // boundaries automatically; there's no manual "end my turn" signal to send.
    }

    override fun interrupt() {
        idleResetJob?.cancel()
        session?.stopAudioConversation()
        _state.value = VoiceSessionState.Connected
        addSystemEvent("Stopped")
    }

    override suspend fun disconnect() {
        idleResetJob?.cancel()
        monitorJob?.cancel()
        session?.close()
        session = null
        _state.value = VoiceSessionState.Disconnected
        addSystemEvent("Disconnected")
    }

    private fun scheduleIdleReset() {
        idleResetJob?.cancel()
        idleResetJob = scope.launch {
            delay(2500)
            _state.value = VoiceSessionState.Connected
        }
    }

    private fun monitorConnection() {
        monitorJob?.cancel()
        monitorJob = scope.launch {
            while (isActive) {
                delay(5000)
                val currentSession = session ?: return@launch
                if (currentSession.isClosed()) {
                    Log.w(TAG, "Detected closed session")
                    _state.value = VoiceSessionState.Error
                    addSystemEvent("Connection lost")
                    return@launch
                }
            }
        }
    }

    override fun onToolCall(handler: suspend (name: String, args: Map<String, Any?>) -> Map<String, Any?>) {
        toolCallHandler = handler
    }

    private fun addUtterance(speaker: TranscriptEntry.Speaker, fragment: String) {
        val current = _transcript.value
        val last = current.lastOrNull()
        _transcript.value = if (last is TranscriptEntry.Utterance && last.speaker == speaker) {
            current.dropLast(1) + last.copy(message = last.message + fragment)
        } else {
            current + TranscriptEntry.Utterance(
                id = UUID.randomUUID().toString(),
                timestampMs = System.currentTimeMillis(),
                speaker = speaker,
                message = fragment
            )
        }
    }

    private fun addSystemEvent(description: String) {
        _transcript.value = _transcript.value + TranscriptEntry.SystemEvent(
            id = UUID.randomUUID().toString(),
            timestampMs = System.currentTimeMillis(),
            description = description
        )
    }

    private companion object {
        const val TAG = "GeminiLiveVoiceClient"
    }
}
