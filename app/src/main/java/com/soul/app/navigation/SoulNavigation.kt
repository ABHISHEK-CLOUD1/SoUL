package com.soul.app.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.soul.app.data.model.UserProfile
import com.soul.app.data.prefs.PreferencesManager
import com.soul.app.ui.screens.*
import com.soul.app.ui.theme.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*

// ─── Nav Destinations ─────────────────────────────────────────────────────────

sealed class Screen(
    val route:        String,
    val label:        String,
    val icon:         ImageVector,
    val iconSelected: ImageVector
) {
    data object Home      : Screen("home",      "Home",      Icons.Outlined.Home,          Icons.Filled.Home)
    data object Timetable : Screen("timetable", "Timetable", Icons.Outlined.DateRange,     Icons.Filled.DateRange)
    data object Macros    : Screen("macros",    "Macros",    Icons.Outlined.FoodBank,      Icons.Filled.FoodBank)
    data object Alarms    : Screen("alarms",    "Alarms",    Icons.Outlined.Alarm,         Icons.Filled.Alarm)
    data object Profile   : Screen("profile",   "Profile",   Icons.Outlined.Person,        Icons.Filled.Person)
}

private val allScreens = listOf(
    Screen.Home,
    Screen.Timetable,
    Screen.Macros,
    Screen.Alarms,
    Screen.Profile
)

// ─── SoulNavigation ───────────────────────────────────────────────────────────

@Composable
fun SoulNavigation() {
    val context = LocalContext.current
    val prefs = remember(context) { PreferencesManager(context) }
    val profile by prefs.userProfile.collectAsState(initial = UserProfile())

    if (!profile.onboardingComplete) {
        OnboardingScreen(onComplete = {})
        return
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    Scaffold(
        containerColor = BackgroundNavy,
        bottomBar = {
            NavigationBar(
                containerColor = SurfaceDark,
                tonalElevation = 0.dp
            ) {
                allScreens.forEach { screen ->
                    val isSelected = currentDestination?.hierarchy
                        ?.any { it.route == screen.route } == true

                    NavigationBarItem(
                        selected    = isSelected,
                        onClick     = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState    = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = if (isSelected) screen.iconSelected else screen.icon,
                                contentDescription = screen.label,
                                tint = if (isSelected) AccentGreen else SubtleGray
                            )
                        },
                        label = {
                            Text(
                                text       = screen.label,
                                fontSize   = 10.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                color      = if (isSelected) AccentGreen else SubtleGray
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor   = AccentGreen,
                            unselectedIconColor = SubtleGray,
                            selectedTextColor   = AccentGreen,
                            unselectedTextColor = SubtleGray,
                            indicatorColor      = AccentGreen.copy(alpha = 0.15f)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController    = navController,
            startDestination = Screen.Home.route,
            modifier         = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route)      { HomeScreen() }
            composable(Screen.Timetable.route) { TimetableScreen() }
            composable(Screen.Macros.route)    { MacrosScreen() }
            composable(Screen.Alarms.route)    { AlarmsScreen() }
            composable(Screen.Profile.route)   { ProfileScreen() }
        }
    }
}
