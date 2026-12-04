package com.example.fridgeapp.ui.settings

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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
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
import com.example.fridgeapp.data.model.Household
import com.example.fridgeapp.ui.components.CardRow
import com.example.fridgeapp.ui.components.DeclineConfirmRow
import com.example.fridgeapp.ui.components.ErrorText
import com.example.fridgeapp.ui.components.FloatingCard
import com.example.fridgeapp.ui.components.HouseSwitch
import com.example.fridgeapp.ui.components.IconTile
import com.example.fridgeapp.ui.components.InitialAvatar
import com.example.fridgeapp.ui.components.OutlinedField
import com.example.fridgeapp.ui.components.SectionHeader
import com.example.fridgeapp.ui.components.SmallButton
import com.example.fridgeapp.ui.components.WhiteCard
import com.example.fridgeapp.ui.components.softShadow
import com.example.fridgeapp.ui.theme.Blue
import com.example.fridgeapp.ui.theme.Cream
import com.example.fridgeapp.ui.theme.Divider
import com.example.fridgeapp.ui.theme.FridgeAppTheme
import com.example.fridgeapp.ui.theme.Ink
import com.example.fridgeapp.ui.theme.Muted
import com.example.fridgeapp.ui.theme.Nunito
import com.example.fridgeapp.ui.theme.Peach
import com.example.fridgeapp.ui.theme.Rust
import com.example.fridgeapp.ui.theme.Sage
import com.example.fridgeapp.ui.theme.Sand
import com.example.fridgeapp.ui.theme.White

@Composable
fun SettingsScreen(viewModel: SettingsViewModel, onEditProfile: () -> Unit, onLoggedOut: () -> Unit) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(Unit) { viewModel.refresh() }
    LaunchedEffect(state.notice) {
        state.notice?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            viewModel.noticeShown()
        }
    }

    SettingsContent(
        state = state,
        onEditProfile = onEditProfile,
        onShareCode = { house ->
            val send = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, "Join ${house.name} on housemaid with code ${house.inviteCode}")
            }
            context.startActivity(Intent.createChooser(send, "Share invite code"))
        },
        onAccept = viewModel::accept,
        onDecline = viewModel::decline,
        onJoinAnother = { viewModel.openDialog(SettingsDialog.ADD_HOME) },
        onLeave = { viewModel.openDialog(SettingsDialog.LEAVE) },
        onLookUp = viewModel::lookUp,
        onStartHouse = { viewModel.openDialog(SettingsDialog.CREATE) },
        onNotifyExpiring = viewModel::setNotifyExpiring,
        onLogOut = { viewModel.logOut(onDone = onLoggedOut) }
    )

    when (state.dialog) {
        SettingsDialog.ADD_HOME -> FloatingCard(onDismiss = viewModel::closeDialog, background = Ink, radius = 24.dp) {
            AddHomeCard(error = state.error, busy = state.busy, onJoin = viewModel::lookUp)
        }
        SettingsDialog.CONFIRM_HOME -> state.preview?.let { preview ->
            FloatingCard(onDismiss = viewModel::closeDialog, radius = 24.dp) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(painterResource(R.drawable.ic_house_dark), contentDescription = null, tint = Color.Unspecified, modifier = Modifier.size(22.dp))
                        Text("Is this your home?", fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 18.sp, color = Ink)
                    }
                    WhiteCard(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(horizontal = 14.dp, vertical = 4.dp)) {
                            if (preview.memberNames.isEmpty()) {
                                Text("Nobody lives here yet", fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Muted, modifier = Modifier.padding(vertical = 18.dp))
                            }
                            preview.memberNames.forEachIndexed { index, name ->
                                if (index > 0) HorizontalDivider(color = Divider)
                                CardRow(leading = { InitialAvatar(name, 40.dp, fontSize = 15.sp) }, label = name)
                            }
                        }
                    }
                    WhiteCard(Modifier.fillMaxWidth()) {
                        CardRow(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                            leading = {
                                Box(Modifier.size(40.dp), contentAlignment = Alignment.Center) {
                                    Icon(painterResource(R.drawable.ic_location), contentDescription = null, tint = Color.Unspecified, modifier = Modifier.size(24.dp))
                                }
                            },
                            label = preview.name
                        )
                    }
                    ErrorText(state.error)
                    DeclineConfirmRow(
                        onDecline = viewModel::closeDialog,
                        onConfirm = viewModel::confirmJoin,
                        enabled = !state.busy,
                        modifier = Modifier.align(Alignment.End)
                    )
                }
            }
        }
        SettingsDialog.LEAVE -> FloatingCard(onDismiss = viewModel::closeDialog, radius = 24.dp) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(painterResource(R.drawable.ic_house_big), contentDescription = null, tint = Color.Unspecified, modifier = Modifier.size(42.dp))
                    Text("Are you sure you want to leave?", fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 24.sp, color = Ink, lineHeight = 33.sp)
                }
                DeclineConfirmRow(
                    onDecline = viewModel::closeDialog,
                    onConfirm = viewModel::leave,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        }
        SettingsDialog.CREATE -> FloatingCard(onDismiss = viewModel::closeDialog, radius = 24.dp) {
            var name by remember { mutableStateOf("") }
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("Start a house", fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 22.sp, color = Ink)
                OutlinedField("House name", name, { name = it }, placeholder = "Elm St. House")
                ErrorText(state.error)
                DeclineConfirmRow(
                    onDecline = viewModel::closeDialog,
                    onConfirm = { viewModel.create(name) },
                    declineText = "Cancel",
                    confirmText = "Create",
                    enabled = name.isNotBlank(),
                    modifier = Modifier.align(Alignment.End)
                )
            }
        }
        SettingsDialog.NONE -> Unit
    }
}

