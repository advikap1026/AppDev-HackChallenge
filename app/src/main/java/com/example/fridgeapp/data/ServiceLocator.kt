package com.example.fridgeapp.data

import com.example.fridgeapp.data.repository.FoodRepository
import com.example.fridgeapp.data.repository.HouseholdRepository
import com.example.fridgeapp.data.repository.NetworkFoodRepository
import com.example.fridgeapp.data.repository.UserRepository

/** One shared instance of each repository, so every screen's ViewModel sees the same data. */
object ServiceLocator {
    val foodRepository: FoodRepository by lazy { NetworkFoodRepository() }
    val householdRepository: HouseholdRepository by lazy { HouseholdRepository() }
    val userRepository: UserRepository by lazy { UserRepository() }
}
