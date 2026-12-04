package com.example.fridgeapp.data

import com.example.fridgeapp.R
import com.example.fridgeapp.data.model.FoodItem
import com.example.fridgeapp.data.model.Household
import com.example.fridgeapp.data.model.Roommate
import com.example.fridgeapp.data.model.ShoppingEntry
import com.example.fridgeapp.data.model.StorageLocation.FREEZER
import com.example.fridgeapp.data.model.StorageLocation.FRIDGE
import com.example.fridgeapp.data.model.StorageLocation.PANTRY
import com.example.fridgeapp.data.model.UserProfile
import java.time.LocalDate

/** Demo data shown until the backend is reachable (and used by the @Previews). */
object SampleData {
    private val today = LocalDate.now()

    val me = UserProfile(name = "Cindy Yang", username = "cindy.y", email = "cindyy@example.com")

    val household = Household(
        name = "Elm St. House",
        inviteCode = "A3D-123",
        roommates = listOf(
            Roommate("u2", "Maya Chen", "mayac", itemCount = 3),
            Roommate("u3", "Jordan Park", "jpark", itemCount = 2)
        ),
        joinRequests = listOf(Roommate("u4", "Sam Rivera", "samr"))
    )

    val shopping = listOf(
        ShoppingEntry("s1", "Milk", "Ran out today", checked = false, addedBy = "Maya Chen"),
        ShoppingEntry("s2", "Bread", "Shared · running low", checked = false, addedBy = "Jordan Park"),
        ShoppingEntry("s3", "Trash bags", null, checked = false, addedBy = "Cindy Yang"),
        ShoppingEntry("s4", "Apples", null, checked = true, addedBy = "Cindy Yang", checkedBy = "Maya Chen")
    )

    val items = listOf(
        FoodItem("1", "Whole Milk", FRIDGE, today.plusDays(1), "Maya Chen", today.minusDays(6), isShared = true, photoRes = R.drawable.sample_milk),
        FoodItem("2", "Leftover Pasta", FRIDGE, today.plusDays(2), "Jordan Park", today.minusDays(1)),
        FoodItem("3", "Spinach", FRIDGE, today.plusDays(3), "Cindy Yang", today.minusDays(4), isShared = true),
        FoodItem("4", "Eggs", FRIDGE, today.plusDays(12), "Cindy Yang", today.minusDays(9), isShared = true),
        FoodItem("5", "Hummus", FRIDGE, today.plusDays(6), "Jordan Park", today.minusDays(2)),
        FoodItem("6", "Organic Paprika Powder", PANTRY, today.plusDays(30), "Maya Chen", today.minusDays(60), isShared = true),
        FoodItem("7", "Frozen Dumplings", FREEZER, today.plusDays(60), "Cindy Yang", today.minusDays(10)),
        FoodItem("8", "Cheddar", FRIDGE, today.plusDays(9), "Maya Chen", today.minusDays(5))
    )
}
