package com.yourgame.ui.components

// ══════════════════════════════════════════════════════════════════════════════
//  Icons.kt  —  ALL game icons extracted from HUD & Icons.html
//
//  SOURCE:   HUD & Icons.html  (viewBox 0 0 64 for every icon)
//  PACKAGE:  com.yourgame.ui.components
//  USAGE:    Call draw* helpers inside any Compose DrawScope.
//            All icons scale uniformly from 64-unit viewbox to [size] px.
//  DEPS:     androidx.core:core-ktx (PathParser),
//            Compose foundation + ui-graphics
// ══════════════════════════════════════════════════════════════════════════════

import android.graphics.Matrix
import android.graphics.Paint as NativePaint
import android.graphics.Path as NativePath
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.PathParser
import com.yourgame.game.WeaponType
import com.yourgame.ui.theme.*

// ──────────────────────────────────────────────────────────────────────────────
//  Internal helpers
// ──────────────────────────────────────────────────────────────────────────────

/** Parse [svgData] (viewBox 0 0 64) and scale+translate it so it's centred at ([cx],[cy]) with [size] px. */
private fun nativePath(svgData: String, size: Float, cx: Float, cy: Float): NativePath {
    val p  = PathParser.createPathFromPathData(svgData) ?: NativePath()
    val s  = size / 64f
    val m  = Matrix()
    m.setScale(s, s)
    m.postTranslate(cx - size / 2f, cy - size / 2f)
    p.transform(m)
    return p
}

/** Core draw: fill (optional) + stroke + neon glow shadow on [path]. */
private fun DrawScope.drawNativePath(
    path:       NativePath,
    stroke:     Color,
    fill:       Color        = Color.Transparent,
    strokeW:    Float        = 2.5f,
    glowBlur:   Float        = 8f,
    glowAlpha:  Float        = 0.65f
) {
    drawIntoCanvas { canvas ->
        val nc = canvas.nativeCanvas

        // Fill pass
        if (fill != Color.Transparent) {
            val fp = NativePaint().apply {
                style      = NativePaint.Style.FILL
                color      = fill.toArgb()
                isAntiAlias = true
            }
            nc.drawPath(path, fp)
        }

        // Stroke + glow
        val sp = NativePaint().apply {
            style       = NativePaint.Style.STROKE
            color       = stroke.toArgb()
            this.strokeWidth = strokeW
            strokeCap   = NativePaint.Cap.ROUND
            strokeJoin  = NativePaint.Join.ROUND
            isAntiAlias = true
            setShadowLayer(glowBlur, 0f, 0f, stroke.copy(alpha = glowAlpha).toArgb())
        }
        nc.drawPath(path, sp)
    }
}

// ──────────────────────────────────────────────────────────────────────────────
//  STAT ICONS  (viewBox 0 0 64)
// ──────────────────────────────────────────────────────────────────────────────

/** ❤ Heart / Health  —  #FF3333, fill α=0.10 */
fun DrawScope.drawHealthIcon(size: Float, cx: Float, cy: Float) {
    val scale = size / 64f
    // Main heart body
    drawNativePath(
        path    = nativePath("M32 52 L14 32 Q8 24 14 18 Q22 12 32 22 Q42 12 50 18 Q56 24 50 32 Z", size, cx, cy),
        stroke  = HealthRed,
        fill    = HealthRed.copy(alpha = 0.10f),
        strokeW = 2.5f * scale
    )
    // Inner detail line (0.5 opacity)
    drawNativePath(
        path    = nativePath("M22 24 L28 30 L26 36", size, cx, cy),
        stroke  = HealthRed.copy(alpha = 0.50f),
        strokeW = 1.5f * scale
    )
}

/** ⚡ Bolt / Stamina  —  #33FF99, fill α=0.10 */
fun DrawScope.drawStaminaIcon(size: Float, cx: Float, cy: Float) {
    val scale = size / 64f
    drawNativePath(
        path    = nativePath("M36 8 L18 34 L28 34 L24 56 L46 28 L34 28 L40 8 Z", size, cx, cy),
        stroke  = StaminaGreen,
        fill    = StaminaGreen.copy(alpha = 0.10f),
        strokeW = 2.5f * scale
    )
}

