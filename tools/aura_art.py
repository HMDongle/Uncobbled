"""Paints the artwork of the Exalted effects in grey; the game colours it. One sheet for light, one for solid things.
4 x 6 pictures. The last two rows are one long picture each (basalt with glowing cracks, the moon) that wrap around."""
import numpy as np
from PIL import Image
from pathlib import Path
from scipy.ndimage import gaussian_filter
N = 256
OUT = Path(__file__).resolve().parent.parent / "src/main/resources/assets/uncobbled/textures"
y, x = (np.mgrid[0:N, 0:N] + .5) / N * 2 - 1
r = np.hypot(x, y); a = np.arctan2(y, x); one = np.ones((N, N)); v = (1 - y) / 2      # v: 0 at the bottom, 1 at the top
clip = lambda q: np.clip(q, 0, 1)
step = lambda q: (lambda c: c * c * (3 - 2 * c))(clip(q))
fade = step((1 - np.maximum(abs(x), abs(y))) * 6)
norm = lambda g: (g - g.min()) / np.ptp(g)


def noise(s, seed, shape=(N, N)): return norm(gaussian_filter(np.random.default_rng(seed).random(shape), s, mode="wrap"))


def flame(k):
    bend = .17 * np.sin(v * 4.2 + k * 1.7) * v + (noise(20, k) - .5) * .5 * v
    wide = .5 * np.sqrt(clip(v * 4)) * clip(1 - v) ** .8
    d = clip(1 - abs(x - bend) / np.maximum(wide, 1e-3))
    foot = step(v * 2.4)
    return step(d * 1.3) * foot * step((1 - v) * 4), step(d) * foot * (1 - v) ** .6


def feather():
    # Barbs run outwards and up from the shaft; a few gaps where they have parted.
    mid = .3 * (v - .1) ** 2 - .1; q = x - mid; side = np.where(q < 0, 1.0, .82)
    wide = .5 * side * step((v - .13) * 4) * np.sqrt(clip(1 - (clip(v - .6) / .385) ** 2)) * (.82 + .25 * v)
    barb = v - abs(q) * .5
    strand = .5 + .5 * np.sin(barb * 150 + 3 * noise(14, 4)); split = noise((3, 30), 11)
    ragged = wide * (.93 + .07 * np.sin(barb * 47) * np.sin(barb * 23)); gap = step((barb % .235 - .012) * 40 + clip(.62 - abs(q) / np.maximum(wide, .01)) * 5)
    vane = step((ragged - abs(q)) * 34) * gap
    down = step((.42 - np.hypot(q * 1.5, (v - .16) * 2.6)) * 4) * (noise(3, 8) > .42) * .55
    shaft = step((.022 * (1.15 - v) + .004 - abs(q)) * 160) * (v > .015) * (v < .93)
    shade = .74 + .14 * strand + .12 * clip(1 - abs(q) / np.maximum(wide, .01)) - .1 * (q > 0) + .05 * split
    return clip(np.maximum(np.maximum(vane, down), shaft)), clip(shade + shaft * .4)


def petal():
    wide = .66 * np.sin(np.pi * clip(v * .93 + .035)) ** .62 * (.45 + .62 * v)
    notch = .07 * np.exp(-(x / .1) ** 2)
    inside = step((wide - abs(x)) * 26) * step((.975 - notch - v) * 30)
    vein = np.cos(np.arctan2(x, v + .22) * 46) * .035
    return inside, clip(.7 + .3 * step(v * 1.25) + vein - .08 * np.exp(-(x / .05) ** 2) * (1 - v) + .05 * noise(9, 5))


def leaf():
    wide = .47 * np.sin(np.pi * clip((v - .05) * 1.04) ** .88) ** .85 * (1 + .02 * np.sin(v * 70))
    inside = step((wide - abs(x)) * 30) * (v > .06); stalk = step((.018 - abs(x + .1 * (.1 - v))) * 120) * (v < .14)
    rib = np.exp(-(x / .018) ** 2); side = np.exp(-((((v - abs(x) * .85) * 7.5) % 1 - .5) / .07) ** 2) * step((wide - abs(x)) * 7)
    return np.maximum(inside, stalk), clip(.74 + .1 * (x > 0) + .2 * rib + .13 * side + .12 * (noise(8, 6) - .5))


def snow():
    t = abs((a / (np.pi / 3) + .5) % 1 - .5) * np.pi / 3; along = r * np.cos(t); off = r * np.sin(t)
    arm = np.exp(-(off / .021) ** 2) * step((.9 - along) * 14)
    twig = sum(np.exp(-((off - (along - p) * .62) / .017) ** 2) * step((along - p) * 30) * step((p + n - along) * 18) for p, n in ((.2, .13), (.36, .19), (.54, .15), (.7, .08)))
    ring = np.exp(-((along - .19) / .02) ** 2) * .8 + np.exp(-(r / .1) ** 2)
    return clip(arm + twig + ring), one * .97


