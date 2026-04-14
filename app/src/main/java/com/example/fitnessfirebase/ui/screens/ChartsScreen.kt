package com.example.fitnessfirebase.ui.screens

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fitnessfirebase.ui.theme.*

@Composable
fun ChartsScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundLight)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Text("Your Progress", style = Typography.displayLarge, color = TextPrimary)
        
        ChartCard(
            title = "Weight Trend (kg)", 
            color = PrimaryVibrant, 
            dataPoints = listOf(75f, 74.5f, 74.2f, 73.8f, 73.0f, 72.5f, 72.1f),
            labels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
        )
        ChartCard(
            title = "Average Pace (min/km)", 
            color = WaterBlue, 
            dataPoints = listOf(6.2f, 6.0f, 6.1f, 5.8f, 5.5f, 5.4f, 5.2f),
            labels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
        )
    }
}

@Composable
fun ChartCard(title: String, color: Color, dataPoints: List<Float>, labels: List<String>) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(20.dp), spotColor = Color.Black.copy(alpha = 0.05f)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(title, style = Typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(24.dp))
            LineChart(dataPoints = dataPoints, labels = labels, lineColor = color, modifier = Modifier.fillMaxWidth().height(200.dp))
        }
    }
}

@Composable
fun LineChart(dataPoints: List<Float>, labels: List<String>, lineColor: Color, modifier: Modifier = Modifier) {
    if (dataPoints.isEmpty() || labels.size != dataPoints.size) return

    val textPaint = remember {
        Paint().apply {
            color = android.graphics.Color.GRAY
            textSize = 30f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.DEFAULT_BOLD
        }
    }

    val yAxisPaint = remember {
        Paint().apply {
            color = android.graphics.Color.LTGRAY
            textSize = 28f
            textAlign = Paint.Align.RIGHT
        }
    }

    Canvas(modifier = modifier.padding(bottom = 20.dp, start = 30.dp, end = 10.dp, top = 10.dp)) {
        val maxVal = dataPoints.maxOrNull() ?: 1f
        val minVal = dataPoints.minOrNull() ?: 0f
        val paddedMax = maxVal + (maxVal - minVal) * 0.1f
        val paddedMin = (minVal - (maxVal - minVal) * 0.1f).coerceAtLeast(0f)
        val range = if (paddedMax == paddedMin) 1f else paddedMax - paddedMin
        
        val width = size.width
        val height = size.height
        val stepX = width / (dataPoints.size - 1).coerceAtLeast(1)

        // Draw horizontal grid lines and Y-axis labels
        val gridLines = 4
        for (i in 0..gridLines) {
            val yPos = height - (i * (height / gridLines))
            val value = paddedMin + (i * (range / gridLines))
            
            drawLine(
                color = Color.LightGray.copy(alpha = 0.5f),
                start = Offset(0f, yPos),
                end = Offset(width, yPos),
                strokeWidth = 1.dp.toPx()
            )
            
            drawContext.canvas.nativeCanvas.drawText(
                String.format("%.1f", value),
                -10f,
                yPos + 10f,
                yAxisPaint
            )
        }

        // Draw Line Path
        val path = Path()
        dataPoints.forEachIndexed { index, value ->
            val x = index * stepX
            val normalizedY = 1f - ((value - paddedMin) / range)
            val y = normalizedY * height

            if (index == 0) {
                path.moveTo(x, y)
            } else {
                path.lineTo(x, y)
            }
        }

        drawPath(
            path = path,
            color = lineColor,
            style = Stroke(
                width = 4.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )

        // Draw X-axis labels and points
        dataPoints.forEachIndexed { index, value ->
            val x = index * stepX
            val normalizedY = 1f - ((value - paddedMin) / range)
            val y = normalizedY * height
            
            drawCircle(color = SurfaceWhite, radius = 6.dp.toPx(), center = Offset(x, y))
            drawCircle(color = lineColor, radius = 4.dp.toPx(), center = Offset(x, y))

            drawContext.canvas.nativeCanvas.drawText(
                labels[index],
                x,
                height + 50f,
                textPaint
            )
        }
    }
}
