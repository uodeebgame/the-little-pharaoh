# The Little Pharaoh (الفرعون الصغير): Design

**Version:** 8.0 · **Date:** 14 December 2026 · **Owner:** Egyphs Entertainment
**Companion document:** `PSD.md` 8.0 (the source of truth for rules and numbers) and `Glyphs.md` (the Stitch brief for the 21 glyph assets).
**Scope:** identity, logo, palette, type, layout, glyph and pattern art direction, the Mother Queen character, and the motion design.

---

## 0. What this document is for

`PSD.md` says what the game does. This says what it looks like, how it moves, and where the look comes from. Where a number appears in both, `PSD.md` wins.

The game has one visual ancestor and one cultural ancestor, and both are load-bearing:

- **The Egyphs logo** gives the line: gold monoline drawing on a dark ground, a mark above a wordmark.
- **Pharaonic art** gives the grammar: carved relief, registers, a fixed grid, a wall palette, and objects that mean something (the shen ring, the cartouche, the ished tree, the nemes).

Nothing here is decoration added on top of a puzzle. The carved line is the reason the glyphs are letters, the ring is the reason the name is written twice, and the gold is the reason a correct answer reads as light.

---

## 1. The Egyphs logo, and how the game descends from it

### 1.1 The studio logo, read from the source file

The logo is `egyphs-logo.png` in this folder. It comes from the studio's own repository, `github.com/uodeebgame/agala-qoddam`, at `app/src/main/res/drawable/img_egyphs_studio_logo.png`, byte for byte the same file as `public/assets/aistudio/egyphs-logo-new-trans_0322509f.png` in that repo. It is 500x500 with a transparent field, and it is the splash mark the studio uses in عجلة قدام.

**The mark, sign by sign.** One gold emblem, symmetric about a vertical axis, built from flat angular bands with square-cut ends and no outline:

1. **Left half:** one band folds twice. It starts as a pointed tip at the upper left, runs down and inward, folds back on itself, and closes as a squared open bracket at the lower left. The fold makes an angular S.
2. **Right half:** the mirror of it, with its lower bracket squared off so the two halves interlock instead of repeating.
3. **Centre:** the two halves cross and run down to a single point at the bottom. Just above that crossing sits a squared open loop, the only closed shape in the mark.
4. **One curve:** above the centre-right a single hook curls, like a bird's head and beak, or a wave. Every other edge in the mark is straight.
5. **Silhouette:** a shield that comes to a point at the bottom, about as wide as it is tall. It survives at 32 px because the folds are large.

**The gold.** A diagonal gradient, light at the upper left and deeper at the lower right. Sampled: `#D9BE8C` at the light end, `#B3925E` at mid, `#A88A55` at the dark end. It is a metal, not a flat colour, and it is not the interface gold.

**The wordmark.** EGYPHS in a heavy geometric sans, dark brown `#362517`, square counters, flat terminals, wide letters set tight. ENTERTAINMENT sits beneath in wide letter-spaced caps at about a quarter of the height, in the same dark tone.

**Corrected.** The earlier version of this section recorded a white wordmark and a `#F3982F` mark, sampled from the studio's cover art. That is not this file. The logo is a gold gradient mark over a dark wordmark on transparency, and the values above are read from the file itself.

**What this means for the game.** The wordmark is `#362517` against `teal-900`, which is 1.09:1: on the dark field the wordmark disappears and the mark alone reads as an unexplained symbol. So the studio lockup never sits directly on the app's field. On the splash and the credits it sits on a warm off-white plate (`ink-100`, 12.13:1) with clear space around it, or the studio supplies a reversed lockup for dark grounds. The mark alone runs 4.88:1 to 8.88:1 against teal across its own gradient, so a mark-only credit is safe on dark.

The logo is used exactly as it is. It is never re-coloured, never re-drawn, never given a glow, an outline, a shadow or a rotation, and the game never puts a gradient on gold.

### 1.2 The three rules the logo sets for the game

1. **A mark above a wordmark.** The logo's structure, mark then name, is the structure of the game's own lockup. That is the family resemblance, and it is deliberate.
2. **Flat geometry, one metal.** The mark is flat bands with square-cut ends, no outline and no shading, carrying a single metal. The game's glyphs, its child's head, its seals, its route line and its ring follow that discipline: flat shapes, square terminals, one gold. The logo's gradient belongs to the logo.
3. **The mark carries the meaning.** The logo's mark is a hieroglyph, not a mascot. The game's mark is the child pharaoh's head in a nemes, drawn as a relief line, not as a cartoon face with highlights.

