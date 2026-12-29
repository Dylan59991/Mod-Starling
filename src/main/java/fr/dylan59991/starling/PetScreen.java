package fr.dylan59991.starling;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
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

final class PetScreen extends Screen {
    private static final String[] TABS={"Accueil","Collection","Bestiaire","Évolution","Incubateur",
            "Équipement","Compétences","Expéditions","Boutique"};
    private static final int[] ICONS={151,22,150,152,160,9,26,153,0};
    private static final int OPEN=9,SPIN=10,RESULT=11;
    private static final int W=1280,H=852;
    private record Area(Rectangle bounds,String hint,Runnable action) {}
    private final List<Area> areas=new ArrayList<>();
    private CompoundTag t;
    private PassArt a;
    private DynamicTexture texture;
    private ResourceLocation location;
    private boolean dirty=true,typing;
    private int shopTheme,shopPage;
    private static final String[] SLOT_HINT={"Collier / Écharpe","Plastron / Harnais","Bottes / Cape","Médaillon / Chapeau / Couronne","Ailes"};
    private int tab,selected,preview,offset,rank=-1,elementFilter=-1,egg,slot,type,previous,ticks,poolPage;
    private String query="",notice="",confirm="";
    private long updated,until,deadline,spinStart;
    private int[] wins={};
    private int[] reel;
    private int origin;
    private int piece,gearFilter=-1,gearPage,setFilter=-1;

