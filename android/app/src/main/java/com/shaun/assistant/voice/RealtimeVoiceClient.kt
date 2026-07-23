

// TODO: Milestone 1.5 — the RealtimeVoiceClient interface: connect/beginTurn/endTurn/interrupt/
// disconnect + state/transcript StateFlows + onToolCall (the v2 seam, unused for now).
package com.shaun.assistant.voice

import kotlinx.coroutines.flow.StateFlow

interface RealtimeVoiceClient {
    val state: StateFlow<VoiceSessionState>
    val transcript: StateFlow<List<TranscriptEntry>>

    suspend fun connect(systemPrompt: String)
    fun beginTurn()
    fun endTurn()
    fun interrupt()
    suspend fun disconnect()

    fun onToolCall(handler: suspend (name: String, args: Map<String, Any?>) -> Map<String, Any?>)
}