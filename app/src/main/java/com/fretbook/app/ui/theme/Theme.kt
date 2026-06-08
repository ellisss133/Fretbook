package com.fretbook.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80
)

private val LightColorScheme = lightColorScheme(
    primary = Purple40,
    secondary = PurpleGrey40,
    tertiary = Pink40
)

@Composable
fun FretbookTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,        // выключаем, чтобы наши/кастомные цвета применялись
    seedColor: Int = 0,                   // 0 = не задан, используем дефолтную схему
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        // кастомный цвет от пользователя имеет приоритет
        seedColor != 0 -> {
            val seed = Color(seedColor)
            // контейнер = цвет, подмешанный к фону (без альфы, чтобы не просвечивал)
            val containerLight = seed.blendWith(Color.White, 0.75f)
            val containerDark = seed.blendWith(Color.Black, 0.55f)
            if (darkTheme) {
                darkColorScheme(
                    primary = seed,
                    onPrimary = Color.White,
                    primaryContainer = containerDark,
                    onPrimaryContainer = Color.White,
                    secondary = seed,
                    tertiary = seed
                )
            } else {
                lightColorScheme(
                    primary = seed,
                    onPrimary = Color.White,
                    primaryContainer = containerLight,
                    onPrimaryContainer = seed,
                    secondary = seed,
                    tertiary = seed
                )
            }
        }
        // системные динамические цвета (если явно включить)
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        // дефолтная фиолетовая схема
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
// смешать два цвета: ratio=0 -> this, ratio=1 -> other
private fun Color.blendWith(other: Color, ratio: Float): Color {
    val r = red * (1 - ratio) + other.red * ratio
    val g = green * (1 - ratio) + other.green * ratio
    val b = blue * (1 - ratio) + other.blue * ratio
    return Color(r, g, b, 1f)
}