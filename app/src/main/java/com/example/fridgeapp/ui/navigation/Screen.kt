package com.example.fridgeapp.ui.navigation

import com.example.fridgeapp.ui.components.BottomTab

sealed class Screen(val route: String, val tab: BottomTab? = null) {
    data object Login : Screen("login")
    data object Fridge : Screen("fridge", BottomTab.KITCHEN)
    data object Shopping : Screen("shopping", BottomTab.SHOPPING)
    data object Settings : Screen("settings", BottomTab.SETTINGS)
    data object EditProfile : Screen("edit_profile", BottomTab.SETTINGS)

    companion object {
        val all = listOf(Login, Fridge, Shopping, Settings, EditProfile)
        fun fromRoute(route: String?): Screen? = all.firstOrNull { it.route == route }
        fun forTab(tab: BottomTab): Screen = when (tab) {
            BottomTab.KITCHEN -> Fridge
            BottomTab.SHOPPING -> Shopping
            BottomTab.SETTINGS -> Settings
        }
    }
}
