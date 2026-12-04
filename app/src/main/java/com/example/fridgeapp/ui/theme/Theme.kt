package com.example.fridgeapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val HousemaidColors = lightColorScheme(
    primary = Blue,
    onPrimary = White,
    secondary = Sage,
    onSecondary = White,
    background = Cream,
    onBackground = Ink,
    surface = White,
    onSurface = Ink,
    surfaceVariant = Sand,
    onSurfaceVariant = Muted,
    error = Rust
)

// The app always uses the housemaid look (no dynamic color / dark theme) so it matches the Figma design.
@Composable
fun FridgeAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = HousemaidColors,
        typography = Typography,
        content = content
    )
}
