from pathlib import Path
p=Path('src/main/java/fr/starling/PetScreen.java')
s=p.read_text().replace('long token,','long deltaTime;long token,').replace('waiting=false;updated=','deltaTime=v.getLong("server")-System.currentTimeMillis();waiting=false;updated=')
s=s.replace('chrome();','''if(wins.length>0){roulette();g.pose().popPose();return;}chrome();''').replace('if(wins.length>0)roulette();','')
s=s.replace('if(tab==1)eggsPage();','if(tab==10)adventure();else if(tab==1)eggsPage();')
s=s.replace('mid("✦   "+count(d)+" / 80   ✦",69,520,115,11,LILAC);','button("Expéditions",6,507,126,27,false,()->go(10));')
s=s.replace('int n=eggIndex;pic','''button("Incubateur  •  "+d.getInt("queue"),674,76,254,26,true,()->go(10));int n=eggIndex;pic''')
s=s.replace('void eggsPage(){','''void adventure(){
 header("Incubateur et expéditions");
 button("Choisir un œuf",731,77,193,29,false,()->go(1));
 long time=now+deltaTime;int remaining=d.getInt("queue");
 int k=remaining>0?d.getInt("kind"):eggIndex;
 icon(k,166,135,80);left(titles[k]+"  •  Stock "+stock[k],273,152,290,15,GOLD);
 left(remaining>0?remaining+" en attente • "+Math.max(0,(d.getLong("due")-time+999)/1000)+" s":"Une éclosion par minute",273,191,300,12,DIM);
 for(int i=0;i<3;i++){int q=new int[]{1,3,10}[i];button("× "+q,595+i*110,151,98,42,remaining==0,()->send("incubate",eggIndex,q,""));}
 g.fill(167,237,922,238,EDGE);
 var a=lookup(d,selected);
 if(a!=null){
 art(""+a.getInt("n"),165,266,131);left(name(a),327,275,250,15,TEXT);
 long t=a.getLong("trip");
 left(t==0?"5 min • or ou fer et 200 XP":t>time?"Retour dans "+((t-time+999)/1000)+" s":"Récolte prête",327,316,262,12,GOOD);
 button(t==0?"Envoyer":"Récupérer",326,355,231,34,true,()->act("trip"));
 for(int i=0;i<3;i++){int z=i;button(Adventures.gear[i]+" +5 %  "+(a.getBoolean("wear"+i)?"✔":a.getBoolean("kit"+i)?"Équiper":"10 cristaux"),588,264+49*i,330,41,a.getBoolean("wear"+i),()->send("kit",selected,z,""));}
 }
 button("Choisir dans la collection",169,430,250,40,false,()->go(0));
 button("Afficher le premier voyage",440,430,261,40,false,()->{for(Tag t:pets(d))if(((CompoundTag)t).contains("trip")){selected=((CompoundTag)t).getInt("id");break;}});
 button("Historique",720,430,195,40,false,()->go(8));
 }
 void eggsPage(){''')
s=s.replace('if(now-updated>10000','if(now-updated>(d.getInt("queue")>0?2000:10000)')
s=s.replace('if(!modal.isEmpty())dialog();','if(!modal.isEmpty()){g.flush();g.pose().pushPose();g.pose().translate(0,0,350);dialog();g.pose().popPose();}')
p.write_text(s)
p=p.parent/'ShopScreen.java';s=p.read_text().replace('"passrewards", "home"','"passrewards", "passshop"')
s=s.replace('long rem = v.getLong("boost") - System.currentTimeMillis();','long server=v.getLong("server")+System.currentTimeMillis()-updated;long rem = v.getLong("boost") - server;')
i=s.index('    if (rem > 0)',s.index('long server='));e=s.index('    if (page.equals("pass"))',i)
s=s[:i]+'''    if(rem>0){
 box(22,400,126,39,GOLD,0xff682ca3,0xff241439);
 pic("i2",27,405,21,21);label("XP ×2  "+clock(rem),96,415,95,11,GOLD);
 bar(29,428,111,6,(int)Math.min(rem,900000),900000);
 }
'''+s[e:]
s=s.replace('void quests(CompoundTag v) {','''String clock(long millis){long t=Math.max(0,millis/1000);return String.format(Locale.ROOT,"%02d:%02d:%02d",t/3600,t/60%60,t%60);}
void quests(CompoundTag v) {
 if(page.equals("passquests")){
 long time=v.getLong("server")+System.currentTimeMillis()-updated;
 long end=period==0?(time/DAY+1)*DAY:period==1?(((time/DAY+3)/7+1)*7-3)*DAY:v.getLong("end");
 label("Renouvellement dans "+clock(end-time)+"     •     Remplacements  "+v.getInt("left")+" / "+v.getInt("slots"),486,139,600,10,GOLD);
 }''')
s=s.replace('else label(got ? "Validée" : "En cours", x + 240, y + 60, 116, 11, got ? GREEN : GRAY);','''else if(got)label("Validée",x+240,y+60,116,11,GREEN);
 else jewel(x+178,y+49,125,22,"Remplacer",false,()->send("psSwap",n.getInt("id"),""));''')
