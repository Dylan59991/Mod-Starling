from pathlib import Path
import re
r=Path('src/main/resources')
j=Path('src/main/java/fr/starling')
f=r/'starling-pass-09.properties'
s=(r/'legacy12.properties').read_text()
van='''craft oak_planks planches_de_chêne torch torches stick bâtons chest coffres furnace fours ladder échelles bread pains paper papiers glass_bottle fioles arrow flèches stone_bricks pierres_taillées oak_slab dalles_de_chêne iron_bars barreaux bowl bols sugar sucre crafting_table établis barrel tonneaux
sell diamond diamants iron_ingot lingots_de_fer gold_ingot lingots_d’or cobblestone pierres coal charbon redstone redstone lapis_lazuli lapis-lazuli wheat blé carrot carottes potato pommes_de_terre sand sable raw_iron fer_brut oak_log bûches_de_chêne
place torch torches oak_planks planches_de_chêne glass verre stone pierre cobblestone pierres dirt terre oak_sapling pousses_de_chêne
kill zombie zombies skeleton squelettes spider araignées creeper creepers slime slimes husk zombies_momifiés
smelt iron_ingot lingots_de_fer gold_ingot lingots_d’or glass verre stone pierre baked_potato pommes_de_terre_cuites
eat apple pommes bread pains cooked_beef steaks
buy iron_ingot lingots_de_fer diamond diamants coal charbon torch torches oak_log bûches_de_chêne
mine copper_ore minerai_de_cuivre iron_ore minerai_de_fer gold_ore minerai_d’or coal_ore minerai_de_charbon'''.splitlines()
pool=[]
for line in van:
 k,*v=line.split()
 for name,label in zip(v[::2],v[1::2]):pool.append((k+':'+name,dict(zip('craft sell place kill smelt eat buy mine'.split(),'Fabriquer Vendre Poser Vaincre Cuire Manger Acheter Miner'.split()))[k]+' • '+label.replace('_',' ')))
