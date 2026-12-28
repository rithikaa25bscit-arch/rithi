package com.flasha.app.ui.components

import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.util.Locale
import java.util.UUID

@Immutable
data class FlashaTtsState(
    val isReady: Boolean = false,
    val isSpeaking: Boolean = false,
    val activeLabel: String? = null,
    val speechRate: Float = 1.0f,
    val errorMessage: String? = null
)

class FlashaTtsController(
    private val tts: TextToSpeech?,
    private val stateProvider: () -> FlashaTtsState,
    private val updateState: ((FlashaTtsState) -> FlashaTtsState) -> Unit
) {
    fun setSpeechRate(rate: Float) {
        val bounded = rate.coerceIn(0.5f, 1.5f)
        tts?.setSpeechRate(bounded)
        updateState { it.copy(speechRate = bounded) }
    }

    fun speak(
        text: String,
        speechRate: Float = stateProvider().speechRate,
        label: String? = null
    ) {
        val clean = text.trim()
        if (clean.isEmpty()) return

        val state = stateProvider()
        if (tts == null || !state.isReady) {
            updateState {
                it.copy(
                    isSpeaking = false,
                    errorMessage = state.errorMessage
                        ?: "Text-to-Speech voice data is unavailable on this device."
                )
            }
            return
        }

        val boundedRate = speechRate.coerceIn(0.5f, 1.5f)
        tts.setSpeechRate(boundedRate)
        val result = tts.speak(clean, TextToSpeech.QUEUE_FLUSH, null, UUID.randomUUID().toString())
        if (result == TextToSpeech.ERROR) {
            updateState {
                it.copy(
                    isSpeaking = false,
                    activeLabel = null,
                    errorMessage = "Unable to play pronunciation right now. Check device TTS settings."
                )
            }
        } else {
            updateState {
                it.copy(
                    isSpeaking = true,
                    activeLabel = label,
                    speechRate = boundedRate,
                    errorMessage = null
                )
            }
        }
    }

    fun stop() {
        tts?.stop()
        updateState { it.copy(isSpeaking = false, activeLabel = null) }
    }

    fun clearError() {
        updateState { it.copy(errorMessage = null) }
    }
}

@Composable
fun rememberFlashaTts(initialRate: Float = 1.0f): Pair<FlashaTtsController, Boolean> {
    val (controller, state) = rememberFlashaTtsWithState(initialRate)
    return controller to state.isSpeaking
}

@Composable
fun rememberFlashaTtsWithState(initialRate: Float = 1.0f): Pair<FlashaTtsController, FlashaTtsState> {
    val context = LocalContext.current
    var state by remember { mutableStateOf(FlashaTtsState(speechRate = initialRate)) }
    var currentRate by remember { mutableFloatStateOf(initialRate) }

    val tts = remember(context) {
        var instance: TextToSpeech? = null
        try {
            instance = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val langResult = instance?.setLanguage(Locale.US)
                    if (langResult == TextToSpeech.LANG_MISSING_DATA ||
                        langResult == TextToSpeech.LANG_NOT_SUPPORTED
                    ) {
                        state = state.copy(
                            isReady = false,
                            errorMessage = "English voice data is missing. Install voice packs in Android TTS settings."
                        )
                    } else {
                        instance?.setSpeechRate(currentRate)
                        state = state.copy(isReady = true, errorMessage = null)
                    }
                } else {
                    state = state.copy(
                        isReady = false,
                        errorMessage = "Text-to-Speech engine failed to initialize on this device."
                    )
                }
            }
            instance.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    state = state.copy(isSpeaking = true, errorMessage = null)
                }

                override fun onDone(utteranceId: String?) {
                    state = state.copy(isSpeaking = false, activeLabel = null)
                }

                @Suppress("OVERRIDE_DEPRECATION")
                override fun onError(utteranceId: String?) {
                    state = state.copy(
                        isSpeaking = false,
                        activeLabel = null,
                        errorMessage = "Audio playback error occurred. Please try again."
                    )
                }

                override fun onError(utteranceId: String?, errorCode: Int) {
                    state = state.copy(
                        isSpeaking = false,
                        activeLabel = null,
                        errorMessage = "Audio playback error (code $errorCode). Check voice data."
                    )
                }
            })
        } catch (e: Exception) {
            state = state.copy(
                isReady = false,
                errorMessage = "Pronunciation unavailable: ${e.localizedMessage ?: "TTS error"}"
            )
        }
        instance
    }

    val controller = remember(tts) {
        FlashaTtsController(
            tts = tts,
            stateProvider = { state },
            updateState = { transform ->
                val updated = transform(state)
                currentRate = updated.speechRate
                state = updated
            }
        )
    }

    DisposableEffect(tts) {
        onDispose {
            tts?.stop()
            tts?.shutdown()
        }
    }

    return controller to state
}

@Composable
fun FlashaPronunciationControls(
    ttsController: FlashaTtsController,
    ttsState: FlashaTtsState,
    wordText: String,
    definitionText: String,
    exampleText: String,
    modifier: Modifier = Modifier
) {
    val speedChoices = listOf(
        0.65f to "Slow",
        1.0f to "Normal",
        1.25f to "Fast"
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        FlashaStatusBanner(
            message = ttsState.errorMessage,
            isError = true
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            speedChoices.forEach { (rate, label) ->
                FilterChip(
                    selected = kotlin.math.abs(ttsState.speechRate - rate) < 0.05f,
                    onClick = { ttsController.setSpeechRate(rate) },
                    label = { Text(label) },
                    shape = RoundedCornerShape(10.dp)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TtsActionPill(
                label = "Word",
                isActive = ttsState.isSpeaking && ttsState.activeLabel == "Word",
                onClick = {
                    if (ttsState.isSpeaking && ttsState.activeLabel == "Word") {
                        ttsController.stop()
                    } else {
                        ttsController.speak(wordText, label = "Word")
                    }
                },
                modifier = Modifier.weight(1f)
            )
            TtsActionPill(
                label = "Definition",
                isActive = ttsState.isSpeaking && ttsState.activeLabel == "Definition",
                onClick = {
                    if (ttsState.isSpeaking && ttsState.activeLabel == "Definition") {
                        ttsController.stop()
                    } else {
                        ttsController.speak(definitionText, label = "Definition")
                    }
                },
                modifier = Modifier.weight(1f)
            )
            TtsActionPill(
                label = "Example",
                isActive = ttsState.isSpeaking && ttsState.activeLabel == "Example",
                onClick = {
                    if (ttsState.isSpeaking && ttsState.activeLabel == "Example") {
                        ttsController.stop()
                    } else {
                        ttsController.speak(exampleText, label = "Example")
                    }
                },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun TtsActionPill(
    label: String,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (isActive) {
            MaterialTheme.colorScheme.errorContainer
        } else {
            MaterialTheme.colorScheme.primaryContainer
        },
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (isActive) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                contentDescription = if (isActive) "Stop $label" else "Play $label",
                tint = if (isActive) {
                    MaterialTheme.colorScheme.onErrorContainer
                } else {
                    MaterialTheme.colorScheme.onPrimaryContainer
                },
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = if (isActive) " Stop" else " $label",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = if (isActive) {
                    MaterialTheme.colorScheme.onErrorContainer
                } else {
                    MaterialTheme.colorScheme.onPrimaryContainer
                }
            )
        }
    }
}
