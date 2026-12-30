package fr.dylan59991.starling;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import java.awt.*;
import java.awt.image.DataBufferInt;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;

import static fr.dylan59991.starling.Bestiary.*;
import static fr.dylan59991.starling.Pets.*;
import static fr.dylan59991.starling.PassArt.*;
import static fr.dylan59991.starling.PassArt.Style.*;
import static fr.dylan59991.starling.PetArt.*;

final class PetScreen extends StarlingScreen {
    private static final String[] TABS={"Accueil","Collection","Bestiaire","Évolution","Incubateur",
            "Équipement","Compétences","Expéditions","Boutique"};
    private static final int[] ICONS={151,22,150,152,160,9,26,153,0};
    private static final int OPEN=9,SPIN=10,RESULT=11;
    private static final int W=1280,H=852;
    private record Area(Rectangle bounds,String hint,Runnable action) {}
    private final List<Area> areas=new ArrayList<>();
    private CompoundTag t;
    private PassArt a;
    private final HoverCard hover = new HoverCard();
    private DynamicTexture texture;
    private ResourceLocation location;
    private boolean typing;
    private int option,partner=1,shopTheme,shopPage;
    private static final String[] SLOT_HINT={"Collier / Écharpe","Plastron / Harnais","Bottes / Cape","Médaillon / Chapeau / Couronne","Ailes"};
    private int tab,selected,preview,offset,rank=-1,elementFilter=-1,egg,slot,previous,ticks,poolPage;
    private String query="",confirm="";
    private long updated,deadline,spinStart;
    private int[] wins={};
    private int[] reel;
    private int origin;
    private int piece,gearFilter=-1,gearPage,setFilter=-1;

    private PetScreen(CompoundTag state) {
        super(Component.literal("Starling • Familiers"),H);
        t=state;
        updated=System.currentTimeMillis();
        selected=v("active")>=0?v("active"):mine()[0];
        preview=selected;
    }

    static void receive(PetNetwork.Response r) {
        Minecraft mc=Minecraft.getInstance();
        if(r.open()) mc.setScreen(new PetScreen(r.state()));
        else if(mc.screen instanceof PetScreen s) {
            int old=s.v("draw");
            s.t=r.state();
            s.updated=System.currentTimeMillis();
            s.dirty=true;
            if(!owned(s.t,s.selected)) s.selected=s.mine()[0];
            if(s.v("draw")!=old) s.startSpin();
            else if(!r.message().isEmpty()) s.note(r.message());
        }
    }

    private int v(String key) { return t.getInt(key); }
    private int[] mine() { return IntStream.range(0,COUNT).filter(i->owned(t,i)).toArray(); }
    private long now() { return t.getLong("now")+(System.currentTimeMillis()-updated)/1000; }
    private String clock(long seconds) {
        long n=Math.max(0,seconds);
        return "%02d h %02d min %02d s".formatted(n/3600,n/60%60,n%60);
    }
    private void note(String s) { hover.message(s,2800); }
    private void go(int next) {
        typing=false; confirm=""; offset=0; dirty=true;
        if(next==1 || next==2) { query=""; rank=elementFilter=-1; preview=selected; }
        if(next==OPEN && tab!=RESULT) { previous=tab; poolPage=0; }
        tab=next; option=0; partner=next==17?0:mine()[0];
    }
    private void send(String action,int id,int option) {
        PetNetwork.send(new PetNetwork.Request(action,id,option,v("rev")));
    }
    private void ask(String action,int id,int option,String label) {
        String key=action+"/"+id+"/"+option;
        long ms=System.currentTimeMillis();
        if(key.equals(confirm) && ms<deadline) {
            confirm=""; hover.dismiss(); send(action,id,option);
        } else {
            confirm=key; deadline=ms+4000; note("Confirmer • "+label+" • Clique à nouveau");
        }
    }
    private void area(int x,int y,int w,int h,String hint,Runnable click) {
        areas.add(new Area(new Rectangle(x,y,w,h),hint,click));
    }
    private void button(int x,int y,int w,int h,Style style,int icon,String text,String hint,Runnable click) {
        a.box(x,y,w,h,style);
        int delta=icon<0?0:Math.min(56,h);
        if(icon>=0) tile(a,icon,x+delta/2+7,y+h/2,delta-5);
        a.text(text,x+(w+delta)/2,y+h/2,h<47?18:22,WHITE,w-delta-18);
        area(x,y,w,h,hint,click);
    }
    private void label(String s,int x,int y,int size,int max) { a.text(s,x,y,size,WHITE,max); }
    private void gold(String s,int x,int y,int size,int max) { a.text(s,x,y,size,GOLD,max); }
    private void arrow(int x,int y,int direction,Runnable fn) {
        a.icon(direction<0?28:29,x,y,51);
        area(x-26,y-28,52,56,direction<0?"Précédent":"Suivant",fn);
    }

    @Override public boolean isPauseScreen() { return false; }
    @Override public void tick() {
        if(++ticks%20==0 && (tab==4 || tab==7 || tab==15 || tab==16)) dirty=true;
        if(ticks%140==0 && tab!=SPIN && tab!=RESULT) send("sync",0,0);
        if(tab==SPIN && System.currentTimeMillis()-spinStart>=4600) go(RESULT);
    }
    @Override public void removed() {
        hover.release();
        if(location!=null) minecraft.getTextureManager().release(location);
        texture=null; location=null; dirty=true;
    }
    private Area at(double x,double y) {
        double u=artX(x),v=artY(y);
        for(var area:areas) if(area.bounds.contains(u,v)) return area;
        return null;
    }
    @Override protected boolean clickContent(double x,double y) {
        Area hit=at(x,y);
        typing=false; dirty=true;
        if(hit==null) return false;
        hit.action.run();
        return true;
    }
    @Override protected boolean scrollContent(double delta) {
        int step=delta<0?1:-1;
        if(tab==1 || tab==2) offset=Math.max(0,offset+step);
        else if(tab==0) cycle(step);
        else if(tab==19 && option==0 || tab==17 || tab==21) offset+=step;
        else if(tab==4 || tab==OPEN) selectEgg(Math.floorMod(egg+step,ELEMENT.length));
        else if(tab==8 && shopTheme>0) shopPage=Math.floorMod(shopPage+step,Holiday.PER_THEME/15);
        else if(tab==5) gearPage=Math.floorMod(gearPage+step,Math.max(1,(gearList().length+13)/14));
        else return false;
        dirty=true;
        return true;
    }
    @Override public boolean charTyped(char c,int modifiers) {
        if(!typing || Character.isISOControl(c) || query.length()>=24) return false;
        query+=c; offset=0; dirty=true; return true;
    }
    @Override public boolean keyPressed(int key,int scan,int mods) {
        if(typing) {
            if(key==259 && !query.isEmpty()) query=query.substring(0,query.length()-1);
            if(key==256 || key==257) typing=false;
            offset=0; dirty=true; return true;
        }
        if(tab==SPIN && (key==256 || key==32)) { go(RESULT); return true; }
        return super.keyPressed(key,scan,mods);
    }

