package com.example.fridgeapp.ui.navigation

import com.example.fridgeapp.ui.components.BottomTab

sealed class Screen(val route: String, val tab: BottomTab? = null) {
    data object Login : Screen("login")
    data object Fridge : Screen("fridge", BottomTab.KITCHEN)
    data object Household : Screen("household", BottomTab.HOUSEHOLD)
    data object Settings : Screen("settings", BottomTab.SETTINGS)
    data object EditProfile : Screen("edit_profile", BottomTab.SETTINGS)
    data object AddItem : Screen("add_item")

    companion object {
        val all = listOf(Login, Fridge, Household, Settings, EditProfile, AddItem)
        fun fromRoute(route: String?): Screen? = all.firstOrNull { it.route == route }
        fun forTab(tab: BottomTab): Screen = when (tab) {
            BottomTab.KITCHEN -> Fridge
            BottomTab.HOUSEHOLD -> Household
            BottomTab.SETTINGS -> Settings
        }
    }
}
