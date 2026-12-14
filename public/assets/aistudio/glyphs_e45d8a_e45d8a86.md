# The Little Pharaoh (الفرعون الصغير): Glyphs, the Stitch brief for the 21 glyph assets

**Version:** 1.0 · **Date:** 14 December 2026 · **Owner:** Egyphs Entertainment
**What this is:** the direct instructions to paste into Stitch so it redraws the 21 hieroglyphs as one consistent set of game assets. It is not a document about hieroglyphs. The reference for which sign stands for which letter is the glyph map, and it does not change here.

**One thing to know before starting.** Stitch is a UI design tool: it generates screens and hands them back as Figma frames, HTML or a ZIP. It is very good at producing a *consistent specimen sheet* from a written brief and an uploaded reference, which is exactly what this job needs. It is not a single-icon SVG exporter, so the sheet it produces is the style source of truth, and the 21 files are cut out of that sheet (or its exported paths) in a vector tool. Budget an hour for that cut-out step and do not expect Stitch to hand you 21 clean SVGs.

---

## 1. Set up the Stitch project

1. New project, **App** (not website).
2. Model: **Balanced**. Speed mode loses the fine stroke detail, which is the whole job.
3. Upload, before the first prompt:
   - `Design.md` from this folder, as the project's design system. Stitch reads a design markdown file and inherits its palette and type, so the sheet starts on the right ground with the right gold.
   - The glyph map image (خريطة الرموز الهيروغليفية), as a visual reference for the sign shapes.
   - The app icon direction 1 image, so the line weight matches the child's head mark.
4. Then paste the prompt in §2.

---

## 2. The prompt

Paste this as one block. Do not summarise it.

> Design a glyph specimen sheet for a mobile puzzle game set in ancient Egypt. The sheet is a single dark screen, background #05262A, with 21 hieroglyph signs laid out in a 5-column grid, each sign centred in its own square cell of 120 px with a 16 px gap, one sign per cell, 21 cells used and the last 4 left empty. Every sign is drawn in one colour only, #F3982F, as a single-weight line of exactly 2 px at this scale, with square-cut ends and no taper. No sign is filled, no sign has a gradient, no sign has a shadow, no sign has an outline plus a fill, no sign has highlights, eyes drawn as dots or shading of any kind. Treat each sign as if it were cut into stone: the line is even and confident, like a chisel stroke, and the sign sits inside a 20 px live area with 2 px of empty margin on every side of its cell. The 21 signs, in reading order left to right, top to bottom, are: 1 vulture in profile, 2 lower leg with foot, 3 semicircular loaf of bread with the flat side down, 4 shallow cup on a tall stand, 5 twisted lamp wick, 6 the canonical Aa1 sign as published in the Unicode Egyptian Hieroglyphs chart, 7 hand with fingers, 8 horizontal pair of lips, 9 door bolt, 10 folded strip of cloth, 11 rectangular pool of water with ripples, 12 forearm ending in a hand, 13 horned viper, 14 rounded hill slope, 15 basket with a handle, 16 recumbent lion, 17 owl facing the viewer with folded wings, 18 single zigzag water ripple, 19 semicircular reed shelter, 20 standing quail chick, 21 double reed leaf. The signs must be clearly distinguishable from each other at 24 px: no two signs may share a silhouette, and detail that disappears below 24 px must be removed rather than kept. The sheet carries no text, no letters, no numbers, no captions, no frames, no decoration, no background pattern, and no Egyptian-style ornament between the cells. It should look like a plate from a sign list, not a poster.

---

## 3. The 21 signs, one line each

Use this table when you iterate, and as the checklist when you cut the files out. The Arabic shape name is the reference in the glyph map; the English is what you tell Stitch.