    @Override public void render(GuiGraphics gg,int mx,int my,float partial) {
        if(dirty) compose();
        gg.fill(0,0,width,height,0xe90d0419);
        gg.pose().pushPose();
        gg.pose().translate(width*.5f,height*.5f,0);
        gg.pose().scale(scale(),scale(),1);
        gg.pose().translate(-640,-426,0);
        gg.blit(location,0,0,0,0,W,H,W,H);
        if(tab==SPIN) carousel(gg);
        gg.pose().popPose();
        Area hit=at(mx,my);
        hover.render(gg,mx,my,width,height,scale(),hit == null ? "" : hit.hint);
    }

    @Override protected void compose() {
        beginMenu();
        dirty=false; areas.clear();
        a=new PassArt(H);
        scene(a,3,0,0,W,H);
        if(tab<OPEN) header();
        switch(tab) {
            case 0 -> home();
            case 1,2 -> collection();
            case 4 -> incubator();
            case 5 -> equipment();
            case 8 -> shop();
            case 12,13,14,15,16,17,18,19,20,21 -> lab();
            case OPEN -> opening();
            case SPIN,RESULT -> reveal();
            default -> management();
        }
        a.g.dispose();
        if(texture==null) {
            texture=new DynamicTexture(W,H,false);
            location=minecraft.getTextureManager().register("starling_pets",texture);
        }
        var pixels=texture.getPixels();
        int[] rgb=((DataBufferInt)a.image.getRaster().getDataBuffer()).getData();
        for(int i=0;i<rgb.length;i++) {
            int c=rgb[i];
            pixels.setPixelRGBA(i%W,i/W,(c&0xff00ff00)|((c>>16)&255)|((c&255)<<16));
        }
        texture.upload(); texture.setFilter(true,false);
        a=null;
    }

    private void selectEgg(int index) {
        egg=index;
        poolPage=0;
    }
    private void eggShop() {
        go(19);
        option=1;
    }
    private void wallet(boolean showEgg) {
        int y=showEgg?27:69;
        if(showEgg) button(890,y,173,47,LUXE,eggIcon(egg),"× "+v("egg"+egg),"Obtenir des œufs",this::eggShop);
        else button(890,y,173,47,LUXE,4,""+v("coins"),"Boutique • Œufs et accessoires",()->go(8));
        button(1080,y,166,47,LUXE,1,""+v("gems"),"Cristaux gagnés • Incubateur",()->go(4));
    }
    private void header() {
        a.box(35,51,1210,102,PANEL);
        a.box(93,12,104,121,PURPLE);
        a.diamond(145,133,"",true);
        tile(a,150,145,72,100);
        ribbon(a,640,55,330,96,"",35);
        a.text("Starling",640,35,48,0xffc7ff,300);
        gold("Familiers",640,79,36,275);
        wallet(false);
        if(tab!=0) ribbon(a,640,147,460,60,switch(tab) {
            case 1,2 -> "Collection & Bestiaire";
            case 4 -> "Incubateur d’œufs";
            default -> TABS[tab];
        },30);
        navigation(35,169,208);
    }
    private void navigation(int x,int y,int w) {
        String[] names={"Accueil","Caractéristiques","Collection","Bestiaire","Équipement","Compétences","Arbre de talents","Évolution","Fusion","Reproduction","Incubateur","Expéditions","Personnalisation","Échanges","Ouverture","Boutique","Administration"};
        int[] tabs={0,12,1,2,5,6,13,20,14,15,4,16,18,17,9,19,21};
        int[] icons={151,24,22,150,9,26,19,152,1,160,160,153,11,78,160,4,85};
        int count=t.getBoolean("op")?tabs.length:tabs.length-1;
        int active=tab==8?19:tab==3?20:tab==7?16:tab;
        int index=0;
        while(index<count && tabs[index]!=active) index++;
        sidebar.layout(x,y,w,600,count,9,index);
        for(int i=sidebar.first();i<sidebar.end();i++){
            int dest=tabs[i],top=y+(i-sidebar.first())*68;
            a.tab(x,top,w-26,56,icons[i],names[i],i==index);
            area(x,top,w-26,56,"",()->go(dest));
        }
        paintRail(a,sidebar);
    }

    private void cycle(int step) {
        int[] ids=mine();
        int index=java.util.Arrays.binarySearch(ids,selected);
        selected=ids[Math.floorMod(index+step,ids.length)];
        confirm="";
    }
    private void hero(int x,int y,int w,int h,int id) {
        scene(a,0,x,y,w,h);
        int size=Math.min(w*65/100,h*(h<300?42:59)/100);
        pet(a,id,x+w/2,y+h*69/100-size/2+size/16,size);
        label(name(id),x+w/2,y+34,30,w-94);
        a.text(RARITY[rarity(id)],x+w/2,y+(h<300?57:70),h<300?18:23,COLORS[rarity(id)],w-48);
    }
    private void home() {
        int id=selected,s=stage(t,id);
        hero(268,176,485,528,id);
        label("Niv. "+level(t,id),408,275,19,96);
        a.bar(464,266,197,level(t,id)==100?100:v("xp"+id)%100,100,0x369aff);
        arrow(300,416,-1,()->cycle(-1));
        arrow(721,416,1,()->cycle(1));
        int[] ids=mine();
        int first=java.util.Arrays.binarySearch(ids,id)/5*5;
        for(int i=0;i<5;i++) {
            int x=299+86*i;
            if(first+i<ids.length) {
                int pet=ids[first+i];
                card(a,pet,x,614,78,82,id==pet,false);
                area(x,614,78,82,name(pet),()->selected=pet);
            } else button(x,614,78,82,PANEL,17,"","Découvrir un familier",()->go(OPEN));
        }
        a.box(759,196,475,473,PANEL);
        ribbon(a,995,226,314,52,"Informations",25);
        a.box(774,268,217,198,TILE);
        a.box(1001,268,218,198,TILE);
        String[] stats={"Vie","Attaque","Défense","Vitesse","Magie"};
        int[] symbols={162,7,163,50,26};
        for(int i=0;i<5;i++) {
            int y=291+i*38;
            tile(a,symbols[i],797,y,32);
            label(stats[i],866,y,19,98);
            label(""+stat(t,id,i),959,y,20,45);
        }
        String[] texts={"Élément • "+ELEMENT[element(id)],"Fidélité • "+Math.min(100,50+level(t,id))+" %",
                "Stade • "+new String[]{"I","II","III","IV"}[s-1],"Évolution • "+s+"/4"};
        for(int i=0;i<4;i++) {
            tile(a,new int[]{eggIcon(element(id)),162,152,26}[i],1029,301+44*i,37);
            label(texts[i],1129,301+44*i,19,161);
        }
        ribbon(a,995,502,304,48,"Compétences",25);
        for(int i=0;i<4;i++) {
            int x=793+i*107;
            a.box(x,543,87,86,i<s?LUXE:PANEL);
            tile(a,i<s?new int[]{164,150,163,26}[i]:17,x+43,586,70);
            area(x,543,87,86,SKILLS[i]+" • "+skill(t,id,i)+"/5",()->go(6));
        }
        boolean active=v("active")==id;
        button(323,720,275,58,PURPLE,150,active?"Rappeler":"Invoquer","Un seul compagnon actif",()->send("summon",id,0));
        button(625,720,272,58,TILE,163,"Mode • "+MODE[v("mode"+id)],"Défensif, offensif ou passif",()->send("mode",id,0));
        button(923,720,240,58,LUXE,-1,"Libérer","Perte de la progression • +10 poudres",()->ask("release",id,0,"Libérer "+name(id)+" définitivement"));
    }

