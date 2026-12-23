"""Generate garden models. Positions in pixels, plant growth stages 0..3."""

from pathlib import Path
import json, math

base = Path("src/main/resources/assets/starling/models/block")
stone = "stone_bricks"
rim = "polished_andesite"
trim = "gold_block"
dark = "polished_deepslate"
wood = "stripped_dark_oak_log"
light = "sea_lantern"
emerald = "emerald_block"
water = "diamond_block"
moss = "moss_block"
green = "lime_wool"
copper = "cut_copper"
purple = "amethyst_block"


class Model:
    def __init__(self):
        self.textures = {}
        self.parts = []

    def box(self, x, y, z, w, h, d, material, angle=0, axis="z"):
        self.textures[material] = "minecraft:block/" + material
        part = {
            "from": [round(a, 3) for a in (x - w / 2, y, z - d / 2)],
            "to": [round(a, 3) for a in (x + w / 2, y + h, z + d / 2)],
            "faces": {
                s: {"texture": "#" + material}
                for s in ("up", "down", "north", "south", "west", "east")
            },
        }
        assert min(part["from"]) >= -16 and max(part["to"]) <= 32
        if angle:
            part["rotation"] = dict(
                origin=[round(x, 3), round(y + h / 2, 3), round(z, 3)],
                axis=axis,
                angle=angle,
            )
        self.parts.append(part)

    def gem(self, x, y, z, r, material):
        for k, v in enumerate((0.46, 1, 0.65, 0.3)):
            self.box(x, y + k * r * 0.43, z, r * v, r * 0.45, r * v, material, 45, "y")
        self.box(
            x - 0.08 * r,
            y + 0.45 * r,
            z - 0.55 * r,
            0.18 * r,
            0.35 * r,
            0.17 * r,
            light,
        )

    def save(self, name):
        self.textures["particle"] = next(iter(self.textures.values()))
        obj = dict(
            parent="minecraft:block/block",
            ambientocclusion=False,
            textures=self.textures,
            elements=self.parts,
        )
        if name.startswith("machine"):
            obj["display"] = {
                "gui": dict(
                    rotation=[30, 225, 0], translation=[0, 0, 0], scale=[0.61] * 3
                )
            }
        (base / (name + ".json")).write_text(
            json.dumps(obj, separators=(",", ":")) + "\n"
        )


