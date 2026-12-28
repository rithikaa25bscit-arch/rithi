package com.flasha.app.ui.components

import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import java.util.Locale
import java.util.UUID

class FlashaTtsController(
    private val tts: TextToSpeech?,
    private val isReadyProvider: () -> Boolean,
    private val onSpeakingChange: (Boolean) -> Unit
) {
    fun speak(text: String, speechRate: Float = 1.0f) {
        if (text.isBlank() || !isReadyProvider() || tts == null) return
        tts.setSpeechRate(speechRate)
        val id = UUID.randomUUID().toString()
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, id)
    }

    fun stop() {
        tts?.stop()
        onSpeakingChange(false)
    }
}

@Composable
fun rememberFlashaTts(): Pair<FlashaTtsController, Boolean> {
    val context = LocalContext.current
    var isReady by remember { mutableStateOf(false) }
    var isSpeaking by remember { mutableStateOf(false) }

    val tts = remember(context) {
        var instance: TextToSpeech? = null
        instance = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val langResult = instance?.setLanguage(Locale.US)
                isReady = langResult != TextToSpeech.LANG_MISSING_DATA &&
                    langResult != TextToSpeech.LANG_NOT_SUPPORTED
            } else {
                isReady = false
            }
        }
        instance.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                isSpeaking = true
            }

            override fun onDone(utteranceId: String?) {
                isSpeaking = false
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                isSpeaking = false
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                isSpeaking = false
            }
        })
        instance
    }

    val controller = remember(tts) {
        FlashaTtsController(
            tts = tts,
            isReadyProvider = { isReady },
            onSpeakingChange = { isSpeaking = it }
        )
    }

    DisposableEffect(tts) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    return controller to isSpeaking
}