    private static String search(String s) {
        return Normalizer.normalize(s.toLowerCase(Locale.ROOT),Normalizer.Form.NFD).replaceAll("\\p{M}","");
    }
    private void collection() {
        int n=ownedCount(t),cap=v("capacity");
        int seen=(int)IntStream.range(0,COUNT).filter(i->t.getBoolean("seen"+i)).count();
        button(260,187,276,51,tab==1?PURPLE:TILE,150,"Ma collection  "+n+"/"+cap,"",()->go(1));
        button(547,187,286,51,tab==2?PURPLE:TILE,22,"Bestiaire  "+seen+"/"+COUNT,"",()->go(2));
        a.box(871,181,370,69,LUXE);
        label("Progression de collection",1012,200,20,255);
        a.bar(891,218,191,n,cap,0xd951fb);
        label(n*100/cap+" %",1124,227,18,70);
        a.icon(0,1192,215,64);
        area(871,181,370,69,"Sélectionner la prochaine prime disponible",()->{
            for(int i:mine()) if(!t.getBoolean("paid"+i)) { go(1); preview=selected=i; offset=java.util.Arrays.binarySearch(mine(),i)/20; return; }
            note("Toutes les primes disponibles ont été récupérées");
        });
        a.box(251,251,596,542,PANEL);
        button(263,265,186,41,TILE,-1,rank<0?"Toutes les raretés":RARITY[rank],"Clic • Changer de rareté",()->{rank=rank==5?-1:rank+1; offset=0;});
        button(459,265,185,41,TILE,-1,elementFilter<0?"Tous les éléments":ELEMENT[elementFilter],"Clic • Changer d’élément",()->{elementFilter=elementFilter==ELEMENT.length-1?-1:elementFilter+1;offset=0;});
        button(653,265,182,41,typing?PURPLE:PANEL,-1,typing?query+"|":query.isEmpty()?"Rechercher…":query,"Saisir un nom • Entrée pour terminer",()->typing=true);
        String q=search(query);
        var ids=IntStream.range(0,COUNT).filter(i->(tab==2 || owned(t,i)) && (rank<0 || rarity(i)==rank)
                && (elementFilter<0 || element(i)==elementFilter) && search(name(i)).contains(q)).boxed().toList();
        int pages=Math.max(1,(ids.size()+19)/20);
        offset=Math.min(pages-1,offset);
        if(!ids.contains(preview) && !ids.isEmpty()) preview=ids.get(0);
        for(int i=0;i<20;i++) {
            int x=265+(i%5)*115,y=318+(i/5)*106,idx=offset*20+i;
            if(idx>=ids.size()) {
                a.box(x,y,105,95,PANEL); a.icon(17,x+52,y+47,38);
                area(x,y,105,95,"Voir tous les familiers",()->go(2));
                continue;
            }
            int id=ids.get(idx);
            card(a,id,x,y,105,95,id==preview,!t.getBoolean("seen"+id));
            tile(a,eggIcon(element(id)),x+18,y+18,26);
            area(x,y,105,95,name(id)+" • "+RARITY[rarity(id)],()->{preview=id; if(owned(t,id)) selected=id;});
        }
        arrow(465,766,-1,()->offset=Math.floorMod(offset-1,pages));
        label(ids.isEmpty()?"Aucun résultat":(offset+1)+" / "+pages,552,766,22,125);
        arrow(641,766,1,()->offset=(offset+1)%pages);
        int id=preview;
        hero(862,266,379,241,id);
        area(862,266,379,241,owned(t,id)?"Afficher sur l’accueil":"Voir l’œuf associé",()->{
            if(owned(t,id)) { selected=id;go(0); } else { selectEgg(element(id));go(OPEN); }
        });
        a.box(862,510,226,130,TILE);
        gold("Informations",975,531,20,195);
        label("Élément • "+ELEMENT[element(id)],975,557,17,210);
        label(HABITAT[element(id)],975,583,17,210);
        label("Œuf • "+ELEMENT[element(id)],975,609,17,210);
        boolean paid=t.getBoolean("paid"+id);
        a.box(1098,510,143,130,LUXE);
        label("Récompense",1170,534,18,126);
        button(1106,553,127,44,paid?PANEL:PURPLE,1,"+50","Une fois par découverte",()->send("collection",id,0));
        a.text(paid?"Obtenue":owned(t,id)?"Récupérer":"À découvrir",1170,617,17,paid?GREEN:WHITE,130);
        a.box(862,650,379,135,PANEL);
        gold("Description",1052,673,22,330);
        label(id==0?"Vif et loyal, il réchauffe les nuits froides.":"Origine • "+HABITAT[element(id)],1052,703,18,350);
        label(owned(t,id)?"Niveau "+level(t,id)+"   •   Stade "+stage(t,id)+"/4":"À trouver dans un œuf • "+ELEMENT[element(id)],1052,733,18,340);
        label(owned(t,id)?"Portrait • Retour à l’accueil":"Portrait • Voir l’œuf associé",1052,761,16,330);
    }

    private void odds(int x,int y,int width) {
        a.box(x,y,width,195,PANEL);
        gold("Probabilités",x+width/2,y+22,21,width-16);
        for(int i=0;i<6;i++) {
            a.text("◆  "+RARITY[i],x+width/3,y+50+25*i,18,COLORS[i],width/2);
            label(ODDS[i]+" %",x+width-49,y+50+25*i,18,65);
        }
    }

    private void incubator() {
        scene(a,1,261,182,650,485);
        long end=t.getLong("timer"+slot),left=Math.max(0,end-now());
        int elem=end==0?egg:v("element"+slot);
        tile(a,eggIcon(elem),586,412,147);
        for(int i=0;i<3;i++) {
            int k=i,x=i==0?586:i==1?370:801;
            boolean unlocked=t.getBoolean("slot"+k);
            String title=!unlocked?""+i*500:t.getLong("timer"+i)==0?"Libre":t.getLong("timer"+i)<=now()?"Prêt":"En cours";
            button(x-66,493,132,44,slot==k?PURPLE:LUXE,unlocked?160:1,title,unlocked?"Sélectionner l’incubateur":"Débloquer cet emplacement",()->{
                if(unlocked) slot=k;
                else ask("unlock",k,0,k*500+" cristaux");
            });
        }
        a.box(414,548,344,108,LUXE);
        label(end==0?"Incubateur "+(slot+1):left==0?"Éclosion disponible":"Incubation en cours…",586,569,21,315);
        a.bar(440,590,292,end==0?0:(int)Math.max(0,HATCH-left),HATCH,0xea53ff);
        label(end==0?"Durée • 3 heures":clock(left),586,630,21,309);
        a.box(920,185,318,477,LUXE);
        tile(a,eggIcon(elem),979,239,92);
        gold("Œuf • "+ELEMENT[elem],1124,236,25,196);
        label("Familiers possibles",1079,304,20,270);
        int[] choices=IntStream.range(0,COUNT).filter(i->element(i)==elem).toArray();
        for(int i=0;i<3;i++) {
            int id=choices[i],x=944+i*94;
            card(a,id,x,326,81,70,false,false);
            area(x,326,81,70,name(id)+" • Voir le bestiaire",()->{go(2); elementFilter=elem; preview=id;});
        }
        odds(941,404,276);
        String offer=end==0?"Incuber":left==0?"Faire éclore":"Accélérer • 100";
        button(942,607,275,45,PURPLE,left>0?1:160,offer,left>0?"Finir maintenant • 100 cristaux":"",()->{
            if(end==0) send("incubate",slot,egg);
            else if(left==0) send("hatch",slot,0);
            else ask("speed",slot,0,"Terminer pour 100 cristaux");
        });
        a.box(259,680,694,119,PANEL);
        int total=IntStream.range(0,ELEMENT.length).map(i->v("egg"+i)).sum();
        gold("Mes œufs  ("+total+")",383,684,20,235);
        arrow(289,745,-1,()->egg=Math.floorMod(egg-1,ELEMENT.length));
        arrow(920,745,1,()->egg=(egg+1)%ELEMENT.length);
        for(int i=0;i<ELEMENT.length;i++) {
            int k=i,x=315+i*58;
            a.box(x,705,55,81,egg==i?AMBER:TILE);
            tile(a,eggIcon(i),x+28,739,49);
            label("×"+v("egg"+k),x+30,771,18,45);
            area(x,705,55,81,ELEMENT[k]+" • Sélectionner pour un emplacement libre",()->egg=k);
        }
        button(971,681,257,54,PURPLE,eggIcon(egg),"Ouverture","Ouvrir immédiatement • "+ELEMENT[egg],()->go(OPEN));
        button(971,742,257,54,TILE,0,"Obtenir des œufs","Boutique",this::eggShop);
    }

