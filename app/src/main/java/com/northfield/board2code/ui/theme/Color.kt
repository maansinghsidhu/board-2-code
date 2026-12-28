package com.northfield.board2code.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

val BlueprintLightBackground = Color(0xFFF8FAFC)
val BlueprintLightSurface = Color(0xFFFFFFFF)
val BlueprintLightSurfaceVariant = Color(0xFFEFF4FB)
val BlueprintLightOnSurface = Color(0xFF0F172A)
val BlueprintLightOnSurfaceVariant = Color(0xFF334155)
val BlueprintLightPrimary = Color(0xFF2563EB)
val BlueprintLightPrimaryContainer = Color(0xFFDBEAFE)
val BlueprintLightOnPrimaryContainer = Color(0xFF1E3A8A)
val BlueprintLightSecondary = Color(0xFF047857)
val BlueprintLightSecondaryAccent = Color(0xFF10B981)
val BlueprintLightSecondaryContainer = Color(0xFFD1FAE5)
val BlueprintLightOnSecondaryContainer = Color(0xFF064E3B)
val BlueprintLightTertiary = Color(0xFFB45309)
val BlueprintLightError = Color(0xFFDC2626)
val BlueprintLightOutline = Color(0xFFCBD5E1)

val BlueprintDarkBackground = Color(0xFF0F172A)
val BlueprintDarkSurface = Color(0xFF1E293B)
val BlueprintDarkSurfaceVariant = Color(0xFF162032)
val BlueprintDarkOnSurface = Color(0xFFF8FAFC)
val BlueprintDarkOnSurfaceVariant = Color(0xFFCBD5E1)
val BlueprintDarkPrimary = Color(0xFF60A5FA)
val BlueprintDarkOnPrimary = Color(0xFF0B192E)
val BlueprintDarkPrimaryContainer = Color(0xFF1E3A8A)
val BlueprintDarkOnPrimaryContainer = Color(0xFFDBEAFE)
val BlueprintDarkSecondary = Color(0xFF34D399)
val BlueprintDarkOnSecondary = Color(0xFF052E16)
val BlueprintDarkSecondaryContainer = Color(0xFF064E3B)
val BlueprintDarkOnSecondaryContainer = Color(0xFFA7F3D0)
val BlueprintDarkTertiary = Color(0xFFFBBF24)
val BlueprintDarkOnTertiary = Color(0xFF291B02)
val BlueprintDarkError = Color(0xFFF87171)
val BlueprintDarkOnError = Color(0xFF450A0A)
val BlueprintDarkOutline = Color(0xFF334155)

val BoardLightColorScheme =
    lightColorScheme(
        primary = BlueprintLightPrimary,
        onPrimary = Color.White,
        primaryContainer = BlueprintLightPrimaryContainer,
        onPrimaryContainer = BlueprintLightOnPrimaryContainer,
        secondary = BlueprintLightSecondary,
        onSecondary = Color.White,
        secondaryContainer = BlueprintLightSecondaryContainer,
        onSecondaryContainer = BlueprintLightOnSecondaryContainer,
        tertiary = BlueprintLightTertiary,
        onTertiary = Color.White,
        background = BlueprintLightBackground,
        onBackground = BlueprintLightOnSurface,
        surface = BlueprintLightSurface,
        onSurface = BlueprintLightOnSurface,
        surfaceVariant = BlueprintLightSurfaceVariant,
        onSurfaceVariant = BlueprintLightOnSurfaceVariant,
        outline = BlueprintLightOutline,
        error = BlueprintLightError,
        onError = Color.White,
    )

val BoardDarkColorScheme =
    darkColorScheme(
        primary = BlueprintDarkPrimary,
        onPrimary = BlueprintDarkOnPrimary,
        primaryContainer = BlueprintDarkPrimaryContainer,
        onPrimaryContainer = BlueprintDarkOnPrimaryContainer,
        secondary = BlueprintDarkSecondary,
        onSecondary = BlueprintDarkOnSecondary,
        secondaryContainer = BlueprintDarkSecondaryContainer,
        onSecondaryContainer = BlueprintDarkOnSecondaryContainer,
        tertiary = BlueprintDarkTertiary,
        onTertiary = BlueprintDarkOnTertiary,
        background = BlueprintDarkBackground,
        onBackground = BlueprintDarkOnSurface,
        surface = BlueprintDarkSurface,
        onSurface = BlueprintDarkOnSurface,
        surfaceVariant = BlueprintDarkSurfaceVariant,
        onSurfaceVariant = BlueprintDarkOnSurfaceVariant,
        outline = BlueprintDarkOutline,
        error = BlueprintDarkError,
        onError = BlueprintDarkOnError,
    )
