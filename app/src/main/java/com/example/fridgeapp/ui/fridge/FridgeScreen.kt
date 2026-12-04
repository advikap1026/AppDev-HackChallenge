package com.example.fridgeapp.ui.fridge

import android.widget.Toast
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fridgeapp.R
import com.example.fridgeapp.data.SampleData
import com.example.fridgeapp.data.model.FoodItem
import com.example.fridgeapp.data.model.OwnershipFilter
import com.example.fridgeapp.data.model.SortOrder
import com.example.fridgeapp.ui.components.FilterBar
import com.example.fridgeapp.ui.components.FoodCard
import com.example.fridgeapp.ui.components.SectionHeader
import com.example.fridgeapp.ui.components.softShadow
import com.example.fridgeapp.ui.theme.Cream
import com.example.fridgeapp.ui.theme.FridgeAppTheme
import com.example.fridgeapp.ui.theme.Ink
import com.example.fridgeapp.ui.theme.Muted
import com.example.fridgeapp.ui.theme.Nunito
import com.example.fridgeapp.ui.theme.Placeholder
import com.example.fridgeapp.ui.theme.Sand
import com.example.fridgeapp.ui.theme.White
import java.time.LocalDate

@Composable
fun FridgeScreen(viewModel: FridgeViewModel) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    // Reload from the backend every time the kitchen opens (after logging in, joining a house...)
    LaunchedEffect(Unit) { viewModel.refresh() }

    LaunchedEffect(state.message) {
        state.message?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.messageShown()
        }
    }

    FridgeContent(
        state = state,
        onFilterChange = viewModel::onFilterChange,
        onSortChange = viewModel::onSortChange,
        onQueryChange = viewModel::onQueryChange,
        onOpenItem = viewModel::openItem
    )

    state.selectedItem?.let { item ->
        ItemDetailDialog(
            item = item,
            isMine = state.isMine(item),
            onClose = viewModel::closeItem,
            onSharedChange = { viewModel.setShared(item, it) },
            onRename = { viewModel.rename(item, it) },
            onToss = { viewModel.tossItem(item) },
            onAddToGrocery = { viewModel.addToGrocery(item) }
        )
    }
}

@Composable
fun FridgeContent(
    state: FridgeUiState,
    onFilterChange: (OwnershipFilter) -> Unit,
    onSortChange: (SortOrder) -> Unit,
    onQueryChange: (String) -> Unit,
    onOpenItem: (FoodItem) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Cream),
        contentPadding = PaddingValues(top = 24.dp, bottom = 32.dp)
    ) {
        item {
            Column(Modifier.padding(horizontal = 25.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(state.houseName, fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Muted)
                Text("Hi ${state.firstName}!", fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 26.sp, color = Ink)
            }
            Spacer(Modifier.height(18.dp))
        }

        if (state.urgent.isNotEmpty()) {
            item {
                SectionHeader("Urgent", icon = R.drawable.ic_clock, modifier = Modifier.padding(horizontal = 22.dp))
                Spacer(Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 22.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(state.urgent, key = { it.id }) { item ->
                        FoodCard(
                            item = item,
                            isMine = state.isMine(item),
                            onOpen = { onOpenItem(item) },
                            modifier = Modifier.width(151.dp).padding(vertical = 4.dp)
                        )
                    }
                }
                Spacer(Modifier.height(18.dp))
            }
        }

        item {
            SectionHeader("All Items", icon = R.drawable.ic_clock, modifier = Modifier.padding(horizontal = 25.dp))
            Spacer(Modifier.height(8.dp))
            FilterBar(
                filterLabel = state.filter.label,
                filterOptions = OwnershipFilter.entries,
                selectedFilter = state.filter,
                sortOptions = SortOrder.entries,
                selectedSort = state.sort,
                optionLabel = { it.label },
                sortLabel = { it.label },
                query = state.query,
                onFilterChange = onFilterChange,
                onSortChange = onSortChange,
                onQueryChange = onQueryChange,
                modifier = Modifier.padding(horizontal = 22.dp)
            )
            Spacer(Modifier.height(16.dp))
        }

        if (state.allItems.isEmpty()) {
            item {
                Text(
                    if (state.query.isBlank()) "Nothing here yet. Tap + to add groceries." else "No items match \"${state.query}\"",
                    fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Muted,
                    modifier = Modifier.padding(horizontal = 25.dp, vertical = 24.dp)
                )
            }
        }

        items(state.allItems.chunked(2), key = { row -> row.first().id }) { row ->
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                row.forEach { item ->
                    FoodCard(
                        item = item,
                        isMine = state.isMine(item),
                        onOpen = { onOpenItem(item) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun FridgeScreenPreview() {
    val items = SampleData.items
    FridgeAppTheme {
        FridgeContent(
            state = FridgeUiState(
                houseName = "Elm St. House",
                firstName = "Cindy",
                myName = "Cindy Yang",
                urgent = items.filter { it.daysLeft(LocalDate.now()) <= 3 },
                allItems = items
            ),
            onFilterChange = {}, onSortChange = {}, onQueryChange = {}, onOpenItem = {}
        )
    }
}