### 1.3 Lockups

| Lockup | Composition | Use |
|---|---|---|
| Game lockup | child's head mark above the wordmark الفرعون الصغير | title screen, store, feature graphic |
| Studio lockup A | Egyphs mark above EGYPHS, ENTERTAINMENT beneath | splash, credits |
| Studio lockup B | Egyphs mark only | lower third of the title screen, at 60 percent |

Studio lockup A is always shown on the `ink-100` plate, because its wordmark is dark. Lockup B, the mark alone, may sit directly on teal.

Clear space around any lockup is at least the height of the letter E in the wordmark. The studio credit never sits inside a button, never sits on gold, and never appears inside the play area.

### 1.4 The game's own mark

A child's face inside a nemes headdress, drawn as a gold monoline relief: nemes lappets falling either side, the uraeus at the brow as a single small cobra, eyes as two solid dots, one shallow smile. No shading, no cheeks, no eyebrows above the line weight of the rest. It has to survive at 48 px, which is why the face is three shapes and the headdress carries the detail.

The three identity directions drawn on 13 December (the child, the ankh on stone, three game pieces) were set aside. That route is closed: the boards are in «أرشيف» for reference only, and the identity and the app icon are being produced in Stitch from the lockup rules in this section. What the icon must hold: the mark above a wordmark, one gold, flat shapes, and a silhouette that still reads at 48 px.

The app icon is 512x512 with the dark teal field as its own background, so there is no frame around the drawing.

---

## 2. Where the Pharaonic art shows up

| Borrowed | From | Where it appears | What it does |
|---|---|---|---|
| Sunken relief | tomb and temple walls | every glyph and every tile edge | the glyph reads as cut into stone, which is why a carved letter is a letter |
| Registers | wall composition, stacked bands | the gate inscription lines and the Book | the sentence is a wall, not a text box |
| The proportional grid | Egyptian draughtsman's grid | the play grid and the glyph box | the board looks like a wall prepared for carving |
| The wall palette | Egyptian painting pigments | the six play colours | red ochre, Egyptian blue, malachite green, orpiment gold, purple-red, frit turquoise |
| The shen ring | the ring the name is wound on | the final screen, the cartouche frame in the Book | the shape that makes the ending legible |
| The ished tree | Iunu, where the king's name and years are written | the map's summit and the ending | the destination is visible before it is reachable |
| The nemes and uraeus | royal headdress | the game mark | the child is a king, not a kid |
| The false door | offering doorway in a tomb chapel | the gate frame on the map | a gate is a doorway, not a node |

**Refused on purpose:** papyrus texture, torn edges, faux aging, sandstone noise, gold gradients, invented hieroglyphs used as decoration, sphinx and tourist iconography, "Egyptian" display faces, and any Latin letter inside the Arabic play area. The wall is dark teal, not sand, because the game is played at night on a phone and because the studio's ground is dark.

---

## 3. Colour

### 3.1 Interface palette

| Token | Hex | Use |
|---|---|---|
| `teal-900` | `#05262A` | app background |
| `teal-850` | `#072F33` | sheet and dialog background |
| `teal-800` | `#0A3A3E` | cards, HUD chips, grid cells |
| `teal-700` | `#105054` | raised surfaces, pressed state |
| `teal-600` | `#176B70` | outlines, dividers, veiled cell edge |
| `gold-700` | `#C2761F` | gold pressed state |
| `gold-500` | `#F3982F` | the one accent: primary button, stars, the earned word, the route line |
| `gold-400` | `#F7B45C` | gold highlight, the second strand of the ring |
| `gold-200` | `#FBE0B4` | gold tint for large areas on dark |
| `ink-100` | `#F3E9D2` | primary text |
| `ink-300` | `#CBB894` | secondary text |
| `ink-500` | `#9A8B72` | disabled text, captions |
| `success` | `#3E9B6B` | correct feedback |
| `error` | `#C4453C` | wrong feedback fills, critical timer ring |
| `error-text` | `#EF7C72` | error text and critical timer text only |

Semantic tokens only in code: `surface-app`, `surface-card`, `surface-raised`, `text-primary`, `text-secondary`, `text-disabled`, `accent-primary`, `outline`, `state-correct`, `state-wrong`, `lamp-on`, `lamp-off`, `route-line`, `route-broken`. A brand hex never appears inside a gameplay component.

