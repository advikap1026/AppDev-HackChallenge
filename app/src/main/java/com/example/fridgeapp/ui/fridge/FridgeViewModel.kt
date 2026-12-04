package com.example.fridgeapp.ui.fridge

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fridgeapp.data.ServiceLocator
import com.example.fridgeapp.data.model.FoodItem
import com.example.fridgeapp.data.model.OwnershipFilter
import com.example.fridgeapp.data.model.SortOrder
import com.example.fridgeapp.data.model.StorageLocation
import com.example.fridgeapp.data.repository.FoodRepository
import com.example.fridgeapp.data.repository.HouseholdRepository
import com.example.fridgeapp.data.repository.ShoppingRepository
import com.example.fridgeapp.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.UUID

/** Kitchen screen (+ item detail sheet and add-item screen, which share its data). */
class FridgeViewModel(
    private val repo: FoodRepository = ServiceLocator.foodRepository,
    private val users: UserRepository = ServiceLocator.userRepository,
    private val household: HouseholdRepository = ServiceLocator.householdRepository,
    private val shopping: ShoppingRepository = ServiceLocator.shoppingRepository
) : ViewModel() {

    private data class Controls(
        val filter: OwnershipFilter = OwnershipFilter.ALL,
        val sort: SortOrder = SortOrder.EXPIRY,
        val query: String = "",
        val selectedId: String? = null,
        val message: String? = null
    )

    private val controls = MutableStateFlow(Controls())

    val uiState: StateFlow<FridgeUiState> =
        combine(repo.items, repo.isOnline, users.user, household.household, controls) { items, online, me, house, c ->
            val mine = { item: FoodItem -> item.ownerName == me.name }
            val visible = items
                .filter {
                    when (c.filter) {
                        OwnershipFilter.ALL -> true
                        OwnershipFilter.SHARED -> it.isShared
                        OwnershipFilter.MINE -> mine(it)
                        OwnershipFilter.OTHERS -> !mine(it)
                    }
                }
                .filter { c.query.isBlank() || it.name.contains(c.query.trim(), ignoreCase = true) }
                .let { list ->
                    when (c.sort) {
                        SortOrder.EXPIRY -> list.sortedBy { it.expiresOn }
                        SortOrder.NAME -> list.sortedBy { it.name.lowercase() }
                        SortOrder.NEWEST -> list.sortedByDescending { it.boughtOn }
                    }
                }
            FridgeUiState(
                houseName = house?.name ?: "No house yet",
                firstName = me.firstName,
                myName = me.name,
                urgent = items.filter { it.daysLeft() <= 3 }.sortedBy { it.expiresOn },
                allItems = visible,
                filter = c.filter,
                sort = c.sort,
                query = c.query,
                selectedItem = items.firstOrNull { it.id == c.selectedId },
                isOnline = online,
                message = c.message
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FridgeUiState())

    fun refresh() = viewModelScope.launch {
        household.refresh()
        repo.refresh()
    }

    fun onFilterChange(filter: OwnershipFilter) { controls.value = controls.value.copy(filter = filter) }
    fun onSortChange(sort: SortOrder) { controls.value = controls.value.copy(sort = sort) }
    fun onQueryChange(query: String) { controls.value = controls.value.copy(query = query) }

    fun openItem(item: FoodItem) { controls.value = controls.value.copy(selectedId = item.id) }
    fun closeItem() { controls.value = controls.value.copy(selectedId = null) }
    fun messageShown() { controls.value = controls.value.copy(message = null) }

    fun setShared(item: FoodItem, shared: Boolean) = viewModelScope.launch {
        repo.updateItem(item.copy(isShared = shared))
    }

    fun rename(item: FoodItem, newName: String) = viewModelScope.launch {
        if (newName.isNotBlank()) repo.updateItem(item.copy(name = newName.trim()))
    }

    /** "Remove from kitchen" on the detail sheet: it was eaten, used up or tossed. */
    fun tossItem(item: FoodItem) = viewModelScope.launch {
        repo.deleteItem(item.id)
        controls.value = controls.value.copy(selectedId = null, message = "${item.name} removed")
    }

    /** "Add to Grocery List" on the detail card. */
    fun addToGrocery(item: FoodItem) = viewModelScope.launch {
        if (item.onShoppingList) {
            controls.value = controls.value.copy(message = "${item.name} is already on the list")
            return@launch
        }
        val note = when {
            item.daysLeft() < 0 -> "Expired"
            item.isShared -> "Shared · running low"
            else -> "Running low"
        }
        shopping.add(item.name, note)
        repo.updateItem(item.copy(onShoppingList = true))
        controls.value = controls.value.copy(message = "Added ${item.name} to the grocery list")
    }

    /** Save on the "Add to Pantry" dialog. [photoJpeg] is the picked image, if any. */
    fun addItem(
        name: String,
        boughtOn: LocalDate,
        expiresOn: LocalDate,
        shared: Boolean,
        photoJpeg: ByteArray?
    ) = viewModelScope.launch {
        repo.addItem(
            FoodItem(
                id = UUID.randomUUID().toString(),
                name = name.trim(),
                location = StorageLocation.PANTRY,
                expiresOn = expiresOn,
                ownerName = users.user.value.name,
                boughtOn = boughtOn,
                isShared = shared
            ),
            photoJpeg
        )
        controls.value = controls.value.copy(message = "${name.trim()} added")
    }
}
