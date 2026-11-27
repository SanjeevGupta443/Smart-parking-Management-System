package com.smartparking.app

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Blue = Color(0xFF1565C0)
val BlueDark = Color(0xFF0D47A1)
val BlueLight = Color(0xFFE3F0FF)
val Green = Color(0xFF2E7D32)
val Red = Color(0xFFC62828)

@Composable
fun SmartParkingTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Blue, onPrimary = Color.White,
            primaryContainer = BlueLight, onPrimaryContainer = BlueDark,
            secondary = BlueDark, background = Color(0xFFF5F9FF), surface = Color.White
        ),
        content = content
    )
}
