package com.shaun.assistant.audio
import java.io.ByteArrayOutputStream
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.media.AudioTrack
import android.media.AudioAttributes
import kotlinx.coroutines.delay

private const val SAMPLE_RATE = 16000
private const val CHANNEL_CONFIG = AudioFormat.CHANNEL_IN_MONO
private const val AUDIO_FORMAT = AudioFormat.ENCODING_PCM_16BIT
@Suppress("MissingPermission")
fun createAudioRecord(): AudioRecord {
    val minBufferSize = AudioRecord.getMinBufferSize(SAMPLE_RATE, CHANNEL_CONFIG, AUDIO_FORMAT)
    return AudioRecord(
        MediaRecorder.AudioSource.MIC,
        SAMPLE_RATE,
        CHANNEL_CONFIG,
        AUDIO_FORMAT,
        minBufferSize
    )
}
suspend fun recordAudio(audioRecord: AudioRecord, durationMs: Int): ByteArray {
    val output = ByteArrayOutputStream()
    val buffer = ByteArray(2048)

    audioRecord.startRecording()
    val startTime = System.currentTimeMillis()
    while (System.currentTimeMillis() - startTime < durationMs) {
        val bytesRead = audioRecord.read(buffer, 0, buffer.size)
        if (bytesRead > 0) {
            output.write(buffer, 0, bytesRead)
        }
    }
    audioRecord.stop()

    return output.toByteArray()
}
suspend fun playAudio(audioData: ByteArray) {
    val audioTrack = AudioTrack.Builder()
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()
        )
        .setAudioFormat(
            AudioFormat.Builder()
                .setEncoding(AUDIO_FORMAT)
                .setSampleRate(SAMPLE_RATE)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .build()
        )
        .setBufferSizeInBytes(audioData.size)
        .setTransferMode(AudioTrack.MODE_STATIC)
        .build()

    audioTrack.write(audioData, 0, audioData.size)
    audioTrack.play()

    val bytesPerSecond = SAMPLE_RATE * 2 // 16-bit = 2 bytes/sample, mono = 1 channel
    val durationMs = (audioData.size.toLong() * 1000) / bytesPerSecond
    delay(durationMs)

    audioTrack.stop()
    audioTrack.release()
}