package com.example.fridgeapp.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.sp
import com.example.fridgeapp.ui.theme.Nunito
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.fridgeapp.R
import com.example.fridgeapp.ui.theme.Blue
import com.example.fridgeapp.ui.theme.BlueTint
import com.example.fridgeapp.ui.theme.Cream
import com.example.fridgeapp.ui.theme.FridgeAppTheme
import com.example.fridgeapp.ui.theme.Ink
import com.example.fridgeapp.ui.theme.Muted
import com.example.fridgeapp.ui.theme.White

enum class BottomTab(@param:DrawableRes val icon: Int, val label: String) {
    KITCHEN(R.drawable.ic_nav_home, "Kitchen"),
    SHOPPING(R.drawable.ic_nav_list, "Shopping list"),
    SETTINGS(R.drawable.ic_nav_settings, "Settings")
}

/** White bar with three icon tabs; the selected one sits on a pale blue rounded square. */
@Composable
fun AppBottomBar(
    selected: BottomTab?,
    onSelect: (BottomTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier
            .fillMaxWidth()
            .shadow(8.dp, ambientColor = Ink.copy(alpha = 0.08f), spotColor = Ink.copy(alpha = 0.12f))
            .background(White)
            .navigationBarsPadding()
    ) {
        Row(
            Modifier.fillMaxWidth().height(70.dp),
            horizontalArrangement = Arrangement.spacedBy(50.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomTab.entries.forEach { tab ->
                val isSelected = tab == selected
                Box(
                    Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isSelected) BlueTint else White)
                        .clickable { onSelect(tab) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painterResource(tab.icon),
                        contentDescription = tab.label,
                        tint = if (isSelected) Blue else Muted,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

/** The round blue "+" that floats above the bar on the right. Opens a small "Pantry / Grocery List" menu. */
@Composable
fun AddFab(onAddPantry: () -> Unit, onAddGrocery: () -> Unit, modifier: Modifier = Modifier) {
    var open by remember { mutableStateOf(false) }
    Box(modifier) {
        Box(
            Modifier
                .size(66.dp)
                .shadow(10.dp, CircleShape, ambientColor = Blue.copy(alpha = 0.35f), spotColor = Blue.copy(alpha = 0.35f))
                .clip(CircleShape)
                .background(Blue)
                .border(4.dp, Cream, CircleShape)
                .clickable { open = !open },
            contentAlignment = Alignment.Center
        ) {
            Icon(painterResource(R.drawable.ic_plus), contentDescription = "Add", tint = White, modifier = Modifier.size(26.dp))
        }
        DropdownMenu(
            expanded = open,
            onDismissRequest = { open = false },
            containerColor = White,
            shape = RoundedCornerShape(10.dp),
            offset = DpOffset((-50).dp, 0.dp)
        ) {
            AddOption("Pantry") { open = false; onAddPantry() }
            HorizontalDivider(color = Blue, modifier = Modifier.padding(horizontal = 6.dp))
            AddOption("Grocery List") { open = false; onAddGrocery() }
        }
    }
}

@Composable
private fun AddOption(label: String, onClick: () -> Unit) {
    DropdownMenuItem(
        text = { Text(label, fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = Ink) },
        onClick = onClick,
        modifier = Modifier.width(150.dp)
    )
}

@Preview
@Composable
private fun AppBottomBarPreview() {
    FridgeAppTheme { AppBottomBar(selected = BottomTab.KITCHEN, onSelect = {}) }
}
