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
gold = "gold_block"
ivory = "smooth_quartz"
wood = "dark_oak_wood"
teal = "dark_prismarine"
lamp = "ochre_froglight"
leaf = "azalea_leaves"
directions = [(1, 0), (-1, 0), (0, 1), (0, -1)]
corners = [(1, 1), (1, -1), (-1, 1), (-1, -1)]


def foliage(x, y, z, flowers=False):
    put(x, y, z, "flowering_azalea_leaves" if flowers else leaf, persistent="true")


def strand(x, y, z, n):
    for t in range(n):
        foliage(x, y - t, z, t > n // 2)
    if n >= 5:
        put(x, y - n, z, "amethyst_cluster", facing="down")


def chandelier(x, y, z, n):
    for t in range(n):
        put(x, y - t, z, "chain")
    put(x, y - n, z, "lantern", hanging="true")


def crown(x, y, z, r):
    r = min(r, 42 - abs(x), 42 - abs(z))
    for a, b in disc(r):
        d = math.hypot(a, b)
        base = y + int((r - d) * 0.37)
        for t in range(-1, int((r - d) * 0.47) + 1):
            foliage(x + a, base + t, z + b, rng.random() < 0.12)
        if d > r - 1 and rng.random() < 0.27:
            strand(x + a, base - 2, z + b, rng.randint(2, 7))


def bough(x, y, z, dx, dy, dz, radius):
    steps = max(abs(dx), abs(dy), abs(dz))
    for t in range(steps + 1):
        radius_t = max(1, round(radius * (1 - 0.6 * t / steps)))
        for a, b in disc(radius_t):
            put(
                x + a + round(dx * t / steps),
                y + round(dy * t / steps),
                z + b + round(dz * t / steps),
                wood,
            )
            put(
                x + a + round(dx * t / steps),
                y + round(dy * t / steps) - 1,
                z + b + round(dz * t / steps),
                wood,
            )


def trunk(x, z, i):
    for y in range(-10, 16):
        for a, b in disc((5 if not i else 3) + int(y < 3)):
            put(x + a, y, z + b, rng.choice([wood, wood, "dark_oak_log", "spruce_log"]))
    for u, v in directions + corners:
        bough(x, 9, z, u * 9, -11, v * 9, 2)
        bough(x, 7, z, u * 8, 8, v * 8, 2)
    # Paires de troncs décalés. La cime laisse un puits de lumière au palais.
    for s in ((-1, 1) if not i else ((-1,) if i % 2 else (1,))):
        bx, bz = 8 * s, -8
        top = (44 if not i else [31, 27, 34, 25, 32, 28, 30, 26][i - 1]) + s * 2
        bough(x + bx, 14, z + bz, 0, top - 14, 0, 2)
        for dx, dz in ((4 * s, 0), (-4 * s, 2), (0, -4), (0, 4)):
            bough(x + bx, top - 5, z + bz, dx, 6, dz, 2)
            crown(x + bx + dx, top + 2, z + bz + dz, 5 if not i else 3)
        crown(x + bx, top + 5, z + bz, 5)
        chandelier(x + bx - 3 * s, top - 1, z + bz + 3, 4)
        for h in range(19, top - 3):
            ang = h * 0.54
            foliage(
                x + bx + round(2 * math.cos(ang)),
                h,
                z + bz + round(2 * math.sin(ang)),
                h % 3 == 0,
            )


def pinnacle(x, y, z, h, roof):
    for j in range(h):
        for a, b in disc(1):
            put(
                x + a,
                y + j,
                z + b,
                (
                    gold
                    if j in (0, h - 2)
                    else lamp if j in (2, h - 1) else "quartz_pillar"
                ),
            )
    for t in range(5):
        for a, b in disc([2, 1, 1, 0, 0][t]):
            put(x + a, y + h + t, z + b, gold if t in (0, 4) else roof)
    put(x, y + h + 5, z, "end_rod")


def pavilion(x, z, i):
    # La salle centrale, le temple, la bibliothèque et les échoppes ont des hauteurs et travées propres.
    h = [11, 6, 5, 8, 7, 5, 5, 4, 8][i]
    r = 6 if not i else 4
    roof = [
        teal,
        "warped_planks",
        "deepslate_tiles",
        "oxidized_copper",
        teal,
        "deepslate_tiles",
        "oxidized_copper",
        "purpur_block",
        teal,
    ][i]
    glass = [
        "cyan",
        "light_blue",
        "orange",
        "lime",
        "yellow",
        "blue",
        "lime",
        "purple",
        "cyan",
    ][i] + "_stained_glass"
    for u, v in directions:
        for a in range(-r + 1, r):
            for t in range(1, h + 1):
                d = abs(a)
                if d <= 1 and t < h - d:
                    continue
                if i in (6, 7) and d == 3 and 1 < t < h:
                    continue
                block = ivory if d <= 2 else glass
                if t in (1, h) or d == 2 and t == h - 2:
                    block = gold if d == 2 else ivory
                elif d == 2:
                    block = "quartz_pillar"
                elif t == h - 1 - d and d <= 1:
                    block = lamp
                elif d >= 3 and (t == h - 1 or t == 2):
                    block = lamp
                elif d == 4:
                    block = gold if t % 4 == 0 else ivory
                put(x + u * r + v * a, 16 + t, z + v * r + u * a, block)
        # Gâbles saillants au-dessus des quatre entrées
        for a in range(-3, 4):
            for t in range(4 - abs(a)):
                put(
                    x + u * (r + 1) + v * a,
                    16 + h + t,
                    z + v * (r + 1) + u * a,
                    gold if t == 3 - abs(a) else lamp if not a else teal,
                )
        for side in (-1, 1):
            chandelier(
                x + u * (r + 1) + v * side * 2,
                15 + h,
                z + v * (r + 1) + u * side * 2,
                2,
            )
    for t in range(r + 4):
        size = max(0, r + 1 - t)
        for a in range(-size, size + 1):
            for b in range(-size, size + 1):
                if max(abs(a), abs(b)) < size - 1:
                    continue
                put(
                    x + a,
                    17 + h + t,
                    z + b,
                    gold if t == r + 2 or abs(a) == abs(b) else roof,
                )
    put(x, 21 + h + r, z, "end_rod")
    for j, (u, v) in enumerate(corners):
        for t in range(1, h + 1):
            put(
                x + u * r,
                16 + t,
                z + v * r,
                (
                    gold
                    if t in (1, h)
                    else "quartz_pillar" if i in (0, 3, 8) else "stripped_dark_oak_log"
                ),
            )
        if not i or (i in (1, 3, 4, 5, 8) and j == i % 4):
            pinnacle(x + u * r, 16 + h, z + v * r, 9 if not i else 5, roof)
        for t in range(1, 4):
            foliage(x + u * (r + 1), 16 + t, z + v * r, t == 3)
        for t in range(1, 4 if i == 4 else 2):
            put(
                x + u * (r - 1),
                16 + t,
                z + v * (r - 1),
                [
                    "chiseled_quartz_block",
                    "fletching_table",
                    "blast_furnace",
                    "cartography_table",
                    "bookshelf",
                    "smithing_table",
                    "hay_block",
                    "loom",
                    "chiseled_deepslate",
                ][i],
            )
        put(x + u * (r - 1), 20 if i == 4 else 18, z + v * (r - 1), "lantern")
    if not i:
        for t in range(12):
            for a, b in disc(4):
                if math.hypot(a, b) > 2.7:
                    put(
                        x + a,
                        31 + t,
                        z + b,
                        (
                            gold
                            if t in (1, 11)
                            else (
                                ivory
                                if a * b == 0 or abs(a) == abs(b)
                                else lamp if t in (4, 9) else glass
                            )
                        ),
                    )
        for t in range(12):
            for a, b in disc(max(0, 5 - t // 2)):
                put(
                    x + a,
                    43 + t,
                    z + b,
                    gold if t in (0, 11) or abs(a) == abs(b) else teal,
                )
        for t in range(3):
            put(x, 55 + t, z, "end_rod")
    if i in (2, 6, 7):
        for u, v in ((1, 0), (-1, 0)):
            for a in range(-2, 3):
                for b in range(3):
                    put(
                        x + u * (7 + b),
                        21 - b // 2,
                        z + a,
                        [
                            "white_wool",
                            (
                                "cyan_wool"
                                if i == 6
                                else "purple_wool" if i == 7 else "orange_wool"
                            ),
                        ][a % 2],
                    )
                if abs(a) == 2:
                    for t in range(17, 21):
                        put(x + u * 9, t, z + a, "spruce_fence")


for i, (x, z) in enumerate(islands):
    trunk(x, z, i)
    for a, b in disc(12):
        r = math.hypot(a, b)
        for h in range(17, 23):
            if abs(a) < 7 or abs(b) < 6:
                put(x + a, h, z + b, "air")
        put(
            x + a,
            15,
            z + b,
            wood if r < 11 else gold if abs(a * b) < 26 else "stripped_spruce_log",
        )
        put(
            x + a,
            16,
            z + b,
            (
                ivory
                if r >= 11 or min(abs(a), abs(b)) == 2 or 7 < r <= 8
                else (
                    "stripped_birch_wood"
                    if r < 4
                    else "spruce_planks" if r > 9 else "oak_planks"
                )
            ),
        )
        if r >= 11 and min(abs(a), abs(b)) > 2:
            if min(abs(a), abs(b)) in (3, 7):
                put(x + a, 17, z + b, "chiseled_quartz_block")
                put(x + a, 18, z + b, "lantern")
            else:
                foliage(x + a, 17, z + b, True)
            if rng.random() < 0.53:
                strand(x + a, 14, z + b, rng.randint(3, 10))
            if abs(a) == abs(b):
                chandelier(x + a, 14, z + b, 4)
    pavilion(x, z, i)
    # Cascades confinées en verre bleu et écume, sans propagation dans les mondes.
    if i in (0, 3, 6, 8):
        for t in range(3):
            for y in range(16):
                put(
                    x - 11 + t,
                    y,
                    z + 6,
                    (
                        "sea_lantern"
                        if y == 0
                        else (
                            "light_blue_stained_glass"
                            if t != 1
                            else "cyan_stained_glass"
                        )
                    ),
                )
        for a, b in disc(3):
            put(x - 10 + a, -1, z + 6 + b, "mossy_cobblestone")
            if a * a + b * b <= 4:
                put(x - 10 + a, 0, z + 6 + b, "blue_stained_glass")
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
            for h in range(10, 14):
                put(x + a, h, z + b, "air")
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
                put(
                    a,
                    16,
                    b,
                    (
                        "stripped_spruce_log"
                        if abs(offset) == 2
                        else "birch_planks" if offset == 0 else "oak_planks"
                    ),
                )
                if abs(offset) == 2:
                    for h in range(17, 18 + max(0, abs(14 - t) - 2)):
                        put(
                            a,
                            h,
                            b,
                            "dark_oak_fence",
                            **(
                                {"east": "true", "west": "true"}
                                if u
                                else {"north": "true", "south": "true"}
                            ),
                        )
                    if t in (10, 18):
                        put(a, 20, b, gold)
                        put(a, 21, b, "lantern")
                    if t % 2 == 0:
                        strand(a, 15, b, 3)
                else:
                    for h in range(17, 22):
                        put(a, h, b, "air")
for k, (x, z) in enumerate([(14, 0), (-14, 0), (0, -14)]):
    marker(x, 16, z, 36 + k)
marker(-21, 17, -32, 39)
# Keep the approach clear on every side of a station.
for (a, h, b), (_, k, _) in list(grid.items()):
    if k >= 0:
        for step in (1, 2):
            assert grid.get((a, h + step, b), ("", -1, {}))[1] < 0
            put(a - 42, h - 10 + step, b - 42, "air")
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
