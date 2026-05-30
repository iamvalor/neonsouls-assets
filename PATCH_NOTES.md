# 📋 Patch Notes — NeonSouls Dev Build

> *These notes cover everything that changed since the last stable checkpoint (25 May build). This is a big one — nearly every system in the game was touched.*

---

## 🎨 Visual Overhaul

### Character Sprites — Full Replacement
All four playable characters now have completely redrawn animated sprite sheets. Every character has six distinct animations: **idle, walk, dodge, hit, and death** (plus an attack-ready frame). Sprites are crisp 96×96 pixel art, rendered at the right display scale so they feel weighty without dominating the screen.

The characters also smoothly **rotate to face the direction you're moving**, so dashing left actually looks like you're dashing left.

When you take damage, your sprite flashes to white briefly — a classic invincibility-frame signal so you always know you got hit.

### Enemy Visuals — Placeholder Still Active (Noted Honestly)
Enemy sprites have artwork designed and the loading system is fully wired up, but the PNG files need to be dropped into the assets folder before they'll appear in game. **Until then, enemies still show as their coloured circle placeholders.** All the status rings (elite gold ring, burning glow, slowed glow, shield segments, boss border pulse) still apply on top of whatever is drawn.

### XP Orbs — Gem Shape
XP pickups no longer look like flat yellow circles. They now render as **glowing pentagonal gems** that pulse in and out. A radial halo fans out around them and a small highlight catches the "light." Much easier to see at a glance across a busy arena.

### Damage Numbers — Colour-Coded by Type
Numbers that float off enemies now tell you exactly what happened at a glance:

- 🟡 **Critical hit** — large gold number, tilted at an angle, with a neon glow halo
- 🔴 **You took damage** — medium red number with a red glow (so you know the number is bad)
- 🟢 **Healing** — small green number, no glow, clean and calm
- ⚪ **Normal hit** — small white number, no fuss

Numbers also do a quick pop-in scale (slightly larger on spawn, settles to normal) and fade out at the end of their life instead of disappearing abruptly.

### Weapon Visual Effects — All 8 Weapons Now Animated
Every weapon now has a real-time visual effect tied to it. These are **purely cosmetic** — they don't change hitboxes or timing:

- **Protocol: Hollow** — a sweeping slash arc that builds up, strikes, then decays. The arc angle and radius match where you actually aimed.
- **Needle.dll** — a tight 30° thrust that ends with a 6-spoke burst tip effect on impact.
- **Ghost Beam** — three layered laser lines (purple halo → cyan core → white inner beam) with shimmering heat particles along the beam and a bright burst at the tip.
- **Echo Wall** — three concentric rings that expand outward from you in staggered waves. Very satisfying on a packed crowd.
- **Plague.exe** — a rotating inner hexagon surrounded by an expanding hex grid that pulses with each proc. Distinctly gross-feeling in the best way.
- **Stack Overflow** — a green injection beam that fires toward the target, followed by a bouncing damage pill that shows your current "STACK ×N" count.
- **Blood.hex** — jagged hot-pink lightning that re-rolls its path on every hit, so no two strikes look alike.
- **Phantom Dagger** — every projectile is now a spinning dagger silhouette with a cyan motion trail that lags slightly behind.

**Blood.hex and Shattered Chain now have separate colours.** Previously they shared the same zigzag rendering and overwrote each other. Blood.hex is now hot pink; the Shattered Chain upgrade proc is blue. If you're running both, you'll see both.

### Biome Backgrounds — Crossfade Transitions
When a wave ends and the biome shifts, the background now **crossfades over ~0.8 seconds** instead of cutting hard. Each biome has multiple background images that cycle through the run. The forest feels like a forest, the void feels like the void.

---

## 🎧 Biome Music System
The game now plays **music that matches the biome you're fighting in**. Each biome has its own playlist of 3–4 tracks. When a new wave starts in a new biome, the music crossfades into a randomly chosen track from that biome's list, starting at a random position in the song so it never feels like it's looping from the top.

Boss waves still play the dedicated boss music track (unchanged). Regular biome music resumes after the boss is cleared.

---

