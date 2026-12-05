package io.github.usltd.a2p.data.root

import android.content.Context
import com.topjohnwu.superuser.Shell
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

internal sealed interface RestartResult {
    data object Stopped : RestartResult
    data object NoRoot : RestartResult
    data class Failed(val message: String) : RestartResult
}

@Singleton
internal class RestartRepository @Inject constructor(@ApplicationContext private val context: Context) {
    // Only called after explicit user action; no root request during startup or status refresh.
    suspend fun forceStopAffected(): RestartResult = withContext(Dispatchers.IO) {
        try {
            Shell.Builder.create().setContext(context).setTimeout(20).build().use { shell ->
                if (!shell.isRoot) return@withContext RestartResult.NoRoot
                for (command in AffectedApps.shellCommands) {
                    val output = mutableListOf<String>()
                    val errors = mutableListOf<String>()
                    val result = shell.newJob().add(command).to(output, errors).exec()
                    if (!result.isSuccess || errors.isNotEmpty() || output.any { it.startsWith("Error", true) || it.contains("SecurityException") }) {
                        return@withContext RestartResult.Failed("Force-stop failed (${result.code})")
                    }
                }
                RestartResult.Stopped
            }
        } catch (e: CancellationException) { throw e }
        catch (e: Exception) { RestartResult.Failed("Root unavailable or denied") }
    }
}
