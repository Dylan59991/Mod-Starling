"""Generate Sylvarëa. Run from repository root with nbtlib 2.x."""

from pathlib import Path
import math, json, random
from nbtlib import File, Compound, String, Int, List

root = Path("src/main/resources/data/starling")


def write(path, o):
    (root / path).write_text(json.dumps(o, indent=2) + "\n")


for f in ("structure", "structure_set", "template_pool"):
    j = json.loads(
        (root / f"worldgen/{f}/windmill.json")
        .read_text()
        .replace("windmill", "sylvarea")
    )
    if f == "structure_set":
        j["placement"].update(spacing=32, separation=14, salt=82110731)
    if f == "structure":
        j.update(
            max_distance_from_center=80,
            terrain_adaptation="none",
            project_start_to_heightmap="OCEAN_FLOOR_WG",
        )
    write(f"worldgen/{f}/sylvarea.json", j)
write(
    "tags/worldgen/biome/has_sylvarea.json",
    {
        "replace": False,
        "values": [
            "#minecraft:is_forest",
            "minecraft:cherry_grove",
            "minecraft:grove",
            "minecraft:meadow",
            "minecraft:jungle",
        ],
    },
)
grid = {}
rng = random.Random(741)


def put(x, y, z, b, k=-1, **props):
    assert -42 <= x <= 42 and -42 <= z <= 42 and -10 <= y < 60, (x, y, z)
    grid[x + 42, y + 10, z + 42] = b, k, props


def disc(r):
    for a in range(-r, r + 1):
        for b in range(-r, r + 1):
            if a * a + b * b <= r * r:
                yield a, b


def marker(x, y, z, k):
    put(
        x,
        y,
        z,
        "starling:"
        + (
            "syl_post"
            if k < 16
            else (
                "syl_cache_" + str(sum(k >= i for i in [22, 27, 31, 34, 35]))
                if k < 36
                else "syl_rune"
            )
        ),
        k,
    )


