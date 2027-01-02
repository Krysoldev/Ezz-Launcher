package io.ezz.launcher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.ezz.launcher.core.model.instance.LoaderType
import io.ezz.launcher.ui.theme.EzzPalette
import io.ezz.launcher.ui.theme.EzzRadius

enum class EzzBadgeVariant {
    PRIMARY,
    SUCCESS,
    WARNING,
    DANGER,
    INFO,
    NEUTRAL
}

@Composable
fun EzzBadge(
    text: String,
    modifier: Modifier = Modifier,
    variant: EzzBadgeVariant = EzzBadgeVariant.NEUTRAL,
    dotColor: Color? = null
) {
    val (bg, textColor, borderColor, defaultDot) = when (variant) {
        EzzBadgeVariant.PRIMARY -> Tuple4(EzzPalette.ElevatedSurface, EzzPalette.Accent, EzzPalette.BorderStrong, EzzPalette.Accent)
        EzzBadgeVariant.SUCCESS -> Tuple4(EzzPalette.SuccessBg, EzzPalette.SuccessFg, EzzPalette.SuccessBorder, EzzPalette.Success)
        EzzBadgeVariant.WARNING -> Tuple4(EzzPalette.WarningBg, EzzPalette.WarningFg, EzzPalette.WarningBorder, EzzPalette.Warning)
        EzzBadgeVariant.DANGER -> Tuple4(EzzPalette.DangerBg, EzzPalette.DangerFg, EzzPalette.DangerBorder, EzzPalette.Danger)
        EzzBadgeVariant.INFO -> Tuple4(EzzPalette.SecondarySurface, EzzPalette.PrimaryText, EzzPalette.Border, null)
        EzzBadgeVariant.NEUTRAL -> Tuple4(EzzPalette.SecondarySurface, EzzPalette.SecondaryText, EzzPalette.Border, null)
    }

    val finalDot = dotColor ?: defaultDot

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(EzzRadius.xs))
            .background(bg)
            .border(1.dp, borderColor, RoundedCornerShape(EzzRadius.xs))
            .padding(horizontal = 7.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (finalDot != null) {
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(finalDot)
                )
                Spacer(modifier = Modifier.width(5.dp))
            }

            Text(
                text = text,
                color = textColor,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.25.sp,
                maxLines = 1
            )
        }
    }
}

@Composable
fun EzzLoaderBadge(
    loaderType: LoaderType,
    modifier: Modifier = Modifier
) {
    val (label, bg, fg, border) = when (loaderType) {
        LoaderType.VANILLA -> Tuple4("VANILLA", EzzPalette.SecondarySurface, EzzPalette.SecondaryText, EzzPalette.Border)
        LoaderType.FABRIC -> Tuple4("FABRIC", EzzPalette.ElevatedSurface, EzzPalette.Accent, EzzPalette.BorderStrong)
        LoaderType.OPTIFINE -> Tuple4("OPTIFINE", EzzPalette.ElevatedSurface, EzzPalette.Accent, EzzPalette.BorderStrong)
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(EzzRadius.xs))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(EzzRadius.xs))
            .padding(horizontal = 7.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = fg,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp
        )
    }
}

private data class Tuple4<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
