package com.example.fridgeapp.ui.household

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fridgeapp.R
import com.example.fridgeapp.data.SampleData
import com.example.fridgeapp.data.model.Household
import com.example.fridgeapp.ui.components.CardRow
import com.example.fridgeapp.ui.components.InitialAvatar
import com.example.fridgeapp.ui.components.PrimaryButton
import com.example.fridgeapp.ui.components.SectionHeader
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
import com.example.fridgeapp.ui.theme.Sand
import com.example.fridgeapp.ui.theme.White

@Composable
fun HouseholdScreen(viewModel: HouseholdViewModel) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var confirmLeave by remember { mutableStateOf(false) }

    LaunchedEffect(state.notice) {
        state.notice?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            viewModel.noticeShown()
        }
    }

    HouseholdContent(
        state = state,
        onShareCode = { house ->
            val send = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, "Join ${house.name} on housemaid with code ${house.inviteCode}")
            }
            context.startActivity(Intent.createChooser(send, "Share invite code"))
        },
        onAccept = { viewModel.accept(it) },
        onDecline = { viewModel.decline(it) },
        onJoin = viewModel::openJoin,
        onCreate = viewModel::openCreate,
        onLeave = { confirmLeave = true }
    )

    if (state.joinDialogOpen) {
        JoinDialog(
            error = state.joinError,
            onDismiss = viewModel::closeJoin,
            onJoin = { code -> viewModel.join(code) }
        )
    }
    if (state.createDialogOpen) {
        CreateHouseDialog(
            error = state.joinError,
            onDismiss = viewModel::closeJoin,
            onCreate = { name -> viewModel.create(name) }
        )
    }
    if (confirmLeave) {
        AlertDialog(
            onDismissRequest = { confirmLeave = false },
            containerColor = Cream,
            title = { Text("Leave ${state.household?.name}?", fontFamily = Nunito, fontWeight = FontWeight.Black, color = Ink) },
            text = { Text("You'll stop seeing this house's kitchen. You can rejoin with an invite code.", fontFamily = Nunito, fontWeight = FontWeight.Bold) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.leave()
                    confirmLeave = false
                }) { Text("Leave", color = Rust) }
            },
            dismissButton = { TextButton(onClick = { confirmLeave = false }) { Text("Stay") } }
        )
    }
}

@Composable
fun HouseholdContent(
    state: HouseholdUiState,
    onShareCode: (Household) -> Unit,
    onAccept: (String) -> Unit,
    onDecline: (String) -> Unit,
    onJoin: () -> Unit,
    onCreate: () -> Unit,
    onLeave: () -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .background(Cream)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Your house", fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 26.sp, color = Ink)

        val house = state.household
        if (house == null) {
            Text("You're not in a house yet. Ask a roommate for their invite code.", fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Muted)
            PrimaryButton("Join with an invite code", onClick = onJoin)
            Text(
                "Or start a new house",
                fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = Blue,
                modifier = Modifier.clickable(onClick = onCreate).padding(4.dp)
            )
        } else {
            HouseDetails(house, state.roommates, onShareCode, onAccept, onDecline, onJoin, onLeave)
        }
    }
}

