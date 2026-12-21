from pathlib import Path
import csv,re,json
s=Path('src/main/resources/starling-pass-09.properties').read_text()
cfg=dict(line.split('=',1) for line in s.splitlines() if '=' in line)
goods=re.findall('Relics.add\\(\\d+, "([^"]+)"',Path('src/main/java/fr/starling/CollectionIndex.java').read_text())
lang=json.loads(Path('src/main/resources/assets/starling/lang/fr_fr.json').read_text())
def name(id):
 return lang.get('item.'+id.replace(':','.'),lang.get('block.'+id.replace(':','.'),id))
eggs=['Mystère','Noël','Halloween','Pâques','Mythique','Boss','Divin','Prisme','Prestige I','Prestige II','Prestige III','Prestige IV','Prestige V']
crates=['Commune','Rare','Épique','Légendaire','Mythique','Divine','Noël','Halloween']
assert len(goods)>120,len(goods)
with open('../../output/Pass-016.csv','w',encoding='utf-8-sig',newline='') as f:
 w=csv.writer(f,delimiter=';');w.writerow(['Pass','Niveau','Objet principal','Objet bonus','Dollars','Crédits','Fidélité','Clés virtuelles','Œufs virtuels'])
 for t,title in enumerate(['Gratuit','Premium','Noël','Halloween','Pâques','Été','Fidélité']):
  for l in range(1,351):
   a=cfg[f'reward.{t}.{l}'].split()[0]
   b='starling:xp_booster' if l%10==0 else 'starling:'+goods[(l*13+t*7)%len(goods)] if l%4==0 else ''
   if b==a:b='minecraft:emerald' if a=='minecraft:diamond' else 'minecraft:diamond'
   assert a!=b
   j=l//5+t;m=l%5
   w.writerow([title,l,name(a),name(b),10000*(1+j%10) if m==0 else '',(10000 if l%50==1 and l>1 else 500) if m==1 else '',2500 if m==4 else '', '3 × '+crates[j%8] if m==2 else '', '5 × '+eggs[j%13] if m==3 else ''])
print('2450 niveaux vérifiés',len(goods))
