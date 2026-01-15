package com.giraso.shaza.utils


import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.io.ByteArrayOutputStream
import kotlin.math.roundToInt
import androidx.core.graphics.scale

class ImageCompressor {

    suspend fun compress(
        imageBytes: ByteArray,
        maxWidth: Int,
        quality: Int
    ): ByteArray {
        // Decode
        val originalBitmap = BitmapFactory.decodeByteArray(
            imageBytes, 0, imageBytes.size
        )

        // Resize
        val ratio = maxWidth.toFloat() / originalBitmap.width
        val targetHeight = (originalBitmap.height * ratio).roundToInt()

        val resizedBitmap = originalBitmap.scale(maxWidth, targetHeight)

        // Compress
        val outputStream = ByteArrayOutputStream()
        resizedBitmap.compress(
            Bitmap.CompressFormat.JPEG,
            quality,
            outputStream
        )

        originalBitmap.recycle()
        resizedBitmap.recycle()

        return outputStream.toByteArray()
    }
}
