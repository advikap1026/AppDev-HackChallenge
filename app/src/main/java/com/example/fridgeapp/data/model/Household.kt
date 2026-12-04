package com.example.fridgeapp.data.model

data class Roommate(
    val id: String,
    val name: String,
    val username: String
) {
    val initial: String get() = name.firstOrNull()?.uppercase() ?: "?"
}

/** [joinRequests] use the join request's id as [Roommate.id], since that's what accept/decline need. */
data class Household(
    val name: String,
    val inviteCode: String,
    val roommates: List<Roommate>,
    val joinRequests: List<Roommate>
)

data class UserProfile(
    val name: String,
    val username: String,
    val notifyExpiring: Boolean = true,
    val notifyRoommateMessages: Boolean = true,
    val id: String = ""
) {
    val firstName: String get() = name.substringBefore(' ')
    val initial: String get() = name.firstOrNull()?.uppercase() ?: "?"
}

/** Which items the kitchen grid shows (the "Shared" dropdown in the design). */
enum class OwnershipFilter(val label: String) {
    ALL("All"), SHARED("Shared"), MINE("Mine only"), OTHERS("Others only")
}

enum class SortOrder(val label: String) {
    EXPIRY("Expiring first"), NAME("A to Z"), NEWEST("Newest")
}
