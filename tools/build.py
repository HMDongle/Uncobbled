"""Builds Uncobbled: compiles the source and adds it to the base jar that holds the models and their renderer.

    python tools/build.py --version 1.0.0 --base base.jar --libs libs

--libs is a folder of jars to compile against (or use --classpath with a text file listing them, one per line).
"""
import argparse, os, shutil, subprocess, sys, zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DATE = (2026, 1, 1, 0, 0, 0)


def main():
    p = argparse.ArgumentParser()
    p.add_argument("--version", required=True)
    p.add_argument("--base", required=True, type=Path)
    p.add_argument("--libs", type=Path)
    p.add_argument("--classpath", type=Path)
    p.add_argument("--javac", default="javac")
    p.add_argument("--out", type=Path, default=ROOT / "build")
    a = p.parse_args()
    out = a.out
    classes = out / "classes"
    shutil.rmtree(classes, ignore_errors=True)
    classes.mkdir(parents=True)

    jars = [str(a.base)]
    if a.libs:
        jars += [str(j) for j in sorted(a.libs.rglob("*.jar"))]
    if a.classpath:
        jars += [j.strip() for j in a.classpath.read_text("utf-8-sig").splitlines() if j.strip()]
    quote = lambda s: '"' + str(s).replace("\\", "/") + '"'
    sources = sorted((ROOT / "src/main/java").rglob("*.java"))
    (out / "javac.args").write_text("\n".join(
        ["--release 21", "-proc:none", "-nowarn", "-encoding UTF-8", "-d " + quote(classes), "-cp " + quote(os.pathsep.join(jars))]
        + [quote(s) for s in sources]), "utf-8")
    if subprocess.run([a.javac, "@" + str(out / "javac.args")]).returncode:
        sys.exit("The source did not compile.")

    target = out / f"Uncobbled-{a.version}.jar"
    shutil.copyfile(a.base, target)
    resources = ROOT / "src/main/resources"
    files = [(f.relative_to(folder).as_posix(), f) for folder in (classes, resources) for f in folder.rglob("*") if f.is_file()]
    if (ROOT / "LICENSE").exists():
        files.append(("LICENSE", ROOT / "LICENSE"))
    with zipfile.ZipFile(target, "a") as jar:
        there = set(jar.namelist())
        clash = sorted(n for n, _ in files if n in there)
        if clash:
            sys.exit("These files are in the base jar as well: " + ", ".join(clash[:10]))
        for name, file in [("META-INF/MANIFEST.MF", None)] + sorted(files):
            entry = zipfile.ZipInfo(name, DATE)
            entry.compress_type = zipfile.ZIP_STORED if name.endswith(".png") else zipfile.ZIP_DEFLATED
            data = b"Manifest-Version: 1.0\r\nMulti-Release: true\r\n\r\n" if file is None else file.read_bytes()
            if name == "fabric.mod.json":
                data = data.replace(b"${version}", a.version.encode())
            jar.writestr(entry, data)
    size = target.stat().st_size
    if size >= 2 * 1024 ** 3:
        sys.exit("The jar is larger than the 2 GB that GitHub accepts for one file.")
    print(f"{target} ({size / 1e6:.0f} MB)")


main()
