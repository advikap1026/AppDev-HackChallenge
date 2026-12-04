package com.example.fridgeapp.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import com.example.fridgeapp.data.network.ApiConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.URL

/** Small in-memory cache so photos don't reload every time a card scrolls back into view. */
private object PhotoCache : LruCache<String, Bitmap>(8 * 1024 * 1024) {
    override fun sizeOf(key: String, value: Bitmap) = value.byteCount
}

/** Turns "/uploads/abc.jpg" from the API into a full URL on the server. */
fun fullPhotoUrl(path: String): String = if (path.startsWith("http")) path else ApiConfig.BASE_URL + path

/**
 * Loads an uploaded photo from the backend (no image library needed).
 * Shows [placeholder] while loading or if the download fails.
 */
@Composable
fun RemoteImage(
    url: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    placeholder: @Composable () -> Unit = {}
) {
    val full = fullPhotoUrl(url)
    var bitmap by remember(full) { mutableStateOf(PhotoCache.get(full)) }
    LaunchedEffect(full) {
        if (bitmap != null) return@LaunchedEffect
        bitmap = withContext(Dispatchers.IO) {
            runCatching { URL(full).openStream().use { BitmapFactory.decodeStream(it) } }.getOrNull()
        }?.also { PhotoCache.put(full, it) }
    }
    val loaded = bitmap
    if (loaded != null) {
        Image(loaded.asImageBitmap(), contentDescription, modifier, contentScale = ContentScale.Crop)
    } else {
        placeholder()
    }
}
