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
    private int rank, quantity=1, adminTab;
    private String target="";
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
        first = Math.max(1, Math.min(145, level(value("xp")) - 2));
    }

    static void receive(PassNetwork.Response response) {
        var mc = Minecraft.getInstance();
        if (response.open()) mc.setScreen(new PassScreen(response.state()));
        else if (mc.screen instanceof PassScreen screen) {
            screen.dirty |= !screen.state.equals(response.state());
            int previous=level(screen.value("xp"));
            screen.state = response.state();
            if(screen.page==12 && !screen.flag("creative")) screen.go(0);
            int next=level(screen.value("xp"));
            if(next>previous) {
                screen.notifyPlayer("★ Niveau "+next+" atteint • Nouvelles récompenses !");
                return;
            }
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
        if (++ticks % 100 == 0 || (minecraft.player!=null && minecraft.player.isCreative()!=flag("creative") && ticks%10==0))
            send("refresh",0);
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
        else if (page == 5 || page == 7 || page==10) scrollList(delta < 0 ? 1 : -1);
        else return false;
        return true;
    }
    private void scroll(int by) {
        first = Math.max(1, Math.min(145,first+by));
        dirty = true;
    }
    private void scrollList(int by) {
        int size = state.getString(page == 5 ? "rank" : page==10?"notices":"history").lines().toList().size();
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
        if(page==12) administration();
        else if(page==11) collection();
        else if(page==10) notifications();
        else if(page==6) shop();
        else if(page==2) challenges();
        else if (page == 0) rewards();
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
        art.box(872,40,172,54,LUXE);
        art.icon(1,892,67,36);
        art.text(""+value("gems"),934,67,21,WHITE,55);
        area(872,40,92,54,"Cristaux gagnés • Boutique",()->go(6));
        art.icon(82,983,67,34);
        if(flag("unread")) art.text("●",995,52,16,0xff4444,16);
        area(964,40,38,54,"Notifications",()->{go(10);send("read",0);});
        if(flag("creative")) {
            art.icon(83,1021,67,37);
            area(1002,40,42,54,"Administration",()->{adminTab=0;go(12);});
        }
        if(page==12 || page==11) return;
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
        art.text(lvl==cap(state)?"MAX":xp%1000+" / 1 000 XP",695,164,19,WHITE,410);
        art.bar(465,182,460,lvl==cap(state)?1000:xp%1000,1000,0xc531ff);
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
        // Keep the five tracks inside the original reward frame.
        int height=39, stride=42;
        for (int row=0;row<TRACKS.length;row++) {
            int y=269+row*stride;
            art.box(317,y,119,height,row==1?LUXE:row==2?PURPLE:TILE);
            art.icon(TRACK_ICONS[row],335,y+19,30);
            art.text(TRACKS[row],391,y+19,16,WHITE,81);
            int track=row;
            area(317,y,119,height,TRACKS[row]+" • "+trackLength(row)+" niveaux",()->go(track==1 || track==2?6:4));
        }
        art.gradient(238,7,0xffeab5,0xa36c36);
        art.g.fillRect(446,241,776,3);
        for (int col=0;col<6;col++) {
            int x=454+col*130, number=first+col;
            art.diamond(x+58,242,""+number,number==lvl);
            area(x,218,116,46,"Centrer le niveau "+number,()->first=Math.max(1,Math.min(145,number-2)));
            for (int row=0;row<TRACKS.length;row++) {
                int id=TRACK_START[row]+number-1, y=269+row*stride;
                if(number>trackLength(row)) {
                    art.box(x,y,116,height,PANEL);
                    art.text("Max. 100",x+58,y+19,15,LILAC,94);
                    continue;
                }
                boolean done=flag("taken"+id), available=PassData.available(state,id);
                art.box(x,y,116,height,available?(row==1?AMBER:PURPLE):row==1?LUXE:TILE);
                var prizes=bundle(id);
                int step=104/prizes.size();
                for(int k=0;k<prizes.size();k++) {
                    var reward=prizes.get(k);
                    int cx=x+5+step*k+step/2;
                    art.icon(reward.item(),cx,y+19,Math.min(step,34));
                    if(reward.amount()>1) art.text("×"+reward.amount(),cx+7,y+29,13,WHITE,step);
                }
                if(done || !available) art.icon(done?18:17,x+105,y+10,21);
                String hint=prizes.stream().map(Prize::title).collect(java.util.stream.Collectors.joining(" + "))
                        +(done?" • Déjà reçu":available?" • Récupérer":number>lvl?" • Niveau "+number:" • "+TRACKS[row]+" requis");
                area(x,y,116,height,hint,()->{
                    if(available) send("reward",id);
                    else if(!done && number<=lvl) go(6);
                    else notifyPlayer(hint);
                });
            }
        }
        art.box(282,485,360,119,PANEL);
        art.text("Progression Saisonnière",462,503,18,GOLD,330);
        art.bar(304,553,312,lvl,cap(state),0xffc42c);
        for (int i=1;i<=4;i++) {
            int milestone=i*cap(state)/4, x=300+i*76;
            art.icon(i==4?19:0,x,538,36);
            art.text(""+milestone,x,586,17,WHITE,56);
            area(x-35,515,70,88,"Voir le niveau "+milestone,()->first=Math.min(145,milestone-2));
        }
        area(282,485,360,119,"Saison",()->go(4));
        smallChallenge(660,2,"Quête de Saison",31);
        smallChallenge(966,3,"Défi Communautaire",0);
        int ready=0;
        for (int i=0;i<REWARD_COUNT;i++) if (PassData.available(state,i)) ready++;
        button(275,640,323,50,PURPLE,0,"Tout récupérer ("+ready+")","Tous les paliers disponibles",()->send("all",0));
        footer();
    }

    private void footer() {
        button(628,640,308,50,AMBER,11,flag("elitePass")?"Pass Élite":flag("buy0")?"Premium actif":"Pass Premium","",()->go(6));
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
        int xp=level(value("xp"))==cap(state)?1000:value("xp")%1000;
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
        if (group==1) days=Math.min(days,6-(value("date")-1)%7);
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
            art.icon(m.icon(),422,y+35,57);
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
        String[] bonusText={"+"+boost(state,500)+" XP","×10","×1"};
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
            case 3 -> {
                int goal=20+20*value("eventType");
                row(0,94,(goal==20?"Invasion astrale":"Assaut lunaire")+" • "+value("event")+" / "+goal+" monstres",
                        flag("off")?"Désactivé":flag("eventDone")?"Validé":"+"+boost(state,500)+" XP • 25 cristaux",()->send("event",0));
                challenge(1,3,"Communauté • 5 000 monstres et un coffre");
            }
            case 4 -> {
                row(0,24,"Saison "+value("season")+" • Niveau "+level(value("xp"))+" / "+cap(state),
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
            case 8 -> {
                offer(0,0);
                row(1,6,"100 récompenses Premium • Saison en cours","Voir les paliers",()->go(0));
                row(2,1,"Obtenir des cristaux","Boutique",()->go(6));
            }
            case 9 -> {
                offer(0,1);
                offer(1,2);
                for(int i=3;i<6;i++) offer(i,i);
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
                flag("challenge"+id)?"Validé":"+"+boost(state,PassData.BONUSES[id])+" XP • 30 cristaux",()->send("challenge",id));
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

    private void notifications() {
        art.icon(82,333,185,59);
        art.text("Notifications de niveau",615,185,31,GOLD,490);
        var lines=state.getString("notices").lines().toList();
        if(lines.isEmpty()) art.text("Aucun nouveau niveau pour le moment",750,395,23,LILAC,825);
        for(int i=0;i<5 && offset+i<lines.size();i++)
            row(i,19,lines.get(offset+i),"Récompenses",()->go(0));
        if(lines.size()>5) {
            button(295,560,418,45,TILE,28,"Précédent","",()->scrollList(-5));
            button(773,560,418,45,TILE,29,"Suivant","",()->scrollList(5));
        }
        footer();
    }

    private void challenges() {
        art.icon(13,331,176,77);
        art.text("Défis d’Élite",550,165,36,GOLD,355);
        art.text("100 défis par rang • 3 objectifs actifs à la fois",597,194,16,WHITE,460);
        art.icon(94,1121,175,134);
        for(int i=0;i<5;i++) {
            int tab=i;
            button(296+188*i,222,171,45,i==rank?AMBER:TILE,86+i,Elite.RANKS[i],"",()->rank=tab);
        }
        art.icon(86+rank,363,341,115);
        art.text("Défis "+Elite.RANKS[rank],365,418,22,GOLD,174);
        art.text(value("won"+rank)+" / 100",365,450,21,WHITE,166);
        art.icon(25,364,508,86);
        for(int i=0;i<3;i++) {
            int id=Elite.active(state,rank,i), y=285+i*84;
            art.box(466,y,773,73,LUXE);
            if(id<0) {
                art.text("Série terminée",821,y+36,23,GREEN,550);
                continue;
            }
            var c=Elite.get(id);
            int n=value("elite"+id);
            boolean ready=n>=c.target();
            art.icon(c.icon(),512,y+37,69);
            art.text(c.title(),723,y+20,19,WHITE,317);
            art.bar(569,y+41,309,n,c.target(),ready?GREEN:0xff9a15);
            art.text(n+" / "+c.target(),724,y+50,16,WHITE,284);
            art.icon(19,945,y+23,37);
            art.text("+"+boost(state,c.xp())+" XP",945,y+55,16,WHITE,95);
            art.icon(i==0?4:i==1?1:78,1040,y+23,37);
            art.text(i==0?"×50":i==1?"×20":"×1",1040,y+55,16,WHITE,73);
            art.box(1104,y+16,119,41,ready?READY:TILE);
            art.text(ready?"Récupérer":"En cours",1163,y+36,17,WHITE,109);
            area(466,y,773,73,"Défi "+(id%100+1)+" • "+c.title(),()->send("elite",id));
        }
        art.box(283,552,954,133,LUXE);
        art.text("Récompenses de palier • "+Elite.RANKS[rank],594,573,21,GOLD,560);
        art.bar(371,640,658,value("won"+rank),100,0xffbd22);
        int completed=0;
        for(int i=0;i<5;i++) {
            int id=rank*5+i,x=382+157*i;
            boolean taken=flag("chest"+id);
            if(taken) completed++;
            art.icon(i%2==0?0:25,x,613,59);
            if(taken || value("won"+rank)<20*(i+1)) art.icon(taken?18:17,x+29,604,24);
            art.text(""+(i+1)*20,x,668,16,WHITE,52);
            area(x-55,586,110,94,"Coffre + 50 cristaux",()->send("chest",id));
        }
        art.text("Progression : "+completed+" / 5",1138,616,17,LILAC,168);
    }

    private void pack(int id) {
        if(confirm==id) { confirm=-1; send("pack",id<100?id-90:id); }
        else confirm=id;
    }

    private void shop() {
        art.icon(92,323,179,73);
        art.text("Boutique Pass",540,166,35,GOLD,344);
        art.text("Les cristaux se gagnent en jouant et dans le pass.",615,201,17,WHITE,479);
        button(953,156,276,51,TILE,93,"Collection • 50 objets","",()->go(11));
        String[][] features={
                {"Récompenses de base","Missions de saison","Jusqu’au niveau 100"},
                {"Toutes les récompenses","Parcours Premium","Objets exclusifs","Jusqu’au niveau 100"},
                {"Inclut le Premium","Récompenses Élite","+50 % d’XP du pass","Jusqu’au niveau 150"}};
        String[] labels={"Pass Gratuit","Pass Premium","Pass Élite"};
        for(int i=0;i<3;i++) {
            int x=273+i*235;
            boolean active=i==0 || flag(i==1?"buy0":"elitePass");
            var style=i==0?TILE:i==1?LUXE:PURPLE;
            art.box(x,251,220,350,style);
            art.icon(i==0?26:i==1?11:91,x+110,253,78);
            art.text(labels[i],x+110,308,27,WHITE,205);
            art.icon(i==0?31:i==1?61:94,x+110,368,101);
            for(int k=0;k<features[i].length;k++) {
                art.icon(18,x+20,430+k*26,19);
                art.text(features[i][k],x+118,430+k*26,16,WHITE,173);
            }
            int tier=i;
            Runnable select=()->{
                if(active) go(0);
                else if(tier==1) purchase(0);
                else pack(90);
            };
            art.box(x+24,545,172,40,i==0?TILE:i==1?AMBER:PURPLE);
            art.icon(active?18:1,x+49,565,28);
            art.text(active?"Actif":purchaseText(i==1?0:90,i==1?"1 000":"1 800"),x+122,565,20,WHITE,118);
            area(x,250,220,351,active?"Voir les récompenses":"Cliquez deux fois pour confirmer",select);
        }
        art.box(982,226,265,388,LUXE);
        art.text("Packs Avantage",1114,246,21,GOLD,238);
        String[] packs={"Pack Démarrage","Pack Prestige","Pack Progression"};
        String[] desc={"Premium + 10 niveaux","Élite + 25 niv. + couronne","+10 niveaux"};
        int[] cost={1300,2400,300};
        for(int i=0;i<3;i++) {
            int y=267+i*115,id=1+i;
            art.box(995,y,238,104,TILE);
            art.icon(i==2?27:25,1191,y+39,69);
            art.text(packs[i],1085,y+22,18,GOLD,157);
            art.text(desc[i],1085,y+52,15,WHITE,159);
            art.icon(1,1050,y+82,26);
            art.text(purchaseText(id+90,""+cost[i]),1120,y+82,17,WHITE,124);
            area(995,y,238,104,desc[i],()->pack(90+id));
        }
        art.box(279,636,676,57,TILE);
        art.icon(27,310,665,42);
        art.text("Acheter des niveaux",458,664,20,WHITE,227);
        button(591,645,43,38,PURPLE,-1,"−","",()->{quantity=Math.max(1,quantity-1);confirm=-1;});
        art.text(""+quantity,674,665,22,WHITE,60);
        button(713,645,43,38,PURPLE,-1,"+","",()->{quantity=Math.max(1,Math.min(cap(state)-level(value("xp")),quantity+1));confirm=-1;});
        button(784,645,155,38,PURPLE,1,purchaseText(100+quantity,""+quantity*100),"Cristaux",()->pack(100+quantity));
        button(988,642,251,46,TILE,27,"Améliorations","",()->go(9));
    }

    private void collection() {
        art.box(437,92,406,38,LUXE);
        art.text("Collection astrale",640,111,21,GOLD,362);
        button(32,46,211,45,LUXE,28,"Boutique","",()->go(6));
        art.box(12,120,1255,587,PANEL);
        art.text("Collection d’items — 50 objets",644,143,25,GOLD,645);
        section("Blocs",0,10,5,21,165,555,164);
        section("Minerais & Matériaux",10,8,8,586,165,670,164);
        section("Outils",18,5,5,21,336,419,121);
        section("Armes",23,5,5,448,336,419,121);
        section("Armure",28,4,4,875,336,381,121);
        section("Nourriture",32,6,6,21,465,494,121);
        section("Potions",38,4,4,523,465,360,121);
        section("Accessoires",42,4,4,891,465,365,121);
        section("Objets spéciaux",46,4,4,236,594,807,100);
    }

    private void section(String title,int start,int count,int cols,int x,int y,int w,int h) {
        art.box(x,y,w,h,LUXE);
        art.text(title+" ("+count+")",x+w/2,y+14,18,GOLD,w-12);
        int cw=(w-12)/cols,ch=(h-31)/(count/cols);
        for(int i=0;i<count;i++) {
            int id=start+i, u=x+6+cw*(i%cols), v=y+26+ch*(i/cols);
            art.box(u+2,v+2,cw-4,ch-4,PANEL);
            art.icon(32+id,u+cw/2,v+(ch-14)/2,Math.min(ch-18,cw-8));
            String name=CollectionItems.NAMES[id];
            art.text(name,u+cw/2,v+ch-12,14,WHITE,cw-9);
            area(u,v,cw,ch,name+" • Voir le palier Élite",()->{first=Math.max(1,id-1);go(0);});
        }
    }

    private void adminPage(int tab) {
        adminTab=tab;
        offset=0;
        confirm=-1;
    }

    private void manage(int action) {
        if(action>=4 && !flag("operator")) {notifyPlayer("Droits opérateur requis");return;}
        if(confirm==500+action) {
            PassNetwork.admin(action,value("season"),target);
            confirm=-1;
        } else {
            confirm=500+action;
            notifyPlayer("Confirmez par un second clic"+(action==9?" • Réinitialise tous les pass de saison":""));
        }
    }

    private void adminButton(int x,int y,int w,int icon,String label,int action) {
        button(x,y,w,40,confirm==500+action?AMBER:TILE,icon,
                confirm==500+action?"Confirmer":label,label,()->manage(action));
    }

    private void administration() {
        button(25,41,207,48,LUXE,28,"Retour au pass","",()->go(0));
        art.box(431,92,414,37,LUXE);
        art.text("Panneau Administrateur",638,110,21,GOLD,388);
        if(!flag("admin")) {
            art.text("Droits d’administration requis",755,371,28,GOLD,870);
            return;
        }
        var online=state.getString("players").lines().toList();
        if(!online.contains(target)) {
            target=minecraft.player.getScoreboardName();
            confirm=-1;
        }
        String[] tabs={"Tableau de bord","Joueurs","Battle Pass","Événements","Récompenses","Économie","Commandes","Permissions","Logs","Paramètres"};
        int[] symbols={96,84,86,20,93,4,12,89,85,83};
        for(int i=0;i<tabs.length;i++) {
            int tab=i;
            button(36,153+i*43,199,38,adminTab==i?PURPLE:PANEL,symbols[i],tabs[i],"",()->adminPage(tab));
        }
        art.icon(11,319,173,62);
        art.text(tabs[adminTab],543,170,31,GOLD,363);
        button(875,153,354,40,TILE,84,"Cible : "+target,"Sélectionner un joueur",()->adminPage(1));
        if(adminTab==0) {
            String[] stats={"En ligne","Participants","Saison","Fin de saison"};
            String[] numbers={""+value("online"),""+value("total"),""+value("season"),"J-"+value("days")};
            for(int i=0;i<4;i++) {
                int x=280+i*241, tab=i<2?1:2;
                art.box(x,211,228,70,i<2?TILE:LUXE);
                art.icon(i<2?84:i==2?11:23,x+43,246,52);
                art.text(stats[i],x+146,230,17,WHITE,146);
                art.text(numbers[i],x+146,257,25,GOLD,146);
                area(x,211,228,70,"",()->adminPage(tab));
            }
            art.box(280,300,304,285,LUXE);
            art.text("Gestion rapide",432,328,24,GOLD,265);
            adminButton(295,357,274,93,"Donner un coffre",0);
            adminButton(295,411,274,19,"Ajouter 250 XP",1);
            adminButton(295,465,274,27,"Débloquer un niveau",2);
            adminButton(295,519,274,20,flag("off")?"Activer l’événement":"Désactiver l’événement",4);
            art.box(599,300,313,285,LUXE);
            art.text("Battle Pass",755,328,24,GOLD,277);
            art.icon(31,755,405,115);
            art.text("Niveau max. 100 / 150",755,472,18,WHITE,265);
            button(610,491,290,38,TILE,85,"Modifier la saison","",()->adminPage(2));
            button(610,538,290,37,TILE,93,"Voir les récompenses","",()->go(0));
            art.box(927,300,309,285,LUXE);
            art.text("Événements",1082,328,24,GOLD,268);
            art.icon(94,1080,401,119);
            art.text(value("eventType")==0?"Invasion astrale":"Assaut lunaire",1082,471,19,WHITE,242);
            art.text(flag("off")?"Inactif":"Actif",1082,500,18,GREEN,214);
            button(941,533,278,39,TILE,20,"Gérer l’événement","",()->adminPage(3));
        } else {
            switch(adminTab) {
                case 1,8 -> {
                    var lines=adminTab==1?online:state.getString("logs").lines().toList();
                    if(lines.isEmpty()) art.text("Journal vide",746,359,23,LILAC,633);
                    for(int i=0;i<5 && i+offset<lines.size();i++) {
                        String line=lines.get(offset+i);
                        if(adminTab==1) button(291,218+i*65,931,50,TILE,84,line+" • "+value("balance:"+line)+" cristaux","Sélectionner",()->{
                            target=line; adminPage(0);
                        });
                        else art.text(line,750,246+i*65,20,WHITE,904);
                    }
                    if(lines.size()>5) {
                        button(296,552,431,41,TILE,28,"Précédent","",()->offset=Math.max(0,offset-5));
                        button(781,552,431,41,TILE,29,"Suivant","",()->offset=Math.min(lines.size()-5,offset+5));
                    }
                }
                case 2 -> {
                    adminButton(311,242,844,19,"Ajouter 250 XP",1);
                    adminButton(311,308,844,27,"Débloquer un niveau",2);
                    adminButton(311,374,844,23,"Prolonger la saison de 7 jours",10);
                    adminButton(311,440,844,11,"Terminer la saison et en démarrer une nouvelle",9);
                }
                case 3 -> {
                    adminButton(311,252,844,20,flag("off")?"Activer":"Désactiver",4);
                    adminButton(311,322,844,94,value("eventType")==0?"Passer à Assaut lunaire • 40 monstres":"Passer à Invasion astrale • 20 monstres",5);
                }
                case 4 -> {
                    adminButton(311,252,844,93,"Donner un coffre astral",0);
                    button(311,320,844,42,TILE,22,"Collection des récompenses","",()->go(11));
                }
                case 5 -> adminButton(311,258,844,1,"Solde : "+value("balance:"+target)+" • Ajouter 100 cristaux",3);
                case 6 -> {
                    adminButton(311,258,844,12,"Annonce globale : découvrez vos récompenses avec /pass",8);
                    button(311,322,844,42,TILE,0,"Ouvrir /pass","",()->go(0));
                }
                case 7 -> adminButton(311,258,844,89,(flag("delegate:"+target)?"Retirer":"Accorder")+" la gestion des cadeaux en Créatif",7);
                case 9 -> adminButton(311,258,844,83,flag("paused")?"Relancer le pass":"Activer la maintenance du pass",6);
            }
        }
        adminButton(280,642,230,12,"Annonce globale",8);
        adminButton(522,642,230,83,flag("paused")?"Relancer":"Maintenance",6);
        button(764,642,230,40,TILE,89,"Permissions","",()->adminPage(7));
        button(1006,642,230,40,TILE,85,"Logs du pass","",()->adminPage(8));
    }
}
