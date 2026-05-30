package com.yourgame.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.imageResource
import com.yourgame.R
import com.yourgame.game.CharacterSheets
import com.yourgame.game.CharacterType
import com.yourgame.game.SpriteSheet

// ──────────────────────────────────────────────────────────────────────────────
// CHARACTER SPRITE LOADER — updated for the redesigned 96×96 top-down sprites.
//
// WHAT CHANGED vs. the old loader
//   • Frame size:  44×44  →  96×96     (drawScale in drawCharacterSprite can drop
//                                        from 2.5f to ~1.15f to keep on-screen size)
//   • idle :  4 → 6 frames
//   • dodge:  4 → 6 frames
//   • hit  :  2 → 4 frames
//   • death:  4 → 8 frames
//   • walk :  8 frames   (unchanged)
//   • ATTACK sheet REMOVED.  The shipped PlayerAnimController (main) never enters
//     PlayerAnimState.ATTACK — it uses DODGE — so no attack art is needed. If you
//     keep the ATTACK enum branch, point it at the dodge sheet (see note below).
//
// All five new sheets live in res/drawable-nodpi/ as  <char>_<anim>.png  (already
// the project's naming), so the R.drawable references below are unchanged except
// the attack id is gone.
// ──────────────────────────────────────────────────────────────────────────────
private data class CharResIds(
    val idle: Int, val walk: Int, val dodge: Int, val hit: Int, val death: Int
)

private fun resIdsFor(character: CharacterType): CharResIds = when (character) {
    CharacterType.RIVEN_SCAR      -> CharResIds(
        R.drawable.riven_scar_idle,  R.drawable.riven_scar_walk,
        R.drawable.riven_scar_dodge, R.drawable.riven_scar_hit, R.drawable.riven_scar_death
    )
    CharacterType.BLOOD_ARCHITECT -> CharResIds(
        R.drawable.blood_architect_idle,  R.drawable.blood_architect_walk,
        R.drawable.blood_architect_dodge, R.drawable.blood_architect_hit, R.drawable.blood_architect_death
    )
    CharacterType.PHANTOM_NOTE    -> CharResIds(
        R.drawable.phantom_note_idle,  R.drawable.phantom_note_walk,
        R.drawable.phantom_note_dodge, R.drawable.phantom_note_hit, R.drawable.phantom_note_death
    )
    CharacterType.VOID_WALKER     -> CharResIds(
        R.drawable.void_walker_idle,  R.drawable.void_walker_walk,
        R.drawable.void_walker_dodge, R.drawable.void_walker_hit, R.drawable.void_walker_death
    )
}

/**
 * Load + cache the five animation sheets for the given [character].
 *
 *   IDLE   96×96 · 6 frames · 12 FPS · loops
 *   WALK   96×96 · 8 frames · 12 FPS · loops
 *   DODGE  96×96 · 6 frames · 12 FPS · one-shot
 *   HIT    96×96 · 4 frames · 15 FPS · one-shot
 *   DEATH  96×96 · 8 frames · 10 FPS · one-shot, clamps to last frame
 *
 * NOTE on CharacterSheets.attack:
 *   The data class still carries an `attack` field. Since there is no dedicated
 *   attack art (and PlayerAnimController never selects ATTACK), we reuse the
 *   DODGE sheet for that slot so nothing is null. If you remove the ATTACK enum
 *   branch + the `attack` field entirely, delete the `attack =` line below.
 */
@Composable
fun rememberCharacterSheets(character: CharacterType): CharacterSheets {
    val ids = resIdsFor(character)
    val idle  = ImageBitmap.imageResource(ids.idle)
    val walk  = ImageBitmap.imageResource(ids.walk)
    val dodge = ImageBitmap.imageResource(ids.dodge)
    val hit   = ImageBitmap.imageResource(ids.hit)
    val death = ImageBitmap.imageResource(ids.death)
    return remember(idle, walk, dodge, hit, death) {
        val dodgeSheet = SpriteSheet(dodge, frameWidth = 96, frameHeight = 96, frameCount = 6, fps = 12, loop = false)
        CharacterSheets(
            idle   = SpriteSheet(idle,  frameWidth = 96, frameHeight = 96, frameCount = 6, fps = 12, loop = true),
            walk   = SpriteSheet(walk,  frameWidth = 96, frameHeight = 96, frameCount = 8, fps = 12, loop = true),
            attack = dodgeSheet,                       // ← no dedicated attack art; reuse dodge (never shown in main)
            dodge  = dodgeSheet,
            hit    = SpriteSheet(hit,   frameWidth = 96, frameHeight = 96, frameCount = 4, fps = 15, loop = false),
            death  = SpriteSheet(death, frameWidth = 96, frameHeight = 96, frameCount = 8, fps = 10, loop = false)
        )
    }
}

// ──────────────────────────────────────────────────────────────────────────────
// drawCharacterSprite is UNCHANGED except for the recommended default drawScale.
// At 96×96 source, a drawScale of ~1.15f reproduces the old ~110px on-screen size
// (old: 44 × 2.5 = 110). Pass it explicitly or change the default in the existing
// function in PlayerSprite.kt:
//
//     fun DrawScope.drawCharacterSprite(..., drawScale: Float = 1.15f) { ... }
//
// Everything else (rotation, FilterQuality.None, invuln alpha) stays the same.
// ──────────────────────────────────────────────────────────────────────────────
