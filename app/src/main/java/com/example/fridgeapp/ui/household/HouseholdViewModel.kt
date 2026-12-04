package com.example.fridgeapp.ui.household

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fridgeapp.data.ServiceLocator
import com.example.fridgeapp.data.model.Household
import com.example.fridgeapp.data.model.Roommate
import com.example.fridgeapp.data.repository.FoodRepository
import com.example.fridgeapp.data.repository.HouseholdRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class RoommateRow(val roommate: Roommate, val itemCount: Int)

data class HouseholdUiState(
    val household: Household? = null,
    val roommates: List<RoommateRow> = emptyList(),
    val joinError: String? = null
)

class HouseholdViewModel(
    private val repo: HouseholdRepository = ServiceLocator.householdRepository,
    food: FoodRepository = ServiceLocator.foodRepository
) : ViewModel() {

    private val joinError = MutableStateFlow<String?>(null)

    val uiState: StateFlow<HouseholdUiState> =
        combine(repo.household, food.items, joinError) { house, items, error ->
            HouseholdUiState(
                household = house,
                roommates = house?.roommates.orEmpty().map { mate ->
                    RoommateRow(mate, items.count { it.ownerName == mate.name })
                },
                joinError = error
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HouseholdUiState(repo.household.value))

    fun accept(id: String) = repo.acceptRequest(id)
    fun decline(id: String) = repo.declineRequest(id)
    fun leave() = repo.leaveHouse()

    /** Returns true when the code was accepted (so the dialog can close). */
    fun join(code: String): Boolean {
        val ok = repo.joinHouse(code)
        joinError.value = if (ok) null else "Codes look like A3D-123"
        return ok
    }

    fun clearJoinError() {
        joinError.value = null
    }
}
