package io.github.usltd.a2p.data.update

import androidx.annotation.WorkerThread
import io.github.usltd.a2p.BuildConfig
import io.github.usltd.a2p.core.update.*
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.serialization.json.Json
import java.io.ByteArrayOutputStream
import java.io.File
import java.net.URI
import java.security.MessageDigest
import javax.inject.Inject
import javax.inject.Singleton
import javax.net.ssl.HttpsURLConnection

@Singleton
internal class GitHubReleaseService @Inject constructor() {
    private val json = Json { ignoreUnknownKeys = true }
    private val api = "https://api.github.com/repos/USLTD/A2P/releases"
    private val trustedHosts = setOf("api.github.com", "github.com", "release-assets.githubusercontent.com", "objects.githubusercontent.com")

    @WorkerThread
    suspend fun find(channel: UpdateChannel, installed: Long, sdk: Int): AvailableUpdate? {
        val releases = mutableListOf<GitHubRelease>()
        // Keep stable discoverable even when many development releases have been published.
        val latest = read("$api/latest", 512 * 1024, allow404 = true)
        if (latest != null) releases += json.decodeFromString<GitHubRelease>(latest)
        if (channel == UpdateChannel.DEVELOPMENT) {
            val listing = requireNotNull(read("$api?per_page=100", 8 * 1024 * 1024))
            releases += json.decodeFromString<List<GitHubRelease>>(listing)
        }
        // A fixed sidecar name no longer exposes the versionCode. Compare
        // validated manifest codes, not GitHub publication dates or tag strings.
        val updates = mutableListOf<AvailableUpdate>()
        for (candidate in UpdatePolicy.candidates(releases.distinctBy { it.tag }, channel, installed)) {
            currentCoroutineContext().ensureActive()
            val raw = requireNotNull(read(candidate.metadata.url, 65536))
            val manifest = json.decodeFromString<UpdateManifest>(raw)
            check(UpdatePolicy.validate(candidate, manifest)) { "Invalid update metadata" }
            if (!UpdatePolicy.newerThan(manifest, installed) || manifest.minSdk > sdk) continue
            updates += AvailableUpdate(manifest, candidate.apk, candidate.release.body.orEmpty().take(12000))
        }
        return UpdatePolicy.best(updates)
    }

    private fun connect(url: String): HttpsURLConnection? {
        var uri = URI(url)
        repeat(6) {
            check(uri.scheme == "https" && uri.host in trustedHosts && uri.userInfo == null &&
                (uri.port == -1 || uri.port == 443)) { "Untrusted download URL" }
            val connection = uri.toURL().openConnection() as HttpsURLConnection
            connection.instanceFollowRedirects = false
            connection.connectTimeout = 15000
            connection.readTimeout = 15000
            connection.setRequestProperty("User-Agent", "A2P/${BuildConfig.VERSION_NAME}")
            if (uri.host == "api.github.com") {
                connection.setRequestProperty("Accept", "application/vnd.github+json")
                connection.setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
            }
            try {
                when (val status = connection.responseCode) {
                    200 -> return connection
                    404 -> { connection.disconnect(); return null }
                    301, 302, 303, 307, 308 -> {
                        val location = checkNotNull(connection.getHeaderField("Location")) { "Missing redirect" }
                        uri = uri.resolve(location)
                        connection.disconnect()
                    }
                    else -> error("GitHub request failed ($status)")
                }
            } catch (e: Exception) {
                connection.disconnect()
                throw e
            }
        }
        error("Too many redirects")
    }

    private suspend fun read(url: String, limit: Int, allow404: Boolean = false): String? {
        val connection = connect(url) ?: if (allow404) return null else error("Update asset missing")
        try {
            val bytes = ByteArrayOutputStream()
            connection.inputStream.use { input ->
                val buffer = ByteArray(16384)
                while (true) {
                    currentCoroutineContext().ensureActive()
                    val count = input.read(buffer)
                    if (count < 0) break
                    check(bytes.size() + count <= limit) { "Response too large" }
                    bytes.write(buffer, 0, count)
                }
            }
            return bytes.toString(Charsets.UTF_8.name())
        } finally { connection.disconnect() }
    }

    @WorkerThread
    suspend fun download(update: AvailableUpdate, destination: File, progress: (Int) -> Unit) {
        val expected = update.manifest.size
        check(expected in 1..UpdatePolicy.MAX_APK_BYTES)
        val connection = connect(update.asset.url) ?: error("APK unavailable")
        try {
            val length = connection.contentLengthLong
            check(length == -1L || length == expected) { "Invalid download size" }
            val digest = MessageDigest.getInstance("SHA-256")
            var total = 0L
            var lastPercent = -1
            connection.inputStream.use { input ->
                destination.outputStream().buffered().use { output ->
                    val buffer = ByteArray(65536)
                    while (true) {
                        currentCoroutineContext().ensureActive()
                        val count = input.read(buffer)
                        if (count < 0) break
                        total += count
                        check(total <= expected) { "Download too large" }
                        digest.update(buffer, 0, count)
                        output.write(buffer, 0, count)
                        val percent = (total * 100 / expected).toInt()
                        if (percent != lastPercent) {
                            progress(percent)
                            lastPercent = percent
                        }
                    }
                }
            }
            check(total == expected) { "Incomplete download" }
            val actual = digest.digest().joinToString("") { "%02x".format(it.toInt() and 0xff) }
            check(actual == update.manifest.sha256) { "APK checksum mismatch" }
        } finally { connection.disconnect() }
    }
}
