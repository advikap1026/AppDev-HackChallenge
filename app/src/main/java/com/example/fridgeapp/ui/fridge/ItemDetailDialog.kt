package com.example.fridgeapp.ui.fridge

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.fridgeapp.R
import com.example.fridgeapp.data.SampleData
import com.example.fridgeapp.data.model.FoodItem
import com.example.fridgeapp.ui.components.CardRow
import com.example.fridgeapp.ui.components.FoodPhoto
import com.example.fridgeapp.ui.components.HouseSwitch
import com.example.fridgeapp.ui.components.IconTile
import com.example.fridgeapp.ui.components.OwnerTag
import com.example.fridgeapp.ui.components.PrimaryButton
import com.example.fridgeapp.ui.components.WhiteCard
import com.example.fridgeapp.ui.theme.Cream
import com.example.fridgeapp.ui.theme.FridgeAppTheme
import com.example.fridgeapp.ui.theme.Ink
import com.example.fridgeapp.ui.theme.Muted
import com.example.fridgeapp.ui.theme.Nunito
import com.example.fridgeapp.ui.theme.Rust
import com.example.fridgeapp.ui.theme.Sage
import com.example.fridgeapp.ui.theme.SageTint
import com.example.fridgeapp.ui.theme.Sand
import java.time.format.DateTimeFormatter

private val shortDate = DateTimeFormatter.ofPattern("MMM d")

/** "Extra Details" frame: a cream card floating over the kitchen. */
@Composable
fun ItemDetailDialog(
    item: FoodItem,
    isMine: Boolean,
    onClose: () -> Unit,
    onSharedChange: (Boolean) -> Unit,
    onRename: (String) -> Unit,
    onToss: () -> Unit,
    onRequest: () -> Unit
) {
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        ItemDetailCard(item, isMine, onClose, onSharedChange, onRename, onToss, onRequest)
    }
}

@Composable
fun ItemDetailCard(
    item: FoodItem,
    isMine: Boolean,
    onClose: () -> Unit,
    onSharedChange: (Boolean) -> Unit,
    onRename: (String) -> Unit,
    onToss: () -> Unit,
    onRequest: () -> Unit
) {
    var renaming by remember { mutableStateOf(false) }

    Column(
        Modifier
            .padding(horizontal = 20.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(32.dp))
            .background(Cream)
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 24.dp)
    ) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
            Box(
                Modifier.size(44.dp).clip(CircleShape).clickable(onClick = onClose),
                contentAlignment = Alignment.Center
            ) {
                Icon(painterResource(R.drawable.ic_close), contentDescription = "Close", tint = Ink, modifier = Modifier.size(20.dp))
            }
        }

        FoodPhoto(item, height = 209.dp, modifier = Modifier.padding(horizontal = 5.dp), initialSize = 72)
        Spacer(Modifier.height(6.dp))

        Row(Modifier.padding(horizontal = 5.dp), verticalAlignment = Alignment.Top) {
            Text(
                item.name,
                fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 28.sp, color = Ink,
                lineHeight = 38.sp,
                modifier = Modifier.weight(1f, fill = false)
            )
            if (isMine) {
                Box(
                    Modifier.padding(start = 6.dp, top = 6.dp).size(28.dp).clip(CircleShape).clickable { renaming = true },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(painterResource(R.drawable.ic_edit_title), contentDescription = "Rename", tint = Color.Unspecified, modifier = Modifier.size(width = 14.dp, height = 36.dp))
                }
            }
        }
        OwnerTag(if (isMine) "You" else item.ownerName, avatarSize = 21.dp, fontSizeSp = 13f, modifier = Modifier.padding(horizontal = 5.dp))
        Spacer(Modifier.height(14.dp))

        ExpiryCard(item)
        Spacer(Modifier.height(13.dp))

        WhiteCard {
            CardRow(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                leading = { IconTile(R.drawable.ic_house_small, SageTint) },
                label = if (isMine) "Share with house" else "Shared with house",
                sublabel = if (isMine) {
                    if (item.isShared) "Roommates can take some" else "Only you"
                } else null,
                trailing = {
                    if (isMine) HouseSwitch(item.isShared, onSharedChange)
                }
            )
        }
        Spacer(Modifier.height(13.dp))

        if (isMine) {
            PrimaryButton("Remove from kitchen", onClick = onToss, icon = R.drawable.ic_check)
        } else {
            PrimaryButton("Ask for some", onClick = onRequest, icon = R.drawable.ic_send, enabled = item.isShared)
        }
    }

    if (renaming) {
        RenameDialog(
            current = item.name,
            onDismiss = { renaming = false },
            onSave = {
                onRename(it)
                renaming = false
            }
        )
    }
}

@Composable
private fun ExpiryCard(item: FoodItem) {
    val days = item.daysLeft()
    WhiteCard {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                Text(
                    item.expiryLabel(),
                    fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp,
                    color = if (days <= 1) Rust else Ink
                )
                Text(item.expiresOn.format(shortDate), fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Muted)
            }
            Box(Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)).background(Sand)) {
                Box(
                    Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(item.lifeUsed().coerceAtLeast(0.03f))
                        .clip(RoundedCornerShape(5.dp))
                        .background(if (days <= 1) Rust else Sage)
                )
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Bought ${item.boughtOn.format(shortDate)}", fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Muted)
                Text("Expires ${item.expiresOn.format(shortDate)}", fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Muted)
            }
        }
    }
}

@Composable
private fun RenameDialog(current: String, onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var text by remember { mutableStateOf(current) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Cream,
        title = { Text("Rename item", fontFamily = Nunito, fontWeight = FontWeight.Black, color = Ink) },
        text = { OutlinedTextField(value = text, onValueChange = { text = it }, singleLine = true) },
        confirmButton = { TextButton(onClick = { onSave(text) }, enabled = text.isNotBlank()) { Text("Save") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Preview(showBackground = true, backgroundColor = 0xFF8C8A86, widthDp = 390)
@Composable
private fun ItemDetailPreview() {
    FridgeAppTheme {
        Box(Modifier.width(390.dp).padding(vertical = 40.dp)) {
            ItemDetailCard(
                item = SampleData.items.first(),
                isMine = true,
                onClose = {}, onSharedChange = {}, onRename = {}, onToss = {}, onRequest = {}
            )
        }
    }
}
