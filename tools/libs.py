"""Downloads everything the source is compiled against into a folder. Used by the automatic build.

    python tools/libs.py libs

Nothing from here ends up in the mod. Minecraft itself is fetched from Mojang and gets Fabric's names.
"""
import hashlib, io, json, subprocess, sys, urllib.request, zipfile
from pathlib import Path

MINECRAFT = "1.21.1"
FABRIC, CENTRAL = "https://maven.fabricmc.net/", "https://repo1.maven.org/maven2/"
MAVEN = [
    (FABRIC, "net.fabricmc:fabric-loader:0.17.2"),
    (FABRIC, "net.fabricmc:sponge-mixin:0.17.4+mixin.0.8.7"),
    (FABRIC, "net.fabricmc.fabric-api:fabric-api:0.116.17+1.21.1"),
    (FABRIC, "net.fabricmc:fabric-language-kotlin:1.14.2+kotlin.2.4.21"),
]
# Looked up on Modrinth by the fingerprint of the exact file.
MODS = {
    "cobblemon.jar": "1a8ec812b2e7b392ac60801c910d3128d0bbb432",   # Cobblemon-fabric-1.8.2+1.21.1
    "sodium.jar": "003c114c85ca88ef3362e018deb6aca0c682d6a1",      # sodium-fabric-0.8.13+mc1.21.1
    "iris.jar": "6776c0340845887477bfa463acc736ce7fcb6de5",        # iris-fabric-1.8.14-beta.1+mc1.21.1
}
TOOLS = [(FABRIC, "net.fabricmc:tiny-remapper:0.10.4"), (FABRIC, "net.fabricmc:mapping-io:0.6.1")] + \
        [(CENTRAL, f"org.ow2.asm:{name}:9.7.1") for name in ("asm", "asm-commons", "asm-tree", "asm-util", "asm-analysis")]


def fetch(url, sha1=None):
    request = urllib.request.Request(url, headers={"User-Agent": "uncobbled-build"})
    for attempt in range(3):
        try:
            data = urllib.request.urlopen(request, timeout=120).read()
            break
        except OSError as error:
            if attempt == 2:
                raise SystemExit(f"Could not download {url}: {error}")
    if sha1 and hashlib.sha1(data).hexdigest() != sha1:
        raise SystemExit(f"{url} arrived damaged.")
    return data


def maven(repository, name, folder):
    group, artifact, version = name.split(":")
    file = f"{artifact}-{version}.jar"
    data = fetch(f"{repository}{group.replace('.', '/')}/{artifact}/{version}/{file}".replace("+", "%2B"))
    (folder / file).write_bytes(data)
    # Fabric API and Kotlin keep their parts in jars inside the jar.
    with zipfile.ZipFile(io.BytesIO(data)) as jar:
        for inner in jar.namelist():
            if inner.startswith("META-INF/jars/") and inner.endswith(".jar"):
                (folder / inner.rsplit("/", 1)[1]).write_bytes(jar.read(inner))
    return folder / file


def main():
    libs = Path(sys.argv[1])
    tools = libs.parent / (libs.name + "-tools")
    libs.mkdir(parents=True, exist_ok=True)
    tools.mkdir(parents=True, exist_ok=True)
    for repository, name in MAVEN:
        maven(repository, name, libs)

    for name, sha1 in MODS.items():
        found = json.loads(fetch(f"https://api.modrinth.com/v2/version_file/{sha1}?algorithm=sha1"))
        url = next(f["url"] for f in found["files"] if f["hashes"]["sha1"] == sha1)
        (libs / name).write_bytes(fetch(url, sha1))

    versions = json.loads(fetch("https://piston-meta.mojang.com/mc/game/version_manifest_v2.json"))["versions"]
    version = json.loads(fetch(next(v["url"] for v in versions if v["id"] == MINECRAFT)))
    for library in version["libraries"]:
        artifact = library["downloads"].get("artifact")
        if artifact and "natives" not in artifact["path"]:
            (libs / artifact["path"].rsplit("/", 1)[1]).write_bytes(fetch(artifact["url"], artifact["sha1"]))

    client = version["downloads"]["client"]
    (tools / "client.jar").write_bytes(fetch(client["url"], client["sha1"]))
    mappings = zipfile.ZipFile(io.BytesIO(fetch(f"{FABRIC}net/fabricmc/intermediary/{MINECRAFT}/intermediary-{MINECRAFT}-v2.jar")))
    (tools / "mappings.tiny").write_bytes(mappings.read("mappings/mappings.tiny"))
    jars = [maven(repository, name, tools) for repository, name in TOOLS]
    subprocess.run(["java", "-cp", (";" if sys.platform == "win32" else ":").join(map(str, jars)), "net.fabricmc.tinyremapper.Main",
                    str(tools / "client.jar"), str(libs / "minecraft.jar"), str(tools / "mappings.tiny"), "official", "intermediary"], check=True)
    print(len(list(libs.glob("*.jar"))), "libraries ready")


main()
