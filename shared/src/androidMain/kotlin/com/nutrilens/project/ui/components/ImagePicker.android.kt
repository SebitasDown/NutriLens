package com.nutrilens.project.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import java.io.ByteArrayOutputStream

@Composable
actual fun rememberGalleryImagePicker(
    onImagePicked: (ByteArray) -> Unit
): () -> Unit {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            try {
                val inputStream = context.contentResolver.openInputStream(it)
                val bytes = inputStream?.use { stream ->
                    val baos = ByteArrayOutputStream()
                    stream.copyTo(baos)
                    baos.toByteArray()
                }
                if (bytes != null) onImagePicked(bytes)
            } catch (_: Exception) { }
        }
    }
    return remember { { launcher.launch("image/*") } }
}
