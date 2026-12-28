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

import static fr.dylan59991.starling.Catalog.*;
import static fr.dylan59991.starling.PassArt.*;
import static fr.dylan59991.starling.PassArt.Style.*;

final class PassScreen extends Screen {
    private static final String[] PAGES = {"Récompenses","Missions","Défis d’Élite","Événements",
            "Saison","Classement","Boutique Pass","Archives","Pass Premium","Améliorations"};
    private static final int[] SYMBOLS = {0,12,13,20,6,21,1,22,11,27};
    private record Area(Rectangle bounds, String hint, Runnable click) {}
    private final List<Area> areas = new ArrayList<>();
    private CompoundTag state;
    private int page, group, first, offset, confirm = -1, ticks;
    private String notice = "";
    private long noticeUntil;
    private boolean dirty = true;
    private DynamicTexture texture;
    private ResourceLocation location;
    private PassArt art;

    private PassScreen(CompoundTag state) {
        super(Component.literal("Starling Pass"));
        this.state = state;
        first = Math.max(1, Math.min(95, level(value("xp")) - 2));
    }

    static void receive(PassNetwork.Response response) {
        var mc = Minecraft.getInstance();
        if (response.open()) mc.setScreen(new PassScreen(response.state()));
        else if (mc.screen instanceof PassScreen screen) {
            screen.dirty |= !screen.state.equals(response.state());
            screen.state = response.state();
            if (!response.message().isEmpty()) screen.notifyPlayer(response.message());
        }
    }