def machine(i):
    m = Model()
    b = m.box
    b(8, 0, 8, 14, 2, 14, dark)
    b(8, 2, 8, 15, 1, 15, rim)
    for x in (2, 14):
        for z in (2, 14):
            b(x, 0, z, 3, 3.3, 3, stone)
            b(x, 3.3, z, 3.1, 0.55, 3.1, trim)
            if i in (0, 4, 5):
                b(x, 3.85, z, 2, 2 + i % 3, 2, ivory if i != 5 else dark)
                b(x, 5.85 + i % 3, z, 2.4, 0.55, 2.4, trim)
                m.gem(x, 6.4 + i % 3, z, 1.32, emerald if i != 5 else purple)
            elif i == 3:
                b(x, 3.85, z, 2, 6, 2, trim)
    if i == 0:
        for y, r, t in [
            (3, 10, stone),
            (4, 9, trim),
            (5, 8, wood),
            (6, 8, emerald),
            (7, 8, trim),
            (8, 7, light),
        ]:
            b(8, y, 8, r, 1, r, t)
        for s in (-1, 1):
            for k in range(3):
                b(8 + s * (6 - k), 4 + k, 8, 1, 2, 2, stone)
                b(8, 4 + k, 8 + s * (6 - k), 2, 2, 1, stone)
        m.gem(8, 9, 8, 4.2, emerald)
    elif i == 1:
        b(8, 3, 8, 12, 1, 12, water)
        for s in (-1, 1):
            b(8 + s * 6, 3, 8, 2, 3, 13, stone)
            b(8, 3, 8 + s * 6, 12, 3, 2, stone)
            b(8, 6, 8 + s * 6, 14, 0.5, 2, rim)
            b(8 + s * 6, 6, 8, 2, 0.5, 12, rim)
        for x, z, h in [(3, 12, 6), (13, 4, 4)]:
            b(x, 6, z, 3, h, 3, copper)
            for y in (6, 5 + h):
                b(x, y, z, 3.4, 0.75, 3.4, trim)
            s = 1 if x == 3 else -1
            b(x + 2 * s, 6 + h, z, 6, 2.5, 2.5, rim)
            b(x + 4 * s, 5 + h, z, 2.7, 3.5, 2.7, trim)
            b(x + 4 * s, 4, z, 1.8, h + 1, 1.8, water)
        for x in [5, 8, 11]:
            b(x, 4, 8, 0.75, 0.2, 3, light)
    elif i == 2:
        b(8, 3, 10, 12, 6, 9, wood)
        b(8, 9, 10, 11, 2, 8, "dark_prismarine")
        for x in (3, 8, 13):
            b(x, 3, 10, 1, 8.35, 9.3, trim)
            b(x, 6.3, 4, 2, 2, 2, trim, 45)
        for s in (-1, 1):
            b(8 + s * 6, 5, 10, 2.5, 6, 6, dark, 45, "x")
            b(8 + s * 6.4, 6, 10, 2.5, 4, 4, trim, 45, "x")
            b(8 + s * 6.7, 7, 10, 2.5, 2, 2, emerald)
        b(8, 5.5, 4, 14, 1.8, 2, rim)
        for x in (2, 5, 8, 11, 14):
            b(x, 2.8, 2.5, 1.28, 4.4, 1.55, trim, 45, "x")
            b(x, 2.4, 0.9, 1.1, 1.4, 1.3, ivory)
    elif i == 3:
        b(8, 3, 8, 12, 6, 12, wood)
        b(8, 9, 8, 12.5, 3, 12.5, "dark_prismarine")
        b(8, 12, 8, 10, 1, 10, moss)
        for y in (4, 8, 11.3):
            b(8, y, 8, 13, 0.75, 13, trim)
        for x in (3, 13):
            b(x, 8.85, 8, 1.25, 4, 13, trim)
        b(8, 7, 1.4, 3.8, 3.8, 1.3, trim, 45)
        b(8, 7.6, 0.68, 2.5, 2.5, 0.4, emerald, 45)
        for x, z in [(6, 6), (8, 10), (10, 8)]:
            b(x, 13, z, 2, 1, 3, green, 45, "y")
    elif i == 4:
        for y, r, t in [
            (3, 10, stone),
            (4, 9, trim),
            (5, 7, light),
            (12, 7, light),
            (13, 9, trim),
            (14, 7, "dark_prismarine"),
        ]:
            b(8, y, 8, r, 1, r, t)
        for j in range(6):
            w = 2 + abs(2.5 - j) * 1.5
            b(8, 6 + j, 8, w, 1, w, emerald if j in (2, 3) else water, 45, "y")
        for s in (-1, 1):
            b(8 + 4 * s, 5, 8, 0.8, 8, 0.8, trim)
        m.gem(8, 15, 8, 0.57, emerald)
    else:
        for y, w, t in [(3, 10, dark), (4, 9, trim), (5, 8, water), (6, 6, light)]:
            b(8, y, 8, w, 1, w, t)
        m.gem(8, 8, 8, 4.5, purple)
        for j in range(8):
            a = j * math.pi / 4
            b(
                8 + 4.3 * math.cos(a),
                11.5 + 1.6 * math.cos(a),
                8 + 4.3 * math.sin(a),
                0.6,
                0.6,
                3.4 if j % 4 == 0 else 0.7,
                "magenta_wool",
            )
        for s in (-1, 1):
            b(8, 11.5, 8 + s * 4.3, 3.8, 0.55, 0.55, purple)
    m.save(f"machine_{i}")


ivory = "quartz_block_side"


