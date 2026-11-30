package com.nutrilens.project.updates

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import java.net.URI

private val apkName = Regex("""NutriLens[.-](\d{1,6})\.(\d{1,6})(?:\.(\d{1,6}))?\.apk""", RegexOption.IGNORE_CASE)
private val versionName = Regex("""(\d{1,6})(?:\.(\d{1,6}))?(?:\.(\d{1,6}))?""")
private val sha256 = Regex("[a-fA-F0-9]{64}")
private val safeTag = Regex("[A-Za-z0-9._-]+")

internal const val UPDATE_REPOSITORY = "Sebitoshi/NutriLens"
internal const val MAX_APK_BYTES = 150L * 1024 * 1024

internal data class GitHubRelease(
    val version: String,
    val url: URI,
    val size: Long,
    val sha256: String,
)

internal fun findUpdate(json: String, installedVersion: String): GitHubRelease? {
    val installed = versionName.matchEntire(installedVersion)?.versionCode() ?: return null
    val release = Json.parseToJsonElement(json).jsonObject
    if (release["draft"]?.jsonPrimitive?.booleanOrNull != false ||
        release["prerelease"]?.jsonPrimitive?.booleanOrNull != false
    ) return null

    val tag = release.string("tag_name")?.takeIf(safeTag::matches) ?: return null
    return release["assets"]?.jsonArray.orEmpty().mapNotNull { element ->
        val asset = element.jsonObject
        val name = asset.string("name") ?: return@mapNotNull null
        val version = apkName.matchEntire(name) ?: return@mapNotNull null
        val minimum = version.versionCode()
        if (minimum <= installed || asset.string("state") != "uploaded") return@mapNotNull null
        val size = asset["size"]?.jsonPrimitive?.longOrNull?.takeIf { it in 1..MAX_APK_BYTES }
            ?: return@mapNotNull null
        val digest = asset.string("digest")?.takeIf { it.startsWith("sha256:") }
            ?.removePrefix("sha256:")?.takeIf(sha256::matches) ?: return@mapNotNull null
        val url = "https://github.com/$UPDATE_REPOSITORY/releases/download/$tag/$name"
        if (asset.string("browser_download_url") != url) return@mapNotNull null
        minimum to GitHubRelease(version.groupValues.drop(1).filter(String::isNotEmpty).joinToString("."),
            URI(url), size, digest.lowercase())
    }.maxByOrNull { it.first }?.second
}

private fun JsonObject.string(key: String): String? = this[key]?.jsonPrimitive?.let {
    if (it.isString) it.content else null
}

private fun MatchResult.versionCode(): Long = groupValues.drop(1).fold(0L) { code, part ->
    code * 1_000_000 + (part.toLongOrNull() ?: 0)
}
