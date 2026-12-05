package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.NeonCyan

@Composable
fun CodeNovaSymbol(
  modifier: Modifier = Modifier,
  size: Dp = 28.dp,
) {
  val primary = MaterialTheme.colorScheme.primary
  val secondary = MaterialTheme.colorScheme.secondary
  Canvas(modifier = modifier.size(size)) {
    val w = this.size.width
    val h = this.size.height
    val stroke = w * 0.11f

    // Left geometric angle bracket <
    val leftPath =
      Path().apply {
        moveTo(w * 0.38f, h * 0.2f)
        lineTo(w * 0.12f, h * 0.5f)
        lineTo(w * 0.38f, h * 0.8f)
      }
    drawPath(
      path = leftPath,
      brush = Brush.linearGradient(listOf(secondary, primary)),
      style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )

    // Right geometric angle bracket >
    val rightPath =
      Path().apply {
        moveTo(w * 0.62f, h * 0.2f)
        lineTo(w * 0.88f, h * 0.5f)
        lineTo(w * 0.62f, h * 0.8f)
      }
    drawPath(
      path = rightPath,
      brush = Brush.linearGradient(listOf(primary, secondary)),
      style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )

    // Center 4-point Nova Star Prism
    val cx = w * 0.5f
    val cy = h * 0.5f
    val rOuter = w * 0.22f
    val rInner = w * 0.06f
    val star =
      Path().apply {
        moveTo(cx, cy - rOuter)
        lineTo(cx + rInner, cy - rInner)
        lineTo(cx + rOuter, cy)
        lineTo(cx + rInner, cy + rInner)
        lineTo(cx, cy + rOuter)
        lineTo(cx - rInner, cy + rInner)
        lineTo(cx - rOuter, cy)
        lineTo(cx - rInner, cy - rInner)
        close()
      }
    drawPath(
      path = star,
      brush = Brush.radialGradient(listOf(Color.White, NeonCyan, ElectricPurple), Offset(cx, cy), rOuter * 1.4f),
    )
  }
}

@Composable
fun CodeNovaBrandMark(
  modifier: Modifier = Modifier,
  showText: Boolean = true,
  symbolSize: Dp = 28.dp,
) {
  Row(
    modifier = modifier,
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    CodeNovaSymbol(size = symbolSize)
    if (showText) {
      Text(
        text = "CodeNova",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onBackground,
      )
    }
  }
}
