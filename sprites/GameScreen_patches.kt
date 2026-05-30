package com.yourgame.ui.screens

// ══════════════════════════════════════════════════════════════════════════════
//  GameScreen_patches.kt
//  Three drop-in replacement functions for GameScreen.kt
//
//  HOW TO APPLY:
//   1. In GameScreen.kt, find each function by its exact name below and
//      replace its entire body with the version here.
//   2. Add these imports to GameScreen.kt's import block:
//        import com.yourgame.ui.components.drawWeaponIconByName
//        import com.yourgame.ui.components.drawXpOrbGem
//        import com.yourgame.ui.components.drawSoulFlame
//   3. No other files need to change.  Zero gameplay edits.
//
//  FUNCTIONS PATCHED:
//   A) WeaponSlotsRow          — SVG weapon icons replace 3-char text stubs
//   B) drawDamageNumber        — crit=yellow+tilt+glow, player-hit=red+glow, normal=white
//   C) xpOrbs draw block       — diamond gem replaces flat circles (see inline comment)
// ══════════════════════════════════════════════════════════════════════════════

import android.graphics.Paint as NativePaint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import com.yourgame.game.DamageNumberView
import com.yourgame.game.WeaponSlotView
import com.yourgame.ui.components.*
import com.yourgame.ui.theme.*
import kotlin.math.sin

