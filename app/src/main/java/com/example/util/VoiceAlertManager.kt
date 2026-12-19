package com.example.util

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.speech.tts.TextToSpeech
import java.util.Locale

/**
 * Handles Persian voice announcements via Android TextToSpeech when available,
 * paired with crisp audio chimes (ToneGenerator) and haptic vibration so rest-end
 * alerts always fire reliably on every device.
 */
class VoiceAlertManager(private val context: Context) {

    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var persianAvailable = false
    private val toneGenerator: ToneGenerator? = try {
        ToneGenerator(AudioManager.STREAM_NOTIFICATION, 90)
    } catch (_: Exception) {
        null
    }

    init {
        try {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val result = tts?.setLanguage(Locale("fa", "IR"))
                    if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                        persianAvailable = false
                    } else {
                        persianAvailable = true
                        tts?.setSpeechRate(0.96f)
                        tts?.setPitch(1.0f)
                    }
                    ttsReady = true
                }
            }
        } catch (_: Exception) {
            ttsReady = false
        }
    }

    fun isPersianVoiceInstalled(): Boolean = persianAvailable

    fun announceRestWarning(voiceEnabled: Boolean, vibrationEnabled: Boolean) {
        if (vibrationEnabled) vibrateShort()
        try {
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 180)
        } catch (_: Exception) { }
        if (voiceEnabled && ttsReady && persianAvailable) {
            tts?.speak("ده ثانیه تا پایان استراحت", TextToSpeech.QUEUE_FLUSH, null, "zf_warn_10")
        }
    }

    fun announceRestFinished(voiceEnabled: Boolean, vibrationEnabled: Boolean) {
        if (vibrationEnabled) vibratePattern()
        playFinishChime()
        if (voiceEnabled && ttsReady && persianAvailable) {
            tts?.speak(
                "زمان استراحت به پایان رسید. آماده ست بعدی باشید",
                TextToSpeech.QUEUE_FLUSH,
                null,
                "zf_rest_end"
            )
        }
    }

    fun testVoice(voiceEnabled: Boolean, vibrationEnabled: Boolean) {
        if (vibrationEnabled) vibratePattern()
        playFinishChime()
        if (voiceEnabled && ttsReady && persianAvailable) {
            tts?.speak(
                "راهنمای صوتی فعال است. زمان استراحت تمام شد، حرکت بعدی را شروع کنید",
                TextToSpeech.QUEUE_FLUSH,
                null,
                "zf_test"
            )
        }
    }

    private fun playFinishChime() {
        try {
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 320)
        } catch (_: Exception) { }
    }

    private fun vibrateShort() {
        try {
            val vibrator = getVibrator() ?: return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(120L, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(120L)
            }
        } catch (_: Exception) { }
    }

    private fun vibratePattern() {
        try {
            val vibrator = getVibrator() ?: return
            val pattern = longArrayOf(0L, 180L, 110L, 260L)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(pattern, -1)
            }
        } catch (_: Exception) { }
    }

    private fun getVibrator(): Vibrator? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    fun release() {
        try {
            tts?.stop()
            tts?.shutdown()
            toneGenerator?.release()
        } catch (_: Exception) { }
    }
}
