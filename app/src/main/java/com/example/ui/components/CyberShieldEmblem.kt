package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldActive
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.PrimaryBlueStart

@Composable
fun CyberShieldEmblem(
  isOnline: Boolean,
  modifier: Modifier = Modifier,
  size: Dp = 84.dp,
) {
  val infiniteTransition = rememberInfiniteTransition(label = "shield_glow")
  val pulseAlpha by
    infiniteTransition.animateFloat(
      initialValue = 0.28f,
      targetValue = 0.58f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "pulse_alpha",
    )

  val accentColor = if (isOnline) ElectricCyan else PrimaryBlueStart
  val nodeColor = if (isOnline) EmeraldActive else ElectricCyan

  Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
    Canvas(modifier = Modifier.size(size)) {
      val w = this.size.width
      val h = this.size.height
      val cx = w / 2f
      val cy = h / 2f

      // Soft radial glow behind the shield
      drawCircle(
        brush =
          Brush.radialGradient(
            colors =
              listOf(
                accentColor.copy(alpha = pulseAlpha),
                accentColor.copy(alpha = pulseAlpha * 0.35f),
                Color.Transparent,
              ),
            center = Offset(cx, cy),
            radius = w * 0.62f,
          ),
        radius = w * 0.62f,
        center = Offset(cx, cy),
      )

      // Outer cyber shield path
      val outerShield =
        Path().apply {
          moveTo(cx, h * 0.08f)
          lineTo(w * 0.86f, h * 0.22f)
          lineTo(w * 0.83f, h * 0.54f)
          cubicTo(w * 0.80f, h * 0.74f, w * 0.64f, h * 0.87f, cx, h * 0.94f)
          cubicTo(w * 0.36f, h * 0.87f, w * 0.20f, h * 0.74f, w * 0.17f, h * 0.54f)
          lineTo(w * 0.14f, h * 0.22f)
          close()
        }

      // Shield dark metallic fill
      drawPath(
        path = outerShield,
        brush =
          Brush.verticalGradient(
            colors = listOf(Color(0xFF13223F), ObsidianBackground),
          ),
      )

      // Outer glowing rim
      drawPath(
        path = outerShield,
        brush =
          Brush.linearGradient(
            colors = listOf(ElectricCyan, PrimaryBlueStart, ElectricCyan),
            start = Offset(0f, 0f),
            end = Offset(w, h),
          ),
        style = Stroke(width = w * 0.036f, cap = StrokeCap.Round, join = StrokeJoin.Round),
      )

      // Inner shield ring
      val innerShield =
        Path().apply {
          moveTo(cx, h * 0.17f)
          lineTo(w * 0.77f, h * 0.28f)
          lineTo(w * 0.74f, h * 0.53f)
          cubicTo(w * 0.72f, h * 0.69f, w * 0.59f, h * 0.79f, cx, h * 0.85f)
          cubicTo(w * 0.41f, h * 0.79f, w * 0.28f, h * 0.69f, w * 0.26f, h * 0.53f)
          lineTo(w * 0.23f, h * 0.28f)
          close()
        }
      drawPath(
        path = innerShield,
        color = ElectricCyan.copy(alpha = 0.28f),
        style = Stroke(width = w * 0.016f, join = StrokeJoin.Round),
      )

      // Circuit trace lines inside shield
      val traceWidth = w * 0.024f
      val leftTrace =
        Path().apply {
          moveTo(w * 0.35f, h * 0.36f)
          lineTo(w * 0.43f, h * 0.44f)
          lineTo(w * 0.43f, h * 0.60f)
        }
      val rightTrace =
        Path().apply {
          moveTo(w * 0.65f, h * 0.36f)
          lineTo(w * 0.57f, h * 0.44f)
          lineTo(w * 0.57f, h * 0.60f)
        }
      val centerTrace =
        Path().apply {
          moveTo(cx, h * 0.27f)
          lineTo(cx, h * 0.70f)
        }

      drawPath(leftTrace, color = ElectricCyan.copy(alpha = 0.85f), style = Stroke(traceWidth, cap = StrokeCap.Round, join = StrokeJoin.Round))
      drawPath(rightTrace, color = ElectricCyan.copy(alpha = 0.85f), style = Stroke(traceWidth, cap = StrokeCap.Round, join = StrokeJoin.Round))
      drawPath(centerTrace, color = ElectricCyan, style = Stroke(traceWidth, cap = StrokeCap.Round))

      // Glowing circuit nodes
      val nodes =
        listOf(
          Offset(cx, h * 0.27f),
          Offset(cx, h * 0.70f),
          Offset(w * 0.35f, h * 0.36f),
          Offset(w * 0.65f, h * 0.36f),
          Offset(w * 0.43f, h * 0.60f),
          Offset(w * 0.57f, h * 0.60f),
        )
      nodes.forEachIndexed { index, pt ->
        val r = if (index < 2) w * 0.042f else w * 0.032f
        val dotColor = if (index == 0) nodeColor else ElectricCyan
        drawCircle(color = dotColor.copy(alpha = 0.35f), radius = r * 1.8f, center = pt)
        drawCircle(color = ObsidianBackground, radius = r * 1.05f, center = pt)
        drawCircle(color = dotColor, radius = r * 0.78f, center = pt)
      }
    }
  }
}
