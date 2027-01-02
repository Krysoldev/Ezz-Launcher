package io.ezz.launcher.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.ezz.launcher.ui.audio.EzzAudioService
import io.ezz.launcher.ui.theme.EzzMotion
import io.ezz.launcher.ui.theme.EzzPalette
import io.ezz.launcher.ui.theme.EzzRadius
import io.ezz.launcher.ui.theme.EzzTheme

enum class EzzCardVariant {
    SURFACE,
    ELEVATED,
    OUTLINED,
    GLASS
}

@Composable
fun EzzCard(
    modifier: Modifier = Modifier,
    variant: EzzCardVariant = EzzCardVariant.SURFACE,
    cornerRadius: Dp = EzzRadius.md,
    onClick: (() -> Unit)? = null,
    borderColor: Color? = null,
    backgroundColor: Color? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val state = EzzTheme.state
    val enableAnim = state.enableAnimations
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()

    val scale by animateFloatAsState(
        targetValue = if (enableAnim && onClick != null && isHovered) 1.005f else 1.0f,
        animationSpec = EzzMotion.standardTween(EzzMotion.HoverMs, enableAnim),
        label = "EzzCardScale"
    )

    val liftPx by animateDpAsState(
        targetValue = if (enableAnim && onClick != null && isHovered) (-1).dp else 0.dp,
        animationSpec = EzzMotion.standardTween(EzzMotion.HoverMs, enableAnim),
        label = "EzzCardLift"
    )

    val baseBg = backgroundColor ?: when (variant) {
        EzzCardVariant.SURFACE -> EzzPalette.PrimarySurface
        EzzCardVariant.ELEVATED -> EzzPalette.SecondarySurface
        EzzCardVariant.OUTLINED -> Color(0xFF0C0C0C)
        EzzCardVariant.GLASS -> EzzPalette.PrimarySurface.copy(alpha = 0.92f)
    }

    val targetBg = when {
        isHovered && onClick != null && backgroundColor == null -> EzzPalette.ElevatedSurface
        else -> baseBg
    }

    val targetBorder = borderColor ?: when {
        isHovered && onClick != null -> EzzPalette.BorderStrong
        variant == EzzCardVariant.ELEVATED -> Color(0xFF2E2E2E)
        else -> EzzPalette.Border
    }

    val animatedBg by animateColorAsState(
        targetValue = targetBg,
        animationSpec = EzzMotion.standardTween(EzzMotion.HoverMs, enableAnim),
        label = "EzzCardBg"
    )
    val animatedBorder by animateColorAsState(
        targetValue = targetBorder,
        animationSpec = EzzMotion.standardTween(EzzMotion.HoverMs, enableAnim),
        label = "EzzCardBorder"
    )

    val clickableModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = {
                EzzAudioService.playSelect()
                onClick()
            }
        )
    } else {
        Modifier
    }

    Surface(
        modifier = modifier
            .graphicsLayer {
                translationY = liftPx.toPx()
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(cornerRadius))
            .then(clickableModifier),
        shape = RoundedCornerShape(cornerRadius),
        color = animatedBg,
        border = BorderStroke(1.dp, animatedBorder)
    ) {
        Box {
            content()
        }
    }
}
