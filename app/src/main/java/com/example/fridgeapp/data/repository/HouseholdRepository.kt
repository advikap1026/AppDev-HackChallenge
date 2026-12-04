package com.example.fridgeapp.data.repository

import com.example.fridgeapp.data.SampleData
import com.example.fridgeapp.data.model.Household
import com.example.fridgeapp.data.model.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Household + roommates. In-memory for now; swap for backend calls once those routes exist. */
class HouseholdRepository(seed: Household = SampleData.household) {
    private val _household = MutableStateFlow<Household?>(seed)
    val household: StateFlow<Household?> = _household.asStateFlow()

    fun acceptRequest(id: String) = _household.update { house ->
        house ?: return@update null
        val person = house.joinRequests.firstOrNull { it.id == id } ?: return@update house
        house.copy(
            roommates = house.roommates + person,
            joinRequests = house.joinRequests - person
        )
    }

    fun declineRequest(id: String) = _household.update { house ->
        house?.copy(joinRequests = house.joinRequests.filterNot { it.id == id })
    }

    fun leaveHouse() {
        _household.value = null
    }

    /** Joining is faked: any code of the form ABC-123 works. */
    fun joinHouse(code: String): Boolean {
        val clean = code.trim().uppercase()
        if (!Regex("[A-Z0-9]{3}-[0-9]{3}").matches(clean)) return false
        _household.value = Household(
            name = "New House",
            inviteCode = clean,
            roommates = emptyList(),
            joinRequests = emptyList()
        )
        return true
    }
}

/** The logged-in user and their settings. */
class UserRepository(seed: UserProfile = SampleData.me) {
    private val _user = MutableStateFlow(seed)
    val user: StateFlow<UserProfile> = _user.asStateFlow()

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    fun logIn(username: String) {
        val handle = username.trim().removePrefix("@")
        // No real accounts yet: keep the profile, just remember the handle they typed
        if (handle.isNotBlank()) _user.update { it.copy(username = handle) }
        _isLoggedIn.value = true
    }

    fun logOut() {
        _isLoggedIn.value = false
    }

    fun rename(name: String) = _user.update { it.copy(name = name) }
    fun setNotifyExpiring(on: Boolean) = _user.update { it.copy(notifyExpiring = on) }
    fun setNotifyRoommateMessages(on: Boolean) = _user.update { it.copy(notifyRoommateMessages = on) }
}
