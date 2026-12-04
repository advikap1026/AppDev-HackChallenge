package com.example.fridgeapp.ui.add

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fridgeapp.R
import com.example.fridgeapp.data.model.StorageLocation
import com.example.fridgeapp.ui.components.CardRow
import com.example.fridgeapp.ui.components.HouseSwitch
import com.example.fridgeapp.ui.components.IconTile
import com.example.fridgeapp.ui.components.PrimaryButton
import com.example.fridgeapp.ui.components.WhiteCard
import com.example.fridgeapp.ui.components.softShadow
import com.example.fridgeapp.ui.theme.Blue
import com.example.fridgeapp.ui.theme.Cream
import com.example.fridgeapp.ui.theme.FridgeAppTheme
import com.example.fridgeapp.ui.theme.Ink
import com.example.fridgeapp.ui.theme.Nunito
import com.example.fridgeapp.ui.theme.Placeholder
import com.example.fridgeapp.ui.theme.SageTint
import com.example.fridgeapp.ui.theme.White

private val shelfLifeOptions = listOf(3 to "3 days", 7 to "1 week", 14 to "2 weeks", 30 to "1 month")

/** Not a separate Figma frame yet, so it reuses the design's cards, chips and button. */
@Composable
fun AddItemScreen(
    onBack: () -> Unit,
    onSave: (name: String, location: StorageLocation, days: Int, shared: Boolean) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var location by remember { mutableStateOf(StorageLocation.FRIDGE) }
    var days by remember { mutableIntStateOf(7) }
    var shared by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .background(Cream)
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 22.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                Modifier.size(44.dp).softShadow(CircleShape).clip(CircleShape).background(White).clickable(onClick = onBack),
                contentAlignment = Alignment.Center
            ) {
                Icon(painterResource(R.drawable.ic_back), contentDescription = "Back", tint = Ink, modifier = Modifier.size(15.dp))
            }
            Text("Add groceries", fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 26.sp, color = Ink)
        }

        LabeledGroup("Name") {
            val fieldShape = RoundedCornerShape(16.dp)
            BasicTextField(
                value = name,
                onValueChange = { name = it },
                singleLine = true,
                textStyle = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Ink),
                cursorBrush = SolidColor(Ink),
                modifier = Modifier.fillMaxWidth().height(54.dp).softShadow(fieldShape).clip(fieldShape).background(White),
                decorationBox = { inner ->
                    Box(Modifier.fillMaxSize().padding(horizontal = 16.dp), contentAlignment = Alignment.CenterStart) {
                        if (name.isEmpty()) Text("e.g. Eggs", fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Placeholder)
                        inner()
                    }
                }
            )
        }

        LabeledGroup("Where's it going?") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StorageLocation.entries.forEach { option ->
                    ChoicePill(option.label, selected = option == location, modifier = Modifier.weight(1f)) { location = option }
                }
            }
        }

        LabeledGroup("Good for about…") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                shelfLifeOptions.forEach { (value, label) ->
                    ChoicePill(label, selected = value == days, modifier = Modifier.weight(1f)) { days = value }
                }
            }
        }

        WhiteCard {
            CardRow(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                leading = { IconTile(R.drawable.ic_house_small, SageTint) },
                label = "Share with house",
                sublabel = if (shared) "Roommates can take some" else "Only you",
                trailing = { HouseSwitch(shared, { shared = it }) }
            )
        }

        Spacer(Modifier.height(4.dp))
        PrimaryButton(
            text = "Put it away",
            enabled = name.isNotBlank(),
            onClick = { onSave(name, location, days, shared) }
        )
    }
}

@Composable
private fun LabeledGroup(label: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = Ink)
        content()
    }
}

@Composable
private fun ChoicePill(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier
            .height(44.dp)
            .softShadow(shape)
            .clip(shape)
            .background(if (selected) Blue else White)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(label, fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = if (selected) White else Ink)
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun AddItemScreenPreview() {
    FridgeAppTheme { AddItemScreen(onBack = {}, onSave = { _, _, _, _ -> }) }
}
