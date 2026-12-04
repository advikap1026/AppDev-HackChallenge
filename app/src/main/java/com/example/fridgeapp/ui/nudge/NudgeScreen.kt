package com.example.fridgeapp.ui.nudge

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fridgeapp.R
import com.example.fridgeapp.ui.components.IconTile
import com.example.fridgeapp.ui.components.PrimaryButton
import com.example.fridgeapp.ui.components.softShadow
import com.example.fridgeapp.ui.theme.Blue
import com.example.fridgeapp.ui.theme.Cream
import com.example.fridgeapp.ui.theme.FridgeAppTheme
import com.example.fridgeapp.ui.theme.Ink
import com.example.fridgeapp.ui.theme.Muted
import com.example.fridgeapp.ui.theme.Nunito
import com.example.fridgeapp.ui.theme.White

@Composable
fun NudgeScreen(viewModel: NudgeViewModel) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    NudgeContent(
        state = state,
        onSelect = viewModel::select,
        onSend = {
            // Hands the text to the user's messaging app so it lands in the house group chat
            val send = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, state.message)
            }
            context.startActivity(Intent.createChooser(send, "Send nudge to…"))
        }
    )
}

@Composable
fun NudgeContent(
    state: NudgeUiState,
    onSelect: (NudgeType) -> Unit,
    onSend: () -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .background(Cream)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 24.dp)
    ) {
        Text("Nudge the house", fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 26.sp, color = Ink)
        Text("Sends a friendly text to your group chat", fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Muted)

        Column(Modifier.padding(top = 18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            NudgeType.entries.chunked(2).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    row.forEach { type ->
                        NudgeCard(type, selected = type == state.selected, onClick = { onSelect(type) }, modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // The share sheet shows the full message before it's sent
        PrimaryButton("Send nudge", onClick = onSend, icon = R.drawable.ic_send, modifier = Modifier.padding(top = 18.dp))
    }
}

@Composable
private fun NudgeCard(type: NudgeType, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(22.dp)
    Column(
        modifier
            .height(122.dp)
            .then(if (selected) Modifier else Modifier.softShadow(shape))
            .clip(shape)
            .background(White)
            .border(3.dp, if (selected) Blue else Color.Transparent, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        IconTile(type.icon, type.tint, size = 52.dp, iconSize = 28.dp, shape = RoundedCornerShape(18.dp))
        Text(type.title, fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 16.sp, color = Ink)
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 700)
@Composable
private fun NudgeScreenPreview() {
    FridgeAppTheme {
        NudgeContent(
            state = NudgeUiState(NudgeType.DISHES, "Hi Elm St. House! The sink's filling up. Could whoever's free do the dishes tonight? Thank you!"),
            onSelect = {}, onSend = {}
        )
    }
}
