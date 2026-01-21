package com.dhruv.savediscipline.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dhruv.savediscipline.ui.theme.IncomeGreen
import com.dhruv.savediscipline.ui.theme.ExpenseRed
import com.dhruv.savediscipline.ui.theme.Accent

@Composable
fun RadialProgressRing(
    progress: Float,
    modifier: Modifier = Modifier,
    size: Dp = 180.dp,
    strokeWidth: Dp = 16.dp,
    subtitle: String? = null
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 1500),
        label = "radial_progress"
    )

    val color = when {
        progress < 0.3f -> ExpenseRed
        progress < 0.7f -> Accent
        else -> IncomeGreen
    }

    Box(contentAlignment = Alignment.Center, modifier = modifier) {
        Canvas(modifier = Modifier.size(size)) {
            // Background Track with soft glow
            drawCircle(
                color = color.copy(alpha = 0.05f),
                style = Stroke(width = (strokeWidth + 4.dp).toPx())
            )
            drawCircle(
                color = Color.LightGray.copy(alpha = 0.15f),
                style = Stroke(width = strokeWidth.toPx())
            )
            
            // Progress Arc with Gradient
            drawArc(
                brush = Brush.sweepGradient(
                    0.0f to color.copy(alpha = 0.7f),
                    animatedProgress to color,
                    1.0f to color.copy(alpha = 0.7f)
                ),
                startAngle = -90f,
                sweepAngle = 360 * animatedProgress,
                useCenter = false,
                style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${(progress * 100).toInt()}%",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = (size.value / 4).sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )
            }
        }
    }
}
