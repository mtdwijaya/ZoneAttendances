package com.example.zonaabsensi.util

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

object AppImageStore {
    fun copyToInternal(
        context: Context,
        source: Uri,
        folder: String = "images"
    ): String? {
        return try {
            val dir = File(context.filesDir, folder).apply { mkdirs() }
            val target = File(dir, "img_${UUID.randomUUID()}.jpg")
            context.contentResolver.openInputStream(source)?.use { input ->
                FileOutputStream(target).use { output -> input.copyTo(output) }
            } ?: return null
            target.absolutePath
        } catch (_: Exception) {
            null
        }
    }
}
