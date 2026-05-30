package com.yourgame.ui.components

// ══════════════════════════════════════════════════════════════════════════════
//  HealthBar_patched.kt
//  Drop-in replacement for ui/components/HealthBar.kt
//
//  CHANGES vs original:
//   • HealthBar:   22dp heart icon (drawHealthIcon) prepended left of the bar
//   • StaminaBar:  22dp bolt icon  (drawStaminaIcon) prepended left of the bar
//   • WaveDisplay: unchanged — copied verbatim for completeness
//  ZERO gameplay changes. Only visual: icon added, bar dimensions identical.
// ══════════════════════════════════════════════════════════════════════════════

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yourgame.ui.theme.*
import kotlinx.coroutines.delay

// ─────────────────────────────────────────────────────────────────────────────
// HealthBar  — now with leading ❤ icon
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun HealthBar(
    hp: Int,
    max: Int,
    modifier: Modifier = Modifier,
    showLabel: Boolean = true
) {
    val pct    = if (max <= 0) 0f else (hp.toFloat() / max).coerceIn(0f, 1f)
    val animPct by animateFloatAsState(
        targetValue   = pct,
        animationSpec = tween(durationMillis = GameAnimations.durationShort, easing = GameAnimations.easing),
        label         = "hpPct"
    )

    var prevHp      by remember { mutableStateOf(hp) }
    var flashTarget by remember { mutableStateOf(0f) }
    LaunchedEffect(hp) {
        if (hp < prevHp && prevHp > 0) { flashTarget = 1f; delay(100L); flashTarget = 0f }
        prevHp = hp
    }
    val flashAlpha by animateFloatAsState(
        targetValue   = flashTarget,
        animationSpec = tween(durationMillis = 120, easing = GameAnimations.easing),
        label         = "hpFlash"
    )

    // ── NEW: row = icon + bar ─────────────────────────────────────────────────
    Row(verticalAlignment = Alignment.CenterVertically) {

        // ❤ Heart icon  (22 × 22 dp, matches HUD & Icons.html bar-icon spec)
        Canvas(Modifier.size(22.dp)) {
            drawHealthIcon(size.minDimension, size.width / 2f, size.height / 2f)
        }

        Spacer(Modifier.width(6.dp))

        // Bar — identical to original
        Box(
            modifier.width(180.dp).height(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val w   = size.width
                val h   = size.height
                val rad = h / 2f

                drawRectRounded(BgMid.copy(alpha = 0.95f), Offset.Zero, size, rad)

                val fillW = w * animPct
                if (fillW > 1f) {
                    drawRectRounded(
                        brush   = Brush.horizontalGradient(listOf(NeonPurple, HealthRed), startX = 0f, endX = w),
                        topLeft = Offset.Zero,
                        size    = Size(fillW, h),
                        radius  = rad
                    )
                    val glowHeights = listOf(h * 0.38f, h * 0.24f, h * 0.14f)
                    val glowAlphas  = listOf(0.55f, 0.35f, 0.18f)
                    val glowWidths  = listOf(fillW, fillW * 0.85f, fillW * 0.65f)
                    for (i in 0..2) {
                        drawRectRounded(
                            color   = Color.White.copy(alpha = glowAlphas[i]),
                            topLeft = Offset(0f, i * 1.5f),
                            size    = Size(glowWidths[i], glowHeights[i]),
                            radius  = rad
                        )
                    }
                    val breakX = fillW * 0.60f
                    if (breakX > rad && breakX < fillW - rad) {
                        drawLine(Color.White.copy(alpha = 0.45f), Offset(breakX, 2f), Offset(breakX, h - 2f), strokeWidth = 1.5f)
                    }
                    if (fillW > rad * 2f) {
                        drawCircle(Color.White.copy(alpha = 0.80f), radius = rad * 0.45f, center = Offset(fillW - rad * 0.65f, h / 2f))
                    }
                }

                if (flashAlpha > 0.01f) {
                    drawRectRounded(HealthRed.copy(alpha = flashAlpha * 0.70f), Offset.Zero, size, rad)
                }

                drawRectStroke(NeonCyan.copy(alpha = 0.55f), Offset.Zero, size, 1.2f, rad)
            }

            if (showLabel) {
                Text(
                    text  = "HP  $hp / $max",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize      = 9.sp,
                        fontFamily    = androidx.compose.ui.text.font.FontFamily.Monospace,
                        letterSpacing = 0.5.sp
                    ),
                    color = Color.White.copy(alpha = 0.90f)
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// StaminaBar  — now with leading ⚡ icon
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun StaminaBar(
    stamina: Float,
    max: Float,
    modifier: Modifier = Modifier,
    showLabel: Boolean = false
) {
    val pct    = if (max <= 0f) 0f else (stamina / max).coerceIn(0f, 1f)
    val animPct by animateFloatAsState(
        targetValue   = pct,
        animationSpec = tween(durationMillis = GameAnimations.durationShort, easing = GameAnimations.easing),
        label         = "staminaPct"
    )

    // ── NEW: row = icon + bar ─────────────────────────────────────────────────
    Row(verticalAlignment = Alignment.CenterVertically) {

        // ⚡ Bolt icon  (22 × 22 dp)
        Canvas(Modifier.size(22.dp)) {
            drawStaminaIcon(size.minDimension, size.width / 2f, size.height / 2f)
        }

        Spacer(Modifier.width(6.dp))

        // Bar — identical to original
        Box(
            modifier.width(140.dp).height(12.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val w   = size.width
                val h   = size.height
                val rad = h / 2f

                drawRectRounded(BgMid.copy(alpha = 0.95f), Offset.Zero, size, rad)

                val fillW = w * animPct
                if (fillW > 1f) {
                    drawRectRounded(
                        brush   = Brush.horizontalGradient(listOf(StaminaGreen, NeonCyan), startX = 0f, endX = w),
                        topLeft = Offset.Zero,
                        size    = Size(fillW, h),
                        radius  = rad
                    )
                    drawRectRounded(
                        color   = Color.White.copy(alpha = 0.40f),
                        topLeft = Offset.Zero,
                        size    = Size(fillW, h * 0.35f),
                        radius  = rad
                    )
                }

                drawRectStroke(StaminaGreen.copy(alpha = 0.45f), Offset.Zero, size, 1.0f, rad)
            }

            if (showLabel) {
                Text(
                    text  = "ST",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 8.sp),
                    color = Color.White.copy(alpha = 0.80f)
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// WaveDisplay  — UNCHANGED, copied verbatim
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun WaveDisplay(
    globalWave: Int,
    waveCountdown: Float,
    isWaveActive: Boolean,
    waveTimeRemaining: Float = 0f,
    modifier: Modifier = Modifier
) {
    var prevWave by remember { mutableStateOf(globalWave) }
    LaunchedEffect(globalWave) { prevWave = globalWave }
    val popScale by animateFloatAsState(
        targetValue   = 1.0f,
        animationSpec = tween(durationMillis = GameAnimations.durationMedium, easing = GameAnimations.easing),
        label         = "wavePopScale"
    )
    Column(
        modifier              = modifier.graphicsLayer { scaleX = popScale; scaleY = popScale },
        horizontalAlignment   = Alignment.CenterHorizontally,
        verticalArrangement   = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text  = "WAVE  $globalWave",
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp, letterSpacing = 2.sp, color = NeonCyan)
        )
        if (!isWaveActive && waveCountdown > 0f) {
            NeonLoadingDots(color = NeonCyan, size = 4.dp)
        } else if (isWaveActive) {
            val label = if (waveTimeRemaining > 0f) "${waveTimeRemaining.toInt()}s  LEFT" else "BOSS  WAVE"
            Text(text = label, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 8.sp), color = NeonCyan.copy(alpha = 0.65f))
        }
    }
}
