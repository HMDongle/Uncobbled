"""Makes the base jar: every model, their renderer and the ready-made pictures, but none of Uncobbled's own code.

    python tools/make_base.py <Generations-Models-Port.jar> <Generations-Core-fabric.jar> <pictures folder> <output.jar> [<looks folder>]

The looks folder holds Callisto's own looks: models/*.pk, posers/*.json and resolvers/*.json.

An older base jar can take the place of the first two files. Its pictures are replaced.

This is only needed when the models or pictures change. The result is kept as a download beside the releases,
because at 1.7 GB it is far too large to keep with the source.
"""
import io, sys, zipfile
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path
from PIL import Image

DATE = (2026, 1, 1, 0, 0, 0)
SHADER = "assets/generations_core/shaders/animated.fs.glsl"
SKIP = {"fabric.mod.json", "META-INF/MANIFEST.MF", "generations.png", "callisto-palettes.json", "callisto-materials.mixins.json"}
port, core, pictures, out, *more = map(Path, sys.argv[1:])


def small(file):
    data = io.BytesIO()
    Image.open(file).save(data, "PNG", optimize=True)
    raw = file.read_bytes()
    return min(raw, data.getvalue(), key=len)


files = sorted(pictures.rglob("*.png"))
with ThreadPoolExecutor(8) as pool:
    images = list(pool.map(small, files))
part = out.with_suffix(".part")
with zipfile.ZipFile(port) as old, zipfile.ZipFile(core) as original, zipfile.ZipFile(part, "w") as new:
    def put(name, data, kind=zipfile.ZIP_DEFLATED):
        entry = zipfile.ZipInfo(name, DATE)
        entry.compress_type = kind
        new.writestr(entry, data, compresslevel=6)

    for info in old.infolist():
        if info.is_dir() or info.filename in SKIP or info.filename.startswith(("com/codex/", "uncobbled/pictures/")):
            continue
        # The port had changed this one file. Uncobbled paints the colours itself and uses the original again.
        put(info.filename, original.read(SHADER) if info.filename == SHADER else old.read(info), info.compress_type)
    for file, data in zip(files, images):
        put("uncobbled/pictures/" + file.relative_to(pictures).as_posix(), data, zipfile.ZIP_STORED)
    for folder in more:
        for kind in ("models", "posers", "resolvers"):
            for file in sorted((folder / kind).iterdir()):
                put(f"assets/generations_core/bedrock/pokemon/{kind}/{file.name}", file.read_bytes(), zipfile.ZIP_STORED if file.suffix == ".pk" else zipfile.ZIP_DEFLATED)
part.replace(out)
print(f"{len(files)} pictures, {sum(map(len, images)) / 1e6:.0f} MB. {out} is {out.stat().st_size / 1e6:.0f} MB")
