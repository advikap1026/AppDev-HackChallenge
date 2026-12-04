package com.example.fridgeapp.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fridgeapp.ui.theme.AvatarBlue
import com.example.fridgeapp.ui.theme.Blue
import com.example.fridgeapp.ui.theme.Butter
import com.example.fridgeapp.ui.theme.ButterInk
import com.example.fridgeapp.ui.theme.Clay
import com.example.fridgeapp.ui.theme.ClayInk
import com.example.fridgeapp.ui.theme.Ink
import com.example.fridgeapp.ui.theme.Nunito
import com.example.fridgeapp.ui.theme.Sage
import com.example.fridgeapp.ui.theme.SageInk
import com.example.fridgeapp.ui.theme.SageTint
import com.example.fridgeapp.ui.theme.Sand
import com.example.fridgeapp.ui.theme.White

/** Soft drop shadow used on every white card in the design (0 2 4 rgba(35,57,91,.06)). */
fun Modifier.softShadow(shape: Shape, elevation: Dp = 3.dp): Modifier =
    this.shadow(elevation, shape, clip = false, ambientColor = Ink.copy(alpha = 0.10f), spotColor = Ink.copy(alpha = 0.12f))

@Composable
fun WhiteCard(
    modifier: Modifier = Modifier,
    radius: Dp = 20.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(radius)
    Column(
        modifier = modifier
            .softShadow(shape)
            .clip(shape)
            .background(White),
        content = content
    )
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    @DrawableRes icon: Int? = null
) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (icon != null) Icon(painterResource(icon), contentDescription = null, tint = Color.Unspecified, modifier = Modifier.size(18.dp))
        Text(title, fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 17.sp, color = Ink)
    }
}

/** Big blue pill button ("Log in", "Put it away", ...). */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes icon: Int? = null,
    enabled: Boolean = true
) {
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .shadow(8.dp, shape, ambientColor = Blue.copy(alpha = 0.3f), spotColor = Blue.copy(alpha = 0.3f))
            .clip(shape)
            .background(if (enabled) Blue else Blue.copy(alpha = 0.45f))
            .clickable(enabled = enabled, onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(painterResource(icon), contentDescription = null, tint = White, modifier = Modifier.size(20.dp))
            Box(Modifier.width(10.dp))
        }
        Text(text, fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 17.sp, color = White)
    }
}

/** Small beige rounded chip ("Shared ⌄", "Sort By"). */
@Composable
fun Chip(
    text: String,
    modifier: Modifier = Modifier,
    background: Color = Sand,
    textColor: Color = Ink,
    trailing: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(background)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Text(text, fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, color = textColor)
        trailing?.invoke()
    }
}

private val avatarColors = listOf(
    AvatarBlue to Ink,
    Clay to ClayInk,
    SageTint to SageInk,
    Butter to ButterInk
)

/** Colored circle with someone's initial; colors are stable per name. */
@Composable
fun InitialAvatar(
    name: String,
    size: Dp,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = (size.value * 0.38f).sp
) {
    val (bg, fg) = avatarColors[(name.hashCode() and Int.MAX_VALUE) % avatarColors.size]
    Box(
        modifier = modifier.size(size).clip(CircleShape).background(bg),
        contentAlignment = Alignment.Center
    ) {
        Text(name.firstOrNull()?.uppercase() ?: "?", fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = fontSize, color = fg)
    }
}

/** Round pastel tile holding an icon (settings rows, share toggle). */
@Composable
fun IconTile(
    @DrawableRes icon: Int,
    background: Color,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    iconSize: Dp = 18.dp,
    shape: Shape = CircleShape
) {
    Box(modifier.size(size).clip(shape).background(background), contentAlignment = Alignment.Center) {
        Icon(painterResource(icon), contentDescription = null, tint = Color.Unspecified, modifier = Modifier.size(iconSize))
    }
}

@Composable
fun HouseSwitch(checked: Boolean, onCheckedChange: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier,
        colors = SwitchDefaults.colors(
            checkedThumbColor = White,
            checkedTrackColor = Sage,
            checkedBorderColor = Sage,
            uncheckedThumbColor = White,
            uncheckedTrackColor = Sand,
            uncheckedBorderColor = Sand
        )
    )
}

/** White card row: icon/avatar on the left, label, and something on the right (switch, count...). */
@Composable
fun CardRow(
    modifier: Modifier = Modifier,
    leading: @Composable () -> Unit,
    label: String,
    sublabel: String? = null,
    trailing: @Composable () -> Unit = {}
) {
    Row(
        modifier = modifier.fillMaxWidth().height(61.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        leading()
        Column(Modifier.weight(1f)) {
            Text(label, fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = Ink)
            if (sublabel != null) {
                Text(sublabel, fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = com.example.fridgeapp.ui.theme.Muted)
            }
        }
        trailing()
    }
}
