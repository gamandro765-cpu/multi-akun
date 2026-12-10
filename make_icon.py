#!/usr/bin/env python3
"""Generate launcher icon PNGs: navy rounded square + white 'M'."""
import os
from PIL import Image, ImageDraw, ImageFont

ROOT = os.path.dirname(os.path.abspath(__file__))
SIZES = {
    "mipmap-mdpi": 48,
    "mipmap-hdpi": 72,
    "mipmap-xhdpi": 96,
    "mipmap-xxhdpi": 144,
    "mipmap-xxxhdpi": 192,
}
NAVY = (10, 31, 68, 255)
WHITE = (255, 255, 255, 255)

FONT_PATHS = [
    "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf",
    "/usr/share/fonts/dejavu/DejaVuSans-Bold.ttf",
]


def find_font():
    for p in FONT_PATHS:
        if os.path.exists(p):
            return p
    return None


def main():
    font_path = find_font()
    for d, size in SIZES.items():
        img = Image.new("RGBA", (size, size), (0, 0, 0, 0))
        draw = ImageDraw.Draw(img)
        r = size // 6
        draw.rounded_rectangle([0, 0, size - 1, size - 1], radius=r, fill=NAVY)
        if font_path:
            font = ImageFont.truetype(font_path, int(size * 0.62))
            draw.text((size / 2, size / 2), "M", font=font, fill=WHITE, anchor="mm")
        else:
            # fallback: simple white block
            m = size // 4
            draw.rectangle([m, m, size - m, size - m], outline=WHITE, width=max(2, size // 24))
        out = os.path.join(ROOT, "res", d, "ic_launcher.png")
        img.save(out, "PNG")
        print("wrote", out)


if __name__ == "__main__":
    main()
