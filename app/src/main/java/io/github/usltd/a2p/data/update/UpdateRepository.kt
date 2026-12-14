package io.github.usltd.a2p.data.update

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.annotation.MainThread
import androidx.core.content.FileProvider
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.usltd.a2p.BuildConfig
import io.github.usltd.a2p.core.update.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class UpdateRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val service: GitHubReleaseService,
    private val verifier: ApkVerifier,
) {
    private val prefs = context.getSharedPreferences("a2p_updater", Context.MODE_PRIVATE)

    fun channel(): UpdateChannel = UpdateChannel.entries.firstOrNull {
        it.wireName == prefs.getString("channel", null)
    } ?: if (BuildConfig.DEBUG) UpdateChannel.DEVELOPMENT else UpdateChannel.STABLE

    fun setChannel(channel: UpdateChannel) {
        prefs.edit { putString("channel", channel.wireName) }
    }

    suspend fun check(channel: UpdateChannel): AvailableUpdate? = withContext(Dispatchers.IO) {
        service.find(channel, BuildConfig.VERSION_CODE.toLong(), Build.VERSION.SDK_INT)
    }

    suspend fun download(update: AvailableUpdate, progress: (Int) -> Unit): File = withContext(Dispatchers.IO) {
        val directory = File(context.cacheDir, "updates")
        check(directory.isDirectory || directory.mkdirs()) { "Cannot create update cache" }
        directory.listFiles()?.filter { it.isFile && it.name.startsWith("a2p-") && it.extension == "apk" }?.forEach { it.delete() }
        val file = File.createTempFile("a2p-", ".apk", directory)
        try {
            service.download(update, file, progress)
            verifier.verify(file, update.manifest)
            file
        } catch (e: Throwable) {
            file.delete()
            throw e
        }
    }

    fun canInstall() = context.packageManager.canRequestPackageInstalls()

    @MainThread
    fun permissionIntent() = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${context.packageName}"))

    @MainThread
    fun installIntent(file: File): Intent {
        check(canInstall()) { "Install permission required" }
        check(file.isFile) { "Downloaded APK unavailable" }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.updates", file)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val flags = PackageManager.ResolveInfoFlags.of(
            (PackageManager.MATCH_SYSTEM_ONLY or PackageManager.MATCH_DEFAULT_ONLY).toLong()
        )
        val installer = context.packageManager.queryIntentActivities(intent, flags).firstOrNull()
            ?: error("System installer unavailable")
        return intent.setPackage(installer.activityInfo.packageName)
    }
}
