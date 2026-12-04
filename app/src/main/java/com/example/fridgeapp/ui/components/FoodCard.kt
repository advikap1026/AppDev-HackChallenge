package com.example.fridgeapp.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fridgeapp.R
import com.example.fridgeapp.data.SampleData
import com.example.fridgeapp.data.model.FoodItem
import com.example.fridgeapp.ui.theme.Blue
import com.example.fridgeapp.ui.theme.BlueTint
import com.example.fridgeapp.ui.theme.Butter
import com.example.fridgeapp.ui.theme.ButterInk
import com.example.fridgeapp.ui.theme.Clay
import com.example.fridgeapp.ui.theme.ClayInk
import com.example.fridgeapp.ui.theme.FridgeAppTheme
import com.example.fridgeapp.ui.theme.Ink
import com.example.fridgeapp.ui.theme.Nunito
import com.example.fridgeapp.ui.theme.Peach
import com.example.fridgeapp.ui.theme.Rust
import com.example.fridgeapp.ui.theme.SageInk
import com.example.fridgeapp.ui.theme.SageTint

private val photoTints = listOf(
    Butter to ButterInk,
    SageTint to SageInk,
    Peach to Rust,
    BlueTint to Ink,
    Clay to ClayInk
)

/** The item's photo, or a pastel tile with its initial when there's no photo yet. */
@Composable
fun FoodPhoto(item: FoodItem, height: Dp, modifier: Modifier = Modifier, initialSize: Int = 34) {
    val shape = RoundedCornerShape(18.dp)
    val box = modifier.fillMaxWidth().height(height).clip(shape)
    when {
        item.photoRes != null -> Image(
            painter = painterResource(item.photoRes),
            contentDescription = item.name,
            contentScale = ContentScale.Crop,
            modifier = box
        )
        item.photoUrl != null -> RemoteImage(item.photoUrl, item.name, box) { InitialTile(item, box, initialSize) }
        else -> InitialTile(item, box, initialSize)
    }
}

@Composable
private fun InitialTile(item: FoodItem, modifier: Modifier, initialSize: Int) {
    val (bg, fg) = photoTints[(item.name.hashCode() and Int.MAX_VALUE) % photoTints.size]
    Box(modifier.background(bg), contentAlignment = Alignment.Center) {
        Text(
            item.name.firstOrNull()?.uppercase() ?: "?",
            fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = initialSize.sp, color = fg
        )
    }
}

/** Owner line under the item name: tiny avatar + name in blue. */
@Composable
fun OwnerTag(name: String, avatarSize: Dp, fontSizeSp: Float, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        InitialAvatar(name, avatarSize)
        Text(name, fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = fontSizeSp.sp, color = Blue, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/**
 * Item card from the Figma "Container" component: photo, expiry, name, owner,
 * a Shared/location pill and an edit pencil.
 */
@Composable
fun FoodCard(
    item: FoodItem,
    isMine: Boolean,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier
) {
    WhiteCard(modifier = modifier.clickable(onClick = onOpen), radius = 18.dp) {
        Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            FoodPhoto(item, height = 93.dp)
            Spacer(Modifier.height(2.dp))
            Text(
                item.expiryLabel(),
                fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontStyle = FontStyle.Italic,
                fontSize = 10.sp, color = Rust
            )
            Text(
                item.name,
                fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = Ink,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            OwnerTag(if (isMine) "You" else item.ownerName, avatarSize = 12.dp, fontSizeSp = 9f)
            Row(
                Modifier.fillMaxWidth().padding(top = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SharePill(item.isShared)
                Icon(
                    painterResource(R.drawable.ic_edit_small),
                    contentDescription = "Edit ${item.name}",
                    tint = Color.Unspecified,
                    modifier = Modifier.size(12.dp).clickable(onClick = onOpen)
                )
            }
        }
    }
}

/** Green "Shared" or peach "Personal" tag. Tappable when [onClick] is set (your own items). */
@Composable
fun SharePill(shared: Boolean, modifier: Modifier = Modifier, large: Boolean = false, onClick: (() -> Unit)? = null) {
    if (shared) SmallPill("Shared", SageTint, SageInk, modifier, large, onClick)
    else SmallPill("Personal", Peach, Rust, modifier, large, onClick)
}

@Composable
private fun SmallPill(
    text: String,
    background: Color,
    textColor: Color,
    modifier: Modifier = Modifier,
    large: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    Box(
        modifier
            .clip(RoundedCornerShape(8.dp))
            .background(background)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = if (large) 9.dp else 7.dp, vertical = if (large) 3.dp else 2.dp)
    ) {
        Text(text, fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = if (large) 12.sp else 10.sp, color = textColor)
    }
}

@Preview
@Composable
private fun FoodCardPreview() {
    FridgeAppTheme {
        Box(Modifier.background(com.example.fridgeapp.ui.theme.Cream).padding(16.dp)) {
            FoodCard(SampleData.items.first(), isMine = false, onOpen = {}, modifier = Modifier.width(151.dp))
        }
    }
}
