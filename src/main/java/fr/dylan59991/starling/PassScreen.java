package fr.dylan59991.starling;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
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

final class PassScreen extends StarlingScreen {
    private static final String[] PAGES = {"Récompenses","Missions","Défis d’Élite","Événements",
            "Saison","Classement","Marché","Archives","Pass Premium","Boosters",
            "Notifications","Collection","Administration"};
    private static final int[] SYMBOLS = {0,12,13,20,6,21,1,22,11,27,82,93,83};
    private record Area(Rectangle bounds, String hint, Runnable click) {}
    private final List<Area> areas = new ArrayList<>();
    private CompoundTag state;
    private int rank, track, adminTab;
    private String target="";
    private static final int FIND=21, TRACK_WINDOW=6;
    private String query="";
    private boolean typing,allTracks=true;
    private int trackStart,previewIndex,previewItem=-1;
    private float rotation;
    private int page=13, group, first, offset, confirm = -1, ticks;
    private final HoverCard hover = new HoverCard();
    private DynamicTexture texture;
    private ResourceLocation location;
    private PassArt art;

    private PassScreen(CompoundTag state) {
        super(Component.literal("Starling Pass"),720);
        this.state = state;
        first = Math.max(1, Math.min(trackLength(track)-6, level(value("xp")) - 3));
    }

