package com.example.fridgeapp.data.model

enum class StorageLocation(val label: String, val apiValue: String) {
    FRIDGE("Fridge", "fridge"),
    FREEZER("Freezer", "freezer"),
    PANTRY("Pantry", "pantry");

    companion object {
        fun fromApi(value: String?): StorageLocation =
            entries.firstOrNull { it.apiValue.equals(value, ignoreCase = true) } ?: FRIDGE
    }
}
