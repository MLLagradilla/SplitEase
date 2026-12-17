package com.example.splitease

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.splitease.data.ExpenseRepository
import com.example.splitease.data.SplitEaseDatabase
import com.example.splitease.data.DefaultUserPreferencesRepository
import com.example.splitease.ui.navigation.Screen
import com.example.splitease.ui.screens.AnalyticsScreen
import com.example.splitease.ui.screens.BillSplitterScreen
import com.example.splitease.ui.screens.ExpensesScreen
import com.example.splitease.ui.theme.SplitEaseTheme

class MainActivity : ComponentActivity() {
    private val expenseRepository by lazy {
        ExpenseRepository(SplitEaseDatabase.getInstance(applicationContext).expenseDao())
    }
    private val preferencesRepository by lazy {
        DefaultUserPreferencesRepository(applicationContext)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val factory = ExpenseViewModel.Factory(expenseRepository, preferencesRepository)
        setContent {
            SplitEaseTheme {
                val expenseViewModel: ExpenseViewModel = viewModel(factory = factory)
                MainAppScreen(expenseViewModel)
            }
        }
    }
}

@Composable
private fun MainAppScreen(viewModel: ExpenseViewModel) {
    val navController = rememberNavController()
    val items = listOf(Screen.Expenses, Screen.Splitter, Screen.Analytics)
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar {
                items.forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = screen.title) },
                        label = { Text(screen.title) },
                        selected = currentRoute == screen.route,
                        onClick = {
                            if (currentRoute != screen.route) {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Expenses.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Expenses.route) {
                ExpensesScreen(viewModel = viewModel)
            }
            composable(Screen.Splitter.route) {
                BillSplitterScreen(viewModel = viewModel)
            }
            composable(Screen.Analytics.route) {
                AnalyticsScreen(viewModel = viewModel)
            }
        }
    }
}
