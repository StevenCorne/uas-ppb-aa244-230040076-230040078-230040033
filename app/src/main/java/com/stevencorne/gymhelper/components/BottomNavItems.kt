package com.stevencorne.gymhelper.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.ui.graphics.vector.ImageVector

// Data class untuk struktur item navigasi
data class BottomNavItem(
    val route: String,
    val label: String,
    val iconOutline: ImageVector,
    val iconFilled: ImageVector
)

// Object untuk menyimpan nama-nama rute
object NavRoutes {
    const val HOME = "home"
    const val SCHEDULE = "schedule"
    const val PROFILE = "profile"
}

// Daftar item navigasi yang akan ditampilkan
val bottomNavItems = listOf(
    BottomNavItem(
        route = NavRoutes.SCHEDULE,
        label = "Jadwal",
        iconOutline = Icons.Outlined.CalendarToday,
        iconFilled = Icons.Filled.CalendarToday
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