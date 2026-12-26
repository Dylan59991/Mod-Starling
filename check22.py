"""Audit du catalogue exporté par le test d'intégration Forge."""
from pathlib import Path
import csv
rows=list(csv.DictReader(Path("Crafts-022.csv").open(encoding="utf-8-sig"),delimiter=";"))
lookup={r["Objet"]:r for r in rows}
assert len(rows)==len(lookup)
bounds={'Facile':(1000,20000),'Normal':(50000,100000),'Difficile':(100000,200000)}
variants=set()
for r in rows:
    a,b=bounds[r["Difficulté"]]
    assert a<=int(r["Prix"])<=b,r
    assert r['Coût']!='{}',r
    for v in r['Variantes'][1:-1].split(', '):
        assert v and v not in variants,r
        variants.add(v)
    seen=set()
    cur=r
    while cur['Prérequis']:
        assert cur['Objet'] not in seen,r
        seen.add(cur['Objet'])
        parent=lookup[cur['Prérequis']]
        assert bounds[parent['Difficulté']][0]<=bounds[cur['Difficulté']][0],r
        cur=parent
for tier in bounds:
    prices=[int(r['Prix']) for r in rows if r['Difficulté']==tier]
    print(tier,len(prices),min(prices),max(prices))
print("Fiches",len(rows),"Recettes",len(variants),"Starling",sum(v.startswith('starling:') for v in variants))
assert len(variants)==1299
assert 'minecraft:iron_ingot=16' in lookup['minecraft:iron_pickaxe']['Coût']
assert lookup['minecraft:diamond_sword']['Prérequis']=='minecraft:iron_sword'
assert lookup['starling:shadow_sword']['Prérequis']=='starling:shadow_ingot'

# Le CSV 0.22 reste une référence historique. Contrôler séparément le lot du moulin.
import json
mill = Path(__file__).parent / "src/main/resources/data/starling/recipes/mill"
recipes = [json.loads(p.read_text(encoding="utf-8")) for p in mill.glob("*.json")]
grinding = [r for r in recipes if r["type"] == "starling:milling"]
assert len(grinding) == 9
assert {r["ingredient"]["item"]: (r["result"]["item"], r["result"]["count"], r["seconds"])
        for r in grinding} == {
    "minecraft:wheat": ("starling:wheat_flour", 2, 10),
    "starling:corn": ("starling:corn_flour", 2, 12),
    "starling:barley": ("starling:barley_flour", 2, 12),
    "starling:rice": ("starling:rice_flour", 2, 15),
    "minecraft:sugar_cane": ("minecraft:sugar", 2, 8),
    "minecraft:cocoa_beans": ("starling:cocoa_powder", 2, 15),
    "minecraft:bone": ("minecraft:bone_meal", 4, 20),
    "minecraft:coal": ("starling:coal_powder", 2, 25),
    "starling:raw_salt": ("starling:fine_salt", 2, 10),
}
print("Moulin", len(recipes), "recettes dont", len(grinding), "broyages")

# Les valeurs sont vérifiées dans le client Forge lors de l'export.
loot = json.loads((mill.parents[1] / "loot_tables/chests/windmill.json").read_text())
assert sum(pool["rolls"] for pool in loot["pools"]) == 27
assert {pool["entries"][0]["group"]: pool["rolls"] for pool in loot["pools"]} == {
    "lucky_blocks": 1, "crates": 1, "pet_eggs": 1, "all": 24
}
with Path("Loot-Moulin-1.0.csv").open(encoding="utf-8-sig") as file:
    rewards = list(csv.reader(file, delimiter=";"))[1:]
assert len(rewards) == len({row[0] for row in rewards})
assert all(1 <= int(maximum) <= 64 for _, maximum, _ in rewards)
assert sum(group == "Lucky Block" for _, _, group in rewards) == 20
assert sum(group == "Œuf de familier" for _, _, group in rewards) == 13
assert ("starling:windmill_crate", "64", "Caisse") in map(tuple, rewards)
print("Butin du moulin", len(rewards), "objets, 27 cases par conteneur")

