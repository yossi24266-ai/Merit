package com.metrolist.shared.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap

/** The decoded photo for the "Your photo" background, loaded by each platform from the saved photo path. */
object MeritBackgroundImage {
    var bitmap: ImageBitmap? by mutableStateOf(null)
}
