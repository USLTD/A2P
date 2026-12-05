package io.github.usltd.a2p.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.provider.Settings

internal fun copyText(context: Context, label: String, value: String) {
    requireNotNull(context.getSystemService(ClipboardManager::class.java)).setPrimaryClip(ClipData.newPlainText(label, value))
}
internal fun openSettings(context: Context) = context.startActivity(Intent(Settings.ACTION_SETTINGS))