## 🖥️ HUD & UI Improvements

### Health and Stamina Bars
The health bar got a full design overhaul. It now shows:
- A **heart icon** to the left of the HP bar
- A **neon gradient fill** (purple → red) that smoothly animates as HP changes — the colour at any HP level represents exactly where you are on that gradient
- A **pulsing highlight sheen** on the fill
- A brief **red flash** over the bar when you take damage
- A small **bright dot** at the leading edge of the fill, like energy flowing right

The stamina bar uses a matching but thinner design (green → cyan), with a **bolt icon** to identify it.

Both icons were redrawn to be more solid and readable at small sizes.

### Pause Menu — Stats Panel
When you pause, you now see a **live stats readout** below the buttons showing your current run values: damage bonus, attack speed, move speed, crit chance, crit damage, pickup range, HP regen, XP bonus, and dodge chance. Each stat has its own icon. If a stat is at base value (no bonus), it shows a dash so the list doesn't feel noisy.

Your currently equipped weapons are also listed by name at the bottom of this panel.

### Weapon Slot Icons
The weapon slots in the top-left HUD now show a **unique icon per weapon type** instead of text abbreviations. Each weapon has a designed icon (sword shape for Protocol, needle shape for Needle.dll, beam lines for Ghost Beam, etc.) rendered in the weapon's accent colour.

### Upgrade Slot Cards — Animated Border
Weapon upgrade cards in the level-up panel now have a **pulsing black-to-silver border** that cycles every 2 seconds. Makes it clear these are something special compared to regular upgrades.

### Pause Menu — Streamlined
The "Save Game" button has been removed from the pause menu. The game now **auto-saves your run when you quit to the main menu**, so there's no extra step. A "Continue" option on the main menu picks up exactly where you left off.

### App Goes to Background → Auto-Pause
If you switch apps or get a phone call, the game now **automatically pauses and shows the pause screen**. Resuming requires you to press Resume — the game won't snap back to unpaused the instant you return.

### Rarity Percentages Visible in Pause
The pause stats panel shows your current upgrade rarity chances (Common / Uncommon / Rare / etc.) based on your player level + Wisdom level, so you can see what pool you're drawing from.

---

## 📱 Screen & Display

### First-Launch Orientation Setup
On first run, the game now asks you whether you want to play in **landscape or portrait mode** before showing the main menu. Your choice is saved and applied immediately — no digging through settings.

### Fullscreen Immersive Mode (Toggle)
A new **Fullscreen Mode** toggle in Settings hides the system status bar and navigation bar for a true full-screen experience. On Android 10 and above this uses the proper immersive sticky mode; older devices fall back to the legacy flag approach. It's **on by default**.

If you toggle it in Settings, the mode applies immediately without restarting the app.

---

## 🌊 Wave Structure Rework

### Per-Biome Wave Counter
Waves are no longer counted globally. Instead, **each biome has its own 5-wave sequence**. The wave display now shows "WAVE 3 / 5" so you always know how far you are in the current biome.

### Boss Spawning — Every 5th Biome Wave
The boss now spawns on **wave 5 of each biome** rather than every 5th global wave. Boss selection rotates through the three bosses in order across your run.

If a biome somehow drags on past 5 minutes 30 seconds, the game force-triggers the boss wave — no more getting stuck in a biome forever.

### Boss Spawning — Pre-Wave Enemies
Boss waves now **start with a normal enemy wave first**, then the boss appears at a random position inside the arena. Previously the boss could spawn on top of you with no warning. Now you at least have a few seconds to reposition.

### Enemy Spawn Distribution
Regular enemies now only spawn from the **left and right camera edges** with equal distribution, and Y position is spread across the full visible height. Previously enemies could cluster in corners or spawn off-screen in ways that felt arbitrary.

---

## ⚔️ Combat & Balance

### Enemy HP Scaling — Tuned Down for Mid-Game
Enemy HP growth was reduced: from 1.09× per wave to **1.06× per wave**. This mostly affects waves 20–40, where enemies were becoming bullet sponges. High-burst builds can now visibly chunk health bars instead of tickling them.