| # | Letter | Glyph | Unicode | Gardiner | Shape (Arabic) | Draw this | Avoid |
|---|---|---|---|---|---|---|---|
| 1 | ا | 𓄿 | U+1313F | G1 | نسر | Egyptian vulture in profile, beak and back | Feather texture, a second wing |
| 2 | ب | 𓃀 | U+130C0 | D58 | ساق وقدم | Lower leg with the foot, seen from the side | Toes as separate lines, muscle shading |
| 3 | ت | 𓏏 | U+133CF | X1 | رغيف خبز | Semicircular loaf, flat side down | A full circle, a slice of cake |
| 4 | ج | 𓎼 | U+133BC | W11 | قاعدة جرة | Shallow cup resting on a tall stand | A wine glass with a stem and base flare |
| 5 | ح | 𓎛 | U+1339B | V28 | فتيلة مصباح | Curled wick rising from a shallow bowl | A flame, smoke, a candle |
| 6 | خ | 𓐍 | U+1340D | Aa1 | علامة الخاء | The canonical Aa1 shape exactly as Unicode publishes it | Any invented variant, any extra loop |
| 7 | د | 𓂧 | U+130A7 | D46 | يد | Hand, palm and fingers, seen flat | Five separate fingers, fingernails |
| 8 | ر | 𓂋 | U+1308B | D21 | فم | Pair of lips, horizontal, slightly open | A smile, teeth, a face |
| 9 | ز | 𓊃 | U+13283 | O34 | مزلاج باب | Door bolt: a folded bar with a loop | A padlock, a key |
| 10 | س | 𓋴 | U+132F4 | S29 | قطعة قماش مطوية | Folded cloth strip with one diagonal fold | A flag, a ribbon with a bow |
| 11 | ش | 𓈙 | U+13219 | N37 | بركة ماء | Rectangular pool with ripples inside it | An ocean, a lake with a shore line |
| 12 | ع | 𓂝 | U+1309D | D36 | ذراع | Forearm ending in an open hand | A whole arm with a shoulder |
| 13 | ف | 𓆑 | U+13191 | I9 | حية ذات قرنين | Horned viper, body in an S, two small horns | Scales, a tongue, a cobra hood |
| 14 | ق | 𓈎 | U+1320E | N29 | منحدر | Rounded hill slope, one crest | A mountain range, snow |
| 15 | ك | 𓎡 | U+133A1 | V31 | سلة | Basket with a single handle | A bucket, a pot |
| 16 | ل | 𓃭 | U+130ED | E23 | أسد | Recumbent lion, head turned to the viewer | A standing lion, a mane with strands |
| 17 | م | 𓅓 | U+13153 | G17 | بومة | Owl facing the viewer, wings folded | Round cartoon eyes, ear tufts that read as a cat |
| 18 | ن | 𓈖 | U+13216 | N35 | موجة ماء | One zigzag water line, even peaks | A wave with foam, three stacked lines |
| 19 | ه | 𓉔 | U+13254 | O4 | مأوى من قصب | Semicircular reed shelter with a base line | A hut with a door, a tent with poles |
| 20 | و | 𓅱 | U+13171 | G43 | فرخ سمان | Standing quail chick, small beak, tail up | A duck, a chicken, a chick with a wing line |
| 21 | ي | 𓇌 | U+131CC | M17A | قصب مضاعف | Two reed leaves side by side, both bent the same way | A single leaf, a feather with a quill |

---

## 4. Style rules that do not move

1. **One weight.** Every stroke is the same thickness. If a sign needs a thin and a thick line to be recognisable, simplify the sign, do not vary the weight.
2. **No fill.** A sign is a line drawing. The only exception is an eye or a joint, which may be a solid dot no larger than the stroke width times 2.
3. **Single colour.** Everything ships as `currentColor` so the game can tint a glyph per tile. A two-colour glyph is rejected.
4. **One grid.** 24x24 box, 20x20 live area, 2 px stroke at that scale. Nothing touches the live-area edge.
5. **Silhouette first.** At 24 px the sign must be nameable by someone who has seen the sheet. Detail that dies at 24 px is removed, not shrunk.
6. **Stone, not sticker.** Even, confident, slightly angular line. No rounded cartoon caps, no wobble, no brush texture.
7. **No new signs.** The set is 21 and closed. No determinatives, no extra hieroglyphs, no decorative signs, no cartouche around anything.
8. **No text.** No letters, no numbers, no captions, no Latin or Arabic characters anywhere in the artwork.

---

## 5. Follow-up prompts for the usual failures

Paste one at a time, after looking at the result:

