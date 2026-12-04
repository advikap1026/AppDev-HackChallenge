package com.example.fridgeapp.data.repository

import android.util.Log
import com.example.fridgeapp.data.SampleData
import com.example.fridgeapp.data.model.UserProfile
import com.example.fridgeapp.data.network.ApiClient
import com.example.fridgeapp.data.network.ApiException
import com.example.fridgeapp.data.network.Session
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.json.JSONObject

/**
 * The logged-in user. Logging in goes through /api/login/ (or /api/register/).
 * If the server can't be reached at all, the app falls back to an offline demo with sample data.
 */
class UserRepository(
    private val api: ApiClient,
    seed: UserProfile = SampleData.me
) {
    private val _user = MutableStateFlow(seed)
    val user: StateFlow<UserProfile> = _user.asStateFlow()

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    /** True when logged in through the backend; false in offline demo mode. */
    private val _isOnline = MutableStateFlow(false)
    val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    /** Returns an error message to show, or null when logged in. */
    suspend fun logIn(username: String, password: String): String? =
        authenticate("/api/login/", JSONObject().put("username", username.trim()).put("password", password))

    suspend fun register(username: String, password: String): String? {
        val handle = username.trim().removePrefix("@")
        return authenticate(
            "/api/register/",
            JSONObject().put("username", handle).put("password", password).put("name", handle.replaceFirstChar { it.uppercase() })
        )
    }

    private suspend fun authenticate(path: String, body: JSONObject): String? = try {
        val response = JSONObject(api.post(path, body))
        Session.token = response.getString("token")
        _user.value = parseUser(response.getJSONObject("user"))
        _isOnline.value = true
        _isLoggedIn.value = true
        null
    } catch (e: ApiException) {
        e.message ?: "Couldn't log in"
    } catch (e: Exception) {
        // No server running: keep the demo profile so the app is still usable
        Log.w(TAG, "Backend unreachable, using offline demo", e)
        val handle = body.optString("username")
        if (handle.isNotBlank()) _user.update { it.copy(username = handle) }
        _isOnline.value = false
        _isLoggedIn.value = true
        null
    }

    suspend fun logOut() {
        if (_isOnline.value) runCatching { api.post("/api/logout/") }
        Session.token = null
        _isOnline.value = false
        _isLoggedIn.value = false
    }

    suspend fun setNotifyExpiring(on: Boolean) =
        save(JSONObject().put("notify_expiring", on)) { it.copy(notifyExpiring = on) }

    /**
     * Saves the Edit Profile screen. A blank [password] keeps the current one.
     * Returns an error message to show, or null when saved.
     */
    suspend fun updateProfile(name: String, username: String, email: String, password: String): String? {
        val cleanName = name.trim()
        val handle = username.trim().removePrefix("@").lowercase()
        val cleanEmail = email.trim()
        if (cleanName.isEmpty()) return "Name can't be empty"
        if (handle.isEmpty()) return "Username can't be empty"
        if (cleanEmail.isNotEmpty() && !android.util.Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) return "That email doesn't look right"
        if (password.isNotEmpty() && password.length < 4) return "Password needs at least 4 characters"
        if (!_isOnline.value) {
            _user.update { it.copy(name = cleanName, username = handle, email = cleanEmail) }
            return null
        }
        val changes = JSONObject().put("name", cleanName).put("username", handle).put("email", cleanEmail)
        if (password.isNotEmpty()) changes.put("password", password)
        return try {
            _user.value = parseUser(JSONObject(api.post("/api/users/me/", changes)))
            null
        } catch (e: ApiException) {
            e.message ?: "Couldn't save"
        } catch (e: Exception) {
            "Can't reach the server right now"
        }
    }

    /** Updates the screen right away, then saves to the server. */
    private suspend fun save(changes: JSONObject, local: (UserProfile) -> UserProfile) {
        _user.update(local)
        if (!_isOnline.value) return
        runCatching { parseUser(JSONObject(api.post("/api/users/me/", changes))) }
            .onSuccess { _user.value = it }
            .onFailure { Log.w(TAG, "Couldn't save profile", it) }
    }

    private fun parseUser(json: JSONObject) = UserProfile(
        id = json.opt("id")?.toString().orEmpty(),
        name = json.optString("name"),
        username = json.optString("username"),
        notifyExpiring = json.optBoolean("notify_expiring", true),
        email = if (json.isNull("email")) "" else json.optString("email")
    )

    private companion object {
        const val TAG = "UserRepository"
    }
}
