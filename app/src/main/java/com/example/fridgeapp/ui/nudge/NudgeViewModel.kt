package com.example.fridgeapp.ui.nudge

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fridgeapp.R
import com.example.fridgeapp.data.ServiceLocator
import com.example.fridgeapp.data.model.FoodItem
import com.example.fridgeapp.data.repository.FoodRepository
import com.example.fridgeapp.data.repository.HouseholdRepository
import com.example.fridgeapp.ui.theme.BlueTint
import com.example.fridgeapp.ui.theme.Clay
import com.example.fridgeapp.ui.theme.Peach
import com.example.fridgeapp.ui.theme.SageTint
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

enum class NudgeType(val title: String, @param:DrawableRes val icon: Int, val tint: Color) {
    DISHES("Dishes, please", R.drawable.ic_dishes, BlueTint),
    TRASH("Trash day", R.drawable.ic_trash, Clay),
    EAT_SOON("Eat this soon!", R.drawable.ic_eat_soon, Peach),
    KITCHEN_RESET("Kitchen reset", R.drawable.ic_sparkle, SageTint)
}

data class NudgeUiState(
    val selected: NudgeType = NudgeType.DISHES,
    val message: String = ""
)

class NudgeViewModel(
    food: FoodRepository = ServiceLocator.foodRepository,
    household: HouseholdRepository = ServiceLocator.householdRepository
) : ViewModel() {

    private val selected = MutableStateFlow(NudgeType.DISHES)

    val uiState: StateFlow<NudgeUiState> =
        combine(selected, food.items, household.household) { type, items, house ->
            NudgeUiState(type, messageFor(type, items, house?.name ?: "house"))
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), NudgeUiState())

    fun select(type: NudgeType) {
        selected.value = type
    }

    private fun messageFor(type: NudgeType, items: List<FoodItem>, houseName: String): String = when (type) {
        NudgeType.DISHES -> "Hi $houseName! The sink's filling up. Could whoever's free do the dishes tonight? Thank you!"
        NudgeType.TRASH -> "Friendly reminder: it's trash day! Can someone take the bins out?"
        NudgeType.KITCHEN_RESET -> "Kitchen reset time! Let's each wipe down our stuff and clear the counters today."
        NudgeType.EAT_SOON -> {
            val soon = items.filter { it.isShared && it.daysLeft() in 0..3 }.sortedBy { it.expiresOn }.take(3)
            if (soon.isEmpty()) "Heads up: a few things in the fridge are close to expiring. Take a look before they go bad!"
            else "Eat these soon before they go bad: " + soon.joinToString(", ") { "${it.name} (${it.expiryLabel().lowercase()})" } + ". Help yourselves!"
        }
    }
}
