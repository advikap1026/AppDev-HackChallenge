package com.example.fridgeapp.data.model

data class Roommate(
    val id: String,
    val name: String,
    val username: String,
    val itemCount: Int = 0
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
    val id: String = "",
    val email: String = ""
) {
    val firstName: String get() = name.substringBefore(' ')
    val initial: String get() = name.firstOrNull()?.uppercase() ?: "?"
}

/** What "Is this your home?" shows before asking to join with an invite code. */
data class HousePreview(
    val name: String,
    val inviteCode: String,
    val memberNames: List<String>
)

/** One line on the shared shopping list. */
data class ShoppingEntry(
    val id: String,
    val name: String,
    val note: String?,            // e.g. "Ran out today"
    val checked: Boolean,
    val addedBy: String,          // roommate's name
    val checkedBy: String? = null
)

/** Which items the kitchen grid shows (the "Shared" dropdown in the design). */
enum class OwnershipFilter(val label: String) {
    ALL("All"), SHARED("Shared"), MINE("Mine only"), OTHERS("Others only")
}

enum class SortOrder(val label: String) {
    EXPIRY("Expiring first"), NAME("A to Z"), NEWEST("Newest")
}
