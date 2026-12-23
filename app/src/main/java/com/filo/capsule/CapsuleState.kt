package com.filo.capsule

import android.graphics.Bitmap
import android.media.session.MediaController
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

data class MediaInfo(
    val title: String,
    val artist: String,
    val art: Bitmap?,
    val playing: Boolean
)

data class TextInfo(val title: String, val text: String)

object CapsuleState {
    var media by mutableStateOf<MediaInfo?>(null)
    var nav by mutableStateOf<TextInfo?>(null)
    var timer by mutableStateOf<TextInfo?>(null)
    var controller: MediaController? = null
}
