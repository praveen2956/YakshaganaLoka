package com.yakshagana.loka.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Home : Screen("home", "Shows", Icons.Default.TheaterComedy)
    object Map : Screen("map", "Map", Icons.Default.Map)
    object Artists : Screen("artists", "Artists", Icons.Default.People)
    object Radio : Screen("radio", "Radio", Icons.Default.Radio)
    object Schedule : Screen("schedule", "Schedule", Icons.Default.CalendarMonth)
}

val bottomNavItems = listOf(
    Screen.Home,
    Screen.Map,
    Screen.Artists,
    Screen.Radio,
    Screen.Schedule
)