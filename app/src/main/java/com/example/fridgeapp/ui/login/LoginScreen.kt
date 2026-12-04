package com.example.fridgeapp.ui.login

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fridgeapp.R
import com.example.fridgeapp.ui.components.PrimaryButton
import com.example.fridgeapp.ui.components.softShadow
import com.example.fridgeapp.ui.theme.Blue
import com.example.fridgeapp.ui.theme.BlueTint
import com.example.fridgeapp.ui.theme.Cream
import com.example.fridgeapp.ui.theme.FridgeAppTheme
import com.example.fridgeapp.ui.theme.Ink
import com.example.fridgeapp.ui.theme.Muted
import com.example.fridgeapp.ui.theme.Nunito
import com.example.fridgeapp.ui.theme.Rust
import com.example.fridgeapp.ui.theme.White

@Composable
fun LoginScreen(viewModel: LoginViewModel, onLoggedIn: () -> Unit) {
    val state by viewModel.uiState.collectAsState()
    LoginContent(
        state = state,
        onUsernameChange = viewModel::onUsernameChange,
        onPasswordChange = viewModel::onPasswordChange,
        onSubmit = { viewModel.submit(onLoggedIn) },
        onToggleMode = viewModel::toggleMode
    )
}

/**
 * Login frame. Logs in through the backend (/api/login/ or /api/register/).
 * With no server running it falls back to an offline demo with sample data.
 */
@Composable
fun LoginContent(
    state: LoginUiState,
    onUsernameChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onToggleMode: () -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .background(Cream)
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(start = 28.dp, end = 28.dp, top = 66.dp, bottom = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(28.dp)
    ) {
        Box(Modifier.size(170.dp).clip(CircleShape).background(BlueTint), contentAlignment = Alignment.Center) {
            Image(
                painterResource(R.drawable.img_fridge_mascot),
                contentDescription = "A smiling fridge",
                modifier = Modifier.size(width = 96.dp, height = 120.dp)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("housemaid", fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 34.sp, color = Ink, letterSpacing = (-0.5).sp)
            Text(
                "Your shared kitchen, minus the passive-aggressive sticky notes.",
                fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Muted, textAlign = TextAlign.Center
            )
        }

        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            LoginField("Username", state.username, onUsernameChange, R.drawable.ic_user, "cindy.y")
            LoginField("Password", state.password, onPasswordChange, R.drawable.ic_lock, "••••••••", isPassword = true)
            if (state.error != null) {
                Text(state.error, fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = Rust)
            }
            Spacer(Modifier.height(8.dp))
            PrimaryButton(
                text = when {
                    state.loading -> "One sec…"
                    state.creatingAccount -> "Create account"
                    else -> "Log in"
                },
                enabled = state.canSubmit,
                onClick = onSubmit
            )
        }

        Text(
            buildAnnotatedString {
                append(if (state.creatingAccount) "Have an account? " else "New here? ")
                withStyle(SpanStyle(color = Blue, fontWeight = FontWeight.Black, textDecoration = TextDecoration.Underline)) {
                    append(if (state.creatingAccount) "Log in" else "Create an account")
                }
            },
            fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Muted,
            modifier = Modifier.clickable(onClick = onToggleMode)
        )
    }
}

@Composable
private fun LoginField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    icon: Int,
    placeholder: String,
    isPassword: Boolean = false
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = Ink)
        val shape = RoundedCornerShape(16.dp)
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
            textStyle = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Ink),
            cursorBrush = SolidColor(Ink),
            modifier = Modifier.fillMaxWidth().height(54.dp).softShadow(shape).clip(shape).background(White),
            decorationBox = { inner ->
                Row(Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(painterResource(icon), contentDescription = null, tint = Color.Unspecified, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Box(Modifier.weight(1f)) {
                        if (value.isEmpty()) Text(placeholder, fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF757575))
                        inner()
                    }
                }
            }
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun LoginScreenPreview() {
    FridgeAppTheme {
        LoginContent(LoginUiState(), onUsernameChange = {}, onPasswordChange = {}, onSubmit = {}, onToggleMode = {})
    }
}
