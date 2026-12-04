package com.example.fridgeapp.data

import com.example.fridgeapp.data.network.ApiClient
import com.example.fridgeapp.data.repository.FoodRepository
import com.example.fridgeapp.data.repository.HouseholdRepository
import com.example.fridgeapp.data.repository.NetworkFoodRepository
import com.example.fridgeapp.data.repository.ShoppingRepository
import com.example.fridgeapp.data.repository.UserRepository

/** One shared instance of each repository, so every screen's ViewModel sees the same data. */
object ServiceLocator {
    private val api by lazy { ApiClient() }
    val userRepository: UserRepository by lazy { UserRepository(api) }
    val foodRepository: FoodRepository by lazy { NetworkFoodRepository(api) }
    val householdRepository: HouseholdRepository by lazy { HouseholdRepository(api, userRepository) }
    val shoppingRepository: ShoppingRepository by lazy { ShoppingRepository(api, userRepository) }
}
