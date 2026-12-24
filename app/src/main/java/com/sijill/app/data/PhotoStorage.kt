package com.sijill.app.data

import android.content.Context
import android.net.Uri
import java.io.File
import java.util.UUID

object PhotoStorage {
    private const val PHOTOS_DIR = "photos"

    fun copyUriToInternalStorage(context: Context, uri: Uri): String? {
        return try {
            val dir = File(context.filesDir, PHOTOS_DIR).apply { mkdirs() }
            val fileName = "person_${UUID.randomUUID()}.jpg"
            val destFile = File(dir, fileName)
            context.contentResolver.openInputStream(uri)?.use { input ->
                destFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            destFile.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun deletePhoto(path: String?) {
        if (path.isNullOrBlank()) return
        try {
            val file = File(path)
            if (file.exists()) {
                file.delete()
            }
        } catch (_: Exception) {
        }
    }
}
