#!/usr/bin/env python3
"""P2: detect board socket geometry from exact Stitch board art.

For each gate board (1024x1024 WebP shipped by P1), fit the divider-line grid
(cols+1 vertical / rows+1 horizontal lines) to the gradient profile via a
folded-profile search + local refinement. Emits:
  - tools/asset_prep/board_geometry.json
  - repo/.../data/BoardGeometry.kt (generated; do not edit by hand)
  - E2E_EVIDENCE/asset_prep/board_overlay_XX.png (cell=socket rects drawn)
Socket rect = inner SOCKET_IN_CELL fraction of each fitted cell.
Low-confidence fits (<1.6x profile mean) fall back to a uniform grid and are
flagged in the JSON + Kotlin comment for manual correction (decision D4).
"""
import json
import re
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[2]
RES = ROOT / "repo/app/src/main/res/drawable-nodpi"
PACK = ROOT / "repo/app/src/main/java/com/egyphs/littlepharaoh/data/ArabicContentPack.kt"
KT_OUT = ROOT / "repo/app/src/main/java/com/egyphs/littlepharaoh/data/BoardGeometry.kt"
OVERLAY_DIR = ROOT / "E2E_EVIDENCE/asset_prep"
SOCKET_IN_CELL = 0.80
CONFIDENCE_MIN = 1.6
# Manual corrections (decision D4): gateId -> dict to merge over the fitted
# geometry, e.g. {9: {"left": 0.13, "top": 0.13, "cellW": 0.147, "cellH": 0.147}}.
# Applied after fitting; flagged in JSON/Kotlin output.
OVERRIDES = {}
# Gates whose socket interiors are textured in the art (rendered gems), so the
# center-flatness objective is meaningless there — refinement chases flat
# background instead. Keep the divider-line fit for these.
SKIP_REFINE_GATES = {9}


def gate_dims():
    txt = PACK.read_text(encoding="utf-8")
    dims = {}
    for m in re.finditer(r"GateSpec\(\s*id = (\d+),.*?cols = (\d+),\s*rows = (\d+)", txt, re.S):
        dims[int(m.group(1))] = (int(m.group(2)), int(m.group(3)))
    return dims


def smooth(p, win=5):
    return np.convolve(p, np.ones(win) / win, mode="same")


def line_score(profile, offset, pitch, lines):
    n = len(profile)
    total = 0.0
    for k in range(lines):
        x = offset + k * pitch
        if x < 0 or x >= n:
            return -1.0
        total += profile[int(round(x))]
    return total / lines


def fit_axis(profile, n_cells):
    """Return (offset_px, pitch_px, confidence) for n_cells+1 divider lines.

    Pitch is constrained so the grid occupies 60-96% of the board (excludes
    half-pitch socket-edge aliases); offset keeps >=3% margins on both sides.
    """
    profile = smooth(profile.astype(np.float64))
    n = len(profile)
    lines = n_cells + 1
    min_off = int(n * 0.03)
    pitch_lo = int(n * 0.60 / n_cells)
    pitch_hi = int(n * 0.96 / n_cells)
    best = (-1.0, 0, 0)
    for pitch in range(pitch_lo, pitch_hi + 1, 2):
        max_off = n - 1 - (lines - 1) * pitch
        if max_off < min_off:
            continue
        folded = np.zeros(pitch)
        np.add.at(folded, np.arange(n) % pitch, profile)
        cand = min_off + int(np.argmax(folded[min_off : max_off + 1]))
        for off in range(max(min_off, cand - 3), min(max_off, cand + 3) + 1):
            s = line_score(profile, off, pitch, lines)
            if s > best[0]:
                best = (s, off, pitch)
    # local refinement at 1px resolution
    _, boff, bpitch = best
    for pitch in range(max(pitch_lo, bpitch - 4), min(pitch_hi, bpitch + 4) + 1):
        max_off = n - 1 - (lines - 1) * pitch
        if max_off < min_off:
            continue
        lo = max(min_off, min(boff, max_off) - 6)
        hi = min(max_off, boff + 6)
        for off in range(lo, hi + 1):
            s = line_score(profile, off, pitch, lines)
            if s > best[0]:
                best = (s, off, pitch)
    score, off, pitch = best
    confidence = float(score / profile.mean()) if profile.mean() > 0 else 0.0
    return off, pitch, confidence


