package com.kelompok.digitalsafe.ui.common

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.ByteArrayOutputStream

fun uriToJpegBytes(context: Context, uri: Uri, maxSize: Int = 1280): ByteArray? {
    val input = context.contentResolver.openInputStream(uri) ?: return null
    val bitmap = input.use { BitmapFactory.decodeStream(it) } ?: return null

    val longest = maxOf(bitmap.width, bitmap.height)
    val scale = minOf(1f, maxSize.toFloat() / longest)
    val finalBitmap = if (scale < 1f) {
        Bitmap.createScaledBitmap(
            bitmap,
            (bitmap.width * scale).toInt(),
            (bitmap.height * scale).toInt(),
            true
        )
    } else bitmap

    val out = ByteArrayOutputStream()
    finalBitmap.compress(Bitmap.CompressFormat.JPEG, 85, out)
    return out.toByteArray()
}
