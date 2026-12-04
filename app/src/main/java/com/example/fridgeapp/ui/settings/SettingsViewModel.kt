package com.example.fridgeapp.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fridgeapp.data.ServiceLocator
import com.example.fridgeapp.data.model.HousePreview
import com.example.fridgeapp.data.model.Household
import com.example.fridgeapp.data.model.UserProfile
import com.example.fridgeapp.data.repository.FoodRepository
import com.example.fridgeapp.data.repository.HouseholdRepository
import com.example.fridgeapp.data.repository.HouseholdRepository.JoinResult
import com.example.fridgeapp.data.repository.HouseholdRepository.PreviewResult
import com.example.fridgeapp.data.repository.ShoppingRepository
import com.example.fridgeapp.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Which popup is open on the settings tab. */
enum class SettingsDialog { NONE, ADD_HOME, CONFIRM_HOME, LEAVE, CREATE }

data class SettingsUiState(
    val user: UserProfile = UserProfile("", ""),
    val household: Household? = null,
    val dialog: SettingsDialog = SettingsDialog.NONE,
    val preview: HousePreview? = null,      // shown in "Is this your home?"
    val error: String? = null,              // shown in the open dialog / edit profile
    val busy: Boolean = false,
    val notice: String? = null              // one-off toast text
)

/** Settings tab: profile, the house (invite code, join requests, roommates), notifications, edit profile. */
class SettingsViewModel(
    private val users: UserRepository = ServiceLocator.userRepository,
    private val houses: HouseholdRepository = ServiceLocator.householdRepository,
    private val food: FoodRepository = ServiceLocator.foodRepository,
    private val shopping: ShoppingRepository = ServiceLocator.shoppingRepository
) : ViewModel() {

    private data class Ui(
        val dialog: SettingsDialog = SettingsDialog.NONE,
        val preview: HousePreview? = null,
        val error: String? = null,
        val busy: Boolean = false,
        val notice: String? = null
    )

    private val ui = MutableStateFlow(Ui())

    val uiState: StateFlow<SettingsUiState> =
        combine(users.user, houses.household, ui) { user, house, u ->
            SettingsUiState(user, house, u.dialog, u.preview, u.error, u.busy, u.notice)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState(users.user.value, houses.household.value))

    fun refresh() = viewModelScope.launch { houses.refresh() }

    fun setNotifyExpiring(on: Boolean) = viewModelScope.launch { users.setNotifyExpiring(on) }

    fun accept(id: String) = viewModelScope.launch { houses.acceptRequest(id) }
    fun decline(id: String) = viewModelScope.launch { houses.declineRequest(id) }

    fun openDialog(dialog: SettingsDialog) { ui.value = ui.value.copy(dialog = dialog, error = null) }
    fun closeDialog() { ui.value = ui.value.copy(dialog = SettingsDialog.NONE, preview = null, error = null, busy = false) }
    fun noticeShown() { ui.value = ui.value.copy(notice = null) }

    /** "Join" on Add your Home: look the code up, then ask "Is this your home?". */
    fun lookUp(code: String) = viewModelScope.launch {
        ui.value = ui.value.copy(busy = true, error = null)
        ui.value = when (val result = houses.preview(code)) {
            is PreviewResult.Found -> ui.value.copy(dialog = SettingsDialog.CONFIRM_HOME, preview = result.house, busy = false)
            is PreviewResult.Error -> ui.value.copy(error = result.message, busy = false)
        }
    }

    /** "Confirm" on Is this your home?: send the join request. */
    fun confirmJoin() = viewModelScope.launch {
        val code = ui.value.preview?.inviteCode ?: return@launch
        ui.value = ui.value.copy(busy = true)
        when (val result = houses.joinHouse(code)) {
            is JoinResult.Joined -> {
                ui.value = Ui(notice = "You're in!")
                reloadHouseData()
            }
            is JoinResult.Requested -> ui.value = Ui(notice = "Request sent. A roommate there needs to accept it.")
            is JoinResult.Error -> ui.value = ui.value.copy(error = result.message, busy = false)
        }
    }

    fun create(name: String) = viewModelScope.launch {
        val error = houses.createHouse(name)
        if (error == null) {
            ui.value = Ui(notice = "Welcome to ${name.trim()}! Share your invite code with roommates.")
            reloadHouseData()
        } else {
            ui.value = ui.value.copy(error = error)
        }
    }

    fun leave() = viewModelScope.launch {
        houses.leaveHouse()
        ui.value = Ui()
        reloadHouseData()
    }

    private suspend fun reloadHouseData() {
        food.refresh()
        shopping.refresh()
    }

    /** Save on Edit Profile. Calls [onSaved] when it worked; otherwise the error shows on screen. */
    fun saveProfile(name: String, username: String, email: String, password: String, onSaved: () -> Unit) = viewModelScope.launch {
        ui.value = ui.value.copy(busy = true, error = null)
        val error = users.updateProfile(name, username, email, password)
        ui.value = ui.value.copy(busy = false, error = error)
        if (error == null) {
            ui.value = ui.value.copy(notice = "Profile saved")
            onSaved()
        }
    }

    fun clearError() { ui.value = ui.value.copy(error = null) }

    fun logOut(onDone: () -> Unit) = viewModelScope.launch {
        users.logOut()
        onDone()
    }
}
