package com.example.fridgeapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fridgeapp.R
import com.example.fridgeapp.ui.theme.Ink
import com.example.fridgeapp.ui.theme.Nunito
import com.example.fridgeapp.ui.theme.Placeholder
import com.example.fridgeapp.ui.theme.Sand
import com.example.fridgeapp.ui.theme.White

/** "Shared ⌄" filter chip, "Sort By" chip and the search pill, used on the kitchen and shopping list. */
@Composable
fun <F, S> FilterBar(
    filterLabel: String,
    filterOptions: List<F>,
    selectedFilter: F,
    sortOptions: List<S>,
    selectedSort: S,
    optionLabel: (F) -> String,
    sortLabel: (S) -> String,
    query: String,
    onFilterChange: (F) -> Unit,
    onSortChange: (S) -> Unit,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var filterOpen by remember { mutableStateOf(false) }
    var sortOpen by remember { mutableStateOf(false) }

    Row(modifier.fillMaxWidth().height(26.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box {
            Chip(
                text = filterLabel,
                trailing = { Chevron(up = filterOpen) },
                onClick = { filterOpen = true }
            )
            DropdownMenu(
                expanded = filterOpen,
                onDismissRequest = { filterOpen = false },
                containerColor = White,
                shape = RoundedCornerShape(8.dp)
            ) {
                filterOptions.forEach { option ->
                    MenuOption(optionLabel(option), selected = option == selectedFilter) {
                        onFilterChange(option)
                        filterOpen = false
                    }
                }
            }
        }
        Box {
            Chip(
                text = "Sort By",
                trailing = { Chevron(up = sortOpen) },
                onClick = { sortOpen = true }
            )
            DropdownMenu(
                expanded = sortOpen,
                onDismissRequest = { sortOpen = false },
                containerColor = White,
                shape = RoundedCornerShape(8.dp)
            ) {
                sortOptions.forEach { option ->
                    MenuOption(sortLabel(option), selected = option == selectedSort) {
                        onSortChange(option)
                        sortOpen = false
                    }
                }
            }
        }
        SearchPill(query, onQueryChange, Modifier.weight(1f))
    }
}

@Composable
private fun Chevron(up: Boolean) {
    Icon(
        painterResource(R.drawable.ic_chevron),
        contentDescription = null,
        tint = Ink,
        modifier = Modifier.size(width = 8.dp, height = 5.dp).rotate(if (up) 0f else 180f)
    )
}

@Composable
private fun MenuOption(label: String, selected: Boolean, onClick: () -> Unit) {
    DropdownMenuItem(
        text = { Text(label, fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, color = Ink) },
        onClick = onClick,
        trailingIcon = if (selected) {
            { Icon(painterResource(R.drawable.ic_check), contentDescription = "Selected", tint = Ink, modifier = Modifier.size(width = 10.dp, height = 8.dp)) }
        } else null,
        modifier = Modifier
            .padding(horizontal = 4.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) Sand else Color.Transparent)
            .height(34.dp)
    )
}

@Composable
private fun SearchPill(query: String, onQueryChange: (String) -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(17.dp)
    BasicTextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        textStyle = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = Ink),
        cursorBrush = SolidColor(Ink),
        modifier = modifier
            .height(26.dp)
            .softShadow(shape)
            .clip(shape)
            .background(White),
        decorationBox = { inner ->
            Box(Modifier.fillMaxSize().padding(horizontal = 12.dp), contentAlignment = Alignment.CenterStart) {
                if (query.isEmpty()) {
                    Text("Search", fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = Placeholder)
                }
                inner()
            }
        }
    )
}

