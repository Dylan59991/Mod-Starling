from pathlib import Path
p=Path('src/main/java/fr/starling/PetScreen.java')
s=p.read_text()
a=s.index('   art("s0",159');b=s.index('   for(int i=0;i<tabs.length',a)
s=s[:a]+'   navigate();if(tab==11||tab==12)return;\n'+s[b:]
a=s.index(' header("Incubateur et expéditions")');b=s.index(' var a=lookup(d,selected);',a)
s=s[:a]+''' header("Expéditions");long time=now+deltaTime;
 button("Accessoires",183,144,337,54,true,()->go(11));
 button("Incubateur",540,144,332,54,false,()->go(12));
'''+s[b:]
s='\n'.join(l for l in s.splitlines() if 'Adventures.gear[i]' not in l)
s=s.replace('if(tab==10)adventure();','if(tab==11)fitting();else if(tab==12)incubator();else if(tab==10)adventure();').replace('350);dialog();','550);if(modal.equals("buyAcc"))purchase();else dialog();')
s=s.replace('d.getInt("queue")','Wardrobe.queued(d)').replace('254,26,true,()->go(10)','254,26,true,()->go(12)')
s=s.replace('tab=i;page=0;', 'tab=i;targetId=-1;page=0;')
s=s.replace('if(!v.getString("msg").isBlank())','if(buying>=0&&v.getString("msg").contains("débloqué • clique")){selectAcc(buying);buying=-1;}\n   if(!v.getString("msg").isBlank())')
s=s[:s.rfind('}')]+Path('ui14.txt').read_text()+'}\n';p.write_text(s)
