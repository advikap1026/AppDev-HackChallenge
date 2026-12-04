package com.example.fridgeapp.ui.settings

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fridgeapp.R
import com.example.fridgeapp.data.SampleData
import com.example.fridgeapp.data.model.UserProfile
import com.example.fridgeapp.ui.components.CardRow
import com.example.fridgeapp.ui.components.HouseSwitch
import com.example.fridgeapp.ui.components.IconTile
import com.example.fridgeapp.ui.components.InitialAvatar
import com.example.fridgeapp.ui.components.SectionHeader
import com.example.fridgeapp.ui.components.WhiteCard
import com.example.fridgeapp.ui.components.softShadow
import com.example.fridgeapp.ui.theme.Clay
import com.example.fridgeapp.ui.theme.Cream
import com.example.fridgeapp.ui.theme.FridgeAppTheme
import com.example.fridgeapp.ui.theme.Ink
import com.example.fridgeapp.ui.theme.Muted
import com.example.fridgeapp.ui.theme.Nunito
import com.example.fridgeapp.ui.theme.Peach
import com.example.fridgeapp.ui.theme.Rust
import com.example.fridgeapp.ui.theme.White

@Composable
fun SettingsScreen(viewModel: SettingsViewModel, onEditProfile: () -> Unit, onLoggedOut: () -> Unit) {
    val user by viewModel.user.collectAsState()
    SettingsContent(
        user = user,
        onEditProfile = onEditProfile,
        onNotifyExpiring = viewModel::setNotifyExpiring,
        onNotifyMessages = viewModel::setNotifyRoommateMessages,
        onLogOut = {
            viewModel.logOut()
            onLoggedOut()
        }
    )
}

@Composable
fun SettingsContent(
    user: UserProfile,
    onEditProfile: () -> Unit,
    onNotifyExpiring: (Boolean) -> Unit,
    onNotifyMessages: (Boolean) -> Unit,
    onLogOut: () -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .background(Cream)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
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
            WhiteCard(Modifier.fillMaxWidth()) {
                CardRow(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                    leading = { IconTile(R.drawable.ic_nav_bell, Clay, iconSize = 20.dp) },
                    label = "Roommate Messages",
                    trailing = { HouseSwitch(user.notifyRoommateMessages, onNotifyMessages) }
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

@Preview(showBackground = true, widthDp = 390, heightDp = 700)
@Composable
private fun SettingsScreenPreview() {
    FridgeAppTheme {
        SettingsContent(SampleData.me, onEditProfile = {}, onNotifyExpiring = {}, onNotifyMessages = {}, onLogOut = {})
    }
}