### 3.2 The six play colours

Play colours are never used for a button, a border or a label. Each one carries a pattern, and the pattern is always on: it is not a setting, because a colour-blind player has to be able to play.

| Token | Hex | Pattern | Name in the Book | Glyph ink on it | Contrast |
|---|---|---|---|---|---|
| `piece-red` | `#C0392B` | four dots in a 2x2 | أحمر | `ink-100` | 4.51:1 |
| `piece-blue` | `#1F6FB2` | 45 degree stripes, 3 dp | أزرق | `ink-100` | 4.38:1 |
| `piece-green` | `#2E8B57` | horizontal stripes, 3 dp | أخضر | `teal-900` | 3.76:1 |
| `piece-gold` | `#D9A21B` | crosshatch, 3 dp | عسلي | `teal-900` | 6.93:1 |
| `piece-purple` | `#7B4FA0` | concentric rings | بنفسجي | `ink-100` | 5.02:1 |
| `piece-turquoise` | `#2AA6A0` | vertical stripes, 3 dp | فيروزي | `teal-900` | 5.36:1 |

**Glyph ink is decided per tile, not globally.** `ink-100` on the honey tile is 1.90:1 and on turquoise 2.46:1; `teal-900` on red is 2.93:1 and on purple 2.63:1. Those four pairs are rejected and are blocked by a test in code.

**One-hex rule.** `piece-gold` is `#D9A21B`, not the brand gold `#F3982F`. A play colour that shares a hex with the accent will one day reach a button, and then the player cannot tell the interface from the board.

---

## 4. Type

| Role | Family | Weight | Size / line |
|---|---|---|---|
| Display | Noto Kufi Arabic | 700 | 32 / 44 |
| Screen title | Noto Kufi Arabic | 600 | 24 / 36 |
| Section title | Noto Kufi Arabic | 600 | 20 / 32 |
| Body | IBM Plex Sans Arabic | 400 | 16 / 28 |
| Body strong | IBM Plex Sans Arabic | 600 | 16 / 28 |
| Caption | IBM Plex Sans Arabic | 400 | 13 / 22 |
| HUD number | IBM Plex Sans Arabic | 700 | 22 / 28, tabular figures |
| Glyph letter | Noto Kufi Arabic | 500 | 11 / 16 |

Arabic needs more line height than Latin, so the leading above is deliberately loose. Nothing Arabic is set below 13 sp. The wordmark is Noto Kufi Arabic 700 with the two words separated by a hair space, drawn as outlines for the store.

---

## 5. Layout and touch

- 4 dp scale: 2, 4, 8, 12, 16, 20, 24, 32, 40, 48, 64. Screen margin 16, cell gap 8, tile gap 8.
- Radii: `sm` 8 (chips), `md` 12 (cards, cells), `lg` 20 (sheets), `full` 999 (circles, the ring).
- `cell = floor((availableWidth - 2*16 - (columns - 1)*8) / columns)`. At 320 dp a 5-column grid gives 51 dp, above the 44 dp minimum. On a tablet the board stops at 480 dp and centres.
- The tray is a fixed row block, never a horizontal scroll: tile 48 dp, gap 8, `columns = floor((contentWidth + 8) / 56)`. Every tile of the level is on screen at once. A memory game cannot ask the player to scroll to find a piece.
- Connector tiles are 72x48 with an 8 dp gap, in one row of four under the active slot. They are wider than play tiles because they hold a word, and «بعدها» is the longest.
- Pulling a tile does not require the finger to stay inside the target cell, and the tile is drawn 24 dp above the touch point so the finger never covers the glyph being compared.
- **RTL mirrors:** back arrow and chevrons, sheet drag direction, tray scroll direction, text alignment and padding, timer drain direction. **RTL does not mirror:** numerals and scores, the logo and glyphs, stars and tile patterns, the route line (the road climbs from bottom to top).

---

## 6. Screens, visually

`PSD.md` §6 holds the contract and the acceptance criteria. This is what each one looks like.

