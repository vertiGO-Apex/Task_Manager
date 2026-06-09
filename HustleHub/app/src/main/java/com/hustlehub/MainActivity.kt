package com.hustlehub

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hustlehub.search.ui.screen.SearchScreen
import com.hustlehub.search.ui.viewmodel.SearchViewModel
import com.hustlehub.ui.theme.HustleHubTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HustleHubTheme {
                val searchViewModel: SearchViewModel = viewModel()
                SearchScreen(
                    viewModel = searchViewModel,
                    onNavigateBack = { finish() },
                    onItemClick = { id ->
                        // TODO: Navigate to item detail screen
                    }
                )
            }
        }
    }
}
