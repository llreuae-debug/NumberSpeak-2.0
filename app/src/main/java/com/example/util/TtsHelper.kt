package com.example.util

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.widget.Toast
import com.example.model.Language
import java.util.Locale

class TtsHelper(private val context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = TextToSpeech(context, this)
    private var isInitialized = false

    var onSpeakingStateChanged: ((Boolean) -> Unit)? = null

    init {
        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                onSpeakingStateChanged?.invoke(true)
            }

            override fun onDone(utteranceId: String?) {
                onSpeakingStateChanged?.invoke(false)
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                onSpeakingStateChanged?.invoke(false)
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                onSpeakingStateChanged?.invoke(false)
            }
        })
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            isInitialized = true
        } else {
            isInitialized = false
        }
    }

    fun speak(text: String, language: Language) {
        if (text.isBlank()) return

        if (!isInitialized || tts == null) {
            Toast.makeText(context, "Text-to-Speech engine initializing...", Toast.LENGTH_SHORT).show()
            return
        }

        val locale = when (language) {
            Language.ENGLISH -> Locale.US
            Language.URDU -> Locale("ur", "PK")
            Language.HINDI -> Locale("hi", "IN")
        }

        var result = tts?.setLanguage(locale)
        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            val fallbackLocale = Locale(language.code)
            result = tts?.setLanguage(fallbackLocale)
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Toast.makeText(
                    context,
                    "Text-To-Speech for ${language.displayName} is missing on device",
                    Toast.LENGTH_SHORT
                ).show()
                return
            }
        }

        tts?.stop()
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "NumberSpeakTTS")
    }

    fun stop() {
        tts?.stop()
        onSpeakingStateChanged?.invoke(false)
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