/** ⚔ Sword / Damage  —  #00FFFF, fill α=0.10 */
fun DrawScope.drawDamageIcon(size: Float, cx: Float, cy: Float) {
    val s = size / 64f
    // Blade
    drawNativePath(nativePath("M32 6 L36 10 L36 42 L32 46 L28 42 L28 10 Z", size, cx, cy),
        stroke=NeonCyan, fill=NeonCyan.copy(alpha=0.10f), strokeW=2.5f*s)
    // Crossguard
    drawNativePath(nativePath("M20 42 L44 42", size, cx, cy), stroke=NeonCyan, strokeW=2.5f*s)
    // Grip
    drawNativePath(nativePath("M32 42 L32 56", size, cx, cy), stroke=NeonCyan, strokeW=2.5f*s)
    // Pommel circle
    drawNativePath(nativePath("M32 56 m-2.5 0 a2.5 2.5 0 1 0 5 0 a2.5 2.5 0 1 0 -5 0", size, cx, cy),
        stroke=NeonCyan, strokeW=2.0f*s)
    // Fuller line (0.5 opacity)
    drawNativePath(nativePath("M32 14 L32 36", size, cx, cy), stroke=NeonCyan.copy(alpha=0.50f), strokeW=1.0f*s)
}

/** ⚡ Rapid Slash / Attack Speed  —  #00FFFF */
fun DrawScope.drawAttackSpeedIcon(size: Float, cx: Float, cy: Float) {
    val s = size / 64f
    drawNativePath(nativePath("M18 52 L46 24 L54 16 L50 26 L22 54 Z", size, cx, cy),
        stroke=NeonCyan, fill=NeonCyan.copy(alpha=0.12f), strokeW=2.5f*s)
    // Hilt crossguard
    drawNativePath(nativePath("M14 48 L24 58", size, cx, cy), stroke=NeonCyan, strokeW=2.5f*s)
    // Speed lines
    drawNativePath(nativePath("M10 38 Q20 32 30 32", size, cx, cy), stroke=NeonCyan.copy(alpha=0.75f), strokeW=2.2f*s)
    drawNativePath(nativePath("M8 28 Q18 22 28 22",  size, cx, cy), stroke=NeonCyan.copy(alpha=0.50f), strokeW=2.0f*s)
    drawNativePath(nativePath("M10 18 Q20 14 28 14", size, cx, cy), stroke=NeonCyan.copy(alpha=0.28f), strokeW=1.8f*s)
    // Tip flash dot
    drawIntoCanvas { canvas ->
        val fp = NativePaint().apply { style=NativePaint.Style.FILL; color=NeonCyan.toArgb(); isAntiAlias=true
            setShadowLayer(6f, 0f, 0f, NeonCyan.toArgb()) }
        val px = (cx - size/2f) + 52f*(size/64f); val py = (cy - size/2f) + 18f*(size/64f)
        canvas.nativeCanvas.drawCircle(px, py, 2f*(size/64f), fp)
    }
}

/** 👟 Boot / Move Speed  —  #33FF99, fill α=0.08 */
fun DrawScope.drawMoveSpeedIcon(size: Float, cx: Float, cy: Float) {
    val s = size / 64f
    drawNativePath(nativePath("M14 38 L14 16 L26 16 L26 28 L42 28 L50 38 L50 48 L14 48 Z", size, cx, cy),
        stroke=StaminaGreen, fill=StaminaGreen.copy(alpha=0.08f), strokeW=2.5f*s)
    for (lx in listOf(18f, 30f, 42f)) {
        drawNativePath(nativePath("M$lx 48 L$lx 54", size, cx, cy), stroke=StaminaGreen, strokeW=2.5f*s)
    }
    // Speed hint lines on right
    drawNativePath(nativePath("M56 22 L60 22", size, cx, cy), stroke=StaminaGreen.copy(alpha=0.60f), strokeW=2.0f*s)
    drawNativePath(nativePath("M54 30 L60 30", size, cx, cy), stroke=StaminaGreen.copy(alpha=0.60f), strokeW=2.0f*s)
}

