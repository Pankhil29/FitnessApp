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
import androidx.compose.ui.res.stringResource
import com.example.fitnessfirebase.R

// Enum mein string resource ID store kar rahe hain title ki jagah
enum class Screen(val titleResId: Int, val icon: ImageVector, val showInBottomBar: Boolean = true) {
    Dashboard(R.string.nav_home, Icons.Filled.Home),
    Workout(R.string.nav_workout, Icons.Filled.Star),
    Nutrition(R.string.nav_nutrition, Icons.Filled.ShoppingCart),
    Charts(R.string.nav_progress, Icons.Filled.Warning),
    Profile(R.string.nav_profile, Icons.Filled.Person, false)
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
                // Screen.values() ki jagah entries.filter use karna modern approach hai
                Screen.entries.filter { it.showInBottomBar }.forEach { screen ->
                    val label = stringResource(screen.titleResId)
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = label) },
                        label = { Text(label) },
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
            Screen.Workout -> WorkoutHubScreen(modifier, email, repository)
            Screen.Nutrition -> NutritionScreen(modifier, email, repository)
            Screen.Charts -> ChartsScreen(modifier)
            Screen.Profile -> ProfileScreen(
                modifier = modifier,
                email = email,
                repository = repository,
                onLogout = onLogout,
                onBack = { currentScreen = Screen.Dashboard },
                onComplete = { currentScreen = Screen.Dashboard }
            )
        }
    }
}