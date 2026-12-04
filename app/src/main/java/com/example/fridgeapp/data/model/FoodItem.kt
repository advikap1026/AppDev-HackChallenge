package com.example.fridgeapp.data.model

import androidx.annotation.DrawableRes
import java.time.LocalDate
import java.time.temporal.ChronoUnit

data class FoodItem(
    val id: String,
    val name: String,
    val location: StorageLocation,
    val expiresOn: LocalDate,
    val ownerName: String,
    val boughtOn: LocalDate = LocalDate.now(),
    val isShared: Boolean = false,
    val isRunningLow: Boolean = false,
    val onShoppingList: Boolean = false,
    @param:DrawableRes val photoRes: Int? = null,   // bundled sample photo (demo data only)
    val photoUrl: String? = null                     // photo uploaded through the backend
) {
    fun daysLeft(today: LocalDate = LocalDate.now()): Int =
        ChronoUnit.DAYS.between(today, expiresOn).toInt()

    /** 0f = just bought, 1f = expires today. Used for the progress bar on the detail sheet. */
    fun lifeUsed(today: LocalDate = LocalDate.now()): Float {
        val total = ChronoUnit.DAYS.between(boughtOn, expiresOn).coerceAtLeast(1)
        val used = ChronoUnit.DAYS.between(boughtOn, today)
        return (used.toFloat() / total).coerceIn(0f, 1f)
    }

    fun expiryLabel(today: LocalDate = LocalDate.now()): String {
        val days = daysLeft(today)
        return when {
            days < 0 -> "Expired"
            days == 0 -> "Expires today"
            days == 1 -> "Expires tomorrow"
            else -> "Expires in $days days"
        }
    }
}