# Contrats du meunier exportés dans le client Forge.
assert ("starling:exchange_coin", "64", "") in map(tuple, rewards)
with Path("Quetes-Meunier.csv").open(encoding="utf-8-sig") as file:
    contracts = list(csv.reader(file, delimiter=";"))[1:]
assert [int(q[0]) for q in contracts] == list(range(1, 1501))
assert len({(q[1], q[3], q[5]) for q in contracts}) == 1500
families = {q[1] for q in contracts}
assert len(families) == 5 and all(sum(q[1] == f for q in contracts) == 300 for f in families)
registry = {row[0] for row in rewards}
for row in contracts:
    assert row[3] in registry or row[3] == "Toutes les recettes"
    assert row[5] in registry and row[3] != row[5]
    assert 1 <= int(row[4]) <= 64 and 1 <= int(row[6]) <= 64 and 4 <= int(row[7]) <= 12
print("Meunier", len(contracts), "quêtes distinctes dans", len(families), "familles")

# Compare the active Starling catalog with the integrated client's export.
assets = Path("src/main/resources/assets/starling")
registered = {item[9:] for item, _, _ in rewards if item.startswith("starling:")}
models = {p.stem for p in (assets / "models/item").glob("*.json")}
assert registered == models, (registered - models, models - registered)
assert all(f"crate_{i}" in models for i in range(8))
assert all(f"machine_{i}" in models for i in range(16))
syl_items = (assets.parents[1] / "syl_items.txt").read_text().splitlines()
assert len(set(syl_items)) == len(syl_items) == 63
products = syl_items[5:15] + syl_items[41:49] + syl_items[59:]
for i, name in enumerate(products):
    plant = json.loads((assets / f"blockstates/syl_plant_{i}.json").read_text())
    for age in range(4):
        stage = plant["variants"][f"age={age}"]["model"]
        assert stage == f"starling:block/syl_plant_{i}_{age}"
        assert (assets / f"models/{stage[9:]}.json").is_file()
    assert json.loads((assets / f"models/item/{name}.json").read_text())["parent"] == stage
for name in models:
    item = json.loads((assets / f"models/item/{name}.json").read_text())
    if (assets / f"blockstates/{name}.json").exists():
        suffix = "3" if name in {"corn", "barley", "rice"} else ""
        assert item["parent"] == f"starling:block/{name}{suffix}", name
        if name.startswith("machine_"):
            states = json.loads((assets / f"blockstates/{name}.json").read_text())["variants"]
            assert len(item["overrides"]) == 4
            for tier, override in enumerate(item["overrides"], 2):
                assert states[f"tier={tier}"]["model"] == override["model"]
                assert (assets / ("models/" + override["model"][9:] + ".json")).is_file()
    if item["parent"].startswith("starling:"):
        item = json.loads((assets / ("models/" + item["parent"][9:] + ".json")).read_text())
    assert len(item["elements"]) > 1, name
    for cube in item["elements"]:
        assert all(-16 <= x < y <= 32 for x, y in zip(cube["from"], cube["to"])), name
        assert all(face["texture"][1:] in item["textures"] for face in cube["faces"].values()), name
assert all(f"syl_decor_{i}" in models for i in range(15))
assert all((assets / f"textures/gui/syl/{i}.png").is_file() for i in range(10))
assert (mill.parents[1] / "structures/sylvarea.nbt").is_file()
assert not (mill.parents[1] / "structures/lost_village.nbt").exists()
print("Sylvarëa et tirages", len(registered), "modèles Starling")

# Les bonus libres doivent correspondre à la liste affichée au joueur.
with Path("Recompenses-Sylvarea.csv").open(encoding="utf-8-sig") as file:
    free = list(csv.DictReader(file, delimiter=";"))
pass_items = syl_items[:59] + [f"syl_decor_{i}" for i in range(15)] + syl_items[59:]
assert len(free) == len(pass_items) == 78
for row, expected in zip(free, pass_items):
    level = int(row["Niveau du pass gratuit"])
    assert level % 5 and 1 <= level <= 99
    assert row["Identifiant"] == "starling:" + expected
    assert pass_items[level - 1 - level // 5] == expected
assert sum(r["Nouveauté 1.3.3"] == "Oui" for r in free) == 4
print("Pass gratuit", len(free), "bonus de Sylvarëa")
