package io.ezz.launcher.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import io.ezz.launcher.ui.theme.EzzMotion
import io.ezz.launcher.ui.theme.EzzPalette
import io.ezz.launcher.ui.theme.EzzRadius
import io.ezz.launcher.ui.theme.EzzTheme

/**
 * EzzModal — Minimal premium monochrome modal wrapper for Ezz Launcher.
 */
@Composable
fun EzzModal(
    title: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: ImageVector? = null,
    maxWidth: Dp = 520.dp,
    showCloseButton: Boolean = true,
    content: @Composable () -> Unit
) {
    val enableAnim = EzzTheme.state.enableAnimations
    var isVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        isVisible = true
    }

    Dialog(
        onDismissRequest = {
            isVisible = false
            onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(EzzPalette.Scrim)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                ),
            contentAlignment = Alignment.Center
        ) {
            AnimatedVisibility(
                visible = isVisible,
                enter = fadeIn(EzzMotion.entranceTween(EzzMotion.ModalMs, enableAnim)) +
                    scaleIn(EzzMotion.entranceTween(EzzMotion.ModalMs, enableAnim), initialScale = 0.96f),
                exit = fadeOut(EzzMotion.exitTween(EzzMotion.MicroMs + 40, enableAnim)) +
                    scaleOut(EzzMotion.exitTween(EzzMotion.MicroMs + 40, enableAnim), targetScale = 0.96f)
            ) {
                Box(
                    modifier = modifier
                        .widthIn(max = maxWidth)
                        .fillMaxWidth(0.92f)
                        .clip(RoundedCornerShape(EzzRadius.xl))
                        .background(EzzPalette.PrimarySurface)
                        .border(1.dp, EzzPalette.Border, RoundedCornerShape(EzzRadius.xl))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { /* prevent click through */ }
                        )
                        .padding(24.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Header
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                if (icon != null) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(EzzRadius.md))
                                            .background(EzzPalette.ElevatedSurface)
                                            .border(1.dp, EzzPalette.Border, RoundedCornerShape(EzzRadius.md)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = null,
                                            tint = EzzPalette.PrimaryText,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                Column {
                                    Text(
                                        text = title,
                                        color = EzzPalette.PrimaryText,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = (-0.2).sp
                                    )
                                    if (!subtitle.isNullOrBlank()) {
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = subtitle,
                                            color = EzzPalette.SecondaryText,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }

                            if (showCloseButton) {
                                IconButton(
                                    onClick = onDismiss,
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(RoundedCornerShape(EzzRadius.sm))
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Close",
                                        tint = EzzPalette.SecondaryText,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(EzzPalette.BorderSubtle)
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        // Body
                        content()
                    }
                }
            }
        }
    }
}
