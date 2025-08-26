package com.example.joyersapplication

import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.linc.amplituda.Amplituda
import com.linc.amplituda.AmplitudaProcessingOutput
import com.masoudss.lib.WaveformSeekBar
import kotlinx.coroutines.launch
import java.io.File

class Mic : AppCompatActivity() {

    private lateinit var btnRecord: ImageView      // mic button in bottom toolbar
    private lateinit var btnPlay: ImageButton
    private lateinit var cancelButton: ImageButton
    private lateinit var tvTotal: TextView
    private lateinit var tvCurrent: TextView       // current playback/record time
    private lateinit var waveformSeekBar: WaveformSeekBar
    private lateinit var audioPlayerLayout: View

    private var mediaRecorder: MediaRecorder? = null
    private var mediaPlayer: MediaPlayer? = null
    private var isRecording = false
    private var isPlaying = false
    private lateinit var audioFile: String

    private val handler = Handler(Looper.getMainLooper())

    private var amplituda: Amplituda? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mic)

        // UI bindings
        btnRecord = findViewById(R.id.btnRecord)
        btnPlay = findViewById(R.id.btnPlay)
        cancelButton = findViewById(R.id.btnCancel)
        tvTotal = findViewById(R.id.tvTotalTime)
        tvCurrent = findViewById(R.id.tvCurrentTime)
        waveformSeekBar = findViewById(R.id.waveformSeekBar)
        audioPlayerLayout = findViewById(R.id.audioPlayerLayout)

        audioFile = "${externalCacheDir?.absolutePath}/recorded_audio.3gp"

        // Request microphone permission
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.RECORD_AUDIO),
                200
            )
        }

        // 🎤 Record button
        btnRecord.setOnClickListener {
            if (isRecording) {
                stopRecording()
            } else {
                startRecording()
            }
        }

        // ▶️ Play button
        btnPlay.setOnClickListener {
            if (isPlaying) pausePlaying() else startPlaying()
        }

        // ❌ Cancel button
        cancelButton.setOnClickListener {
            stopAndReleasePlayer()
            audioPlayerLayout.visibility = View.GONE
            File(audioFile).delete()
        }


        // Initialize Amplituda
        amplituda = Amplituda(this)

        // Example: load from recorded audio file
        val audioFile = File(filesDir, "my_recorded_audio.mp3")

        if (audioFile.exists()) {
            loadWaveform(audioFile)
        }
    }

    // ---------------- RECORDING ----------------
    private fun startRecording() {
        try {
            mediaRecorder = MediaRecorder().apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP)
                setOutputFile(audioFile)
                setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB)
                prepare()
                start()
            }
            isRecording = true
            btnRecord.setImageResource(R.drawable.ic_pause) // change mic icon to stop

            // Start updating waveform and time
            handler.post(updateRecordingRunnable)
        } catch (e: Exception) {
            Toast.makeText(this, "Recording failed: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun loadWaveform(file: File) {
        lifecycleScope.launch {
            try {
                val result = amplituda?.processAudio(file)

                // amplitudes() already returns IntArray
                val amplitudes: IntArray = result?.amplitudes() ?: intArrayOf()

                // Directly pass IntArray to waveformSeekBar
                waveformSeekBar.setSampleFrom(amplitudes)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun AmplitudaProcessingOutput<File>?.amplitudes(): IntArray {
        TODO("Not yet implemented")
    }


    private fun stopRecording() {
        try {
            mediaRecorder?.apply {
                stop()
                release()
            }
        } catch (_: Exception) { }
        mediaRecorder = null
        isRecording = false
        btnRecord.setImageResource(R.drawable.ic_mic)

        handler.removeCallbacks(updateRecordingRunnable)

        // Show audio player after recording
        audioPlayerLayout.visibility = View.VISIBLE
        tvTotal.text = formatTime(getAudioDuration(audioFile))
        tvCurrent.text = "00:00"
    }

    // Runnable for updating waveform & time
    private val updateRecordingRunnable = object : Runnable {
        private var elapsed = 0L
        override fun run() {
            if (isRecording) {
                elapsed += 1000
                tvTotal.text = formatTime(elapsed.toInt())
                waveformSeekBar.progress = (waveformSeekBar.progress + 5).coerceAtMost(100f)
                handler.postDelayed(this, 1000)
            }
        }
    }

    // ---------------- PLAYBACK ----------------
    private fun startPlaying() {
        if (!File(audioFile).exists()) {
            Toast.makeText(this, "No recording found", Toast.LENGTH_SHORT).show()
            return
        }

        mediaPlayer = MediaPlayer().apply {
            setDataSource(audioFile)
            prepare()
            start()
        }
        isPlaying = true
        btnPlay.setImageResource(android.R.drawable.ic_media_pause)

        val duration = mediaPlayer?.duration ?: 0
        tvTotal.text = formatTime(duration)

        // Update waveform & current time during playback
        handler.post(updatePlaybackRunnable)

        mediaPlayer?.setOnCompletionListener {
            isPlaying = false
            btnPlay.setImageResource(R.drawable.icon_awesome_play)
            handler.removeCallbacks(updatePlaybackRunnable)
            tvCurrent.text = "00:00"
            waveformSeekBar.progress = 0f
        }
    }

    private val updatePlaybackRunnable = object : Runnable {
        override fun run() {
            mediaPlayer?.let {
                val pos = it.currentPosition
                val dur = it.duration
                tvCurrent.text = formatTime(pos)
                waveformSeekBar.progress = if (dur > 0) (pos * 100f / dur) else 0f
                if (isPlaying) handler.postDelayed(this, 500)
            }
        }
    }

    private fun pausePlaying() {
        mediaPlayer?.pause()
        isPlaying = false
        btnPlay.setImageResource(R.drawable.icon_awesome_play)
        handler.removeCallbacks(updatePlaybackRunnable)
    }

    private fun stopAndReleasePlayer() {
        mediaPlayer?.apply {
            stop()
            release()
        }
        mediaPlayer = null
        isPlaying = false
        btnPlay.setImageResource(R.drawable.icon_awesome_play)
        handler.removeCallbacks(updatePlaybackRunnable)
    }

    // ---------------- HELPERS ----------------
    private fun formatTime(milliseconds: Int): String {
        val minutes = (milliseconds / 1000) / 60
        val seconds = (milliseconds / 1000) % 60
        return String.format("%02d:%02d", minutes, seconds)
    }

    private fun getAudioDuration(path: String): Int {
        return try {
            val mp = MediaPlayer()
            mp.setDataSource(path)
            mp.prepare()
            val d = mp.duration
            mp.release()
            d
        } catch (e: Exception) {
            0
        }
    }

    override fun onStop() {
        super.onStop()
        mediaRecorder?.release()
        mediaRecorder = null
        stopAndReleasePlayer()
        handler.removeCallbacksAndMessages(null)
    }
}

