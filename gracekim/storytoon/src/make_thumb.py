"""롱폼 썸네일 합성: python3 src/make_thumb.py epN "윗줄(흰색)" "아랫줄(노랑)" """
import sys
from PIL import Image, ImageDraw
sys.path.insert(0, __import__("os").path.dirname(__file__))
import render_long as L
ep, top, bot = sys.argv[1:4]
W, H = 1280, 720
im = L.cover(Image.open(L.ROOT / ep / "assets" / "thumb_base.png").convert("RGB"), W, H).convert("RGBA")
g = Image.new("RGBA", (W, H))
gd = ImageDraw.Draw(g)
for y in range(H):
    a = 0
    if y < 190: a = int(190 * (1 - y / 190))
    if y > H - 230: a = int(215 * (y - (H - 230)) / 230)
    gd.line([(0, y), (W, y)], fill=(0, 0, 0, a))
im.alpha_composite(g)
d = ImageDraw.Draw(im)
for text, color, size, base in [(top, L.WHITE, 72, 120), (bot, L.YELLOW, 118, 665)]:
    s = size
    while L.text_w(text, 900, s) > W - 80: s -= 4
    L.draw_text(d, (W - L.text_w(text, 900, s)) / 2, base, text, 900, s, color, stroke=10)
logo = Image.open(L.ROOT / "assets" / "branding" / "logo.webp").convert("RGBA").resize((128, 128))
m = Image.new("L", (128, 128), 0); ImageDraw.Draw(m).ellipse((0, 0, 127, 127), fill=255)
im.paste(logo, (1130, 150), m)
out = L.OUT / f"{ep}_thumbnail.jpg"
im.convert("RGB").save(out, quality=92)
print(out)
