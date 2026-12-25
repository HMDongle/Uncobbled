"""Lists pictures that came out empty or tiny. Give it the pictures folder."""
import sys
from pathlib import Path
from PIL import Image
import numpy as np
r = Path(sys.argv[1]); bad = []; seen = set()
for l in (r / "list.txt").read_text().splitlines():
    f, k = l.split(" ", 1)
    if f in seen: continue
    seen.add(f)
    a = np.array(Image.open(r / f))[:, :, 3] > 50; ys, xs = np.nonzero(a)
    s = 0 if len(xs) == 0 else int(max(np.ptp(xs), np.ptp(ys)))
    if s < 85 or s >= 127: bad.append((s, k.replace("generations_core:", "")))
print(len(seen), "pictures,", len(bad), "to look at")
print(sorted(bad)[:80])