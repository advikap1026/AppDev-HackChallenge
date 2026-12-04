package com.example.fridgeapp.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fridgeapp.R
import com.example.fridgeapp.ui.components.InitialAvatar
import com.example.fridgeapp.ui.theme.Cream
import com.example.fridgeapp.ui.theme.FridgeAppTheme
import com.example.fridgeapp.ui.theme.Ink
import com.example.fridgeapp.ui.theme.Nunito
import com.example.fridgeapp.ui.theme.OutlineBlue

@Composable
fun EditProfileScreen(viewModel: SettingsViewModel, onBack: () -> Unit) {
    val user by viewModel.user.collectAsState()
    EditProfileContent(
        name = user.name,
        onBack = { name ->
            viewModel.rename(name)
            onBack()
        }
    )
}

/** Second "settings" frame: back arrow, big avatar and an outlined Name field. Saves on back. */
@Composable
fun EditProfileContent(name: String, onBack: (String) -> Unit) {
    var draft by remember(name) { mutableStateOf(name) }
    Column(
        Modifier.fillMaxSize().background(Cream).padding(horizontal = 22.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(26.dp)
    ) {
        Box(
            Modifier.size(40.dp).clip(CircleShape).clickable { onBack(draft) },
            contentAlignment = Alignment.CenterStart
        ) {
            Icon(painterResource(R.drawable.ic_back), contentDescription = "Back", tint = Color.Unspecified, modifier = Modifier.size(15.dp))
        }

        Row(verticalAlignment = Alignment.Bottom) {
            InitialAvatar(draft.ifBlank { "?" }, 119.dp, fontSize = 48.sp)
            Text(
                "Edit picture",
                fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = Color.Black,
                modifier = Modifier.padding(bottom = 2.dp)
            )
        }

        val shape = RoundedCornerShape(20.dp)
        Column(
            Modifier.fillMaxWidth().clip(shape).border(1.dp, OutlineBlue, shape).padding(horizontal = 11.dp, vertical = 6.dp)
        ) {
            Text("Name", fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 12.sp, color = OutlineBlue)
            BasicTextField(
                value = draft,
                onValueChange = { draft = it },
                singleLine = true,
                textStyle = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 22.sp, color = Ink),
                cursorBrush = SolidColor(Ink),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 500)
@Composable
private fun EditProfilePreview() {
    FridgeAppTheme { EditProfileContent(name = "Cindy Yang", onBack = {}) }
}
