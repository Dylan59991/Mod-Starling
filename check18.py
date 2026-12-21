"""Run from the Forge project directory with a Java 17 JDK on PATH."""
import csv, json, re, subprocess, tempfile
from pathlib import Path
src=Path('src/main/java/fr/starling')
data=Path('src/main/resources')
s=(src/'Pass.java').read_text()
cfg=dict(line.split('=',1) for line in (data/'starling-pass-09.properties').read_text().splitlines() if '=' in line)
goods=re.findall('Relics.add\\(\\d+, "([^"]+)"',(src/'CollectionIndex.java').read_text())
lang=json.loads((data/'assets/starling/lang/fr_fr.json').read_text())
def name(id):
 return lang.get('item.'+id.replace(':','.'),lang.get('block.'+id.replace(':','.'),id))
eggs=['Mystère','Noël','Halloween','Pâques','Mythique','Boss','Divin','Prisme','Prestige I','Prestige II','Prestige III','Prestige IV','Prestige V']
crates=['Commune','Rare','Épique','Légendaire','Mythique','Divine','Noël','Halloween']
tracks=['Gratuit','Premium','Noël','Halloween','Pâques','Été','Fidélité']
assert len(goods)>120,len(goods)
java='package fr.starling; import java.util.*; class Verify {static String[] names=new String[7];'+s[s.index('  static final int CASH'):s.index('  static ItemStack extra(')]+'''
 public static void main(String[] args) {
  for(int n:new int[]{1,3,5,10,50}){
   var seq=new RevealSequence();
   seq.begin(n,false);
   long ms=100;
   for(int i=0;i<n;i++){
    assert seq.frame(ms,1950)&&seq.cursor==i&&!seq.landed();
    assert seq.frame(ms+1950,1950)&&seq.justLanded&&seq.cursor==i;
    assert seq.frame(ms+2100,1950)&&!seq.justLanded&&seq.landed();
    ms+=30000;
   }
   assert !seq.frame(ms,1950);
   seq.begin(n,false);
   seq.skipOne();assert seq.frame(ms,1950)&&seq.landed();
   seq.skipOne();assert seq.cursor==1;
   seq.finish();assert !seq.frame(ms,1950);
   seq.begin(n,true);assert !seq.playing();
  }
  assert Arrays.deepEquals(bundles,bundles());
  for(int t=0;t<7;t++)for(int l=1;l<=350;l++)System.out.println(t+" "+l+" "+bundles[t][l]+" "+money(t,l));
 }
}
'''
with tempfile.TemporaryDirectory(dir='.') as tmp:
 path=Path(tmp)/'Verify.java';path.write_text(java)
 subprocess.run(['javac','-d',tmp,str(src/'RevealSequence.java'),str(path)],check=True)
 lines=subprocess.check_output(['java','-ea','-cp',tmp,'fr.starling.Verify'],text=True).splitlines()
assert len(lines)==2450
with open('Pass-018.csv','w',encoding='utf-8-sig',newline='') as f:
 w=csv.writer(f,delimiter=';')
 w.writerow(['Pass','Niveau','Nombre de récompenses','Objet principal','Objet bonus','Dollars','Crédits','Fidélité','Clés virtuelles','Œufs virtuels'])
 stats=[[0]*5 for _ in tracks]
 for line in lines:
  t,l,mask,money=map(int,line.split())
  a=cfg[f'reward.{t}.{l}'].split()[0]
  b=('starling:xp_booster' if l%5==0 else 'starling:'+goods[(l*13+t*7)%len(goods)]) if mask&32 else ''
  if b==a:b='minecraft:emerald' if a=='minecraft:diamond' else 'minecraft:diamond'
  j=l//5+t
  fields=[name(a),name(b),money or '',(10000 if l%50==1 and l>1 else 500) if mask&2 else '',2500 if mask&16 else '', '3 × '+crates[j%8] if mask&4 else '', '5 × '+eggs[j%13] if mask&8 else '']
  assert a!=b and sum(bool(k) for k in fields)==1+mask.bit_count()<=5
  w.writerow([tracks[t],l,1+mask.bit_count()]+fields)
  if l<=100:stats[t][mask.bit_count()]+=1
 for title,line in zip(tracks,stats):
  assert line[0]==50 and sum(line)==100 and min(line)>0
  print(title,line)
print('OK • 2450 niveaux, séquences 1/3/5/10/50, saut individuel, total et décalage temporel')
