package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.NavyLightOverlay
import com.example.ui.theme.NavyPrimary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(
    schoolName: String,
    tagline: String,
    onSplashFinished: () -> Unit
) {
    val progress = remember { Animatable(0f) }
    val logoAlpha = remember { Animatable(0f) }
    val logoScale = remember { Animatable(0.86f) }

    LaunchedEffect(Unit) {
        launch { logoAlpha.animateTo(1f, tween(550)) }
        launch { logoScale.animateTo(1f, tween(650, easing = FastOutSlowInEasing)) }
        launch { progress.animateTo(1f, tween(2000, easing = FastOutSlowInEasing)) }
        delay(2200)
        onSplashFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyPrimary)
    ) {
        // Bold lime-green geometric circular arcs matching Screenshot_2026-12-17-23-34-18
        Canvas(modifier = Modifier.fillMaxSize()) {
            val topRadius = size.width * 0.44f
            drawArc(
                color = LimeAccent.copy(alpha = 0.88f),
                startAngle = 80f,
                sweepAngle = 210f,
                useCenter = false,
                topLeft = Offset(size.width * 0.46f, -topRadius * 0.65f),
                size = Size(topRadius * 2f, topRadius * 2f),
                style = Stroke(width = 30.dp.toPx(), cap = StrokeCap.Round)
            )

            val bottomInnerRadius = size.width * 0.36f
            drawCircle(
                color = NavyLightOverlay.copy(alpha = 0.55f),
                radius = bottomInnerRadius,
                center = Offset(size.width * 0.14f, size.height * 0.85f)
            )

            val bottomArcRadius = size.width * 0.50f
            drawArc(
                color = LimeAccent.copy(alpha = 0.72f),
                startAngle = 210f,
                sweepAngle = 175f,
                useCenter = false,
                topLeft = Offset(-bottomArcRadius * 0.78f, size.height * 0.70f),
                size = Size(bottomArcRadius * 2f, bottomArcRadius * 2f),
                style = Stroke(width = 32.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 28.dp)
                .alpha(logoAlpha.value)
                .scale(logoScale.value),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Surface(
                    modifier = Modifier.size(60.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    shadowElevation = 6.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.School,
                            contentDescription = schoolName,
                            tint = NavyPrimary,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }
                Spacer(Modifier.width(14.dp))
                Column {
                    Text(
                        text = schoolName.uppercase(),
                        color = Color.White,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            val spacedTagline = tagline.split("•").joinToString("  •  ") {
                it.trim().toCharArray().joinToString(" ")
            }
            Text(
                text = spacedTagline,
                color = Color.White.copy(alpha = 0.88f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 1.4.sp,
                textAlign = TextAlign.Center
            )
        }

        // Bottom horizontal animated lime loading bar
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 52.dp)
                .width(130.dp)
                .height(4.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.18f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress.value.coerceIn(0.05f, 1f))
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(LimeAccent)
            )
        }
    }
}