| Screen | Look |
|---|---|
| S-01 Splash | Full teal field, Egyphs lockup A centred on an `ink-100` plate, one gold hairline under it. Nothing else moves |
| S-02 Title | Game lockup at the top third, one gold primary button, three quiet secondary links, studio credit at 60 percent in the lower third |
| S-03 Story | One shot per screen, the text on a teal-850 panel with a gold hairline at its top edge, like a caption carved under a relief |
| S-04 Route map | Ten false-door frames climbing a single gold line, names under each, the ished tree drawn in thin 1.5 dp lines at the summit |
| S-05 Level intro | The empty grid centred like a prepared wall, one button, the gate inscription line above it with the level's word marked |
| S-06 Study | Circles with their patterns, a circular countdown draining from the start point, a top bar with level, gate and potential stars |
| S-07 Place | Grid above, tray below, both on the same teal-800 field, the dragged tile the only thing with a shadow |
| S-08 Letter map | 21 cells in three columns, glyph above letter, glyphs of this level ringed in gold, the waiting tiles along the bottom |
| S-09 Word order | The inscription line as a register at the top, letter tiles as carved chips, word slots as sunken rectangles |
| S-10 Gate words | Sentence line as a wall register, word tiles under it, open slot outlined in dashed gold |
| S-11 Connector tray | Four plain tiles in one row, no colour and no numbers, three lamps on the right of the sentence |
| S-12 Gate open | The sentence reads itself in gold, the door opens, the seal appears in a gold frame with the gate emblem around it |
| S-13 Book | Three tabs, words as a register per gate, ten seal slots in gate order, the route text on a stone panel |
| S-14 Name door | Ten numbered sunken slots in two rows, ten loose seals below, nothing else on the screen |
| S-15 Ring | Ished tree in the background at 1.5 dp, the open shen ring as two strands in `gold-500` and `gold-400`, five slots, five lights |
| S-16 Fail | The cause in one line, the retry button in gold, the rewarded ad button in outline and visibly disabled until available |
| S-17 Settings | Plain list rows, the glyph note in a bordered panel, credits in the caption size |
| O-01 Queen | Her figure at the edge of the board, one line in a small teal-850 card, two buttons, the cost as a caption |

---

## 7. Glyph art direction

The full brief is `Glyphs.md`. The design rules that matter here:

- **One weight.** Every glyph is drawn with a single 2 dp stroke in a 24x24 box with a 20x20 live area. No glyph is filled, none is outlined, none mixes the two.
- **Sunken, not printed.** Each glyph is cut into the tile: a 1 dp darker line along its top edge and none along the bottom, which is what a chisel leaves. In code this is one inset shadow, not a filter.
- **Single colour.** Glyphs ship as `currentColor` so the tile decides the ink (see §3.2). A glyph with two colours cannot be tinted.
- **Sizes.** 28 dp on a play tile, 32 dp in a letter-map cell, 36 dp on a seal, 40 dp in a ring slot, 24 dp on the route inscription.
- **Recognition beats accuracy.** These are game letters. A vulture, an owl and a quail chick must be three clearly different silhouettes at 24 px, which matters more than Egyptological precision. Where the two conflict, the silhouette wins, and the note in `PSD.md` §10.3 covers the honesty.
- **The letter never appears under the glyph during play.** Only the letter map shows the pair.

---

## 8. Patterns, seals, route and ring

**Patterns.** Drawn in `ink-100` at 55 percent, inset 4 dp from the tile edge, never over the glyph and never touching the border. They are the second channel that makes the game playable without colour.

**Seal.** One glyph in a gold frame with an inner dark edge so it holds on teal. 56 dp in the name door, 40 dp in the Book. Never a number. The gate emblem is carved around the frame, so the seal's origin is read, not labelled.

**Route line.** A 3 dp gold line starting at the bottom at gate one and climbing to the tree. A correct segment is continuous with a small nib at each gate. A broken segment is the same line in `error-text`, ending in a small break mark, stopping at the gate that failed. The tree is drawn in 1.5 dp lines so the gold line stays the subject.

**Shen ring.** Two interwoven strands, the second one a step lighter (`gold-400`). Open, the strands separate at the top. Closed, they meet at a single point and the ring seals. The cartouche in the Book is the same shape, which is the quiet joke: every Egyptian king's name is already in a ring.

---

## 9. The Mother Queen

The pharaoh's mother. She is the only character in the game besides her son, and the only voice that speaks to the player.

**Who she is.** A queen, drawn as a translucent gold relief rather than a cartoon: half-length, shoulders and head, the vulture headdress, one hand raised. She is not a ghost and not a fairy; she is the wall remembering her.

**Palette.** Line work in `gold-400` on transparency, fill at 12 percent `gold-200`, a 1.5 dp inner edge. She never carries a second colour, so she cannot be mistaken for a play piece.

