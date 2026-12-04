package com.example.fridgeapp.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fridgeapp.R
import com.example.fridgeapp.data.SampleData
import com.example.fridgeapp.data.model.UserProfile
import com.example.fridgeapp.ui.components.ErrorText
import com.example.fridgeapp.ui.components.InitialAvatar
import com.example.fridgeapp.ui.components.OutlinedField
import com.example.fridgeapp.ui.components.SaveButton
import com.example.fridgeapp.ui.components.softShadow
import com.example.fridgeapp.ui.theme.Cream
import com.example.fridgeapp.ui.theme.FridgeAppTheme
import com.example.fridgeapp.ui.theme.Ink
import com.example.fridgeapp.ui.theme.White

@Composable
fun EditProfileScreen(viewModel: SettingsViewModel, onBack: () -> Unit) {
    val state by viewModel.uiState.collectAsState()
    DisposableEffect(Unit) { onDispose { viewModel.clearError() } }
    EditProfileContent(
        user = state.user,
        error = state.error,
        busy = state.busy,
        onBack = onBack,
        onSave = { name, username, email, password ->
            viewModel.saveProfile(name, username, email, password, onSaved = onBack)
        }
    )
}

/** "profile" frame: back arrow, big avatar with a pencil, Name / username / Email / Password, Save. */
@Composable
fun EditProfileContent(
    user: UserProfile,
    error: String?,
    busy: Boolean,
    onBack: () -> Unit,
    onSave: (name: String, username: String, email: String, password: String) -> Unit
) {
    var name by remember(user) { mutableStateOf(user.name) }
    var username by remember(user) { mutableStateOf("@${user.username}") }
    var email by remember(user) { mutableStateOf(user.email) }
    var password by remember { mutableStateOf("") }

    Column(
        Modifier
            .fillMaxSize()
            .background(Cream)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            Modifier.size(40.dp).clip(CircleShape).clickable(onClick = onBack),
            contentAlignment = Alignment.CenterStart
        ) {
            Icon(painterResource(R.drawable.ic_back), contentDescription = "Back", tint = Color.Unspecified, modifier = Modifier.size(15.dp))
        }

        Box(Modifier.padding(start = 3.dp, bottom = 14.dp)) {
            InitialAvatar(name.ifBlank { "?" }, 119.dp, fontSize = 48.sp)
            Box(
                Modifier
                    .align(Alignment.BottomEnd)
                    .padding(start = 97.dp)
                    .size(44.dp)
                    .softShadow(CircleShape)
                    .clip(CircleShape)
                    .background(White),
                contentAlignment = Alignment.Center
            ) {
                Icon(painterResource(R.drawable.ic_pencil), contentDescription = null, tint = Ink, modifier = Modifier.size(20.dp))
            }
        }

        OutlinedField("Name", name, { name = it })
        OutlinedField("username", username, { username = it }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii))
        OutlinedField("Email", email, { email = it }, placeholder = "you@cornell.edu", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email))
        OutlinedField("Password", password, { password = it }, placeholder = "**********", password = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password))
        ErrorText(error, Modifier.padding(horizontal = 4.dp))
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
            SaveButton(onClick = { onSave(name, username, email, password) }, height = 56.dp, enabled = !busy)
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 700)
@Composable
private fun EditProfilePreview() {
    FridgeAppTheme { EditProfileContent(SampleData.me, error = null, busy = false, onBack = {}, onSave = { _, _, _, _ -> }) }
}
