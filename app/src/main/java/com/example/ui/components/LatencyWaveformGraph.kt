package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.example.ui.LatencySample
import com.example.ui.theme.CyanBorder
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldActive
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.RoseOffline
import com.example.ui.theme.SlateInputSurface
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun LatencyWaveformGraph(
  samples: List<LatencySample>,
  isOnline: Boolean,
  latestLatencyMs: Int?,
  modifier: Modifier = Modifier,
) {
  val infiniteTransition = rememberInfiniteTransition(label = "ping_dot")
  val pulseRadius by
    infiniteTransition.animateFloat(
      initialValue = 6f,
      targetValue = 14f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(1200, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "ping_dot_radius",
    )

  var selectedIndex by remember { mutableStateOf<Int?>(null) }
  val activeSelectedIndex = selectedIndex?.takeIf { it in samples.indices }
  val inspectedSample = activeSelectedIndex?.let { samples[it] }

  val validLatencies = samples.mapNotNull { it.latencyMs }
  val avgLatency = if (validLatencies.isNotEmpty()) validLatencies.average().toInt() else null
  val timeFormatter = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }

  Column(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(14.dp))
        .background(SlateInputSurface)
        .border(1.dp, CyanBorder, RoundedCornerShape(14.dp))
        .padding(12.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text =
          if (inspectedSample != null) {
            "@ ${timeFormatter.format(Date(inspectedSample.timestampMs))}"
          } else {
            "LIVE PING WAVEFORM (3s POLL)"
          },
        style = MaterialTheme.typography.labelSmall,
        color = if (inspectedSample != null) ElectricCyan else MutedSlate,
      )
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        val displayLatency = inspectedSample?.latencyMs ?: latestLatencyMs
        val displayOnline = inspectedSample?.isOnline ?: isOnline
        val prefix = if (inspectedSample != null) "PIN:" else "NOW:"
        Text(
          text =
            when {
              displayLatency != null -> "$prefix ${displayLatency}ms"
              samples.isEmpty() -> "SCANNING..."
              else -> "$prefix TIMEOUT"
            },
          style = MaterialTheme.typography.labelMedium,
          color = if (displayOnline) ElectricCyan else RoseOffline,
        )
        if (avgLatency != null) {
          Text(
            text = "AVG: ${avgLatency}ms",
            style = MaterialTheme.typography.labelMedium,
            color = MutedSlate,
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(10.dp))

    Box(
      modifier =
        Modifier
          .fillMaxWidth()
          .height(84.dp)
          .pointerInput(samples.size) {
            detectTapGestures(
              onTap = { offset ->
                if (samples.isNotEmpty() && size.width > 0) {
                  val idx =
                    if (samples.size == 1) 0
                    else ((offset.x / size.width.toFloat()) * (samples.size - 1))
                      .roundToInt()
                      .coerceIn(0, samples.lastIndex)
                  selectedIndex = if (selectedIndex == idx) null else idx
                }
              }
            )
          }
          .pointerInput(samples.size) {
            detectHorizontalDragGestures(
              onDragEnd = { selectedIndex = null },
              onDragCancel = { selectedIndex = null },
              onHorizontalDrag = { change, _ ->
                change.consume()
                if (samples.isNotEmpty() && size.width > 0) {
                  val idx =
                    if (samples.size == 1) 0
                    else ((change.position.x / size.width.toFloat()) * (samples.size - 1))
                      .roundToInt()
                      .coerceIn(0, samples.lastIndex)
                  selectedIndex = idx
                }
              },
            )
          },
    ) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val padTop = 8f
        val padBottom = 10f
        val usableH = (h - padTop - padBottom).coerceAtLeast(10f)

        val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
        listOf(0.25f, 0.55f, 0.85f).forEach { frac ->
          val y = padTop + usableH * frac
          drawLine(
            color = ElectricCyan.copy(alpha = 0.12f),
            start = Offset(0f, y),
            end = Offset(w, y),
            strokeWidth = 1.5f,
            pathEffect = dashEffect,
          )
        }

        if (samples.isEmpty()) {
          drawLine(
            color = ElectricCyan.copy(alpha = 0.35f),
            start = Offset(0f, padTop + usableH * 0.7f),
            end = Offset(w, padTop + usableH * 0.7f),
            strokeWidth = 2.5f,
          )
          return@Canvas
        }

        val maxObserved = max(60, (validLatencies.maxOrNull() ?: 40) + 15).toFloat()
        val pointCount = max(samples.size, 2)
        val stepX = w / (pointCount - 1).coerceAtLeast(1)

        val points =
          samples.mapIndexed { idx, sample ->
            val x = if (samples.size == 1) w * 0.5f else idx * stepX
            val normalized =
              if (sample.latencyMs != null && sample.isOnline) {
                (sample.latencyMs.toFloat() / maxObserved).coerceIn(0.06f, 0.92f)
              } else {
                0.04f
              }
            val y = padTop + usableH * (1f - normalized)
            Offset(x, y)
          }

        val lineColor = if (isOnline) ElectricCyan else RoseOffline
        val dotColor = if (isOnline) EmeraldActive else RoseOffline

        if (points.size >= 2) {
          val strokePath = Path()
          val fillPath = Path()

          strokePath.moveTo(points.first().x, points.first().y)
          fillPath.moveTo(points.first().x, h)
          fillPath.lineTo(points.first().x, points.first().y)

          for (i in 0 until points.lastIndex) {
            val p0 = points[i]
            val p1 = points[i + 1]
            val midX = (p0.x + p1.x) / 2f
            strokePath.cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
            fillPath.cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
          }

          fillPath.lineTo(points.last().x, h)
          fillPath.close()

          drawPath(
            path = fillPath,
            brush =
              Brush.verticalGradient(
                colors = listOf(lineColor.copy(alpha = 0.32f), Color.Transparent),
                startY = 0f,
                endY = h,
              ),
          )

          drawPath(
            path = strokePath,
            color = lineColor,
            style = Stroke(width = 4f, cap = StrokeCap.Round, join = StrokeJoin.Round),
          )
        }

        // Crosshair & highlight on inspected point
        if (activeSelectedIndex != null && activeSelectedIndex in points.indices) {
          val sel = points[activeSelectedIndex]
          drawLine(
            color = ElectricCyan.copy(alpha = 0.45f),
            start = Offset(sel.x, 0f),
            end = Offset(sel.x, h),
            strokeWidth = 2f,
            pathEffect = dashEffect,
          )
          drawCircle(color = ElectricCyan.copy(alpha = 0.3f), radius = 13f, center = sel)
          drawCircle(color = ElectricCyan, radius = 6.5f, center = sel)
        }

        val lastPt = points.last()
        drawCircle(
          color = dotColor.copy(alpha = 0.3f),
          radius = pulseRadius,
          center = lastPt,
        )
        drawCircle(color = dotColor, radius = 5.5f, center = lastPt)
      }
    }
  }
}