islands = [
    (0, 0),
    (-28, -28),
    (0, -28),
    (28, -28),
    (-28, 0),
    (28, 0),
    (-28, 28),
    (0, 28),
    (28, 28),
]
for i, (x, z) in enumerate(islands):
    # Bark, tapering roots, buttresses and branches
    top = 46 if not i else rng.randrange(33, 43)
    for y in range(-10, top):
        for a, b in disc(4 if y < 2 else 3 if y < 13 else 2 if y < 26 else 1):
            if y < 17:
                put(
                    x + a,
                    y,
                    z + b,
                    "dark_oak_log" if rng.random() < 0.78 else "spruce_log",
                )
    for u, v in [(1, 0), (-1, 0), (0, 1), (0, -1), (1, 1), (-1, 1), (-1, -1), (1, -1)]:
        for t in range(2, 9):
            for j in range(2):
                put(x + u * t, 9 - t + j, z + v * t, "dark_oak_log")
                put(x + u * t, 8 + t - j, z + v * t, "dark_oak_log")
                if i and ((u != 0 and v != 0) or (x * u + z * v > 0)):
                    put(x + u * t, top - 10 + t - j, z + v * t, "dark_oak_log")
        if not i or not ((u != 0 and v != 0) or (x * u + z * v > 0)):
            continue
        for dy in range(-1, 4):
            for a, b in disc(4 - abs(dy)):
                if rng.random() < 0.09:
                    continue
                put(
                    x + u * 9 + a,
                    top - 2 + dy + rng.randrange(-1, 1),
                    z + v * 9 + b,
                    rng.choice(
                        [
                            "azalea_leaves",
                            "oak_leaves",
                            "oak_leaves",
                            "flowering_azalea_leaves",
                        ]
                    ),
                    persistent="true",
                )
        if u and v:
            for j in range(4):
                put(x + u * 8, top - 5 - j, z + v * 8, "chain")
            put(x + u * 8, top - 9, z + v * 8, "lantern", hanging="true")
    for a, b in disc(12):
        r = math.hypot(a, b)
        put(
            x + a,
            16,
            z + b,
            (
                "polished_diorite"
                if 8 < r < 9
                else (
                    "stripped_spruce_log"
                    if r >= 11
                    else "birch_planks" if max(abs(a), abs(b)) < 6 else "oak_planks"
                )
            ),
        )
        for h in range(17, 23):
            put(x + a, h, z + b, "air")
        if r >= 11 and min(abs(a), abs(b)) > 2:
            put(x + a, 17, z + b, "azalea_leaves", persistent="true")
            if rng.random() < 0.2:
                put(x + a, 18, z + b, "lantern")
            for h in range(rng.randint(1, 4)):
                put(x + a, 15 - h, z + b, "flowering_azalea_leaves", persistent="true")
    # Wooded shoulders over the canopy and golden corner spires
    for u, v in [(-1, -1), (1, 1), (-1, 1), (1, -1)]:
        for t in range(1, 10):
            put(
                x + u * 7,
                16 + t,
                z + v * 7,
                (
                    "stripped_dark_oak_log"
                    if t < 6
                    else "gold_block" if t in (6, 9) else "pearlescent_froglight"
                ),
            )
        for j in range(7):
            put(
                x + u * 7,
                20 - j,
                z + v * 8,
                rng.choice(["flowering_azalea_leaves", "azalea_leaves"]),
                persistent="true",
            )
        for t in range(3):
            for a, b in disc(2 - t):
                put(
                    x + u * 7 + a,
                    26 + t,
                    z + v * 7 + b,
                    "dark_prismarine" if t < 2 else "gold_block",
                )
        put(x + u * 7, 29, z + v * 7, "end_rod")
    # vaulted pavilions
    R = 6 if i == 0 else 4
    for h in range(1, 7):
        for a, b in disc(R):
            if math.hypot(a, b) > R - 1 and min(abs(a), abs(b)) > 1:
                put(
                    x + a,
                    16 + h,
                    z + b,
                    (
                        "stripped_dark_oak_log"
                        if abs(a) == abs(b) or h in (1, 6)
                        else (
                            "glowstone"
                            if h == 5
                            else (
                                "lime_stained_glass"
                                if h == 4
                                else "white_stained_glass"
                            )
                        )
                    ),
                )
    for t in range(R + 5):
        r = max(0, R + 2 - t)
        for a, b in disc(r):
            if math.hypot(a, b) >= r - 1.6:
                put(
                    x + a,
                    23 + t,
                    z + b,
                    (
                        "gold_block"
                        if t in (0, R + 2)
                        else "oxidized_copper" if i % 2 else "dark_prismarine"
                    ),
                )
    put(x, 28 + R, z, "end_rod")
    if i == 0:
        for h in range(10):
            for a, b in disc(4):
                if math.hypot(a, b) > 2.7:
                    put(
                        a,
                        29 + h,
                        b,
                        (
                            "gold_block"
                            if h in (0, 9)
                            else (
                                "stripped_birch_log"
                                if a * b == 0
                                else "sea_lantern" if h == 5 else "cyan_stained_glass"
                            )
                        ),
                    )
        for h in range(9):
            for a, b in disc(max(0, 6 - h)):
                put(a, 39 + h, b, "gold_block" if h in (0, 6) else "dark_prismarine")
        for h in range(3):
            put(0, 48 + h, 0, "end_rod")
        for y in range(17, 23):
            put(0, y, -5, "air")
    else:
        for h in range(30, top - 7):
            put(x, h, z, "gold_block" if h % 3 == 0 else "stripped_dark_oak_log")
    for a, b in [(-2, -2), (2, -2), (2, 2), (-2, 2)]:
        put(x + a, 22, z + b, "ochre_froglight")
        put(x + a, 21, z + b, "lantern", hanging="true")
    if i < 8:
        marker(x - 2, 16, z, 2 * i)
        marker(x + 2, 16, z, 2 * i + 1)
    for n in range(2):
        marker(x + (-5 if n == 0 else 5), 17, z + 5, 16 + 2 * i + n)
    if i in (0, 1, 2, 3, 4):
        marker(x + 6, 17, z - 3, 40 + i)
    if i in (5, 6, 7):
        marker(x - 6, 17, z - 3, 45 + i - 5)
    if i in (1, 3, 5):
        marker(x + 3, 17, z - 6, 50 + i // 2)
    if i == 4:
        marker(x + 3, 17, z - 6, 48)
    if i == 2:
        marker(x - 3, 17, z - 6, 49)
    if i == 6:
        marker(x + 3, 17, z - 6, 54)
    if i == 0:
        marker(x, 17, z - 4, 55)
        marker(0, 0, 6, 56)
        marker(0, 16, 6, 57)
        for h in range(1, 16):
            put(0, h, 6, "air")
            for a in (-1, 1):
                put(
                    a,
                    h,
                    6,
                    "pearlescent_froglight" if h % 4 == 0 else "stripped_spruce_log",
                )
        for a in range(-2, 3):
            for b in range(4, 11):
                for h in range(1, 4):
                    put(a, h, b, "air")
        for a in range(-4, 5):
            for b in range(5, 11):
                put(a, 0, b, "mossy_stone_bricks")
        marker(0, 0, 6, 56)
    if i == 8:
        marker(x, 17, z, 53)
        for a, b in disc(5):
            put(x + a, 9, z + b, "spruce_planks")
            if math.hypot(a, b) > 4:
                put(x + a, 10, z + b, "oak_fence")
        marker(x, 10, z, 58)
        marker(x + 2, 10, z, 35)
        put(x - 2, 10, z, "shroomlight")
    if i == 7:
        marker(x + 4, 17, z - 6, 34)
for x, z in islands:
    for u, v in [(1, 0), (0, 1)]:
        if (x + 28 * u, z + 28 * v) not in islands:
            continue
        for t in range(10, 19):
            for offset in range(-2, 3):
                a = x + u * t + v * offset
                b = z + v * t + u * offset
                put(a, 16, b, "spruce_planks")
                if abs(offset) == 2:
                    for h in range(1, 1 + max(1, abs(14 - t) - 1)):
                        put(a, 16 + h, b, "oak_fence")
                    if t in (10, 18):
                        put(a, 20, b, "lantern")
                else:
                    for h in range(17, 21):
                        put(a, h, b, "air")
for k, (x, z) in enumerate([(14, 0), (-14, 0), (0, -14)]):
    marker(x, 16, z, 36 + k)
marker(-21, 17, -32, 39)
palette = []
blocks = []
for pos, (name, k, props) in grid.items():
    state = Compound(Name=String(name if ":" in name else "minecraft:" + name))
    if props:
        state["Properties"] = Compound({a: String(v) for a, v in props.items()})
    if state not in palette:
        palette.append(state)
    row = Compound(pos=List[Int](pos), state=Int(palette.index(state)))
    if k >= 0:
        row["nbt"] = Compound(id=String("starling:syl_post"), station=Int(k))
    blocks.append(row)
assert sorted(k for _, k, _ in grid.values() if k >= 0) == list(range(59))
File(
    dict(
        DataVersion=Int(3465),
        size=List[Int]([85, 70, 85]),
        palette=List[Compound](palette),
        blocks=List[Compound](blocks),
        entities=List[Compound](),
    )
).save(root / "structures/sylvarea.nbt", gzipped=True)
