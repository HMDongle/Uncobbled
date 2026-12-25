"""Shows a random sample of the shipped pictures on one sheet, and counts duplicates and empty ones."""
import hashlib, random, sys
from pathlib import Path
from PIL import Image
files = sorted(Path(sys.argv[1]).rglob("*.png"))
size = sum(f.stat().st_size for f in files)
groups = {}
for f in files: groups.setdefault(hashlib.md5(f.read_bytes()).digest(), []).append(f)
print(len(files), "files", round(size / 1e6), "MB;", len(groups), "different,", round(sum(g[0].stat().st_size for g in groups.values()) / 1e6), "MB")
empty = [g for g in groups.values() if Image.open(g[0]).getextrema()[3][1] < 50]
print("empty:", sum(map(len, empty)), [str(f.name) for g in empty for f in g][:12])
random.seed(int(sys.argv[3]) if len(sys.argv) > 3 else 1)
pick = random.sample([g[0] for g in groups.values()], 70)
sheet = Image.new("RGBA", (10 * 128, 7 * 128), (60, 64, 72, 255))
for i, f in enumerate(pick): im = Image.open(f).convert("RGBA"); sheet.alpha_composite(im, (i % 10 * 128, i // 10 * 128))
sheet.convert("RGB").save(sys.argv[2])