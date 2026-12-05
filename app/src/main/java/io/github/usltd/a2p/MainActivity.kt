package io.github.usltd.a2p


import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.highcapable.yukihookapi.YukiHook
import dagger.hilt.android.AndroidEntryPoint
import io.github.usltd.a2p.ui.navigation.A2PNavHost
import io.github.usltd.a2p.ui.screens.dashboard.DashboardViewModel
import io.github.usltd.a2p.ui.theme.A2PTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val viewModel: DashboardViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        YukiHook.Status.observeFrameworkService(lifecycle) {
            viewModel.onServiceChanged(it)
        }

        enableEdgeToEdge()

        setContent {
            A2PTheme {
                A2PNavHost(viewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refresh()
    }
}