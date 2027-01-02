package io.ezz.launcher.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.ezz.launcher.ui.audio.EzzAudioService
import io.ezz.launcher.ui.theme.EzzMotion
import io.ezz.launcher.ui.theme.EzzPalette
import io.ezz.launcher.ui.theme.EzzRadius
import io.ezz.launcher.ui.theme.EzzTheme

enum class EzzButtonVariant {
    PRIMARY,
    SECONDARY,
    OUTLINE,
    DANGER,
    SUCCESS,
    GHOST
}

enum class EzzButtonSize {
    SMALL,
    MEDIUM,
    LARGE
}

@Composable
fun EzzButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: EzzButtonVariant = EzzButtonVariant.PRIMARY,
    size: EzzButtonSize = EzzButtonSize.MEDIUM,
    icon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    fullWidth: Boolean = false
) {
    val state = EzzTheme.state
    val enableAnim = state.enableAnimations
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = when {
            !enableAnim || !enabled || isLoading -> 1.0f
            isPressed -> 0.975f
            isHovered -> 1.01f
            else -> 1.0f
        },
        animationSpec = EzzMotion.standardTween(EzzMotion.MicroMs, enableAnim),
        label = "EzzButtonScale"
    )

    LaunchedEffect(isHovered) {
        if (isHovered && enabled && !isLoading) {
            EzzAudioService.playHover()
        }
    }

    val (targetBg, targetFg, targetBorder) = when (variant) {
        EzzButtonVariant.PRIMARY -> Triple(
            when {
                isPressed -> EzzPalette.AccentPressed
                isHovered -> EzzPalette.AccentHover
                else -> EzzPalette.Accent
            },
            EzzPalette.OnAccent,
            when {
                isHovered -> EzzPalette.AccentHover
                else -> EzzPalette.Accent
            }
        )
        EzzButtonVariant.SECONDARY -> Triple(
            when {
                isPressed -> Color(0xFF2B2B2B)
                isHovered -> EzzPalette.HoverSurface
                else -> EzzPalette.SecondarySurface
            },
            if (isHovered) Color.White else EzzPalette.PrimaryText,
            if (isHovered) EzzPalette.BorderStrong else EzzPalette.Border
        )
        EzzButtonVariant.OUTLINE -> Triple(
            when {
                isPressed -> EzzPalette.ElevatedSurface
                isHovered -> EzzPalette.SecondarySurface
                else -> Color.Transparent
            },
            if (isHovered) Color.White else EzzPalette.SecondaryText,
            if (isHovered) EzzPalette.BorderStrong else EzzPalette.Border
        )
        EzzButtonVariant.DANGER -> Triple(
            when {
                isPressed -> Color(0xFF3E1717)
                isHovered -> Color(0xFF321313)
                else -> EzzPalette.DangerBg
            },
            if (isHovered) Color.White else EzzPalette.DangerFg,
            if (isHovered) EzzPalette.Danger else EzzPalette.DangerBorder
        )
        EzzButtonVariant.SUCCESS -> Triple(
            when {
                isPressed -> Color(0xFF183825)
                isHovered -> Color(0xFF142E1E)
                else -> EzzPalette.SuccessBg
            },
            if (isHovered) Color.White else EzzPalette.SuccessFg,
            if (isHovered) EzzPalette.Success else EzzPalette.SuccessBorder
        )
        EzzButtonVariant.GHOST -> Triple(
            when {
                isPressed -> EzzPalette.HoverSurface
                isHovered -> EzzPalette.ElevatedSurface
                else -> Color.Transparent
            },
            if (isHovered) Color.White else EzzPalette.SecondaryText,
            if (isHovered) EzzPalette.Border else Color.Transparent
        )
    }

    val containerColor by animateColorAsState(
        targetValue = if (enabled) targetBg else targetBg.copy(alpha = 0.35f),
        animationSpec = EzzMotion.standardTween(EzzMotion.ButtonMs, enableAnim),
        label = "EzzButtonBg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (enabled) targetFg else targetFg.copy(alpha = 0.4f),
        animationSpec = EzzMotion.standardTween(EzzMotion.ButtonMs, enableAnim),
        label = "EzzButtonFg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (enabled) targetBorder else targetBorder.copy(alpha = 0.25f),
        animationSpec = EzzMotion.standardTween(EzzMotion.ButtonMs, enableAnim),
        label = "EzzButtonBorder"
    )

    val (height, fontSize, iconSize, paddingValues, cornerRadius) = when (size) {
        EzzButtonSize.SMALL -> Tuple5(32.dp, 12.sp, 14.dp, PaddingValues(horizontal = 12.dp), EzzRadius.sm)
        EzzButtonSize.MEDIUM -> Tuple5(38.dp, 13.sp, 16.dp, PaddingValues(horizontal = 16.dp), EzzRadius.md)
        EzzButtonSize.LARGE -> Tuple5(46.dp, 14.sp, 18.dp, PaddingValues(horizontal = 22.dp), EzzRadius.md)
    }

    Surface(
        modifier = (if (fullWidth) modifier.fillMaxWidth() else modifier)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .height(height)
            .clip(RoundedCornerShape(cornerRadius))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled && !isLoading,
                onClick = {
                    EzzAudioService.playClick()
                    onClick()
                }
            ),
        shape = RoundedCornerShape(cornerRadius),
        color = containerColor,
        contentColor = contentColor,
        border = if (borderColor.alpha > 0f) BorderStroke(1.dp, borderColor) else null
    ) {
        Row(
            modifier = (if (fullWidth) Modifier.fillMaxWidth() else Modifier).padding(paddingValues),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(iconSize),
                    color = contentColor,
                    strokeWidth = 2.dp
                )
                Spacer(modifier = Modifier.width(8.dp))
            } else if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(iconSize),
                    tint = contentColor
                )
                Spacer(modifier = Modifier.width(8.dp))
            }

            Text(
                text = text,
                fontSize = fontSize,
                fontWeight = FontWeight.SemiBold,
                color = contentColor,
                letterSpacing = 0.1.sp,
                maxLines = 1
            )

            if (trailingIcon != null && !isLoading) {
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = trailingIcon,
                    contentDescription = null,
                    modifier = Modifier.size(iconSize),
                    tint = contentColor
                )
            }
        }
    }
}

