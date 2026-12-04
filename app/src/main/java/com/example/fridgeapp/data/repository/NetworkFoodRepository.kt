package com.example.fridgeapp.data.repository

import android.util.Log
import com.example.fridgeapp.data.SampleData
import com.example.fridgeapp.data.model.FoodItem
import com.example.fridgeapp.data.network.ApiClient
import com.example.fridgeapp.data.network.ApiException
import com.example.fridgeapp.data.network.FoodJson
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.json.JSONObject

/**
 * Talks to the Flask backend. Routes used:
 *   GET    /api/items/          -> list every item in the house
 *   POST   /api/items/          -> create an item, returns the saved item (with its id)
 *   POST   /api/items/<id>/     -> update an item (shared toggle, rename, running low...)
 *   DELETE /api/items/<id>/     -> remove an item (eaten or tossed)
 *
 * Changes show up on screen immediately; if the server can't be reached the app keeps working
 * with local data (sample items until the backend is up) and logs the error.
 */
class NetworkFoodRepository(
    private val api: ApiClient = ApiClient(),
    seed: List<FoodItem> = SampleData.items
) : FoodRepository {

    private val _items = MutableStateFlow(seed)
    override val items: StateFlow<List<FoodItem>> = _items.asStateFlow()

    private val _isOnline = MutableStateFlow(false)
    override val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    override suspend fun refresh() {
        runCatching { FoodJson.listFromJson(api.get("/api/items/")) }
            .onSuccess {
                _items.value = it
                _isOnline.value = true
            }
            .onFailure {
                if (it is ApiException) {
                    // The server answered (e.g. not in a house yet): show its view, which is empty
                    _items.value = emptyList()
                    _isOnline.value = true
                } else {
                    _isOnline.value = false
                    Log.w(TAG, "Couldn't reach the server, showing local data", it)
                }
            }
    }

    override suspend fun addItem(item: FoodItem, photoJpeg: ByteArray?) {
        _items.update { it + item }
        runCatching { FoodJson.fromJson(JSONObject(api.post("/api/items/", FoodJson.toJson(item, photoJpeg)))) }
            .onSuccess { saved ->
                // Swap our temporary id for the one the database assigned
                if (saved.id.isNotBlank()) {
                    _items.update { list -> list.map { if (it.id == item.id) item.copy(id = saved.id, photoUrl = saved.photoUrl) else it } }
                }
            }
            .onFailure { Log.w(TAG, "Couldn't save ${item.name}", it) }
    }

    override suspend fun updateItem(item: FoodItem) {
        _items.update { list -> list.map { if (it.id == item.id) item else it } }
        runCatching { api.post("/api/items/${item.id}/", FoodJson.toJson(item)) }
            .onFailure { Log.w(TAG, "Couldn't update ${item.name}", it) }
    }

    override suspend fun deleteItem(id: String) {
        _items.update { list -> list.filterNot { it.id == id } }
        runCatching { api.delete("/api/items/$id/") }
            .onFailure { Log.w(TAG, "Couldn't delete item $id", it) }
    }

    private companion object {
        const val TAG = "NetworkFoodRepository"
    }
}
