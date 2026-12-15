#!/usr/bin/env python3
"""P1: exact Stitch gate backgrounds -> WebP in drawable-nodpi.

Input : stitch_the_little_pharaoh_v01/gatebg_XX_*/screen.jpeg (PNG bytes)
Output: repo/app/src/main/res/drawable-nodpi/gate_bg_XX.webp (lossy q82)
Resource name (gate_bg_XX) is unchanged by the extension swap.
"""
import sys
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[2]
STITCH = ROOT / "stitch_the_little_pharaoh_v01"
OUT = ROOT / "repo/app/src/main/res/drawable-nodpi"
QUALITY = 82


def main() -> int:
    failures = 0
    for i in range(1, 11):
        folders = sorted(STITCH.glob(f"gatebg_{i:02d}_*"))
        if len(folders) != 1:
            print(f"gate {i}: expected 1 stitch folder, found {folders}")
            failures += 1
            continue
        src = folders[0] / "screen.jpeg"
        dst = OUT / f"gate_bg_{i:02d}.webp"
        with Image.open(src) as im:
            im = im.convert("RGB")
            size = im.size
            im.save(dst, "WEBP", quality=QUALITY, method=6)
        with Image.open(dst) as check:
            assert check.size == size, f"{dst}: size changed {check.size} != {size}"
            assert check.format == "WEBP"
        print(f"gate_bg_{i:02d}.webp  {size[0]}x{size[1]}  {dst.stat().st_size//1024} KiB  <- {src.parent.name}")
    return 1 if failures else 0


if __name__ == "__main__":
    sys.exit(main())
