package io.github.usltd.a2p.core.update

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

internal enum class UpdateChannel(val wireName: String) {
    STABLE("stable"),
    DEVELOPMENT("development");

    fun accepts(channel: UpdateChannel) = this == DEVELOPMENT || channel == STABLE
}

@Serializable
internal data class UpdateManifest(
    val schema: Int,
    val packageName: String,
    val versionCode: Long,
    val versionName: String,
    val channel: String,
    val minSdk: Int,
    val apk: String,
    val size: Long,
    val sha256: String,
)

@Serializable
internal data class ReleaseAsset(
    val name: String,
    val size: Long,
    @SerialName("browser_download_url") val url: String,
    val digest: String? = null,
)

@Serializable
internal data class GitHubRelease(
    @SerialName("tag_name") val tag: String,
    val prerelease: Boolean,
    val draft: Boolean,
    val body: String? = null,
    val assets: List<ReleaseAsset>,
)

internal data class UpdateCandidate(
    val versionCode: Long?,
    val channel: UpdateChannel,
    val release: GitHubRelease,
    val metadata: ReleaseAsset,
    val apk: ReleaseAsset,
)

internal data class AvailableUpdate(
    val manifest: UpdateManifest,
    val asset: ReleaseAsset,
    val notes: String,
)

internal object UpdatePolicy {
    const val PACKAGE = "io.github.usltd.a2p"
    const val MAX_APK_BYTES = 150L * 1024 * 1024
    private val metadataName = Regex("update-([1-9][0-9]{0,9})\\.json")
    private val hash = Regex("[0-9a-f]{64}")
    private val safeTag = Regex("[A-Za-z0-9._-]{1,100}")

    fun candidates(releases: List<GitHubRelease>, channel: UpdateChannel, installed: Long): List<UpdateCandidate> =
        releases.mapNotNull { release ->
            if (release.draft || !safeTag.matches(release.tag)) return@mapNotNull null
            val type = if (release.prerelease) UpdateChannel.DEVELOPMENT else UpdateChannel.STABLE
            if (!channel.accepts(type)) return@mapNotNull null
            val canonical = release.assets.filter { it.name == "update.json" }
            if (canonical.size > 1) return@mapNotNull null
            val metadata = canonical.singleOrNull()
                ?: release.assets.filter { metadataName.matches(it.name) }.singleOrNull()
                ?: return@mapNotNull null
            val code = metadataName.matchEntire(metadata.name)?.groupValues?.get(1)?.toLongOrNull()
            if (metadata.name != "update.json" && code == null) return@mapNotNull null
            if ((code != null && (code <= installed || code > 2_100_000_000L)) || metadata.size !in 1..65536L) return@mapNotNull null
            val apkName = if (type == UpdateChannel.STABLE) "A2P.apk" else "A2P-debug.apk"
            val apk = release.assets.singleOrNull { it.name == apkName } ?: return@mapNotNull null
            if (apk.size !in 1..MAX_APK_BYTES) return@mapNotNull null
            val prefix = "https://github.com/USLTD/A2P/releases/download/${release.tag}/"
            if (metadata.url != prefix + metadata.name || apk.url != prefix + apk.name) return@mapNotNull null
            UpdateCandidate(code, type, release, metadata, apk)
        }.sortedWith(compareByDescending<UpdateCandidate> { it.versionCode }.thenBy { it.channel.ordinal })

    /** Fixed-name metadata must be read before its version can be compared. */
    fun newerThan(manifest: UpdateManifest, installed: Long): Boolean =
        manifest.versionCode > installed && manifest.versionCode <= 2_100_000_000L

    fun best(updates: List<AvailableUpdate>): AvailableUpdate? =
        updates.maxWithOrNull(compareBy<AvailableUpdate> { it.manifest.versionCode }
            .thenBy { if (it.manifest.channel == UpdateChannel.STABLE.wireName) 1 else 0 })

    fun validate(candidate: UpdateCandidate, manifest: UpdateManifest): Boolean =
        manifest.schema == 1 && manifest.packageName == PACKAGE &&
            manifest.versionCode in 1..2_100_000_000L &&
            (candidate.versionCode == null || manifest.versionCode == candidate.versionCode) &&
            manifest.versionName.isNotBlank() && manifest.versionName.length <= 100 &&
            manifest.channel == candidate.channel.wireName &&
            manifest.minSdk > 0 && manifest.apk == candidate.apk.name &&
            manifest.size == candidate.apk.size && hash.matches(manifest.sha256) &&
            (candidate.apk.digest == null || candidate.apk.digest == "sha256:${manifest.sha256}")
}
