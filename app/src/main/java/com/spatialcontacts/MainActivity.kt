package com.spatialcontacts

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.lifecycle.viewmodel.compose.viewModel
import com.spatialcontacts.data.local.AppDatabase
import com.spatialcontacts.data.repository.ContactRepository
import com.spatialcontacts.ui.shared.MainPagerScreen
import com.spatialcontacts.ui.shared.SharedViewModel
import com.spatialcontacts.ui.theme.LiquidGlassTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class MainActivity : ComponentActivity() {
    private val viewModel: SharedViewModel by viewModels {
        SharedViewModel(AppDatabase.getDatabase(this))
    }

    private val mainScope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LiquidGlassTheme {
                MainPagerScreen(
                    viewModel = viewModel,
                    scope = mainScope
                )
            }
        }
    }

    override fun onDestroy() {
        mainScope.cancel()
        super.onDestroy()
    }
}