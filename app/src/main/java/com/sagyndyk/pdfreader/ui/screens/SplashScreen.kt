package com.sagyndyk.pdfreader.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun SplashScreen() {
    val transition = rememberInfiniteTransition(label = "splash")
    val orbScale = transition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "orbScale",
    )
    val orbAlpha = transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "orbAlpha",
    )
    val cardFloat = transition.animateFloat(
        initialValue = -10f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "cardFloat",
    )
    val shimmerAlpha = transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.75f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "shimmerAlpha",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF06070C),
                        Color(0xFF0B1020),
                        Color(0xFF12162A),
                    ),
                ),
            ),
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 24.dp, top = 72.dp)
                .size(220.dp)
                .graphicsLayer {
                    scaleX = orbScale.value
                    scaleY = orbScale.value
                }
                .alpha(orbAlpha.value)
                .blur(24.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF6B5CFF), Color.Transparent),
                    ),
                    shape = CircleShape,
                ),
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 8.dp, bottom = 60.dp)
                .size(260.dp)
                .graphicsLayer {
                    scaleX = 1.12f - (orbScale.value - 1f)
                    scaleY = 1.12f - (orbScale.value - 1f)
                }
                .alpha(orbAlpha.value * 0.85f)
                .blur(28.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF49B5FF), Color.Transparent),
                    ),
                    shape = CircleShape,
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp, vertical = 42.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White.copy(alpha = 0.08f),
            ) {
                Text(
                    text = "Velora Reader",
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFFD7D2FF),
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                Surface(
                    modifier = Modifier.graphicsLayer { translationY = cardFloat.value },
                    shape = RoundedCornerShape(36.dp),
                    color = Color.White.copy(alpha = 0.08f),
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = 0.10f),
                                        Color.Transparent,
                                    ),
                                ),
                                shape = RoundedCornerShape(36.dp),
                            )
                            .padding(horizontal = 28.dp, vertical = 30.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                            Surface(
                                modifier = Modifier.size(72.dp),
                                shape = RoundedCornerShape(24.dp),
                                color = Color.White.copy(alpha = 0.12f),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "V",
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                    )
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = "Calm tech for immersive PDF reading",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = "Launching a focused reading space with fluid motion, soft light and clean typography.",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = Color(0xFFBCC6E5),
                                )
                            }
                        }
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    repeat(3) { index ->
                        Box(
                            modifier = Modifier
                                .size(width = if (index == 1) 28.dp else 10.dp, height = 10.dp)
                                .alpha(if (index == 1) shimmerAlpha.value else 0.35f)
                                .background(
                                    color = if (index == 1) Color(0xFFC8BEFF) else Color.White,
                                    shape = RoundedCornerShape(999.dp),
                                ),
                        )
                    }
                }
            }

            Text(
                text = "Powered by focus, clarity and motion",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF99A4C8),
            )
        }
    }
}
