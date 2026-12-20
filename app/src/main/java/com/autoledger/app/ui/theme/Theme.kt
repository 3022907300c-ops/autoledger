package com.autoledger.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// 品牌色：沉稳的墨绿 + 暖白背景
val BrandGreen = Color(0xFF2E7D6B)
val BrandGreenLight = Color(0xFFE8F3EF)
val IncomeRed = Color(0xFFD64545)   // 收入/涨：红（中国习惯）
val ExpenseGreen = Color(0xFF2E7D6B) // 支出：绿
val BgWarm = Color(0xFFF7F6F3)

private val LightColors = lightColorScheme(
    primary = BrandGreen,
    onPrimary = Color.White,
    primaryContainer = BrandGreenLight,
    onPrimaryContainer = BrandGreen,
    background = BgWarm,
    surface = Color.White,
    onBackground = Color(0xFF1F2421),
    onSurface = Color(0xFF1F2421)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF66BB9E),
    onPrimary = Color(0xFF00382E),
    background = Color(0xFF121715),
    surface = Color(0xFF1C2320),
    onBackground = Color(0xFFE4EAE7),
    onSurface = Color(0xFFE4EAE7)
)

@Composable
fun AutoLedgerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography(),
        content = content
    )
}