/** 🧲 Magnet / Pickup Range  —  #00FFFF, poles are red(left) + cyan(right) */
fun DrawScope.drawPickupRangeIcon(size: Float, cx: Float, cy: Float) {
    val s = size / 64f
    val ox = cx - size/2f; val oy = cy - size/2f
    // U-shape
    drawNativePath(nativePath("M16 14 L16 36 Q16 50 32 50 Q48 50 48 36 L48 14 L40 14 L40 36 Q40 42 32 42 Q24 42 24 36 L24 14 Z", size, cx, cy),
        stroke=NeonCyan, fill=NeonCyan.copy(alpha=0.06f), strokeW=2.5f*s)
    // Left (red) pole cap rect
    drawIntoCanvas { canvas ->
        val nc = canvas.nativeCanvas
        val rp = NativePaint().apply { isAntiAlias=true }
        val lx = ox+16f*s; val ty = oy+14f*s; val pw = 8f*s; val ph = 8f*s
        rp.color = HealthRed.toArgb(); rp.style=NativePaint.Style.FILL; nc.drawRect(lx,ty,lx+pw,ty+ph,rp)
        rp.color = HealthRed.toArgb(); rp.style=NativePaint.Style.STROKE; rp.strokeWidth=2f*s; nc.drawRect(lx,ty,lx+pw,ty+ph,rp)
        val rx = ox+40f*s
        rp.color = NeonCyan.toArgb(); rp.style=NativePaint.Style.FILL; nc.drawRect(rx,ty,rx+pw,ty+ph,rp)
        rp.color = NeonCyan.toArgb(); rp.style=NativePaint.Style.STROKE; nc.drawRect(rx,ty,rx+pw,ty+ph,rp)
    }
}

/** 🎯 Target / Crit Chance  —  #FFCC00 */
fun DrawScope.drawCritChanceIcon(size: Float, cx: Float, cy: Float) {
    val s = size / 64f
    drawIntoCanvas { canvas ->
        val nc = canvas.nativeCanvas
        val glow = NativePaint().apply {
            style=NativePaint.Style.STROKE; color=XpYellow.toArgb(); isAntiAlias=true
            setShadowLayer(8f*s, 0f, 0f, XpYellow.copy(alpha=0.65f).toArgb())
        }
        glow.strokeWidth=2.5f*s;                nc.drawCircle(cx,cy,20f*s,glow)
        glow.strokeWidth=2.0f*s; glow.alpha=178; nc.drawCircle(cx,cy,12f*s,glow)
        val dp = NativePaint().apply { style=NativePaint.Style.FILL; color=XpYellow.toArgb(); isAntiAlias=true
            setShadowLayer(6f*s, 0f, 0f, XpYellow.copy(alpha=0.65f).toArgb()) }
        nc.drawCircle(cx, cy, 4f*s, dp)
    }
    // Cross-hair ticks
    for ((x1,y1,x2,y2) in listOf(
        floatArrayOf(cx,cy-26f*s,cx,cy-18f*s), floatArrayOf(cx,cy+18f*s,cx,cy+26f*s),
        floatArrayOf(cx-26f*s,cy,cx-18f*s,cy), floatArrayOf(cx+18f*s,cy,cx+26f*s,cy)
    )) {
        drawIntoCanvas { canvas ->
            val lp = NativePaint().apply { style=NativePaint.Style.STROKE; color=XpYellow.toArgb(); strokeWidth=2.5f*s; strokeCap=NativePaint.Cap.ROUND; isAntiAlias=true; setShadowLayer(8f*s,0f,0f,XpYellow.copy(alpha=0.65f).toArgb()) }
            canvas.nativeCanvas.drawLine(x1,y1,x2,y2,lp)
        }
    }
}

/** ⭐ Star / Crit Damage  —  #FFCC00, fill α=0.12 */
fun DrawScope.drawCritDamageIcon(size: Float, cx: Float, cy: Float) {
    val s = size / 64f
    drawNativePath(nativePath("M32 6 L36 26 L56 32 L36 38 L32 58 L28 38 L8 32 L28 26 Z", size, cx, cy),
        stroke=XpYellow, fill=XpYellow.copy(alpha=0.12f), strokeW=2.5f*s)
    drawIntoCanvas { canvas ->
        val dp = NativePaint().apply { style=NativePaint.Style.FILL; color=XpYellow.toArgb(); isAntiAlias=true; setShadowLayer(6f*s,0f,0f,XpYellow.copy(alpha=0.65f).toArgb()) }
        canvas.nativeCanvas.drawCircle(cx, cy, 3f*s, dp)
    }
}

