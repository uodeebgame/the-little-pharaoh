#!/usr/bin/env python3
"""P3: sample solid gem colors from the exact Stitch gem sheet.

The sheet (ref_3dgemhierarchy) is a 4x4 tile grid. We sample each tile's
center window, classify it by hue family, then per family aggregate:
  base       = median of tile-center medians
  facetLight = median of brightest-quintile pixels in family tiles
  facetDark  = median of darkest-quintile pixels in family tiles
Writes gem_colors.json. (Global hue segmentation was rejected: the sheet's
blue-toned background contaminates the BLUE family — see inventory notes.)
"""
import json
from pathlib import Path

import numpy as np
from PIL import Image

ROOT = Path(__file__).resolve().parents[2]
SHEET = ROOT / "stitch_the_little_pharaoh_v01/ref_3dgemhierarchy/screen.jpeg"

# Tile-center fractions from blob bounding boxes (256-scale centers 38/98/157/217).
CENTERS = [38 / 256, 98 / 256, 157 / 256, 217 / 256]
WINDOW = 0.045  # half-window as fraction of image width


def hue_name(h_deg, sat):
    if sat < 70:
        return "EMPTY"
    if h_deg < 15 or h_deg >= 340:
        return "RED"
    if h_deg < 70:
        return "GOLD"
    if h_deg < 155:
        return "GREEN"
    if h_deg < 200:
        return "TURQUOISE"
    if h_deg < 260:
        return "BLUE"
    return "PURPLE"


def hex_of(rgb):
    m = np.median(rgb, axis=0).astype(int)
    return "#{:02X}{:02X}{:02X}".format(*m)


def main():
    img = Image.open(SHEET).convert("RGB")
    w, h = img.size
    rgb = np.asarray(img)
    hsv = np.asarray(img.convert("HSV"))

    families = {}
    print("tile grid (rows x cols), median center color:")
    for r, fy in enumerate(CENTERS):
        row_labels = []
        for c, fx in enumerate(CENTERS):
            cx, cy = int(fx * w), int(fy * h)
            hw = int(WINDOW * w)
            patch_rgb = rgb[cy - hw : cy + hw, cx - hw : cx + hw].reshape(-1, 3)
            patch_hsv = hsv[cy - hw : cy + hw, cx - hw : cx + hw].reshape(-1, 3)
            med_h = float(np.median(patch_hsv[:, 0])) * 360.0 / 255.0
            med_s = float(np.median(patch_hsv[:, 1]))
            fam = hue_name(med_h, med_s)
            row_labels.append(f"{fam[:4]:4s} {hex_of(patch_rgb)}")
            if fam != "EMPTY":
                families.setdefault(fam, {"centers": [], "pixels": []})
                families[fam]["centers"].append(np.median(patch_rgb, axis=0))
                families[fam]["pixels"].append(patch_rgb)
        print(f"  row{r}: " + " | ".join(row_labels))

    out = {}
    print(f"\n{'family':10} {'tiles':>5}  base      facetLight  facetDark")
    for fam in ["RED", "GOLD", "GREEN", "TURQUOISE", "BLUE", "PURPLE"]:
        if fam not in families:
            print(f"{fam:10}     0  MISSING")
            out[fam] = None
            continue
        centers = np.array(families[fam]["centers"])
        pixels = np.concatenate(families[fam]["pixels"])
        lum = pixels.astype(np.float32).mean(axis=1)
        order = np.argsort(lum)
        n = len(order)
        base = "#{:02X}{:02X}{:02X}".format(*np.median(centers, axis=0).astype(int))
        light = hex_of(pixels[order[-(n // 5) :]])
        dark = hex_of(pixels[order[: n // 5]])
        out[fam] = {"base": base, "facetLight": light, "facetDark": dark, "tiles": len(centers)}
        print(f"{fam:10} {len(centers):5d}  {base}  {light}  {dark}")

    (ROOT / "tools/asset_prep/gem_colors.json").write_text(json.dumps(out, indent=2), encoding="utf-8")
    print("wrote tools/asset_prep/gem_colors.json")


if __name__ == "__main__":
    main()
