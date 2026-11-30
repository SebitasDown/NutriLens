package com.nutrilens.project.updates

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GitHubReleaseTest {
    @Test
    fun findsPublishedApkWithTheExistingGitHubNamingConvention() {
        val result = findUpdate(release(asset("NutriLens.1.1.0.apk")), "1.0")

        assertEquals("1.1.0", result?.version)
        assertEquals("https://github.com/$UPDATE_REPOSITORY/releases/download/NutriLens/NutriLens.1.1.0.apk",
            result?.url.toString())
    }

    @Test
    fun comparesVersionsNumericallyAndChoosesNewestCompatibleAsset() {
        val assets = listOf(asset("NutriLens-1.10.0.apk"), asset("NutriLens-1.9.1.apk"))

        assertEquals("1.10.0", findUpdate(release(*assets.toTypedArray()), "1.9.0")?.version)
        assertNull(findUpdate(release(*assets.toTypedArray()), "1.10"))
    }

    @Test
    fun rejectsDraftsAndPrereleases() {
        val apk = asset("NutriLens-2.0.0.apk")

        assertNull(findUpdate(release(apk, prerelease = true), "1.0"))
        assertNull(findUpdate(release(apk, draft = true), "1.0"))
    }

    @Test
    fun requiresAnOfficialUploadedAssetWithAValidDigestAndSize() {
        val name = "NutriLens-2.0.0.apk"
        val assets = listOf(
            asset(name, url = "https://example.invalid/$name"),
            asset(name, digest = "sha256:invalid"),
            asset(name, state = "new"),
            asset(name, size = MAX_APK_BYTES + 1),
        )

        assertNull(findUpdate(release(*assets.toTypedArray()), "1.0"))
    }

    private fun release(vararg assets: String, prerelease: Boolean = false, draft: Boolean = false) =
        """{"draft":$draft,"prerelease":$prerelease,"tag_name":"NutriLens","assets":[${assets.joinToString()}]}"""

    private fun asset(
        name: String,
        url: String = "https://github.com/$UPDATE_REPOSITORY/releases/download/NutriLens/$name",
        digest: String = "sha256:${"a".repeat(64)}",
        size: Long = 1024,
        state: String = "uploaded",
    ) = """{"name":"$name","state":"$state","size":$size,"digest":"$digest","browser_download_url":"$url"}"""
}