    private void holidayShop() {
        int elem=5+shopTheme, first=PetGear.first(elem);
        String title="Œuf • "+ELEMENT[elem];
        a.box(268,245,956,111,LUXE);
        tile(a,eggIcon(elem),329,300,102);
        gold(title,484,282,24,213);
        label("50 familiers",484,320,19,213);
        button(610,270,181,59,AMBER,4,""+FESTIVE_EGG_PRICE,"Acheter cet œuf",()->
                ask("holidayEgg",elem,0,title+" • "+FESTIVE_EGG_PRICE+" pièces"));
        button(803,270,198,59,TILE,22,"Bestiaire","Les 50 familiers",()->{
            go(2); elementFilter=elem; preview=ORIGINAL+(elem-6)*50;
        });
        button(1012,270,193,59,PURPLE,160,"Incuber","Mes œufs • "+v("egg"+elem),()->{egg=elem;go(4);});
        for(int i=0;i<15;i++) {
            int p=first+shopPage*15+i,x=268+i%5*193,y=368+i/5*113;
            boolean owned=PetGear.power(t,p)>0;
            a.box(x,y,184,106,owned?LUXE:TILE);
            gold(PetGear.name(p),x+92,y+22,17,168);
            tile(a,gearIcon(p),x+42,y+66,73);
            if(owned) {
                button(x+78,y+45,98,42,PURPLE,-1,PetGear.owner(t,p)<0?"Équiper":"Porté","Voir la pièce",()->{
                    go(5);setFilter=elem;gearFilter=-1;gearPage=(p-first)/14;piece=p;
                });
            } else {
                button(x+78,y+45,98,42,PANEL,4,""+PetGear.price(p),"Acheter • "+PetGear.name(p),()->
                        ask("holidayGear",p,0,PetGear.name(p)+" • "+PetGear.price(p)+" pièces"));
            }
        }
        int pages=Holiday.PER_THEME/15;
        arrow(528,746,-1,()->shopPage=Math.floorMod(shopPage-1,pages));
        gold("60 accessoires   •   "+(shopPage+1)+" / "+pages,746,746,23,342);
        arrow(964,746,1,()->shopPage=(shopPage+1)%pages);
    }

    private void shop() {
        for(int i=0;i<3;i++) {
            int k=i;
            button(269+323*i,188,309,47,i==shopTheme?PURPLE:TILE,i==0?160:eggIcon(5+i),
                    i==0?"Classique":ELEMENT[5+i],"",()->{shopTheme=k;shopPage=0;});
        }
        if(shopTheme!=0) { holidayShop(); return; }
        for(int i=0;i<9;i++) {
            int k=i,x=269+i%3*323,y=246+i/3*145;
            if(i==6) {
                button(x,y,309,134,LUXE,160,"Tous les œufs","Voir les dix types d’œufs",this::eggShop);
                continue;
            }
            int price=i<6?200:i==7?1000:100;
            String name=i<6?"Œuf • "+ELEMENT[i]:i==7?"10 places":"5 poudres astrales";
            a.box(x,y,309,134,PANEL);
            tile(a,i<6?154+i:i==7?22:26,x+54,y+69,87);
            gold(name,x+198,y+39,21,197);
            button(x+107,y+68,181,49,LUXE,4,""+price,"Acheter avec des pièces",()->ask("shop",k,0,name+" • "+price+" pièces"));
        }
        button(270,703,297,66,PURPLE,160,"Ouverture","Mes œufs",()->go(OPEN));
        button(589,703,298,66,TILE,160,"Incubateur","",()->go(4));
        button(907,703,311,66,TILE,9,"Équipement","Acheter ou améliorer des pièces",()->go(5));
    }

    private void management() {
        int id=selected,s=stage(t,id);
        hero(266,194,449,510,id);
        arrow(299,439,-1,()->cycle(-1));
        arrow(682,439,1,()->cycle(1));
        a.box(294,582,393,100,PANEL);
        gold("Niveau "+level(t,id)+"   •   Stade "+s+"/4",490,612,23,360);
        label("Poudre astrale • "+v("dust"),490,652,21,360);
        button(293,713,393,54,TILE,0,"Boutique","",()->go(8));
        a.box(733,194,493,576,PANEL);
        if(tab==3) {
            gold("Évolution du familier",980,242,31,435);
            for(int i=0;i<4;i++) {
                int x=810+i*111;
                a.diamond(x,322,""+(i+1),s>i);
                label(i==0?"Départ":"Niv. "+i*5,x,383,20,103);
            }
            gold(s==4?"Stade maximal":"Prochain stade • Niveau "+s*5,980,460,24,433);
            label("Chaque stade débloque une compétence",980,512,20,440);
            label("et augmente les statistiques.",980,546,20,440);
            a.bar(795,595,370,level(t,id),s==4?1:s*5,0xda50ed);
            if(s<4) button(788,660,384,64,PURPLE,152,"Évoluer • "+s*10+" poudres","",()->ask("evolve",id,0,"Évolution"));
            else button(788,660,384,64,PURPLE,26,"Compétences","",()->go(6));
        } else if(tab==6) {
            for(int i=0;i<4;i++) {
                int k=i,y=213+136*i;
                a.box(748,y,463,121,TILE);
                tile(a,new int[]{164,150,163,26}[i],805,y+60,85);
                gold(SKILLS[i]+"   "+skill(t,id,i)+"/5",930,y+33,21,170);
                label(new String[]{"+5 attaque","+4 vitesse","+4 défense","+10 magie"}[i],930,y+82,18,176);
                button(1026,y+34,164,54,i<s?PURPLE:PANEL,i<s?26:17,i<s?"5 poudres":"Stade "+(i+1),"",()->{
                    if(k<s) ask("skill",id,k,"Améliorer "+SKILLS[k]); else go(3);
                });
            }
        } else {
            int away=v("away");
            for(int i=0;i<3;i++) {
                int k=i,y=218+180*i;
                a.box(749,y,460,158,TILE);
                tile(a,new int[]{153,1,31}[i],808,y+75,85);
                gold(ROUTES[i],952,y+37,23,196);
                label(TRAVEL[i]/60+" min • "+(i+1)+" × "+ELEMENT[i],950,y+80,18,188);
                label(100*(i+1)*(i+1)+" pièces • "+50*(i+1)+" XP",950,y+119,17,198);
                if(away<0) button(1050,y+52,142,54,PURPLE,-1,"Partir","Le familier sera rappelé",()->ask("travel",id,k,"Envoyer "+name(id)));
                else if(v("route")==k) {
                    long left=t.getLong("arrival")-now();
                    label(name(away),1118,y+32,16,146);
                    button(1050,y+55,142,54,left<=0?READY:PANEL,-1,left<=0?"Récupérer":clock(left),"",()->send("return",away,0));
                } else label("Occupé",1118,y+76,18,130);
            }
        }
    }

