package fr.dylan59991.starling;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;

import static fr.dylan59991.starling.Loot.*;
import static fr.dylan59991.starling.PassArt.*;
import static fr.dylan59991.starling.PassArt.Style.*;

final class CrateScreen extends Screen {
    private record Area(Rectangle bounds, String hint, Runnable click) {}
    private final List<Area> areas = new ArrayList<>();
    private CompoundTag state;
    private int page,selected=4,offset,sub,ticks;
    private String notice="";
    private long noticeUntil;
    private boolean dirty=true;
    private DynamicTexture texture;
    private ResourceLocation location;
    private PassArt art;

    CrateScreen(CrateNetwork.View r){
        super(Component.literal("Starling • Crates"));
        page=r.page();state=r.data();
    }
    static void receive(CrateNetwork.View r){
        var mc=Minecraft.getInstance();
        if(r.page()>=0)mc.setScreen(new CrateScreen(r));
        else if(mc.screen instanceof CrateScreen s){
            s.dirty|=!s.state.equals(r.data());
            if(s.value("total")!=r.data().getInt("total"))s.go(10);
            s.state=r.data();
            if(!r.msg().isEmpty())s.notifyPlayer(r.msg());
            if(s.page==7 && !s.flag("admin"))s.go(0);
        }
    }
    private void send(String action,int id,int amount){
        CrateNetwork.NET.sendToServer(new CrateNetwork.Click(action,id,amount,value("rev")));
    }
    private int value(String key) { return state.getInt(key); }
    private boolean flag(String key) { return state.getBoolean(key); }
    private void notifyPlayer(String text) {
        notice = text;
        noticeUntil = System.currentTimeMillis() + 3200;
    }
    private void go(int next) {
        page = next;
        sub = 0;
        offset = 0;
        dirty = true;
    }
    private void area(int x,int y,int w,int h,String hint,Runnable click) {
        areas.add(new Area(new Rectangle(x,y,w,h),hint,click));
    }
    private void button(int x,int y,int w,int h,Style style,int icon,String label,String hint,Runnable click) {
        art.box(x,y,w,h,style);
        int margin = icon < 0 ? 0 : h+4;
        if (icon >= 0) art.icon(icon,x+margin/2+4,y+h/2,h-4);
        art.text(label,x+(w+margin)/2,y+h/2,h>=50?23:19,WHITE,w-margin-18);
        area(x,y,w,h,hint,click);
    }

    @Override public boolean isPauseScreen() { return false; }
    @Override public void tick(){if(++ticks%100==0)send("sync",0,0);}
    @Override public void removed() {
        if (location != null) minecraft.getTextureManager().release(location);
        texture = null;
        location = null;
        dirty = true;
    }

    private float scale() { return Math.min(width/1280f,height/720f); }
    private Area at(double x,double y) {
        double u = (x-width/2.0)/scale()+640, v = (y-height/2.0)/scale()+360;
        for (Area a : areas) if (a.bounds.contains(u,v)) return a;
        return null;
    }
    @Override public boolean mouseClicked(double x,double y,int button) {
        Area a = at(x,y);
        if (button != 0 || a == null) return false;
        a.click.run();
        dirty = true;
        return true;
    }
    @Override public boolean mouseScrolled(double x,double y,double delta) {
        int by=delta<0?1:-1;
        if(page==0)selected=Math.floorMod(selected+by,12);
        else offset=Math.max(0,offset+by);
        dirty=true;
        return true;
    }
    @Override public void render(GuiGraphics gg,int mx,int my,float partial) {
        if (dirty) compose();
        gg.fill(0,0,width,height,0xe00c0519);
        gg.pose().pushPose();
        gg.pose().translate(width/2f,height/2f,0);
        gg.pose().scale(scale(),scale(),1);
        gg.blit(location,-640,-360,0,0,1280,720,1280,720);
        gg.pose().popPose();
        Area a = at(mx,my);
        String line = System.currentTimeMillis() < noticeUntil ? notice : a == null ? "" : a.hint;
        if (!line.isEmpty()) {
            float k = Math.min(1f, (width-8f)/font.width(line));
            gg.pose().pushPose();
            gg.pose().translate(width/2f,height/2f+345*scale(),0);
            gg.pose().scale(k,k,1);
            gg.drawCenteredString(font,line,0,-4,0xfff0cc);
            gg.pose().popPose();
        }
    }

