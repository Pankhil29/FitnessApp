package com.example.fitnessfirebase.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.fitnessfirebase.FitnessRepository
import com.example.fitnessfirebase.ui.screens.ChartsScreen
import com.example.fitnessfirebase.ui.screens.DashboardScreen
import com.example.fitnessfirebase.ui.screens.NutritionScreen
import com.example.fitnessfirebase.ui.screens.ProfileScreen
import com.example.fitnessfirebase.ui.screens.WorkoutHubScreen
import com.example.fitnessfirebase.ui.theme.PrimaryVibrant

enum class Screen(val title: String, val icon: ImageVector, val showInBottomBar: Boolean = true) {
    Dashboard("Home", Icons.Filled.Home),
    Workout("Workout", Icons.Filled.Star),
    Nutrition("Nutrition", Icons.Filled.ShoppingCart),
    Charts("Progress", Icons.Filled.Warning),
    Profile("Profile", Icons.Filled.Person, false)
}

@Composable
fun AppNavigation(
    email: String,
    steps: Int,
    repository: FitnessRepository,
    onLogout: () -> Unit
) {
    var currentScreen by remember { mutableStateOf(Screen.Dashboard) }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = Color.White.copy(alpha = 0.9f),
                contentColor = Color.Gray
            ) {
                Screen.values().filter { it.showInBottomBar }.forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = screen.title) },
                        label = { Text(screen.title) },
                        selected = currentScreen == screen,
                        onClick = { currentScreen = screen },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = PrimaryVibrant,
                            selectedTextColor = PrimaryVibrant,
                            indicatorColor = PrimaryVibrant.copy(alpha = 0.1f),
                            unselectedIconColor = Color.Gray,
                            unselectedTextColor = Color.Gray
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        val modifier = Modifier.padding(innerPadding)
        when (currentScreen) {
            Screen.Dashboard -> DashboardScreen(modifier, email, steps, repository, onProfileClick = { currentScreen = Screen.Profile })
            Screen.Workout -> WorkoutHubScreen(modifier)
            Screen.Nutrition -> NutritionScreen(modifier)
            Screen.Charts -> ChartsScreen(modifier)
            Screen.Profile -> ProfileScreen(modifier, email, repository, onLogout = onLogout, onBack = { currentScreen = Screen.Dashboard })
        }
    }
}