### Enemy Speed Scaling — Capped Properly
Enemy speed now scales at **+1.5% per wave cumulatively, capped at 2.5×**. This replaces a system that wasn't capping correctly. Fast-forward to wave 50 and enemies are fast but not teleporting.

### Boss Damage Gate — More Reasonable
The minimum damage threshold a single hit needs to "register" on a boss was reduced from 35% of their max HP to **25%**. High-burst builds (crits, Phantom Dagger stacks) will now chunk bosses noticeably instead of the gate swallowing your numbers.

### Boss AI — Center Pull
Bosses now drift back toward the arena centre when they've wandered too far from it. **No more bosses camping a corner** making movement patterns predictable. They'll still chase you, but they stay in the playfield.

### Boss AI — Immediate Response
If you're inside a boss's melee range, the boss now **attacks immediately** instead of waiting out its decision cooldown. Standing inside a boss is now as dangerous as it should be.

### Fire Demon & Ice Golem — Short-Range Fallback
Both bosses now use their special close-range attacks (Flame Dash / Slam) when you're within 90px of them. Previously they'd loop their regular attack pattern even at point-blank range.

### Elite Enemies — Spawn More Often
Elite enemies (the ones with a gold dashed ring) now spawn **every 8th enemy instead of every 10th**. Elites drop more XP and are more dangerous, so runs should feel more interesting sooner.

### XP Wave Bonus — Scales Up
Each wave now grants **+5% more XP** than the wave before it. Long runs reward patience: surviving to wave 30+ means your level-up pace accelerates, not stalls.

### Upgrade Panel Grace Period
The upgrade panel now waits **850ms after the last enemy dies** before opening. Previously it could snap open mid-combo and accidentally take input meant for the attack. Misclicks should be much rarer.

### Post-Upgrade Invincibility Frames
After picking an upgrade, you now have **0.5 seconds of invincibility frames**. Running straight into a new wave after levelling up was silently punishing; this gives you a moment to reorient.

### Weapon Damage Tuning
| Weapon | Old Damage | New Damage |
|---|---|---|
| Phantom Dagger (base) | 24 | **32** |
| Blood.hex | 25 | **19** |
| Stack Overflow | 10 | **12** |
| Stack Overflow explosion | ×8 | **×12** |

Phantom Dagger felt weak as a projectile weapon. Blood.hex was overtuned given its chain-hit nature. Stack Overflow's big explosion wasn't feeling big enough.

---

## 🧠 Meta Progression Overhaul

This system was rebuilt almost entirely. The soul shop is now a real progression system rather than a flat list.

### Upgrade Slots — Now Unlockable
You can now unlock **weapon and upgrade slots** by spending souls, instead of slots being permanently fixed. Slots 4, 5, and 6 have unlock costs of 1K / 2K / 3K souls respectively. A dedicated **Slots tab** in the meta screen shows unlocked and locked slots clearly.

### Reroll System — Choice Crystals
A new meta node, **Choice Crystal**, gives you rerolls during runs. Higher levels give you 1, 2, or 3 starting rerolls, plus a chance to earn an extra reroll whenever you kill a boss (scales with node level, up to 25%).

### Wisdom System — Effective Level Bonus
The **Wisdom meta-node** gives you bonus effective levels for upgrade rarity purposes, without actually levelling your character. Each level of Wisdom shifts your upgrade pool toward rarer items. Useful for runs where you fall behind on levels.

### Core Insight — New Node
**Core Insight** (max 10 levels) gives +1 Wisdom per level for a much lower cost than the main Wisdom node. Acts as a cheaper entry point into the same benefit.

### Deep Code Access — Late-Game Node
Unlocks once you've put 100+ total levels into other nodes. **Deep Code Access** gives +1 Wisdom per level with a very high level cap (250) at a low cost per level. This is the endgame soul sink.

### Rarity Upgrade Pool — Smooth Curve
The old binary rarity gating ("if level > X, add Rare to pool") was replaced with a **25-tier rarity weights table**. Rarity improves smoothly as your effective level rises rather than jumping abruptly. Your current rarity odds are shown in the pause stats panel so nothing is hidden.

