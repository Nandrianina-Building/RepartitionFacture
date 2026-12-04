package mg.repartition.facture.ui

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

enum class ThemeMode(val label: String) {
    SYSTEM("Auto"),
    LIGHT("Clair"),
    DARK("Sombre")
}

private val LightColors = lightColorScheme(
    primary = Color(0xFF2563EB),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBE6FF),
    onPrimaryContainer = Color(0xFF0B2A6B),
    secondary = Color(0xFF0F766E),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCCF2EC),
    onSecondaryContainer = Color(0xFF053B36),
    tertiary = Color(0xFFB45309),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFE8B8),
    onTertiaryContainer = Color(0xFF4A2A00),
    background = Color(0xFFF5F7FB),
    onBackground = Color(0xFF101828),
    surface = Color.White,
    onSurface = Color(0xFF101828),
    surfaceVariant = Color(0xFFE6EBF3),
    onSurfaceVariant = Color(0xFF475467),
    outline = Color(0xFF98A2B3),
    outlineVariant = Color(0xFFDDE3EC),
    error = Color(0xFFD92D20),
    errorContainer = Color(0xFFFEE4E2),
    onErrorContainer = Color(0xFF7A271A)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8AB4FF),
    onPrimary = Color(0xFF06265F),
    primaryContainer = Color(0xFF1B3A7A),
    onPrimaryContainer = Color(0xFFDBE6FF),
    secondary = Color(0xFF4FD1C5),
    onSecondary = Color(0xFF00332E),
    secondaryContainer = Color(0xFF0F4F49),
    onSecondaryContainer = Color(0xFFCCF2EC),
    tertiary = Color(0xFFFFC857),
    onTertiary = Color(0xFF3B2300),
    tertiaryContainer = Color(0xFF5A3A00),
    onTertiaryContainer = Color(0xFFFFE8B8),
    background = Color(0xFF0E1218),
    onBackground = Color(0xFFE6EAF0),
    surface = Color(0xFF161B24),
    onSurface = Color(0xFFE6EAF0),
    surfaceVariant = Color(0xFF232A36),
    onSurfaceVariant = Color(0xFFA9B4C4),
    outline = Color(0xFF667085),
    outlineVariant = Color(0xFF2D3646),
    error = Color(0xFFFF8A80),
    errorContainer = Color(0xFF5C1A14),
    onErrorContainer = Color(0xFFFEE4E2)
)

private val AppTypography = Typography(
    headlineLarge = TextStyle(fontSize = 34.sp, fontWeight = FontWeight.Bold, lineHeight = 40.sp),
    headlineSmall = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold, lineHeight = 28.sp),
    titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold, lineHeight = 22.sp),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
    labelMedium = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium, lineHeight = 16.sp)
)

@Composable
fun AppTheme(dark: Boolean, content: @Composable () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !dark
            controller.isAppearanceLightNavigationBars = !dark
        }
    }
    MaterialTheme(
        colorScheme = if (dark) DarkColors else LightColors,
        typography = AppTypography,
        content = content
    )
}
