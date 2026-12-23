"""Block and item models for Forge 1.20.1. Uses existing textures unchanged."""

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
colors = [
    "calcite",
    "lapis_block",
    purple,
    gold,
    "redstone_block",
    blue,
    g,
    "pumpkin_side",
]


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
    "Commune Rare Épique Légendaire Mythique Divine Noël Halloween".split()
):
    model("crate_" + str(i), "Caisse " + n, chest(colors[i]))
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
names = [
    "Lit royal elfique",
    "Table d’alchimie",
    "Bibliothèque magique",
    "Fauteuil ancestral",
    "Fontaine de mana",
    "Lustre de cristaux",
    "Jardinière enchantée",
    "Mannequin d’armure",
    "Présentoir d’armes",
    "Portrait de la reine",
    "Aquarium spirituel",
    "Nid de dragon",
    "Coffre personnel runique",
    "Portail domestique",
    "Statue du gardien",
]
for i, n in enumerate(names):
    legs = [(x, 0, z, 2, 8, 2, wood) for x in (2, 12) for z in (2, 12)]
    baseplate = [(1, 0, 1, 14, 2, 14, wood), (2, 2, 2, 12, 1, 12, gold)]
    plank = [(0, 7, 0, 16, 2, 16, wood)]
    parts = [
        legs
        + [
            (0, 6, 0, 16, 3, 16, g),
            (0, 9, 10, 16, 2, 6, "white_wool"),
            (0, 6, 14, 16, 9, 2, gold),
        ],
        legs
        + plank
        + [
            (2, 9, 3, 4, 5, 4, purple),
            (10, 9, 7, 4, 4, 4, blue),
            (7, 9, 2, 2, 7, 2, light),
        ],
        [
            (0, 0, 5, 16, 16, 9, "bookshelf"),
            (0, 14, 4, 16, 2, 11, gold),
            (0, 0, 4, 16, 2, 11, wood),
        ],
        legs
        + [(1, 6, 2, 14, 2, 12, "lime_wool"), (1, 8, 12, 14, 8, 2, wood)]
        + [(x, 7, 2, 2, 4, 12, gold) for x in (0, 14)],
        baseplate
        + [
            (3, 3, 3, 10, 2, 10, blue),
            (6, 5, 6, 4, 9, 4, blue),
            (5, 11, 5, 6, 2, 6, light),
        ],
        [
            (7, 6, 7, 2, 10, 2, gold),
            (1, 6, 7, 14, 2, 2, gold),
            (7, 6, 1, 2, 2, 14, gold),
        ]
        + [(x, 2, z, 3, 5, 3, light) for x, z in [(1, 6), (12, 6), (6, 1), (6, 12)]],
        baseplate
        + [
            (1, 3, 2, 14, 5, 12, "terracotta"),
            (2, 8, 3, 12, 6, 10, "flowering_azalea_leaves"),
        ],
        baseplate
        + [
            (7, 3, 7, 2, 12, 2, wood),
            (2, 10, 7, 12, 2, 2, gold),
            (5, 12, 6, 6, 4, 4, iron),
        ],
        baseplate
        + [
            (3, 3, 7, 2, 12, 2, wood),
            (11, 3, 7, 2, 12, 2, wood),
            (2, 9, 6, 12, 2, 1, iron),
            (11, 6, 6, 1, 8, 1, gold),
        ],
        [
            (1, 0, 8, 14, 16, 2, gold),
            (2, 1, 7, 12, 14, 1, "dark_prismarine"),
            (5, 4, 6, 6, 7, 1, "birch_planks"),
            (4, 11, 6, 8, 2, 1, gold),
        ],
        baseplate
        + [
            (1, 3, 1, 14, 10, 14, "light_blue_stained_glass"),
            (5, 6, 4, 6, 3, 3, "orange_wool"),
            (1, 13, 1, 14, 2, 14, wood),
        ],
        baseplate
        + [
            (1, 3, 1, 14, 3, 14, "hay_block_side"),
            (4, 6, 4, 8, 7, 8, "crying_obsidian"),
            (6, 13, 6, 4, 2, 4, purple),
        ],
        chest(g),
        [
            (1, 0, 5, 14, 16, 6, "obsidian"),
            (3, 1, 4, 10, 14, 8, "crying_obsidian"),
            (6, 13, 3, 4, 3, 10, blue),
        ],
        baseplate
        + [
            (4, 3, 4, 8, 8, 8, "stone_bricks"),
            (5, 11, 5, 6, 5, 6, "chiseled_stone_bricks"),
            (4, 12, 4, 8, 1, 1, g),
        ],
    ][i]
    model("syl_decor_" + str(i), n, parts, True)
    path = (
        Path("src/main/resources/data/starling/loot_tables/blocks")
        / f"syl_decor_{i}.json"
    )
    path.parent.mkdir(exist_ok=True, parents=True)
    path.write_text(
        json.dumps(
            {
                "type": "minecraft:block",
                "pools": [
                    {
                        "rolls": 1,
                        "entries": [
                            {
                                "type": "minecraft:item",
                                "name": f"starling:syl_decor_{i}",
                            }
                        ],
                        "conditions": [{"condition": "minecraft:survives_explosion"}],
                    }
                ],
            }
        )
        + "\n"
    )