@Composable
private fun HouseDetails(
    house: Household,
    roommates: List<RoommateRow>,
    onShareCode: (Household) -> Unit,
    onAccept: (String) -> Unit,
    onDecline: (String) -> Unit,
    onJoin: () -> Unit,
    onLeave: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        InviteCard(house, onShare = { onShareCode(house) })

        if (house.joinRequests.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader("Wants to join")
                house.joinRequests.forEach { person ->
                    WhiteCard(Modifier.fillMaxWidth()) {
                        CardRow(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                            leading = { InitialAvatar(person.name, 40.dp, fontSize = 15.sp) },
                            label = person.name,
                            sublabel = "@${person.username}",
                            trailing = {
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    RoundAction(R.drawable.ic_decline, "Decline ${person.name}", Sand, Ink) { onDecline(person.id) }
                                    RoundAction(R.drawable.ic_accept, "Accept ${person.name}", Sage, White) { onAccept(person.id) }
                                }
                            }
                        )
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionHeader("Roommates")
            WhiteCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(horizontal = 14.dp, vertical = 4.dp)) {
                    if (roommates.isEmpty()) {
                        Text("No roommates yet. Share your invite code!", fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Muted, modifier = Modifier.padding(vertical = 18.dp))
                    }
                    roommates.forEachIndexed { index, row ->
                        if (index > 0) HorizontalDivider(color = Divider)
                        CardRow(
                            leading = { InitialAvatar(row.roommate.name, 40.dp, fontSize = 15.sp) },
                            label = row.roommate.name,
                            trailing = {
                                Text(
                                    if (row.itemCount == 1) "1 item" else "${row.itemCount} items",
                                    fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Muted
                                )
                            }
                        )
                    }
                }
            }
        }

        Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Join another house", fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = Blue, modifier = Modifier.clickable(onClick = onJoin))
            Text("Leave house", fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = Rust, modifier = Modifier.clickable(onClick = onLeave))
        }
    }
}

@Composable
private fun InviteCard(house: Household, onShare: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Ink).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(painterResource(R.drawable.ic_house), contentDescription = null, tint = White, modifier = Modifier.size(22.dp))
            Text(house.name, fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 18.sp, color = White, modifier = Modifier.weight(1f))
            val count = house.roommates.size + 1
            Text(if (count == 1) "Just you" else "$count roommates", fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = White.copy(alpha = 0.85f))
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(
                Modifier.weight(1f).clip(RoundedCornerShape(16.dp)).background(White.copy(alpha = 0.12f)).padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Text("Invite code", fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = White.copy(alpha = 0.85f))
                Text(house.inviteCode, fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 24.sp, color = White, letterSpacing = 2.sp)
            }
            Column(
                Modifier.height(64.dp).clip(RoundedCornerShape(16.dp)).background(White).clickable(onClick = onShare).padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically)
            ) {
                Icon(painterResource(R.drawable.ic_share), contentDescription = null, tint = Ink, modifier = Modifier.size(20.dp))
                Text("Share", fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 14.sp, color = Ink)
            }
        }
    }
}

@Composable
private fun RoundAction(icon: Int, description: String, background: Color, tint: Color, onClick: () -> Unit) {
    Box(
        Modifier.size(44.dp).clip(CircleShape).background(background).clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(painterResource(icon), contentDescription = description, tint = tint, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun JoinDialog(error: String?, onDismiss: () -> Unit, onJoin: (String) -> Unit) {
    var code by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Cream,
        title = { Text("Join a house", fontFamily = Nunito, fontWeight = FontWeight.Black, color = Ink) },
        text = {
            OutlinedTextField(
                value = code,
                onValueChange = { code = it.uppercase().take(7) },
                label = { Text("Invite code") },
                placeholder = { Text("A3D-123") },
                isError = error != null,
                supportingText = if (error != null) { { Text(error) } } else null,
                singleLine = true
            )
        },
        confirmButton = { TextButton(onClick = { onJoin(code) }, enabled = code.isNotBlank()) { Text("Join") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun CreateHouseDialog(error: String?, onDismiss: () -> Unit, onCreate: (String) -> Unit) {
    var name by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Cream,
        title = { Text("Start a house", fontFamily = Nunito, fontWeight = FontWeight.Black, color = Ink) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("House name") },
                placeholder = { Text("Elm St. House") },
                isError = error != null,
                supportingText = if (error != null) { { Text(error) } } else null,
                singleLine = true
            )
        },
        confirmButton = { TextButton(onClick = { onCreate(name) }, enabled = name.isNotBlank()) { Text("Create") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun HouseholdScreenPreview() {
    val house = SampleData.household
    FridgeAppTheme {
        HouseholdContent(
            state = HouseholdUiState(house, house.roommates.map { RoommateRow(it, 4) }),
            onShareCode = {}, onAccept = {}, onDecline = {}, onJoin = {}, onCreate = {}, onLeave = {}
        )
    }
}
