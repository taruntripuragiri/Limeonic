#!/usr/bin/env python3
"""
Generate installer icon files (logo.png, logo.ico, logo.icns) from the
Limeonic waveform logo, composited onto the near-black circle background that
matches the app's default launcher icon (#0A0F0D + lime #B5E048).

Usage:
  python3 scripts/gen_icons.py

Inputs:
  logo.svg  — brand master reference (the waveform shape below matches it)

Outputs (written to the same resources directory):
  logo.png  — 512×512 circle + lime waveform  (Linux .deb / .rpm / AppImage)
  logo.ico  — multi-size ICO                    (Windows .msi)
  logo.icns — macOS icon bundle via iconutil    (macOS .dmg, macOS only)
"""

import os
import sys
import platform
import subprocess
import tempfile
from pathlib import Path

REPO_ROOT = Path(__file__).parent.parent
RESOURCES = REPO_ROOT / "desktopApp" / "src" / "desktopMain" / "resources"

ICON_COLOR = (0x0A, 0x0F, 0x0D, 255)
GLYPH_COLOR = (0xB5, 0xE0, 0x48, 255)

ICO_SIZES = [16, 32, 48, 64, 128, 256]

# Waveform master in a 1000-unit viewport: (center x, height).
WAVEFORM = [(280, 240), (390, 350), (500, 500), (610, 350), (720, 240)]
WAVEFORM_BAR_WIDTH = 72
WAVEFORM_CENTER_Y = 500


def make_icon(canvas: int) -> "Image.Image":
    """Near-black circle + lime waveform filling about 62 % of the canvas."""
    from PIL import Image, ImageDraw

    supersample = 4 if canvas <= 256 else 2
    size = canvas * supersample
    bg = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    draw = ImageDraw.Draw(bg)
    draw.ellipse([0, 0, size - 1, size - 1], fill=ICON_COLOR)

    scale = size * 1.24 / 1000.0
    half_w = WAVEFORM_BAR_WIDTH * scale / 2.0
    cx = cy = size / 2.0
    for center_x, height in WAVEFORM:
        x = cx + (center_x - 500) * scale
        h = height * scale
        draw.rounded_rectangle(
            [x - half_w, cy - h / 2.0, x + half_w, cy + h / 2.0],
            radius=half_w,
            fill=GLYPH_COLOR,
        )
    return bg.resize((canvas, canvas), Image.LANCZOS)



def write_linux_png():
    img = make_icon(512)
    out = RESOURCES / "logo.png"
    img.save(str(out), "PNG")
    print(f"  logo.png  -> {out}")


def write_windows_ico():
    base = make_icon(256)
    out = RESOURCES / "logo.ico"
    base.save(
        str(out),
        format="ICO",
        sizes=[(s, s) for s in ICO_SIZES],
    )
    print(f"  logo.ico  -> {out}")


def write_macos_icns():
    """Requires macOS + iconutil (ships with Xcode Command Line Tools)."""
    with tempfile.TemporaryDirectory() as td:
        iconset = Path(td) / "icon.iconset"
        iconset.mkdir()

        # macOS standard iconset requires both 1× and 2× variants
        for base_size in [16, 32, 128, 256, 512]:
            make_icon(base_size).save(
                str(iconset / f"icon_{base_size}x{base_size}.png")
            )
            make_icon(base_size * 2).save(
                str(iconset / f"icon_{base_size}x{base_size}@2x.png")
            )

        out = RESOURCES / "logo.icns"
        result = subprocess.run(
            ["iconutil", "-c", "icns", str(iconset), "-o", str(out)],
            capture_output=True,
        )
        if result.returncode != 0:
            print(
                f"  iconutil failed: {result.stderr.decode().strip()}",
                file=sys.stderr,
            )
            sys.exit(1)
        print(f"  logo.icns -> {out}")



def main():
    try:
        from PIL import Image  # noqa: F401
    except ImportError as error:
        raise SystemExit("Pillow is required; install the pinned icon-generation dependency first") from error

    os_name = platform.system()
    print(f"Generating installer icons (platform={os_name})...")

    write_linux_png()

    if os_name == "Windows":
        write_windows_ico()
        if assets := os.environ.get("MSIX_ASSETS_DIR"):
            directory = Path(assets)
            directory.mkdir(parents=True, exist_ok=True)
            for size in (44, 50, 150):
                make_icon(size).save(directory / f"Logo{size}.png")
    elif os_name == "Darwin":
        write_macos_icns()

    print("Done.")


if __name__ == "__main__":
    main()
