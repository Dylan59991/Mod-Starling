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