// ─────────────────────────────────────────────────────────────────────────────
// A)  WeaponSlotsRow
//
//  PATCH: replaces the Canvas + Text stub inside each filled slot.
//  The slot chrome (Box, border, size, accent colour) is unchanged.
//  Only the interior drawing changes: SVG icon instead of 3-char text.
//
//  Find in GameScreen.kt:
//    @Composable
//    private fun WeaponSlotsRow(slots: List<WeaponSlotView>, maxSlots: Int) {
//  Replace its entire body with this one.
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun WeaponSlotsRow(slots: List<WeaponSlotView>, maxSlots: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment     = Alignment.CenterVertically
        ) {
            repeat(maxSlots) { i ->
                val slot   = slots.getOrNull(i)
                val accent = if (slot != null) Color(slot.colorArgb) else TextDim.copy(alpha = 0.25f)

                Box(
                    Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            if (slot != null) accent.copy(alpha = 0.18f)
                            else BgMid.copy(alpha = 0.5f)
                        )
                        .border(
                            width = 1.dp,
                            color = accent.copy(alpha = if (slot != null) 0.80f else 0.25f),
                            shape = RoundedCornerShape(6.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (slot != null) {
                        // ── CHANGED: SVG weapon icon instead of 3-char text ──
                        Canvas(Modifier.fillMaxSize()) {
                            val iconSize = size.minDimension * 0.72f
                            val cx = size.width  / 2f
                            val cy = size.height / 2f
                            drawWeaponIconByName(slot.displayName, iconSize, cx, cy, tint = accent)
                        }
                    } else {
                        // Empty slot — faint "+" cross (unchanged from original)
                        Canvas(Modifier.fillMaxSize()) {
                            val cx = size.width / 2f; val cy = size.height / 2f; val arm = 7f
                            drawLine(TextDim.copy(alpha=0.25f), Offset(cx,cy-arm), Offset(cx,cy+arm), 1.5f)
                            drawLine(TextDim.copy(alpha=0.25f), Offset(cx-arm,cy), Offset(cx+arm,cy), 1.5f)
                        }
                    }
                }
            }
        }
        // Count label — unchanged
        androidx.compose.material3.Text(
            text       = "${slots.size}/$maxSlots",
            fontSize   = 8.sp,
            color      = TextDim.copy(alpha = 0.60f),
            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// B)  drawDamageNumber
//
//  PATCH: replaces the private fun DrawScope.drawDamageNumber(d: DamageNumberView)
//  in GameScreen.kt.
//
//  Design spec from HUD & Icons.html:
//   • Crit   → #FFCC00 (XpYellow), 28sp equivalent, bold, -6° tilt,
//              glow shadow rgba(255,204,0,0.8)
//   • Player-hit (HealthRed-tinted) → #FF3333, 22sp, red glow rgba(255,51,51,0.8)
//   • Healing (StaminaGreen-tinted) → #33FF99, 18sp, no tilt
//   • Normal  → #EDEDFF (TextPrimary), 18sp, no tilt
//
//  Detection uses d.isCrit and the hue of d.color (set by GameLoop — no changes there).
// ─────────────────────────────────────────────────────────────────────────────

private fun DrawScope.drawDamageNumber(d: DamageNumberView) {
    val progress = if (d.maxLife > 0f) (1f - d.life / d.maxLife).coerceIn(0f, 1f) else 1f

    // Pop-in / fade-out matching original curve
    val scale = when {
        progress < 0.18f -> 1.3f - progress / 0.18f * 0.3f
        progress > 0.80f -> 1.0f - (progress - 0.80f) / 0.20f * 0.2f
        else             -> 1.0f
    }.coerceAtLeast(0.5f)

    val alpha = if (progress < 0.60f) 1f else 1f - (progress - 0.60f) / 0.40f

    // ── Classify by isCrit + color hue ────────────────────────────────────────
    val isCrit      = d.isCrit
    // HealthRed = Color(0xFFFF3333) → red component ≈ 1.0, green/blue < 0.25
    val isPlayerHit = !isCrit && d.color.red > 0.85f && d.color.green < 0.30f && d.color.blue < 0.30f
    // StaminaGreen = Color(0xFF33FF99) → green > 0.9
    val isHealing   = !isCrit && d.color.green > 0.85f && d.color.red < 0.40f

    // ── Sizes (px) per spec — fixed px feels right in Canvas world-space ───────
    val baseTextPx = when {
        isCrit      -> 54f   // ~28 sp at ~420 dpi
        isPlayerHit -> 44f   // ~22 sp
        isHealing   -> 36f   // ~18 sp
        else        -> 36f   // ~18 sp
    }
    val textPx = baseTextPx * scale

    // ── Colours ───────────────────────────────────────────────────────────────
    val fillColor = when {
        isCrit      -> XpYellow
        isPlayerHit -> HealthRed
        isHealing   -> StaminaGreen
        else        -> TextPrimary
    }

    // ── Glow colour (ARGB for setShadowLayer) ─────────────────────────────────
    val glowArgb = when {
        isCrit      -> android.graphics.Color.argb((alpha * 200).toInt().coerceIn(0,255), 255, 204, 0)
        isPlayerHit -> android.graphics.Color.argb((alpha * 200).toInt().coerceIn(0,255), 255, 51,  51)
        else        -> 0
    }
    val glowBlur = if (isCrit) 12f else 10f

    val text     = d.value.toString()
    val nCanvas  = drawContext.canvas.nativeCanvas

    nCanvas.save()
    nCanvas.translate(d.x, d.y)
    if (isCrit) nCanvas.rotate(-6f)   // crit tilt per spec

    // ── Glow pass (only for crit/player-hit) ─────────────────────────────────
    if (glowArgb != 0) {
        val glowPaint = NativePaint().apply {
            style           = NativePaint.Style.FILL
            color           = fillColor.copy(alpha = alpha * 0.90f).toArgb()
            textSize        = textPx
            isAntiAlias     = true
            isFakeBoldText  = isCrit
            textAlign       = NativePaint.Align.CENTER
            setShadowLayer(glowBlur, 0f, 0f, glowArgb)
        }
        nCanvas.drawText(text, 0f, 0f, glowPaint)
    }

    // ── Outline ───────────────────────────────────────────────────────────────
    val outlinePaint = NativePaint().apply {
        color           = android.graphics.Color.argb((alpha * 200).toInt().coerceIn(0,255), 0, 0, 0)
        textSize        = textPx
        isAntiAlias     = true
        isFakeBoldText  = isCrit
        style           = NativePaint.Style.STROKE
        strokeWidth     = textPx * 0.12f
        strokeJoin      = NativePaint.Join.ROUND
        textAlign       = NativePaint.Align.CENTER
    }
    nCanvas.drawText(text, 0f, 0f, outlinePaint)

    // ── Fill ──────────────────────────────────────────────────────────────────
    val fillPaint = NativePaint().apply {
        color           = fillColor.copy(alpha = alpha).toArgb()
        textSize        = textPx
        isAntiAlias     = true
        isFakeBoldText  = isCrit
        style           = NativePaint.Style.FILL
        textAlign       = NativePaint.Align.CENTER
    }
    nCanvas.drawText(text, 0f, 0f, fillPaint)

    nCanvas.restore()
}

// ─────────────────────────────────────────────────────────────────────────────
// C)  XP orb world-space draw block  (inside WorldCanvas → translate block)
//
//  PATCH: find the xpOrbs.forEach loop in WorldCanvas (around line 755
//  in GameScreen.kt) and replace it with the block below.
//
//  Original:
//    state.xpOrbs.forEach { o ->
//        val pulse = 0.85f + 0.15f * sin((t * 4f + o.phase).toDouble()).toFloat()
//        drawCircle(XpYellow.copy(alpha = 0.35f), radius = o.r * 2.4f * pulse, ...)
//        drawCircle(XpYellow, radius = o.r * pulse, ...)
//        drawCircle(Color.White.copy(alpha = 0.85f), radius = o.r * 0.45f, ...)
//    }
//
//  Replacement (copy this block verbatim):
//
//    state.xpOrbs.forEach { o ->
//        val pulse = 0.85f + 0.15f * sin((t * 4f + o.phase).toDouble()).toFloat()
//        drawXpOrbGem(cx = o.x, cy = o.y, radius = o.r, pulse = pulse)
//    }
//
//  No other change in WorldCanvas needed.
// ─────────────────────────────────────────────────────────────────────────────

// (No Kotlin function needed for this patch — it's a one-liner substitution.
//  See the comment block above for the exact before/after.)

// ─────────────────────────────────────────────────────────────────────────────
// D)  PauseStatsPanel  — stat icons added to each row
//
//  PATCH: find PauseStatsPanel in GameScreen.kt and replace the inner
//  StatRow helper + calls with the version below.
//  The outer Column/Box structure and logic are UNCHANGED.
//
//  The key change: StatRow now accepts an optional iconDraw lambda so each
//  stat can show a 14dp icon on the left.  Calls that don't pass one behave
//  identically to the original.
// ─────────────────────────────────────────────────────────────────────────────

// NOTE: Paste this INSIDE the PauseStatsPanel composable, replacing the
// existing StatRow helper and all its calls.
//
// ─── Replace the StatRow definition ──────────────────────────────────────────
//
//   @Composable
//   fun StatRow(
//       label: String,
//       value: String,
//       iconDraw: (DrawScope.() -> Unit)? = null
//   ) {
//       Row(
//           modifier = Modifier.fillMaxWidth(),
//           horizontalArrangement = Arrangement.SpaceBetween,
//           verticalAlignment = Alignment.CenterVertically
//       ) {
//           Row(
//               verticalAlignment = Alignment.CenterVertically,
//               horizontalArrangement = Arrangement.spacedBy(4.dp)
//           ) {
//               if (iconDraw != null) {
//                   Canvas(Modifier.size(14.dp)) { iconDraw() }
//               } else {
//                   Spacer(Modifier.width(14.dp))
//               }
//               Text(label, fontSize = 8.sp, color = TextDim, fontFamily = FontFamily.Monospace)
//           }
//           Text(value, fontSize = 8.sp, color = NeonCyan, fontFamily = FontFamily.Monospace,
//               fontWeight = FontWeight.Bold)
//       }
//   }
//
// ─── Replace the StatRow calls ────────────────────────────────────────────────
//
//   StatRow("DMG BONUS",   if (s.bonusDamagePercent > 0) "+${s.bonusDamagePercent}%" else "—")  { drawDamageIcon(size.minDimension, size.width/2f, size.height/2f) })
//   StatRow("ATK SPEED",   if (s.bonusAttackSpeedPercent > 0) "+${s.bonusAttackSpeedPercent}%" else "—") { drawAttackSpeedIcon(size.minDimension, size.width/2f, size.height/2f) })
//   StatRow("CRIT CHANCE", "${s.critChancePercent}%") { drawCritChanceIcon(size.minDimension, size.width/2f, size.height/2f) })
//   StatRow("CRIT DMG",    "${s.critDamagePercent}%") { drawCritDamageIcon(size.minDimension, size.width/2f, size.height/2f) })
//   StatRow("MOVE SPD",    "${s.moveSpeed.toInt()}")  { drawMoveSpeedIcon(size.minDimension, size.width/2f, size.height/2f) })
//   StatRow("PICKUP R",    "${s.pickupRadius.toInt()}px") { drawPickupRangeIcon(size.minDimension, size.width/2f, size.height/2f) })
//   StatRow("HP REGEN",    if (s.healthRegenPerSec > 0f) "+${"%.1f".format(s.healthRegenPerSec)}/s" else "—") { drawHealthIcon(size.minDimension, size.width/2f, size.height/2f) })
//   StatRow("XP BONUS",    if (s.bonusXpPercent > 0) "+${s.bonusXpPercent}%" else "—") { drawXpBonusIcon(size.minDimension, size.width/2f, size.height/2f) })
//   StatRow("DODGE",       if (s.dodgeChancePercent > 0) "${s.dodgeChancePercent}%" else "—") { drawDodgeIcon(size.minDimension, size.width/2f, size.height/2f) })
//
// ─────────────────────────────────────────────────────────────────────────────
// END OF PATCHES
// ─────────────────────────────────────────────────────────────────────────────
