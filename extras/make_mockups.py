import os
import sys
from PIL import Image, ImageDraw

HERE = os.path.dirname(os.path.abspath(__file__))
FRAME = os.path.join(HERE, "mockup", "galaxy_s25_front.png")
SHOTS = os.path.join(HERE, "mockup", "shots")
OUT = os.path.join(HERE, "..", "app", "src", "main", "res", "drawable-nodpi")

BODY = (264, 241, 767, 1279)
SCREEN = (283 - 264, 261 - 241, 458, 997)
RADIUS = 38
CAMERA = (511.5 - 264, 295.5 - 241, 12.5)
SCALE = 2

PAGES = [("home.png", "mock_home.webp"), ("detail.png", "mock_detail.webp"), ("analytics.png", "mock_analytics.webp")]


def build(shot_path, out_path):
    frame = Image.open(FRAME).convert("RGBA").crop(BODY)
    fw, fh = frame.size
    frame = frame.resize((fw * SCALE, fh * SCALE), Image.LANCZOS)
    sx, sy, sw, sh = [v * SCALE for v in SCREEN]
    r = RADIUS * SCALE
    if shot_path and os.path.exists(shot_path):
        shot = Image.open(shot_path).convert("RGBA").resize((sw, sh), Image.LANCZOS)
    else:
        shot = Image.new("RGBA", (sw, sh), (20, 21, 26, 255))
    mask = Image.new("L", (sw, sh), 0)
    ImageDraw.Draw(mask).rounded_rectangle((0, 0, sw - 1, sh - 1), radius=r, fill=255)
    frame.paste(shot, (sx, sy), mask)
    cx, cy, cr = [v * SCALE for v in CAMERA]
    d = ImageDraw.Draw(frame)
    d.ellipse((cx - cr, cy - cr, cx + cr, cy + cr), fill=(6, 6, 8, 255))
    d.ellipse((cx - cr * 0.45, cy - cr * 0.45, cx + cr * 0.45, cy + cr * 0.45), fill=(18, 20, 30, 255))
    os.makedirs(os.path.dirname(out_path), exist_ok=True)
    frame.save(out_path, "WEBP", quality=90, method=6)
    print("wrote", out_path, frame.size, os.path.getsize(out_path) // 1024, "KB")


if __name__ == "__main__":
    for shot, out in PAGES:
        build(os.path.join(SHOTS, shot), os.path.join(OUT, out))
