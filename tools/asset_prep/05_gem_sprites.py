#!/usr/bin/env python3
"""P4: extract exact Stitch gem sprites from ref_3dgemhierarchy.

The sheet is a 4x4 tile grid (tile centers at 38/98/157/217 of 256). For one
representative tile per GemColorId we crop the tile, remove the muted stone
background with a saturation matte (gems are vivid, background is slate),
keep the largest component, fill interior holes (white specular facets),
feather edges, trim + square-pad, and export 256x256 transparent PNGs to
drawable-nodpi/gem_sprite_<color>.png. Also writes a contact sheet.
"""
from collections import deque
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw, ImageFilter

ROOT = Path(__file__).resolve().parents[2]
SHEET = ROOT / "stitch_the_little_pharaoh_v01/ref_3dgemhierarchy/screen.jpeg"
OUT = ROOT / "repo/app/src/main/res/drawable-nodpi"
CONTACT = ROOT / "E2E_EVIDENCE/asset_prep/gem_sprites_contact.png"

CENTERS = [38 / 256, 98 / 256, 157 / 256, 217 / 256]
# (row, col) of representative tile per family, from 04_sample_colors grid table.
TILES = {
    "red": (0, 0),
    "green": (0, 1),
    "blue": (0, 2),
    "gold": (0, 3),
    "purple": (1, 0),
    "turquoise": (2, 1),
}
SAT_LO, SAT_HI = 95, 175
# Per-family matte gate: hue range (degrees) + saturation floor (0-255).
# Hue gating excludes the slate-blue background for non-blue families;
# BLUE needs a high saturation floor because the background hue overlaps it.
FAMILY_GATE = {
    "red": ([(330, 360), (0, 20)], 70),
    "green": ([(85, 145)], 70),
    "blue": ([(190, 228)], 120),
    "gold": ([(15, 55)], 80),
    "purple": ([(265, 320)], 70),
    "turquoise": ([(145, 215)], 60),
}


def center_component(mask):
    """Component of mask containing (or nearest to) the crop center."""
    h, w = mask.shape
    cy0, cx0 = h // 2, w // 2
    seed = (cy0, cx0)
    if not mask[seed]:
        found = None
        for rad in range(1, 40):
            for dy in range(-rad, rad + 1):
                for dx in range(-rad, rad + 1):
                    y, x = cy0 + dy, cx0 + dx
                    if 0 <= y < h and 0 <= x < w and mask[y, x]:
                        found = (y, x)
                        break
                if found:
                    break
            if found:
                seed = found
                break
    out = np.zeros_like(mask)
    q = deque([seed])
    out[seed] = True
    while q:
        cy, cx = q.popleft()
        for dy, dx in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            ny, nx = cy + dy, cx + dx
            if 0 <= ny < h and 0 <= nx < w and mask[ny, nx] and not out[ny, nx]:
                out[ny, nx] = True
                q.append((ny, nx))
    return out


def fill_holes(body):
    """body: bool gem mask. Fill holes not connected to the border."""
    h, w = body.shape
    bg = np.zeros((h, w), dtype=bool)
    q = deque()
    for x in range(w):
        for y in (0, h - 1):
            if not body[y, x] and not bg[y, x]:
                bg[y, x] = True
                q.append((y, x))
    for y in range(h):
        for x in (0, w - 1):
            if not body[y, x] and not bg[y, x]:
                bg[y, x] = True
                q.append((y, x))
    while q:
        cy, cx = q.popleft()
        for dy, dx in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            ny, nx = cy + dy, cx + dx
            if 0 <= ny < h and 0 <= nx < w and not body[ny, nx] and not bg[ny, nx]:
                bg[ny, nx] = True
                q.append((ny, nx))
    return body | ~bg


