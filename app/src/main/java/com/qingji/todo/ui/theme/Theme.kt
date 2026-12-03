package com.qingji.todo.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf

val LocalLoveSkin = staticCompositionLocalOf { LoveSkin.SAKURA_CREAM }

@Composable
fun QingJiTheme(
    skin: LoveSkin = LoveSkin.SAKURA_CREAM,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalLoveSkin provides skin) {
        MaterialTheme(
            colorScheme = skin.toColorScheme(darkTheme),
            content = content
        )
    }
}
