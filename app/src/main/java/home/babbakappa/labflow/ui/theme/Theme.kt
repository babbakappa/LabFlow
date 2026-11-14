package home.babbakappa.labflow.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// 1. Описываем вашу кастомную палитру
@Immutable
data class AppColors(
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val secondary: Color,
    val background: Color,
    val surface: Color,
    val gridBorder: Color, // Специальный цвет для рамок ячеек/карточек
    val textPrimary: Color,
    val textSecondary: Color,
    val error: Color,
    val isLight: Boolean
)

// 2. Задаем цвета для светлой и темной темы
val LightAppColors = AppColors(
    primary = ExcelGreenPrimaryLight,
    onPrimary = Color.White,
    primaryContainer = ExcelGreenContainerLight,
    secondary = ExcelGreenSecondaryLight,
    background = LightBackground,
    surface = LightSurface,
    gridBorder = LightGridBorder,
    textPrimary = LightTextPrimary,
    textSecondary = LightTextSecondary,
    error = ErrorRedLight,
    isLight = true
)

val DarkAppColors = AppColors(
    primary = ExcelGreenPrimaryDark,
    onPrimary = Color(0xFF00391C),
    primaryContainer = ExcelGreenContainerDark,
    secondary = ExcelGreenSecondaryDark,
    background = DarkBackground,
    surface = DarkSurface,
    gridBorder = DarkGridBorder,
    textPrimary = DarkTextPrimary,
    textSecondary = DarkTextSecondary,
    error = ErrorRedDark,
    isLight = false
)

// 3. Создаем CompositionLocal для доступа к цветам из любого места
val LocalAppColors = staticCompositionLocalOf { LightAppColors }

// 4. Объект для удобного вызова AppTheme.colors.background
object AppTheme {
    val colors: AppColors
        @Composable
        @ReadOnlyComposable
        get() = LocalAppColors.current
}

// Стандартные схемы Material3 (чтобы системные кнопки и поля ввода тоже были зелеными)
private val MaterialLightColorScheme = lightColorScheme(
    primary = ExcelGreenPrimaryLight,
    onPrimary = Color.White,
    primaryContainer = ExcelGreenContainerLight,
    secondary = ExcelGreenSecondaryLight,
    background = LightBackground,
    surface = LightSurface,
    error = ErrorRedLight
)

private val MaterialDarkColorScheme = darkColorScheme(
    primary = ExcelGreenPrimaryDark,
    onPrimary = Color(0xFF00391C),
    primaryContainer = ExcelGreenContainerDark,
    secondary = ExcelGreenSecondaryDark,
    background = DarkBackground,
    surface = DarkSurface,
    error = ErrorRedDark
)

@Composable
fun LabFlowTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val appColors = if (darkTheme) DarkAppColors else LightAppColors
    val materialColorScheme = if (darkTheme) MaterialDarkColorScheme else MaterialLightColorScheme

    CompositionLocalProvider(LocalAppColors provides appColors) {
        MaterialTheme(
            colorScheme = materialColorScheme,
            typography = Typography,
            content = content
        )
    }
}
