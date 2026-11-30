package com.nutrilens.project.updates

import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI
import java.security.MessageDigest

class UpdateFileProvider : FileProvider()

internal class AppUpdater(private val context: Context) {
    private val installed by lazy {
        @Suppress("DEPRECATION")
        context.packageManager.getPackageInfo(context.packageName, signingFlags)
    }
    private val directory get() = File(context.cacheDir, "app-updates")

    suspend fun check(): GitHubRelease? = withContext(Dispatchers.IO) {
        val url = URI("https://api.github.com/repos/$UPDATE_REPOSITORY/releases/latest")
        val connection = connect(url)
        try {
            when (connection.responseCode) {
                404 -> null
                HttpURLConnection.HTTP_OK -> {
                    val bytes = connection.inputStream.use { it.readNBytesBounded(1024 * 1024) }
                    findUpdate(bytes.toString(Charsets.UTF_8), installed.versionName.orEmpty())
                }
                else -> throw IOException("GitHub devolvió HTTP ${connection.responseCode}")
            }
        } finally {
            connection.disconnect()
        }
    }

    suspend fun download(release: GitHubRelease, onProgress: suspend (Float) -> Unit): File =
        withContext(Dispatchers.IO) {
            val staging = File(context.cacheDir, "app-update-staging").apply { mkdirs() }
            val temporary = File.createTempFile("nutrilens-", ".apk", staging)
            try {
                val connection = connectDownload(release.url)
                val digest = MessageDigest.getInstance("SHA-256")
                var received = 0L
                try {
                    connection.inputStream.use { input ->
                        temporary.outputStream().buffered().use { output ->
                            val buffer = ByteArray(64 * 1024)
                            var reported = -1
                            while (true) {
                                ensureActive()
                                val count = input.read(buffer)
                                if (count == -1) break
                                received += count
                                if (received > release.size) throw IOException("Tamaño del APK incorrecto")
                                digest.update(buffer, 0, count)
                                output.write(buffer, 0, count)
                                val percent = (100 * received / release.size).toInt()
                                if (percent != reported) {
                                    onProgress(percent / 100f)
                                    reported = percent
                                }
                            }
                        }
                    }
                } finally {
                    connection.disconnect()
                }

                val hash = digest.digest().joinToString("") { "%02x".format(it) }
                if (received != release.size || hash != release.sha256) {
                    throw InvalidUpdate("El APK descargado no coincide con el archivo publicado.")
                }
                validateApk(temporary)

                directory.mkdirs()
                val verified = File(directory, "NutriLens.apk")
                if (!temporary.renameTo(verified)) throw IOException("No se pudo guardar el APK")
                verified
            } finally {
                temporary.delete()
            }
        }

    private fun validateApk(file: File) {
        @Suppress("DEPRECATION")
        val apk = context.packageManager.getPackageArchiveInfo(file.absolutePath, signingFlags)
            ?: throw InvalidUpdate("El archivo no es un APK válido.")
        if (apk.packageName != installed.packageName) {
            throw InvalidUpdate("El APK corresponde a otra aplicación.")
        }
        if (apk.signers().isEmpty() || apk.signers() != installed.signers()) {
            throw InvalidUpdate("El APK usa una firma distinta a la de tu instalación.")
        }
        if (apk.buildNumber() <= installed.buildNumber()) {
            throw InvalidUpdate("El APK publicado necesita un código de versión mayor.")
        }
        if (apk.applicationInfo?.minSdkVersion?.let { it > Build.VERSION.SDK_INT } == true) {
            throw InvalidUpdate("Esta versión requiere un Android más reciente.")
        }
    }

    private fun connectDownload(initial: URI): HttpURLConnection {
        var url = initial
        repeat(5) {
            if (url.scheme != "https" || url.host !in downloadHosts ||
                url.userInfo != null || url.port !in listOf(-1, 443)
            ) throw IOException("Destino de descarga no permitido")
            val connection = connect(url)
            try {
                val status = connection.responseCode
                if (status == HttpURLConnection.HTTP_OK) return connection
                if (status !in setOf(301, 302, 303, 307, 308)) throw IOException("HTTP $status")
                val location = connection.getHeaderField("Location")
                    ?: throw IOException("Redirección sin destino")
                url = url.resolve(location)
            } catch (exception: Exception) {
                connection.disconnect()
                throw exception
            }
            connection.disconnect()
        }
        throw IOException("Demasiadas redirecciones")
    }

    private fun connect(url: URI) = (url.toURL().openConnection() as HttpURLConnection).apply {
        instanceFollowRedirects = false
        connectTimeout = 10_000
        readTimeout = 20_000
        setRequestProperty("User-Agent", "NutriLens-Android")
        if (url.host == "api.github.com") setRequestProperty("Accept", "application/vnd.github+json")
    }

    private val signingFlags: Int
        @Suppress("DEPRECATION") get() = if (Build.VERSION.SDK_INT >= 28)
            PackageManager.GET_SIGNING_CERTIFICATES else PackageManager.GET_SIGNATURES

    @Suppress("DEPRECATION")
    private fun PackageInfo.signers() = if (Build.VERSION.SDK_INT >= 28) {
        signingInfo?.apkContentsSigners?.toSet().orEmpty()
    } else {
        signatures?.toSet().orEmpty()
    }

    @Suppress("DEPRECATION")
    private fun PackageInfo.buildNumber() = if (Build.VERSION.SDK_INT >= 28)
        longVersionCode else versionCode.toLong()

    private fun java.io.InputStream.readNBytesBounded(limit: Int): ByteArray {
        val output = java.io.ByteArrayOutputStream()
        val buffer = ByteArray(8 * 1024)
        var count = read(buffer)
        while (count != -1) {
            if (output.size() + count > limit) throw IOException("Respuesta de GitHub demasiado grande")
            output.write(buffer, 0, count)
            count = read(buffer)
        }
        return output.toByteArray()
    }

    private companion object {
        val downloadHosts = setOf("github.com", "release-assets.githubusercontent.com", "objects.githubusercontent.com")
    }
}

internal class InvalidUpdate(message: String) : IOException(message)
