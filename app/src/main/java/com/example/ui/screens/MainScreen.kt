package com.example.ui.screens

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.ui.viewmodel.HisabViewModel

sealed class Screen(val route: String, val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    object Calculator : Screen("calculator", "कैलकुलेटर", Icons.Default.Calculate)
    object Ledger : Screen("ledger", "खाता बही", Icons.Default.ReceiptLong)
    object QuickList : Screen("quick_list", "क्विक बिल", Icons.Default.PlaylistAdd)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: HisabViewModel) {
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Calculator) }

    val items = listOf(
        Screen.Calculator,
        Screen.Ledger,
        Screen.QuickList
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Hisab Calculator (हिसाब किताब)") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        bottomBar = {
            NavigationBar {
                items.forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = screen.title) },
                        label = { Text(screen.title) },
                        selected = currentScreen == screen,
                        onClick = { currentScreen = screen }
                    )
                }
            }
        }
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            color = MaterialTheme.colorScheme.background
        ) {
            when (currentScreen) {
                is Screen.Calculator -> CalculatorScreen(
                    viewModel = viewModel,
                    onNavigateToLedger = { currentScreen = Screen.Ledger }
                )
                is Screen.Ledger -> LedgerScreen(viewModel = viewModel)
                is Screen.QuickList -> QuickListScreen(
                    viewModel = viewModel,
                    onNavigateToLedger = { currentScreen = Screen.Ledger }
                )
            }
        }
    }
}