    private int[] gearList() {
        return IntStream.range(0,PetGear.SIZE).filter(i->(gearFilter<0 || gearFilter==PetGear.slot(i))
                && (setFilter<0 || setFilter==PetGear.set(i))).toArray();
    }
    private void equipment() {
        int id=selected,p=piece,s=PetGear.set(p),lv=PetGear.power(t,p),wearer=PetGear.owner(t,p);
        hero(264,187,438,360,id);
        arrow(292,381,-1,()->cycle(-1));
        arrow(675,381,1,()->cycle(1));
        int[] xs={330,483,633,386,576};
        for(int i=0;i<5;i++) {
            int k=i,x=xs[i],y=i<3?518:619,worn=PetGear.worn(t,id,i);
            a.box(x-45,y-44,90,88,worn==p?AMBER:LUXE);
            tile(a,worn<0?new int[]{74,9,55,77,8}[i]:gearIcon(worn),x,y,worn<0?45:80);
            area(x-45,y-44,90,88,SLOT_HINT[k],()->{
                setFilter=-1; gearFilter=k; piece=worn<0?k:worn;
                gearPage=(int)IntStream.of(gearList()).filter(it->it<piece).count()/14;
            });
        }
        tile(a,150,481,603,70);
        a.box(263,688,438,95,PANEL);
        for(int i=0;i<PetGear.SET.length;i++) {
            int k=i;
            button(273+i%4*106,694+i/4*43,100,39,i==setFilter?PURPLE:TILE,-1,PetGear.SET[i],"Filtrer par ensemble",()->{
                gearFilter=-1;gearPage=0;
                setFilter=setFilter==k?-1:k;
                piece=setFilter<0?0:PetGear.first(k);
            });
        }
        a.box(717,187,523,225,LUXE);
        int owned=(int)IntStream.range(0,PetGear.SIZE).filter(i->PetGear.power(t,i)>0).count();
        label("Inventaire  "+owned+"/"+PetGear.SIZE,826,214,21,201);
        for(int i=-1;i<5;i++) {
            int k=i,x=937+(i+1)*49;
            a.box(x,195,43,39,gearFilter==i && setFilter<0?PURPLE:PANEL);
            if(i<0) label("Tous",x+22,214,15,37);
            else tile(a,166+i,x+21,214,35);
            area(x,195,43,39,i<0?"Tous":SLOT_HINT[i],()->{gearFilter=k;setFilter=-1;gearPage=0;piece=Math.max(0,k);});
        }
        int[] list=gearList();
        int pages=(list.length+13)/14;
        for(int i=0;i<14 && gearPage*14+i<list.length;i++) {
            int item=list[gearPage*14+i],x=732+i%7*71,y=244+i/7*68;
            a.box(x,y,64,61,p==item?AMBER:PANEL);
            tile(a,gearIcon(item),x+32,y+30,57);
            if(PetGear.power(t,item)==0) a.icon(17,x+52,y+47,27);
            if(item>=30 && item<Holiday.FIRST) gold("★",x+12,y+14,18,20);
            if(PetGear.owner(t,item)>=0) a.icon(18,x+51,y+12,24);
            area(x,y,64,61,PetGear.name(item),()->piece=item);
        }
        button(816,379,68,29,PANEL,-1,"‹","Page précédente",()->gearPage=Math.floorMod(gearPage-1,pages));
        label("Page "+(gearPage+1)+" / "+pages,977,393,17,170);
        button(1070,379,68,29,PANEL,-1,"›","Page suivante",()->gearPage=(gearPage+1)%pages);
        a.box(717,425,523,359,LUXE);
        ribbon(a,978,444,327,43,"Équipement sélectionné",20);
        tile(a,gearIcon(p),779,522,90);
        gold(PetGear.name(p),921,495,20,180);
        label("Niv. requis • "+PetGear.required(p),921,527,17,175);
        label("Qualité • "+lv+"/5",921,557,17,175);
        a.box(733,585,267,101,PANEL);
        label(new String[]{"Vie","Attaque","Défense","Vitesse","Magie"}[PetGear.slot(p)]+"  +"+((lv==0?2:0)+PetGear.base(t,p))*(PetGear.slot(p)==0?10:1),865,611,20,241);
        label(wearer<0?"Poudre • "+v("dust"):name(wearer),865,651,18,245);
        a.box(1017,478,206,208,PANEL);
        int n=PetGear.pieces(t,id,s);
        gold("Set "+PetGear.SET[s],1120,509,22,187);
        label("Équipé • "+n+"/5",1120,554,19,187);
        a.text("2 • +10 % "+PetGear.BONUS[s],1120,598,17,n>=2?GREEN:LILAC,186);
        a.text("4 • +20 % vitesse",1120,643,17,n>=4?GREEN:LILAC,186);
        if(lv==0) button(735,707,162,55,LUXE,4,""+PetGear.price(p),"Acheter cette pièce",()->ask("purchase",id,p,"Acheter • "+PetGear.price(p)+" pièces"));
        else button(735,707,162,55,PURPLE,9,"Équiper","Remplace la pièce portée",()->send("equip",id,p));
        button(905,707,164,55,TILE,152,"Améliorer",lv*5+" poudres",()->ask("upgrade",id,p,"Améliorer • "+lv*5+" poudres"));
        button(1077,707,144,55,LUXE,-1,"Retirer","",()->send("remove",id,p));
    }