/** 💎 Crystal / XP Bonus  —  #B300FF, fill α=0.15 */
fun DrawScope.drawXpBonusIcon(size: Float, cx: Float, cy: Float) {
    val s = size / 64f
    drawNativePath(nativePath("M32 6 L48 22 L40 56 L24 56 L16 22 Z", size, cx, cy),
        stroke=NeonPurple, fill=NeonPurple.copy(alpha=0.15f), strokeW=2.5f*s)
    drawNativePath(nativePath("M16 22 L48 22", size, cx, cy), stroke=NeonPurple.copy(alpha=0.80f), strokeW=2.0f*s)
    drawNativePath(nativePath("M32 6 L32 56",  size, cx, cy), stroke=NeonPurple.copy(alpha=0.50f), strokeW=1.5f*s)
    drawNativePath(nativePath("M24 22 L32 6",  size, cx, cy), stroke=NeonPurple.copy(alpha=0.50f), strokeW=1.5f*s)
    drawNativePath(nativePath("M40 22 L32 6",  size, cx, cy), stroke=NeonPurple.copy(alpha=0.50f), strokeW=1.5f*s)
}

/** ≫ Triple-chevron / Dodge  —  #00FFFF, layered opacity */
fun DrawScope.drawDodgeIcon(size: Float, cx: Float, cy: Float) {
    val s = size / 64f
    drawNativePath(nativePath("M10 16 L24 32 L10 48", size, cx, cy), stroke=NeonCyan.copy(alpha=0.25f), strokeW=2.5f*s)
    drawNativePath(nativePath("M22 16 L36 32 L22 48", size, cx, cy), stroke=NeonCyan.copy(alpha=0.55f), strokeW=2.8f*s)
    drawNativePath(nativePath("M34 12 L52 32 L34 52", size, cx, cy), stroke=NeonCyan, fill=NeonCyan.copy(alpha=0.10f), strokeW=3.0f*s)
    drawNativePath(nativePath("M4 32 L10 32",         size, cx, cy), stroke=NeonCyan.copy(alpha=0.35f), strokeW=1.6f*s)
}

// ──────────────────────────────────────────────────────────────────────────────
//  WEAPON ICONS  (viewBox 0 0 64, used in 46px HUD slots and 64px upgrade cards)
// ──────────────────────────────────────────────────────────────────────────────

/** Protocol: Hollow (Greatsword) — vertical greatsword, #00FFFF */
fun DrawScope.drawWeaponGreatsword(size: Float, cx: Float, cy: Float, color: Color = NeonCyan) {
    val s = size / 64f
    drawNativePath(nativePath("M32 4 L37 8 L37 44 L32 50 L27 44 L27 8 Z", size, cx, cy),
        stroke=color, fill=color.copy(alpha=0.10f), strokeW=2.5f*s)
    drawNativePath(nativePath("M16 44 L48 44", size, cx, cy), stroke=color, strokeW=3.0f*s)
    drawNativePath(nativePath("M29 44 L29 58 L35 58 L35 44", size, cx, cy),
        stroke=color, fill=color.copy(alpha=0.15f), strokeW=2.5f*s)
    drawNativePath(nativePath("M32 10 L32 40", size, cx, cy), stroke=color.copy(alpha=0.60f), strokeW=1.0f*s)
}

/** Needle.dll — angled syringe/dagger, #00FFFF */
fun DrawScope.drawWeaponNeedle(size: Float, cx: Float, cy: Float, color: Color = NeonCyan) {
    val s = size / 64f
    drawNativePath(nativePath("M10 54 L44 20", size, cx, cy), stroke=color, strokeW=2.5f*s)
    // Rotated rect barrel — approximate as a parallelogram path
    drawNativePath(nativePath("M40 10 L54 10 L58 24 L44 24 Z", size, cx, cy),
        stroke=color, fill=color.copy(alpha=0.15f), strokeW=2.5f*s)
    // Pommel / hilt
    drawNativePath(nativePath("M8 56 L14 50", size, cx, cy), stroke=color, strokeW=3.0f*s)
    // Trail dots
    drawIntoCanvas { canvas ->
        val dp = NativePaint().apply { style=NativePaint.Style.FILL; color=color.toArgb(); isAntiAlias=true; setShadowLayer(4f*s,0f,0f,color.toArgb()) }
        val ox=cx-size/2f; val oy=cy-size/2f
        canvas.nativeCanvas.drawCircle(ox+22f*s, oy+42f*s, 1.5f*s, dp)
        canvas.nativeCanvas.drawCircle(ox+30f*s, oy+34f*s, 1.5f*s, dp)
    }
}

