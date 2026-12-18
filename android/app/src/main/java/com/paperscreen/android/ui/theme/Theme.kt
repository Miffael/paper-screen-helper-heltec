package com.paperscreen.android.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import com.paperscreen.shared.model.DisplayTheme

private val LightColors = lightColorScheme()
private val DarkColors = darkColorScheme()

@Composable
fun PaperScreenTheme(
    displayTheme: DisplayTheme,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (displayTheme == DisplayTheme.DARK) DarkColors else LightColors,
        content = content,
    )
}
