package com.wealthacademy.app.ui
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Navy = Color(0xFF0A1F44); val Gold = Color(0xFFD4AF37)
private val Light = lightColorScheme(primary = Navy, secondary = Gold, background = Color(0xFFF5F6F8), surface = Color.White)
private val Dark = darkColorScheme(primary = Gold, onPrimary = Navy, secondary = Gold, background = Color(0xFF081326), surface = Color(0xFF0F2A55))

@Composable fun WealthTheme(content: @Composable () -> Unit) =
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) Dark else Light, content = content)