    private int value(String key) { return state.getInt(key); }
    private boolean flag(String key) { return state.getBoolean(key); }
    private void send(String action, int id) { PassNetwork.request(action, id, value("season")); }
    private void notifyPlayer(String text) {
        notice = text;
        noticeUntil = System.currentTimeMillis() + 3200;
    }
    private void go(int next) {
        page = next;
        confirm = -1;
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
    @Override public void tick() {
        if (++ticks % 100 == 0) send("refresh",0);
    }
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
        if (page == 0) scroll(delta < 0 ? 6 : -6);
        else if (page == 5 || page == 7) scrollList(delta < 0 ? 1 : -1);
        else return false;
        return true;
    }
    private void scroll(int by) {
        first = Math.max(1, Math.min(95,first+by));
        dirty = true;
    }
    private void scrollList(int by) {
        int size = state.getString(page == 5 ? "rank" : "history").lines().toList().size();
        offset = Math.max(0, Math.min(size-5,offset+by));
        dirty = true;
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
        header();
        if (page == 0) rewards();
        else if (page == 1) missions();
        else details();
        art.g.dispose();
        if (texture == null) {
            texture = new DynamicTexture(1280,720,false);
            location = minecraft.getTextureManager().register("starling_pass",texture);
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

    private void header() {
        button(878,43,161,53,LUXE,1,value("gems")+"   +","Obtenir des cristaux",()->go(6));
        art.box(1055,27,210,70,LUXE);
        art.icon(23,1085,62,47);
        art.text("Fin de la saison",1180,46,16,WHITE,146);
        art.text("J-"+value("days")+"  ⓘ",1180,73,25,GOLD,145);
        area(1055,27,210,70,"Détails de la saison",()->go(4));
        area(420,0,450,125,"Saison "+value("season"),()->go(4));
        for (int i=0;i<8;i++) {
            int tab=i;
            button(40,154+i*49,193,42,page==i?PURPLE:PANEL,SYMBOLS[i],PAGES[i],"",()->go(tab));
        }
        for (int i=0;i<12;i++) if (!flag("done"+i) && value("n"+i)>=PassData.mission(state,i).target()) {
            art.text("●",227,210,20,0xff392f,22);
            break;
        }
    }

    private void rewards() {
        int xp=value("xp"), lvl=level(xp);
        art.icon(24,375,183,124);
        art.text("Niveau",375,164,16,WHITE,70);
        art.text(""+lvl,375,191,35,GOLD,62);
        art.text(lvl==100?"MAX":xp%1000+" / 1 000 XP",695,164,19,WHITE,410);
        art.bar(465,182,460,lvl==100?1000:xp%1000,1000,0xc531ff);
        area(308,144,617,78,"Progression de saison",()->go(4));
        art.box(949,151,275,62,TILE);
        art.icon(23,977,184,39);
        art.text("Bonus actifs",1104,163,17,GOLD,200);
        art.text("+"+(flag("buy1")?20:0)+" % Missions",1104,182,15,WHITE,200);
        art.text("+"+(flag("buy2")?10:0)+" % Exploration",1104,199,15,WHITE,200);
        area(949,151,275,62,"Améliorations",()->go(9));
        art.icon(28,286,360,47);
        art.icon(29,1246,360,46);
        area(262,300,48,120,"Niveaux précédents",()->scroll(-6));
        area(1229,300,45,120,"Niveaux suivants",()->scroll(6));
        for (int row=0;row<2;row++) {
            int y=267+row*104;
            art.box(317,y,119,92,row==0?TILE:LUXE);
            art.icon(row==0?26:11,376,y+26,44);
            art.text("Pass",376,y+54,17,WHITE,104);
            art.text(row==0?"Gratuit":"Premium",376,y+74,19,WHITE,105);
            int track=row;
            area(317,y,119,92,"",()->go(track==0?4:8));
        }
        art.gradient(238,7,0xffeab5,0xa36c36);
        art.g.fillRect(446,241,776,3);
        for (int col=0;col<6;col++) {
            int x=454+col*130, number=first+col;
            art.diamond(x+58,242,""+number,number==lvl);
            area(x,218,116,46,"Centrer le niveau "+number,()->first=Math.max(1,Math.min(95,number-2)));
            for (int row=0;row<2;row++) {
                int id=number-1+row*100, y=268+row*104;
                Prize prize=prize(id);
                boolean done=flag("taken"+id), available=PassData.available(state,id);
                art.box(x,y,116,90,available?(row==1?AMBER:PURPLE):row==1?LUXE:TILE);
                art.icon(prize.item(),x+55,y+43,63);
                if (done || !available) art.icon(done?18:17,x+99,y+15,24);
                if (prize.amount()>1) art.text("+"+prize.amount(),x+88,y+74,17,WHITE,54);
                String hint = prize.title() + (done?" • Déjà reçu":available?" • Récupérer":
                        number>lvl?" • Niveau "+number+" requis":" • Premium requis");
                area(x,y,116,90,hint,()->{
                    if (available) send("reward",id);
                    else if (!done && number<=lvl) go(8);
                    else notifyPlayer(hint);
                });
            }
        }
        art.box(282,485,360,119,PANEL);
        art.text("Progression Saisonnière",462,503,18,GOLD,330);
        art.bar(304,553,312,lvl,100,0xffc42c);
        for (int i=1;i<=4;i++) {
            int milestone=i*25, x=300+i*76;
            art.icon(i==4?19:0,x,538,36);
            art.text(""+milestone,x,586,17,WHITE,56);
            area(x-35,515,70,88,"Voir le niveau "+milestone,()->first=Math.min(95,milestone-2));
        }
        area(282,485,360,119,"Saison",()->go(4));
        smallChallenge(660,2,"Quête de Saison",31);
        smallChallenge(966,3,"Défi Communautaire",0);
        int ready=0;
        for (int i=0;i<200;i++) if (PassData.available(state,i)) ready++;
        button(275,640,323,50,PURPLE,0,"Tout récupérer ("+ready+")","Tous les paliers disponibles",()->send("all",0));
        footer();
    }

    private void footer() {
        button(628,640,308,50,AMBER,11,flag("buy0")?"Premium actif":"Pass Premium","",()->go(8));
        button(965,640,232,50,TILE,27,"Améliorations","",()->go(9));
    }

    private void smallChallenge(int x,int id,String name,int icon) {
        art.box(x,485,278,119,PANEL);
        art.text(name,x+139,504,18,GOLD,260);
        art.icon(icon,x+42,560,73);
        int n=value(PassData.KEYS[id]), goal=PassData.TARGETS[id];
        art.text(id==2?"Missions validées":"Monstres vaincus",x+175,534,16,WHITE,180);
        art.bar(x+84,550,180,n,goal,0xff9023);
        art.text(n+" / "+goal,x+174,584,16,LILAC,180);
        area(x,485,278,119,"Voir le défi",()->go(id==2?4:3));
    }
    private void missions() {
        art.icon(12,327,173,68);
        art.text("Missions",470,158,34,GOLD,210);
        art.text("Accomplissez des missions pour gagner de l’XP du Pass !",581,189,17,WHITE,430);
        art.icon(24,856,173,73);
        art.text("Niveau "+level(value("xp")),970,158,21,WHITE,150);
        int xp=value("xp")==MAX_XP?1000:value("xp")%1000;
        art.text(xp+" / 1 000 XP",1150,159,18,GOLD,165);
        art.bar(900,179,330,xp,1000,0xbc32ff);
        area(810,143,425,57,"Retour aux récompenses",()->go(0));
        int[] icons={20,20,11,30};
        for (int i=0;i<4;i++) {
            int tab=i;
            int x=289+i*241;
            button(x,213,225,45,i==group?PURPLE:TILE,icons[i],GROUPS[i],"",()->group=tab);
            for (int slot=i*3;slot<i*3+3;slot++) {
                if (!flag("done"+slot) && value("n"+slot)>=PassData.mission(state,slot).target()) {
                    art.text("●",x+215,219,23,0xff381d,24);
                    break;
                }
            }
        }
        int days = value("days")-1;
        if (group==0) days=0;
        if (group==1) days=Math.min(days,6-(SEASON_DAYS-value("days"))%7);
        long seconds=state.getLong("reset")-state.getLong("now")+DAY*days;
        art.text("Réinitialisation dans : "+seconds/3600+"h "+seconds%3600/60+"m",1070,282,18,GOLD,345);
        int sets=value("sets"+group);
        art.text("Série "+Math.min(SETS,sets+1)+" / "+SETS,465,282,17,LILAC,285);
        art.icon(30,320,388,106);
        art.icon(31,319,506,105);
        int complete=0;
        for (int row=0;row<3;row++) {
            int slot=3*group+row, y=305+row*80;
            Mission m=PassData.mission(state,slot);
            int n=value("n"+slot);
            boolean claimed=flag("done"+slot), ready=n>=m.target();
            if (claimed) complete++;
            art.box(377,y,860,71,LUXE);
            art.icon(m.goal().icon,422,y+35,57);
            art.text(group==3 && n==0?"Objectif secret":m.title(),663,y+20,21,WHITE,380);
            art.bar(472,y+41,380,n,m.target(),ready?0x87e631:0xff8e00);
            art.text(n+" / "+m.target(),662,y+49,16,WHITE,350);
            art.icon(19,911,y+35,47);
            art.text("+"+PassData.missionXp(state,m)+" XP",983,y+35,19,WHITE,104);
            art.box(1065,y+16,158,39,claimed?TILE:ready?READY:PANEL);
            art.text(claimed?"Récupéré":ready?"Récupérer":"En cours",1144,y+35,18,WHITE,145);
            area(377,y,860,71,m.title()+" • +5 cristaux",()->{
                if (ready && !claimed) send("mission",m.id());
                else notifyPlayer(claimed?"Mission déjà validée":m.title()+" • "+n+" / "+m.target());
            });
        }
        art.box(278,559,961,115,complete==3 && sets<SETS?READY:LUXE);
        art.icon(25,346,617,104);
        art.text(sets==SETS?"Catégorie terminée":complete==3?"Récupérer le bonus":"Récompense bonus",561,588,23,GOLD,306);
        art.text("Validez les 3 missions pour recevoir",559,619,16,WHITE,300);
        art.text("le bonus et ouvrir la série suivante.",559,640,16,WHITE,300);
        int[] bonusIcons={19,1,16};
        String[] bonusText={"+500 XP","×10","×1"};
        for (int i=0;i<3;i++) {
            int x=733+i*92;
            art.box(x,578,81,77,PANEL);
            art.icon(bonusIcons[i],x+41,605,46);
            art.text(bonusText[i],x+41,640,16,WHITE,75);
        }
        art.text(complete+" / 3",1114,602,24,GOLD,185);
        art.bar(1025,626,180,complete,3,0xffba24);
        area(278,559,961,115,"Bonus de la série",()->send("bonus",group));
    }

    private void details() {
        art.icon(SYMBOLS[page],343,189,75);
        art.text(PAGES[page],584,188,36,GOLD,398);
        art.text(value("gems")+" cristaux   •   "+value("coins")+" pièces",1035,188,21,WHITE,377);
        switch (page) {
            case 2 -> {
                challenge(0,0,"Éliminer 250 monstres");
                challenge(1,1,"Valider 50 missions");
            }
            case 3 -> {
                row(0,13,"Chasse quotidienne • "+value("event")+" / 20 monstres",
                        flag("eventDone")?"Validée":"+500 XP • 25 cristaux",()->send("event",0));
                challenge(1,3,"Communauté • 5 000 monstres et un coffre");
            }
            case 4 -> {
                row(0,24,"Saison "+value("season")+" • Niveau "+level(value("xp"))+" / 100",
                        value("days")+" jours restants",()->go(0));
                challenge(1,2,"Quête de saison • 25 missions");
                row(2,12,value("completed")+" missions validées","Voir les missions",()->go(1));
                row(3,22,"Historique des saisons","Archives",()->go(7));
            }
            case 5,7 -> {
                var lines=state.getString(page==5?"rank":"history").lines().toList();
                if (lines.isEmpty()) art.text("Aucune saison terminée",750,400,27,LILAC,800);
                for (int i=0;i<5 && offset+i<lines.size();i++) {
                    int rank=offset+i+1;
                    String entry=lines.get(rank-1);
                    row(i,page==5?21:22,entry,page==5?"N° "+rank:"Saison terminée",()->notifyPlayer(entry));
                }
                if (lines.size()>5) {
                    button(291,556,425,42,TILE,28,"Précédent","",()->scrollList(-5));
                    button(770,556,425,42,TILE,29,"Suivant","",()->scrollList(5));
                }
            }
            case 6 -> {
                row(0,1,"1 émeraude → 10 cristaux",purchaseText(7,"Échanger"),()->purchase(7));
                row(1,4,"100 pièces → 10 cristaux",purchaseText(6,"Échanger"),()->purchase(6));
                for (int i=3;i<6;i++) offer(i-1,i);
            }
            case 8 -> {
                offer(0,0);
                row(1,6,"100 récompenses Premium • Saison en cours","Voir les paliers",()->go(0));
                row(2,1,"Obtenir des cristaux","Boutique",()->go(6));
            }
            case 9 -> {
                offer(0,1);
                offer(1,2);
                row(2,12,"Les bonus s’appliquent aux missions de la saison","Missions",()->go(1));
            }
        }
        button(275,640,323,50,PURPLE,0,"Récompenses","",()->go(0));
        footer();
    }

    private void row(int row,int icon,String label,String action,Runnable run) {
        int y=235+row*64;
        art.box(290,y,930,55,TILE);
        art.icon(icon,329,y+27,49);
        art.text(label,635,y+27,21,WHITE,555);
        art.text(action,1064,y+27,19,GOLD,280);
        area(290,y,930,55,"",run);
    }

    private void challenge(int row,int id,String label) {
        row(row,21,label+" • "+value(PassData.KEYS[id])+" / "+PassData.TARGETS[id],
                flag("challenge"+id)?"Validé":"+"+PassData.BONUSES[id]+" XP • 30 cristaux",()->send("challenge",id));
    }

    private void offer(int row,int id) {
        row(row,id==0?11:id<=2?27:OFFERS[id],EXTRAS[id],
                flag("buy"+id)?"Activé":purchaseText(id,COSTS[id]+" cristaux"),()->purchase(id));
    }

    private String purchaseText(int id,String label) { return confirm==id?"Confirmer • "+label:label; }
    private void purchase(int id) {
        if (flag("buy"+id)) { notifyPlayer("Déjà activé"); return; }
        if (confirm==id) {
            confirm=-1;
            send("buy",id);
        } else confirm=id;
    }
}