items = dict(
    mana_crystal="Cristal de mana",
    nature_rune="Rune de la nature",
    syl_focus="Sceptre des Cimes",
    spell_book="Grimoire vierge",
    catalyst="Catalyseur",
    enchanted_flour="Farine enchantée",
    mana_berry="Baie de mana",
    syl_essence="Essence naturelle",
    spirit_powder="Poudre magique",
    ancestral_food="Nourriture ancestrale",
    magic_crystal="Cristal magique",
    mandrake="Mandragore",
    eternal_essence="Essence légendaire",
    mithril_fragment="Fragment de mithril",
    dragon_fruit="Fruit du dragon",
    syl_whistle="Sifflet des Cimes",
)
for prefix, names in [
    (
        "rune",
        [
            "élémentaire",
            "de forme",
            "de puissance",
            "de portée",
            "de durée",
            "de contrôle",
        ],
    ),
    (
        "gear",
        [
            "Selle elfique",
            "Armure céleste",
            "Harnais magique",
            "Cristal d’endurance",
            "Parure solaire",
        ],
    ),
    (
        "mount",
        [
            "aigle",
            "hibou",
            "cerf céleste",
            "griffon",
            "dragon lunaire",
            "dragon sylvestre",
            "phénix",
            "dragon céleste",
        ],
    ),
    (
        "machine",
        [
            "Générateur de Sylve",
            "Irrigateur runique",
            "Récolteur elfique",
            "Coffre végétal",
            "Accélérateur de croissance",
            "Autel de mutation",
        ],
    ),
]:
    for i, n in enumerate(names):
        items[prefix + "_" + str(i)] = (
            "Rune " if prefix == "rune" else "Œuf • " if prefix == "mount" else ""
        ) + n
for i, (id, n) in enumerate(items.items()):
    c = [
        blue,
        g,
        gold,
        purple,
        "redstone_block",
        "calcite",
        "lapis_block",
        "oxidized_copper",
    ][i % 8]
    if id.startswith("mount_"):
        parts = [
            (4, 1, 4, 8, 2, 8, gold),
            (3, 3, 3, 10, 6, 10, c),
            (4, 9, 4, 8, 3, 8, c),
            (6, 12, 6, 4, 2, 4, c),
            (3, 5, 3, 10, 1, 10, gold),
            (7, 5, 2, 2, 3, 1, light),
        ]
    elif id.startswith("machine_"):
        parts = [
            (1, 0, 1, 14, 3, 14, wood),
            (2, 3, 2, 12, 8, 12, c),
            (1, 11, 1, 14, 2, 14, gold),
            (5, 13, 5, 6, 3, 6, light),
            (5, 4, 1, 6, 6, 1, wood),
            (6, 5, 0, 4, 4, 1, g),
        ]
    elif "rune" in id or id.startswith("gear"):
        parts = [
            (3, 2, 6, 10, 12, 4, wood),
            (4, 3, 5, 8, 10, 6, c),
            (6, 5, 4, 4, 6, 8, light),
            (7, 6, 3, 2, 4, 10, c),
        ] + [(x, 1, 6, 2, 14, 4, gold) for x in (2, 12)]
    elif id == "syl_focus":
        parts = [
            (7, 0, 7, 2, 13, 2, wood),
            (5, 10, 5, 6, 2, 6, gold),
            (6, 12, 6, 4, 4, 4, g),
        ]
    elif id == "spell_book":
        parts = [
            (3, 2, 5, 10, 12, 6, "birch_planks"),
            (2, 1, 4, 11, 14, 1, g),
            (2, 1, 11, 11, 14, 1, g),
            (2, 1, 4, 2, 14, 8, gold),
        ]
    elif id in ("enchanted_flour", "spirit_powder", "ancestral_food"):
        parts = [
            (3, 1, 3, 10, 8, 10, "birch_planks"),
            (4, 9, 4, 8, 3, 8, c),
            (3, 11, 3, 10, 2, 10, gold),
            (5, 13, 5, 6, 2, 6, light),
        ]
    else:
        parts = [
            (3, 4, 5, 10, 7, 6, c),
            (5, 2, 4, 6, 11, 8, c),
            (7, 0, 6, 2, 15, 4, c),
            (5, 8, 3, 2, 4, 1, light),
            (3, 4, 5, 10, 1, 6, gold),
        ]
    model(id, n, parts)
