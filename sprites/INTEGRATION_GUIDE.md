# Asset Integration Guide for Claude Code

## Overview

All sprites are **horizontal strips** with transparent PNG backgrounds.
Frame count = total width ÷ frame height (each frame is square).
All animations run at **12 FPS** unless noted below.

---

## Sprite Sheet Specs

| Asset | Frames | Frame Size | Strip Width | FPS |
|-------|--------|------------|-------------|-----|
| character_idle | 6 | 96×96 | 576 | 12 |
| character_walk | 8 | 96×96 | 768 | 12 |
| character_dodge | 6 | 96×96 | 576 | 12 |
| character_hit | 4 | 96×96 | 384 | **15** |
| character_death | 8 | 96×96 | 768 | **10** |
| enemy_idle | 4 | 64×64 | 256 | 12 |
| enemy_walk | 6 | 64×64 | 384 | 12 |
| enemy_attack | 6 | 64×64 | 384 | **15** |
| enemy_hit | 4 | 64×64 | 256 | **15** |
| enemy_death | 6 | 64×64 | 384 | **10** |
| boss_idle | 6 | 96×96 | 576 | 12 |
| boss_walk | 8 | 96×96 | 768 | 12 |
| boss_attack | 8 | 96×96 | 768 | **15** |
| boss_hit | 6 | 96×96 | 576 | **15** |
| boss_death | 16 | 96×96 | 1536 | **10** |
| xp_orb | 8 | 24×24 | 192 | 12 |
| soul | 6 | 24×24 | 144 | 12 |

---

## File Locations

```
sprites/
├── characters/
│   ├── riven_scar/       idle walk dodge hit death
│   ├── blood_architect/  idle walk dodge hit death
│   ├── phantom_note/     idle walk dodge hit death
│   └── void_walker/      idle walk dodge hit death
├── enemies/
│   ├── slime/            idle walk attack hit death
│   ├── skeleton/         idle walk attack hit death
│   ├── archer/           idle walk attack hit death
│   ├── mage/             idle walk attack hit death
│   ├── knight/           idle walk attack hit death
│   ├── ghost/            idle walk attack hit death
│   ├── bomber/           idle walk attack hit death
│   ├── add/              idle walk attack hit death
│   ├── shield_bearer/    idle walk attack hit death
│   ├── dark_knight/      idle walk attack hit death  ← boss
│   ├── fire_demon/       idle walk attack hit death  ← boss
│   └── ice_golem/        idle walk attack hit death  ← boss
└── pickups/
    ├── xp_orb.png
    └── soul.png
```

---

## Integration Steps

### 1 — Copy sprites to resources
```
cp -r sprites/ app/src/main/res/raw/sprites/
```
Or for Compose Multiplatform:
```
cp -r sprites/ composeResources/files/sprites/
```

### 2 — SpriteSheet.kt  *(new or update existing)*
```kotlin
data class SpriteSheet(
    val bitmap: ImageBitmap,
    val frameWidth: Int,
    val frameHeight: Int,
    val frameCount: Int,
    val fps: Int = 12,
    val loop: Boolean = true
) {
    fun frameAt(index: Int): IntRect {
        val col = index % frameCount
        return IntRect(col * frameWidth, 0, (col + 1) * frameWidth, frameHeight)
    }
}

object SpriteLoader {
    // Cache so we don't reload the same sheet multiple times
    private val cache = mutableMapOf<String, SpriteSheet>()

    fun load(path: String, frameW: Int, frameH: Int, fps: Int = 12, loop: Boolean = true): SpriteSheet {
        return cache.getOrPut(path) {
            val bmp = /* load PNG from resources by path */ loadBitmap(path)
            val count = bmp.width / frameW
            SpriteSheet(bmp, frameW, frameH, count, fps, loop)
        }
    }
}
```

### 3 — PlayerAnimController.kt  *(new)*
```kotlin
enum class CharacterState { IDLE, WALK, DODGE, HIT, DEATH }

class PlayerAnimController(charName: String) {
    private val sheets = mapOf(
        CharacterState.IDLE  to SpriteLoader.load("sprites/characters/$charName/idle.png",  96, 96, fps=12, loop=true),
        CharacterState.WALK  to SpriteLoader.load("sprites/characters/$charName/walk.png",  96, 96, fps=12, loop=true),
        CharacterState.DODGE to SpriteLoader.load("sprites/characters/$charName/dodge.png", 96, 96, fps=12, loop=false),
        CharacterState.HIT   to SpriteLoader.load("sprites/characters/$charName/hit.png",   96, 96, fps=15, loop=false),
        CharacterState.DEATH to SpriteLoader.load("sprites/characters/$charName/death.png", 96, 96, fps=10, loop=false),
    )

    var state: CharacterState = CharacterState.IDLE
        private set
    private var frameTime = 0f
    var currentFrame = 0
        private set

    fun setState(newState: CharacterState) {
        if (state != newState) { state = newState; currentFrame = 0; frameTime = 0f }
    }

    fun update(deltaMs: Float) {
        val sheet = sheets[state] ?: return
        frameTime += deltaMs
        val frameDuration = 1000f / sheet.fps
        if (frameTime >= frameDuration) {
            frameTime -= frameDuration
            if (sheet.loop) {
                currentFrame = (currentFrame + 1) % sheet.frameCount
            } else {
                currentFrame = minOf(currentFrame + 1, sheet.frameCount - 1)
            }
        }
    }

    fun currentRect(): IntRect = sheets[state]!!.frameAt(currentFrame)
    fun currentBitmap(): ImageBitmap = sheets[state]!!.bitmap
}
```