/** Ghost Beam (Laser Cannon) — emitter + ray, #B300FF + #FF00AA core */
fun DrawScope.drawWeaponBeam(size: Float, cx: Float, cy: Float, color: Color = NeonPurple) {
    val s = size / 64f
    // Emitter box
    drawNativePath(nativePath("M6 26 L22 26 L22 38 L6 38 Z", size, cx, cy),
        stroke=color, fill=color.copy(alpha=0.15f), strokeW=2.5f*s)
    // Main ray
    drawNativePath(nativePath("M22 32 L56 32", size, cx, cy), stroke=color, strokeW=3.0f*s)
    // Inner pink core
    drawNativePath(nativePath("M22 32 L52 32", size, cx, cy), stroke=NeonPink.copy(alpha=0.90f), strokeW=1.5f*s)
    // Burst arrowhead
    drawNativePath(nativePath("M52 26 L60 32 L52 38 Z", size, cx, cy),
        stroke=color, fill=color.copy(alpha=0.30f), strokeW=2.0f*s)
    // Vent lines
    drawNativePath(nativePath("M10 22 L10 18", size, cx, cy), stroke=color, strokeW=2.0f*s)
    drawNativePath(nativePath("M18 22 L18 18", size, cx, cy), stroke=color, strokeW=2.0f*s)
}

/** Echo Wall (Force Field) — concentric pulse rings, #00FFFF */
fun DrawScope.drawWeaponEchoWall(size: Float, cx: Float, cy: Float, color: Color = NeonCyan) {
    val s = size / 64f
    drawIntoCanvas { canvas ->
        val nc = canvas.nativeCanvas
        data class Ring(val r: Float, val sw: Float, val alpha: Float, val dashed: Boolean)
        listOf(
            Ring(6f,  2.5f, 1.00f, false),
            Ring(14f, 2.0f, 0.70f, true ),
            Ring(22f, 2.0f, 0.45f, true ),
            Ring(28f, 1.5f, 0.25f, false)
        ).forEach { (r, sw, al, dashed) ->
            val p = NativePaint().apply {
                style=NativePaint.Style.STROKE; this.color=color.copy(alpha=al).toArgb(); strokeWidth=sw*s
                isAntiAlias=true; setShadowLayer(8f*s,0f,0f,color.copy(alpha=al*0.65f).toArgb())
                if (dashed) pathEffect = android.graphics.DashPathEffect(floatArrayOf(3f*s,2f*s), 0f)
            }
            nc.drawCircle(cx, cy, r*s, p)
        }
        // Fill the inner core
        val fp = NativePaint().apply { style=NativePaint.Style.FILL; this.color=color.copy(alpha=0.25f).toArgb(); isAntiAlias=true }
        nc.drawCircle(cx, cy, 6f*s, fp)
    }
}

/** Plague.exe (Virus Strike) — hexagon + virus dots, #FF00AA */
fun DrawScope.drawWeaponPlague(size: Float, cx: Float, cy: Float, color: Color = NeonPink) {
    val s = size / 64f
    drawNativePath(nativePath("M32 6 L52 18 L52 42 L32 54 L12 42 L12 18 Z", size, cx, cy),
        stroke=color, fill=color.copy(alpha=0.10f), strokeW=2.5f*s)
    drawNativePath(nativePath("M32 18 L44 25 L44 37 L32 44 L20 37 L20 25 Z", size, cx, cy),
        stroke=color.copy(alpha=0.60f), strokeW=1.5f*s)
    // Virus dots at hex vertices
    drawIntoCanvas { canvas ->
        val dp = NativePaint().apply { style=NativePaint.Style.FILL; this.color=color.toArgb(); isAntiAlias=true; setShadowLayer(6f*s,0f,0f,color.toArgb()) }
        val ox=cx-size/2f; val oy=cy-size/2f
        for ((vx,vy) in listOf(32f to 14f, 48f to 22f, 48f to 40f, 32f to 48f, 16f to 40f, 16f to 22f)) {
            canvas.nativeCanvas.drawCircle(ox+vx*s, oy+vy*s, 1.8f*s, dp)
        }
    }
}