    private void opening() {
        scene(a,2,235,77,810,746);
        button(36,31,104,59,LUXE,28,"","Retour",()->{
            if(previous==19) eggShop();
            else go(previous);
        });
        wallet(true);
        a.text("Starling",640,58,65,0xffcbff,430);
        ribbon(a,640,138,528,80,"Ouverture de Familier",37);
        a.box(26,182,288,598,LUXE);
        gold("Mes œufs",170,210,25,263);
        sections.layout(39,237,263,523,ELEMENT.length,8,egg);
        for(int i=sections.first();i<sections.end();i++) {
            int k=i,y=237+67*(i-sections.first()),stock=v("egg"+i);
            button(40,y,235,54,egg==i?PURPLE:PANEL,eggIcon(i),"","Œuf • "+ELEMENT[i],()->selectEgg(k));
            label(ELEMENT[i],147,y+27,20,105);
            a.text("× "+stock,236,y+27,19,stock>0?GOLD:0xb8a5c4,61);
        }
        paintRail(a,sections);
        a.box(964,220,292,468,LUXE);
        gold("Récompenses possibles",1110,256,22,272);
        int[] choices=IntStream.range(0,COUNT).filter(i->element(i)==egg).toArray();
        int pages=(choices.length+7)/8;
        poolPage=Math.floorMod(poolPage,pages);
        for(int i=0;i<8;i++) {
            int index=poolPage*8+i;
            if(index>=choices.length) break;
            int id=choices[index],x=980+i%4*66,y=290+i/4*70;
            card(a,id,x,y,60,64,false,false);
            area(x,y,60,64,name(id)+" • "+RARITY[rarity(id)],()->{go(2);preview=id;offset=id/20;});
        }
        button(997,437,224,34,PANEL,-1,"Liste "+(poolPage+1)+"/"+pages+"   ›","Page suivante",()->poolPage=(poolPage+1)%pages);
        odds(980,481,260);
        button(469,608,342,59,LUXE,eggIcon(egg),"Œuf • "+ELEMENT[egg],"Obtenir des œufs",this::eggShop);
        openButton(337,1);
        openButton(652,10);
    }

    private void openButton(int x,int count) {
        int stock=v("egg"+egg);
        boolean ready=stock>=count;
        String cost=count==1?"1 œuf":"10 œufs";
        String hint=ready?"Ouvrir • "+ELEMENT[egg]:"Stock insuffisant • "+ELEMENT[egg]+" • "+stock+" / "+count;
        button(x,694,288,86,ready?PURPLE:PANEL,ready?eggIcon(egg):17,"Ouvrir "+cost,hint,()->{
            if(ready) send("open",egg,count);
            else note(hint);
        });
    }

    private void startSpin() {
        origin=tab;
        wins=t.getIntArray("last");
        if(wins.length==0) return;
        reel=new int[38];
        int pool=4+v("lastEgg");
        int[] choices=IntStream.range(0,COUNT).filter(i->inPool(i,pool)).toArray();
        for(int i=0;i<reel.length;i++) reel[i]=choices[(i*7+v("draw"))%choices.length];
        reel[34]=wins[0];
        hover.dismiss();spinStart=System.currentTimeMillis();
        go(SPIN);
    }

    private void reveal() {
        a.text("Starling",640,98,79,0xffc7ff,540);
        ribbon(a,640,205,716,110,"Ouverture de Familier",48);
        if(tab==SPIN) {
            a.box(73,315,1134,266,LUXE);
            a.box(84,328,1112,240,PANEL);
            a.diamond(640,303,"",true);
            a.diamond(640,594,"",true);
            button(406,667,468,94,PURPLE,-1,"Passer","Afficher le résultat",()->go(RESULT));
        } else {
            for(int i=0;i<wins.length;i++) {
                int id=wins[i],size=wins.length==1?268:139,x=wins.length==1?506:114+i%5*226,y=285+i/5*172;
                card(a,id,x,y,size,size,true,false);
                a.text(name(id),x+size/2,y+size+15,wins.length==1?28:17,COLORS[rarity(id)],wins.length==1?480:211);
                area(x,y,size,size,name(id)+" • "+RARITY[rarity(id)],()->{selected=id;go(0);});
            }
            gold(v("duplicates")==0?"Nouveaux compagnons !":v("duplicates")+" doublon(s) • +100 XP et 5 poudres par doublon",640,654,23,860);
            button(299,697,307,66,TILE,28,"Retour","",()->go(origin));
            button(660,697,322,66,PURPLE,150,"Collection","",()->{selected=wins[0];go(1);});
        }
    }