### 4 — EnemyAnimController.kt  *(new)*
```kotlin
enum class EnemyState { IDLE, WALK, ATTACK, HIT, DEATH }

class EnemyAnimController(
    enemyName: String,
    frameSize: Int = 64   // 64 for normals, 96 for bosses
) {
    private val sheets = mapOf(
        EnemyState.IDLE   to SpriteLoader.load("sprites/enemies/$enemyName/idle.png",   frameSize, frameSize, fps=12,  loop=true),
        EnemyState.WALK   to SpriteLoader.load("sprites/enemies/$enemyName/walk.png",   frameSize, frameSize, fps=12,  loop=true),
        EnemyState.ATTACK to SpriteLoader.load("sprites/enemies/$enemyName/attack.png", frameSize, frameSize, fps=15,  loop=false),
        EnemyState.HIT    to SpriteLoader.load("sprites/enemies/$enemyName/hit.png",    frameSize, frameSize, fps=15,  loop=false),
        EnemyState.DEATH  to SpriteLoader.load("sprites/enemies/$enemyName/death.png",  frameSize, frameSize, fps=10,  loop=false),
    )
    // same update() / currentRect() pattern as PlayerAnimController
}

// Boss frame size = 96
val darkKnight = EnemyAnimController("dark_knight", frameSize = 96)
val fireDemon  = EnemyAnimController("fire_demon",  frameSize = 96)
val iceGolem   = EnemyAnimController("ice_golem",   frameSize = 96)
```

### 5 — Drawing in GameScreen.kt
```kotlin
// Inside DrawScope (Compose Canvas):
fun DrawScope.drawSprite(
    bitmap: ImageBitmap,
    srcRect: IntRect,
    dstCenter: Offset,
    displaySize: Float = 64f
) {
    val half = displaySize / 2f
    drawImage(
        image = bitmap,
        srcOffset = IntOffset(srcRect.left, srcRect.top),
        srcSize = IntSize(srcRect.width, srcRect.height),
        dstOffset = IntOffset((dstCenter.x - half).toInt(), (dstCenter.y - half).toInt()),
        dstSize = IntSize(displaySize.toInt(), displaySize.toInt())
    )
}

// Usage per entity each frame:
val rect   = playerAnim.currentRect()
val bitmap = playerAnim.currentBitmap()
drawSprite(bitmap, rect, playerScreenPos, displaySize = 96f)
```

### 6 — XP Orb / Soul pickups
```kotlin
val xpOrbSheet = SpriteLoader.load("sprites/pickups/xp_orb.png", 24, 24, fps=12, loop=true)
val soulSheet   = SpriteLoader.load("sprites/pickups/soul.png",   24, 24, fps=12, loop=true)

// Render at 32px display size so they're legible:
drawSprite(xpOrbSheet.bitmap, xpOrbSheet.frameAt(xpFrame), orbPos, displaySize = 32f)
```

---

## State Transitions (suggested)

```
IDLE  ──walk──►  WALK
WALK  ──stop──►  IDLE
ANY   ──dodge──► DODGE ──(done)──► IDLE
ANY   ──hit──►   HIT   ──(done)──► IDLE  (unless DEATH)
ANY   ──die──►   DEATH ──(done)──► [remove entity]
IDLE/WALK ──inRange──► ATTACK ──(done)──► IDLE
```

---

## Character Color Reference

| Character | Primary | Secondary | Accent |
|-----------|---------|-----------|--------|
| Riven Scar | `#CC2222` | `#1A1A1A` | `#FF4444` glow |
| Blood Architect | `#AA00FF` | `#2D004D` | `#CC44FF` glow |
| Phantom Note | `#0088FF` | `#1A1A3A` | `#00CCFF` glow |
| Void Walker | `#00FFAA` | `#002A1A` | `#44FFCC` glow |

## Boss Notes

- **Dark Knight** — `frameSize=96`, death=16 frames w/ shockwave ring at frame 10+
- **Fire Demon** — `frameSize=96`, death=16 frames w/ ember burst + expanding ring
- **Ice Golem** — `frameSize=96`, death=16 frames w/ crystal shard scatter + ring
- All boss `hit` sheets have 6 frames (not 4) — update collision flash logic accordingly
