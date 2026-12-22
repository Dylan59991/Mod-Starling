"""Generate the abandoned village template. Run at repository root with nbtlib 2.x."""

from pathlib import Path
from nbtlib import File, Compound, String, Int, List
import json

root = Path("src/main/resources/data/starling")
for folder in ("structure", "structure_set", "template_pool"):
    base = root / "worldgen" / folder
    doc = json.loads(
        (base / "windmill.json")
        .read_text()
        .replace("starling:windmill", "starling:lost_village")
    )
    if folder == "structure_set":
        doc["placement"].update(
            spacing=32,
            separation=14,
            salt=945201,
            exclusion_zone={"other_set": "minecraft:villages", "chunk_count": 5},
        )
    if folder == "structure":
        doc.update(
            biomes=[
                "minecraft:plains",
                "minecraft:sunflower_plains",
                "minecraft:savanna",
                "minecraft:meadow",
            ],
            terrain_adaptation="beard_box",
        )
    (base / "lost_village.json").write_text(json.dumps(doc, indent=2) + "\n")
grid = {}


def put(x, y, z, name, **props):
    grid[x + 25, y, z + 25] = (name, props)


for x in range(-25, 36):
    for z in range(-25, 26):
        path = x % 10 in (4, 5, 6) or z % 10 in (4, 5, 6)
        put(
            x,
            0,
            z,
            (
                "stone_bricks"
                if path and (x * 37 + z * 11) % 6 in (0, 3)
                else (
                    "mossy_cobblestone"
                    if path and (x * 29 + z * 13) % 5 == 0
                    else (
                        "andesite"
                        if path and (x + z) % 4 == 2
                        else "cobblestone" if path else "grass_block"
                    )
                )
            ),
        )
        for y in range(1, 11):
            put(x, y, z, "air")
        if not path and (x * 29 + z * 13) % 11 == 1:
            put(x, 1, z, "grass")
        if not path and (x * 17 + z * 7) % 29 == 1:
            put(x, 1, z, "poppy")
for i in range(30):
    slot = {0: 14, 14: 0, 10: 15, 15: 10}.get(i, i)
    x, z = 10 * (slot % 6 - 2), 10 * (slot // 6 - 2)
    if i == 10:
        for a in range(-1, 2):
            for b in range(-1, 2):
                put(x + a, 1, z + b, "mossy_cobblestone" if a or b else "air")
    elif i in (0, 1, 3, 5, 7, 9, 12, 16, 19, 21, 24, 28):
        for a in range(-3, 4):
            for b in range(-3, 4):
                if max(abs(a), abs(b)) != 3 or (a == 0 and b == 3):
                    continue
                height = 4 if abs(a) == abs(b) == 3 else (a + 2 * b + i) % 4
                for y in range(1, height + 1):
                    put(
                        x + a,
                        y,
                        z + b,
                        (
                            "spruce_log"
                            if height == 4
                            else "mossy_cobblestone" if y == 1 else "spruce_planks"
                        ),
                    )
        put(x + 2, 1, z - 2, "cobweb")
        put(x + 2, 2, z - 3, "cobweb")
    if i in (0, 1, 3, 7, 9, 16, 19, 21, 24, 28):
        for a in range(-3, 4):
            put(x + a, 5, z - 3, "dark_oak_log")
            if a < 0:
                put(x + a, 5, z - 2, "spruce_slab")
        for a in (-2, 2):
            put(x + a, 1, z + 2, "fern")
    if i % 4 == 0:
        put(x - 4, 1, z + 2, "chest" if i % 8 == 0 else "barrel", facing="south")
    if i % 3 == 0:
        for h in range(1, 4):
            put(x + 4, h, z - 4, "dark_oak_fence")
        put(x + 4, 4, z - 4, "lantern")
put(0, 1, 0, "starling:town_hall", facing="south")
put(-1, 1, 0, "lantern")
put(1, 1, 0, "lantern")
palette = []
blocks = []
for pos, (name, props) in grid.items():
    state = Compound(Name=String(name if ":" in name else "minecraft:" + name))
    if props:
        state["Properties"] = Compound({k: String(v) for k, v in props.items()})
    if state not in palette:
        palette.append(state)
    b = Compound(pos=List[Int](pos), state=Int(palette.index(state)))
    if name == "starling:town_hall":
        b["nbt"] = Compound(id=String(name))
    if name in ("chest", "barrel"):
        b["nbt"] = Compound(
            id=String("minecraft:" + name),
            LootTable=String("starling:chests/lost_village"),
        )
    blocks.append(b)
File(
    dict(
        DataVersion=Int(3465),
        size=List[Int]([61, 11, 51]),
        palette=List[Compound](palette),
        blocks=List[Compound](blocks),
        entities=List[Compound](),
    )
).save(root / "structures/lost_village.nbt", gzipped=True)
