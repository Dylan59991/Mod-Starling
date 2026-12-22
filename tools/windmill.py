"""Rebuild the four-floor Starling mill template with nbtlib 2.x from repo root."""

from pathlib import Path
from nbtlib import File, Compound, String, Int, List
import json
import math

root = Path("src/main/resources/data/starling")


def write(name, obj):
    file = root / (name + ".json")
    file.parent.mkdir(parents=True, exist_ok=True)
    file.write_text(json.dumps(obj, indent=2) + "\n")


write(
    "worldgen/structure/windmill",
    dict(
        type="minecraft:jigsaw",
        biomes="#starling:has_windmill",
        step="surface_structures",
        spawn_overrides={},
        terrain_adaptation="beard_thin",
        start_pool="starling:windmill",
        size=1,
        start_height={"absolute": 0},
        project_start_to_heightmap="WORLD_SURFACE_WG",
        max_distance_from_center=48,
        use_expansion_hack=False,
    ),
)
write(
    "tags/worldgen/biome/has_windmill",
    dict(
        replace=False,
        values=[
            "minecraft:" + b
            for b in ["plains", "sunflower_plains", "meadow", "savanna", "snowy_plains"]
        ],
    ),
)
write(
    "worldgen/structure_set/windmill",
    dict(
        structures=[dict(structure="starling:windmill", weight=1)],
        placement=dict(
            type="minecraft:random_spread", spacing=24, separation=10, salt=4973012
        ),
    ),
)
write(
    "worldgen/template_pool/windmill",
    dict(
        name="starling:windmill",
        fallback="minecraft:empty",
        elements=[
            dict(
                weight=1,
                element=dict(
                    element_type="minecraft:single_pool_element",
                    location="starling:windmill",
                    processors="minecraft:empty",
                    projection="rigid",
                ),
            )
        ],
    ),
)
grid = {}


def put(x, y, z, name, **props):
    assert max(abs(x), abs(z)) <= 10 and 0 <= y < 32
    grid[x, y, z] = (name, tuple(props.items()))


for y in range(32):
    for x in range(-10, 11):
        for z in range(-10, 11):
            r = round(math.hypot(x, z))
            a = min(abs(x), abs(z))
            radius = 6 if y <= 6 else 5 if y <= 12 else 4
            if y == 0 and r <= 9:
                put(x, y, z, "stone_bricks" if r >= 6 else "dark_oak_planks")
            elif 0 < y <= 23 and r <= radius:
                block = "air"
                if y % 6 == 0:
                    block = "dark_oak_planks"
                if r == radius:
                    block = "stone_bricks" if y <= 6 else "spruce_planks"
                    if a in (2, 3):
                        block = "dark_oak_log"
                    if y % 6 in (0, 5):
                        block = "polished_deepslate"
                    if y % 6 in (2, 3) and a == 0:
                        block = "purple_stained_glass"
                put(x, y, z, block)
            if y in (6, 12, 18) and r == radius + 1:
                put(x, y, z, "dark_oak_planks")
            if y >= 24 and r <= max(0, 6 - (y - 24)):
                put(
                    x,
                    y,
                    z,
                    "dark_oak_planks" if r == 6 - (y - 24) else "deepslate_tiles",
                )
            if y == 1 and 7 <= r <= 9 and abs(x) > 2 and abs(z) > 2 and r == 9:
                put(x, y, z, "stone_brick_wall")
for x in range(-1, 2):
    for y in range(1, 5):
        put(x, y, -6, "air")
    for z in range(-9, 0):
        put(x, 1, z, "purple_carpet")
for y in range(1, 21):
    put(0, y, 3, "dark_oak_log")
    put(0, y, 2, "ladder", facing="north")
for y in [1, 7, 13, 19]:
    for x in [-2, 2]:
        put(x, y, 1, "dark_oak_planks")
        put(x, y + 1, 1, "lantern")
        if x == -2:
            put(x, y, -1, "barrel", facing="up")
        else:
            put(x, y, -1, "chest", facing="west")
for x in [-2, 2]:
    put(x, 2, -6, "cracked_stone_bricks")
    put(x, 25, -2, "mossy_cobblestone")
    put(x, 7, 2, "stripped_oak_log")
    for z in [-8, 8]:
        put(x, 1, z, "stone_bricks")
        put(x, 2, z, "lantern")
