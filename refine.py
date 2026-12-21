from pathlib import Path
j=Path("src/main/java/fr/starling")
p=j/'Pass.java'
s=p.read_text().replace('state.remove("q1");\n    }','''state.remove("q1");
    }
    for(int t=0;t<3;t++){
      var row=child(state,"q"+t);
      if(row.getBoolean("variety"))continue;
      Set<String> seen=new HashSet<>();
      Set<Integer> taken=new HashSet<>();
      for(int k=0;k<counts[t];k++)taken.add(index(t,k));
      for(int k=0;k<counts[t];k++){
        int cur=index(t,k);
        if(seen.add(quest(cur)[0])||row.getBoolean("#"+cur))continue;
        for(int step=1;step<500;step++){
          int alt=t*500+(cur+step*37)%500;
          if(taken.contains(alt)||row.getBoolean("#"+alt)||!seen.add(quest(alt)[0]))continue;
          row.putInt("slot"+k,alt);taken.add(alt);break;
        }
      }
      row.putBoolean("variety",true);
    }
    if(!state.getBoolean("prestige13")){
      state.putBoolean("prestige13",true);
      for(int n=1;n<=prestige();n++)Adventures.award(e.p,n);
    }''')
s=s.replace('if (boss || special || mob instanceof Enemy)\n      player(p)','''if (boss || special || mob instanceof Enemy) {
      if((boss||special)&&mob instanceof Enemy)player(p).event("kill",ForgeRegistries.ENTITY_TYPES.getKey(mob.getType()).getPath(),0);
      player(p)''').replace('boss ? 500 : special ? 50 : 10);','boss ? 500 : special ? 50 : 10);}')
p.write_text(s)
p=j/'Economy.java';s=p.read_text().replace('Pets.eggs[k],10','Pets.eggs[k],11');p.write_text(s)
p=j/'ShopScreen.java';s=p.read_text().replace('else if (prompt.isEmpty()) offset =','else if(page.equals("passrewards"))offset=Math.min((data.getCompound("pass").getInt("limit")-1)/8*8,Math.max(0,offset+(delta<0?8:-8)));\n    else if (prompt.isEmpty()) offset =')
p.write_text(s)
p=Path('src/main/resources/starling-pass-09.properties')
seen=set();rows=[]
for line in p.read_text().splitlines():
 if line.startswith("quest."):
  key,v=line.split("=");op,target=v.split()
  while (op,target) in seen:target=str(int(target)+1)
  seen.add((op,target));line=key+'='+op+' '+target
 rows.append(line)
p.write_text('\n'.join(rows)+'\n')
print(len(seen))