def basalt():
    shape = (N, 4 * N); rough = noise(2.2, 1, shape) * .3 + noise(9, 2, shape) * .4 + noise(30, 3, shape) * .3
    lit = np.gradient(gaussian_filter(rough, 1.2, mode="wrap"), axis=1) * 9
    lines = np.minimum(abs(noise(22, 5, shape) - .5), abs(noise(26, 9, shape) - .47) * 1.1) + .012 * (noise(3, 6, shape) - .5)
    crack = np.exp(-(lines / .011) ** 2); warm = np.exp(-(lines / .045) ** 2)
    return clip(crack + .32 * warm), np.ones(shape), clip(.45 + .55 * rough + lit) * (1 - .55 * crack)


def moon():
    h, w = N, 4 * N; Y, X = np.mgrid[0:h, 0:w]; la = (Y + .5) / h * np.pi; lo = (X + .5) / w * 2 * np.pi
    p = np.stack([np.sin(la) * np.cos(lo), np.cos(la), np.sin(la) * np.sin(lo)], -1); rng = np.random.default_rng(12)
    sea = sum(np.exp(-((1 - p @ c) / s) ** 2) for c, s in ((lambda d: (d / np.linalg.norm(d), rng.uniform(.05, .2)))(rng.normal(size=3)) for _ in range(13)))
    g = .93 - .27 * step(sea + (noise(12, 7, (h, w)) - .5) * .6) + .1 * (noise(3, 3, (h, w)) - .5)
    for _ in range(190):
        c = rng.normal(size=3); c /= np.linalg.norm(c); s = rng.uniform(.02, .055) * (1 + 1.6 * (rng.random() > .92)); d = np.arccos(clip(p @ c * .5 + .5) * 2 - 1) / s
        g += .13 * np.exp(-((d - 1) / .22) ** 2) - .15 * (d < 1) * (1 - d * d) ** .5 if False else .13 * np.exp(-((d - 1) / .22) ** 2) - .13 * clip(1 - d) ** .5
    return clip(g) * .25, np.ones((h, w)), clip(g)


glow = np.exp(-r ** 2 * 5.5) * fade
star = clip(np.exp(-abs(x) * 34) * np.exp(-abs(y) * 4.2) + np.exp(-abs(y) * 34) * np.exp(-abs(x) * 4.2) + np.exp(-r ** 2 * 90) + .2 * np.exp(-r ** 2 * 12)) * fade
band = np.exp(-(y * 2.1) ** 2) * step((1 - abs(y)) * 5); core = np.exp(-(y * 7) ** 2)
mote = clip(np.exp(-(r / .2) ** 2) * 1.25 + .22 * np.exp(-r ** 2 * 7)) * fade
puff = clip(1.1 - r * 1.25 - (noise(22, 3) - .5) * .95) ** 1.5 * fade
sy = (y + 1) * 5; sx = (x + 1) * 4 + .5 * (np.floor(sy) % 2); sd = np.hypot((sx % 1 - .5) * 1.1, (sy % 1) * .85); scale = clip(.98 - .5 * sd ** 2 + .1 * (sd < .2))
f = [flame(k) for k in range(4)]; fe, pe, le, sn = feather(), petal(), leaf(), snow()
#        light, cover, shade
cells = [(glow, glow, one), (star, star, one), (band, band, one), (core, clip(core * 1.2), one), *[(l, b, .7 + .3 * l) for b, l in f],
         *[(c * s * .4, c, s) for c, s in (fe, pe, le, sn)], (mote, mote, one), (one, one, one), (puff * .5, puff, .8 + .2 * noise(14, 8)), (scale, one, scale)]
for long in (basalt(), moon()): cells += [tuple(p[:, k * N:(k + 1) * N] for p in long) for k in range(4)]
light = np.zeros((6 * N, 4 * N, 4), np.uint8); solid = light.copy(); light[..., 3] = 255
rim = step((1 - np.maximum(abs(x), abs(y)) - .05) * 25)      # nothing touches the edge, or it would show as a thin line
for i, (l, c, s) in enumerate(cells):
    if i < 15 and i not in (2, 3, 13): l, c = l * rim, c * rim
    at = np.s_[i // 4 * N:(i // 4 + 1) * N, i % 4 * N:(i % 4 + 1) * N]
    light[at][..., :3] = (clip(l) * 255)[..., None]; solid[at] = np.dstack([clip(s) * 255] * 3 + [clip(c) * 255])
Image.fromarray(light).save(OUT / "aura_light.png", optimize=True); Image.fromarray(solid).save(OUT / "aura_solid.png", optimize=True)
print("painted", OUT)