package com.example.fridgeapp.ui.shopping

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fridgeapp.R
import com.example.fridgeapp.data.SampleData
import com.example.fridgeapp.data.model.ShoppingEntry
import com.example.fridgeapp.ui.components.FilterBar
import com.example.fridgeapp.ui.components.InitialAvatar
import com.example.fridgeapp.ui.components.WhiteCard
import com.example.fridgeapp.ui.theme.Blue
import com.example.fridgeapp.ui.theme.Cream
import com.example.fridgeapp.ui.theme.Divider
import com.example.fridgeapp.ui.theme.FridgeAppTheme
import com.example.fridgeapp.ui.theme.Ink
import com.example.fridgeapp.ui.theme.Muted
import com.example.fridgeapp.ui.theme.Nunito
import com.example.fridgeapp.ui.theme.Rust
import com.example.fridgeapp.ui.theme.Sage

private val GrabbedGreen = Color(0xFF4D7449)
private val BoxOutline = Color(0xFF6B6259)

@Composable
fun ShoppingScreen(viewModel: ShoppingViewModel) {
    val state by viewModel.uiState.collectAsState()
    LaunchedEffect(Unit) { viewModel.refresh() }
    ShoppingContent(
        state = state,
        onFilterChange = viewModel::onFilterChange,
        onSortChange = viewModel::onSortChange,
        onQueryChange = viewModel::onQueryChange,
        onToggle = viewModel::toggle,
        onDelete = viewModel::delete,
        onClearGrabbed = viewModel::clearGrabbed
    )
}

@Composable
fun ShoppingContent(
    state: ShoppingUiState,
    onFilterChange: (ShoppingFilter) -> Unit,
    onSortChange: (ShoppingSort) -> Unit,
    onQueryChange: (String) -> Unit,
    onToggle: (ShoppingEntry) -> Unit,
    onDelete: (ShoppingEntry) -> Unit,
    onClearGrabbed: () -> Unit
) {
    LazyColumn(
        Modifier.fillMaxSize().background(Cream),
        contentPadding = PaddingValues(start = 22.dp, end = 22.dp, top = 30.dp, bottom = 32.dp)
    ) {
        item {
            Text("Shopping list", fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 26.sp, color = Ink)
            Spacer(Modifier.height(40.dp))
            FilterBar(
                filterLabel = state.filter.label,
                filterOptions = ShoppingFilter.entries,
                selectedFilter = state.filter,
                sortOptions = ShoppingSort.entries,
                selectedSort = state.sort,
                optionLabel = { it.label },
                sortLabel = { it.label },
                query = state.query,
                onFilterChange = onFilterChange,
                onSortChange = onSortChange,
                onQueryChange = onQueryChange
            )
            Spacer(Modifier.height(15.dp))
        }
        item {
            WhiteCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                    if (state.entries.isEmpty()) {
                        Text(
                            if (state.query.isBlank()) "Nothing on the list. Tap + to add something." else "Nothing matches \"${state.query}\"",
                            fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Muted,
                            modifier = Modifier.padding(vertical = 20.dp)
                        )
                    }
                    state.entries.forEachIndexed { index, entry ->
                        key(entry.id) {
                            if (index > 0) HorizontalDivider(color = Divider)
                            SwipeToDelete(onDelete = { onDelete(entry) }) {
                                ShoppingRow(entry, onToggle = { onToggle(entry) })
                            }
                        }
                    }
                }
            }
        }
        if (state.entries.isNotEmpty()) {
            item {
                Row(
                    Modifier.fillMaxWidth().padding(start = 4.dp, end = 4.dp, top = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Swipe left to delete", fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Muted)
                    if (state.hasGrabbed) {
                        Text(
                            "Clear grabbed",
                            fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = Blue,
                            modifier = Modifier.clickable(onClick = onClearGrabbed)
                        )
                    }
                }
            }
        }
    }
}

/** Swipe a row to the left to delete it; a red "Delete" shows underneath while swiping. */
@Suppress("DEPRECATION")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeToDelete(onDelete: () -> Unit, content: @Composable () -> Unit) {
    val state = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) onDelete()
            value == SwipeToDismissBoxValue.EndToStart
        }
    )
    SwipeToDismissBox(
        state = state,
        enableDismissFromStartToEnd = false,
        backgroundContent = {
            Box(
                Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp)).background(Rust).padding(horizontal = 16.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Text("Delete", fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 14.sp, color = Color.White)
            }
        }
    ) {
        Box(Modifier.background(Color.White)) { content() }
    }
}

@Composable
private fun ShoppingRow(entry: ShoppingEntry, onToggle: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(65.dp).clickable(onClick = onToggle),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CheckBox(entry.checked)
        Column(Modifier.weight(1f)) {
            Text(
                entry.name,
                fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp,
                color = if (entry.checked) Muted else Ink,
                textDecoration = if (entry.checked) TextDecoration.LineThrough else null
            )
            val sub = when {
                entry.checked -> "Grabbed by ${entry.checkedBy?.substringBefore(' ') ?: "someone"}"
                else -> entry.note
            }
            if (sub != null) {
                Text(
                    sub,
                    fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 12.sp,
                    color = when {
                        entry.checked -> GrabbedGreen
                        sub.contains("ran out", ignoreCase = true) || sub.contains("expired", ignoreCase = true) -> Rust
                        else -> Muted
                    }
                )
            }
        }
        InitialAvatar(entry.addedBy.ifBlank { "?" }, 26.dp, fontSize = 11.sp)
    }
}

@Composable
private fun CheckBox(checked: Boolean) {
    val shape = RoundedCornerShape(3.dp)
    Box(
        Modifier
            .size(24.dp)
            .clip(shape)
            .then(if (checked) Modifier.background(Sage) else Modifier.border(2.dp, BoxOutline, shape)),
        contentAlignment = Alignment.Center
    ) {
        if (checked) Icon(painterResource(R.drawable.ic_check_box), contentDescription = "Grabbed", tint = Color.White, modifier = Modifier.size(20.dp))
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 700)
@Composable
private fun ShoppingPreview() {
    FridgeAppTheme {
        ShoppingContent(ShoppingUiState(SampleData.shopping, hasGrabbed = true), {}, {}, {}, {}, {}, {})
    }
}
