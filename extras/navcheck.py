import sys
from PIL import Image

im = Image.open(sys.argv[1]).convert("RGB")
w, h = im.size
px = im.load()
region_top = h - 420
dark = []
for y in range(region_top, h):
    for x in range(0, w):
        r, g, b = px[x, y]
        if r < 60 and g < 60 and b < 70:
            dark.append((x, y))
if not dark:
    print("no dark pixels in nav area")
    sys.exit()
ys = [p[1] for p in dark]
print("indicator/ink rows", min(ys), max(ys))
pill_rows = [y for y in range(region_top, h) if sum(1 for x in range(0, w, 4) if px[x, y][0] > 235 and px[x, y][1] > 235) > 40]
cols = {}
for x, y in dark:
    cols.setdefault(x // 150, []).append(y)
for k in sorted(cols):
    v = cols[k]
    print("column", k * 150, "to", k * 150 + 149, "dark y range", min(v), max(v), "center", (min(v) + max(v)) // 2, "count", len(v))
for y in range(region_top, h, 6):
    row = "".join("#" if (px[x, y][0] < 60 and px[x, y][1] < 60) else ("." if px[x, y][0] > 240 else " ") for x in range(150, 930, 10))
    if "#" in row:
        print(y, row)
