import os
import glob
from PIL import Image, ImageDraw

HERE = os.path.dirname(os.path.abspath(__file__))
FRAME = os.path.join(HERE, "mockup", "galaxy_s25_front.png")
SRC = os.path.join(HERE, "screens")
OUT = os.path.join(HERE, "mockup", "framed")

BODY = (264, 241, 767, 1279)
SCREEN = (19, 20, 458, 997)
RADIUS = 38
CAMERA = (247.5, 54.5, 12.5)
SCALE = 2


def frame(shot_path, out_path):
    base = Image.open(FRAME).convert("RGBA").crop(BODY)
    fw, fh = base.size
    base = base.resize((fw * SCALE, fh * SCALE), Image.LANCZOS)
    sx, sy, sw, sh = [v * SCALE for v in SCREEN]
    shot = Image.open(shot_path).convert("RGBA").resize((sw, sh), Image.LANCZOS)
    mask = Image.new("L", (sw, sh), 0)
    ImageDraw.Draw(mask).rounded_rectangle((0, 0, sw - 1, sh - 1), radius=RADIUS * SCALE, fill=255)
    base.paste(shot, (sx, sy), mask)
    cx, cy, cr = [v * SCALE for v in CAMERA]
    d = ImageDraw.Draw(base)
    d.ellipse((cx - cr, cy - cr, cx + cr, cy + cr), fill=(6, 6, 8, 255))
    d.ellipse((cx - cr * 0.45, cy - cr * 0.45, cx + cr * 0.45, cy + cr * 0.45), fill=(18, 20, 30, 255))
    base.save(out_path, "PNG", optimize=True)


if __name__ == "__main__":
    os.makedirs(OUT, exist_ok=True)
    for f in sorted(glob.glob(os.path.join(SRC, "*.png"))):
        name = os.path.basename(f)
        frame(f, os.path.join(OUT, name))
        print("framed", name)
