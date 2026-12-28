package com.flasha.app.ui.components

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.flasha.app.ui.theme.DarkBackground
import com.flasha.app.ui.theme.FlashaBlue
import com.flasha.app.ui.theme.FlashaIceWhite
import com.flasha.app.ui.theme.FlashaLavender
import com.flasha.app.ui.theme.FlashaPurple
import com.flasha.app.ui.theme.FlashaRoyalBlue
import com.flasha.app.ui.theme.FlashaViolet

object FlashaGradients {

    val primaryButton: Brush
        get() = Brush.linearGradient(
            colors = listOf(FlashaBlue, FlashaPurple),
            start = Offset(0f, 0f),
            end = Offset(900f, 180f)
        )

    val heroCard: Brush
        get() = Brush.linearGradient(
            colors = listOf(
                Color(0xFF1D4ED8),
                Color(0xFF4F46E5),
                Color(0xFF7C3AED)
            ),
            start = Offset(0f, 0f),
            end = Offset(1000f, 600f)
        )

    val badge: Brush
        get() = Brush.linearGradient(
            colors = listOf(FlashaRoyalBlue, FlashaViolet),
            start = Offset(0f, 0f),
            end = Offset(200f, 200f)
        )

    @Composable
    fun screenBackground(isDark: Boolean = isSystemInDarkTheme()): Brush {
        return if (isDark) {
            Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF0E1630),
                    Color(0xFF151232),
                    DarkBackground
                )
            )
        } else {
            Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFEFF4FF),
                    FlashaLavender.copy(alpha = 0.65f),
                    FlashaIceWhite
                )
            )
        }
    }

    @Composable
    fun cardBorder(isDark: Boolean = isSystemInDarkTheme()): Brush {
        return if (isDark) {
            Brush.linearGradient(
                colors = listOf(
                    FlashaRoyalBlue.copy(alpha = 0.35f),
                    FlashaViolet.copy(alpha = 0.25f),
                    Color.White.copy(alpha = 0.08f)
                )
            )
        } else {
            Brush.linearGradient(
                colors = listOf(
                    Color.White,
                    FlashaLavender,
                    FlashaRoyalBlue.copy(alpha = 0.16f)
                )
            )
        }
    }
}
