package br.com.pranchalivre.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlin.math.abs

@Composable
fun SoundBars(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(width = 22.dp, height = 18.dp)) {
        val barWidth = 4.dp.toPx()
        val gap = 3.dp.toPx()
        val fractions = floatArrayOf(0.45f, 1f, 0.66f)
        val totalWidth = barWidth * fractions.size + gap * (fractions.size - 1)
        val startX = (size.width - totalWidth) / 2f
        fractions.forEachIndexed { index, fraction ->
            val height = size.height * fraction
            val left = startX + index * (barWidth + gap)
            drawRoundRect(
                color = color,
                topLeft = Offset(left, size.height - height),
                size = Size(barWidth, height),
                cornerRadius = CornerRadius(barWidth / 2f)
            )
        }
    }
}

@Composable
fun VoiceWaveform(color: Color, accent: Color, modifier: Modifier = Modifier) {
    val bars = remember {
        listOf(
            0.18f, 0.34f, 0.52f, 0.38f, 0.74f, 0.92f, 0.62f, 0.44f, 0.8f,
            1f, 0.66f, 0.36f, 0.56f, 0.84f, 0.97f, 0.7f, 0.46f, 0.62f,
            0.86f, 0.54f, 0.34f, 0.68f, 0.42f, 0.26f, 0.16f
        )
    }
    Canvas(modifier = modifier.height(56.dp).fillMaxWidth()) {
        val count = bars.size
        val barWidth = 4.dp.toPx()
        val gap = ((size.width - count * barWidth) / (count - 1)).coerceAtLeast(2.dp.toPx())
        val totalWidth = count * barWidth + gap * (count - 1)
        val startX = (size.width - totalWidth) / 2f
        val center = size.height / 2f
        val centerIndex = (count - 1) / 2f
        bars.forEachIndexed { index, fraction ->
            val height = size.height * 0.92f * fraction
            val left = startX + index * (barWidth + gap)
            val distance = abs(index - centerIndex) / centerIndex
            val alpha = 1f - distance * 0.55f
            val barColor = if (index == 9 || index == 15) accent else color.copy(alpha = alpha)
            drawRoundRect(
                color = barColor,
                topLeft = Offset(left, center - height / 2f),
                size = Size(barWidth, height),
                cornerRadius = CornerRadius(barWidth / 2f)
            )
        }
    }
}
