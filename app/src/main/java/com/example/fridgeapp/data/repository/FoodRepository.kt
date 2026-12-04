package com.example.fridgeapp.data.repository

import com.example.fridgeapp.data.model.FoodItem
import kotlinx.coroutines.flow.StateFlow

interface FoodRepository {
    val items: StateFlow<List<FoodItem>>

    /** True once the latest refresh reached the backend; false means we're showing local data. */
    val isOnline: StateFlow<Boolean>

    suspend fun refresh()
    /** [photoJpeg] is the picked photo, uploaded with the item when online. */
    suspend fun addItem(item: FoodItem, photoJpeg: ByteArray? = null)
    suspend fun updateItem(item: FoodItem)
    suspend fun deleteItem(id: String)
}
