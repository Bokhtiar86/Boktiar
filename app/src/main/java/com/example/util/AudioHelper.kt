package com.example.util

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import android.util.Log
import java.io.File

class AudioRecorderHelper(private val context: Context) {

    private var mediaRecorder: MediaRecorder? = null
    private var audioFile: File? = null
    private var recordingState: Boolean = false

    val lastFileName: String
        get() = audioFile?.name ?: "VoiceNote.mp3"

    fun isRecording(): Boolean = recordingState

    fun startRecording(): File? {
        try {
            audioFile = File(context.cacheDir, "recorded_broadcast_${System.currentTimeMillis()}.mp3")
            
            mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setOutputFile(audioFile?.absolutePath)
                prepare()
                start()
            }
            recordingState = true
            return audioFile
        } catch (e: Exception) {
            Log.e("AudioRecorderHelper", "Failed to start recording: ${e.message}")
            recordingState = false
            return null
        }
    }

    fun stopRecording(): String? {
        if (!recordingState) return audioFile?.absolutePath
        try {
            mediaRecorder?.apply {
                stop()
                release()
            }
        } catch (e: Exception) {
            Log.e("AudioRecorderHelper", "Error stopping recording: ${e.message}")
        } finally {
            mediaRecorder = null
            recordingState = false
        }
        return audioFile?.absolutePath
    }

    fun cancelRecording() {
        stopRecording()
        audioFile?.delete()
        audioFile = null
    }
}

class AudioPlayerHelper {
    private var mediaPlayer: MediaPlayer? = null
    private var playingState: Boolean = false

    fun isPlaying(): Boolean = playingState

    fun startPlaying(filePath: String, onComplete: () -> Unit) {
        stopPlaying()
        try {
            mediaPlayer = MediaPlayer().apply {
                setDataSource(filePath)
                prepare()
                start()
                setOnCompletionListener {
                    playingState = false
                    onComplete()
                }
            }
            playingState = true
        } catch (e: Exception) {
            Log.e("AudioPlayerHelper", "Failed to play audio: ${e.message}")
            playingState = false
        }
    }

    fun stopPlaying() {
        mediaPlayer?.let {
            if (it.isPlaying) {
                it.stop()
            }
            it.release()
        }
        mediaPlayer = null
        playingState = false
    }
}
