package com.dojoflow.app.data.repository

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.util.UUID

class PhotoStorageHelper(private val context: Context) {

    private fun photoDir(): File {
        val dir = File(context.filesDir, "exercise_photos")
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }

    fun createCameraOutputUri(): Uri {
        val file = File(photoDir(), "cam_${UUID.randomUUID()}.jpg")
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }

    fun persistPickedImage(sourceUri: Uri): String? {
        return runCatching {
            val destFile = File(photoDir(), "img_${UUID.randomUUID()}.jpg")
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                destFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: return null
            Uri.fromFile(destFile).toString()
        }.getOrNull()
    }

    fun deletePhotoIfInternal(uriString: String?) {
        if (uriString.isNullOrBlank()) return
        runCatching {
            val uri = Uri.parse(uriString)
            if (uri.scheme == "file") {
                val file = File(uri.path ?: return@runCatching)
                if (file.exists() && file.parentFile?.name == "exercise_photos") {
                    file.delete()
                }
            }
        }
    }
}
