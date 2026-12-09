package com.example.zonaabsensi.util

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

object BuktiImageStore {
    fun copyToInternal(context: Context, source: Uri): String? {
        return try {
            val dir = File(context.filesDir, "bukti_izin").apply { mkdirs() }
            val target = File(dir, "bukti_${UUID.randomUUID()}.jpg")
            context.contentResolver.openInputStream(source)?.use { input ->
                FileOutputStream(target).use { output -> input.copyTo(output) }
            } ?: return null
            target.absolutePath
        } catch (_: Exception) {
            null
        }
    }
}