**Three poses.** *Appear*: shoulders turned, head slightly down toward the board. *Point*: one hand raised toward the cell, the seal or the slot she is talking about. *Leave*: half turned away, already fading.

**Size and placement.** 720x1080 source, drawn at 180 dp tall, anchored to the edge of the board nearest the thing she is pointing at. She never covers the grid centre, never covers the primary action, and never covers the timer.

**The hint chip.** A 24 dp version of her head, used as the affordance that tells the player help exists. The chip is visible from the first level, so nobody has to fail to discover her.

**Her copy.** Egyptian Arabic, short, warm, never scolding, never praising. She states one fact and leaves. Full lines in `PSD.md` §14.

**Her motion.** Fade in 240 ms with a few gold motes drifting up; leave 180 ms with no motes. Reduced motion: cross-fade only, no motes, no drift.

---

## 10. Motion design

### 10.1 Principles

1. **Stone does not bounce.** Nothing overshoots with a spring. Movement is a thing arriving where it belongs, or a light passing over a surface.
2. **Gold means earned.** Gold motion is reserved for correct answers, seals, the route line and the ring. A wrong answer never produces gold.
3. **Every motion states a fact.** A tile that locks is a letter that exists. A lamp that dims is a mistake that cost something. If a motion can be removed without losing the fact, it is decoration and it is cut.
4. **One thing moves at a time.** The board never animates two competing events; a new event queues behind the current one, except for input feedback, which is immediate.
5. **The road is the spine.** Between levels the camera pulls back to the road, so the player never loses the sense of climbing toward the tree. This is the single most important motion in the game.

### 10.2 Tokens

`fast` 120 ms · `base` 180 ms · `veil` 240 ms · `screen` 300 ms · `reveal` 320 ms · `route` 600 ms · `cinematic` 1200 ms.
Easing: `standard` cubic-bezier(0.2, 0, 0, 1), `enter` (0.05, 0.7, 0.1, 1), `exit` (0.3, 0, 0.8, 0.15), `draw` (0.4, 0, 0.2, 1).
The event list with durations is `PSD.md` §12.2. The choreography is below.

### 10.3 Inside a level

**The memory window.** Circles drop in one at a time, 150 ms apart, each falling 8 dp and fading up in 180 ms. They fall *into* the cells, so the grid reads as a wall being stamped. The countdown ring drains from the point where the first circle landed, which quietly ties the timer to the first thing the player saw.

**The veil.** At zero the grid is covered by a teal curtain in 240 ms, top to bottom, with a single gold hairline at its leading edge. The circles are gone behind it. This is the moment the memory test begins, so it gets a real beat rather than a fade.

**Placing.** A tile lifts 24 dp and gains the only shadow in the game. The target cell pulses a 2 dp gold inner border. On a correct drop the tile settles, scales to 1.06 and back in 180 ms, and the glyph blooms from `gold-200` to its ink colour, as if the chisel just cut it. On a wrong drop the tile shakes 240 ms, takes a 2 dp red border, and returns on a 180 ms arc. Nothing is revealed, because nothing was learned.

**Letters.** A correct letter stamps into the row with a 180 ms gold flash. A wrong letter flashes the correct row entry for 800 ms, long enough to read, short enough to feel like a correction rather than a gift.

**Word.** The letters slide into their slots with a 40 ms stagger, then the word reveals at Display size in 320 ms and flies to the Book. The word is the unit of progress in this game, so it gets the largest single reveal inside a level.

### 10.4 From one gate to the next

This is the transition the game lives on, and it is one continuous move rather than a cut:

| Beat | Time | What happens |
|---|---|---|
| 1 | 0 to 300 ms | The gate sentence finishes reading itself; the camera pulls back from the board to the road |
| 2 | 300 to 900 ms | The route segment for this gate draws from the previous gate, 3 dp gold, with a nib at the leading end |
| 3 | 620 to 940 ms | The seal lifts off the gate and flies into the Book along a curve |
| 4 | 900 to 1140 ms | The next gate's false door lights from its base upward, in gold, once |
| 5 | 1140 to 1440 ms | The camera pushes into the next gate and the empty grid fades in, cells staggering 8 ms |

The whole move is 1.44 s and becomes tappable after 600 ms, so a player replaying a gate is never held. What it buys: after fifty levels the player has watched the road grow fifty times, and the ished tree at the top has been getting closer the entire game.

