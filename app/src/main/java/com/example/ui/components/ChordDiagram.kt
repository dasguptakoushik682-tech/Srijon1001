package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ChordDefinition
import com.example.ui.theme.AccentGold
import com.example.ui.theme.AccentNeon
import com.example.ui.theme.AccentPrimary
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ChordDiagramCanvas(
    chord: ChordDefinition,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val stringNames = listOf("E", "A", "D", "G", "B", "e")

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(210.dp)
    ) {
        val horizontalPad = 42.dp.toPx()
        val topPad = 34.dp.toPx()
        val bottomPad = 28.dp.toPx()

        val boardWidth = (size.width - horizontalPad * 2).coerceAtLeast(100f)
        val boardHeight = (size.height - topPad - bottomPad).coerceAtLeast(100f)
        val fretCount = 5
        val stringSpacing = boardWidth / 5f
        val fretSpacing = boardHeight / fretCount

        // Nut or fret offset label
        if (chord.startFret == 1) {
            drawRect(
                color = AccentGold,
                topLeft = Offset(horizontalPad - 2f, topPad - 5f),
                size = Size(boardWidth + 4f, 6f)
            )
        } else {
            val fretText = textMeasurer.measure(
                text = "${chord.startFret}fr",
                style = TextStyle(color = AccentGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            )
            drawText(
                textLayoutResult = fretText,
                topLeft = Offset(horizontalPad - fretText.size.width - 10f, topPad + fretSpacing * 0.25f)
            )
        }

        // Draw frets
        for (f in 0..fretCount) {
            val y = topPad + f * fretSpacing
            drawLine(
                color = Color(0xFF47416B),
                start = Offset(horizontalPad, y),
                end = Offset(horizontalPad + boardWidth, y),
                strokeWidth = if (f == 0) 3f else 2f
            )
        }

        // Draw strings (thicker bass strings on left)
        for (s in 0..5) {
            val x = horizontalPad + s * stringSpacing
            val thickness = 4.2f - s * 0.45f
            drawLine(
                color = Color(0xFFB8B8CC).copy(alpha = 0.72f),
                start = Offset(x, topPad),
                end = Offset(x, topPad + boardHeight),
                strokeWidth = thickness
            )
            // String name at bottom
            val label = textMeasurer.measure(
                text = stringNames[s],
                style = TextStyle(color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Medium)
            )
            drawText(
                textLayoutResult = label,
                topLeft = Offset(x - label.size.width / 2f, topPad + boardHeight + 8.dp.toPx())
            )
        }

        // Optional barre indicator
        val barre = chord.barreFret
        if (barre != null) {
            val relFret = (barre - chord.startFret) + 1
            if (relFret in 1..fretCount) {
                val firstString = chord.frets.indexOfFirst { it == barre }
                val lastString = chord.frets.indexOfLast { it == barre }
                if (firstString in 0..5 && lastString > firstString) {
                    val leftX = horizontalPad + firstString * stringSpacing - 12.dp.toPx()
                    val rightX = horizontalPad + lastString * stringSpacing + 12.dp.toPx()
                    val cy = topPad + (relFret - 0.5f) * fretSpacing
                    drawRoundRect(
                        color = AccentPrimary.copy(alpha = 0.85f),
                        topLeft = Offset(leftX, cy - 10.dp.toPx()),
                        size = Size(rightX - leftX, 20.dp.toPx()),
                        cornerRadius = CornerRadius(24f, 24f)
                    )
                }
            }
        }

        // Finger dots & open/mute markers
        chord.frets.forEachIndexed { s, fret ->
            val x = horizontalPad + s * stringSpacing
            when {
                fret < 0 -> {
                    val m = textMeasurer.measure(
                        text = "×",
                        style = TextStyle(color = Color(0xFFEF4444), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    )
                    drawText(m, topLeft = Offset(x - m.size.width / 2f, topPad - m.size.height - 6.dp.toPx()))
                }
                fret == 0 -> {
                    drawCircle(
                        color = AccentNeon,
                        radius = 6.dp.toPx(),
                        center = Offset(x, topPad - 15.dp.toPx()),
                        style = Stroke(width = 2.4f)
                    )
                }
                else -> {
                    val relFret = (fret - chord.startFret) + 1
                    if (relFret in 1..fretCount) {
                        val cy = topPad + (relFret - 0.5f) * fretSpacing
                        drawCircle(
                            color = AccentNeon,
                            radius = 11.dp.toPx(),
                            center = Offset(x, cy)
                        )
                        val fNum = chord.fingers.getOrNull(s) ?: 0
                        if (fNum > 0) {
                            val txt = textMeasurer.measure(
                                text = fNum.toString(),
                                style = TextStyle(color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            )
                            drawText(txt, topLeft = Offset(x - txt.size.width / 2f, cy - txt.size.height / 2f))
                        }
                    }
                }
            }
        }
    }
}
