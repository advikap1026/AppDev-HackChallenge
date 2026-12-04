package com.example.fridgeapp.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fridgeapp.data.ServiceLocator
import com.example.fridgeapp.data.model.UserProfile
import com.example.fridgeapp.data.repository.UserRepository
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/** Profile, notification settings and the edit-profile screen. */
class SettingsViewModel(
    private val users: UserRepository = ServiceLocator.userRepository
) : ViewModel() {

    val user: StateFlow<UserProfile> = users.user

    fun setNotifyExpiring(on: Boolean) = viewModelScope.launch { users.setNotifyExpiring(on) }
    fun setNotifyRoommateMessages(on: Boolean) = viewModelScope.launch { users.setNotifyRoommateMessages(on) }

    fun rename(name: String) = viewModelScope.launch {
        if (name.isNotBlank() && name.trim() != user.value.name) users.rename(name.trim())
    }

    fun logOut(onDone: () -> Unit) = viewModelScope.launch {
        users.logOut()
        onDone()
    }
}
