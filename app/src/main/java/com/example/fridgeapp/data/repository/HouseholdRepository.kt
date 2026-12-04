package com.example.fridgeapp.data.repository

import android.util.Log
import com.example.fridgeapp.data.SampleData
import com.example.fridgeapp.data.model.HousePreview
import com.example.fridgeapp.data.model.Household
import com.example.fridgeapp.data.model.Roommate
import com.example.fridgeapp.data.network.ApiClient
import com.example.fridgeapp.data.network.ApiException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.json.JSONObject

/**
 * The house, its roommates and pending join requests.
 *
 * When the user logged in through the backend every action goes to the API
 * (/api/households/...). In offline demo mode the same actions just change local sample data.
 */
class HouseholdRepository(
    private val api: ApiClient,
    private val users: UserRepository,
    seed: Household = SampleData.household
) {
    private val _household = MutableStateFlow<Household?>(seed)
    val household: StateFlow<Household?> = _household.asStateFlow()

    private val online get() = users.isOnline.value

    suspend fun refresh() {
        if (!online) return
        runCatching { parse(JSONObject(api.get("/api/households/me/"))) }
            .onSuccess { _household.value = it }
            .onFailure { Log.w(TAG, "Couldn't load household", it) }
    }

    suspend fun acceptRequest(id: String) {
        if (online) {
            send { parse(JSONObject(api.post("/api/households/requests/$id/accept/"))) }
            return
        }
        _household.update { house ->
            house ?: return@update null
            val person = house.joinRequests.firstOrNull { it.id == id } ?: return@update house
            house.copy(roommates = house.roommates + person, joinRequests = house.joinRequests - person)
        }
    }

    suspend fun declineRequest(id: String) {
        if (online) {
            send { parse(JSONObject(api.delete("/api/households/requests/$id/"))) }
            return
        }
        _household.update { house -> house?.copy(joinRequests = house.joinRequests.filterNot { it.id == id }) }
    }

    suspend fun leaveHouse() {
        if (online) {
            send {
                api.post("/api/households/leave/")
                null
            }
            return
        }
        _household.value = null
    }

    /** Returns an error message, or null when the house was created. */
    suspend fun createHouse(name: String): String? {
        val clean = name.trim()
        if (clean.isEmpty()) return "Give your house a name"
        if (!online) {
            _household.value = Household(clean, "NEW-001", emptyList(), emptyList())
            return null
        }
        return try {
            _household.value = parse(JSONObject(api.post("/api/households/", JSONObject().put("name", clean))))
            null
        } catch (e: ApiException) {
            e.message ?: "Couldn't create the house"
        } catch (e: Exception) {
            "Can't reach the server right now"
        }
    }

    /** Looks up a house by invite code for the "Is this your home?" dialog. */
    suspend fun preview(code: String): PreviewResult {
        val clean = code.trim().uppercase()
        if (!Regex("[A-Z0-9]{3}-[0-9]{3}").matches(clean)) return PreviewResult.Error("Codes look like A3D-123")
        if (!online) {
            val demo = SampleData.household
            return PreviewResult.Found(HousePreview(demo.name, clean, listOf(SampleData.me.name) + demo.roommates.map { it.name }))
        }
        return try {
            val house = JSONObject(api.get("/api/households/preview/?invite_code=$clean")).getJSONObject("household")
            val members = house.optJSONArray("members")
            val names = (0 until (members?.length() ?: 0)).map { members!!.getJSONObject(it).optString("name") }
            PreviewResult.Found(HousePreview(house.optString("name"), house.optString("invite_code"), names))
        } catch (e: ApiException) {
            PreviewResult.Error(e.message ?: "No house uses that code")
        } catch (e: Exception) {
            PreviewResult.Error("Can't reach the server right now")
        }
    }

    suspend fun joinHouse(code: String): JoinResult {
        val clean = code.trim().uppercase()
        if (!Regex("[A-Z0-9]{3}-[0-9]{3}").matches(clean)) return JoinResult.Error("Codes look like A3D-123")
        if (!online) {
            _household.value = Household("New House", clean, emptyList(), emptyList())
            return JoinResult.Joined
        }
        return try {
            val response = JSONObject(api.post("/api/households/join/", JSONObject().put("invite_code", clean)))
            if (response.optString("status") == "joined") {
                _household.value = parse(response)
                JoinResult.Joined
            } else {
                JoinResult.Requested
            }
        } catch (e: ApiException) {
            JoinResult.Error(e.message ?: "Couldn't join")
        } catch (e: Exception) {
            JoinResult.Error("Can't reach the server right now")
        }
    }

    private suspend fun send(call: suspend () -> Household?) {
        try {
            _household.value = call()
        } catch (e: Exception) {
            Log.w(TAG, "Household update failed", e)
        }
    }

    /** Reads `{"household": {...}}` from the API. Roommates leave out the logged-in user. */
    private fun parse(json: JSONObject): Household? {
        val house = json.optJSONObject("household") ?: return null
        val myId = users.user.value.id
        val members = house.optJSONArray("members")
        val requests = house.optJSONArray("join_requests")
        val roommates = mutableListOf<Roommate>()
        for (i in 0 until (members?.length() ?: 0)) {
            val member = members!!.getJSONObject(i)
            val id = member.opt("id").toString()
            if (id != myId) roommates += Roommate(id, member.optString("name"), member.optString("username"), member.optInt("item_count"))
        }
        val joinRequests = mutableListOf<Roommate>()
        for (i in 0 until (requests?.length() ?: 0)) {
            val request = requests!!.getJSONObject(i)
            val person = request.getJSONObject("user")
            joinRequests += Roommate(request.opt("id").toString(), person.optString("name"), person.optString("username"))
        }
        return Household(
            name = house.optString("name"),
            inviteCode = house.optString("invite_code"),
            roommates = roommates,
            joinRequests = joinRequests
        )
    }

    sealed class PreviewResult {
        data class Found(val house: HousePreview) : PreviewResult()
        data class Error(val message: String) : PreviewResult()
    }

    sealed class JoinResult {
        data object Joined : JoinResult()
        data object Requested : JoinResult()
        data class Error(val message: String) : JoinResult()
    }

    private companion object {
        const val TAG = "HouseholdRepository"
    }
}
