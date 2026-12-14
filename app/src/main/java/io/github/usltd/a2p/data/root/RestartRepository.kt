package io.github.usltd.a2p.data.root

import android.content.Context
import com.topjohnwu.superuser.Shell
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.usltd.a2p.core.config.HookTarget
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

internal sealed interface RestartResult {
    data object Stopped : RestartResult
    data object Restarted : RestartResult
    data object NoRoot : RestartResult
    data class Failed(val message: String) : RestartResult
}

@Singleton
internal class RestartRepository @Inject constructor(@ApplicationContext private val context: Context) {
    // Root is requested only after explicit user action.
    suspend fun apply(target: HookTarget): RestartResult = withContext(Dispatchers.IO) {
        var rootObtained = false
        try {
            Shell.Builder.create().setContext(context).setTimeout(20).build().use { shell ->
                if (!shell.isRoot) return@withContext RestartResult.NoRoot
                rootObtained = true
                val output = mutableListOf<String>()
                val errors = mutableListOf<String>()
                val result = shell.newJob().add(AffectedApps.command(target)).to(output, errors).exec()
                if (!result.isSuccess || errors.isNotEmpty() ||
                    output.any { it.startsWith("Error", true) || it.contains("SecurityException") }) {
                    val message = if (target == HookTarget.SYSTEM_UI) "System UI restart not confirmed" else "Force-stop failed"
                    return@withContext RestartResult.Failed(message)
                }
                if (target == HookTarget.SYSTEM_UI) RestartResult.Restarted else RestartResult.Stopped
            }
        } catch (e: CancellationException) { throw e }
        catch (e: Exception) {
            if (rootObtained) RestartResult.Failed("Restart not confirmed") else RestartResult.NoRoot
        }
    }
}
