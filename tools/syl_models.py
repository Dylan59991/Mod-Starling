"""Generate structure marker blocks, then run the shared 3D model generator."""

import subprocess

from pathlib import Path
import json

base = Path("src/main/resources/assets/starling")


def write(path, o):
    p = base / (path + ".json")
    p.write_text(json.dumps(o, ensure_ascii=False, separators=(",", ":")) + "\n")


lang = {}


def boxes(parts):
    textures = {}
    elements = []
    for x, y, z, w, h, d, m in parts:
        textures[m] = "minecraft:block/" + m
        elements.append(
            dict(
                **{"from": [x, y, z]},
                to=[x + w, y + h, z + d],
                faces={
                    k: {"texture": "#" + m}
                    for k in ("east", "west", "up", "down", "north", "south")
                },
            )
        )
    textures["particle"] = next(iter(textures.values()))
    return dict(parent="minecraft:block/block", textures=textures, elements=elements)


def model(id, title, parts, block=False, item=True):
    if block:
        write(
            "blockstates/" + id, {"variants": {"": {"model": "starling:block/" + id}}}
        )
        write("models/block/" + id, boxes(parts))
        lang["block.starling." + id] = title
    if item:
        write(
            "models/item/" + id,
            {"parent": "starling:block/" + id} if block else boxes(parts),
        )
        lang["item.starling." + id] = title


gold = "gold_block"
wood = "dark_oak_planks"
light = "sea_lantern"
g = "emerald_block"
purple = "amethyst_block"
iron = "iron_block"
blue = "diamond_block"
def chest(c):
    return (
        [
            (1, 1, 2, 14, 8, 12, wood),
            (1, 8, 2, 14, 2, 12, gold),
            (1, 10, 2, 14, 3, 12, c),
            (2, 13, 3, 12, 1, 10, c),
            (6, 7, 0, 4, 4, 2, gold),
            (7, 8, 0, 2, 2, 1, c),
        ]
        + [(x, 0, 1, 2, 14, 14, gold) for x in (2, 12)]
        + [(4, 2, 1, 8, 5, 14, c)]
    )


for i, n in enumerate(
    ["elfique", "enchanté", "lunaire", "ancestral", "royal", "secret de Sylvarëa"]
):
    model(
        "syl_cache_" + str(i),
        "Coffre " + n,
        chest([g, blue, purple, "oxidized_copper", gold, "crying_obsidian"][i]),
        True,
        False,
    )
for id, n, c in [
    ("syl_post", "Sceau des Cimes", g),
    ("syl_rune", "Rune de quête", light),
]:
    model(
        id,
        n,
        [
            (0, 0, 0, 16, 15, 16, "dark_prismarine"),
            (0, 15, 0, 16, 1, 16, gold),
            (1, 15, 1, 14, 1, 14, c),
            (4, 15, 4, 8, 1, 8, gold),
            (5, 15, 5, 6, 1, 6, purple),
        ],
        True,
        False,
    )

subprocess.run(["node", "tools/starling_models.cjs"], check=True)
