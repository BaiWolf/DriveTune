package com.dd3boh.outertune.utils

import org.junit.Assert.*
import org.junit.Test

class DriveTuneReleaseSourceTest {
    private val tag = "v6.0.107.1"
    private val asset = "DriveTune-6.0.107.1-core-release-80701.apk"
    private val url = "${DriveTuneReleaseSource.REPOSITORY}/releases/download/$tag/$asset"

    @Test fun `accepts only the fork release and core asset`() {
        assertTrue(DriveTuneReleaseSource.releasePage("${DriveTuneReleaseSource.REPOSITORY}/releases/tag/$tag"))
        assertTrue(DriveTuneReleaseSource.assetUrl(url, asset))
        assertEquals(80701, DriveTuneReleaseSource.assetCode(asset))
        assertTrue(DriveTuneReleaseSource.isInstalledVariant("com.kugou.android.lite"))
        assertFalse(DriveTuneReleaseSource.isInstalledVariant("com.kugou.android.lite.debug"))
    }

    @Test fun `next stable release is valid both online and in the offline cache`() {
        val page = "${DriveTuneReleaseSource.REPOSITORY}/releases/tag/v6.0.108.1"
        val name = "DriveTune-6.0.108.1-core-release-80801.apk"
        val apk = "${DriveTuneReleaseSource.REPOSITORY}/releases/download/v6.0.108.1/$name"
        val candidate = UpdateChecker.Update(80801, "6.0.108.1", page, apk, 1000L, "")
        assertEquals(80801, DriveTuneReleaseSource.assetCode(name))
        assertTrue(DriveTuneReleaseSource.releasePage(page))
        assertTrue(DriveTuneReleaseSource.assetUrl(apk, name))
        assertTrue(whereOursAre(candidate, DriveTuneReleaseSource.REPOSITORY + "/releases", null))
        assertFalse(whereOursAre(candidate.copy(downloadUrl = "https://example.org/$name"),
            DriveTuneReleaseSource.REPOSITORY + "/releases", null))
    }

    @Test fun `rejects upstream other packages and spoofed hosts`() {
        assertFalse(DriveTuneReleaseSource.assetUrl(url.replace("BaiWolf/DriveTune", "ItzSkyeYT/InterTune")))
        assertFalse(DriveTuneReleaseSource.assetUrl(url.replace("github.com", "github.com.example.org")))
        assertFalse(DriveTuneReleaseSource.assetUrl(url.replace("https", "http")))
        assertFalse(DriveTuneReleaseSource.assetUrl(url.replace("github.com/", "github.com@example.org/")))
        assertFalse(DriveTuneReleaseSource.assetUrl(url.replace("core-release", "full-release")))
        assertFalse(DriveTuneReleaseSource.assetUrl(url, "some-other.apk"))
        assertFalse(DriveTuneReleaseSource.releasePage("https://github.com/ItzSkyeYT/InterTune/releases/tag/v0.13.6"))
        assertNull(DriveTuneReleaseSource.assetCode("InterTune-0.13.6-core-release-107.apk"))
    }
}