- "Make every stroke exactly the same weight. Right now the lion and the owl are heavier than the water line. Redraw those two with the same 2 px stroke as the rest."
- "The sheet reads as illustrations. Reduce each sign to its simplest recognisable silhouette and remove every internal line that is not needed to tell it apart from the others."
- "Remove all fills, gradients and highlights. Every sign must be line only, one colour, #F3982F."
- "Sign 6 is not the published Aa1 shape. Replace it with the canonical Unicode Aa1 form and do not stylise it."
- "The owl and the quail chick read as the same bird. Change the owl to a frontal pose with folded wings and keep the chick in profile with its tail up."
- "Remove the ornament between the cells. The sheet is a sign list on a plain #05262A field."
- "Show the 21 signs at 24 px in a second row under the large ones, so I can check which signs collapse."

---

## 6. Reject the output if

| Problem | Why it fails |
|---|---|
| Mixed weights | The set stops reading as one alphabet, and the carved look dies |
| Any fill, gradient or inner shadow | Cannot be tinted per tile, and the sunken-relief treatment is done in code |
| Eyes with white highlights, cheeks, eyebrows | Turns a carved sign into a cartoon mascot |
| Two signs with the same silhouette | The letter map becomes a guessing game |
| Detail that vanishes at 24 px | The glyph is unreadable on the smallest tile |
| A sign redrawn "more beautifully" than Unicode publishes it | It stops matching the glyph map and the sources behind it |
| Invented hieroglyphs, determinatives, cartouches, ankhs used as decoration | Adds signs that are not letters, and breaks the 21 |
| Any letter, number or caption baked into the artwork | The asset cannot be reused or localised |
| Papyrus, sand, stone texture, torn edges, gold gradient | The game's ground is flat dark teal, and the relief is code |
| Latin-style caps, brush texture, or a wobbling hand-drawn line | Wrong material. This is a chisel, not a brush |

---

## 7. Output spec

| Item | Value |
|---|---|
| Format | SVG, one file per glyph, plus a single sheet SVG for reference |
| Box | 24x24, `viewBox="0 0 24 24"` |
| Live area | 20x20, 2 px margin on all sides |
| Stroke | 2, `stroke-linecap="square"`, `stroke-linejoin="miter"` |
| Colour | `currentColor` only, `fill="none"` except permitted dots |
| Naming | `glyph-alef.svg`, `glyph-ba.svg`, `glyph-ta.svg`, `glyph-gim.svg`, `glyph-ha.svg`, `glyph-kha.svg`, `glyph-dal.svg`, `glyph-ra.svg`, `glyph-zay.svg`, `glyph-sin.svg`, `glyph-shin.svg`, `glyph-ain.svg`, `glyph-fa.svg`, `glyph-qaf.svg`, `glyph-kaf.svg`, `glyph-lam.svg`, `glyph-mim.svg`, `glyph-nun.svg`, `glyph-haa.svg`, `glyph-waw.svg`, `glyph-ya.svg` |
| Optimisation | No editor metadata, no groups deeper than two levels, no `id` collisions, paths only |
| Delivery | `/assets/glyphs/`, 21 files plus `glyph-sheet.svg` |

Cutting out: export the sheet from Stitch to Figma (Copy to Figma keeps it editable) or to HTML, take each sign into a vector tool, redraw it on the 24x24 grid if the export is rasterised, and check it against §8 before it enters the game.

---

## 8. Check before it ships

1. **The 24 px test.** View all 21 at 24 px on `#05262A`. Every sign must be nameable without the table.
2. **The blind test.** Show the 21 signs at 40 px to someone who has not seen the table, with the 21 shape names, and ask them to match. Fewer than 18 correct means the set is not distinct enough.
3. **The tint test.** Tint the set `#F3E9D2` on red, blue and purple tiles and `#05262A` on green, honey and turquoise. Nothing may disappear.
4. **The weight test.** Overlay the set on the child's head mark. The stroke weight must look like the same hand.
5. **The count test.** 21 files, 21 distinct signs, none repeated, none invented.
6. **The map test.** Each file still matches its row in the glyph map: letter, sign, Unicode, Gardiner number.

---

## 9. The note that travels with the glyphs

These signs are used as letters for a puzzle. Ancient Egyptian writing recorded consonants only, and the Arabic letter assigned to each sign here is a game mapping, not a pronunciation. Anywhere the set is shown to a player, the note in `PSD.md` §10.3 appears with it, in Arabic and English. Never let the model add a claim about how the signs were pronounced, and never let it add signs to fill a gap: the set is 21 because the puzzle needs 21.
