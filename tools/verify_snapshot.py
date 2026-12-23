"""Contrôle du projet Starling et du JAR construit, sans modifier les sources."""
import json
from pathlib import Path
import re
import sys
import zipfile
import zlib

root = Path(__file__).resolve().parents[1]
src = root / "src/main"
res = src / "resources"
assets = res / "assets/starling"


def require(condition, message):
    if not condition:
        raise SystemExit(f"Échec du contrôle • {message}")


def check_png(path):
    data = path.read_bytes()
    require(data.startswith(b"\x89PNG\r\n\x1a\n"), path)
    cursor = 8
    while cursor < len(data):
        size = int.from_bytes(data[cursor:cursor + 4], "big")
        start, end = cursor + 4, cursor + 8 + size
        require(end + 4 <= len(data), path)
        require(zlib.crc32(data[start:end]) == int.from_bytes(data[end:end + 4], "big"), path)
        cursor = end + 4
        if data[start:start+4] == b"IEND":
            require(cursor == len(data), path)
            return
    require(False, path)


for name in ("gradlew", "gradlew.bat", "build.gradle", "settings.gradle", "gradle.properties",
             "gradle/wrapper/gradle-wrapper.jar", "gradle/wrapper/gradle-wrapper.properties",
             "src/main/resources/META-INF/mods.toml", "src/main/resources/pack.mcmeta",
             "src/main/resources/starling.mixins.json", "verification/ClientTest.java"):
    require((root / name).is_file(), name)

with zipfile.ZipFile(root / "gradle/wrapper/gradle-wrapper.jar") as wrapper:
    require("org/gradle/wrapper/GradleWrapperMain.class" in wrapper.namelist()
            and wrapper.testzip() is None, "wrapper Gradle")

files = [p for p in res.rglob("*") if p.is_file()]
java = list((src / "java").rglob("*.java"))
require(java and files, "sources absentes")
for p in files:
    if p.suffix in (".json", ".mcmeta"):
        json.loads(p.read_text(encoding="utf-8"))
    elif p.suffix == ".png":
        check_png(p)
for p in (assets / "models").rglob("*.json"):
    model = json.loads(p.read_text(encoding="utf-8"))
    for ref in model.get("textures", {}).values():
        if isinstance(ref, str) and ref.startswith("starling:"):
            require((assets / "textures" / (ref[9:] + ".png")).is_file(), f"{p} → {ref}")
    parent = model.get("parent", "")
    if parent.startswith("starling:"):
        require((assets / "models" / (parent[9:] + ".json")).is_file(), f"{p} → {parent}")

# La façade du contrôleur doit tourner avec la structure et reprendre le dessin en main.
variants = json.loads((assets / "blockstates/windmill.json").read_text())["variants"]
for angle, direction in enumerate(("north", "east", "south", "west")):
    variant = variants["facing=" + direction]
    require(variant["model"] == "starling:block/windmill" and variant.get("y", 0) == angle * 90,
            f"orientation du moulin • {direction}")
controller = json.loads((assets / "models/block/windmill.json").read_text())
require(json.loads((assets / "models/item/windmill.json").read_text())["parent"] == "starling:block/windmill", "modèle en main")
icon = "starling:item/windmill"
require(controller["textures"]["icon"] == icon and len(controller["elements"]) > 1,
        "modèle 3D du contrôleur")
for part in controller["elements"]:
    require(all(0 <= a < b <= 16 for a, b in zip(part["from"], part["to"])), "volume du contrôleur")
    for face in part["faces"].values():
        require(face["texture"] == "#icon" and all(0 <= u <= 16 for u in face["uv"]),
                "texture du contrôleur")

# Le bandeau du meunier réserve un titre et trois lignes par sujet.
guide = (src / "java/fr/starling/MillerWelcome.java").read_text(encoding="utf-8")
topics = re.findall(r'"([a-z_]+)"', guide.split("TOPICS = {", 1)[1].split("}", 1)[0])
require(topics and len(set(topics)) == len(topics), "liste des sujets du meunier")
for locale in ("fr_fr", "en_us"):
    lang = json.loads((assets / f"lang/{locale}.json").read_text(encoding="utf-8"))
    for topic in topics:
        lines = lang.get(f"starling.miller.tour.{topic}", "").split("\n")
        require(len(lines) == 4 and all(line.strip() for line in lines), f"{locale} • {topic}")
    for key in ("controls", "paused"):
        require(lang.get(f"starling.miller.{key}"), f"{locale} • {key}")

roster = (res / "companions.txt").read_text(encoding="utf-8").splitlines()
require(len(roster) == len(json.loads((assets / "companions.json").read_text(encoding="utf-8"))),
        "liste et modèles des familiers désynchronisés")
config = (res / "META-INF/mods.toml").read_text(encoding="utf-8")
version = re.search(r'^version\s*=\s*"([^"]+)"', config, re.M).group(1)
artifact = re.search(r'''^version\s*=\s*['"]([^'"]+)''',
                     (root / "build.gradle").read_text(encoding="utf-8"), re.M).group(1)
require(artifact.endswith("-" + version), "versions Gradle et Forge différentes")
print(f"Starling {version} • {len(java)} sources Java • {len(files)} ressources • {len(roster)} familiers")
if "--sources-only" not in sys.argv:
    jar = root / "build/libs" / f"starling-{artifact}.jar"
    require(jar.is_file(), f"{jar} absent, lancer gradlew build")
    with zipfile.ZipFile(jar) as package:
        names = set(package.namelist())
        require(package.testzip() is None, "archive JAR illisible")
        require(not any(k.endswith("Test.class") for k in names), "scénario de test dans le JAR")
        for p in files:
            key = p.relative_to(res).as_posix()
            require(key in names and package.read(key) == p.read_bytes(), key)
        for p in java:
            key = p.relative_to(src / "java").with_suffix(".class").as_posix()
            require(key in names, key)
        require(b"MixinConfigs: starling.mixins.json" in package.read("META-INF/MANIFEST.MF"), "mixins")
    print("JAR vérifié • classes présentes, ressources identiques et test exclu")
