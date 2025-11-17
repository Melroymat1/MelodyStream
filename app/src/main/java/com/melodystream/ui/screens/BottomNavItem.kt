package com.melodystream.ui.screens

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.ui.graphics.vector.ImageVector
import com.melodystream.R

sealed class BottomNavItem(val route: String, val title: Int, val icon: ImageVector) {
    object Home : BottomNavItem("home", R.string.home, Icons.Default.Home)
    object Search : BottomNavItem("search", R.string.search, Icons.Default.Search)
    object Library : BottomNavItem("library", R.string.library, Icons.Default.LibraryMusic)
}