@Composable
fun SettingsContent(
    state: SettingsUiState,
    onEditProfile: () -> Unit,
    onShareCode: (Household) -> Unit,
    onAccept: (String) -> Unit,
    onDecline: (String) -> Unit,
    onJoinAnother: () -> Unit,
    onLeave: () -> Unit,
    onLookUp: (String) -> Unit,
    onStartHouse: () -> Unit,
    onNotifyExpiring: (Boolean) -> Unit,
    onLogOut: () -> Unit
) {
    val user = state.user
    Column(
        Modifier
            .fillMaxSize()
            .background(Cream)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 28.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        Row(Modifier.fillMaxWidth().height(64.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            InitialAvatar(user.name, 64.dp, fontSize = 26.sp)
            Column(Modifier.weight(1f)) {
                Text(user.name, fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 22.sp, color = Ink)
                Text("@${user.username}", fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Muted)
            }
            Box(
                Modifier.size(44.dp).softShadow(CircleShape).clip(CircleShape).background(White).clickable(onClick = onEditProfile),
                contentAlignment = Alignment.Center
            ) {
                Icon(painterResource(R.drawable.ic_pencil), contentDescription = "Edit profile", tint = Ink, modifier = Modifier.size(20.dp))
            }
        }

        val house = state.household
        if (house == null) {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Ink)) {
                AddHomeCard(error = state.error.takeIf { state.dialog == SettingsDialog.NONE }, busy = state.busy, onJoin = onLookUp)
            }
            Text(
                "Or start a new house",
                fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = Blue,
                modifier = Modifier.padding(horizontal = 4.dp).clickable(onClick = onStartHouse)
            )
        } else {
            HouseSection(house, onShareCode, onAccept, onDecline, onJoinAnother, onLeave)
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionHeader("Notifications")
            WhiteCard(Modifier.fillMaxWidth()) {
                CardRow(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                    leading = { IconTile(R.drawable.ic_eat_soon, Peach, iconSize = 22.dp) },
                    label = "Expiration Date",
                    trailing = { HouseSwitch(user.notifyExpiring, onNotifyExpiring) }
                )
            }
        }

        Text(
            "Log out",
            fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = Rust,
            modifier = Modifier.padding(horizontal = 4.dp).clickable(onClick = onLogOut)
        )
    }
}

/** Navy "Add your Home" card: invite code box + white Join button. Used inline and as a popup. */
@Composable
private fun AddHomeCard(error: String?, busy: Boolean, onJoin: (String) -> Unit) {
    var code by remember { mutableStateOf("") }
    Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(painterResource(R.drawable.ic_house), contentDescription = null, tint = White, modifier = Modifier.size(22.dp))
            Text("Add your Home", fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 18.sp, color = White)
        }
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(White.copy(alpha = 0.12f)).padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Text("Invite code", fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = White.copy(alpha = 0.85f))
            val style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 24.sp, color = White, letterSpacing = 2.sp)
            BasicTextField(
                value = code,
                onValueChange = { code = it.uppercase().take(7) },
                singleLine = true,
                textStyle = style,
                cursorBrush = SolidColor(White),
                modifier = Modifier.fillMaxWidth(),
                decorationBox = { inner ->
                    Box {
                        if (code.isEmpty()) Text("Insert code", style = style.copy(color = White.copy(alpha = 0.35f)))
                        inner()
                    }
                }
            )
        }
        if (error != null) Text(error, fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Peach)
        SmallButton(
            "Join", White, Ink,
            enabled = code.isNotBlank() && !busy,
            modifier = Modifier.align(Alignment.End),
            onClick = { onJoin(code) }
        )
    }
}

@Composable
private fun HouseSection(
    house: Household,
    onShareCode: (Household) -> Unit,
    onAccept: (String) -> Unit,
    onDecline: (String) -> Unit,
    onJoinAnother: () -> Unit,
    onLeave: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(15.dp)) {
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
                    if (house.roommates.isEmpty()) {
                        Text("No roommates yet. Share your invite code!", fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Muted, modifier = Modifier.padding(vertical = 18.dp))
                    }
                    house.roommates.forEachIndexed { index, mate ->
                        if (index > 0) HorizontalDivider(color = Divider)
                        CardRow(
                            leading = { InitialAvatar(mate.name, 40.dp, fontSize = 15.sp) },
                            label = mate.name,
                            trailing = {
                                Text(
                                    if (mate.itemCount == 1) "1 item" else "${mate.itemCount} items",
                                    fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Muted
                                )
                            }
                        )
                    }
                }
            }
        }

        Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Join another house", fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = Blue, modifier = Modifier.clickable(onClick = onJoinAnother))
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

@Preview(showBackground = true, widthDp = 390, heightDp = 900)
@Composable
private fun SettingsScreenPreview() {
    FridgeAppTheme {
        SettingsContent(
            SettingsUiState(SampleData.me, SampleData.household),
            onEditProfile = {}, onShareCode = {}, onAccept = {}, onDecline = {}, onJoinAnother = {}, onLeave = {},
            onLookUp = {}, onStartHouse = {}, onNotifyExpiring = {}, onLogOut = {}
        )
    }
}