def center_diagnostic(gray, ox, px, oy, py, cols, rows):
    """CV of cell-center intensities (low = true sockets) + center-vs-corner contrast."""
    h, w = gray.shape
    centers, corners = [], []
    for r in range(rows):
        for c in range(cols):
            cx, cy = int(ox + (c + 0.5) * px), int(oy + (r + 0.5) * py)
            x0, x1 = max(0, cx - 4), min(w, cx + 5)
            y0, y1 = max(0, cy - 4), min(h, cy + 5)
            centers.append(float(gray[y0:y1, x0:x1].mean()))
            corners.append(float(gray[oy + r * py, ox + c * px]))
    centers = np.array(centers)
    cv = float(centers.std() / centers.mean()) if centers.mean() else 9.9
    contrast = float(np.mean(corners) - centers.mean())
    return round(cv, 3), round(contrast, 1)


def refine_fit(gray, col_profile, row_profile, cols, rows, ox, px, oy, py):
    """Local search minimizing center gradient (flat socket interiors) while
    keeping divider-line score >= 82% of the initial fit. Coordinate descent
    per axis, center-preserving pitch scales + fractional shifts."""
    colp = smooth(col_profile.astype(np.float64))
    rowp = smooth(row_profile.astype(np.float64))
    gy, gx = np.gradient(gray)
    grad = np.sqrt(gx * gx + gy * gy)
    sat = np.pad(np.cumsum(np.cumsum(grad, axis=0), axis=1), ((1, 0), (1, 0)))
    gh, gw = grad.shape

    def patch(cx, cy, r=3):
        x0, x1 = max(0, cx - r), min(gw, cx + r + 1)
        y0, y1 = max(0, cy - r), min(gh, cy + r + 1)
        return (sat[y1, x1] - sat[y0, x1] - sat[y1, x0] + sat[y0, x0]) / max(1, (x1 - x0) * (y1 - y0))

    def evaluate(ox_, px_, oy_, py_):
        centers = [
            (int(ox_ + (c + 0.5) * px_), int(oy_ + (r + 0.5) * py_))
            for r in range(rows)
            for c in range(cols)
        ]
        if any(not (4 <= cx < gw - 4 and 4 <= cy < gh - 4) for cx, cy in centers):
            return 1e9, -1.0
        vals = [patch(cx, cy) for cx, cy in centers]
        cg = float(np.mean(vals))
        ls = 0.5 * (
            line_score(colp, ox_, px_, cols + 1) / colp.mean()
            + line_score(rowp, oy_, py_, rows + 1) / rowp.mean()
        )
        return cg, ls

    base_cg, base_ls = evaluate(ox, px, oy, py)
    best = (base_cg, float(ox), float(px), float(oy), float(py))
    center_x, center_y = ox + cols * px / 2, oy + rows * py / 2
    for _ in range(2):
        _, box, bpx, boy, bpy = best
        for scale in (0.94, 0.97, 1.0, 1.03, 1.06):
            npx = bpx * scale
            nox0 = center_x - cols * npx / 2
            for shift in (-0.4, -0.2, -0.1, 0.0, 0.1, 0.2, 0.4):
                cg, ls = evaluate(nox0 + shift * npx, npx, boy, bpy)
                if ls >= 0.82 * base_ls and cg < best[0]:
                    best = (cg, nox0 + shift * npx, npx, boy, bpy)
        _, box, bpx, boy, bpy = best
        for scale in (0.94, 0.97, 1.0, 1.03, 1.06):
            npy = bpy * scale
            noy0 = center_y - rows * npy / 2
            for shift in (-0.4, -0.2, -0.1, 0.0, 0.1, 0.2, 0.4):
                cg, ls = evaluate(box, bpx, noy0 + shift * npy, npy)
                if ls >= 0.82 * base_ls and cg < best[0]:
                    best = (cg, box, bpx, noy0 + shift * npy, npy)
    # Wide second stage when still stuck (wrong pitch basin): broader scales/shifts,
    # relaxed line-score floor (70% of base) since center flatness dominates.
    if best[0] > 10:
        for _ in range(2):
            _, box, bpx, boy, bpy = best
            for scale in [0.80, 0.85, 0.90, 0.95, 1.0, 1.05, 1.10, 1.15, 1.20, 1.25]:
                npx = bpx * scale
                nox0 = center_x - cols * npx / 2
                for shift in (-0.5, -0.375, -0.25, -0.125, 0.0, 0.125, 0.25, 0.375, 0.5):
                    cg, ls = evaluate(nox0 + shift * npx, npx, boy, bpy)
                    if ls >= 0.70 * base_ls and cg < best[0]:
                        best = (cg, nox0 + shift * npx, npx, boy, bpy)
            _, box, bpx, boy, bpy = best
            for scale in [0.80, 0.85, 0.90, 0.95, 1.0, 1.05, 1.10, 1.15, 1.20, 1.25]:
                npy = bpy * scale
                noy0 = center_y - rows * npy / 2
                for shift in (-0.5, -0.375, -0.25, -0.125, 0.0, 0.125, 0.25, 0.375, 0.5):
                    cg, ls = evaluate(box, bpx, noy0 + shift * npy, npy)
                    if ls >= 0.70 * base_ls and cg < best[0]:
                        best = (cg, box, bpx, noy0 + shift * npy, npy)
    return best[1], best[2], best[3], best[4], base_cg, best[0]


