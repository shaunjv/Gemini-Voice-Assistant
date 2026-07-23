

// TODO: Milestone 1.5 — the scrolling transcript composable.
package com.shaun.assistant.ui.components

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.shaun.assistant.voice.TranscriptEntry

@Composable
fun TranscriptList(entries: List<TranscriptEntry>, modifier: Modifier = Modifier) {
    LazyColumn(modifier = modifier) {
        items(entries) { entry ->
            when (entry) {
                is TranscriptEntry.Utterance -> Text("${entry.speaker}: ${entry.message}")
                is TranscriptEntry.SystemEvent -> Text("— ${entry.description} —")
            }
        }
    }
}