### Boss Kill Counter — Now Persistent
Total bosses defeated is now saved between runs and persists correctly. Upgrade rarity was previously using the in-run count, which reset every time — now it uses your **cumulative all-time boss kills** correctly.

### Run Time — Now Saved
Your run's elapsed time is now saved and restored if you quit and continue. The game-over screen shows an accurate run length.

### Overload Shards — Endgame Currency
Surviving past **wave 51** puts you in Survival Mode. Each wave you survive beyond 50 earns you **Overload Shards** (awarded at run end). These are a new prestige-tier currency that opens a new tab in the meta screen.

### Cores Tab — Endgame Upgrades
Once you earn your first Overload Shard, the **Cores tab** unlocks in the meta screen. It contains:
- **Souls Multiplier** — up to 10 levels at increasing shard cost, giving +3% more souls per level at run end
- **Wider Pool I & II** — spend shards to add more choices to your per-wave upgrade draws

### Survival Mode — Wave 51+
Reaching wave 51 triggers a **screen shake announcement** and the HUD shows "SURVIVAL MODE" to mark that you've entered the deep end. The difficulty curve steepens sharply: enemy scaling accelerates past wave 50, so this isn't just a number.

---

## 🧹 Bug Fixes

### Double-Death Crash — Fixed
A nasty crash could occur when two weapons hit an enemy at the same time on the exact frame it died. Both handlers would try to remove the enemy and process its death event simultaneously, causing the game to crash. The enemy death handling is now managed by a single iterator, and all weapon handlers check whether the target is still alive before processing a kill. **This was probably the most common crash in the build.**

### Boss Rotation — Fixed
The boss selection formula was using hardcoded wave numbers (5/10/15/20) that stopped working correctly for extended runs. It now uses your all-time boss kill count modulo 3, so the three bosses always rotate cleanly no matter how many waves you've played.

### Enemy HP Integer Overflow — Fixed
At approximately wave 98, enemy HP numbers would silently overflow the maximum value of a 32-bit integer and wrap to a negative number. Enemies would spawn already dead, or with impossible HP values. All HP and damage calculations now clamp before converting to integers. **This was causing the game to feel broken in very long runs.**

### Flame Trail Memory Leak — Fixed
The Fire Demon's Flame Dash attack stores trail positions to draw the fire path. These positions were **never cleared between attacks**, so each subsequent Flame Dash added to an ever-growing list. Over a long fight the list could grow to thousands of entries, tanking performance. The trail is now cleared each time the boss chooses a new attack.

### Dash No Longer Deals Damage
The Dash used to deal a small amount of damage on contact — a feature that was in the code but broken and never properly balanced. It's been removed. Dashing is now purely a defensive / repositioning tool.

### Dead Upgrade Entries Removed
Several upgrade types existed in the code but had no actual effect: `DASH_DAMAGE`, `hasFireSword`, `hasIceBlade`, and `hasLightningEdge`. These would occasionally appear in the upgrade pool and do absolutely nothing. They've been removed from the draw pool entirely.

### Blood.hex / Shattered Chain Visual Conflict — Fixed
Both effects used the same visual buffer, so triggering Blood.hex while Shattered Chain was active would erase the chain lines and vice versa. They now have separate buffers and render in different colours (pink vs. blue) so you can tell them apart.

---

## ⚙️ Removed / Cleaned Up

- **Fire Orb, Ice Nova, Lightning Strike, Digital Trail abilities** have been removed. These were legacy ability types that no longer had a place in the current weapon system and were causing dead code to pile up around them.
- **Biome HP/damage/speed multipliers** have been removed. Biomes are now purely visual and musical — the haunted forest isn't harder than the forest, the void isn't faster. This made balancing a nightmare and the difference wasn't readable to players anyway.
- The **"Wider upgrade pool" from biome modifiers** is gone; the equivalent is now a proper meta upgrade (Wider Pool I/II in the Cores tab).
- Several **reflection, knockback, and touch-damage upgrade nodes** that did nothing were quietly removed from the upgrade draw pool.

---

*If you find any issues not listed here, they're on the list. Thanks for playing.*
