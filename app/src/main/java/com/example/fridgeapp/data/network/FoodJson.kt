package com.example.fridgeapp.data.network

import android.util.Base64
import com.example.fridgeapp.data.model.FoodItem
import com.example.fridgeapp.data.model.StorageLocation
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

/**
 * Converts between FoodItem and the backend's JSON. Field names follow src/db.py
 * (location, expiration_date, running_low, ...). Missing fields fall back to sensible defaults
 * so the app keeps working while the backend is still being built.
 */
object FoodJson {

    fun toJson(item: FoodItem, photoJpeg: ByteArray? = null): JSONObject = JSONObject().apply {
        put("name", item.name)
        put("location", item.location.apiValue)
        put("expiration_date", item.expiresOn.toString())
        put("bought_date", item.boughtOn.toString())
        put("owner_name", item.ownerName)
        put("shared", item.isShared)
        put("running_low", item.isRunningLow)
        put("on_shopping_list", item.onShoppingList)
        item.photoUrl?.let { put("photo_url", it) }
        photoJpeg?.let { put("photo_base64", Base64.encodeToString(it, Base64.NO_WRAP)) }
    }

    fun fromJson(json: JSONObject): FoodItem = FoodItem(
        id = json.opt("id")?.toString() ?: "",
        name = json.optString("name", "Unnamed item"),
        location = StorageLocation.fromApi(json.optStringOrNull("location")),
        expiresOn = json.optDate("expiration_date") ?: LocalDate.now().plusDays(7),
        boughtOn = json.optDate("bought_date") ?: LocalDate.now(),
        ownerName = json.optStringOrNull("owner_name")
            ?: json.optJSONObject("owner")?.optStringOrNull("name")
            ?: "Someone",
        isShared = json.optBoolean("shared", false),
        isRunningLow = json.optBoolean("running_low", false),
        onShoppingList = json.optBoolean("on_shopping_list", false),
        photoUrl = json.optStringOrNull("photo_url")
    )

    /** Accepts either a bare array `[...]` or an object like `{"items": [...]}`. */
    fun listFromJson(text: String): List<FoodItem> {
        val trimmed = text.trim()
        val array = if (trimmed.startsWith("[")) JSONArray(trimmed)
        else JSONObject(trimmed).optJSONArray("items") ?: JSONArray()
        return (0 until array.length()).map { fromJson(array.getJSONObject(it)) }
    }

    private fun JSONObject.optStringOrNull(key: String): String? =
        if (!has(key) || isNull(key)) null else optString(key).takeIf { it.isNotBlank() }

    private fun JSONObject.optDate(key: String): LocalDate? =
        optStringOrNull(key)?.let { runCatching { LocalDate.parse(it.take(10)) }.getOrNull() }
}
