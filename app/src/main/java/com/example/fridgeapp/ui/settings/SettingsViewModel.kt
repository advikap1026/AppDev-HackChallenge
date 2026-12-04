package com.example.fridgeapp.ui.settings

import androidx.lifecycle.ViewModel
import com.example.fridgeapp.data.ServiceLocator
import com.example.fridgeapp.data.model.UserProfile
import com.example.fridgeapp.data.repository.UserRepository
import kotlinx.coroutines.flow.StateFlow

/** Profile, notification settings and the edit-profile screen. */
class SettingsViewModel(
    private val users: UserRepository = ServiceLocator.userRepository
) : ViewModel() {

    val user: StateFlow<UserProfile> = users.user

    fun setNotifyExpiring(on: Boolean) = users.setNotifyExpiring(on)
    fun setNotifyRoommateMessages(on: Boolean) = users.setNotifyRoommateMessages(on)

    fun rename(name: String) {
        if (name.isNotBlank()) users.rename(name.trim())
    }

    fun logOut() = users.logOut()
}