    static void receive(PassNetwork.Response response) {
        var mc = Minecraft.getInstance();
        if (response.open()) mc.setScreen(new PassScreen(response.state()));
        else if (mc.screen instanceof PassScreen screen) {
            screen.dirty |= !screen.state.equals(response.state());
            int previous=level(screen.value("xp"));
            if(!screen.rules().equals(response.state().getCompound("studio"))) {
                screen.confirm=-1;
                screen.editor.loaded=false;
            }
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

    private CompoundTag rules(){return state.getCompound("studio");}
    private int value(String key) { return state.getInt(key); }
    private boolean flag(String key) { return state.getBoolean(key); }
    private void send(String action, int id) { PassNetwork.request(action,id,value("season"),""+rules().getInt("rev")); }
    private void notifyPlayer(String text) {
        hover.message(text,3200);
    }
    private void go(int next) {
        if(next==6 || next==9){MarketNetwork.open(next==6?14:11);return;}
        if (next == 8) { chooseTrack(1); return; }
        page = next;
        editor.focus=0;
        typing=page==FIND;
        query="";
        previewIndex=0;
        rotation=0;
        dragging = false;
        if (next == 12) adminTab = 0;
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
        hover.release();
        if (location != null) minecraft.getTextureManager().release(location);
        texture = null;
        location = null;
        dirty = true;
    }

    private Area at(double x,double y) {
        double u=artX(x),v=artY(y);
        for (Area a : areas) if (a.bounds.contains(u,v)) return a;
        return null;
    }
    @Override protected boolean clickContent(double x,double y) {
        Area a = at(x,y);
        if (a == null) return false;
        if(railHeight>0 && a.bounds.x==1230) {dragging=true;drag(y);}
        else a.click.run();
        dirty = true;
        return true;
    }
    @Override protected boolean scrollContent(double delta) {
        int by=delta<0?1:-1;
        if(page==FIND) { offset=Math.max(0,offset+by);dirty=true; }
        else if(page==0)scroll(by);
        else if(page==1){group=Math.max(0,Math.min(3,group+by));dirty=true;}
        else if(page==12 && flag("admin") && (adminTab==1 || adminTab==8)){
            int size=(int)state.getString(adminTab==1?"players":"logs").lines().count();
            offset=Math.max(0,Math.min(size-5,offset+by));dirty=true;
        }
        else if (page == 5 || page == 7 || page==10) scrollList(delta < 0 ? 1 : -1);
        else return false;
        return true;
    }
    private int railTop,railHeight,railMax;
    private boolean dragging;
    private void rail(int top,int height,int index,int max){
        railTop=top;railHeight=height;railMax=max;
        art.box(1232,top,15,height,PANEL);
        art.box(1232,top+index*(height-32)/max,15,32,PURPLE);
        areas.add(0,new Area(new Rectangle(1230,top,22,height),"Défiler",()->{}));
    }
    private void drag(double y){
        int pos=(int)Math.round((artY(y)-railTop-16)*railMax/(railHeight-32));
        pos=Math.max(0,Math.min(railMax,pos));
        if(page==0)first=pos+1;
        else if(page==1)group=pos;
        else offset=pos;
        confirm=-1;
        dirty=true;
    }
    @Override public boolean mouseDragged(double x,double y,int button,double dx,double dy){
        if(page==FIND && button==0 && artX(x)>776 && artY(y)>215 && artY(y)<496) {
            rotation+=dx*1.6f/scale();
            return true;
        }
        if(!dragging)return super.mouseDragged(x,y,button,dx,dy);
        drag(y);return true;
    }
    @Override public boolean mouseReleased(double x,double y,int button){
        dragging=false;return super.mouseReleased(x,y,button);
    }
    private void scroll(int by) {
        first = Math.max(1, Math.min(trackLength(track)-6,first+by));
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
        if(page==FIND && previewItem>=0) {
            gg.pose().translate(-640,-360,0);
            PrizePreview.render(gg,previewItem,rotation+System.currentTimeMillis()%12000/12000f*360);
        }
        gg.pose().popPose();
        Area a = at(mx,my);
        hover.render(gg,mx,my,width,height,scale(),a == null ? "" : a.hint);
    }

    @Override protected void compose() {
        beginMenu();
        dirty = false;
        areas.clear();
        railHeight=0;
        art = new PassArt();
        header();
        if(page==FIND) rewardSearch();
        else if(page==17)settings();
        else if(page==12) administration();
        else if(page==11) collection();
        else if(page==10) notifications();
        else if(page==13)home();
        else if(page==2) challenges();
        else if (page == 0) rewards();
        else if (page == 1) missions();
        else details();
        if(page==0)rail(557,101,first-1,trackLength(track)-7);
        if(page==5 || page==7 || page==10) {
            int rows=(int)state.getString(page==5?"rank":page==7?"history":"notices").lines().count();
            if(rows>5)rail(300,299,offset,rows-5);
        }
        if(page==1)rail(350,295,group,3);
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

    // Paint the navigation exactly once, including on pages without a dedicated sheet.
    private void header() {
        int image = switch (page) {
            case 13 -> 5;
            case 1 -> 6;
            default -> 4;
        };
        reference(image);
        if (page == 1) {
            missionTabs();
            return;
        }
        if (image != 4 || page == 0) return;
        // Keep the new Pass frame, including the castle, lantern and gold corners.
        clear(211,106,1039,566);
        clear(211,169,1044,55);
        if (page == 12 || page==FIND) return;
        if (page == 17) {
            banner(83,"Paramètres","Accès rapides du Starling Pass",116);
            return;
        }
        if (page>=2 && page<=4) missionTabs();
        else {
            int[] tabs={0,5,7,10,9,11};
            for (int i=0;i<tabs.length;i++){
                int next=tabs[i];
                button(222+i*171,112,159,47,next==page?PURPLE:PANEL,SYMBOLS[next],
                        next==0?"Pass":PAGES[next],"",()->go(next));
            }
        }
        if(page!=2 && page!=11){
            String subtitle=switch(page){
                case 3 -> "Participer aux objectifs individuels et communautaires";
                case 4 -> "Niveau "+level(value("xp"))+"  •  "+value("days")+" jours restants";
                case 5 -> "Les 30 meilleurs joueurs de la saison "+value("season");
                case 7 -> "Progression des saisons précédentes";
                case 9 -> "Bonus et récompenses à débloquer avec des cristaux";
                case 10 -> "Niveaux atteints pendant la saison "+value("season");
                default -> "Saison "+value("season");
            };
            banner(SYMBOLS[page],page==4?"Saison "+value("season"):PAGES[page],subtitle,176);
        }
    }

    private void missionTabs() {
        // Keep the six slots from the Missions artwork in the same order on every subpage.
        int[] tabs={0,1,2,3,4,flag("creative") ? 12 : 11};
        int[] edges={218,395,560,736,904,1063,1247};
        for(int i=0;i<tabs.length;i++) {
            int next=tabs[i],x=edges[i],w=edges[i+1]-x;
            if(page==1 && i<5) area(x,105,w,64,"",()->go(next));
            else {
                if(page==1)clear(x,105,w,64);
                button(x+5,112,w-10,50,page==next?PURPLE:PANEL,next==0?11:SYMBOLS[next],
                        next==0?"Pass":PAGES[next],"",()->go(next));
            }
        }
    }

    // Source and destination coordinates use the same reference scale as click areas.
    private void slice(int sheet,int x,int y,int w,int h,int u,int v,int width,int height) {
        var src=CrateArt.sheet("pass"+sheet);
        art.g.drawImage(src,u,v,u+width,v+height,x*src.getWidth()/1280,y*src.getHeight()/720,
                (x+w)*src.getWidth()/1280,(y+h)*src.getHeight()/720,null);
    }

    private void banner(int icon,String title,String subtitle,int y) {
        slice(6,868,187,365,101,868,y,365,101);
        art.g.setPaint(new java.awt.GradientPaint(868,0,new java.awt.Color(0x10041d),
                952,0,new java.awt.Color(0x10041d,true)));
        art.g.fillRect(868,y,84,101);
        art.icon(icon,284,y+49,84);
        art.text(title,583,y+31,34,GOLD,490);
        art.text(subtitle,583,y+75,18,WHITE,490);
        art.gradient(y+102,4,0xffd164,0x652548);
        art.g.fillRect(225,y+102,1005,4);
    }

    // The seven original paintings are full-bleed. Only variable content and
    // actionable regions are recomposed, in the same 1280 × 720 coordinate system.
    private void clear(int x,int y,int w,int h) {
        art.g.setColor(new java.awt.Color(0x10041d));
        art.g.fillRect(x,y,w,h);
    }
    private void reference(int image) {
        art.g.drawImage(CrateArt.sheet("pass"+image),0,0,1280,720,null);
        int[] left={13,1,0,5,17};
        int[] icons={96,12,11,21,83};
        String[] names={"Accueil","Missions","Pass","Classement","Paramètres"};
        int selected=switch(page) {
            case 13 -> 0;
            case 1 -> 1;
            case 5 -> 3;
            case 17 -> 4;
            default -> 2;
        };
        int top=page==13?151:117;
        clear(0,top-10,page==13?207:190,390);
        sidebar.layout(7,top,181,360,left.length,4,selected);
        for(int i=sidebar.first();i<sidebar.end();i++){
            int next=left[i],y=top+(i-sidebar.first())*94;
            art.tab(7,y,155,78,icons[i],names[i],i==selected);
            area(7,y,155,78,"",()->go(next));
        }
        paintRail(art,sidebar);
        // Original counters have different positions and widths on each painting.
        // Recreate both frames to handle totals with up to ten digits.
        int x=image==0?935:image==1?885:900;
        clear(x,7,1218-x,57);
        int half=(1218-x)/2;
        balance(x+2,half-5,"gems",15);
        balance(x+half+2,half-5,"coins",16);
        area(1220,4,58,66,"Paramètres",()->go(17));
        {
            int bell=page==13?797:144;
            if(page==1)clear(0,0,177,62);
            art.icon(82,bell,36,45);
            if(flag("unread"))art.text("●",bell+17,19,19,0xff4848,20);
            area(bell-25,4,50,64,"Notifications",()->{go(10);send("read",0);});
            if(flag("creative")){
                art.icon(83,bell+52,35,43);
                area(bell+26,3,50,64,"Administration",()->go(12));
            }
        }
    }
    private void balance(int x,int w,String key,int destination){
        art.box(x,12,w,46,TILE);
        art.icon(destination==15?1:4,x+23,35,35);
        art.text(""+value(key),x+w/2,35,20,WHITE,w-84);
        art.box(x+w-36,20,29,30,READY);
        art.text("+",x+w-21,34,25,WHITE,23);
        area(x,9,w,54,key.equals("coins")?"Pièces":"Cristaux",()->{
            MarketNetwork.open(destination==15?Market.GEMS:Market.COINS);
        });
    }
    private void today(int slot,int x,int y,int width){
        Mission m=PassData.mission(state,slot);
        boolean done=flag("done"+slot);
        int n=value("n"+slot);
        boolean ready=n>=m.target() && !done;
        art.box(x,y,width,64,TILE);
        art.icon(m.icon(),x+35,y+32,49);
        int w=width-260;
        String title=slot>=9 && n==0?"Objectif secret":m.title();
        art.text(title,x+68+w/2,y+17,18,WHITE,w);
        art.bar(x+68,y+36,w,n,m.target(),ready?GREEN:0xd33cff);
        art.text(n+" / "+m.target(),x+68+w/2,y+44,15,WHITE,w);
        art.text("+"+PassData.missionXp(state,m)+" XP",x+width-148,y+20,16,WHITE,83);
        art.text("+5 ◆",x+width-148,y+44,16,LILAC,80);
        art.box(x+width-100,y+12,90,40,ready?READY:PANEL);
        art.text(done?"Validée":ready?"Récupérer":"En cours",x+width-55,y+32,16,WHITE,81);
        String progress=done?"Validée":n+" / "+m.target();
        area(x,y,width,64,title+"\n"+progress+" • +"+PassData.missionXp(state,m)+" XP • 5 cristaux",()->{
            if(ready)send("mission",m.id()==1802?MISSIONS.size()+slot:m.id());
            else if(page==13){group=0;go(1);}
            else notifyPlayer(done?"Mission déjà validée":n+" / "+m.target());
        });
    }
    private void home(){
        clear(1069,158,100,34);
        art.text("Saison "+value("season"),1119,174,21,WHITE,96);
        long seconds=(value("days")-1)*DAY+state.getLong("reset")-state.getLong("now");
        clear(988,304,258,37);
        art.text(seconds/DAY+"j "+seconds/3600%24+"h "+seconds/60%60+"m",1117,323,25,GOLD,245);
        area(958,100,310,259,"Détails de la saison",()->go(4));
        int[] pages={0,1,2,3,4};
        int[] edges={225,480,671,871,1078,1268};
        for(int i=0;i<pages.length;i++){
            int next=pages[i];
            area(edges[i],400,edges[i+1]-edges[i],160,"",()->go(next));
        }
        clear(251,607,472,64);
        today(0,246,606,481);
        clear(836,613,320,35);
        art.text(TRACKS.length+" pass • Découvrez les nouveautés !",994,630,18,WHITE,300);
        area(760,574,493,100,"Marché • Pass",()->go(6));
    }
    private void chooseTrack(int id){
        track=id;
        trackStart=Math.max(id-TRACK_WINDOW+1,Math.min(trackStart,id));
        first=Math.max(1,Math.min(trackLength(track)-6,level(value("xp"))-3));
        go(0);
    }
    private void rewards(){
        clear(221,98,1026,68);
        button(223,108,45,47,TILE,-1,"‹","Parcours précédents",()->trackStart=Math.max(0,trackStart-TRACK_WINDOW));
        for(int i=0;i<TRACK_WINDOW;i++){
            int id=trackStart+i,x=276+i*122;
            art.box(x,108,115,47,track==id?PURPLE:PANEL);
            art.icon(unlocked(state,id)?TRACK_ICONS[id]:17,x+19,131,28);
            art.text(TRACKS[id],x+72,131,17,WHITE,80);
            area(x,108,115,47,TRACKS[id]+" • "+trackLength(id)+" niveaux",()->chooseTrack(id));
        }
        button(1010,108,45,47,TILE,-1,"›","Parcours suivants",()->trackStart=Math.min(TRACKS.length-TRACK_WINDOW,trackStart+TRACK_WINDOW));
        button(1064,108,174,47,PURPLE,-1,"Recherche 3D","Chercher une récompense",()->{allTracks=true;go(FIND);});
        int limit=trackLength(track),xp=value("xp"),level=Math.min(limit,level(xp));
        boolean active=unlocked(state,track);
        int count=0,ready=0;
        for(int i=0;i<REWARD_COUNT;i++){
            if(i>=TRACK_START[track] && i<TRACK_START[track]+limit && flag("taken"+i))count++;
            if(PassData.available(state,i))ready++;
        }
        clear(370,188,430,105);
        art.g.setPaint(new java.awt.GradientPaint(800,0,new java.awt.Color(0x10041d),875,0,new java.awt.Color(0x10041d,true)));
        art.g.fillRect(800,188,75,105);
        art.text("Pass "+TRACKS[track],588,217,34,GOLD,390);
        art.text(active?"Saison "+value("season")+"  •  "+limit+" niveaux":rules().getBoolean("stop"+track)?"Vente suspendue":"Débloquer • "+Studio.price(rules(),track)+" cristaux",588,264,21,WHITE,384);
        area(220,175,1020,124,"Marché • Pass",()->{MarketNetwork.open(14);});
        clear(280,330,49,32);
        art.text(""+level,304,346,26,GOLD,48);
        art.bar(394,343,529,level==limit?1000:xp%1000,1000,0xca39ff);
        art.text(level==limit?"MAX":xp%1000+" / 1 000 XP",658,352,17,WHITE,300);
        clear(1047,339,160,29);
        art.text(count+" / "+limit,1127,353,20,WHITE,150);
        area(968,302,268,75,"Tout récupérer",()->send("all",0));
        clear(273,382,934,171);
        area(212,399,61,143,"Précédent",()->scroll(-7));
        area(1207,399,53,143,"Suivant",()->scroll(7));
        for(int i=0;i<7;i++){
            int x=282+132*i,num=first+i,id=TRACK_START[track]+num-1;
            var prizes=Studio.rewards(rules(),id);
            boolean taken=flag("taken"+id),available=PassData.available(state,id);
            Runnable select=()->{
                if(available)send("reward",id);
                else if(!active){MarketNetwork.open(14);}
                else notifyPlayer(taken?"Déjà récupéré":"Niveau "+num+" requis");
            };
            art.diamond(x+60,411,""+num,num==level);
            art.box(x,441,120,95,available?LUXE:TILE);
            for(int j=0;j<prizes.size();j++){
                var p=prizes.get(j);
                int step=114/prizes.size(),cx=x+3+step*j+step/2;
                // Match the exact icon cell before the wider tier area. Both use the same click.
                area(x+3+step*j,441,step,60,HoverCard.prize(p,track,num),select);
                art.icon(p.item(),cx,469,Math.min(step,49));
                if(p.amount()>1)art.text("×"+p.amount(),cx,490,14,WHITE,step);
            }
            if(available){
                art.box(x+6,502,108,28,AMBER);
                art.text("Récupérer",x+60,516,16,WHITE,98);
            }else art.icon(taken?18:17,x+60,517,28);
            String hint="Pass "+TRACKS[track]+" • Niveau "+num+"\n"
                    +prizes.stream().map(Prize::title).collect(java.util.stream.Collectors.joining("\n"));
            area(x,390,120,150,hint,select);
        }
        clear(249,600,451,56);
        for(int k=0;k<5;k++){
            int num=(k+1)*limit/5;
            var p=Studio.rewards(rules(),TRACK_START[track]+num-1).get(0);
            art.icon(p.item(),279+k*61,629,46);
            area(251+k*61,597,59,61,HoverCard.prize(p,track,num),()->{first=num-3;scroll(0);});
        }
        button(557,606,145,44,PURPLE,-1,"Tout ("+ready+")","Tout récupérer",()->send("all",0));
        area(762,557,458,113,"Voir les missions",()->go(1));
    }
    private void missions(){
        clear(213,303,244,293);
        for(int i=0;i<4;i++){
            int tab=i;
            button(221,315+68*i,226,53,group==i?PURPLE:PANEL,new int[]{20,20,11,30}[i],GROUPS[i],"",()->group=tab);
        }
        clear(490,303,747,354);
        int days=group==0?0:group==1?Math.min(value("days")-1,6-(value("date")-1)%7):value("days")-1;
        long seconds=state.getLong("reset")-state.getLong("now")+DAY*days;
        int sets=value("sets"+group),limit=Seasons.limit(group);
        art.text(GROUPS[group]+" • Série "+Math.min(limit,sets+1)+" / "+limit,690,326,23,GOLD,390);
        art.text("Réinitialisation dans "+seconds/3600+"h "+seconds%3600/60+"m",1063,326,18,WHITE,330);
        int done=0;
        for(int i=0;i<3;i++){
            int slot=3*group+i;
            today(slot,495,353+i*76,726);
            if(flag("done"+slot)) done++;
        }
        button(495,585,726,60,done==3 && sets<limit?READY:LUXE,25,
            sets==limit?"Catégorie terminée":"Bonus "+done+"/3   •   "+boost(state,500)+" XP, 10 cristaux et une bourse",
            "Validez les trois missions",()->send("bonus",group));
    }
    @Override public boolean charTyped(char c,int modifiers) {
        if(page==12 && adminTab==10 && editor.focus!=0){dirty=true;return editor.type(c);}
        if(!typing || Character.isISOControl(c) || query.length()>=40) return false;
        query+=c;
        resetSearch();
        return true;
    }
    private void resetSearch() {
        offset=previewIndex=0;
        rotation=0;
        dirty=true;
    }
    @Override public boolean keyPressed(int key,int scan,int mods) {
        if(page==12 && adminTab==10 && editor.focus!=0){
            dirty=true;
            if(key==259)return editor.type('\b');
            if(key==256 || key==257){editor.focus=0;return true;}
            return false;
        }
        if(typing) {
            if(isPaste(key)) {
                String pasted=minecraft.keyboardHandler.getClipboard();
                pasted.chars().limit(40).forEach(ch->charTyped((char)ch,mods));
                return true;
            }
            if(key==259 && !query.isEmpty()) query=query.substring(0,query.length()-1);
            else if(key==256 || key==257) { typing=false;dirty=true;return true; }
            else if(key!=259) return false;
            resetSearch();
            return true;
        }
        if(key==256 && page==FIND) { go(0);return true; }
        return super.keyPressed(key,scan,mods);
    }
    private void searchField(int x,int y,int w) {
        String label=query.isEmpty()?"Rechercher…":query;
        button(x,y,w-52,46,typing?PURPLE:PANEL,-1,label+(typing?" ▏":""),"Saisir un nom",()->typing=true);
        button(x+w-45,y,45,46,TILE,-1,"×","Effacer",()->{query="";typing=true;resetSearch();});
    }
    private void browse(int x,int y,int w,int count,int size) {
        int max=Math.max(0,count-size);
        offset=Math.min(max,offset);
        button(x,y,50,42,TILE,-1,"‹","Précédent",()->offset=Math.max(0,offset-size));
        art.text(count==0?"Aucun résultat":(offset+1)+" – "+Math.min(offset+size,count)+" / "+count,x+w/2,y+21,19,WHITE,w-114);
        button(x+w-50,y,50,42,TILE,-1,"›","Suivant",()->offset=Math.min(max,offset+size));
    }
    private void rewardSearch() {
        searchField(228,118,496);
        button(740,118,240,46,TILE,-1,allTracks?"Tous les Pass":TRACKS[track],"Changer de filtre",()->{allTracks=!allTracks;resetSearch();});
        button(997,118,231,46,LUXE,28,"Retour au Pass","",()->go(0));
        var hits=MarketSearch.rewards(query,allTracks?-1:track,rules());
        browse(230,606,505,hits.size(),6);
        if(hits.isEmpty()) {previewItem=-1;return;}
        if(previewIndex<offset || previewIndex>=Math.min(offset+6,hits.size())) previewIndex=offset;
        for(int i=0;i<6 && i+offset<hits.size();i++) {
            int index=offset+i,y=188+i*68;
            var hit=hits.get(index);
            var prize=hit.prize();
            art.box(230,y,505,59,index==previewIndex?PURPLE:TILE);
            art.icon(prize.item(),268,y+29,49);
            art.text(prize.title(),500,y+17,19,WHITE,385);
            art.text(TRACKS[hit.row()]+" • Niveau "+hit.level(),500,y+41,17,GOLD,385);
            area(230,y,505,59,"Aperçu 3D",()->{previewIndex=index;rotation=0;});
        }
        var selected=hits.get(previewIndex);
        previewItem=selected.prize().item();
        art.box(755,185,476,466,LUXE);
        art.text(Loot.name(previewItem),994,224,25,GOLD,421);
        art.text(TRACKS[selected.row()]+" • Niveau "+selected.level(),994,509,22,WHITE,408);
        art.text("Glisser pour tourner",994,548,17,LILAC,405);
        button(823,578,341,52,PURPLE,11,"Voir le palier","",()->{
            chooseTrack(selected.row());
            first=selected.level()-3;
            scroll(0);
        });
    }

    private void settings(){
        int[] destinations={13,6,10,7,9,11,12};
        String[] labels={"Accueil","Marché • Pass","Notifications","Archives","Boosters","Collection","Administration"};
        for(int i=0;i<(flag("creative")?7:6);i++){
            int next=destinations[i];
            button(262,242+60*i,939,48,TILE,new int[]{0,11,82,22,27,93,83}[i],labels[i],"",()->go(next));
        }
    }
    private void listControls(int size) {
        if(size<=5)return;
        button(241,611,466,44,TILE,28,"Précédent","",()->scrollList(-5));
        button(735,611,466,44,TILE,29,"Suivant","",()->scrollList(5));
    }

    private void details() {
        switch (page) {
            case 3 -> {
                int goal=20+20*value("eventType");
                eventCard(306,94,goal==20?"Invasion astrale":"Assaut lunaire",value("event"),goal,
                        "+"+boost(state,Studio.xp(rules()))+" XP  •  "+Studio.gems(rules())+" cristaux"+(rules().getLong("until")>0?" • "+Math.max(0,(rules().getLong("until")-state.getLong("now")+59)/60)+" min":""),flag("eventDone"),flag("off"),()->send("event",0));
                eventCard(484,25,"Défi communautaire",value("community"),PassData.TARGETS[3],
                        "+"+boost(state,PassData.BONUSES[3])+" XP  •  30 cristaux et un coffre",
                        flag("challenge3"),false,()->send("challenge",3));
            }
            case 4 -> {
                row(0,24,"Niveau "+level(value("xp"))+" / "+cap(state)+"  •  "+value("xp")+" XP",
                        "Récompenses",()->go(0));
                challenge(1,2,"Quête de saison • 25 missions");
                row(2,12,value("completed")+" missions validées","Voir les missions",()->go(1));
                row(3,22,"Historique des saisons","Archives",()->go(7));
                row(4,21,"Classement de la saison","Classement",()->go(5));
                row(5,11,"Parcours et bonus de saison","Marché • Pass",()->go(6));
            }
            case 5,7 -> {
                var lines=state.getString(page==5?"rank":"history").lines().toList();
                if (lines.isEmpty()) art.text(page==5?"Aucun joueur classé":"Aucune saison terminée",730,445,27,LILAC,800);
                for (int i=0;i<5 && offset+i<lines.size();i++) {
                    int rank=offset+i+1;
                    String entry=lines.get(rank-1);
                    row(i,page==5?21:22,entry,page==5?"N° "+rank:"Saison terminée",()->notifyPlayer(entry));
                }
                listControls(lines.size());
            }
        }
    }

    private void eventCard(int y,int icon,String title,int progress,int goal,String reward,
                           boolean taken,boolean disabled,Runnable claim) {
        art.box(232,y,988,156,TILE);
        art.icon(icon,328,y+77,134);
        art.text(title,666,y+32,26,GOLD,490);
        art.bar(421,y+65,490,progress,goal,0xb32aff);
        art.text(Math.min(progress,goal)+" / "+goal+" monstres",666,y+74,17,WHITE,465);
        art.text(reward,666,y+117,20,LILAC,484);
        boolean ready=!disabled && !taken && progress>=goal;
        String status=disabled?"Désactivé":taken?"Validé":ready?"Récupérer":"En cours";
        art.box(951,y+50,237,55,ready?READY:PANEL);
        art.text(status,1069,y+77,22,taken?GREEN:WHITE,214);
        area(232,y,988,156,title+"\nMonstres vaincus "+Math.min(progress,goal)+" / "+goal+"\n"+reward,()->{
            if(ready)claim.run();
            else notifyPlayer(status);
        });
    }

    private void row(int row,int icon,String label,String action,Runnable run) {
        int y=296+row*61;
        art.box(231,y,984,53,TILE);
        art.icon(icon,269,y+26,47);
        art.text(label,599,y+26,21,WHITE,570);
        art.text(action,1052,y+26,19,GOLD,284);
        area(231,y,984,53,label+"\n"+action,run);
    }

    private void challenge(int row,int id,String label) {
        row(row,21,label+" • "+value(PassData.KEYS[id])+" / "+PassData.TARGETS[id],
                flag("challenge"+id)?"Validé":"+"+boost(state,PassData.BONUSES[id])+" XP • 30 cristaux",()->send("challenge",id));
    }

    private void notifications() {
        var lines=state.getString("notices").lines().toList();
        if(lines.isEmpty()) art.text("Aucun nouveau niveau pour le moment",750,395,23,LILAC,825);
        for(int i=0;i<5 && offset+i<lines.size();i++)
            row(i,19,lines.get(offset+i),"Récompenses",()->go(0));
        listControls(lines.size());
    }

    private void challenges() {
        art.icon(13,266,196,57);
        art.text("Défis d’Élite",469,195,30,GOLD,320);
        art.text("100 défis par rang  •  3 objectifs actifs à la fois",916,196,19,WHITE,563);
        for(int i=0;i<5;i++) {
            int tab=i;
            button(231+201*i,233,188,42,i==rank?AMBER:TILE,86+i,Elite.RANKS[i],"",()->rank=tab);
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
            area(466,y,773,73,c.title()+"\nDéfi "+(id%100+1)+" • "+n+" / "+c.target()+" • +"+boost(state,c.xp())+" XP",()->send("elite",id));
        }
        art.box(230,544,1000,115,TILE);
        art.text("Récompenses de palier • "+Elite.RANKS[rank],594,560,21,GOLD,560);
        art.bar(371,619,658,value("won"+rank),100,0xffbd22);
        int completed=0;
        for(int i=0;i<5;i++) {
            int id=rank*5+i,x=382+157*i;
            boolean taken=flag("chest"+id);
            if(taken) completed++;
            art.icon(i%2==0?0:25,x,596,49);
            if(taken || value("won"+rank)<20*(i+1)) art.icon(taken?18:17,x+29,586,24);
            art.text(""+(i+1)*20,x,644,16,WHITE,52);
            area(x-55,572,110,86,"Coffre "+Elite.RANKS[rank]+"\n"+value("won"+rank)+" / "+((i+1)*20)+" défis • 50 cristaux",()->send("chest",id));
        }
        art.text("Progression : "+completed+" / 5",1138,599,17,LILAC,168);
    }

    private void collection() {
        art.text("Collection astrale  •  50 objets",730,189,25,GOLD,650);
        section("Blocs",0,10,5,224,216,467,146);
        section("Minerais & Matériaux",10,8,8,702,216,532,146);
        section("Outils",18,5,5,224,371,342,99);
        section("Armes",23,5,5,576,371,342,99);
        section("Armure",28,4,4,928,371,306,99);
        section("Nourriture",32,6,6,224,479,397,97);
        section("Potions",38,4,4,631,479,296,97);
        section("Accessoires",42,4,4,937,479,297,97);
        section("Objets spéciaux",46,4,4,224,585,1010,73);
    }

    private void section(String title,int start,int count,int cols,int x,int y,int w,int h) {
        art.box(x,y,w,h,LUXE);
        art.text(title+" ("+count+")",x+w/2,y+14,18,GOLD,w-12);
        int cw=(w-12)/cols,ch=(h-31)/(count/cols);
        for(int i=0;i<count;i++) {
            int id=start+i, u=x+6+cw*(i%cols), v=y+26+ch*(i/cols);
            art.box(u+2,v+2,cw-4,ch-4,PANEL);
            String name=CollectionItems.NAMES[id];
            if (cw>200) {
                art.icon(32+id,u+28,v+ch/2,ch-6);
                art.text(name,u+cw/2+20,v+ch/2,17,WHITE,cw-62);
            } else {
                art.icon(32+id,u+cw/2,v+(ch-14)/2,Math.min(ch-18,cw-8));
                art.text(name,u+cw/2,v+ch-12,14,WHITE,cw-9);
            }
            area(u,v,cw,ch,name+" • Voir le palier Élite",()->{chooseTrack(2);first=Math.max(1,id-1);});
        }
    }

    private void adminPage(int tab) {
        editor.pending="";
        adminTab=tab;
        editor.focus=0;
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
        art.icon(83,255,140,51);
        art.text("Administration",411,140,27,GOLD,242);
        button(1024,118,205,44,TILE,28,"Retour au pass","",()->go(0));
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
            button(226+i%5*202,180+i/5*45,193,38,adminTab==i?PURPLE:PANEL,symbols[i],tabs[i],"",()->adminPage(tab));
        }
        button(733,118,279,44,TILE,84,"Cible : "+target,"Sélectionner un joueur",()->adminPage(1));
        if(flag("operator"))button(546,118,173,44,PURPLE,83,"Atelier","Éditeurs du serveur",()->{adminPage(10);editor.loaded=false;});
        if(adminTab==10 && flag("operator")) {editor.draw();return;}
        if(adminTab==0) {
            String[] stats={"En ligne","Participants","Saison","Fin de saison"};
            String[] numbers={""+value("online"),""+value("total"),""+value("season"),"J-"+value("days")};
            for(int i=0;i<4;i++) {
                int x=229+i*253, tab=i<2?1:2;
                art.box(x,278,241,59,i<2?TILE:LUXE);
                art.icon(i<2?84:i==2?11:23,x+43,307,47);
                art.text(stats[i],x+146,294,17,WHITE,146);
                art.text(numbers[i],x+146,320,22,GOLD,146);
                area(x,278,241,59,"",()->adminPage(tab));
            }
            art.box(229,348,318,244,TILE);
            art.text("Gestion rapide",388,373,23,GOLD,265);
            adminButton(243,397,290,93,"Donner un coffre",0);
            adminButton(243,445,290,19,"Ajouter 250 XP",1);
            adminButton(243,493,290,27,"Débloquer un niveau",2);
            adminButton(243,541,290,20,flag("off")?"Activer l’événement":"Désactiver l’événement",4);
            art.box(559,348,335,244,TILE);
            art.text("Battle Pass",727,373,23,GOLD,277);
            art.icon(31,727,426,77);
            art.text("Niveau max. 300",727,474,17,WHITE,265);
            button(576,493,301,38,TILE,85,"Modifier la saison","",()->adminPage(2));
            button(576,541,301,37,TILE,93,"Voir les récompenses","",()->go(0));
            art.box(906,348,326,244,TILE);
            art.text("Événements",1069,373,23,GOLD,268);
            art.icon(94,1069,436,86);
            art.text(value("eventType")==0?"Invasion astrale":"Assaut lunaire",1069,489,19,WHITE,242);
            art.text(flag("off")?"Inactif":"Actif",1069,516,18,GREEN,214);
            button(924,541,290,39,TILE,20,"Gérer l’événement","",()->adminPage(3));
        } else {
            switch(adminTab) {
                case 1,8 -> {
                    var lines=adminTab==1?online:state.getString("logs").lines().toList();
                    offset=Math.min(offset,Math.max(0,lines.size()-5));
                    if(lines.isEmpty()) art.text("Journal vide",746,359,23,LILAC,633);
                    for(int i=0;i<5 && i+offset<lines.size();i++) {
                        String line=lines.get(offset+i);
                        if(adminTab==1) button(250,281+i*52,958,44,TILE,84,line+" • "+value("balance:"+line)+" cristaux","Sélectionner",()->{
                            target=line; adminPage(0);
                        });
                        else art.text(line,730,303+i*52,20,WHITE,904);
                    }
                    if(lines.size()>5) {
                        rail(279,255,offset,lines.size()-5);
                        button(296,552,431,41,TILE,28,"Précédent","",()->offset=Math.max(0,offset-5));
                        button(781,552,431,41,TILE,29,"Suivant","",()->offset=Math.min(lines.size()-5,offset+5));
                    }
                }
                case 2 -> {
                    adminButton(311,302,844,19,"Ajouter 250 XP",1);
                    adminButton(311,368,844,27,"Débloquer un niveau",2);
                    adminButton(311,434,844,23,"Prolonger la saison de 7 jours",10);
                    adminButton(311,500,844,11,"Terminer la saison et en démarrer une nouvelle",9);
                }
                case 3 -> {
                    adminButton(311,312,844,20,flag("off")?"Activer":"Désactiver",4);
                    adminButton(311,382,844,94,value("eventType")==0?"Passer à Assaut lunaire • 40 monstres":"Passer à Invasion astrale • 20 monstres",5);
                }
                case 4 -> {
                    adminButton(311,312,844,93,"Donner un coffre astral",0);
                    button(311,380,844,42,TILE,22,"Collection des récompenses","",()->go(11));
                }
                case 5 -> adminButton(311,318,844,1,"Solde : "+value("balance:"+target)+" • Ajouter 100 cristaux",3);
                case 6 -> {
                    adminButton(311,318,844,12,"Annonce globale : découvrez vos récompenses avec /pass",8);
                    button(311,382,844,42,TILE,0,"Ouvrir /pass","",()->go(0));
                }
                case 7 -> adminButton(311,318,844,89,(flag("delegate:"+target)?"Retirer":"Accorder")+" la gestion des cadeaux en Créatif",7);
                case 9 -> adminButton(311,318,844,83,flag("paused")?"Relancer le pass":"Activer la maintenance du pass",6);
            }
        }
        adminButton(229,609,243,12,"Annonce globale",8);
        adminButton(482,609,243,83,flag("paused")?"Relancer":"Maintenance",6);
        button(735,609,243,40,TILE,89,"Permissions","",()->adminPage(7));
        button(988,609,243,40,TILE,85,"Logs du pass","",()->adminPage(8));
    }
    private final Editor editor=new Editor();
    private final class Editor {
        int tab,row=1,level=1,slot,item,amount=1,price,custom,base,focus,goal,duration=24,xp,gems;
        String name="",filter="",pending="";
        boolean loaded,stop;

        boolean type(char c){
            String old=focus==1?name:filter;
            String value=old;
            if(c=='\b')value=old.isEmpty()?"":old.substring(0,old.length()-1);
            else if(old.length()<22 && (Character.isLetterOrDigit(c) || " -_'".indexOf(c)>=0))value+=c;
            if(focus==1)name=value;
            else {
                filter=value;
                var ids=options();
                if(!ids.isEmpty())item=ids.get(0);
                amount=1;
            }
            pending="";
            return true;
        }
        List<Integer> options(){
            String term=MarketSearch.normalize(filter);
            return term.isEmpty()?Studio.ITEMS:Studio.ITEMS.stream()
                    .filter(i->MarketSearch.normalize(Loot.name(i)).contains(term)).toList();
        }
        int tier(){return TRACK_START[row]+level-1;}
        void load(){
            loaded=true;
            pending=filter="";
            focus=0;
            amount=1;
            if(tab==0){
                row=Math.max(1,row);
                price=Studio.price(rules(),row);
                stop=rules().getBoolean("stop"+row);
            } else if(tab==1){
                level=Math.min(level,trackLength(row));
                var list=Studio.rewards(rules(),tier());
                slot=Math.min(slot,list.size()-1);
                var p=list.get(slot);
                item=p.item();
                amount=Math.min(p.amount(),Studio.limit(item));
            } else if(tab==2){
                boolean exists=custom<rules().getInt("count");
                name=exists?rules().getString("name"+custom):"";
                base=exists?rules().getInt("base"+custom):2;
                price=exists?rules().getInt("cost"+custom):1500;
                item=exists?rules().getInt("bonus"+custom):1;
            } else {
                goal=value("eventType");
                xp=Studio.xp(rules());
                gems=Studio.gems(rules());
            }
        }
        void step(int x,int y,int w,String label,java.util.function.IntConsumer change) {
            button(x,y,46,46,TILE,-1,"−","Précédent",()->{change.accept(-1);pending="";});
            art.box(x+51,y,w-102,46,PANEL);
            art.text(label,x+w/2,y+23,20,WHITE,w-117);
            button(x+w-46,y,46,46,TILE,-1,"+","Suivant",()->{change.accept(1);pending="";});
        }
        void apply(int x,int w,int action,String label,String args) {
            String request=rules().getInt("rev")+":"+args;
            String key=action+"/"+request;
            button(x,602,w,50,key.equals(pending)?AMBER:READY,-1,key.equals(pending)?"Confirmer":label,"Cliquer deux fois pour appliquer",()->{
                if(pending.equals(key)) {
                    PassNetwork.request("studio",action,value("season"),request);
                    pending="";
                } else pending=key;
            });
        }
        boolean picker(int y){
            var ids=options();
            button(237,y,353,46,focus==2?PURPLE:TILE,-1,filter.isEmpty()?"Chercher un objet…":filter,"Saisir le nom",()->focus=2);
            button(596,y,46,46,TILE,-1,"×","Effacer",()->{filter="";focus=2;});
            boolean valid=ids.contains(item);
            if(valid)art.icon(item,689,y+22,49);
            step(728,y,490,valid?Loot.name(item):"Aucun résultat",by->{
                if(ids.isEmpty())return;
                item=ids.get(Math.floorMod(ids.indexOf(item)+by,ids.size()));
                amount=1;
            });
            return valid;
        }
        void draw(){
            if(!loaded)load();
            String[] labels={"Pass","Récompenses","Crates","Événements","Sauvegardes"};
            for(int i=0;i<5;i++){
                int k=i;
                button(226+i*202,280,193,44,i==tab?PURPLE:TILE,-1,labels[i],"",()->{tab=k;loaded=false;});
            }
            if(tab<2)step(237,350,465,"Pass "+TRACKS[row],by->{
                int first=tab==0?1:0;
                row=first+Math.floorMod(row-first+by,TRACKS.length-first);
                level=1;slot=0;loaded=false;
            });
            switch(tab){
                case 0 -> {
                    step(729,350,488,price+" cristaux",by->price=Math.max(1,Math.min(100000,price+by*10)));
                    button(237,428,465,52,stop?AMBER:READY,TRACK_ICONS[row],stop?"Vente suspendue":"Vente ouverte","Changer la disponibilité",()->stop=!stop);
                    step(729,431,488,"Ajuster de 100",by->price=Math.max(1,Math.min(100000,price+by*100)));
                    art.text("Les joueurs ayant déjà ce Pass gardent leurs "+trackLength(row)+" niveaux.",727,544,21,LILAC,950);
                    button(238,602,442,50,TILE,93,"Modifier les lots","",()->{tab=1;loaded=false;});
                    apply(729,488,0,"Enregistrer le Pass",row+":"+price+":"+(stop?1:0));
                }
                case 1 -> {
                    step(728,350,302,"Niveau "+level,by->{level=1+Math.floorMod(level-1+by,trackLength(row));loaded=false;});
                    step(1040,350,178,"10",by->{level=1+Math.floorMod(level-1+10*by,trackLength(row));loaded=false;});
                    var list=Studio.rewards(rules(),tier());
                    step(237,412,465,"Lot "+(slot+1)+" / "+list.size(),by->{slot=Math.floorMod(slot+by,list.size());loaded=false;});
                    art.text("Actuel • "+list.get(slot).title(),970,435,20,GOLD,502);
                    boolean ok=picker(474);
                    int max=Studio.limit(item);
                    step(237,534,465,"Quantité • "+amount,by->amount=Math.min(max,Math.max(1,amount+by)));
                    if(max>1)step(730,534,485,"Ajuster de "+(max>64?100:10),by->amount=Math.min(max,Math.max(1,amount+by*(max>64?100:10))));
                    else art.text("Objet individuel",964,557,20,LILAC,406);
                    String args=tier()+":"+slot+":";
                    apply(237,465,1,"Restaurer le lot initial",args+"-1:0");
                    if(ok)apply(730,485,1,"Remplacer le lot",args+item+":"+amount);
                }
                case 2 -> {
                    int count=rules().getInt("count");
                    boolean exists=custom<count;
                    step(237,350,465,exists?"Crate "+(custom+1):"Nouvelle crate",by->{
                        custom=Math.floorMod(custom+by,Math.min(count+1,Studio.MAX_CRATES));loaded=false;
                    });
                    button(730,350,487,46,focus==1?PURPLE:TILE,-1,name.isEmpty()?"Nom de la crate…":name,"Saisir le nom",()->focus=1);
                    step(237,411,465,"Lots • "+Loot.TYPES[base],by->base=Math.floorMod(base+by,Loot.TYPES.length));
                    step(730,411,487,price+" pièces / clé",by->price=Math.max(50,Math.min(100000,price+50*by)));
                    art.text("Bonus garanti par clé • "+Loot.name(item),728,488,21,GOLD,930);
                    boolean ok=picker(519);
                    if(exists)apply(237,465,4,rules().getBoolean("disabled"+custom)?"Réactiver":"Fermer la crate",custom+":0:0");
                    if(ok && !name.isBlank())apply(730,487,2,exists?"Modifier":"Créer",custom+":"+price+":"+item+":"+base+":"+name);
                }
                case 3 -> {
                    step(237,350,465,goal==0?"Invasion • 20 monstres":"Assaut • 40 monstres",by->goal=1-goal);
                    step(730,350,487,"Durée • "+duration+" h",by->duration=Math.min(720,Math.max(1,duration+by)));
                    step(237,429,465,xp+" XP",by->xp=Math.min(10000,Math.max(50,xp+50*by)));
                    step(730,429,487,gems+" cristaux",by->gems=Math.min(1000,Math.max(0,gems+5*by)));
                    long end=rules().getLong("until");
                    art.text(flag("off")?"Événement fermé":end==0?"Actif sans date de fin":"Actif • "+Math.max(0,(end-state.getLong("now"))/60)+" min restantes",725,527,22,GOLD,935);
                    art.text("Une récompense par jour. La progression du jour reste acquise.",725,564,19,LILAC,936);
                    adminButton(237,608,465,23,flag("off")?"Relancer sans limite":"Arrêter",4);
                    apply(730,487,3,"Démarrer pour "+duration+" h",goal+":"+xp+":"+gems+":"+duration);
                }
                case 4 -> {
                    art.icon(85,725,391,83);
                    art.text("Sauvegarde automatique de Starling",728,463,28,GOLD,937);
                    art.text("À chaque sauvegarde du monde • 10 dernières copies",728,520,22,WHITE,904);
                    art.text("Dossier du monde / starling-backups",728,569,22,LILAC,898);
                }
            }
        }
    }
}
