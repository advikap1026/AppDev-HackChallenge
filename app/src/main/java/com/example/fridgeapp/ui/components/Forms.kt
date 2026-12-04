package com.example.fridgeapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.fridgeapp.R
import com.example.fridgeapp.ui.theme.Blue
import com.example.fridgeapp.ui.theme.BlueTint
import com.example.fridgeapp.ui.theme.Cream
import com.example.fridgeapp.ui.theme.Ink
import com.example.fridgeapp.ui.theme.Nunito
import com.example.fridgeapp.ui.theme.OutlineBlue
import com.example.fridgeapp.ui.theme.Placeholder
import com.example.fridgeapp.ui.theme.Rust
import com.example.fridgeapp.ui.theme.White

private val fieldShape = RoundedCornerShape(20.dp)
private val valueStyle = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 22.sp, color = Ink)

/** Rounded box with a pale-blue outline, a small label on top and a big value (Figma "Container" fields). */
@Composable
fun OutlinedField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    password: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default
) {
    FieldBox(label, modifier) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = valueStyle,
            cursorBrush = SolidColor(Ink),
            keyboardOptions = keyboardOptions,
            visualTransformation = if (password) PasswordVisualTransformation() else VisualTransformation.None,
            modifier = Modifier.fillMaxWidth(),
            decorationBox = { inner ->
                Box {
                    if (value.isEmpty() && placeholder.isNotEmpty()) Text(placeholder, style = valueStyle.copy(color = Placeholder))
                    inner()
                }
            }
        )
    }
}

/** Same look as [OutlinedField] but tapping it opens a picker (dates, Shared/Personal). */
@Composable
fun PickerField(label: String, value: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    FieldBox(label, modifier.clickable(onClick = onClick)) {
        Text(value, style = valueStyle, maxLines = 1)
    }
}

@Composable
private fun FieldBox(label: String, modifier: Modifier, content: @Composable () -> Unit) {
    Column(
        modifier
            .fillMaxWidth()
            .clip(fieldShape)
            .border(1.dp, OutlineBlue, fieldShape)
            .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
        Text(label, fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 12.sp, color = OutlineBlue)
        content()
    }
}

/** Blue "Save" pill, right-aligned under the fields. */
@Composable
fun SaveButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    text: String = "Save",
    height: Dp = 48.dp,
    enabled: Boolean = true
) {
    val shape = RoundedCornerShape(24.dp)
    Box(
        modifier
            .width(124.dp)
            .height(height)
            .shadow(8.dp, shape, ambientColor = Blue.copy(alpha = 0.3f), spotColor = Blue.copy(alpha = 0.3f))
            .clip(shape)
            .background(if (enabled) Blue else Blue.copy(alpha = 0.45f))
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(text, fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 17.sp, color = White)
    }
}

@Composable
fun ErrorText(message: String?, modifier: Modifier = Modifier) {
    if (message != null) {
        Text(message, fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Rust, modifier = modifier)
    }
}

/** Cream card floating over a dimmed screen, like the Figma "Add to Pantry" / "Is this your home?" frames. */
@Composable
fun FloatingCard(
    onDismiss: () -> Unit,
    background: Color = Cream,
    radius: Dp = 32.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            Modifier
                .padding(horizontal = 22.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(radius))
                .background(background)
                .verticalScroll(rememberScrollState()),
            content = content
        )
    }
}

/** Dialog header: big title on the left, X on the right. */
@Composable
fun DialogTitle(title: String, onClose: () -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(title, fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 26.sp, color = Ink, modifier = Modifier.weight(1f))
        Box(Modifier.size(36.dp).clip(CircleShape).clickable(onClick = onClose), contentAlignment = Alignment.Center) {
            Icon(painterResource(R.drawable.ic_close_dialog), contentDescription = "Close", tint = Ink, modifier = Modifier.size(20.dp))
        }
    }
}

/** "Decline" (outlined pale blue) and "Confirm" (navy) buttons from the confirm dialogs. */
@Composable
fun DeclineConfirmRow(
    onDecline: () -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    confirmText: String = "Confirm",
    declineText: String = "Decline",
    enabled: Boolean = true
) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        SmallButton(declineText, BlueTint, Ink, border = Ink, onClick = onDecline)
        SmallButton(confirmText, Ink, White, enabled = enabled, onClick = onConfirm)
    }
}

@Composable
fun SmallButton(
    text: String,
    background: Color,
    textColor: Color,
    modifier: Modifier = Modifier,
    border: Color? = null,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(19.dp)
    Box(
        modifier
            .width(109.dp)
            .height(37.dp)
            .clip(shape)
            .background(if (enabled) background else background.copy(alpha = 0.5f))
            .then(if (border != null) Modifier.border(1.5.dp, border, shape) else Modifier)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(text, fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 14.sp, color = textColor)
    }
}
