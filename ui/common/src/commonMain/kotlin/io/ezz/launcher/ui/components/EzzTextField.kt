package io.ezz.launcher.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.ezz.launcher.ui.theme.EzzMotion
import io.ezz.launcher.ui.theme.EzzPalette
import io.ezz.launcher.ui.theme.EzzRadius
import io.ezz.launcher.ui.theme.EzzTheme

@Composable
fun EzzTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    label: String? = null,
    error: String? = null,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    onTrailingIconClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    singleLine: Boolean = true,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    cornerRadius: Dp = EzzRadius.sm
) {
    val colors = EzzTheme.colors
    val enableAnim = EzzTheme.state.enableAnimations
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    Column(modifier = modifier) {
        if (label != null) {
            Text(
                text = label,
                color = colors.textSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(bottom = 5.dp)
            )
        }

        val borderColor by animateColorAsState(
            targetValue = when {
                error != null -> EzzPalette.Danger
                isFocused -> EzzPalette.Accent
                else -> EzzPalette.Border
            },
            animationSpec = EzzMotion.standardTween(EzzMotion.MicroMs, enableAnim),
            label = "EzzTextFieldBorder"
        )
        val iconColor by animateColorAsState(
            targetValue = if (isFocused) EzzPalette.Accent else EzzPalette.MutedText,
            animationSpec = EzzMotion.standardTween(EzzMotion.MicroMs, enableAnim),
            label = "EzzTextFieldIcon"
        )
        val bgColor by animateColorAsState(
            targetValue = if (isFocused) EzzPalette.PrimarySurface else colors.inputBackground,
            animationSpec = EzzMotion.standardTween(EzzMotion.MicroMs, enableAnim),
            label = "EzzTextFieldBg"
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(cornerRadius))
                .background(bgColor)
                .border(1.dp, borderColor, RoundedCornerShape(cornerRadius))
                .padding(horizontal = 12.dp, vertical = 9.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (leadingIcon != null) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }

                Box(modifier = Modifier.weight(1f)) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            color = EzzPalette.MutedText,
                            fontSize = 13.sp
                        )
                    }

                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = TextStyle(
                            color = EzzPalette.PrimaryText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Normal
                        ),
                        cursorBrush = SolidColor(EzzPalette.Accent),
                        interactionSource = interactionSource,
                        enabled = enabled,
                        readOnly = readOnly,
                        singleLine = singleLine,
                        visualTransformation = visualTransformation,
                        keyboardOptions = keyboardOptions,
                        keyboardActions = keyboardActions
                    )
                }

                if (trailingIcon != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = trailingIcon,
                        contentDescription = null,
                        tint = colors.textMuted,
                        modifier = Modifier
                            .size(16.dp)
                            .then(
                                if (onTrailingIconClick != null) Modifier.clickable(onClick = onTrailingIconClick) else Modifier
                            )
                    )
                }
            }
        }

        if (error != null) {
            Text(
                text = error,
                color = EzzPalette.DangerFg,
                fontSize = 11.sp,
                modifier = Modifier.padding(top = 4.dp, start = 2.dp)
            )
        }
    }
}

@Composable
fun EzzSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Search...",
    onClear: () -> Unit = { onValueChange("") },
    leadingIcon: ImageVector = Icons.Default.Search,
    cornerRadius: Dp = EzzRadius.md,
    focusRequester: FocusRequester? = null
) {
    val enableAnim = EzzTheme.state.enableAnimations
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    val borderColor by animateColorAsState(
        targetValue = if (isFocused) EzzPalette.Accent else EzzPalette.Border,
        animationSpec = EzzMotion.standardTween(EzzMotion.MicroMs, enableAnim),
        label = "EzzSearchBorder"
    )
    val bgColor by animateColorAsState(
        targetValue = if (isFocused) EzzPalette.SecondarySurface else EzzPalette.PrimarySurface,
        animationSpec = EzzMotion.standardTween(EzzMotion.MicroMs, enableAnim),
        label = "EzzSearchBg"
    )
    val iconColor by animateColorAsState(
        targetValue = if (isFocused) EzzPalette.Accent else EzzPalette.MutedText,
        animationSpec = EzzMotion.standardTween(EzzMotion.MicroMs, enableAnim),
        label = "EzzSearchIcon"
    )

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(cornerRadius))
            .padding(horizontal = 10.dp, vertical = 7.dp)
            .onPreviewKeyEvent { keyEvent ->
                if (keyEvent.key == Key.Escape && keyEvent.type == KeyEventType.KeyUp) {
                    if (value.isNotEmpty()) {
                        onClear()
                        true
                    } else false
                } else false
            }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))

            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        color = EzzPalette.MutedText,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier),
                    textStyle = TextStyle(
                        color = EzzPalette.PrimaryText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Normal
                    ),
                    cursorBrush = SolidColor(EzzPalette.Accent),
                    interactionSource = interactionSource,
                    singleLine = true
                )
            }

            if (value.isNotEmpty()) {
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(if (isFocused) EzzPalette.HoverSurface else EzzPalette.ElevatedSurface)
                        .clickable {
                            onClear()
                            try { focusRequester?.requestFocus() } catch (_: Throwable) {}
                        }
                        .pointerHoverIcon(PointerIcon.Hand),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Clear search",
                        tint = if (isFocused) EzzPalette.Accent else EzzPalette.SecondaryText,
                        modifier = Modifier.size(11.dp)
                    )
                }
            }
        }
    }
}