    private void compose() {
        dirty = false;
        areas.clear();
        art = new PassArt();
        draw();
        art.g.dispose();
        if (texture == null) {
            texture = new DynamicTexture(1280,720,false);
            location = minecraft.getTextureManager().register("starling_crates",texture);
        }
        NativeImage pixels = texture.getPixels();
        for (int y=0;y<720;y++) for (int x=0;x<1280;x++) {
            int c = art.image.getRGB(x,y);
            pixels.setPixelRGBA(x,y,(c&0xff00ff00) | ((c>>16)&255) | ((c&255)<<16));
        }
        texture.upload();
        texture.setFilter(true,false);
        art = null;
    }

    private static final String[] TITLES={"Crates","Clés","Boutique","Collection","Historique","Succès","Événements","Administration","Aperçu","Statistiques","Récompenses obtenues"};
    private void mask(int x,int y,int w,int h){
        art.g.setColor(new java.awt.Color(0x160c21));art.g.fillRect(x,y,w,h);
    }
    private void draw(){
        int sheet=switch(page){case 1->3;case 3->0;case 5->1;case 7->4;default->2;};
        art.g.drawImage(CrateArt.sheet("crates"+sheet),0,0,1280,720,null);
        mask(948,35,115,34);mask(1127,35,120,34);
        art.text(""+value("coins"),1002,52,21,WHITE,101);
        art.text(""+value("gems"),1180,52,21,WHITE,100);
        area(902,24,354,56,"Boutique de clés",()->go(2));
        for(int i=0;i<8;i++){
            int k=i,y=150+61*i;
            if(i==7 && !flag("admin")){mask(10,y-3,212,59);continue;}
            if(sheet==2 && page!=0 && (i==0 || i==page))
                button(18,y,194,53,i==page?PURPLE:PANEL,i==0?0:22,TITLES[i],"",()->go(k));
            else area(16,y,200,53,TITLES[i],()->go(k));
        }
        if(sheet==2 && page!=0){
            mask(924,121,337,46);
            art.box(438,87,395,42,PANEL);art.text(TITLES[page],636,108,24,GOLD,370);
        }
        switch(page){
            case 0->main();
            case 1->keys();
            case 2->shop();
            case 3,8->grid();
            case 5->achievements();
            case 7->admin();
            default->report();
        }
    }
    private void main(){
        for(int i=0;i<12;i++){
            int k=i,x=261+108*(i%6),y=468+107*(i/6);
            if(i==selected){art.g.setColor(new java.awt.Color(GOLD));art.g.setStroke(new java.awt.BasicStroke(3));art.g.drawRoundRect(x,y,100,98,15,15);}
            area(x,y,101,99,TYPES[i]+" • "+value("key"+i)+" clés",()->selected=k);
        }
        area(242,160,50,251,"Précédente",()->selected=(selected+11)%12);
        area(856,160,57,251,"Suivante",()->selected=(selected+1)%12);
        for(int n=-1;n<=1;n++){
            int id=selected==4?new int[]{2,4,3}[n+1]:Math.floorMod(selected+n,12);
            int x=585+n*208;
            if(selected!=4){
                art.box(x-100,183,200,207,n==0?LUXE:PANEL);
                int u=409+141*(id%6),v=id<6?665:800;
                art.g.drawImage(CrateArt.sheet("crates2"),x-77,200,x+77,343,u-49,v-42,u+49,v+42,null);
                art.text(TYPES[id],x,363,21,GOLD,178);
            }
            area(x-92,179,187,209,"Voir • "+TYPES[id],()->{selected=id;go(8);});
        }
        mask(936,122,319,105);
        art.text("Crate "+TYPES[selected],1096,143,23,GOLD,293);
        art.text(value("key"+selected)+" clé(s) • Voir les récompenses",1096,176,17,WHITE,290);
        art.text("Rare garantie sous "+Math.max(1,value("pity")-value("miss"+selected))+" tirage(s)",1096,206,17,LILAC,290);
        mask(945,267,307,58);
        for(int i=0;i<5;i++){
            int rarity=2+i;
            var choices=POOLS.get(selected).get(rarity);
            int id=choices.get((selected+i)%choices.size());
            art.box(951+i*60,271,52,49,TILE);
            art.icon(id,977+i*60,295,44);
            area(951+i*60,271,52,49,name(id)+" • "+TYPES[rarity],()->go(8));
        }
        area(937,119,311,202,"Prévisualiser",()->go(8));
        int[] odds=weights(selected,state.getIntArray("rates"));
        int sum=java.util.Arrays.stream(odds).sum();
        mask(1145,332,105,182);
        for(int i=0;i<8;i++)art.text("%.2f %%".formatted(100d*odds[i]/sum),1199,344+i*22,16,WHITE,94);
        if(flag("off"+selected))art.box(939,538,307,58,PANEL);
        if(flag("off"+selected))art.text("Fermée",1094,568,22,GOLD,280);
        area(936,529,325,73,"Ouvrir",()->send("open",selected,1));
        for(int i:new int[]{5,10})area(i==5?943:1105,611,145,54,i+" clés",()->send("open",selected,i));
    }
    private void tabs(String... names){
        int w=704/names.length;
        for(int i=0;i<names.length;i++){
            int k=i;
            button(250+i*w,165,w-8,48,sub==i?PURPLE:PANEL,-1,names[i],"",()->{sub=k;offset=0;});
        }
    }
    private void keys(){
        tabs("Mes clés","Fusion","Fragments","Obtenir");
        art.box(247,229,718,443,PANEL);
        art.text("Mes clés • "+value("fragments")+" fragments",602,253,23,GOLD,570);
        offset=Math.min(offset,1);
        for(int i=0;i<8 && 8*offset+i<12;i++){
            int id=i+8*offset,x=265+172*(i%4),y=283+167*(i/4);
            art.box(x,y,161,155,id==selected?LUXE:TILE);
            art.icon(226+id,x+80,y+46,83);
            art.text(TYPES[id],x+80,y+102,18,WHITE,147);
            art.text("× "+value("key"+id),x+80,y+132,19,GOLD,138);
            area(x,y,161,155,"Sélectionner",()->selected=id);
        }
        nav(490,621,2);
        art.box(988,161,278,500,LUXE);
        art.text("Clé "+TYPES[selected],1127,193,23,GOLD,257);
        art.icon(226+selected,1127,290,149);
        art.text(value("physical"+selected)+" en inventaire",1127,391,20,WHITE,245);
        art.text(value("key"+selected)+" virtuelles",1127,427,20,LILAC,245);
        art.text("Clic droit sur la clé en main",1127,478,18,GOLD,248);
        art.text("Pass • Crates • Boutique",1127,512,17,WHITE,246);
        String[] actions={"Voir la crate",selected<7?"3 → "+TYPES[selected+1]:"Rang maximal",(5+selected)+" fragments → 1 clé","Boutique"};
        button(1006,572,242,58,PURPLE,-1,actions[sub],"",()->{
            if(sub==0)go(0);else if(sub==3)go(2);else send(sub==1?"fuse":"fragment",selected,1);
        });
    }
    private void nav(int x,int y,int pages){
        button(x,y,50,39,TILE,-1,"‹","Précédent",()->offset=Math.floorMod(offset-1,pages));
        art.text((offset+1)+" / "+pages,x+111,y+19,19,WHITE,103);
        button(x+171,y,50,39,TILE,-1,"›","Suivant",()->offset=(offset+1)%pages);
    }
    private void shop(){
        art.box(247,153,1017,523,PANEL);
        for(int i=0;i<12;i++){
            int k=i,x=266+248*(i%4),y=174+164*(i/4);
            art.box(x,y,232,146,LUXE);
            art.icon(226+i,x+116,y+38,70);
            art.text(TYPES[i],x+116,y+82,19,WHITE,215);
            button(x+20,y+99,192,39,PURPLE,4,""+CrateNetwork.price(i),"Acheter une clé virtuelle",()->send("buy",k,1));
        }
    }
    private void grid(){
        art.box(241,147,1021,530,PANEL);
        if(page==3)tabs("Collection","Obtenus","À trouver","Récompenses");
        else button(261,161,274,49,PURPLE,-1,"‹ Crate "+TYPES[selected],"",()->go(0));
        if(page==3 && sub==3){go(5);dirty=true;return;}
        var list=ALL.stream().filter(i->page==8?POOLS.get(selected).get(rank(i)).contains(i):
            sub==0 || flag("seen"+i)==(sub==1)).toList();
        art.text(page==8?list.size()+" lots possibles":value("unique")+" / "+ALL.size(),1100,187,21,GOLD,273);
        int pages=Math.max(1,(list.size()+39)/40);
        offset=Math.min(offset,pages-1);
        for(int i=0;i<40 && offset*40+i<list.size();i++){
            int id=list.get(offset*40+i),x=263+98*(i%10),y=231+96*(i/10);
            art.box(x,y,88,85,flag("seen"+id)?LUXE:TILE);
            art.icon(id,x+44,y+41,65);
            String hint=name(id)+" • "+TYPES[rank(id)]+(flag("seen"+id)?" • Obtenu":"");
            area(x,y,88,85,hint,()->notifyPlayer(hint));
        }
        nav(640,621,pages);
    }
    private void achievements(){
        art.box(238,147,1026,530,PANEL);
        tabs("Tous","Progression","Collections","Spéciaux");
        int start=sub==2?5:sub==3?3:0,end=sub==1?3:sub==3?5:9;
        offset=Math.min(offset,(end-start-1)/5);
        for(int i=0;i<5 && start+offset*5+i<end;i++){
            int id=start+offset*5+i,y=234+76*i,n=progress(state,id);
            art.box(260,y,977,67,LUXE);art.icon(226+id,307,y+33,55);
            art.text(LABELS[id],505,y+33,22,GOLD,320);
            art.bar(694,y+23,213,n,GOALS[id],0xc533ff);
            art.text(n+"/"+GOALS[id],795,y+33,16,WHITE,185);
            button(951,y+10,256,47,flag("paid"+id)?TILE:n>=GOALS[id]?READY:PANEL,-1,flag("paid"+id)?"Reçu":"Récupérer","Clé "+TYPES[id],()->send("claim",id,0));
        }
        nav(640,622,(end-start+4)/5);
    }
    private void admin(){
        art.box(240,149,1020,524,PANEL);
        tabs("Gestion","Lots","Clés","Événement","Logs");
        if(sub==4){lines(state.getString("log"));return;}
        for(int i=0;i<12;i++){
            int k=i,x=266+331*(i%3),y=239+78*(i/3);
            button(x,y,311,60,flag("off"+i)?PANEL:READY,226+i,TYPES[i]+(flag("off"+i)?" • OFF":" • ON"),"Gérer "+TYPES[i],()->{
                selected=k;
                switch(sub){
                    case 0->send("toggle",k,0);
                    case 1->go(8);
                    case 2->minecraft.player.connection.sendCommand("crates give @s "+IDS[k]+" 1");
                    case 3->send("event",k,0);
                }
            });
        }
        button(265,575,219,57,TILE,-1,"Tout activer","",()->send("all",0,1));
        button(503,575,219,57,TILE,-1,"Tout désactiver","",()->send("all",0,0));
        button(741,575,219,57,TILE,-1,"Recharger","",()->send("reload",0,0));
        button(979,575,231,57,PURPLE,-1,"Statistiques","",()->go(9));
    }
    private void lines(String text){
        var list=text.lines().toList();int pages=Math.max(1,(list.size()+7)/8);
        offset=Math.min(offset,pages-1);
        if(list.isEmpty())art.text("Aucune entrée",750,395,26,LILAC,680);
        for(int i=0;i<8 && offset*8+i<list.size();i++)art.text(list.get(offset*8+i),748,246+i*47,20,WHITE,939);
        nav(640,620,pages);
    }
    private void report(){
        art.box(241,146,1015,530,PANEL);
        button(263,161,207,49,TILE,-1,"‹ Crates","",()->go(0));
        button(988,161,223,49,PURPLE,-1,"Statistiques","",()->go(9));
        if(page==4)lines(state.getString("history"));
        if(page==9){
            art.text(value("total")+" ouvertures • "+value("unique")+" découvertes",740,190,20,GOLD,455);
            for(int i=0;i<8;i++){
                int y=246+i*51;
                art.text(TYPES[i],455,y,21,WHITE,230);
                art.bar(609,y-9,370,value("count"+i),Math.max(1,value("total")),0xda56fa);
                art.text(""+value("count"+i),1090,y,21,GOLD,160);
            }
        }
        if(page==6){
            art.icon(236,750,340,175);
            art.text("Fragments doublés • "+(flag("event")?"Actif":"Inactif"),750,473,31,GOLD,811);
            if(flag("admin"))button(595,542,310,59,PURPLE,-1,"Activer / Désactiver","",()->send("event",0,0));
        }
        if(page==10){
            int[] items=state.getIntArray("last");
            for(int i=0;i<items.length;i++){
                int id=items[i],x=359+i%5*193,y=315+i/5*160;
                art.icon(id,x,y,107);art.text(name(id),x,y+71,16,GOLD,179);
            }
            button(573,577,317,61,READY,-1,"Continuer","",()->go(0));
        }
    }
}
