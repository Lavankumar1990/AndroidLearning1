package com.nithyan.japacounter.core.utils

import android.speech.tts.TextToSpeech
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

@Composable
fun rememberTextToSpeech(): TextToSpeechWrapper {
    val context = LocalContext.current
    val wrapper = remember { TextToSpeechWrapper() }

    DisposableEffect(context) {
        val tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                wrapper.isInitialized = true
            }
        }
        tts.language = Locale.getDefault()
        wrapper.tts = tts

        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    return wrapper
}

class TextToSpeechWrapper {
    var tts: TextToSpeech? = null
    var isInitialized by mutableStateOf(false)

    fun speak(text: String) {
        if (isInitialized && tts != null && text.isNotBlank()) {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "MANTRA_SPEECH_ID")
        }
    }

    fun stop() {
        if (isInitialized) {
            tts?.stop()
        }
    }
}
