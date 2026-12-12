package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CyanBorder
import com.example.ui.theme.SlateCardElevated
import com.example.ui.theme.SlateCardSurface

@Composable
fun GlassCommandCard(
  modifier: Modifier = Modifier,
  content: @Composable ColumnScope.() -> Unit,
) {
  val shape = RoundedCornerShape(20.dp)
  Column(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(shape)
        .background(
          brush =
            Brush.verticalGradient(
              colors =
                listOf(
                  SlateCardElevated.copy(alpha = 0.82f),
                  SlateCardSurface.copy(alpha = 0.94f),
                ),
            ),
        )
        .border(width = 1.dp, color = CyanBorder, shape = shape)
        .padding(16.dp),
    content = content,
  )
}