    // Only the moving strip is drawn per frame. The result is already committed server-side.
    private void carousel(GuiGraphics gg) {
        double seconds=Math.min(1,Math.max(0,(System.currentTimeMillis()-spinStart)/4100d));
        double center=34-31*Math.pow(1-seconds,3);
        // Forge 1.20.1 scissor rectangles use GUI coordinates, independent of the current pose.
        gg.enableScissor(Math.round(width*.5f-553*scale()),Math.round(height*.5f-96*scale()),
                Math.round(width*.5f+553*scale()),Math.round(height*.5f+140*scale()));
        for(int i=0;i<reel.length;i++) {
            int x=640+(int)Math.round((i-center)*222);
            if(x< -22 || x>1302) continue;
            gg.fill(x-108,336,x+108,560,0xff9a5bb5);
            gg.fill(x-102,342,x+102,554,0xff200d32);
            gg.blit(new ResourceLocation("starling","textures/gui/"+portraitPath(reel[i])+".png"),x-100,348,0,0,200,200,200,200);
        }
        gg.disableScissor();
        for(int d=0;d<6;d++) gg.renderOutline(529+d,332+d,222-d*2,232-d*2,0xffffce64);
    }
    private void lab(){
        if(tab==21 && !t.getBoolean("op")){go(0);return;}
        int sheet=new int[]{5,1,4,9,7,10,8,2,11,6}[tab-12];
        a.g.drawImage(CrateArt.sheet("familier"+sheet),0,0,W,H,null);
        int id=selected;
        a.box(8,108,211,711,PANEL);
        gold(name(id),112,136,17,116);
        arrow(30,139,-1,()->cycle(-1));arrow(197,139,1,()->cycle(1));
        label("Niv. "+level(t,id)+" • "+v("dust")+" poudres",113,168,15,184);
        navigation(14,190,199);
        switch(tab){
            case 12 -> stats(id);
            case 13 -> tree(id);
            case 14,15 -> family(id);
            case 16 -> map(id);
            case 17 -> trades(id);
            case 18 -> customize(id);
            case 19 -> market();
            case 20 -> upgrade(id);
            case 21 -> operators();
        }
    }
    private void panel(int x,int y,int w,int h,String line){
        a.box(x,y,w,h,PANEL);
        label(line,x+w/2,y+h/2,20,w-16);
    }
    private void portrait(int id,int x,int y,int w,int h){
        scene(a,0,x,y,w,h);
        pet(a,id,x+w/2,y+h/2,Math.min(w,h)-12);
        panel(x+4,y+h-48,w-8,43,name(id));
    }
    private void stats(int id){
        portrait(id,261,156,615,445);
        arrow(321,509,-1,()->cycle(-1));arrow(820,509,1,()->cycle(1));
        a.box(249,623,631,183,LUXE);
        gold(RARITY[rarity(id)]+" • "+ELEMENT[element(id)]+" • Stade "+stage(t,id)+"/4",567,666,25,596);
        a.bar(301,704,538,v("xp"+id),9900,0xd644fa);
        label("Niveau "+level(t,id)+" / 100 • "+v("xp"+id)+" XP",570,765,22,509);
        a.box(894,147,365,630,LUXE);
        gold("Statistiques",1074,185,26,317);
        String[] names={"Vie","Attaque","Défense","Vitesse","Magie"};
        for(int i=0;i<5;i++){
            a.icon(new int[]{12,7,9,27,19}[i],933,243+i*52,36);
            label(names[i]+"   "+stat(t,id,i),1087,243+i*52,23,247);
        }
        gold("Bonus permanents",1075,523,24,305);
        label("Fusion  +"+25*v("fusion"+id)+" %",1075,568,22,308);
        label("Ascension  +"+10*v("asc"+id)+" %",1075,613,22,308);
        button(919,676,314,58,PURPLE,19,"Arbre de talents","",()->go(13));
    }
    private void tree(int id){
        panel(928,113,332,58,"Points • "+PetLab.points(t,id));
        int[][] coords={{418,569,483,454,380,392,504,335},{637,500,637,404,637,310,637,194},{868,567,798,453,907,392,790,332}};
        for(int branch=0;branch<3;branch++){
            int b=branch,n=v("branch"+b+"_"+id);
            for(int j=0;j<4;j++){
                int x=coords[b][2*j],y=coords[b][2*j+1];
                int max=j==3?3:4;
                a.box(x-38,y-38,76,87,n>=4*j?b==option?AMBER:PURPLE:PANEL);
                int[][] icons={{7,13,10,55},{19,6,27,11},{9,12,24,61}};
                a.icon(n<4*j?17:icons[b][j],x,y-8,43);
                label(Math.min(max,Math.max(0,n-j*4))+" / "+max,x,y+30,17,60);
                area(x-38,y-38,76,87,PetLab.PATHS[b],()->option=b);
            }
            button(281+b*232,697,223,104,b==option?AMBER:TILE,-1,PetLab.PATHS[b]+" "+n+"/15","",()->option=b);
        }
        a.box(1025,199,247,496,LUXE);
        a.icon(new int[]{7,19,9}[option],1147,284,100);
        gold(PetLab.PATHS[option],1147,374,24,209);
        label(new String[]{"Attaque","Magie et vitesse","Vie et défense"}[option],1147,432,21,209);
        label("+2 % par point",1147,488,20,209);
        button(1048,583,201,65,READY,-1,"Améliorer","1 point",()->send("labTree",id,option));
    }
    private void partner(int delta,boolean all){
        if(all){partner=Math.floorMod(partner+delta,COUNT);return;}
        int[] ids=mine();
        partner=ids[Math.floorMod(java.util.Arrays.binarySearch(ids,partner)+delta,ids.length)];
    }
    private void family(int id){
        boolean fuse=tab==14;
        int other=fuse?id:partner;
        portrait(id,310,158,228,247);portrait(other,669,158,223,247);
        if(!fuse){arrow(643,303,-1,()->partner(-1,false));arrow(909,303,1,()->partner(1,false));}
        a.box(951,148,308,628,LUXE);
        gold(fuse?"Fusion":"Reproduction",1106,194,26,282);
        pet(a,id,1106,289,123);
        label(fuse?"Doublons • "+v("copy"+id):"Élément de l’un des parents",1106,389,20,273);
        label(fuse?"Bonus actuel • "+25*v("fusion"+id)+" %":"Durée • 12 h",1106,442,20,274);
        label(fuse?"+25 % par fusion":"Parents conservés",1106,497,20,270);
        gold((fuse?10:5)+" poudres astrales",1106,573,21,273);
        if(fuse){
            portrait(id,458,439,303,262);
            panel(477,700,269,48,"Fusion • "+v("fusion"+id)+" / 4");
            panel(313,759,582,70,"Consomme un doublon de la même espèce");
            button(970,668,271,75,READY,-1,"Fusionner","",()->ask("labFuse",id,0,"Fusion"));
        }else{
            boolean birth=t.contains("birth");
            a.box(327,554,584,269,LUXE);
            gold(birth?"Naissance • "+ELEMENT[v("child")]:"Familiers possibles",618,587,22,539);
            for(int i=0;i<4;i++){
                int elem=birth?v("child"):element(i<2?id:other);
                pet(a,POOLS[4+elem][i+1][0],402+141*i,679,116);
            }
            label(birth?clock(t.getLong("birth")-now()):"Choisis deux parents différents",617,778,23,532);
            button(964,656,282,78,READY,-1,birth?"Accueillir":"Reproduire","",()->ask(birth?"labBirth":"labBreed",id,other,"Naissance"));
        }
    }
    private void map(int id){
        int[] active=t.getIntArray("team");
        boolean away=active.length>0;
        if(away)option=v("map");
        panel(1000,34,209,59,"Équipe • "+(away?active.length:PetLab.team(t,id).length)+"/3");
        int[] xs={335,549,735,398,662},ys={248,217,274,381,389};
        for(int i=0;i<5;i++){
            int k=i;
            button(xs[i],ys[i],187,66,option==i?AMBER:LUXE,-1,PetLab.MAP[i],"Niv. "+PetLab.MIN[i],()->option=k);
        }
        a.box(256,502,673,300,PANEL);
        int[] crew=away?active:PetLab.team(t,id);
        for(int i=0;i<crew.length;i++){
            int member=crew[i],x=284+156*i;
            card(a,member,x,541,137,150,i==0,false);
            area(x,541,137,150,name(member),()->{if(!away)send("labJoin",id,member);});
        }
        if(!away){
            card(a,partner,765,541,134,150,false,false);
            arrow(756,614,-1,()->partner(-1,false));arrow(906,614,1,()->partner(1,false));
            button(598,721,283,48,PURPLE,-1,"Ajouter • "+name(partner),"",()->send("labJoin",id,partner));
        }
        button(283,721,278,48,TILE,-1,"Trajets classiques","",()->go(7));
        a.box(950,132,309,642,LUXE);
        gold(PetLab.MAP[option],1105,187,26,280);
        scene(a,option%3,969,232,272,151);
        label("Niveau minimum • "+PetLab.MIN[option],1105,426,20,260);
        label("Pièces • "+250*crew.length*(1+option),1105,480,22,270);
        label("Poudres • "+crew.length*(1+option),1105,533,21,280);
        gold(away?clock(t.getLong("endTeam")-now()):2*(1+option)+" h",1105,599,23,269);
        button(972,671,265,68,READY,-1,away?"Récupérer":"Lancer l’expédition","",()->ask(away?"labCollect":"labTrip",id,option,"Expédition"));
    }
    private void trades(int id){
        int[] players=t.getIntArray("players");
        a.box(251,138,995,478,PANEL);
        gold("Proposer un échange",751,182,26,787);
        portrait(id,298,222,286,244);portrait(partner,689,222,286,244);
        arrow(652,343,-1,()->partner(-1,true));arrow(1015,343,1,()->partner(1,true));
        button(1046,252,174,51,TILE,-1,"−10","",()->partner(-10,true));
        button(1046,321,174,51,TILE,-1,"+10","",()->partner(10,true));
        button(319,494,281,57,TILE,-1,"Annuler mon offre","",()->send("tradeCancel",0,0));
        button(683,494,278,57,READY,-1,"Publier","Échange définitif si accepté",()->ask("tradeOffer",id,partner,"Offrir "+name(id)+" contre "+name(partner)));
        label("Dernier échange • "+t.getString("deal"),742,584,18,858);
        a.box(242,629,1003,195,LUXE);
        gold("Offres en ligne",744,655,22,868);
        int[] offers=java.util.Arrays.stream(players).filter(n->v("p"+n+"give")>0).toArray();
        if(offers.length==0){label("Aucune offre active",736,731,22,740);return;}
        offset=Math.floorMod(offset,offers.length);
        int player=offers[offset];String k="p"+player;
        String line=t.getString(k)+" • "+name(v(k+"give")-1)+" niv. "+v(k+"level")+" contre "+name(v(k+"want")-1);
        label(line,741,705,20,821);
        arrow(301,731,-1,()->offset--);arrow(1182,731,1,()->offset++);
        button(564,745,347,55,PURPLE,-1,"Accepter l’échange","",()->ask("tradeAccept",player,v(k+"token"),line));
    }
    private void customize(int id){
        int[] skins={id,250+id%50,300+id%50};
        String[] tabs={"Skins","Accessoires","Effets","Animations"};
        for(int i=0;i<4;i++){
            int k=i;button(240+i*247,127,241,50,option==i?PURPLE:TILE,-1,tabs[i],"",()->{if(k==1)go(5);else option=k;});
        }
        portrait(skins[v("skin"+id)],254,208,715,263);
        a.box(992,195,268,595,LUXE);
        gold("Personnalisation",1126,247,22,240);
        pet(a,skins[v("skin"+id)],1125,394,181);
        label(name(id),1126,532,22,233);
        button(1018,637,216,54,TILE,-1,"Équipement","",()->go(5));
        a.box(229,488,753,309,PANEL);
        String key=option==0?"skin":option==2?"fx":"pose";
        for(int i=0;i<3;i++){
            int k=i,x=253+i*242;
            String title=option==0?name(skins[i]):option==2?new String[]{"Sans effet","Étoiles","Cœurs"}[i]:new String[]{"Normal","En mouvement","Dynamique"}[i];
            card(a,option==0?skins[i]:id,x,521,216,165,v(key+id)==i,false);
            button(x,702,216,56,v(key+id)==i?READY:TILE,-1,title,"Appliquer",()->send(option==0?"labSkin":option==2?"labFx":"labPose",id,k));
        }
    }
    private void market(){
        panel(908,14,350,55,v("coins")+" pièces • "+v("gems")+" cristaux");
        String[] groups={"Familiers","Œufs","Équipement","Consommables","Packs"};
        for(int i=0;i<5;i++){
            int k=i;
            button(224+i*147,177,142,54,option==i?AMBER:PANEL,-1,groups[i],"",()->{option=k;offset=0;});
        }
        a.box(221,246,752,474,PANEL);
        a.box(978,143,291,656,LUXE);
        int id=preview;
        if(option==1) {
            gold("Œuf • "+ELEMENT[egg],1123,207,26,252);
            tile(a,eggIcon(egg),1123,355,202);
            label("En stock • "+v("egg"+egg),1123,491,24,245);
            gold(eggPrice(egg)+" pièces",1123,539,22,247);
            button(998,596,253,66,PURPLE,160,"Ouverture","Voir les récompenses",()->go(OPEN));
            button(998,678,253,66,TILE,160,"Incubateur","Sélectionner cet œuf",()->go(4));
        } else {
            portrait(id,994,181,258,258);
            label(RARITY[rarity(id)],1123,479,21,240);
            for(int i=0;i<3;i++)label(new String[]{"Vie","Attaque","Défense"}[i]+" • "+stat(t,id,i),1123,536+i*46,21,245);
            button(998,683,253,66,READY,1,owned(t,id)?"Obtenu":"Acheter • "+PetLab.price(id),"",()->ask("labBuy",id,0,name(id)));
        }
        if(option==0){
            offset=Math.floorMod(offset,(COUNT+7)/8);
            for(int i=0;i<8 && 8*offset+i<COUNT;i++){
                int k=(8*offset+i+250)%COUNT,x=235+i%4*182,y=259+i/4*211;
                card(a,k,x,y,171,149,id==k,false);
                area(x,y,171,198,name(k),()->preview=k);
                label(name(k),x+85,y+169,17,170);
                gold(PetLab.price(k)+" cristaux",x+85,y+192,16,166);
            }
            arrow(261,696,-1,()->offset--);arrow(934,696,1,()->offset++);
            label((offset+1)+" / "+((COUNT+7)/8),597,695,18,160);
        }else if(option==1){
            for(int i=0;i<ELEMENT.length;i++){
                int k=i,x=237+i%5*145,y=267+i/5*210,price=eggPrice(i);
                tile(a,eggIcon(i),x+68,y+51,99);
                label("Stock • "+v("egg"+i),x+68,y+111,17,135);
                area(x,y,138,125,"Voir l’œuf • "+ELEMENT[i],()->selectEgg(k));
                button(x,y+128,138,59,i==egg?PURPLE:TILE,-1,ELEMENT[i],"Acheter • "+price+" pièces",()->{
                    selectEgg(k);
                    ask(k<6?"shop":k<8?"holidayEgg":"labEgg",k,k<8?0:k,"Œuf "+ELEMENT[k]+" • "+price+" pièces");
                });
            }
        }else {
            button(322,428,550,74,PURPLE,0,option==4?"Pack • 2 œufs et 15 poudres • 1 800 pièces":option==2?"Boutique des accessoires":"Œufs, places et poudres","",()->{
                if(option==4)ask("labPack",0,0,"1 800 pièces");else {shopTheme=option==2?1:0;go(8);}
            });
        }
        button(236,739,718,68,LUXE,0,"Boutique classique • Halloween et Noël","",()->go(8));
    }
    private void upgrade(int id){
        portrait(id,289,209,263,301);portrait(id,625,209,271,301);
        button(288,133,277,58,AMBER,-1,"Évolution","",()->go(3));
        button(590,133,315,58,PURPLE,-1,"Ascension","",()->note("Stade IV • 40 poudres"));
        panel(264,568,653,143,"Stade "+stage(t,id)+"/4 • Niveau requis "+stage(t,id)*5+" • "+10*stage(t,id)+" poudres");
        area(404,718,387,73,"Évoluer",()->ask("evolve",id,0,"Évolution"));
        panel(965,240,278,81,v("asc"+id)+" → "+Math.min(5,1+v("asc"+id)));
        panel(972,332,269,234,"+10 % par ascension");
        panel(961,584,289,96,"Stade IV • 40 poudres");
        area(973,696,270,74,"Ascension",()->ask("labAsc",id,0,"40 poudres"));
    }
    private void operators(){
        int[] ids=t.getIntArray("players");
        if(ids.length==0)return;
        partner=Math.floorMod(partner,ids.length);
        int target=ids[partner];offset=Math.floorMod(offset,(COUNT+9)/10);
        a.box(221,139,695,670,PANEL);
        button(264,165,604,59,PURPLE,-1,"Joueur • "+t.getString("p"+target),"Joueur suivant",()->partner++);
        for(int i=0;i<10;i++){
            int k=offset*10+i,x=233+i%5*135,y=264+i/5*208;
            card(a,k,x,y,124,145,k==preview,false);
            label(name(k),x+61,y+166,16,119);area(x,y,124,182,name(k),()->preview=k);
        }
        arrow(331,732,-1,()->offset--);arrow(793,732,1,()->offset++);
        label((offset+1)+" / "+COUNT/10,559,732,21,190);
        a.box(934,138,333,671,LUXE);
        pet(a,preview,1098,241,173);gold(name(preview),1099,352,21,302);
        String[] actions={"opGive","opTrain","opPoint","opDust","opEgg","opEnd"};
        String[] labels={"Donner / Dupliquer","+1 niveau","+1 point","+10 poudres","Donner un œuf","Finir les expéditions"};
        for(int i=0;i<6;i++){
            int k=i;
            button(955,395+i*63,291,52,TILE,-1,labels[i],"",()->ask(actions[k],target,preview,labels[k]));
        }
    }
}
