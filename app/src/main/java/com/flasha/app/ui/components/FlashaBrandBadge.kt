package com.flasha.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.flasha.app.ui.theme.FlashaPurple

@Composable
fun FlashaBrandBadge(
    modifier: Modifier = Modifier,
    size: Dp = 68.dp,
    animate: Boolean = true
) {
    val scale = if (animate) {
        val transition = rememberInfiniteTransition(label = "brandPulse")
        val animated by transition.animateFloat(
            initialValue = 1f,
            targetValue = 1.05f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulseScale"
        )
        animated
    } else {
        1f
    }

    val shape = RoundedCornerShape(size * 0.28f)
    Box(
        modifier = modifier
            .scale(scale)
            .size(size)
            .shadow(
                elevation = 14.dp,
                shape = shape,
                ambientColor = FlashaPurple.copy(alpha = 0.35f),
                spotColor = FlashaPurple.copy(alpha = 0.45f)
            )
            .clip(shape)
            .background(FlashaGradients.badge),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.Bolt,
            contentDescription = "FLASHA logo",
            tint = Color.White,
            modifier = Modifier.size(size * 0.56f)
        )
    }
}