for x in [-1, 1]:
    put(x, 7, -1, "cobweb")
    put(x, 13, 0, "cracked_stone_bricks")
put(3, 7, 0, "composter")
for y in range(9, 20):
    put(0, y, 0, "dark_oak_log")
for z in range(-5, 0):
    put(0, 19, z, "dark_oak_log", axis="z")
put(0, 19, -6, "exposed_copper")
for a in [-1, 1]:
    for b in [-1, 1]:
        for k in range(1, 10):
            x = a * k
            y = 19 + b * k
            put(x, y, -7, "light_gray_wool" if 3 <= k <= 8 else "dark_oak_log")
            put(x - a, y, -7, "dark_oak_log")
            if 3 <= k <= 8:
                put(x + a, y, -7, "white_wool")
                put(x + a, y - b, -7, "purple_wool")
            if k in (2, 9):
                put(x, y, -8, "cut_copper" if k == 2 else "amethyst_block")
put(0, 19, -7, "amethyst_block")
put(0, 30, 0, "amethyst_block")
put(0, 31, 0, "lightning_rod", facing="up")
put(0, 7, 0, "starling:windmill", facing="north")
# Corner buttresses, roof finials and inset, lit windows on all four elevations.
for side in range(4):

    def front(x, y, dist, block, **props):
        z = -dist
        for _ in range(side):
            x, z = -z, x
        put(x, y, z, block, **props)

    for sign in (-1, 1):
        for y in range(1, 6):
            front(
                4 * sign, y, 5, "polished_andesite" if y in (1, 5) else "stone_bricks"
            )
        front(4 * sign, 6, 5, "chiseled_stone_bricks")
        front(4 * sign, 7, 5, "lantern")
        for floor, r in ((6, 5), (12, 4), (18, 4)):
            front(2 * sign, floor, r + 1, "stripped_dark_oak_log")
            front(2 * sign, floor + 1, r + 1, "dark_oak_fence")
            front(2 * sign, floor + 2, r + 1, "lantern")
            front(sign, floor + 1, r + 1, "spruce_trapdoor", half="top")
            front(sign, floor + 2, r + 1, "oak_leaves", persistent="true")
            front(sign, floor + 4, r + 1, "dark_oak_slab", type="top")
            front(sign, floor + 3, r, "purple_stained_glass")
        front(3 * sign, 25, 3, "amethyst_block")
        front(3 * sign, 26, 3, "lantern")
        front(2 * sign, 4, 6, "chiseled_stone_bricks")
        front(2 * sign, 5, 7, "dark_oak_log")
        front(2 * sign, 4, 7, "lantern", hanging="true")
        for y in range(1, 4):
            front(4 * sign, y, 6, "cobblestone_wall")
        front(4 * sign, 4, 6, "flowering_azalea_leaves", persistent="true")
        front(0, 5, 6, "amethyst_block")
        front(0, 11, 5, "chiseled_stone_bricks")
for x in (-5, 5):
    for z in range(-8, -5):
        put(x, 0, z, "hay_block")
        put(x, 1, z, "hay_block")
    put(x, 2, -7, "lantern")
for y in (3, 9, 15, 21):
    put(1, y, 2, "shroomlight")
palette = []
blocks = []
for (x, y, z), (name, props) in sorted(grid.items(), key=lambda entry: entry[0][1]):
    state = Compound(Name=String(name if ":" in name else "minecraft:" + name))
    if props:
        state["Properties"] = Compound({k: String(v) for k, v in props})
    if state not in palette:
        palette.append(state)
    row = Compound(pos=List[Int]([x + 10, y, z + 10]), state=Int(palette.index(state)))
    if name == "starling:windmill":
        row["nbt"] = Compound(id=String(name), MillLootVersion=Int(1))
    if name in ("chest", "barrel"):
        row["nbt"] = Compound(id=String("minecraft:" + name), LootTable=String("starling:chests/windmill"))
    blocks.append(row)
(root / "structures").mkdir(exist_ok=True)
File(
    dict(
        DataVersion=Int(3465),
        size=List[Int]([21, 32, 21]),
        palette=List[Compound](palette),
        blocks=List[Compound](blocks),
        entities=List[Compound](),
    )
).save(root / "structures/windmill.nbt", gzipped=True)
