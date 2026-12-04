package com.example.fridgeapp.ui.fridge

import com.example.fridgeapp.data.model.FoodItem
import com.example.fridgeapp.data.model.OwnershipFilter
import com.example.fridgeapp.data.model.SortOrder

data class FridgeUiState(
    val houseName: String = "",
    val firstName: String = "",
    val myName: String = "",
    val urgent: List<FoodItem> = emptyList(),      // expiring within 3 days
    val allItems: List<FoodItem> = emptyList(),    // after filter, search and sort
    val filter: OwnershipFilter = OwnershipFilter.ALL,
    val sort: SortOrder = SortOrder.EXPIRY,
    val query: String = "",
    val selectedItem: FoodItem? = null,            // non-null = detail sheet is open
    val isOnline: Boolean = false,
    val message: String? = null                    // one-off toast text
) {
    fun isMine(item: FoodItem) = item.ownerName == myName
}
