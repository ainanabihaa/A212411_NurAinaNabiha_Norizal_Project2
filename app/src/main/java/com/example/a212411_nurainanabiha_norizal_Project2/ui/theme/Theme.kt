package com.example.a212411_nurainanabiha_norizal_Project2.ui.theme

import android.app.Activity
import android.os.Build
import android.view.View

import androidx.compose.foundation.isSystemInDarkTheme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView

import androidx.core.view.WindowCompat

// ============================================================
// LIGHT COLOUR SCHEME
// ============================================================

private val lightScheme = lightColorScheme(

    primary = primaryLight,
    onPrimary = onPrimaryLight,
    primaryContainer = primaryContainerLight,
    onPrimaryContainer = onPrimaryContainerLight,

    secondary = secondaryLight,
    onSecondary = onSecondaryLight,
    secondaryContainer = secondaryContainerLight,
    onSecondaryContainer = onSecondaryContainerLight,

    tertiary = tertiaryLight,
    onTertiary = onTertiaryLight,
    tertiaryContainer = tertiaryContainerLight,
    onTertiaryContainer = onTertiaryContainerLight,

    error = errorLight,
    onError = onErrorLight,
    errorContainer = errorContainerLight,
    onErrorContainer = onErrorContainerLight,

    background = backgroundLight,
    onBackground = onBackgroundLight,

    surface = surfaceLight,
    onSurface = onSurfaceLight,
    surfaceVariant = surfaceVariantLight,
    onSurfaceVariant = onSurfaceVariantLight,

    outline = outlineLight,
    outlineVariant = outlineVariantLight,

    surfaceDim = surfaceDimLight,
    surfaceBright = surfaceBrightLight,

    surfaceContainerLowest = surfaceContainerLowestLight,
    surfaceContainerLow = surfaceContainerLowLight,
    surfaceContainer = surfaceContainerLight,
    surfaceContainerHigh = surfaceContainerHighLight,
    surfaceContainerHighest = surfaceContainerHighestLight,

    inverseSurface = inverseSurfaceLight,
    inverseOnSurface = inverseOnSurfaceLight,
    inversePrimary = inversePrimaryLight,

    scrim = scrimLight
)

// ============================================================
// DARK COLOUR SCHEME
// ============================================================

private val darkScheme = darkColorScheme(

    primary = primaryDark,
    onPrimary = onPrimaryDark,
    primaryContainer = primaryContainerDark,
    onPrimaryContainer = onPrimaryContainerDark,

    secondary = secondaryDark,
    onSecondary = onSecondaryDark,
    secondaryContainer = secondaryContainerDark,
    onSecondaryContainer = onSecondaryContainerDark,

    tertiary = tertiaryDark,
    onTertiary = onTertiaryDark,
    tertiaryContainer = tertiaryContainerDark,
    onTertiaryContainer = onTertiaryContainerDark,

    error = errorDark,
    onError = onErrorDark,
    errorContainer = errorContainerDark,
    onErrorContainer = onErrorContainerDark,

    background = backgroundDark,
    onBackground = onBackgroundDark,

    surface = surfaceDark,
    onSurface = onSurfaceDark,
    surfaceVariant = surfaceVariantDark,
    onSurfaceVariant = onSurfaceVariantDark,

    outline = outlineDark,
    outlineVariant = outlineVariantDark,

    surfaceDim = surfaceDimDark,
    surfaceBright = surfaceBrightDark,

    surfaceContainerLowest = surfaceContainerLowestDark,
    surfaceContainerLow = surfaceContainerLowDark,
    surfaceContainer = surfaceContainerDark,
    surfaceContainerHigh = surfaceContainerHighDark,
    surfaceContainerHighest = surfaceContainerHighestDark,

    inverseSurface = inverseSurfaceDark,
    inverseOnSurface = inverseOnSurfaceDark,
    inversePrimary = inversePrimaryDark,

    scrim = scrimDark
)

// ============================================================
// ADDITIONAL STAYMATE SEMANTIC COLOURS
// ============================================================

@Immutable
data class StayMateSemanticColors(

    val warning: Color,

    val warningContainer: Color,

    val starred: Color,

    val unread: Color
)

// LIGHT SEMANTIC COLOURS

private val lightSemanticColors = StayMateSemanticColors(

    warning = warningLight,

    warningContainer = warningContainerLight,

    starred = starLight,

    unread = unreadLight
)

// DARK SEMANTIC COLOURS

private val darkSemanticColors = StayMateSemanticColors(

    warning = warningDark,

    warningContainer = warningContainerDark,

    starred = starDark,

    unread = unreadDark
)

// ============================================================
// COMPOSITION LOCAL
// ============================================================

private val LocalStayMateSemanticColors =
    staticCompositionLocalOf {

        lightSemanticColors
    }

// ============================================================
// SHARED STAYMATE DESIGN SYSTEM ACCESS
// ============================================================

object StayMateTheme {

    val colors: StayMateSemanticColors

        @Composable
        get() = LocalStayMateSemanticColors.current

    val typography: StayMateTypography
        get() = StayMateTypography

    val shapes: StayMateShapes
        get() = StayMateShapes

    val dimensions: StayMateDimensions
        get() = StayMateDimensions
}

// ============================================================
// APPLICATION THEME
// ============================================================

@Composable
fun A212411_NurAinaNabiha_Norizal_Project2Theme(

    darkTheme: Boolean = isSystemInDarkTheme(),

    content: @Composable () -> Unit

) {

    val colorScheme = if (darkTheme) {

        darkScheme

    } else {

        lightScheme
    }

    val semanticColors = if (darkTheme) {

        darkSemanticColors

    } else {

        lightSemanticColors
    }

    val view = LocalView.current

    if (!view.isInEditMode) {

        SideEffect {

            setUpEdgeToEdge(
                view = view,
                darkTheme = darkTheme
            )
        }
    }

    CompositionLocalProvider(

        LocalStayMateSemanticColors provides semanticColors

    ) {

        MaterialTheme(

            colorScheme = colorScheme,

            typography = AppTypography,

            shapes = AppShapes,

            content = content
        )
    }
}

// ============================================================
// SYSTEM BARS
// ============================================================

@Suppress("DEPRECATION")
private fun setUpEdgeToEdge(

    view: View,

    darkTheme: Boolean

) {

    val activity = view.context as? Activity ?: return

    val window = activity.window

    WindowCompat.setDecorFitsSystemWindows(
        window,
        false
    )

    window.statusBarColor =
        Color.Transparent.toArgb()

    val navigationBarColor = when {

        Build.VERSION.SDK_INT >= 29 ->

            Color.Transparent.toArgb()

        Build.VERSION.SDK_INT >= 26 ->

            Color(
                0xFF,
                0xFF,
                0xFF,
                0x63
            ).toArgb()

        else ->

            Color(
                0x00,
                0x00,
                0x00,
                0x50
            ).toArgb()
    }

    window.navigationBarColor =
        navigationBarColor

    val controller = WindowCompat.getInsetsController(
        window,
        view
    )

    controller.isAppearanceLightStatusBars =
        !darkTheme

    controller.isAppearanceLightNavigationBars =
        !darkTheme
}