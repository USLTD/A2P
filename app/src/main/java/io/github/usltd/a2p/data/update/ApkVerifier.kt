package io.github.usltd.a2p.data.update

import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import androidx.annotation.WorkerThread
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.usltd.a2p.core.update.UpdateManifest
import java.io.File
import javax.inject.Inject

internal class ApkVerifier @Inject constructor(@ApplicationContext private val context: Context) {
    private val flags = PackageManager.PackageInfoFlags.of(PackageManager.GET_SIGNING_CERTIFICATES.toLong())

    @WorkerThread
    fun verify(file: File, manifest: UpdateManifest) {
        val pm = context.packageManager
        val installed = pm.getPackageInfo(context.packageName, flags)
        val archive = pm.getPackageArchiveInfo(file.absolutePath, flags) ?: error("Invalid APK")
        check(archive.packageName == installed.packageName && archive.packageName == manifest.packageName) { "APK package mismatch" }
        check(archive.longVersionCode == manifest.versionCode && archive.longVersionCode > installed.longVersionCode) { "APK version mismatch" }
        check(archive.versionName == manifest.versionName) { "APK version name mismatch" }
        val app = checkNotNull(archive.applicationInfo)
        check(app.minSdkVersion == manifest.minSdk && app.minSdkVersion <= Build.VERSION.SDK_INT) { "Unsupported Android version" }
        check(signers(installed) == signers(archive)) { "APK signature mismatch" }
    }

    private fun signers(info: PackageInfo): Set<String> =
        checkNotNull(info.signingInfo).apkContentsSigners.map { it.toCharsString() }.toSet()
            .also { check(it.isNotEmpty()) { "Signing certificate unavailable" } }
}