def main():
    OVERLAY_DIR.mkdir(parents=True, exist_ok=True)
    dims = gate_dims()
    results = {}
    kt_rows = []
    for gid in range(1, 11):
        cols, rows = dims[gid]
        path = RES / f"board_grid_{gid:02d}.webp"
        img = Image.open(path).convert("RGB")
        gray = np.asarray(img.convert("L"), dtype=np.float32)
        h, w = gray.shape
        col_profile = np.abs(np.diff(gray, axis=1)).mean(axis=0)
        row_profile = np.abs(np.diff(gray, axis=0)).mean(axis=1)
        ox, px, cx = fit_axis(col_profile, cols)
        oy, py, cy = fit_axis(row_profile, rows)
        fallback = min(cx, cy) < CONFIDENCE_MIN
        cg_before = cg_after = None
        if fallback:
            inset = 0.16
            ox, px = int(inset * w), int((1 - 2 * inset) * w / cols)
            oy, py = int(inset * h), int((1 - 2 * inset) * h / rows)
        elif gid in SKIP_REFINE_GATES:
            pass  # divider fit trusted as-is (see SKIP_REFINE_GATES note)
        else:
            ox, px, oy, py, cg_before, cg_after = refine_fit(
                gray, col_profile, row_profile, cols, rows, ox, px, oy, py
            )
            ox, px, oy, py = int(round(ox)), int(round(px)), int(round(oy)), int(round(py))
        geom = {
            "gateId": gid, "cols": cols, "rows": rows,
            "imageWidth": w, "imageHeight": h,
            "aspect": round(w / h, 5),
            "left": round(ox / w, 5), "top": round(oy / h, 5),
            "cellW": round(px / w, 5), "cellH": round(py / h, 5),
            "socketInCell": SOCKET_IN_CELL,
            "confidenceX": round(cx, 3), "confidenceY": round(cy, 3),
            "fallbackUniform": fallback,
        }
        results[gid] = geom
        kt_rows.append(
            f"        {gid} to BoardGeometry(gateId = {gid}, cols = {cols}, rows = {rows}, "
            f"left = {geom['left']}f, top = {geom['top']}f, cellW = {geom['cellW']}f, "
            f"cellH = {geom['cellH']}f, socketInCell = {SOCKET_IN_CELL}f, aspect = {geom['aspect']}f),"
            + (f" // LOW CONFIDENCE confX={geom['confidenceX']} confY={geom['confidenceY']} — uniform fallback" if fallback else "")
        )
        # overlay render for human verification
        ov = img.copy()
        d = ImageDraw.Draw(ov)
        for r in range(rows):
            for c in range(cols):
                x0, y0 = ox + c * px, oy + r * py
                x1, y1 = x0 + px, y0 + py
                d.rectangle([x0, y0, x1, y1], outline=(0, 200, 255), width=3)
                m = (1 - SOCKET_IN_CELL) / 2
                d.rectangle([x0 + m * px, y0 + m * py, x1 - m * px, y1 - m * py], outline=(120, 255, 120), width=3)
        ov.save(OVERLAY_DIR / f"board_overlay_{gid:02d}.png")
        if gid in OVERRIDES:
            ov = OVERRIDES[gid]
            geom.update(ov)
            geom["manualOverride"] = True
            ox, oy = int(geom["left"] * w), int(geom["top"] * h)
            px, py = int(geom["cellW"] * w), int(geom["cellH"] * h)
            # kt_rows already emitted above without override; regenerate row text:
            kt_rows[-1] = (
                f"        {gid} to BoardGeometry(gateId = {gid}, cols = {cols}, rows = {rows}, "
                f"left = {geom['left']}f, top = {geom['top']}f, cellW = {geom['cellW']}f, "
                f"cellH = {geom['cellH']}f, socketInCell = {SOCKET_IN_CELL}f, aspect = {geom['aspect']}f), // MANUAL OVERRIDE"
            )
        cv, contrast = center_diagnostic(gray, ox, px, oy, py, cols, rows)
        geom["centerCV"] = cv
        geom["centerContrast"] = contrast
        gy_, gx_ = np.gradient(gray)
        grad = np.sqrt(gx_ * gx_ + gy_ * gy_)
        cvals = []
        for r in range(rows):
            for c in range(cols):
                ccx, ccy = int(ox + (c + 0.5) * px), int(oy + (r + 0.5) * py)
                if 4 <= ccx < w - 4 and 4 <= ccy < h - 4:
                    cvals.append(float(grad[ccy - 3:ccy + 4, ccx - 3:ccx + 4].mean()))
        geom["centerGrad"] = round(float(np.mean(cvals)), 1) if cvals else -1
        if cg_before is not None:
            geom["centerGradBeforeRefine"] = round(float(cg_before), 1)
            geom["centerGradAfterRefine"] = round(float(cg_after), 1)
        geom["lowTrust"] = bool(geom["centerGrad"] > 10 or fallback)
        refine_txt = f" refineCG={cg_before:.1f}->{cg_after:.1f}" if cg_before is not None else ""
        print(f"gate {gid:2d} {cols}x{rows} left={geom['left']:.3f} top={geom['top']:.3f} "
              f"cellW={geom['cellW']:.3f} cellH={geom['cellH']:.3f} conf=({cx:.2f},{cy:.2f}) "
              f"centerCV={cv} contrast={contrast} fallback={fallback}{refine_txt}")

    (ROOT / "tools/asset_prep/board_geometry.json").write_text(json.dumps(results, indent=2), encoding="utf-8")
    kt = f'''package com.egyphs.littlepharaoh.data

/**
 * GENERATED by tools/asset_prep/03_board_geometry.py from exact Stitch board art.
 * Do not edit by hand — rerun the script (with any correction table) instead.
 *
 * Fractions are relative to the square board image. Socket center for cell
 * (row, col) = (left + (col + 0.5) * cellW, top + (row + 0.5) * cellH);
 * socket size = cell * socketInCell.
 */
data class BoardGeometry(
    val gateId: Int,
    val cols: Int,
    val rows: Int,
    val left: Float,
    val top: Float,
    val cellW: Float,
    val cellH: Float,
    val socketInCell: Float,
    val aspect: Float
)

object BoardGeometries {{
    private val byGate: Map<Int, BoardGeometry> = mapOf(
{chr(10).join(kt_rows)}
    )

    fun forGate(gateId: Int, cols: Int, rows: Int): BoardGeometry =
        byGate[gateId] ?: uniform(gateId, cols, rows)

    private fun uniform(gateId: Int, cols: Int, rows: Int): BoardGeometry {{
        val inset = 0.16f
        return BoardGeometry(
            gateId = gateId, cols = cols, rows = rows,
            left = inset, top = inset,
            cellW = (1f - 2 * inset) / cols, cellH = (1f - 2 * inset) / rows,
            socketInCell = 0.80f,
            aspect = cols.toFloat() / rows
        )
    }}
}}
'''
    KT_OUT.write_text(kt, encoding="utf-8")
    print(f"wrote {KT_OUT}")


if __name__ == "__main__":
    main()
