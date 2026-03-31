package com.example.smartbell.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryDark,
    onPrimary = OnPrimaryDark,
    primaryContainer = PrimaryContainerDark,
    onPrimaryContainer = OnPrimaryContainerDark,
    secondary = SecondaryDark,
    onSecondary = OnSecondaryDark,
    secondaryContainer = SecondaryContainerDark,
    onSecondaryContainer = OnSecondaryContainerDark,
    tertiary = TertiaryDark,
    onTertiary = OnTertiaryDark,
    tertiaryContainer = TertiaryContainerDark,
    onTertiaryContainer = OnTertiaryContainerDark,
    error = ErrorDark,
    onError = OnErrorDark,
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark,
    background = BackgroundDark,
    onBackground = OnBackgroundDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    outline = OutlineDark,
    outlineVariant = OutlineVariantDark
)

private val LightColorScheme = lightColorScheme(
    primary = Primary,
    onPrimary = OnPrimary,
    primaryContainer = PrimaryContainer,
    onPrimaryContainer = OnPrimaryContainer,
    secondary = Secondary,
    onSecondary = OnSecondary,
    secondaryContainer = SecondaryContainer,
    onSecondaryContainer = OnSecondaryContainer,
    tertiary = Tertiary,
    onTertiary = OnTertiary,
    tertiaryContainer = TertiaryContainer,
    onTertiaryContainer = OnTertiaryContainer,
    error = Error,
    onError = OnError,
    errorContainer = ErrorContainer,
    onErrorContainer = OnErrorContainer,
    background = Background,
    onBackground = OnBackground,
    surface = Surface,
    onSurface = OnSurface,
    surfaceVariant = SurfaceVariant,
    onSurfaceVariant = OnSurfaceVariant,
    outline = Outline,
    outlineVariant = OutlineVariant
)

private fun createColorScheme(
    primary: Color,
    onPrimary: Color,
    primaryContainer: Color,
    onPrimaryContainer: Color,
    isDark: Boolean
): ColorScheme {
    val base = if (isDark) DarkColorScheme else LightColorScheme
    
    // For custom themes, we strictly use the primary color keys and let Material 3 defaults handle the rest.
    // This avoids "over-exaggerated" colors and ensures standard UI clarity.
    return base.copy(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = primaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        
        secondary = primary,
        onSecondary = onPrimary,
        secondaryContainer = primaryContainer,
        onSecondaryContainer = onPrimaryContainer,
        
        tertiary = primary,
        onTertiary = onPrimary,
        tertiaryContainer = primaryContainer,
        onTertiaryContainer = onPrimaryContainer
    )
}

enum class AppTheme {
    DYNAMIC, DEFAULT, OCEAN, FOREST, ROSE, AMBER, LAVENDER
}

@Composable
fun SmartBellTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    appTheme: AppTheme = AppTheme.DEFAULT,
    content: @Composable () -> Unit
) {
    val colorScheme = when (appTheme) {
        AppTheme.DYNAMIC -> {
            val context = LocalContext.current
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            } else {
                if (darkTheme) DarkColorScheme else LightColorScheme
            }
        }
        AppTheme.DEFAULT -> if (darkTheme) DarkColorScheme else LightColorScheme
        AppTheme.OCEAN -> if (darkTheme) {
            createColorScheme(OceanPrimaryDark, OceanOnPrimaryDark, OceanPrimaryContainerDark, OceanOnPrimaryContainerDark, isDark = true)
        } else {
            createColorScheme(OceanPrimary, OceanOnPrimary, OceanPrimaryContainer, OceanOnPrimaryContainer, isDark = false)
        }
        AppTheme.FOREST -> if (darkTheme) {
            createColorScheme(ForestPrimaryDark, ForestOnPrimaryDark, ForestPrimaryContainerDark, ForestOnPrimaryContainerDark, isDark = true)
        } else {
            createColorScheme(ForestPrimary, ForestOnPrimary, ForestPrimaryContainer, ForestOnPrimaryContainer, isDark = false)
        }
        AppTheme.ROSE -> if (darkTheme) {
            createColorScheme(RosePrimaryDark, RoseOnPrimaryDark, RosePrimaryContainerDark, RoseOnPrimaryContainerDark, isDark = true)
        } else {
            createColorScheme(RosePrimary, RoseOnPrimary, RosePrimaryContainer, RoseOnPrimaryContainer, isDark = false)
        }
        AppTheme.AMBER -> if (darkTheme) {
            createColorScheme(AmberPrimaryDark, AmberOnPrimaryDark, AmberPrimaryContainerDark, AmberOnPrimaryContainerDark, isDark = true)
        } else {
            createColorScheme(AmberPrimary, AmberOnPrimary, AmberPrimaryContainer, AmberOnPrimaryContainer, isDark = false)
        }
        AppTheme.LAVENDER -> if (darkTheme) {
            createColorScheme(LavenderPrimaryDark, LavenderOnPrimaryDark, LavenderPrimaryContainerDark, LavenderOnPrimaryContainerDark, isDark = true)
        } else {
            createColorScheme(LavenderPrimary, LavenderOnPrimary, LavenderPrimaryContainer, LavenderOnPrimaryContainer, isDark = false)
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