/** Stack Overflow (Digital Necrosis) — stacked blocks + arrow, #33FF99 */
fun DrawScope.drawWeaponStack(size: Float, cx: Float, cy: Float, color: Color = StaminaGreen) {
    val s = size / 64f
    drawIntoCanvas { canvas ->
        val nc = canvas.nativeCanvas
        val p = NativePaint().apply { isAntiAlias=true; setShadowLayer(8f*s,0f,0f,color.copy(alpha=0.65f).toArgb()) }
        val ox=cx-size/2f; val oy=cy-size/2f
        data class Block(val x:Float,val y:Float,val w:Float,val h:Float,val fillAlpha:Float)
        listOf(Block(14f,42f,36f,10f,0.10f), Block(16f,30f,32f,10f,0.15f), Block(20f,18f,24f,10f,0.20f)).forEach { b ->
            p.style=NativePaint.Style.FILL; p.color=color.copy(alpha=b.fillAlpha).toArgb()
            nc.drawRect(ox+b.x*s, oy+b.y*s, ox+(b.x+b.w)*s, oy+(b.y+b.h)*s, p)
            p.style=NativePaint.Style.STROKE; p.strokeWidth=2.5f*s; p.color=color.toArgb()
            nc.drawRect(ox+b.x*s, oy+b.y*s, ox+(b.x+b.w)*s, oy+(b.y+b.h)*s, p)
        }
        // Dot accents
        p.style=NativePaint.Style.FILL
        nc.drawCircle(ox+20f*s,oy+47f*s,1.5f*s,p); nc.drawCircle(ox+22f*s,oy+35f*s,1.5f*s,p)
    }
    drawNativePath(nativePath("M24 14 L32 6 L40 14", size, cx, cy), stroke=color, strokeW=2.5f*s)
    drawNativePath(nativePath("M32 8 L32 16",         size, cx, cy), stroke=color, strokeW=2.5f*s)
}

/** Blood.hex (Chain Lightning) — node circles + jagged path, #FF00AA */
fun DrawScope.drawWeaponChain(size: Float, cx: Float, cy: Float, color: Color = NeonPink) {
    val s = size / 64f
    // Node circles
    drawIntoCanvas { canvas ->
        val nc = canvas.nativeCanvas
        val sp = NativePaint().apply { style=NativePaint.Style.STROKE; strokeWidth=2.5f*s; this.color=color.toArgb(); isAntiAlias=true; setShadowLayer(8f*s,0f,0f,color.copy(alpha=0.65f).toArgb()) }
        val fp = NativePaint().apply { style=NativePaint.Style.FILL; this.color=color.copy(alpha=0.30f).toArgb(); isAntiAlias=true }
        val ox=cx-size/2f; val oy=cy-size/2f
        for ((nx,ny) in listOf(12f to 20f, 32f to 14f, 50f to 32f, 28f to 48f)) {
            nc.drawCircle(ox+nx*s, oy+ny*s, 3f*s, fp)
            nc.drawCircle(ox+nx*s, oy+ny*s, 3f*s, sp)
        }
    }
    // Jagged lightning
    drawNativePath(nativePath("M14 20 L20 16 L24 22 L30 14", size, cx, cy), stroke=color, strokeW=2.5f*s)
    drawNativePath(nativePath("M35 14 L42 22 L46 18 L50 30", size, cx, cy), stroke=color, strokeW=2.5f*s)
    drawNativePath(nativePath("M48 33 L40 40 L34 36 L30 46", size, cx, cy), stroke=color, strokeW=2.5f*s)
}

/** Phantom Dagger (Throwing) — angled dagger with trail, #00FFFF */
fun DrawScope.drawWeaponDagger(size: Float, cx: Float, cy: Float, color: Color = NeonCyan) {
    val s = size / 64f
    drawNativePath(nativePath("M10 54 L8 56 L18 50 L46 22 L52 12 L42 18 L14 46 L8 56 Z", size, cx, cy),
        stroke=color, fill=color.copy(alpha=0.10f), strokeW=2.5f*s)
    // Trail dots
    drawIntoCanvas { canvas ->
        val nc = canvas.nativeCanvas
        val ox=cx-size/2f; val oy=cy-size/2f
        for ((dx,dy,dr,da) in listOf(floatArrayOf(22f,50f,1.5f,0.70f), floatArrayOf(16f,56f,1.2f,0.50f), floatArrayOf(28f,48f,1.0f,0.40f))) {
            val dp = NativePaint().apply { style=NativePaint.Style.FILL; this.color=color.copy(alpha=da).toArgb(); isAntiAlias=true; setShadowLayer(4f*s,0f,0f,color.copy(alpha=da).toArgb()) }
            nc.drawCircle(ox+dx*s, oy+dy*s, dr*s, dp)
        }
        // Spine line
        val lp = NativePaint().apply { style=NativePaint.Style.STROKE; strokeWidth=1.0f*s; this.color=color.copy(alpha=0.50f).toArgb(); isAntiAlias=true }
        nc.drawLine(ox+48f*s, oy+14f*s, ox+44f*s, oy+18f*s, lp)
    }
}

