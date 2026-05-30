# Character Sprite Redesign — Claude Code Handoff

**Date:** 2026-05-30
**Scope:** The 4 playable characters only (Riven Scar, Blood Architect, Phantom Note, Void Walker).
Enemies, bosses, pickups, and HUD are **untouched** by this pass.

> **v1.2 visual-refinement pass (latest).** The sprites were re-rendered with a
> **Hades-style painted look** and **grounded movement** — nothing about the integration
> contract below changed (same filenames, frame sizes, counts, fps). Just re-copy the PNGs.
> - **Painted rendering:** 3× supersampled buffers downscaled with smoothing (soft anti-aliased
>   edges), a north-edge **rim light**, and gradient "blob" volume shading instead of flat fills.
> - **Grounded movement:** two-layer **contact shadow** (soft ambient + crisp core that darkens
>   on foot-down), per-foot contact shadows, foot-plant squash, smooth sine bob, weight-shift tilt.
> - **Stronger silhouettes:** Riven = asymmetric hydraulic right arm + dragging greatsword + skull
>   helm/narrow visor; Blood = tall flowing mantle + single-eye hood + staff/sigil-orb + belt ampoules;
>   Phantom = hunched, long arms, reverse-grip daggers, ribbed breathing mask; Void = massive
>   juggernaut, reactor backpack + exhaust stacks, heavy cannon, anvil helm light-bar, piston leg.
> - **Animation timing: unchanged** (idle 6·12 / walk 8·12 / dodge 6·12 / hit 4·15 / death 8·10).

---

## TL;DR for integration

1. Copy the 20 PNGs from **`handoff/drawable-nodpi/`** into
   `app/src/main/res/drawable-nodpi/` (overwrite the old `*_idle/walk/dodge/hit/death.png`).
2. Replace `app/src/main/java/com/yourgame/ui/components/PlayerSprite.kt`'s
   `rememberCharacterSheets` (+ `CharResIds`/`resIdsFor`) with the version in
   **`handoff/PlayerSprite.kt`**.
3. Delete the now-unused old attack drawables: `*_attack.png` (4 files) — no longer referenced.
4. Set the sprite draw scale to **1.15f** (was 2.5f) — see note in the .kt file.
5. Build. Done.

> The redesign keeps the **exact same filenames and resource IDs** the project already
> uses, so steps 1–2 are a drop-in. The only code change is frame sizes / counts.

---

## What changed and why

The old character sprites were ~44×44 abstract top-down blobs. These are redrawn as
**96×96 higher-detail top-down pixel art** with layered metal/cloth shading and additive
neon glow, so they read clearly against the painted biome backdrops.

Art is still **top-down, drawn facing "up" (north)** — the loader's
`rotate(degrees = rotationDeg, pivot = center)` in `drawCharacterSprite` continues to spin
each sprite to face aim direction. No rotation/anchor logic changes.

### Frame spec (per character)

| Anim  | Old (44px)        | New (96px)        | FPS | Loop  |
|-------|-------------------|-------------------|-----|-------|
| idle  | 4                 | **6**             | 12  | yes   |
| walk  | 8                 | 8                 | 12  | yes   |
| dodge | 4                 | **6**             | 12  | no    |
| hit   | 2                 | **4**             | 15  | no    |
| death | 4                 | **8**             | 10  | no    |
| attack| 6 @ 64px          | **removed**       | —   | —     |

Strip width = frames × 96. (idle 576, walk 768, dodge 576, hit 384, death 768.)

### Why `attack` was dropped

In the shipped `PlayerAnimController` (main `SpriteSheet.kt`), the state selector is:

```
!isAlive      -> DEATH
hitTimer > 0  -> HIT
isDodging     -> DODGE
isMoving      -> WALK
else          -> IDLE
```

`PlayerAnimState.ATTACK` is in the enum but **never selected** — melee/cast visuals come
from the weapon-FX layer in `GameScreen.kt`, not a body pose. So no attack art is needed.
The provided loader maps the `CharacterSheets.attack` slot to the dodge sheet so the data
class stays non-null without you having to touch `SpriteSheet.kt`. If you'd rather remove
the field + the dead `ATTACK` branch entirely, that's safe too (delete the `attack =` line).

---

## Colors (unchanged — match `CharacterType` in Character.kt)

| Character        | primary  | secondary | glow     |
|------------------|----------|-----------|----------|
| Riven Scar       | #CC2222  | #1A1A1A   | #FF4444  |
| Blood Architect  | #AA00FF  | #2D004D   | #CC44FF  |
| Phantom Note     | #0088FF  | #1A1A3A   | #00CCFF  |
| Void Walker      | #00FFAA  | #002A1A   | #44FFCC  |

---

## Where everything lives

```
handoff/
├── CHARACTER_REDESIGN.md      ← this file
├── PlayerSprite.kt            ← drop-in replacement loader
└── drawable-nodpi/            ← 20 PNGs, exact res/drawable-nodpi filenames
    ├── riven_scar_idle.png … _death.png
    ├── blood_architect_*.png
    ├── phantom_note_*.png
    └── void_walker_*.png

sprites/characters/<char>/<anim>.png   ← same art, foldered (for the path-based
                                          SpriteLoader option in INTEGRATION_GUIDE.md)
```

Two integration styles are supported — pick one:
- **drawable / R.drawable** (matches the shipped game): use `handoff/drawable-nodpi/` + `handoff/PlayerSprite.kt`. ← recommended, smallest diff.
- **path-based SpriteLoader** (the newer scheme in `sprites/INTEGRATION_GUIDE.md`): use `sprites/characters/`. Frame counts there already match this redesign.

---

## Regenerating / tweaking the art

All art is procedural. The single source of truth is **`sprite-engine.js`**; the
**`Sprite Studio.html`** tool previews every character/animation, shows them on real
biomes, and re-exports the strips. To re-render the PNGs after an engine tweak, the same
`renderStrip()` calls that produced these files are documented at the bottom of
`sprite-engine.js`. No art is hand-drawn, so edits stay consistent across all frames.
