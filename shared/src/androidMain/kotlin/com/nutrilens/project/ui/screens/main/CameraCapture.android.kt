package com.nutrilens.project.ui.screens.main

import android.Manifest
import android.os.Build
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.content.PermissionChecker
import androidx.lifecycle.compose.LocalLifecycleOwner
import java.io.File

@Composable
actual fun rememberCameraController(
    onPhotoCaptured: (ByteArray) -> Unit,
    onError: (String) -> Unit
): CameraController {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val imageCapture = remember {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .build()
    }

    val hasCameraPermission = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PermissionChecker.checkSelfPermission(
                context, Manifest.permission.CAMERA
            ) == PermissionChecker.PERMISSION_GRANTED
        } else true
    }

    val view: @Composable (Modifier) -> Unit = { modifier ->
        if (!hasCameraPermission) {
            Box(
                modifier = modifier.fillMaxSize().background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                Text("Permiso de cámara requerido", color = Color.White)
            }
        } else {
            AndroidView(
                modifier = modifier,
                factory = { ctx ->
                    val previewView = PreviewView(ctx).apply {
                        scaleType = PreviewView.ScaleType.FILL_CENTER
                    }
                    val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                    val executor = ContextCompat.getMainExecutor(ctx)
                    cameraProviderFuture.addListener({
                        val cameraProvider = cameraProviderFuture.get()
                        val preview = Preview.Builder().build().also {
                            it.setSurfaceProvider(previewView.surfaceProvider)
                        }
                        try {
                            cameraProvider.unbindAll()
                            cameraProvider.bindToLifecycle(
                                lifecycleOwner,
                                CameraSelector.DEFAULT_BACK_CAMERA,
                                preview,
                                imageCapture
                            )
                        } catch (e: Exception) {
                            onError(e.message ?: "Error al iniciar la cámara")
                        }
                    }, executor)
                    previewView
                }
            )
        }
    }

    val capture: () -> Unit = {
        if (!hasCameraPermission) {
            onError("Permiso de cámara no concedido")
        } else {
        val photoFile = File.createTempFile("capture_", ".jpg", context.cacheDir)
        val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()
        val executor = ContextCompat.getMainExecutor(context)
        imageCapture.takePicture(
            outputOptions, executor,
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                    try {
                        val bytes = photoFile.readBytes()
                        photoFile.delete()
                        onPhotoCaptured(bytes)
                    } catch (e: Exception) {
                        onError(e.message ?: "Error al leer la foto")
                    }
                }

                override fun onError(exception: ImageCaptureException) {
                    onError(exception.message ?: "Error al capturar")
                }
            }
        )
        }
    }

    return CameraController(view, capture)
}
