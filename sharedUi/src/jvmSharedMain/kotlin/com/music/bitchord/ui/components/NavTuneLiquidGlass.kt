package com.music.bitchord.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Dominant artwork color from the currently playing track, used to subtly tint
 * Liquid Glass surfaces across NavTune so the UI adapts organically to music.
 */
val LocalGlassAccentColor = compositionLocalOf<Color?> { null }

/**
 * Global toggle for NavTune's iOS 27 Liquid Glass surface treatment in sharedUi.
 */
val LocalNavTuneGlassEnabled = compositionLocalOf { true }

/**
 * Applies tactile spring-physics press & release scaling to any interactive
 * Liquid Glass control (buttons, pills, chips, cards).
 */
@Composable
fun Modifier.glassPressScale(
    interactionSource: InteractionSource,
    pressedScale: Float = 0.955f,
): Modifier {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = 0.62f,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "glassPressScale",
    )
    return graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Renders a clear, water-like iOS 27 Liquid Glass surface with:
 * - Translucent background-aware tint (optionally blended with [LocalGlassAccentColor])
 * - Subtle top-edge water-refraction specular sheen
 * - Directional specular rim highlight (brighter top-left, soft bottom-right)
 * - Optional soft ambient shadow for layered depth
 *
 * Designed to avoid heavy white frosted overlays or opaque cards.
 */
@Composable
fun Modifier.navTuneGlassSurface(
    shape: Shape = RoundedCornerShape(20.dp),
    tintColor: Color? = null,
    surfaceAlpha: Float? = null,
    borderWidth: Dp = 0.75.dp,
    elevation: Dp = 0.dp,
    useAccentTint: Boolean = true,
): Modifier {
    if (!LocalNavTuneGlassEnabled.current) return this

    val isLight = MaterialTheme.colorScheme.surface.luminance() > 0.5f
    val accent = if (useAccentTint) LocalGlassAccentColor.current else null

    val baseColor = tintColor ?: if (isLight) Color(0xFFF8FAFC) else Color(0xFF10131C)
    val effectiveTint = if (accent != null && tintColor == null) {
        lerp(baseColor, accent, if (isLight) 0.08f else 0.12f)
    } else {
        baseColor
    }
    val alpha = surfaceAlpha ?: if (isLight) 0.56f else 0.34f

    val topSheenAlpha = if (isLight) 0.24f else 0.11f
    val bottomDepthAlpha = if (isLight) 0.04f else 0.08f
    val rimTopLeftAlpha = if (isLight) 0.65f else 0.30f
    val rimMidAlpha = if (isLight) 0.18f else 0.07f
    val rimBottomRightAlpha = if (isLight) 0.32f else 0.16f

    val shadowed = if (elevation > 0.dp) {
        this.shadow(
            elevation = elevation,
            shape = shape,
            ambientColor = Color.Black.copy(alpha = 0.28f),
            spotColor = Color.Black.copy(alpha = 0.32f),
        )
    } else {
        this
    }

    return shadowed
        .clip(shape)
        .background(effectiveTint.copy(alpha = alpha), shape)
        .drawWithContent {
            drawContent()
            // Subtle curved-glass top specular sheen & lower depth gradient
            drawRect(
                brush = Brush.verticalGradient(
                    0.0f to Color.White.copy(alpha = topSheenAlpha),
                    0.32f to Color.Transparent,
                    0.75f to Color.Transparent,
                    1.0f to Color.Black.copy(alpha = bottomDepthAlpha),
                ),
            )
        }
        .border(
            width = borderWidth,
            brush = Brush.linearGradient(
                0.0f to Color.White.copy(alpha = rimTopLeftAlpha),
                0.45f to Color.White.copy(alpha = rimMidAlpha),
                1.0f to Color.White.copy(alpha = rimBottomRightAlpha),
                start = Offset.Zero,
                end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
            ),
            shape = shape,
        )
}

/**
 * Pill-shaped Liquid Glass control surface for filter chips, action pills, and badges.
 */
@Composable
fun Modifier.navTuneGlassPill(
    selected: Boolean = false,
    cornerRadius: Dp = 999.dp,
    elevation: Dp = 0.dp,
): Modifier {
    val isLight = MaterialTheme.colorScheme.surface.luminance() > 0.5f
    val accent = LocalGlassAccentColor.current
    val shape = RoundedCornerShape(cornerRadius)
    val selectedTint = accent ?: MaterialTheme.colorScheme.primary
    return if (selected) {
        navTuneGlassSurface(
            shape = shape,
            tintColor = lerp(if (isLight) Color.White else Color(0xFF1E2433), selectedTint, 0.26f),
            surfaceAlpha = if (isLight) 0.72f else 0.48f,
            borderWidth = 0.9.dp,
            elevation = elevation,
            useAccentTint = false,
        )
    } else {
        navTuneGlassSurface(
            shape = shape,
            surfaceAlpha = if (isLight) 0.46f else 0.26f,
            borderWidth = 0.65.dp,
            elevation = elevation,
        )
    }
}