def plant(i, age):
    m = Model()
    b = m.box
    scale = [0.25, 0.48, 0.73, 1][age]
    flower = [
        "yellow_wool",
        "blue_wool",
        ivory,
        "purple_wool",
        "orange_wool",
        "pink_wool",
        "stripped_oak_log",
        water,
        water,
        "magenta_wool",
    ][i]
    clusters = [(8, 8), (4, 5), (12, 10)] if i in (0, 1, 2, 3, 4, 5) else [(8, 8)]
    if i == 0:
        clusters.extend([(11, 4), (5, 12)])
    for n, (x, z) in enumerate(clusters):
        h = (12 - n * 1.35) * scale
        if i in (4, 7):
            h *= 0.44
        if i == 3:
            h *= 0.66
        if i == 6:
            h *= 0.72
        if i in (8, 9):
            h *= 0.92
        if age >= 2 and i in (1, 2, 4, 5, 6, 8, 9):
            for s in (-1, 1):
                b(
                    x,
                    h * 0.44,
                    z + s * scale,
                    2.1,
                    3.8 * scale,
                    1.3,
                    green if s > 0 else moss,
                    45 * s,
                    "x",
                )
        b(
            x,
            0,
            z,
            1.6 if i in (3, 8) else 0.85,
            h,
            1.5 if i in (3, 8) else 0.85,
            ivory if i == 3 else wood if i == 8 else moss,
        )
        for s in (-1, 1):
            if i != 3:
                b(
                    x + s * 1.2,
                    h * 0.2,
                    z,
                    1.15,
                    3 * scale + 1,
                    1.3,
                    green if s > 0 else moss,
                    -45 * s,
                )
        if age == 0:
            continue
        k = scale
        col = flower if age >= 2 else green
        if i == 0:
            b(x, h - 2 * k, z, 1.5, 5 * k, 1.6, col)
            for s in (-1, 1):
                b(
                    x + s,
                    h - 0.55 * k,
                    z,
                    1.05,
                    3 * k,
                    1.3,
                    trim if age == 3 else col,
                    -22.5 * s,
                )
        elif i == 1:
            b(x, h - 2, z, 4, 2, 4, moss)
            b(x, h - 4, z, 3.7, 2.4, 3.6, "green_wool")
            b(x, h - 3, z + 2, 1.6, 1.8, 1.6, "blue_wool")
            for a in range(3):
                b(
                    x + a - 1,
                    h - 2 + a % 2,
                    z - 2,
                    1.5,
                    1.55,
                    1.6,
                    col if a != 1 else water,
                    45,
                )
                b(x + a - 1, h - 0.9 + a % 2, z - 2.85, 0.5, 0.5, 0.38, light)
        elif i in (2, 5, 7):
            r = 2 if i != 7 else 4
            for a in range(r * 2):
                angle = a * math.pi / r
                dx, dz = math.cos(angle), math.sin(angle)
                b(
                    x + dx * r * k,
                    h - 0.7,
                    z + dz * r * k,
                    1.6,
                    3 * k,
                    1.6,
                    col,
                    45 if a % 2 else -45,
                )
                if i == 7:
                    b(x + dx * 4, 1, z + dz * 4, 3, 0.6, 3, moss)
            m.gem(
                x,
                h,
                z,
                r * 0.8,
                trim if i == 2 else "magenta_wool" if i == 5 else light,
            )
        elif i == 3:
            b(x, h - 1, z, 5 * k, 2 * k, 5 * k, col)
            b(x, h - 1 + 2 * k, z, 3 * k, 1.45 * k, 3 * k, purple)
            for s in (-1, 1):
                b(x + s * k, h - 1 + k, z - 2.51 * k, 0.8, 0.8, 0.2, ivory)
        elif i == 4:
            b(x, 0, z, 2.4, h, 2.6, col, -22.5)
            b(x + 1, h - 2, z, 3.1, 2.5, 3, trim if age == 3 else col)
            for s in (-1, 1):
                b(x + 1 + s, h, z, 1, 4 * k, 1.5, green, 22.5 * s)
        elif i == 6:
            b(x, 2 * k, z, 5 * k, 6 * k, 4 * k, col)
            for s in (-1, 1):
                b(x + s * k, 5 * k, z - 2 * k, 0.77, 1, 0.32, wood)
                b(x + s * 2 * k, 0, z, 1.45, 3.4 * k, 1.5, col, 22.5 * s)
                b(x + s * 2 * k, h - 1, z, 2.7, 6 * k, 2.9, green, -45 * s)
            b(x, 3.4 * k, z - 2 * k, 1, 0.6, 0.35, wood)
        else:
            for j in range(5):
                a = 2 * math.pi * j / 5
                u, v = x + 4 * k * math.cos(a), z + 4 * k * math.sin(a)
                b((x + u) / 2, h - 2, (z + v) / 2, 4.6 * k, 2, 4.6 * k, moss)
                b(u, h - 1, v, 3, 2, 3, green if i == 9 else "cyan_wool")
                m.gem(u, max(0.2, h - 6) if i == 9 else h + 1, v, 2.52 * k, col)
            m.gem(x, h, z, 3 * k, col)
    m.save(f"syl_plant_{i}_{age}")


if __name__ == "__main__":
    for i in range(6):
        machine(i)
    for i in range(10):
        for age in range(4):
            plant(i, age)