q=dict(x.split('=',1) for x in s.splitlines() if '=' in x)
n=0
for i in range(1500):
 key,old=q['quest.'+str(i)].split()
 if key.startswith(('craft:','use:','buy:')) and i%3!=0:
  key,label=pool[n%len(pool)];n+=1
  q['label.'+str(i)]=label
 kind=key.split(':')[0]
 goal=(3+(i*13)%14)*(1,3,7)[i//500]
 if kind in ('craft','use','eat','open','market','event','kill','fish'):goal=(1+i%6)*(1,2,4)[i//500]
 if kind in ('dungeon','boss'):goal=1+i//500
 q['quest.'+str(i)]=key+' '+str(goal)
f.write_text(''.join((line.split('=')[0]+'='+q[line.split('=')[0]] if line.startswith(('label.','quest.')) else line)+'\n' for line in s.splitlines()))
def edit(file,*pairs):
 p=j/(file+'.java');s=p.read_text()
 for a,b in pairs:
  assert a in s,a
  s=s.replace(a,b)
 p.write_text(s)
edit('Economy',('''                  : key.getPath(),
              0);''','''                  : key.getPath(),
              0,Math.abs(qty));'''),('Pets.eggs[k],11','Pets.eggs[k],10'))
edit('Pass',('for (String key : next.stringPropertyNames()) {','''Properties legacy=new Properties();
try(var stream=Pass.class.getResourceAsStream("/legacy12.properties")){legacy.load(new java.io.InputStreamReader(stream,java.nio.charset.StandardCharsets.UTF_8));}
for(int i=0;i<1500;i++)if(Objects.equals(legacy.getProperty("quest."+i),next.getProperty("quest."+i))&&Objects.equals(legacy.getProperty("label."+i),next.getProperty("label."+i))){
 for(String prefix:List.of("quest.","label."))next.setProperty(prefix+i,builtins.getProperty(prefix+i));
}
for (String key : next.stringPropertyNames()) {'''),
('state.putInt("earned", 0);','state.putInt("used",0);state.putInt("earned", 0);'),
('return type * 500 + (int) ((seed * 43 + i * 37) % 500);','''var row=state.getCompound("q"+type);
return row.contains("slot"+i)?row.getInt("slot"+i):type * 500 + (int) ((seed * 43 + i * 37) % 500);'''),
('if (!active || xp() >= goal(cap())) return;', '''event(kind,target,points,1);}
void event(String kind,String target,int points,int units){
if(!active||units<=0)return;
if(kind.equals("mine")&&target.startsWith("deepslate_"))target=target.substring(10);
for(int i=0;i<3;i++){var q=child(state,"q"+i);for(String key:List.of(kind,kind+":"+target))q.putInt(key,Math.min(10000000,q.getInt(key)+units));}
if(points<=0||xp()>=goal(cap()))return;'''),
('''    for (int i = 0; i < 3; i++) {
      var q = child(state, "q" + i);
      for (String key : List.of(kind, kind + ":" + target)) q.putInt(key, q.getInt(key) + 1);
    }''',''),
('contains(key) ? 25 : 0);','contains(key) ? 25 : 0,Math.max(1,a.getCrafting().getCount()));'),
('if (a.getEntity() instanceof ServerPlayer p)\n      Relics.progress(p, "smelt", a.getSmelting().getItem(), 0);','if (a.getEntity() instanceof ServerPlayer p&&valid(p)) player(p).event("smelt",ForgeRegistries.ITEMS.getKey(a.getSmelting().getItem()).getPath(),0,Math.max(1,a.getSmelting().getCount()));'),
('if (f.length == 3)', '''if(a.getCount()==1&&f[0].startsWith("starling:"))a.setCount(Math.min(a.getMaxStackSize(),3+t+l%5));
if (f.length == 3)'''),
('  String action(Network.Request r)', '''int capacity(){return Math.min(50,5+profile.getInt("more"));}
int done(int i,CompoundTag q){return Math.max(0,q.getInt(quest(i)[0])-q.getInt("base"+i));}
String replaceQuest(int i){
 if(i<0||i>=1500||state.getInt("used")>=capacity())return "Plus de remplacements";
 int t=i/500,slot=-1;var q=child(state,"q"+t);
 Set<String> keys=new HashSet<>();
 for(int j=0;j<counts[t];j++){int k=index(t,j);keys.add(quest(k)[0]);if(k==i)slot=j;}
 if(slot<0||q.getBoolean("#"+i)||done(i,q)>=Integer.parseInt(quest(i)[1]))return "Quête indisponible";
 int start=e.p.getRandom().nextInt(500);
 for(int j=0;j<500;j++){int k=t*500+(j+start)%500;String key=quest(k)[0];
 if(keys.contains(key)||q.getBoolean("#"+k)||q.getBoolean("old"+k))continue;
 q.putBoolean("old"+i,true);q.putInt("slot"+slot,k);q.putInt("base"+k,q.getInt(key));Pets.add(state,"used",1);return "Nouvelle quête • "+cfg.getProperty("label."+k);}
 return "Aucune autre quête disponible";
}
  String action(Network.Request r)'''),
('if (op.equals("psPrestige")) {','''if(op.equals("psSwap"))return replaceQuest(i);
if(op.equals("psShop")&&i>=0&&i<3){
 int price=new int[]{1500,15000,50000}[i];
 if(e.user.getBoolean("noBuy")||e.user.getLong("money")<price)return "Achat refusé ou solde insuffisant";
 if(i==1&&state.getInt("used")==0||i==2&&capacity()>=50)return "Déjà au maximum";
 if(i==0){var bag=e.new Bag();if(!bag.move(new ItemStack(Starling.items.get("xp_booster").get()),1))return "Inventaire plein";bag.commit();}
 if(i==1)state.putInt("used",0);if(i==2)Pets.add(profile,"more",5);
 e.money(e.user,-price);e.log(e.user,"Boutique du pass • −"+price+" $",0);return "Achat confirmé";
}
if(op.equals("psStyle"))return Adventures.style(e.p,i);
if (op.equals("psPrestige")) {'''),
('state.putInt("prestige", prestige() + 1);','state.putInt("prestige", prestige() + 1); Adventures.award(e.p,prestige());'),
('q.getInt(f[0]) >=','done(i,q) >='),('n.putInt("done", q.getInt(f[0]));','n.putInt("done",done(i,q));'),
('v.putLong("boost",','''v.putLong("server",e.now);v.putInt("slots",capacity());v.putInt("left",capacity()-state.getInt("used"));v.putInt("styles",Pets.state(e.p).d.getInt("styles"));
v.putLong("boost",'''))
edit('Relics',('i == 101 ? 16 : 1','i == 101 || i==105 || i==106 || i==126 ? 16 : 1'))
