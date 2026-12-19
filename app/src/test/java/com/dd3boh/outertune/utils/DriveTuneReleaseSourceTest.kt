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
