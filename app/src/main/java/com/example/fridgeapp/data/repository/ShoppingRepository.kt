package com.example.fridgeapp.data.repository

import android.util.Log
import com.example.fridgeapp.data.SampleData
import com.example.fridgeapp.data.model.ShoppingEntry
import com.example.fridgeapp.data.network.ApiClient
import com.example.fridgeapp.data.network.ApiException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.json.JSONObject

/**
 * The house's shared grocery list (/api/shopping/).
 * Changes show on screen right away and are then saved to the server; in offline demo mode they stay local.
 */
class ShoppingRepository(
    private val api: ApiClient,
    private val users: UserRepository
) {
    private val _entries = MutableStateFlow(SampleData.shopping)
    val entries: StateFlow<List<ShoppingEntry>> = _entries.asStateFlow()

    private val online get() = users.isOnline.value
    private val myName get() = users.user.value.name

    suspend fun refresh() {
        if (!online) return
        runCatching {
            val array = JSONObject(api.get("/api/shopping/")).getJSONArray("items")
            (0 until array.length()).map { parse(array.getJSONObject(it)) }
        }.onSuccess { _entries.value = it }
            .onFailure { Log.w(TAG, "Couldn't load the shopping list", it) }
    }

    /**
     * Adds [name] unless it's already on the list (not yet grabbed).
     * Returns an error message to show, or null when added.
     */
    suspend fun add(name: String, note: String? = null): String? {
        val clean = name.trim()
        if (clean.isEmpty()) return "Give it a name"
        val existing = _entries.value.firstOrNull { it.name.equals(clean, ignoreCase = true) }
        if (existing != null && !existing.checked) return "${existing.name} is already on the list"
        if (existing != null) {
            // Someone grabbed it before and it's needed again: put the same line back instead of a copy
            setChecked(existing.id, false)
            return null
        }
        val tempId = "local-${System.nanoTime()}"
        _entries.update { listOf(ShoppingEntry(tempId, clean, note, checked = false, addedBy = myName)) + it }
        if (!online) return null
        val body = JSONObject().put("name", clean)
        note?.let { body.put("note", it) }
        return try {
            val saved = parse(JSONObject(api.post("/api/shopping/", body)))
            _entries.update { list -> list.map { if (it.id == tempId) saved else it } }
            null
        } catch (e: ApiException) {
            // e.g. a roommate added it a moment ago: drop our copy and reload the real list
            _entries.update { list -> list.filterNot { it.id == tempId } }
            refresh()
            e.message
        } catch (e: Exception) {
            Log.w(TAG, "Couldn't add to the shopping list", e)
            null
        }
    }

    suspend fun setChecked(id: String, checked: Boolean) {
        _entries.update { list ->
            list.map { if (it.id == id) it.copy(checked = checked, checkedBy = if (checked) myName else null) else it }
        }
        if (!online || id.startsWith("local-")) return
        runCatching { parse(JSONObject(api.post("/api/shopping/$id/", JSONObject().put("checked", checked)))) }
            .onSuccess { saved -> _entries.update { list -> list.map { if (it.id == id) saved else it } } }
            .onFailure { Log.w(TAG, "Couldn't check off", it) }
    }

    suspend fun remove(id: String) {
        _entries.update { list -> list.filterNot { it.id == id } }
        if (!online || id.startsWith("local-")) return
        runCatching { api.delete("/api/shopping/$id/") }
            .onFailure { Log.w(TAG, "Couldn't remove from the shopping list", it) }
    }

    private fun parse(json: JSONObject) = ShoppingEntry(
        id = json.opt("id").toString(),
        name = json.optString("name"),
        note = if (json.isNull("note")) null else json.optString("note").ifBlank { null },
        checked = json.optBoolean("checked"),
        addedBy = json.optJSONObject("added_by")?.optString("name").orEmpty(),
        checkedBy = json.optJSONObject("checked_by")?.optString("name")
    )

    private companion object {
        const val TAG = "ShoppingRepository"
    }
}