// ──────────────────────────────────────────────────────────────────────────────
//  DISPATCH  — draw the correct weapon icon by WeaponType
// ──────────────────────────────────────────────────────────────────────────────

/**
 * Draw the icon for [weaponType] centred at ([cx],[cy]) at [size] px.
 * [color] overrides the default neon colour (used e.g. when a weapon has levelled up).
 */
fun DrawScope.drawWeaponIcon(
    weaponType: WeaponType,
    size: Float,
    cx: Float,
    cy: Float,
    color: Color? = null
) {
    when (weaponType) {
        WeaponType.GREATSWORD              -> drawWeaponGreatsword(size, cx, cy, color ?: NeonCyan)
        WeaponType.NEEDLE_DLL              -> drawWeaponNeedle(size, cx, cy, color ?: NeonCyan)
        WeaponType.LASER_CANNON            -> drawWeaponBeam(size, cx, cy, color ?: NeonPurple)
        WeaponType.FORCE_FIELD             -> drawWeaponEchoWall(size, cx, cy, color ?: NeonCyan)
        WeaponType.VIRUS_STRIKE            -> drawWeaponPlague(size, cx, cy, color ?: NeonPink)
        WeaponType.DIGITAL_NECROSIS        -> drawWeaponStack(size, cx, cy, color ?: StaminaGreen)
        WeaponType.BLOOD_HEX               -> drawWeaponChain(size, cx, cy, color ?: NeonPink)
        WeaponType.THROWING_DAGGER_WEAPON  -> drawWeaponDagger(size, cx, cy, color ?: NeonCyan)
    }
}

// Fallback: match by display name (e.g. from WeaponSlotView.displayName)
fun DrawScope.drawWeaponIconByName(displayName: String, size: Float, cx: Float, cy: Float, tint: Color = NeonCyan) {
    val t = WeaponType.values().find { it.displayName == displayName }
    if (t != null) drawWeaponIcon(t, size, cx, cy, tint)
    else drawCircle(tint.copy(alpha = 0.5f), radius = size / 4f, center = Offset(cx, cy))
}

// ──────────────────────────────────────────────────────────────────────────────
//  PICKUP WORLD-SPACE VISUALS
// ──────────────────────────────────────────────────────────────────────────────

/**
 * Draw an XP orb at ([cx],[cy]) with given [radius].
 * [pulse] should be animated externally (0.85 … 1.15 range, 2 Hz).
 *
 * Design: diamond gem body + horizontal facet + halo glow.
 * Source: HUD & Icons.html § XP Orb.
 */
fun DrawScope.drawXpOrbGem(cx: Float, cy: Float, radius: Float, pulse: Float = 1f) {
    val r = radius * pulse
    val scale = r * 2f / 64f   // gem is 40 units tall in 64 viewbox → scale to 2×radius

    // Halo
    drawIntoCanvas { canvas ->
        val hp = NativePaint().apply {
            style=NativePaint.Style.FILL; isAntiAlias=true
            setShadowLayer(r*1.2f, 0f, 0f, XpYellow.copy(alpha=0.55f).toArgb())
            color=XpYellow.copy(alpha=0.0f).toArgb()   // transparent fill, shadow carries the glow
        }
        canvas.nativeCanvas.drawCircle(cx, cy, r*1.4f, hp)
    }

    // Gem body (diamond shape scaled to fit radius)
    // Original viewBox path centred at (32,31): M32 12 L48 26 L44 50 L20 50 L16 26 Z
    val gemSize = r * 2.6f
    drawNativePath(
        path    = nativePath("M32 12 L48 26 L44 50 L20 50 L16 26 Z", gemSize, cx, cy),
        stroke  = XpYellow,
        fill    = XpYellow.copy(alpha = 0.85f),
        strokeW = 1.5f
    )
    // Horizontal facet line (lighter)
    drawNativePath(
        path    = nativePath("M16 26 L48 26", gemSize, cx, cy),
        stroke  = Color.White.copy(alpha = 0.70f),
        strokeW = 1.2f
    )
    // Vertical spine (subtle)
    drawNativePath(
        path    = nativePath("M32 12 L32 50", gemSize, cx, cy),
        stroke  = Color(0xFFFFAA00).copy(alpha = 0.45f),
        strokeW = 0.9f
    )
    // Specular highlight
    drawIntoCanvas { canvas ->
        val sp = NativePaint().apply { style=NativePaint.Style.STROKE; strokeWidth=1.2f; strokeCap=NativePaint.Cap.ROUND; color=Color.White.copy(alpha=0.75f).toArgb(); isAntiAlias=true }
        val ox=cx-gemSize/2f; val oy=cy-gemSize/2f; val sc=gemSize/64f
        canvas.nativeCanvas.drawLine(ox+22f*sc, oy+18f*sc, ox+28f*sc, oy+22f*sc, sp)
    }
}