def extract(img, row, col, color):
    w, h = img.size
    cx, cy = int(CENTERS[col] * w), int(CENTERS[row] * h)
    half = int(0.117 * w)  # ~half tile pitch (pitch ~= 0.235 of width)
    crop = img.crop((cx - half, cy - half, cx + half, cy + half)).convert("RGB")
    hsv = np.asarray(crop.convert("HSV")).astype(np.float32)
    hue_deg = hsv[:, :, 0] * 360.0 / 255.0
    sat = hsv[:, :, 1]
    alpha = np.clip((sat - SAT_LO) / (SAT_HI - SAT_LO), 0, 1)
    ranges, sat_min = FAMILY_GATE[color]
    hue_mask = np.zeros_like(sat, dtype=bool)
    for lo, hi in ranges:
        hue_mask |= (hue_deg >= lo) & (hue_deg < hi)
    gate_mask = hue_mask & (sat >= sat_min)
    # morphological closing: bridge thin low-saturation facet seams
    gm = Image.fromarray((gate_mask * 255).astype(np.uint8))
    gm = gm.filter(ImageFilter.MaxFilter(5)).filter(ImageFilter.MinFilter(5))
    body = center_component(np.asarray(gm) > 127)
    # clip annexed saturated background beyond the gem's radius
    yy, xx = np.mgrid[0 : crop.size[1], 0 : crop.size[0]]
    dist = np.sqrt((xx - crop.size[0] / 2) ** 2 + (yy - crop.size[1] / 2) ** 2)
    clip_r = half * 0.92
    leak = float((body & (dist > clip_r * 0.97)).sum() / max(1, body.sum()))
    body &= dist <= clip_r
    body = fill_holes(body)
    coverage = float(body.mean())
    alpha_img = Image.fromarray((alpha * 255).astype(np.uint8), mode="L")
    # restore hole interiors to opaque, then feather edges
    a = np.asarray(alpha_img).astype(np.float32)
    a[~body] = 0.0
    a[body] = np.maximum(a[body], 255.0)
    alpha_img = Image.fromarray(a.astype(np.uint8), mode="L").filter(ImageFilter.GaussianBlur(1.0))
    rgba = crop.convert("RGBA")
    rgba.putalpha(alpha_img)
    # trim to content, square-pad with 4% margin, resize to 256
    bbox = alpha_img.point(lambda v: 255 if v > 10 else 0).getbbox()
    if bbox is None:
        raise RuntimeError(f"empty sprite for tile {(row, col)}")
    trimmed = rgba.crop(bbox)
    side = max(trimmed.size) 
    pad = int(side * 0.04)
    canvas = Image.new("RGBA", (side + 2 * pad, side + 2 * pad), (0, 0, 0, 0))
    canvas.paste(trimmed, (pad + (side - trimmed.size[0]) // 2, pad + (side - trimmed.size[1]) // 2))
    canvas = canvas.resize((256, 256), Image.LANCZOS)
    return canvas, coverage, leak


def main():
    img = Image.open(SHEET)
    sprites = {}
    for color, (r, c) in TILES.items():
        sprite, cov, leak = extract(img, r, c, color)
        dst = OUT / f"gem_sprite_{color}.png"
        sprite.save(dst)
        sprites[color] = sprite
        flag = "" if 0.30 <= cov <= 0.92 else "  <-- CHECK coverage"
        print(f"gem_sprite_{color}.png  coverage={cov:.2f} leak={leak:.2f}{flag}  {dst.stat().st_size // 1024} KiB")

    # contact sheet: checkerboard + dark teal halves
    order = ["red", "green", "blue", "gold", "purple", "turquoise"]
    cell = 256
    sheet = Image.new("RGB", (cell * 3, cell * 4), (6, 48, 46))
    d = ImageDraw.Draw(sheet)
    for i, color in enumerate(order):
        x, y = (i % 3) * cell, (i // 3) * cell
        for yy in range(y, y + cell, 16):
            for xx in range(x, x + cell, 16):
                if ((xx - x) // 16 + (yy - y) // 16) % 2 == 0:
                    d.rectangle([xx, yy, xx + 15, yy + 15], fill=(120, 120, 120))
        sheet.paste(sprites[color], (x, y + cell // 2), sprites[color])
        d.text((x + 8, y + 8), color, fill=(255, 255, 120))
    CONTACT.parent.mkdir(parents=True, exist_ok=True)
    sheet.save(CONTACT)
    print(f"wrote {CONTACT}")


if __name__ == "__main__":
    main()