@Composable
fun EzzIconButton(
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    variant: EzzButtonVariant = EzzButtonVariant.SECONDARY,
    size: EzzButtonSize = EzzButtonSize.MEDIUM,
    enabled: Boolean = true
) {
    val (dimension, iconDim) = when (size) {
        EzzButtonSize.SMALL -> Pair(30.dp, 15.dp)
        EzzButtonSize.MEDIUM -> Pair(36.dp, 17.dp)
        EzzButtonSize.LARGE -> Pair(42.dp, 19.dp)
    }

    val (bg, fg) = when (variant) {
        EzzButtonVariant.PRIMARY -> Pair(EzzPalette.Accent, EzzPalette.OnAccent)
        EzzButtonVariant.SECONDARY -> Pair(EzzPalette.SecondarySurface, EzzPalette.PrimaryText)
        EzzButtonVariant.OUTLINE -> Pair(Color.Transparent, EzzPalette.SecondaryText)
        EzzButtonVariant.DANGER -> Pair(EzzPalette.DangerBg, EzzPalette.DangerFg)
        EzzButtonVariant.SUCCESS -> Pair(EzzPalette.SuccessBg, EzzPalette.SuccessFg)
        EzzButtonVariant.GHOST -> Pair(Color.Transparent, EzzPalette.SecondaryText)
    }

    EzzIconButton(
        icon = icon,
        onClick = onClick,
        modifier = modifier,
        contentDescription = contentDescription,
        tint = fg,
        backgroundColor = bg,
        size = dimension,
        iconSize = iconDim,
        enabled = enabled
    )
}

@Composable
fun EzzIconButton(
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    tint: Color = EzzPalette.SecondaryText,
    backgroundColor: Color = Color.Transparent,
    size: Dp = 34.dp,
    iconSize: Dp = 16.dp,
    enabled: Boolean = true
) {
    val enableAnim = EzzTheme.state.enableAnimations
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    val isPressed by interactionSource.collectIsPressedAsState()

    val isPrimaryFilled = backgroundColor == EzzPalette.Accent
    val bg by animateColorAsState(
        targetValue = when {
            !enabled -> backgroundColor.copy(alpha = 0.35f)
            isPrimaryFilled && isPressed -> EzzPalette.AccentPressed
            isPrimaryFilled && isHovered -> EzzPalette.AccentHover
            isPressed -> Color(0xFF2B2B2B)
            isHovered -> EzzPalette.HoverSurface
            else -> backgroundColor
        },
        animationSpec = EzzMotion.standardTween(EzzMotion.ButtonMs, enableAnim),
        label = "EzzIconBtnBg"
    )
    val border by animateColorAsState(
        targetValue = when {
            !enabled -> EzzPalette.BorderSubtle
            isPrimaryFilled -> EzzPalette.Accent
            isHovered -> EzzPalette.BorderStrong
            else -> EzzPalette.Border
        },
        animationSpec = EzzMotion.standardTween(EzzMotion.ButtonMs, enableAnim),
        label = "EzzIconBtnBorder"
    )
    val iconTint by animateColorAsState(
        targetValue = when {
            !enabled -> tint.copy(alpha = 0.35f)
            isPrimaryFilled -> tint
            isHovered -> Color.White
            else -> tint
        },
        animationSpec = EzzMotion.standardTween(EzzMotion.ButtonMs, enableAnim),
        label = "EzzIconBtnTint"
    )

    Surface(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(EzzRadius.md))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = {
                    EzzAudioService.playClick()
                    onClick()
                }
            ),
        shape = RoundedCornerShape(EzzRadius.md),
        color = bg,
        border = BorderStroke(1.dp, border)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                modifier = Modifier.size(iconSize),
                tint = iconTint
            )
        }
    }
}

private data class Tuple5<A, B, C, D, E>(val first: A, val second: B, val third: C, val fourth: D, val fifth: E)