    private PetScreen(CompoundTag state) {
        super(Component.literal("Starling • Familiers"));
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
    private void note(String s) { notice=s; until=System.currentTimeMillis()+2800; }
    private void go(int next) {
        typing=false; confirm=""; offset=0; dirty=true;
        if(next==1 || next==2) { query=""; rank=elementFilter=-1; preview=selected; }
        if(next==OPEN) previous=tab;
        tab=next;
    }
    private void send(String action,int id,int option) {
        PetNetwork.send(new PetNetwork.Request(action,id,option,v("rev")));
    }
    private void ask(String action,int id,int option,String label) {
        String key=action+"/"+id+"/"+option;
        long ms=System.currentTimeMillis();
        if(key.equals(confirm) && ms<deadline) {
            confirm=""; until=0; send(action,id,option);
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
        if(++ticks%20==0 && (tab==4 || tab==7)) dirty=true;
        if(ticks%140==0 && tab!=SPIN && tab!=RESULT) send("sync",0,0);
        if(tab==SPIN && System.currentTimeMillis()-spinStart>=4600) go(RESULT);
    }
    @Override public void removed() {
        if(location!=null) minecraft.getTextureManager().release(location);
        texture=null; location=null; dirty=true;
    }
    private float scale() { return Math.min(width/(float)W,height/(float)H); }
    private Area at(double x,double y) {
        double u=(x-width*.5)/scale()+640, v=(y-height*.5)/scale()+426;
        for(var area:areas) if(area.bounds.contains(u,v)) return area;
        return null;
    }
    @Override public boolean mouseClicked(double x,double y,int b) {
        if(b!=0) return false;
        Area hit=at(x,y);
        typing=false; dirty=true;
        if(hit==null) return false;
        hit.action.run();
        return true;
    }
    @Override public boolean mouseScrolled(double x,double y,double delta) {
        int step=delta<0?1:-1;
        if(tab==1 || tab==2) offset=Math.max(0,offset+step);
        else if(tab==0) cycle(step);
        else if(tab==8 && shopTheme>0) shopPage=Math.floorMod(shopPage+step,Holiday.PER_THEME/15);
        else if(tab==5) gearPage=Math.floorMod(gearPage+step,(gearList().length+13)/14);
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
        String msg=System.currentTimeMillis()<until?notice:hit==null?"":hit.hint;
        if(!msg.isBlank()) {
            float k=Math.min(1f,(width-8f)/font.width(msg));
            gg.pose().pushPose();
            gg.pose().translate(width*.5f,height*.5f+394*scale(),0);
            gg.pose().scale(k,k,1);
            int half=font.width(msg)/2+4;
            gg.fill(-half,-7,half,6,0xe2140621);
            gg.drawCenteredString(font,msg,0,-4,0xffffda91);
            gg.pose().popPose();
        }
    }

    private void compose() {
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

    private void wallet(boolean keys) {
        int y=keys?27:69;
        button(890,y,173,47,LUXE,keys?78:4,""+v(keys?"keys":"coins"),"Boutique • Œufs et clés",()->go(8));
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
        a.box(26,164,215,624,PANEL);
        int row=0;
        for(int i=0;i<TABS.length;i++) {
            if(tab==0 && i==2) continue;
            int dest=i;
            int y=188+row++*(tab==0?65:58);
            button(38,y,i==tab?216:192,52,i==tab?PURPLE:TILE,ICONS[i],TABS[i],"",()->go(dest));
            if(i==tab) a.icon(29,249,y+26,32);
        }
        button(43,716,181,54,LUXE,161,"Ouverture","Utiliser des clés",()->go(OPEN));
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
            if(owned(t,id)) { selected=id;go(0); } else { egg=element(id);go(4); }
        });
        a.box(862,510,226,130,TILE);
        gold("Informations",975,531,20,195);
        label("Élément • "+ELEMENT[element(id)],975,557,17,210);
        label(HABITAT[element(id)],975,583,17,210);
        label(id<ORIGINAL?"Ouverture "+TYPES[id/38]:"Œuf • "+ELEMENT[element(id)],975,609,17,210);
        boolean paid=t.getBoolean("paid"+id);
        a.box(1098,510,143,130,LUXE);
        label("Récompense",1170,534,18,126);
        button(1106,553,127,44,paid?PANEL:PURPLE,1,"+50","Une fois par découverte",()->send("collection",id,0));
        a.text(paid?"Obtenue":owned(t,id)?"Récupérer":"À découvrir",1170,617,17,paid?GREEN:WHITE,130);
        a.box(862,650,379,135,PANEL);
        gold("Description",1052,673,22,330);
        label(id==0?"Vif et loyal, il réchauffe les nuits froides.":"Origine • "+HABITAT[element(id)],1052,703,18,350);
        label(owned(t,id)?"Niveau "+level(t,id)+"   •   Stade "+stage(t,id)+"/4":"À trouver dans un œuf • "+ELEMENT[element(id)],1052,733,18,340);
        label(owned(t,id)?"Portrait • Retour à l’accueil":"Portrait • Voir l’incubateur",1052,761,16,330);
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
            int k=i,x=316+i*73;
            a.box(x,705,70,81,egg==i?AMBER:TILE);
            tile(a,eggIcon(i),x+35,739,59);
            label("×"+v("egg"+k),x+43,771,18,45);
            area(x,705,70,81,ELEMENT[k]+" • Sélectionner pour un emplacement libre",()->egg=k);
        }
        button(971,703,257,72,PURPLE,0,"Obtenir des œufs","Boutique",()->{shopTheme=egg<6?0:egg-5;shopPage=0;go(8);});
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
            button(269+323*i,188,309,47,i==shopTheme?PURPLE:TILE,i==0?78:eggIcon(5+i),
                    i==0?"Classique":ELEMENT[5+i],"",()->{shopTheme=k;shopPage=0;});
        }
        if(shopTheme!=0) { holidayShop(); return; }
        for(int i=0;i<9;i++) {
            int k=i,x=269+i%3*323,y=246+i/3*145;
            int price=i<6?200:i==6?300:i==7?1000:100;
            String name=i<6?"Œuf • "+ELEMENT[i]:i==6?"Clé d’ouverture":i==7?"10 places":"5 poudres astrales";
            a.box(x,y,309,134,PANEL);
            tile(a,i<6?154+i:i==6?78:i==7?22:26,x+54,y+69,87);
            gold(name,x+198,y+39,21,197);
            button(x+107,y+68,181,49,LUXE,4,""+price,"Acheter avec des pièces",()->ask("shop",k,0,name+" • "+price+" pièces"));
        }
        button(270,703,297,66,PURPLE,161,"Ouverture • "+v("keys"),"Utiliser des clés",()->go(OPEN));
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
                label(TRAVEL[i]/60+" min • "+(i+1)+" clé(s)",950,y+80,18,188);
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
        button(36,31,104,59,LUXE,28,"","Retour",()->go(previous));
        wallet(true);
        a.text("Starling",640,58,65,0xffcbff,430);
        ribbon(a,640,138,528,80,"Ouverture de Familier",37);
        a.box(26,224,288,439,LUXE);
        gold("Types d’ouverture",170,257,25,263);
        for(int i=0;i<4;i++) {
            int k=i;
            button(40,297+87*i,260,70,type==i?PURPLE:PANEL,new int[]{160,161,158,159}[i],"Ouverture "+TYPES[i],"",()->{type=k;poolPage=0;});
        }
        a.box(964,220,292,468,LUXE);
        gold("Récompenses possibles",1110,256,22,272);
        int[] choices=IntStream.range(0,COUNT).filter(i->inPool(i,type)).toArray();
        for(int i=0;i<8;i++) {
            int index=poolPage*8+i;
            if(index>=choices.length) break;
            int id=choices[index],x=980+i%4*66,y=290+i/4*70;
            card(a,id,x,y,60,64,false,false);
            area(x,y,60,64,name(id)+" • "+RARITY[rarity(id)],()->{go(2);preview=id;offset=id/20;});
        }
        button(997,437,224,34,PANEL,-1,"Liste "+(poolPage+1)+"/5   ›","Page suivante",()->poolPage=(poolPage+1)%5);
        odds(980,481,260);
        button(337,694,288,86,PURPLE,78,"1 ouverture • 1 clé","Un tirage",()->send("open",type,1));
        button(652,694,295,86,PURPLE,78,"10 ouvertures • 10 clés","Dix tirages",()->send("open",type,10));
    }

    private void startSpin() {
        origin=tab;
        wins=t.getIntArray("last");
        if(wins.length==0) return;
        reel=new int[38];
        int pool=tab==4?4+v("element"+slot):type;
        int[] choices=IntStream.range(0,COUNT).filter(i->inPool(i,pool)).toArray();
        for(int i=0;i<reel.length;i++) reel[i]=choices[(i*7+v("draw"))%choices.length];
        reel[34]=wins[0];
        until=0;spinStart=System.currentTimeMillis();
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
}
