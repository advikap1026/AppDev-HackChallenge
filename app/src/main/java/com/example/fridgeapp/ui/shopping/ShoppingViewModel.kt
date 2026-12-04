package com.example.fridgeapp.ui.shopping

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fridgeapp.data.ServiceLocator
import com.example.fridgeapp.data.model.ShoppingEntry
import com.example.fridgeapp.data.repository.ShoppingRepository
import com.example.fridgeapp.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class ShoppingFilter(val label: String) {
    ALL("All"), TO_BUY("To buy"), MINE("Mine only"), OTHERS("Others only")
}

enum class ShoppingSort(val label: String) {
    NEWEST("Newest"), NAME("A to Z")
}

data class ShoppingUiState(
    val entries: List<ShoppingEntry> = emptyList(),   // filtered + sorted, grabbed ones last
    val filter: ShoppingFilter = ShoppingFilter.ALL,
    val sort: ShoppingSort = ShoppingSort.NEWEST,
    val query: String = "",
    val hasGrabbed: Boolean = false
)

/** Shopping list tab. */
class ShoppingViewModel(
    private val repo: ShoppingRepository = ServiceLocator.shoppingRepository,
    private val users: UserRepository = ServiceLocator.userRepository
) : ViewModel() {

    private data class Controls(
        val filter: ShoppingFilter = ShoppingFilter.ALL,
        val sort: ShoppingSort = ShoppingSort.NEWEST,
        val query: String = ""
    )

    private val controls = MutableStateFlow(Controls())

    val uiState: StateFlow<ShoppingUiState> =
        combine(repo.entries, users.user, controls) { entries, me, c ->
            val visible = entries
                .filter {
                    when (c.filter) {
                        ShoppingFilter.ALL -> true
                        ShoppingFilter.TO_BUY -> !it.checked
                        ShoppingFilter.MINE -> it.addedBy == me.name
                        ShoppingFilter.OTHERS -> it.addedBy != me.name
                    }
                }
                .filter { c.query.isBlank() || it.name.contains(c.query.trim(), ignoreCase = true) }
                .let { list -> if (c.sort == ShoppingSort.NAME) list.sortedBy { it.name.lowercase() } else list }
                .sortedBy { it.checked }   // stable sort: keeps the order above, grabbed items at the bottom
            ShoppingUiState(visible, c.filter, c.sort, c.query, entries.any { it.checked })
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ShoppingUiState())

    fun refresh() = viewModelScope.launch { repo.refresh() }

    fun onFilterChange(filter: ShoppingFilter) { controls.value = controls.value.copy(filter = filter) }
    fun onSortChange(sort: ShoppingSort) { controls.value = controls.value.copy(sort = sort) }
    fun onQueryChange(query: String) { controls.value = controls.value.copy(query = query) }

    fun toggle(entry: ShoppingEntry) = viewModelScope.launch { repo.setChecked(entry.id, !entry.checked) }

    /** Calls [onResult] with an error message (already on the list...) or null when added. */
    fun add(name: String, onResult: (String?) -> Unit) = viewModelScope.launch { onResult(repo.add(name)) }

    fun delete(entry: ShoppingEntry) = viewModelScope.launch { repo.remove(entry.id) }

    /** "Clear grabbed": removes everything that's been checked off. */
    fun clearGrabbed() = viewModelScope.launch {
        repo.entries.value.filter { it.checked }.forEach { repo.remove(it.id) }
    }
}
