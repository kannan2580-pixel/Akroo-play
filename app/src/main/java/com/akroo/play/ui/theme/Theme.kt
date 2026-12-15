package com.akroo.play.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.akroo.play.AkrooPlayApplication
import com.akroo.play.data.model.AppTheme

private val AmoledBlackColorScheme = darkColorScheme(
    primary = RoyalPurple,
    onPrimary = TextPrimary,
    primaryContainer = RoyalPurpleDark,
    onPrimaryContainer = LavenderSubtle,
    secondary = LavenderHighlight,
    onSecondary = BackgroundDark,
    secondaryContainer = CardDarkElevated,
    onSecondaryContainer = LavenderHighlight,
    tertiary = LavenderHighlight,
    background = AmoledBlack,
    onBackground = TextPrimary,
    surface = SurfaceDark,
    onSurface = TextPrimary,
    surfaceVariant = CardDark,
    onSurfaceVariant = TextSecondary,
    outline = CardDarkBorder,
    outlineVariant = CardDarkElevated,
    error = StatusError,
    onError = TextPrimary
)

private val DarkPurpleColorScheme = darkColorScheme(
    primary = Color(0xFFA855F7), // Electric Violet
    onPrimary = TextPrimary,
    primaryContainer = Color(0xFF7E22CE),
    onPrimaryContainer = Color(0xFFDDD6FE),
    secondary = Color(0xFFC084FC),
    onSecondary = Color(0xFF0D0714),
    secondaryContainer = Color(0xFF24153B),
    onSecondaryContainer = Color(0xFFE9D5FF),
    tertiary = Color(0xFFDDD6FE),
    background = Color(0xFF0D0714), // Deep Midnight Purple
    onBackground = TextPrimary,
    surface = Color(0xFF140B21),
    onSurface = TextPrimary,
    surfaceVariant = Color(0xFF1D1130),
    onSurfaceVariant = Color(0xFFC4B5FD),
    outline = Color(0xFF3B1D61),
    outlineVariant = Color(0xFF291444),
    error = StatusError,
    onError = TextPrimary
)

private val BlackSilverColorScheme = darkColorScheme(
    primary = MetallicSilver, // Metallic Silver
    onPrimary = Color(0xFF18181B),
    primaryContainer = Color(0xFF52525B),
    onPrimaryContainer = Color(0xFFF4F4F5),
    secondary = Color(0xFFE4E4E7),
    onSecondary = Color(0xFF080808),
    secondaryContainer = Color(0xFF27272A),
    onSecondaryContainer = Color(0xFFF4F4F5),
    tertiary = Color(0xFFA1A1AA),
    background = AmoledBlack,
    onBackground = TextPrimary,
    surface = Color(0xFF121212),
    onSurface = TextPrimary,
    surfaceVariant = Color(0xFF18181B),
    onSurfaceVariant = TextSecondary,
    outline = Color(0xFF3F3F46),
    outlineVariant = Color(0xFF27272A),
    error = StatusError,
    onError = TextPrimary
)

val AkrooShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AkrooPlayTheme(
    content: @Composable () -> Unit
) {
    val prefs = AkrooPlayApplication.instance.preferencesManager
    val currentTheme by prefs.appThemeFlow.collectAsState()

    val colorScheme = when (currentTheme) {
        AppTheme.AMOLED_BLACK -> AmoledBlackColorScheme
        AppTheme.DARK_PURPLE -> DarkPurpleColorScheme
        AppTheme.BLACK_AND_SILVER -> BlackSilverColorScheme
    }

    val statusBarColor = when (currentTheme) {
        AppTheme.AMOLED_BLACK -> AmoledBlack
        AppTheme.DARK_PURPLE -> Color(0xFF0D0714)
        AppTheme.BLACK_AND_SILVER -> AmoledBlack
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                @Suppress("DEPRECATION")
                window.statusBarColor = statusBarColor.toArgb()
                @Suppress("DEPRECATION")
                window.navigationBarColor = statusBarColor.toArgb()
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = false
                controller.isAppearanceLightNavigationBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = AkrooShapes,
        content = content
    )
}
