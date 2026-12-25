"""Draws the mod's icon: a glowing crystal inside a turning ring of light."""
import math, sys
import numpy as np
from PIL import Image, ImageDraw, ImageFilter
S = 1024; c = S / 2
y, x = np.mgrid[0:S, 0:S]; d = np.hypot(x - c, y - c) / c
top, bottom = np.array([44, 30, 92]), np.array([10, 12, 34])
t = (y / S)[..., None]; back = top * (1 - t) + bottom * t
glow = np.exp(-(d * 2.1) ** 2)[..., None]; back = back + glow * np.array([70, 90, 170])
img = Image.fromarray(np.clip(back, 0, 255).astype("uint8")).convert("RGBA")

def light(draw_on, blur):
    layer = Image.new("RGBA", (S, S), (0, 0, 0, 0)); draw_on(ImageDraw.Draw(layer))
    return layer.filter(ImageFilter.GaussianBlur(blur)) if blur else layer

def ring(front):
    def go(g):
        for i in range(720):
            a = math.radians(i / 2); s = math.sin(a)
            if (s > 0) != front: continue
            u = (math.cos(a) + 1) / 2
            col = tuple(int(p * (1 - u) + q * u) for p, q in zip((255, 120, 220), (110, 235, 255)))
            px, py = c + math.cos(a) * 400, c + 40 + s * 120
            tilt = math.radians(-16); dx, dy = px - c, py - c
            px, py = c + dx * math.cos(tilt) - dy * math.sin(tilt), c + dx * math.sin(tilt) + dy * math.cos(tilt)
            w = 9 + 11 * (s + 1) / 2
            g.ellipse([px - w, py - w, px + w, py + w], fill=col + (255,))
    return go

T, B = (c, 150), (c, 874); L, R = (c - 215, 430), (c + 215, 430); M1, M2 = (c - 70, 480), (c + 95, 470)
faces = [([T, L, M1], (190, 240, 255)), ([T, M1, M2], (244, 252, 255)), ([T, M2, R], (160, 200, 255)),
         ([B, L, M1], (120, 150, 250)), ([B, M1, M2], (176, 140, 255)), ([B, M2, R], (232, 120, 226))]
def crystal(g):
    for p, col in faces: g.polygon(p, fill=col + (255,))
for f, blur in ((ring(False), 26), (ring(False), 0), (crystal, 60), (crystal, 24), (crystal, 0), (ring(True), 26), (ring(True), 0)):
    img.alpha_composite(light(f, blur))
g = ImageDraw.Draw(img)
def star(x, y, r):
    g.polygon([(x, y - r), (x + r * .16, y - r * .16), (x + r, y), (x + r * .16, y + r * .16), (x, y + r), (x - r * .16, y + r * .16), (x - r, y), (x - r * .16, y - r * .16)], fill=(255, 255, 255, 255))
star(790, 235, 80); star(232, 720, 52); star(250, 262, 36)
mask = Image.new("L", (S, S), 0); ImageDraw.Draw(mask).rounded_rectangle([0, 0, S - 1, S - 1], 190, fill=255); img.putalpha(mask)
img.resize((256, 256), Image.LANCZOS).save(sys.argv[1], optimize=True)