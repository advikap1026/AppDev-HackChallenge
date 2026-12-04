package com.example.fridgeapp.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.fridgeapp.ui.add.AddGroceryDialog
import com.example.fridgeapp.ui.add.AddPantryDialog
import com.example.fridgeapp.ui.components.AddFab
import com.example.fridgeapp.ui.components.AppBottomBar
import com.example.fridgeapp.ui.fridge.FridgeScreen
import com.example.fridgeapp.ui.fridge.FridgeViewModel
import com.example.fridgeapp.ui.login.LoginScreen
import com.example.fridgeapp.ui.login.LoginViewModel
import com.example.fridgeapp.ui.settings.EditProfileScreen
import com.example.fridgeapp.ui.settings.SettingsScreen
import com.example.fridgeapp.ui.settings.SettingsViewModel
import com.example.fridgeapp.ui.shopping.ShoppingScreen
import com.example.fridgeapp.ui.shopping.ShoppingViewModel
import com.example.fridgeapp.ui.theme.Cream

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val current = Screen.fromRoute(backStack?.destination?.route)
    val showChrome = current != null && current != Screen.Login && current != Screen.EditProfile

    // Shared by the kitchen, the item sheet and the add screen
    val fridgeViewModel: FridgeViewModel = viewModel()
    val settingsViewModel: SettingsViewModel = viewModel()
    val shoppingViewModel: ShoppingViewModel = viewModel()
    var adding by remember { mutableStateOf(AddKind.NONE) }
    var groceryError by remember { mutableStateOf<String?>(null) }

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
            if (showChrome) AddFab(
                onAddPantry = { adding = AddKind.PANTRY },
                onAddGrocery = { adding = AddKind.GROCERY }
            )
        },
        floatingActionButtonPosition = FabPosition.End
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Login.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(Screen.Login.route) {
                val vm: LoginViewModel = viewModel()
                LoginScreen(vm, onLoggedIn = {
                    navController.navigate(Screen.Fridge.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                })
            }
            composable(Screen.Fridge.route) { FridgeScreen(fridgeViewModel) }
            composable(Screen.Shopping.route) { ShoppingScreen(shoppingViewModel) }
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
        }
    }

    when (adding) {
        AddKind.PANTRY -> AddPantryDialog(
            onDismiss = { adding = AddKind.NONE },
            onSave = { name, bought, expires, shared, photo ->
                fridgeViewModel.addItem(name, bought, expires, shared, photo)
                adding = AddKind.NONE
                navController.goToTab(Screen.Fridge)
            }
        )
        AddKind.GROCERY -> AddGroceryDialog(
            error = groceryError,
            onDismiss = { adding = AddKind.NONE; groceryError = null },
            onEdit = { groceryError = null },
            onSave = { name ->
                shoppingViewModel.add(name) { error ->
                    groceryError = error
                    if (error == null) {
                        adding = AddKind.NONE
                        navController.goToTab(Screen.Shopping)
                    }
                }
            }
        )
        AddKind.NONE -> Unit
    }
}

private enum class AddKind { NONE, PANTRY, GROCERY }

private fun NavHostController.goToTab(screen: Screen) {
    navigate(screen.route) {
        popUpTo(Screen.Fridge.route) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
