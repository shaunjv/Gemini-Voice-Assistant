

// TODO: Milestone 1.5 — models spoken turns AND system events (Connected, Disconnected,
// Network Lost, Permission Denied...) in one stream. Likely a sealed type: Utterance vs SystemEvent.
package com.shaun.assistant.voice

sealed class TranscriptEntry {
    abstract val id: String
    abstract val timestampMs: Long

    enum class Speaker { User, Assistant }

    data class Utterance(
        override val id: String,
        override val timestampMs: Long,
        val speaker: Speaker,
        val message: String
    ) : TranscriptEntry()

    data class SystemEvent(
        override val id: String,
        override val timestampMs: Long,
        val description: String
    ) : TranscriptEntry()
}