/**
 * Draw a soul flame at ([cx],[cy]) drifting upward.
 * [driftY] — vertical offset driven by animation (positive = higher up).
 * [sway]   — horizontal sway (-1 … 1).
 *
 * Design: cyan→purple→pink vertical gradient flame + halo.
 * Source: HUD & Icons.html § Soul.
 */
fun DrawScope.drawSoulFlame(cx: Float, cy: Float, radius: Float, driftY: Float = 0f, sway: Float = 0f) {
    val flameCx = cx + sway * 2f
    val flameCy = cy - driftY
    val size    = radius * 3.2f

    // Halo glow
    drawIntoCanvas { canvas ->
        val hp = NativePaint().apply { style=NativePaint.Style.FILL; isAntiAlias=true
            setShadowLayer(size*0.55f, 0f, 0f, NeonPurple.copy(alpha=0.55f).toArgb())
            color=NeonPurple.copy(alpha=0.0f).toArgb() }
        canvas.nativeCanvas.drawCircle(flameCx, flameCy+size*0.1f, size*0.5f, hp)
    }

    // Flame body
    drawNativePath(
        path    = nativePath("M32 8 Q26 18 24 28 Q20 36 22 44 Q24 54 32 56 Q40 54 42 44 Q44 36 40 28 Q38 18 32 8 Z", size, flameCx, flameCy),
        stroke  = NeonPurple,
        fill    = NeonCyan.copy(alpha = 0.45f),   // base layer; gradient overlay below
        strokeW = 2.0f
    )
    // Cyan base overlay
    drawIntoCanvas { canvas ->
        val fp = NativePaint().apply { style=NativePaint.Style.FILL; isAntiAlias=true
            color=NeonCyan.copy(alpha=0.35f).toArgb() }
        val path = nativePath("M32 8 Q26 18 24 28 Q20 36 22 44 Q24 54 32 56 Q40 54 42 44 Q44 36 40 28 Q38 18 32 8 Z", size, flameCx, flameCy)
        canvas.nativeCanvas.drawPath(path, fp)
    }
    // Pink tip glow
    drawIntoCanvas { canvas ->
        val pp = NativePaint().apply { style=NativePaint.Style.FILL; isAntiAlias=true
            color=NeonPink.copy(alpha=0.40f).toArgb()
            setShadowLayer(size*0.2f, 0f, 0f, NeonPink.copy(alpha=0.60f).toArgb()) }
        val tipPath = nativePath("M32 8 Q28 16 28 22 Q32 14 36 22 Q36 16 32 8 Z", size, flameCx, flameCy)
        canvas.nativeCanvas.drawPath(tipPath, pp)
    }
    // Inner white highlight
    drawNativePath(
        path    = nativePath("M30 22 Q26 30 26 40 Q28 46 32 48", size, flameCx, flameCy),
        stroke  = Color.White.copy(alpha = 0.50f),
        strokeW = 1.2f
    )
    // Ember sparks
    drawIntoCanvas { canvas ->
        val nc = canvas.nativeCanvas
        val ox=flameCx-size/2f; val oy=flameCy-size/2f; val sc=size/64f
        for ((ex,ey,er,ea,ec) in listOf(
            floatArrayOf(20f,20f,1.2f,0.80f, NeonPink.toArgb().toFloat()),
            floatArrayOf(44f,14f,1.2f,0.80f, NeonCyan.toArgb().toFloat()),
            floatArrayOf(48f,34f,1.0f,0.60f, NeonPurple.toArgb().toFloat())
        )) {
            val ep = NativePaint().apply { style=NativePaint.Style.FILL; color=ec.toInt(); isAntiAlias=true; alpha=(ea*255f).toInt() }
            nc.drawCircle(ox+ex*sc, oy+ey*sc, er*sc, ep)
        }
    }
}
