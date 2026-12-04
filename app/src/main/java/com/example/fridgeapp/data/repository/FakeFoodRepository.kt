package com.example.fridgeapp.data.repository

import com.example.fridgeapp.data.SampleData
import com.example.fridgeapp.data.model.FoodItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** In-memory repository for previews and tests. */
class FakeFoodRepository(seed: List<FoodItem> = SampleData.items) : FoodRepository {
    private val _items = MutableStateFlow(seed)
    override val items: StateFlow<List<FoodItem>> = _items.asStateFlow()
    override val isOnline: StateFlow<Boolean> = MutableStateFlow(false)

    override suspend fun refresh() = Unit

    override suspend fun addItem(item: FoodItem, photoJpeg: ByteArray?) {
        _items.update { it + item }
    }

    override suspend fun updateItem(item: FoodItem) {
        _items.update { list -> list.map { if (it.id == item.id) item else it } }
    }

    override suspend fun deleteItem(id: String) {
        _items.update { list -> list.filterNot { it.id == id } }
    }
}
