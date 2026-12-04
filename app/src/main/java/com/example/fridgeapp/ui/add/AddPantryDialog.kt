package com.example.fridgeapp.ui.add

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fridgeapp.R
import com.example.fridgeapp.ui.components.DialogTitle
import com.example.fridgeapp.ui.components.ErrorText
import com.example.fridgeapp.ui.components.FloatingCard
import com.example.fridgeapp.ui.components.OutlinedField
import com.example.fridgeapp.ui.components.PickerField
import com.example.fridgeapp.ui.components.SaveButton
import com.example.fridgeapp.ui.theme.Cream
import com.example.fridgeapp.ui.theme.Ink
import com.example.fridgeapp.ui.theme.Nunito
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

private val longDate = DateTimeFormatter.ofPattern("MMMM d, yyyy")
private val UploadGrey = Color(0xFFCCCCCC)

/** A picked photo: a preview for the dialog and the JPEG bytes that get uploaded. */
private class PickedPhoto(val preview: ImageBitmap, val jpeg: ByteArray)

private enum class DateField { BOUGHT, EXPIRES }

/** "Add to Pantry" popup: photo, name, bought + expiration dates, Shared or Personal. */
@Composable
fun AddPantryDialog(
    onDismiss: () -> Unit,
    onSave: (name: String, boughtOn: LocalDate, expiresOn: LocalDate, shared: Boolean, photoJpeg: ByteArray?) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var name by remember { mutableStateOf("") }
    var bought by remember { mutableStateOf(LocalDate.now()) }
    var expires by remember { mutableStateOf(LocalDate.now().plusDays(7)) }
    var shared by remember { mutableStateOf(true) }
    var photo by remember { mutableStateOf<PickedPhoto?>(null) }
    var picking by remember { mutableStateOf<DateField?>(null) }
    var shareMenu by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val pickPhoto = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch {
            photo = withContext(Dispatchers.IO) { loadPhoto(context, uri) }
            if (photo == null) error = "Couldn't open that photo"
        }
    }

    FloatingCard(onDismiss = onDismiss) {
        Column(Modifier.padding(start = 19.dp, end = 19.dp, top = 18.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            DialogTitle("Add to Pantry", onClose = onDismiss, modifier = Modifier.padding(bottom = 4.dp))

            // Upload Image box
            val shape = RoundedCornerShape(20.dp)
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(212.dp)
                    .clip(shape)
                    .background(UploadGrey)
                    .clickable { pickPhoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                contentAlignment = Alignment.Center
            ) {
                val picked = photo
                if (picked != null) {
                    Image(picked.preview, contentDescription = "Photo", contentScale = ContentScale.Crop, modifier = Modifier.matchParentSize())
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(painterResource(R.drawable.ic_upload), contentDescription = null, tint = Color.Black, modifier = Modifier.size(24.dp))
                        Text("Upload Image", fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = Color.Black)
                    }
                }
            }

            OutlinedField(
                label = "Food Name",
                value = name,
                onValueChange = { name = it; error = null },
                placeholder = "Organic Paprika",
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
            )
            PickerField("Bought Date", bought.format(longDate), onClick = { picking = DateField.BOUGHT })
            PickerField("Expiration Date", expires.format(longDate), onClick = { picking = DateField.EXPIRES })
            Box {
                PickerField("Shared or Personal", if (shared) "Shared" else "Personal", onClick = { shareMenu = true })
                DropdownMenu(expanded = shareMenu, onDismissRequest = { shareMenu = false }, containerColor = Cream) {
                    listOf(true to "Shared", false to "Personal").forEach { (value, label) ->
                        DropdownMenuItem(
                            text = { Text(label, fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, color = Ink) },
                            onClick = { shared = value; shareMenu = false }
                        )
                    }
                }
            }
            ErrorText(error)
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                SaveButton(onClick = {
                    error = when {
                        name.isBlank() -> "Give it a name"
                        expires.isBefore(bought) -> "It can't expire before you bought it"
                        else -> null
                    }
                    if (error == null) onSave(name, bought, expires, shared, photo?.jpeg)
                })
            }
        }
    }

    picking?.let { field ->
        DatePickerPopup(
            initial = if (field == DateField.BOUGHT) bought else expires,
            onDismiss = { picking = null },
            onPicked = { date ->
                if (field == DateField.BOUGHT) bought = date else expires = date
                picking = null
                error = null
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DatePickerPopup(initial: LocalDate, onDismiss: () -> Unit, onPicked: (LocalDate) -> Unit) {
    val state = rememberDatePickerState(initialSelectedDateMillis = initial.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli())
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                state.selectedDateMillis?.let { onPicked(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate()) } ?: onDismiss()
            }) { Text("OK") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    ) {
        DatePicker(state = state)
    }
}

/** Reads the picked image, shrinks it to at most 1024px and compresses it to JPEG for upload. */
private fun loadPhoto(context: Context, uri: Uri): PickedPhoto? = runCatching {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
    var sample = 1
    while (maxOf(bounds.outWidth, bounds.outHeight) / (sample * 2) >= 1024) sample *= 2
    val decoded = context.contentResolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
    } ?: return null
    val scale = 1024f / maxOf(decoded.width, decoded.height)
    val bitmap = if (scale < 1f) {
        Bitmap.createScaledBitmap(decoded, (decoded.width * scale).toInt(), (decoded.height * scale).toInt(), true)
    } else decoded
    val bytes = ByteArrayOutputStream().use { out ->
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, out)
        out.toByteArray()
    }
    PickedPhoto(bitmap.asImageBitmap(), bytes)
}.getOrNull()
