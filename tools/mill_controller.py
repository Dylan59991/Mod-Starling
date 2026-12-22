"""Rebuild the placed controller. UV rectangles use pixels of the existing 256px item."""
import json
from pathlib import Path

assets = Path(__file__).resolve().parents[1] / "src/main/resources/assets/starling"
elements = []
# The icon is painted in perspective. Sample single materials, not the entire picture.
oak = (54, 121, 71, 156)
oak_dark = (145, 123, 162, 157)
plum = (167, 95, 181, 154)
beam = (64, 57, 149, 73)
steel = (29, 57, 55, 84)
rim = (165, 50, 187, 58)
iron = (186, 58, 197, 86)
bolt = (33, 63, 49, 78)
gold = (124, 17, 142, 28)
shine = (119, 40, 139, 49)
bronze = (117, 30, 144, 37)
shadow = (220, 135, 227, 148)
crystal = (97, 128, 110, 140)
bezel = (117, 18, 124, 26)
sail = (123, 42, 131, 50)


def box(start, end, material, *, rotate=None, **faces):
    part = {"from": start, "to": end}
    if rotate:
        axis, center = rotate
        part["rotation"] = dict(axis=axis, origin=center, angle=45)
    part["faces"] = {}
    for side in ("north", "south", "west", "east", "up", "down"):
        rect = faces.get(side, material)
        if rect:
            part["faces"][side] = dict(uv=[v / 16 for v in rect], texture="#icon")
            if rect == crystal:
                part["faces"][side]["forge_data"] = {"block_light": 15}
    elements.append(part)


# Recessed planks with a dark seam between each pair.
box([1.92, 1, 1.92], [14.08, 13.5, 14.08], shadow)
for i in range(5):
    a = round(2.5 + 2.2 * i, 2)
    b = round(a + 2.14, 2)
    wood = (oak, oak_dark, oak, oak_dark, oak)[i]
    box([a, 1.3, 1.78], [b, 13.2, 14.22], wood, north=(144, 121, 160, 148) if i % 2 else (54, 118, 69, 142), up=None, down=None)
    box([1.78, 1.3, a], [14.22, 13.25, b], wood, north=None, south=None, down=None)
    box([a, 13.46, 2.6], [b, 14, 13.4], wood, down=None)

# Plum rails, steel shoes and raised brass rivets on each outside face.
for x in (0.9, 13.4):
    for z in (0.9, 13.4):
        box([x, 1.4, z], [x + 1.7, 13, z + 1.7], plum, up=None, down=None)
for y in (0.45, 12.35):
    for a in (0.95, 13.35):
        box([1.5, y, a], [14.5, y + 1.6, a + 1.7], beam, east=None, west=None)
        box([a, y, 1.5], [a + 1.7, y + 1.6, 14.5], beam, north=None, south=None)
    for x in (0.5, 12.7):
        for z in (0.5, 12.7):
            box([x, y - 0.45, z], [x + 2.8, y + 2.05, z + 2.8], iron,
                north=steel, south=steel, east=steel, west=steel, up=rim)
            zz = 0.2 if z < 8 else 15.46
            xx = 0.2 if x < 8 else 15.46
            box([x + 0.92, y + 0.33, zz], [x + 1.88, y + 1.27, zz + 0.34],
                gold, north=bolt, south=bolt, up=shine)
            box([xx, y + 0.33, z + 0.92], [xx + 0.34, y + 1.27, z + 1.88],
                gold, east=bolt, west=bolt, up=shine)


# A pair of overlapping squares creates an eight-point collar. Offset the end
# faces slightly to avoid coplanar faces. Axles run along X, Y and Z.
center = [8, 7.25, 8]


def collar(axis, lo, hi, radius, metal, **faces):
    index = "xyz".index(axis)
    for turn in (False, True):
        start = [v - radius for v in center]
        end = [v + radius for v in center]
        start[index] = lo + (0.02 if turn else 0)
        end[index] = hi - (0.02 if turn else 0)
        box(start, end, metal, rotate=(axis, center) if turn else None, **faces)


collar("y", 13.98, 14.66, 2.25, gold, up=shine)
collar("y", 14.65, 15.38, 1, bronze)
collar("y", 15.36, 16, 1.23, gold, up=shine)
for lo, hi in ((1.24, 1.82), (14.18, 14.76)):
    collar("x", lo, hi, 2.64, bronze, up=gold)
for lo, hi in ((0.37, 1.26), (14.74, 15.63)):
    collar("x", lo, hi, 1.97, gold, up=shine)
for lo, hi in ((0.33, 0.42), (15.58, 15.67)):
    collar("x", lo, hi, 1.12, shadow)
for x in (1.38, 14.18):
    for z in (5.9, 8.15):
        box([x, 10.77, z], [x + 0.44, 11.88, z + 1.95], gold, up=shine)
collar("z", 14.2, 14.82, 2.42, bronze)
collar("z", 14.81, 15.54, 1.68, gold, south=bolt)

# Four openwork sails in a common plane, each with six real openings.
rotor = ("z", center)
for horizontal in (False, True):
    for sign in (-1, 1):
        def rail(u, v, w, h, near, far, metal):
            a, b = sorted((sign * v, sign * (v + h)))
            x1, y1, x2, y2 = (a, u, b, u + w) if horizontal else (u, a, u + w, b)
            box([round(8 + x1, 3), round(7.25 + y1, 3), near],
                [round(8 + x2, 3), round(7.25 + y2, 3), far],
                metal, rotate=rotor, north=sail if metal == gold else metal, up=shine)

        rail(-0.41, 0.6, 0.82, 1.17, 0.94, 1.62, bronze)
        for u in (-1.38, -0.215, 0.95):
            rail(u, 1.64, 0.43, 4.12, 0.53, 1.23, gold)
        for v in (1.64, 2.87, 4.10, 5.33):
            rail(-1.38, v, 2.76, 0.43, 0.49, 1.26, gold)

box([7.24, 2, 1.39], [8.76, 6.4, 1.8], bronze, north=gold)
collar("z", 0.28, 1.87, 1.05, bronze, north=bezel)
box([7.31, 6.56, 0.08], [8.69, 7.94, 0.31], crystal, rotate=rotor)
# One element per line keeps the generated file diffable by component.
model = {
    "parent": "minecraft:block/block",
    "textures": {"icon": "starling:item/windmill", "particle": "starling:block/windmill"},
}
parts = ",\n    ".join(json.dumps(element, separators=(",", ":")) for element in elements)
output = json.dumps(model, indent=2)[:-2] + ',\n  "elements": [\n    ' + parts + '\n  ]\n}\n'
(assets / "models/block/windmill.json").write_text(output)
