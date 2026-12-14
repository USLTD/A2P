package io.github.usltd.a2p

import io.github.usltd.a2p.core.update.*
import org.junit.Assert.*
import org.junit.Test

class UpdatePolicyTest {
    private val digest = "a".repeat(64)
    private fun release(code: Int, pre: Boolean, draft: Boolean = false): GitHubRelease {
        val tag = "v$code"
        val prefix = "https://github.com/USLTD/A2P/releases/download/$tag/"
        val apk = if (pre) "A2P-debug.apk" else "A2P.apk"
        return GitHubRelease(tag, pre, draft, null, listOf(
            ReleaseAsset("update-$code.json", 250, prefix + "update-$code.json"),
            ReleaseAsset(apk, 1024, prefix + apk, "sha256:$digest")
        ))
    }
    @Test fun stableIgnoresDevelopmentAndDrafts() {
        val releases = listOf(release(9, true), release(8, false, true), release(7, false), release(6, false))
        assertEquals(listOf(7L, 6L), UpdatePolicy.candidates(releases, UpdateChannel.STABLE, 5).map { it.versionCode })
    }
    @Test fun developmentSelectsHighestCodeAndRejectsDowngrades() {
        val releases = listOf(release(7, false), release(9, true), release(4, false))
        assertEquals(listOf(9L, 7L), UpdatePolicy.candidates(releases, UpdateChannel.DEVELOPMENT, 5).map { it.versionCode })
        assertTrue(UpdatePolicy.candidates(releases, UpdateChannel.DEVELOPMENT, 9).isEmpty())
    }
    @Test fun rejectsExternalAssetUrls() {
        val release = release(9, true)
        val corrupt = release.copy(assets = release.assets.map { it.copy(url = "https://example.com/${it.name}") })
        assertTrue(UpdatePolicy.candidates(listOf(corrupt), UpdateChannel.DEVELOPMENT, 5).isEmpty())
    }
    @Test fun validatesMetadataAndDigest() {
        val candidate = UpdatePolicy.candidates(listOf(release(9, true)), UpdateChannel.DEVELOPMENT, 5).single()
        val manifest = UpdateManifest(1, UpdatePolicy.PACKAGE, 9, "1.1.0", "development", 36, "A2P-debug.apk", 1024, digest)
        assertTrue(UpdatePolicy.validate(candidate, manifest))
        assertFalse(UpdatePolicy.validate(candidate, manifest.copy(packageName = "other.app")))
        assertFalse(UpdatePolicy.validate(candidate, manifest.copy(sha256 = "b".repeat(64))))
        assertFalse(UpdatePolicy.validate(candidate, manifest.copy(versionCode = 8)))
    }
}

