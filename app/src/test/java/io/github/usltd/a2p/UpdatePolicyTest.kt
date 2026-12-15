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
    private fun fixed(code: Int, pre: Boolean): GitHubRelease {
        val old = release(code, pre)
        return old.copy(assets = old.assets.map {
            if (it.name.startsWith("update-")) it.copy(name = "update.json", url = it.url.substringBeforeLast('/') + "/update.json") else it
        })
    }

    private fun manifest(code: Long, pre: Boolean) = UpdateManifest(
        1, UpdatePolicy.PACKAGE, code, "1.1.0", if (pre) "development" else "stable",
        36, if (pre) "A2P-debug.apk" else "A2P.apk", 1024, digest
    )

    @Test fun fixedSidecarUsesValidatedManifestCode() {
        val releases = listOf(fixed(12, true), release(9, false), fixed(7, true))
        val candidates = UpdatePolicy.candidates(releases, UpdateChannel.DEVELOPMENT, 8)
        assertEquals(3, candidates.size)
        val updates = candidates.mapNotNull { candidate ->
            val code = candidate.release.tag.removePrefix("v").toLong()
            val meta = manifest(code, candidate.release.prerelease)
            assertTrue(UpdatePolicy.validate(candidate, meta))
            if (UpdatePolicy.newerThan(meta, 8)) AvailableUpdate(meta, candidate.apk, "") else null
        }
        assertEquals(12L, UpdatePolicy.best(updates)?.manifest?.versionCode)
        assertFalse(UpdatePolicy.newerThan(manifest(8, true), 8))
        assertFalse(UpdatePolicy.newerThan(manifest(7, true), 8))
        assertFalse(UpdatePolicy.newerThan(manifest(2_100_000_001, true), 8))
        assertEquals(UpdateChannel.STABLE.wireName, UpdatePolicy.best(listOf(
            AvailableUpdate(manifest(12, true), candidates.first { it.release.prerelease }.apk, ""),
            AvailableUpdate(manifest(12, false), candidates.first { !it.release.prerelease }.apk, "")
        ))?.manifest?.channel)
    }

    @Test fun canonicalSidecarPreferredAndAmbiguityRejected() {
        val fixed = fixed(9, true)
        val legacy = release(9, true).assets.first()
        val both = fixed.copy(assets = fixed.assets + legacy)
        val candidate = UpdatePolicy.candidates(listOf(both), UpdateChannel.DEVELOPMENT, 5).single()
        assertEquals("update.json", candidate.metadata.name)
        assertNull(candidate.versionCode)
        assertTrue(UpdatePolicy.validate(candidate, manifest(9, true)))
        assertFalse(UpdatePolicy.validate(candidate, manifest(0, true)))
        assertFalse(UpdatePolicy.validate(candidate, manifest(2_100_000_001, true)))
        val duplicate = fixed.copy(assets = fixed.assets + candidate.metadata)
        assertTrue(UpdatePolicy.candidates(listOf(duplicate), UpdateChannel.DEVELOPMENT, 5).isEmpty())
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