A broken route uses the same choreography with one difference: at beat 2 the segment draws a short distance and dies, flickering once, then settles to a red hairline. The player sees exactly how far they got.

### 10.5 The opening, which has to draw the player in

Three shots, one per screen, each readable in four seconds, skippable from the first:

1. **The crown.** Gold dust drifts over a crown on a dark field; the dust resolves into the child's head mark, which is also the game's logo. Motion: slow upward drift, 4 s, `cinematic`.
2. **The spell.** The shen ring turns slowly; the name wound on it unwinds as two strands, and the strands break into ten seals that scatter down a road that is not yet drawn. Motion: the ring rotates 20 degrees over 4 s while the strands separate; the seals fall on ten staggered arcs.
3. **The road.** The child walks away from the camera up a road of ten doorways toward a tree drawn in thin lines. Motion: a slow push in, the doors lighting one by one as he passes.

Shot 2 is the whole game in four seconds: the name is unwound, the seals are scattered, and the road is where they are. If the player skips the story, the map's own motion repeats it more slowly, so nothing is lost.

### 10.6 The ending

The five lights are already on. The two strands travel toward each other over 600 ms with `ease.draw`, meet at a single point, and the ring closes with a 320 ms reveal. Then the name writes itself into the ring glyph by glyph, 120 ms each, and the child grows back into the pharaoh in one 1200 ms cross-dissolve while the tree's thin lines brighten once. No particles, no lens flare, no camera shake. The restraint is the payoff: the game has been carving for fifty levels, and the last thing it does is finish the carving.

### 10.7 Reduced motion

| Motion | Replacement |
|---|---|
| Shake | one 120 ms opacity flash |
| Camera pull and push | 150 ms cross-fade |
| Route draw | 150 ms opacity fade, nib removed |
| Strand meet | 150 ms cross-fade |
| Queen motes and drift | 150 ms cross-fade |
| Story and ending shots | stills with 150 ms cross-fade |
| Circle drop | 120 ms fade in place |

Nothing informational is removed. A player who turns motion down still sees the lamp go out, the route break and the seal appear; they see it in a different rhythm.

---

## 11. Accessibility

- Contrast: `ink-100` on `teal-900` is 13.21:1, `ink-300` on `teal-900` 8.22:1, `ink-500` on `teal-900` 4.79:1, `teal-900` on `gold-500` 7.09:1, `error-text` on `teal-900` 5.92:1, `success` on `teal-900` 4.64:1. Every rejected pair is listed in §3.2 and blocked in code.
- Colour is never the only channel: every play colour has a pattern, and every state has text or an icon as well as a colour.
- Touch targets: 48 dp minimum, 56 dp for the primary button, 51 to 121 dp for cells, 72x48 for connector tiles, 56x56 for seals.
- Nothing is closer than 16 dp to the pause control, and nothing sits over the grid.
- Text never below 13 sp, Arabic leading loose, numbers tabular.
- The glyph note is present in both languages and is never collapsed behind a link in v1.

---

## 12. Do and don't

**Do:** one primary button per screen · dark teal field always · gold only for what is earned · tabular numerals · a pattern on every play colour · glyphs from the glyph set, tinted per tile · the road behind every transition.

**Don't:** gold on a secondary button · a play colour in the interface · a letter under a glyph during play · a number on a seal · a scroll inside the tray · anything on top of the grid · any shadow except the dragged tile · any Latin letter inside the Arabic play area · any papyrus, sand or faux-aging texture · any gradient on gold.

---

## 13. References

1. `PSD.md` 8.0, same folder, rules P-01 to P-50 and the motion contract.
2. `Glyphs.md`, the Stitch brief for the 21 glyph assets.
3. The Egyphs logo, observed values recorded 13 December 2026 (see §1.1).
4. The Egyphs logo file: `egyphs-logo.png` in this folder, from github.com/uodeebgame/agala-qoddam, app/src/main/res/drawable/img_egyphs_studio_logo.png.
5. Identity and icon directions, 13 December 2026, three directions with 512 px icons and identity boards, now in «أرشيف».
6. Shen ring and its two strands, globalegyptianmuseum.org glossary id 348.
7. The ished tree at Iunu, codexdivinum.com, and JAAuth 2020, doi 10.21608/jaauth.2020.35733.1043.
8. WCAG 2.2, w3.org/TR/WCAG22.
9. Noto Kufi Arabic and IBM Plex Sans Arabic, SIL Open Font License.
