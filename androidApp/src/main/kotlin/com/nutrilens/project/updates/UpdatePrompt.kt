package com.nutrilens.project.updates

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.SystemClock
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.roundToInt

@Composable
internal fun UpdatePrompt() {
    val context = LocalContext.current
    val updater = remember(context) { AppUpdater(context.applicationContext) }
    val scope = rememberCoroutineScope()
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var offeredRelease by remember { mutableStateOf<GitHubRelease?>(null) }
    var downloadedApk by remember { mutableStateOf<File?>(null) }
    var downloading by remember { mutableStateOf<Job?>(null) }
    var progress by remember { mutableFloatStateOf(0f) }
    var error by remember { mutableStateOf<String?>(null) }

    fun canInstall(): Boolean = Build.VERSION.SDK_INT < 26 || context.packageManager.canRequestPackageInstalls()

    fun openInstaller() {
        val apk = downloadedApk?.takeIf(File::isFile)
        if (apk == null) {
            downloadedApk = null
            error = "El archivo ya no está disponible. Descárgalo de nuevo."
            return
        }
        try {
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.updates", apk)
            val intent = Intent(Intent.ACTION_VIEW)
                .setDataAndType(uri, "application/vnd.android.package-archive")
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            intent.clipData = ClipData.newRawUri("NutriLens", uri)
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            error = "Android no pudo abrir el instalador."
        } catch (_: SecurityException) {
            error = "Android no permitió abrir el instalador."
        }
    }

    val settings = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        if (canInstall()) openInstaller()
        else error = "Activa el permiso de instalación de NutriLens para continuar."
    }

    fun requestInstall() {
        error = null
        if (canInstall()) {
            openInstaller()
        } else {
            try {
                settings.launch(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:${context.packageName}")))
            } catch (_: ActivityNotFoundException) {
                error = "Abre los ajustes de Android y permite instalar aplicaciones desde NutriLens."
            }
        }
    }

    DisposableEffect(lifecycle, updater) {
        var lastCheck: Long? = null
        var check: Job? = null
        val observer = LifecycleEventObserver { _, event ->
            val now = SystemClock.elapsedRealtime()
            val shouldCheck = lastCheck?.let { now - it >= 30 * 60_000L } ?: true
            if (event == Lifecycle.Event.ON_START && offeredRelease == null && shouldCheck) {
                lastCheck = now
                check = scope.launch {
                    try {
                        offeredRelease = updater.check()
                    } catch (exception: CancellationException) {
                        throw exception
                    } catch (_: Exception) {
                        // A network failure must not block the app.
                    }
                }
            }
        }
        lifecycle.addObserver(observer)
        onDispose {
            lifecycle.removeObserver(observer)
            check?.cancel()
        }
    }

    val release = offeredRelease ?: return
    AlertDialog(
        onDismissRequest = { if (downloading == null) offeredRelease = null },
        title = { Text("Actualización disponible") },
        text = {
            Column {
                Text("NutriLens ${release.version} está disponible en GitHub.")
                if (downloading != null) {
                    Spacer(Modifier.height(12.dp))
                    LinearProgressIndicator(progress = { progress })
                    Text("Descargando… ${(progress * 100).roundToInt()} %")
                }
                error?.let {
                    Spacer(Modifier.height(12.dp))
                    Text(it)
                }
            }
        },
        confirmButton = {
            if (downloading == null) {
                TextButton(onClick = {
                    if (downloadedApk != null) {
                        requestInstall()
                    } else {
                        error = null
                        progress = 0f
                        downloading = scope.launch {
                            try {
                                downloadedApk = updater.download(release) { percent ->
                                    withContext(Dispatchers.Main) { progress = percent }
                                }
                                requestInstall()
                            } catch (exception: CancellationException) {
                                throw exception
                            } catch (exception: InvalidUpdate) {
                                error = exception.message
                            } catch (_: Exception) {
                                error = "No pudimos descargar la actualización. Inténtalo de nuevo."
                            } finally {
                                downloading = null
                            }
                        }
                    }
                }) { Text(if (downloadedApk == null) "Descargar e instalar" else "Instalar") }
            }
        },
        dismissButton = {
            TextButton(onClick = {
                val job = downloading
                if (job != null) job.cancel() else offeredRelease = null
            }) { Text(if (downloading == null) "Después" else "Cancelar") }
        },
    )
}
