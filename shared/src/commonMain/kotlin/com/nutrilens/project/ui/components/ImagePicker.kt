package com.nutrilens.project.ui.components

import androidx.compose.runtime.Composable

@Composable
expect fun rememberGalleryImagePicker(
    onImagePicked: (ByteArray) -> Unit
): () -> Unit
