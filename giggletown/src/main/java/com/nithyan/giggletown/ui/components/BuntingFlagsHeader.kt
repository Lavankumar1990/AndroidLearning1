package com.nithyan.giggletown.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Festive Bunting Flags graphic decorative header for toddler joy.
 */
@Composable
fun BuntingFlagsHeader(
    modifier: Modifier = Modifier,
    height: Dp = 36.dp
) {
    val flagColors = listOf(
        Color(0xFFFF5252), // Red
        Color(0xFFFF4081), // Pink
        Color(0xFFE040FB), // Purple
        Color(0xFF7C4DFF), // Indigo
        Color(0xFF536DFE), // Blue
        Color(0xFF40C4FF), // Sky Blue
        Color(0xFF1DE9B6), // Teal
        Color(0xFF69F0AE), // Mint
        Color(0xFFFFD740), // Yellow
        Color(0xFFFFAB40)  // Orange
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        val width = size.width
        val h = size.height
        val flagCount = 10
        val flagWidth = width / flagCount

        // Draw curved string
        val stringPath = Path().apply {
            moveTo(0f, h * 0.2f)
            quadraticTo(width * 0.5f, h * 0.45f, width, h * 0.2f)
        }
        drawPath(
            path = stringPath,
            color = Color(0xFF795548),
            style = Stroke(width = 3.dp.toPx())
        )

        // Draw triangles hanging from string
        for (i in 0 until flagCount) {
            val leftX = i * flagWidth
            val rightX = (i + 1) * flagWidth
            val midX = (leftX + rightX) / 2f
            
            // Y baseline follows string curvature slightly
            val normalizedX = midX / width
            val stringY = h * 0.2f + (1f - (2f * normalizedX - 1f) * (2f * normalizedX - 1f)) * (h * 0.25f)
            val flagBottomY = stringY + h * 0.55f

            val flagPath = Path().apply {
                moveTo(leftX, stringY)
                lineTo(rightX, stringY)
                lineTo(midX, flagBottomY)
                close()
            }

            drawPath(
                path = flagPath,
                color = flagColors[i % flagColors.size]
            )
        }
    }
}