package com.example.fridgeapp.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.fridgeapp.data.ServiceLocator
import com.example.fridgeapp.ui.add.AddItemScreen
import com.example.fridgeapp.ui.components.AddFab
import com.example.fridgeapp.ui.components.AppBottomBar
import com.example.fridgeapp.ui.fridge.FridgeScreen
import com.example.fridgeapp.ui.fridge.FridgeViewModel
import com.example.fridgeapp.ui.household.HouseholdScreen
import com.example.fridgeapp.ui.household.HouseholdViewModel
import com.example.fridgeapp.ui.login.LoginScreen
import com.example.fridgeapp.ui.nudge.NudgeScreen
import com.example.fridgeapp.ui.nudge.NudgeViewModel
import com.example.fridgeapp.ui.settings.EditProfileScreen
import com.example.fridgeapp.ui.settings.SettingsScreen
import com.example.fridgeapp.ui.settings.SettingsViewModel
import com.example.fridgeapp.ui.theme.Cream

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val current = Screen.fromRoute(backStack?.destination?.route)
    val showChrome = current != null && current != Screen.Login && current != Screen.AddItem

    // Shared by the kitchen, the item sheet and the add screen
    val fridgeViewModel: FridgeViewModel = viewModel()
    val settingsViewModel: SettingsViewModel = viewModel()

    Scaffold(
        containerColor = Cream,
        bottomBar = {
            if (showChrome) {
                AppBottomBar(
                    selected = current?.tab,
                    onSelect = { tab -> navController.goToTab(Screen.forTab(tab)) }
                )
            }
        },
        floatingActionButton = {
            if (showChrome) AddFab(onClick = { navController.navigate(Screen.AddItem.route) })
        },
        floatingActionButtonPosition = FabPosition.End
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Login.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(Screen.Login.route) {
                LoginScreen(onLogIn = { username ->
                    ServiceLocator.userRepository.logIn(username)
                    navController.navigate(Screen.Fridge.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                })
            }
            composable(Screen.Fridge.route) { FridgeScreen(fridgeViewModel) }
            composable(Screen.Nudge.route) {
                val vm: NudgeViewModel = viewModel()
                NudgeScreen(vm)
            }
            composable(Screen.Household.route) {
                val vm: HouseholdViewModel = viewModel()
                HouseholdScreen(vm)
            }
            composable(Screen.Settings.route) {
                SettingsScreen(
                    viewModel = settingsViewModel,
                    onEditProfile = { navController.navigate(Screen.EditProfile.route) },
                    onLoggedOut = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
            composable(Screen.EditProfile.route) {
                EditProfileScreen(settingsViewModel, onBack = { navController.popBackStack() })
            }
            composable(Screen.AddItem.route) {
                AddItemScreen(
                    onBack = { navController.popBackStack() },
                    onSave = { name, location, days, shared ->
                        fridgeViewModel.addItem(name, location, days, shared)
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}

private fun NavHostController.goToTab(screen: Screen) {
    navigate(screen.route) {
        popUpTo(Screen.Fridge.route) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