i=s.index('      label("Choisis la piste');e=s.index('    } else if (page.equals("passquests")',i)
s=s[:i]+'''      int start=Math.min(offset,limit-1);
 String tooltip="";
 for(int row=0;row<6;row++){
 int y=126+row*45;
 label(Pass.names[row],219,y+20,97,11,v.getBoolean("own"+row)?GOLD:GRAY);
 for(int j=0;j<8&&start+j<limit;j++){
 int l=start+j+1,x=271+j*67,key=row*limit+l-1,claim=row*350+l-1;
 var a=list(v,"items").getCompound(key);var main=ItemStack.of(a);var bonus=ItemStack.of(a.getCompound("extra"));
 boolean got=a.getBoolean("got"),can=!got&&active&&v.getBoolean("own"+row)&&lv>=Math.max(l,v.getInt("min"+row));
 if(row==0)label("Niv. "+l,x+32,113,62,11,WHITE);
 box(x,y,65,43,got?GREEN:can?GOLD:0xff554768,0xff2e2247,0xff100c27);
 item(main,x+20,y+18,24);if(!bonus.isEmpty())item(bonus,x+47,y+17,18);
 label("×"+main.getCount(),x+17,y+36,29,8,WHITE);
 if(a.getInt("cash")>0)pic("coin",x+31,y+29,11,11);
 label(got?"✔":can?"+":"-",x+54,y+35,15,10,can?GOLD:GRAY);
 if(can)hit(x,y,65,43,()->send("psClaim",claim,""));
 if(over(x,y,65,43))tooltip=main.getHoverName().getString()+" ×"+main.getCount()+(bonus.isEmpty()?"":" + "+bonus.getHoverName().getString()+" ×"+bonus.getCount())+" • "+cash(a.getInt("cash"));
 }}
 label(tooltip.isEmpty()?"Survole un lot pour le détail • clique sur un lot doré pour le recevoir":tooltip,485,404,625,10,WHITE);
 jewel(178,415,52,24,"‹",false,()->offset=Math.max(0,offset-8));
 jewel(742,415,52,24,"›",false,()->{if(offset+8<limit)offset+=8;});
 jewel(297,415,364,24,"Tout récupérer",true,()->send("psAll"));
    } else if(page.equals("passshop")){
 label("Boutique du pass    •    "+cash(me.getLong("money")),485,119,580,16,GOLD);
 for(int k=0;k<3;k++){
 int j=k,y=146+k*63;
 box(183,y,608,55,0xff7d53ae,0xff32214a,0xff130c21);
 if(k==0)item(new ItemStack(Starling.items.get("xp_booster").get()),218,y+27,36);else pic("i5",200,y+9,36,36);
 label(new String[]{"Booster XP ×2 • 15 minutes","Recharger les remplacements • "+v.getInt("left")+" / "+v.getInt("slots"),"Capacité permanente +5 • maximum 50"}[k],422,y+27,352,13,WHITE);
 jewel(614,y+10,163,35,cash(new int[]{1500,15000,50000}[k]),true,()->send("psShop",j,""));
 }
 label("Prestige • titre et traînée",485,357,550,13,GOLD);
 for(int i=0;i<=5;i++){int k=i;jewel(173+i*105,380,101,32,Adventures.titles[i],i<=v.getInt("styles"),()->send("psStyle",k,""));}
''' +s[e:]
s=s.replace('hit(187, y, 70, 60, () -> go("passrewards"));','hit(187,y,70,60,()->track=track%5+1);')
s=s.replace('item(stacks[index], 520, 174, 49);','''item(stacks[index],520,174,49);
if(stacks[index].getItem() instanceof net.minecraft.world.item.Equipable) button(491,190,58,16,"Essayer",()->go("try"));''')
s=s.replace('else content();','''else if(page.equals("try"))preview();else content();''')
s=s.replace('void home() {','''void preview(){
 panel(192,134,451,271);
 var pl=minecraft.player;var stack=stacks[index];
 if(stack.getItem() instanceof net.minecraft.world.item.Equipable eq){
 var inv=pl.getInventory().armor;int slot=eq.getEquipmentSlot().getIndex();
 var old=inv.get(slot);try{
 inv.set(slot,stack.copy());g.flush();
 net.minecraft.client.gui.screens.inventory.InventoryScreen.renderEntityInInventoryFollowsAngle(g,306,363,100,(mx-306)/26f,0,pl);
 }finally{inv.set(slot,old);}
 }
 label(stack.getHoverName().getString(),507,193,207,14,GOLD);
 text("Bouge la souris pour pivoter",508,234,213);
 text(prices(index),508,267,213);
 button(413,295,188,30,"Ajouter au panier",()->send("cart",index,""));
 button(413,339,188,30,"Retour",()->go("home"));
 }
 void home() {''')
p.write_text(s)
