#!/usr/bin/env python3
"""P0 inventory: hash/dimension diff of exact Stitch originals vs repo assets.

Stitch originals live in stitch_the_little_pharaoh_v01/**/screen.jpeg (PNG bytes
despite the extension). Repo derivatives live in
repo/app/src/main/res/drawable-nodpi/*.jpg|png. Writes inventory.json next to
this script and prints a table. Exit code 1 if any mapped pair is missing.
"""
import hashlib
import json
from pathlib import Path

import numpy as np
from PIL import Image

ROOT = Path(__file__).resolve().parents[2]
STITCH = ROOT / "stitch_the_little_pharaoh_v01"
REPO_RES = ROOT / "repo/app/src/main/res/drawable-nodpi"

# Explicit role mapping: stitch folder -> repo asset filename.
PAIRS = {}
for i in range(1, 11):
    PAIRS[f"gatebg_{i:02d}_"] = f"gate_bg_{i:02d}.jpg"
    PAIRS[f"boardgrid_{i:02d}_"] = f"board_grid_{i:02d}.jpg"
PAIRS["ref_3dgemhierarchy"] = "ref_gems_sheet.jpg"
PAIRS["ref_gamelogo_enchantedgems"] = "pharaoh_emblem.jpg"
PAIRS["egyphs_logo"] = "egyphs_studio_logo.png"


def sha256(path: Path) -> str:
    h = hashlib.sha256()
    h.update(path.read_bytes())
    return h.hexdigest()


def probe(path: Path):
    with Image.open(path) as im:
        return {"format": im.format, "size": list(im.size), "mode": im.mode}


def pixel_diff(a: Path, b: Path):
    """Mean absolute per-channel difference after aligning to common size."""
    with Image.open(a) as ia, Image.open(b) as ib:
        ia = ia.convert("RGB")
        ib = ib.convert("RGB").resize(ia.size)
        diff = np.abs(np.asarray(ia, dtype=np.int16) - np.asarray(ib, dtype=np.int16))
        return float(diff.mean())


def main() -> int:
    stitch_files = sorted({p for p in STITCH.rglob("screen.*") if p.suffix.lower() in {".jpeg", ".jpg", ".png"}})

    rows = []
    missing = 0
    print(f"{'stitch original':52} {'repo asset':24} {'bytes identical':16} {'mean abs diff':>13}")
    print("-" * 110)
    for sf in stitch_files:
        rel = sf.relative_to(STITCH).as_posix()
        repo_name = next((v for k, v in PAIRS.items() if k in rel), None)
        row = {"stitch": rel, "stitch_sha256": sha256(sf), "stitch_bytes": sf.stat().st_size, **probe(sf)}
        if repo_name:
            rf = REPO_RES / repo_name
            row["repo"] = repo_name
            if rf.exists():
                row["repo_sha256"] = sha256(rf)
                row["repo_bytes"] = rf.stat().st_size
                row["repo_probe"] = probe(rf)
                row["bytes_identical"] = row["stitch_sha256"] == row["repo_sha256"]
                row["mean_abs_diff"] = round(pixel_diff(sf, rf), 3)
            else:
                row["repo_missing"] = True
                missing += 1
        rows.append(row)
        print(f"{rel:52} {str(repo_name):24} {str(row.get('bytes_identical', '-')):16} {row.get('mean_abs_diff', '-'):>13}")

    mapped_repo = {r.get("repo") for r in rows if r.get("repo")}
    unmapped_repo = sorted(p.name for p in REPO_RES.iterdir() if p.is_file() and p.name not in mapped_repo)
    out = {"pairs": rows, "unmapped_repo_assets": unmapped_repo, "missing_count": missing}
    out_path = Path(__file__).with_name("inventory.json")
    out_path.write_text(json.dumps(out, indent=2), encoding="utf-8")
    print("-" * 110)
    print(f"unmapped repo assets: {unmapped_repo}")
    print(f"wrote {out_path}  (missing={missing})")
    return 1 if missing else 0


if __name__ == "__main__":
    raise SystemExit(main())
