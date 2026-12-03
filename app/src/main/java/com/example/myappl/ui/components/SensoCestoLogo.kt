package com.example.myappl.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val SensoBlue = Color(0xFF0088FF)
val SensoDarkNavy = Color(0xFF0F172A)

@Composable
fun SensoCestoLogo(
    modifier: Modifier = Modifier,
    size: Dp = 100.dp,
    showText: Boolean = true
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
    ) {
        // Official Smart Bin Visual Illustration
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(size)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = this.size.width
                val h = this.size.height

                // 1. Wi-Fi Waves on top
                val wifiColor = SensoBlue
                drawArc(
                    color = wifiColor,
                    startAngle = -140f,
                    sweepAngle = 100f,
                    useCenter = false,
                    style = Stroke(width = w * 0.05f, cap = StrokeCap.Round),
                    topLeft = androidx.compose.ui.geometry.Offset(w * 0.3f, h * 0.02f),
                    size = androidx.compose.ui.geometry.Size(w * 0.4f, h * 0.25f)
                )
                drawArc(
                    color = wifiColor,
                    startAngle = -135f,
                    sweepAngle = 90f,
                    useCenter = false,
                    style = Stroke(width = w * 0.05f, cap = StrokeCap.Round),
                    topLeft = androidx.compose.ui.geometry.Offset(w * 0.38f, h * 0.09f),
                    size = androidx.compose.ui.geometry.Size(w * 0.24f, h * 0.16f)
                )

                // 2. Open Lid (Angled Lid)
                val lidPath = Path().apply {
                    moveTo(w * 0.22f, h * 0.35f)
                    lineTo(w * 0.78f, h * 0.28f)
                    lineTo(w * 0.82f, h * 0.36f)
                    lineTo(w * 0.24f, h * 0.42f)
                    close()
                }
                drawPath(path = lidPath, color = SensoBlue)

                // Lid Outline
                val lidOutline = Path().apply {
                    moveTo(w * 0.18f, h * 0.38f)
                    lineTo(w * 0.80f, h * 0.26f)
                    lineTo(w * 0.84f, h * 0.32f)
                    lineTo(w * 0.22f, h * 0.42f)
                    close()
                }
                drawPath(path = lidOutline, color = SensoDarkNavy, style = Stroke(width = w * 0.04f))

                // 3. Bin Body
                val bodyPath = Path().apply {
                    moveTo(w * 0.26f, h * 0.42f)
                    lineTo(w * 0.76f, h * 0.42f)
                    lineTo(w * 0.70f, h * 0.90f)
                    lineTo(w * 0.32f, h * 0.90f)
                    close()
                }
                drawPath(path = bodyPath, color = Color.White)
                drawPath(path = bodyPath, color = SensoDarkNavy, style = Stroke(width = w * 0.045f))

                // 4. Robot Sensor Eyes Panel
                drawRoundRect(
                    color = SensoDarkNavy,
                    topLeft = androidx.compose.ui.geometry.Offset(w * 0.38f, h * 0.48f),
                    size = androidx.compose.ui.geometry.Size(w * 0.26f, h * 0.12f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.04f, w * 0.04f)
                )
                // Left Eye
                drawCircle(
                    color = SensoBlue,
                    radius = w * 0.035f,
                    center = androidx.compose.ui.geometry.Offset(w * 0.44f, h * 0.54f)
                )
                drawCircle(
                    color = Color.White,
                    radius = w * 0.012f,
                    center = androidx.compose.ui.geometry.Offset(w * 0.44f, h * 0.54f)
                )
                // Right Eye
                drawCircle(
                    color = SensoBlue,
                    radius = w * 0.035f,
                    center = androidx.compose.ui.geometry.Offset(w * 0.58f, h * 0.54f)
                )
                drawCircle(
                    color = Color.White,
                    radius = w * 0.012f,
                    center = androidx.compose.ui.geometry.Offset(w * 0.58f, h * 0.54f)
                )

                // 5. Vertical Stripes on Bin Body
                val stripeWidth = w * 0.035f
                val stripeHeight = h * 0.20f
                val startY = h * 0.65f
                drawRoundRect(
                    color = SensoDarkNavy,
                    topLeft = androidx.compose.ui.geometry.Offset(w * 0.40f, startY),
                    size = androidx.compose.ui.geometry.Size(stripeWidth, stripeHeight),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(stripeWidth / 2, stripeWidth / 2)
                )
                drawRoundRect(
                    color = SensoDarkNavy,
                    topLeft = androidx.compose.ui.geometry.Offset(w * 0.49f, startY),
                    size = androidx.compose.ui.geometry.Size(stripeWidth, stripeHeight),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(stripeWidth / 2, stripeWidth / 2)
                )
                drawRoundRect(
                    color = SensoDarkNavy,
                    topLeft = androidx.compose.ui.geometry.Offset(w * 0.58f, startY),
                    size = androidx.compose.ui.geometry.Size(stripeWidth, stripeHeight),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(stripeWidth / 2, stripeWidth / 2)
                )

                // 6. Side Speaker Waves (Right Side)
                drawArc(
                    color = wifiColor,
                    startAngle = -60f,
                    sweepAngle = 120f,
                    useCenter = false,
                    style = Stroke(width = w * 0.045f, cap = StrokeCap.Round),
                    topLeft = androidx.compose.ui.geometry.Offset(w * 0.72f, h * 0.50f),
                    size = androidx.compose.ui.geometry.Size(w * 0.18f, h * 0.25f)
                )
                drawArc(
                    color = wifiColor,
                    startAngle = -50f,
                    sweepAngle = 100f,
                    useCenter = false,
                    style = Stroke(width = w * 0.045f, cap = StrokeCap.Round),
                    topLeft = androidx.compose.ui.geometry.Offset(w * 0.78f, h * 0.55f),
                    size = androidx.compose.ui.geometry.Size(w * 0.18f, h * 0.18f)
                )
            }
        }

        // Official Typography: Senso (Dark/White) + Cesto (Vibrant Blue)
        if (showText) {
            val textStyle = MaterialTheme.typography.headlineSmall
            val textColor = MaterialTheme.colorScheme.onBackground

            Text(
                text = buildAnnotatedString {
                    withStyle(style = SpanStyle(color = textColor, fontWeight = FontWeight.ExtraBold)) {
                        append("Senso")
                    }
                    withStyle(style = SpanStyle(color = SensoBlue, fontWeight = FontWeight.ExtraBold)) {
                        append("cesto")
                    }
                },
                fontSize = (size.value * 0.22f).sp,
                letterSpacing = (-0.5).sp
            )
        }
    }
}
