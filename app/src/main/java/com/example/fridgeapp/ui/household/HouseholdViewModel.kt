package com.example.fridgeapp.ui.household

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fridgeapp.data.ServiceLocator
import com.example.fridgeapp.data.model.Household
import com.example.fridgeapp.data.model.Roommate
import com.example.fridgeapp.data.repository.FoodRepository
import com.example.fridgeapp.data.repository.HouseholdRepository
import com.example.fridgeapp.data.repository.HouseholdRepository.JoinResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class RoommateRow(val roommate: Roommate, val itemCount: Int)

data class HouseholdUiState(
    val household: Household? = null,
    val roommates: List<RoommateRow> = emptyList(),
    val joinError: String? = null,
    val joinDialogOpen: Boolean = false,
    val createDialogOpen: Boolean = false,
    val notice: String? = null          // one-off toast text
)

class HouseholdViewModel(
    private val repo: HouseholdRepository = ServiceLocator.householdRepository,
    private val food: FoodRepository = ServiceLocator.foodRepository
) : ViewModel() {

    private data class Ui(
        val joinError: String? = null,
        val joinOpen: Boolean = false,
        val createOpen: Boolean = false,
        val notice: String? = null
    )

    private val ui = MutableStateFlow(Ui())

    val uiState: StateFlow<HouseholdUiState> =
        combine(repo.household, food.items, ui) { house, items, u ->
            HouseholdUiState(
                household = house,
                roommates = house?.roommates.orEmpty().map { mate ->
                    RoommateRow(mate, items.count { it.ownerName == mate.name })
                },
                joinError = u.joinError,
                joinDialogOpen = u.joinOpen,
                createDialogOpen = u.createOpen,
                notice = u.notice
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HouseholdUiState(repo.household.value))

    init {
        viewModelScope.launch { repo.refresh() }
    }

    fun accept(id: String) = viewModelScope.launch { repo.acceptRequest(id) }
    fun decline(id: String) = viewModelScope.launch { repo.declineRequest(id) }

    fun leave() = viewModelScope.launch {
        repo.leaveHouse()
        food.refresh()
    }

    fun openJoin() { ui.value = ui.value.copy(joinOpen = true, joinError = null) }
    fun closeJoin() { ui.value = ui.value.copy(joinOpen = false, createOpen = false, joinError = null) }
    fun openCreate() { ui.value = ui.value.copy(createOpen = true, joinError = null) }

    fun create(name: String) = viewModelScope.launch {
        val error = repo.createHouse(name)
        ui.value = if (error == null) Ui(notice = "Welcome to $name! Share your invite code with roommates.")
        else ui.value.copy(joinError = error)
        if (error == null) food.refresh()
    }
    fun noticeShown() { ui.value = ui.value.copy(notice = null) }

    fun join(code: String) = viewModelScope.launch {
        when (val result = repo.joinHouse(code)) {
            is JoinResult.Joined -> {
                ui.value = Ui(notice = "You're in!")
                food.refresh()
            }
            is JoinResult.Requested -> ui.value = Ui(notice = "Request sent. A roommate there needs to accept it.")
            is JoinResult.Error -> ui.value = ui.value.copy(joinError = result.message)
        }
    }
}
