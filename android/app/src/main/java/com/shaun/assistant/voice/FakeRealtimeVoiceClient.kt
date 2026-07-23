package com.shaun.assistant.voice

// TODO: Milestone 1.5 — canned-response test double implementing RealtimeVoiceClient, built
// before the real Gemini client so we can wire and test the whole UI first.


import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class FakeRealtimeVoiceClient(private val scope: CoroutineScope) : RealtimeVoiceClient {

    private val _state = MutableStateFlow(VoiceSessionState.Disconnected)
    override val state: StateFlow<VoiceSessionState> = _state

    private val _transcript = MutableStateFlow<List<TranscriptEntry>>(emptyList())
    override val transcript: StateFlow<List<TranscriptEntry>> = _transcript

    private var toolCallHandler: (suspend (String, Map<String, Any?>) -> Map<String, Any?>)? = null

    override suspend fun connect(systemPrompt: String) {
        _state.value = VoiceSessionState.Connecting
        addSystemEvent("Connecting (fake)...")
        delay(800)
        _state.value = VoiceSessionState.Connected
        addSystemEvent("Connected (fake)")
    }

    override fun beginTurn() {
        scope.launch {
            _state.value = VoiceSessionState.Listening
            delay(1200)
            addUtterance(TranscriptEntry.Speaker.User, "This is a fake user message.")

            _state.value = VoiceSessionState.Thinking
            delay(800)

            _state.value = VoiceSessionState.Speaking
            addUtterance(TranscriptEntry.Speaker.Assistant, "This is a fake assistant reply.")
            delay(1200)

            _state.value = VoiceSessionState.Connected
        }
    }

    override fun endTurn() {
        // No-op for the fake — beginTurn() already runs a full simulated turn on its own.
    }

    override fun interrupt() {
        _state.value = VoiceSessionState.Interrupted
        addSystemEvent("Interrupted (fake)")
        scope.launch {
            delay(300)
            _state.value = VoiceSessionState.Connected
        }
    }

    override suspend fun disconnect() {
        _state.value = VoiceSessionState.Disconnected
        addSystemEvent("Disconnected (fake)")
    }

    override fun onToolCall(handler: suspend (name: String, args: Map<String, Any?>) -> Map<String, Any?>) {
        toolCallHandler = handler
    }

    private fun addUtterance(speaker: TranscriptEntry.Speaker, message: String) {
        _transcript.value = _transcript.value + TranscriptEntry.Utterance(
            id = UUID.randomUUID().toString(),
            timestampMs = System.currentTimeMillis(),
            speaker = speaker,
            message = message
        )
    }

    private fun addSystemEvent(description: String) {
        _transcript.value = _transcript.value + TranscriptEntry.SystemEvent(
            id = UUID.randomUUID().toString(),
            timestampMs = System.currentTimeMillis(),
            description = description
        )
    }
}