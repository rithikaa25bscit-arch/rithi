package com.flasha.app.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Centers content and constrains maximum width on tablets, foldables, and landscape screens.
 */
@Composable
fun FlashaResponsiveContainer(
    modifier: Modifier = Modifier,
    maxWidth: Dp = 560.dp,
    contentAlignment: Alignment = Alignment.TopCenter,
    content: @Composable (isWideScreen: Boolean) -> Unit
) {
    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = contentAlignment
    ) {
        val isWide = this.maxWidth >= 700.dp
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = if (isWide) 980.dp else maxWidth)
        ) {
            content(isWide)
        }
    }
}
