package com.metrolist.android.ui.theme

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.max

/** Stores and loads the photo used for Merit's "Your photo" background. */
object MeritBackgroundPhotos {
    private const val MAX_DIMENSION = 1600
    private const val FILE_PREFIX = "merit_background_"

    /** Copies the picked picture into app storage, scaled down, and returns its path. */
    suspend fun import(
        context: Context,
        uri: Uri,
    ): String =
        withContext(Dispatchers.IO) {
            val bitmap = decodeScaled(context, uri) ?: error("Unsupported image")
            val target = File(context.filesDir, "$FILE_PREFIX${System.currentTimeMillis()}.jpg")
            target.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it) }
            bitmap.recycle()
            removeAllExcept(context, target)
            target.absolutePath
        }

    suspend fun remove(context: Context) = withContext(Dispatchers.IO) { removeAllExcept(context, null) }

    suspend fun load(path: String): ImageBitmap? =
        withContext(Dispatchers.IO) {
            if (path.isBlank()) return@withContext null
            runCatching { BitmapFactory.decodeFile(path)?.asImageBitmap() }.getOrNull()
        }

    private fun decodeScaled(
        context: Context,
        uri: Uri,
    ): Bitmap? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            // ImageDecoder applies the photo's rotation, so camera pictures come out upright.
            ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, uri)) { decoder, info, _ ->
                val largest = max(info.size.width, info.size.height)
                if (largest > MAX_DIMENSION) {
                    val scale = MAX_DIMENSION.toFloat() / largest
                    decoder.setTargetSize((info.size.width * scale).toInt().coerceAtLeast(1), (info.size.height * scale).toInt().coerceAtLeast(1))
                }
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            }
        } else {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            var sample = 1
            while (max(bounds.outWidth, bounds.outHeight) / sample > MAX_DIMENSION) sample *= 2
            val options = BitmapFactory.Options().apply { inSampleSize = sample }
            context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
        }

    private fun removeAllExcept(
        context: Context,
        keep: File?,
    ) {
        context.filesDir
            .listFiles { file -> file.name.startsWith(FILE_PREFIX) && file != keep }
            ?.forEach(File::delete)
    }
}