Path("src/main/resources/syl_items.txt").write_text("\n".join(items) + "\n")
for p in (base / "models/item").glob("*.json"):
    j = json.loads(p.read_text())
    parent = j.get("parent", "")
    if parent.startswith("minecraft:item/") or "lucky_" in parent:
        # Retain Forge's alpha-aware extrusion, animated predicates and tool grip.
        depth = 1.65 if "handheld" in parent else 2.4
        scale = 0.9 if "lucky_" in parent else 0.94
        display = j.setdefault("display", {})
        display["ground"] = dict(
            rotation=[12, 28, 0],
            translation=[0, 3, 0],
            scale=[0.55, 0.55, 0.55 if "lucky_" in parent else depth * 0.7],
        )
        if "lucky_" not in parent:
            display["gui"] = dict(
                rotation=[-7, 12, 0], translation=[0, 0, 0], scale=[scale, scale, depth]
            )
            display["fixed"] = dict(
                rotation=[0, 180, 0], translation=[0, 0, 0], scale=[1, 1, depth]
            )
            if "generated" in parent:
                for side in ["lefthand", "righthand"]:
                    display["firstperson_" + side] = dict(
                        rotation=[0, -76, 18],
                        translation=[1, 3, 1],
                        scale=[0.7, 0.7, depth],
                    )
                    display["thirdperson_" + side] = dict(
                        rotation=[0, 0, 0],
                        translation=[0, 3, 1],
                        scale=[0.6, 0.6, depth],
                    )
        else:
            display["gui"] = dict(
                rotation=[30, 220, 0], translation=[0, 0, 0], scale=[0.61] * 3
            )
        write("models/item/" + p.stem, j)
for locale in ["fr_fr", "en_us"]:
    path = base / f"lang/{locale}.json"
    d = json.loads(path.read_text())
    d.update(lang)
    d["entity.starling.syl_elf"] = "Elfe des Cimes"
    d["entity.starling.sky_mount"] = "Monture céleste"
    path.write_text(json.dumps(d, ensure_ascii=False, indent=2) + "\n")
for i in range(6):
    id = "machine_" + str(i)
    block = json.loads((base / f"models/item/{id}.json").read_text())
    if "elements" in block:
        write("models/block/" + id, block)
        write(
            "blockstates/" + id, {"variants": {"": {"model": "starling:block/" + id}}}
        )
        write("models/item/" + id, {"parent": "starling:block/" + id})
    path = Path("src/main/resources/data/starling/loot_tables/blocks") / (id + ".json")
    path.write_text(
        json.dumps(
            {
                "type": "minecraft:block",
                "pools": [
                    {
                        "rolls": 1,
                        "entries": [
                            {"type": "minecraft:item", "name": "starling:" + id}
                        ],
                        "conditions": [{"condition": "minecraft:survives_explosion"}],
                    }
                ],
            }
        )
        + "\n"
    )
for i, flower in enumerate(
    [
        "wheat_stage7",
        "sweet_berry_bush_stage3",
        "allium",
        "red_mushroom",
        "carrots_stage3",
        "pink_tulip",
        "fern",
        "blue_orchid",
        "oak_sapling",
        "torchflower",
    ]
):
    variants = {}
    for j, tex in enumerate(["wheat_stage0", "wheat_stage2", "wheat_stage4", flower]):
        id = f"syl_plant_{i}_{j}"
        write(
            "models/block/" + id,
            {
                "parent": "minecraft:block/cross",
                "render_type": "minecraft:cutout",
                "textures": {"cross": "minecraft:block/" + tex},
            },
        )
        variants[f"age={j}"] = {"model": "starling:block/" + id}
    write("blockstates/syl_plant_" + str(i), {"variants": variants})
