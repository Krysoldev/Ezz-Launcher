package io.ezz.launcher.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.ezz.launcher.ui.theme.EzzMotion
import io.ezz.launcher.ui.theme.EzzPalette
import io.ezz.launcher.ui.theme.EzzTheme

@Composable
fun EzzToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    description: String? = null,
    enabled: Boolean = true
) {
    val colors = EzzTheme.colors
    val enableAnim = EzzTheme.state.enableAnimations
    val interactionSource = remember { MutableInteractionSource() }

    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 20.dp else 3.dp,
        animationSpec = EzzMotion.standardTween(EzzMotion.MicroMs + 40, enableAnim),
        label = "EzzToggleThumb"
    )
    val trackColor by animateColorAsState(
        targetValue = when {
            !enabled && checked -> EzzPalette.Accent.copy(alpha = 0.35f)
            !enabled -> EzzPalette.SecondarySurface
            checked -> EzzPalette.Accent
            else -> EzzPalette.ElevatedSurface
        },
        animationSpec = EzzMotion.standardTween(EzzMotion.MicroMs + 40, enableAnim),
        label = "EzzToggleTrack"
    )
    val trackBorder by animateColorAsState(
        targetValue = if (checked && enabled) EzzPalette.Accent else EzzPalette.BorderStrong,
        animationSpec = EzzMotion.standardTween(EzzMotion.MicroMs + 40, enableAnim),
        label = "EzzToggleBorder"
    )
    val thumbColor by animateColorAsState(
        targetValue = if (checked) EzzPalette.OnAccent else EzzPalette.SecondaryText,
        animationSpec = EzzMotion.standardTween(EzzMotion.MicroMs + 40, enableAnim),
        label = "EzzToggleThumbColor"
    )

    val switchControl: @Composable () -> Unit = {
        Box(
            modifier = Modifier
                .width(40.dp)
                .height(22.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(trackColor)
                .border(1.dp, trackBorder, RoundedCornerShape(11.dp)),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(thumbColor)
            )
        }
    }

    if (label != null) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    enabled = enabled,
                    onClick = { onCheckedChange(!checked) }
                )
                .padding(vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    color = if (enabled) EzzPalette.PrimaryText else colors.textDisabled,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                if (description != null) {
                    Text(
                        text = description,
                        color = colors.textSecondary,
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            switchControl()
        }
    } else {
        Box(
            modifier = modifier
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    enabled = enabled,
                    onClick = { onCheckedChange(!checked) }
                )
                .padding(vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            switchControl()
        }
    }
}

@Composable
fun EzzSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    modifier: Modifier = Modifier,
    label: String? = null,
    valueDisplay: String = "${value.toInt()}",
    steps: Int = 0,
    enabled: Boolean = true
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (label != null) {
                Text(
                    text = label,
                    color = EzzPalette.PrimaryText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f)
                )
            }
            EzzBadge(
                text = valueDisplay,
                variant = EzzBadgeVariant.PRIMARY
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            steps = steps,
            enabled = enabled,
            colors = SliderDefaults.colors(
                thumbColor = EzzPalette.Accent,
                activeTrackColor = EzzPalette.Accent,
                inactiveTrackColor = EzzPalette.HoverSurface,
                activeTickColor = EzzPalette.OnAccent,
                inactiveTickColor = EzzPalette.BorderStrong
            )
        )
    }
}
