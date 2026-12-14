package io.github.usltd.a2p

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.highcapable.yukihookapi.YukiHook
import dagger.hilt.android.AndroidEntryPoint
import io.github.usltd.a2p.data.preferences.ThemeMode
import io.github.usltd.a2p.ui.navigation.A2PNavHost
import io.github.usltd.a2p.ui.screens.dashboard.DashboardViewModel
import io.github.usltd.a2p.ui.theme.A2PTheme
import io.github.usltd.a2p.ui.screens.updates.UpdateViewModel

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val viewModel: DashboardViewModel by viewModels()
    private val updateViewModel: UpdateViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        YukiHook.Status.observeFrameworkService(lifecycle) { viewModel.onServiceChanged(it) }
        enableEdgeToEdge()
        setContent {
            val appearance by viewModel.appearance.collectAsStateWithLifecycle()
            val dark = when (appearance.theme) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            SideEffect {
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !dark
                    isAppearanceLightNavigationBars = !dark
                }
            }
            A2PTheme(darkTheme = dark, dynamicColor = appearance.dynamicColor) { A2PNavHost(viewModel, updateViewModel) }
        }
    }
    override fun onResume() { super.onResume(); viewModel.refresh() }
}
