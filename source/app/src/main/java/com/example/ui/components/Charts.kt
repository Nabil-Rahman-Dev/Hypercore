package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Simple line chart drawn with Canvas. Values are plotted left (old) to right (new). */
@Composable
fun LineChart(
  values: List<Float>,
  title: String,
  currentLabel: String,
  color: Color,
  modifier: Modifier = Modifier,
  minValue: Float? = null,
  maxValue: Float? = null
) {
  val gridColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
  Column(modifier = modifier.fillMaxWidth()) {
    androidx.compose.foundation.layout.Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween
    ) {
      Text(title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
      Text(currentLabel, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = color)
    }
    Canvas(
      modifier = Modifier
        .fillMaxWidth()
        .height(90.dp)
        .padding(top = 6.dp)
    ) {
      val w = size.width
      val h = size.height
      for (i in 0..2) {
        val y = h * i / 2f
        drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1.dp.toPx())
      }
      if (values.size < 2) return@Canvas
      val lo = minValue ?: values.min()
      var hi = maxValue ?: values.max()
      if (hi - lo < 1f) hi = lo + 1f
      val stepX = w / (values.size - 1)
      val line = Path()
      val fill = Path()
      values.forEachIndexed { i, v ->
        val x = i * stepX
        val y = h - ((v - lo) / (hi - lo)).coerceIn(0f, 1f) * h
        if (i == 0) {
          line.moveTo(x, y)
          fill.moveTo(x, h)
          fill.lineTo(x, y)
        } else {
          line.lineTo(x, y)
          fill.lineTo(x, y)
        }
      }
      fill.lineTo((values.size - 1) * stepX, h)
      fill.close()
      drawPath(fill, color.copy(alpha = 0.15f))
      drawPath(line, color, style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round))
    }
  }
}
