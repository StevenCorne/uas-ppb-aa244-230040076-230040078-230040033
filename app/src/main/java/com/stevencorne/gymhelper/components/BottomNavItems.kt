package com.stevencorne.gymhelper.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Recommend
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Recommend
import androidx.compose.ui.graphics.vector.ImageVector

data class BottomNavItem(
    val route: String,
    val label: String,
    val iconOutline: ImageVector,
    val iconFilled: ImageVector
)

object NavRoutes {
    const val HOME = "home"
    const val RECOMMENDATION = "recommendation"
    const val PROFILE = "profile"
}

val bottomNavItems = listOf(
    BottomNavItem(
        route = NavRoutes.RECOMMENDATION,
        label = "Rekomendasi",
        iconOutline = Icons.Outlined.Recommend,
        iconFilled = Icons.Filled.Recommend
    ),
    BottomNavItem(
        route = NavRoutes.HOME,
        label = "Beranda",
        iconOutline = Icons.Outlined.Home,
        iconFilled = Icons.Filled.Home
    ),

    BottomNavItem(
        route = NavRoutes.PROFILE,
        label = "Profil",
        iconOutline = Icons.Outlined.Person,
        iconFilled = Icons.Filled.Person
    )
)