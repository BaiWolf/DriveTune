package com.dd3boh.outertune.utils

import java.net.URI

/** The only release feed for this independent CarWith compatibility build. */
internal object DriveTuneReleaseSource {
    const val PACKAGE = "com.kugou.android.lite"
    const val REPOSITORY = "https://github.com/BaiWolf/DriveTune"
    const val API = "https://api.github.com/repos/BaiWolf/DriveTune/releases/latest"
    private const val RELEASE_PATH = "/BaiWolf/DriveTune/releases/"
    private val assetPattern = Regex("""^DriveTune-\d+\.\d+\.\d+\.\d+-core-release-(\d+)\.apk$""")

    fun isInstalledVariant(packageName: String) = packageName == PACKAGE

    fun assetCode(name: String): Int? =
        assetPattern.matchEntire(name)?.groupValues?.get(1)?.toIntOrNull()?.takeIf { it > 0 }

    private fun githubUri(url: String): URI? = runCatching { URI(url) }.getOrNull()
        ?.takeIf { it.scheme == "https" && it.host.equals("github.com", ignoreCase = true) && it.port == -1 && it.userInfo == null && it.query == null && it.fragment == null }

    fun releasePage(url: String): Boolean = githubUri(url)?.path?.let {
        it.startsWith("${RELEASE_PATH}tag/") && it.removePrefix("${RELEASE_PATH}tag/").matches(Regex("""v\d+\.\d+\.\d+\.\d+"""))
    } ?: false

    fun assetUrl(url: String, expectedName: String? = null): Boolean {
        val path = githubUri(url)?.path ?: return false
        if (!path.startsWith("${RELEASE_PATH}download/")) return false
        val parts = path.removePrefix("${RELEASE_PATH}download/").split('/')
        if (parts.size != 2 || !parts[0].matches(Regex("""v\d+\.\d+\.\d+\.\d+"""))) return false
        val name = parts[1]
        return assetCode(name) != null && (expectedName == null || name == expectedName)
    }
}
