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
            "Saison","Classement","Boutique Pass","Archives","Pass Premium","Améliorations",
            "Notifications","Collection","Administration"};
    private static final int[] SYMBOLS = {0,12,13,20,6,21,1,22,11,27,82,93,83};
    private record Area(Rectangle bounds, String hint, Runnable click) {}
    private final List<Area> areas = new ArrayList<>();
    private CompoundTag state;
    private int rank, track, category, back=13, adminTab;
    private String target="";
    private static final int CATALOGUE=18, CART=19, RECEIPTS=20, FIND=21, TRACK_WINDOW=6;
    private String query="",approvedQuote="";
    private boolean typing,allTracks=true;
    private int trackStart,previewIndex,previewItem=-1;
    private float rotation;
    private long synced=System.currentTimeMillis();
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
            screen.state = response.state();
            screen.synced=System.currentTimeMillis();
            if(!screen.approvedQuote.equals(Shop.quote(screen.state,screen.state.getLong("now")))) screen.approvedQuote="";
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
        hover.message(text,3200);
    }
    private void go(int next) {
        if (next == 8) { chooseTrack(1); return; }
        page = next;
        typing=page==CATALOGUE || page==FIND;
        query=approvedQuote="";
        previewIndex=0;
        rotation=0;
        dragging = false;
        if (next == 12) adminTab = 0;
        category=0;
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
        if((page==14 || page==CATALOGUE || page==CART) && ticks%20==0) dirty=true;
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
        if(page>=CATALOGUE) { offset=Math.max(0,offset+by);dirty=true; }
        else if(page==0)scroll(by);
        else if(page==14){
            int index=category==3?2:category;
            category=new int[]{0,1,3}[Math.max(0,Math.min(2,index+by))];
            confirm=-1;
            dirty=true;
        }
        else if(page==1){group=Math.max(0,Math.min(3,group+by));dirty=true;}
        else if(page==6 && category<2){offset=Math.max(0,Math.min(Shop.LAST_PAGE,offset+by));confirm=-1;dirty=true;}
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
        else if(page>=CATALOGUE) market();
        else if(page==13)home();
        else if(page==14)store();
        else if(page==15 || page==16)exchange();
        else if(page==17)settings();
        else if(page==12) administration();
        else if(page==11) collection();
        else if(page==10) notifications();
        else if(page==6) shop();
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
            case 14 -> 0;
            case 15 -> 1;
            case 16 -> 2;
            case 6 -> 3;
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
        if (page == 12 || page>=CATALOGUE) return;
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
        int[] tabs={0,1,2,3,4,flag("creative") ? 12 : 6};
        int[] edges={218,395,560,736,904,1063,1247};
        for(int i=0;i<tabs.length;i++) {
            int next=tabs[i],x=edges[i],w=edges[i+1]-x;
            if(page==1 && next!=6) area(x,105,w,64,"",()->go(next));
            else {
                if(page==1)clear(x,105,w,64);
                button(x+5,112,w-10,50,page==next?PURPLE:PANEL,next==0?11:SYMBOLS[next],
                        next==0?"Pass":next==6?"Boutique":PAGES[next],"",()->go(next));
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
        int[] left={13,14,0,5,17};
        int[] icons={96,92,11,21,83};
        String[] names={"Accueil","Boutique","Pass","Classement","Paramètres"};
        int selected=switch(page) {
            case 13 -> 0;
            case 14,15,16,CATALOGUE,CART,RECEIPTS -> 1;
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
        if(page==15 || page==16) area(0,0,178,78,"Retour",()->go(back));
        else {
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
            if(page!=15 && page!=16)back=page;
            go(destination);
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
        area(760,574,493,100,"Boutique du Pass",()->go(6));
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
        art.text(active?"Saison "+value("season")+"  •  "+limit+" niveaux":"Débloquer • "+PRICES[track]+" cristaux",588,264,21,WHITE,384);
        area(220,175,1020,124,"Boutique du Pass",()->{go(6);offset=Shop.pageFor(track);});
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
            var prizes=bundle(id);
            boolean taken=flag("taken"+id),available=PassData.available(state,id);
            Runnable select=()->{
                if(available)send("reward",id);
                else if(!active){go(6);offset=Shop.pageFor(track);}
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
            var p=bundle(TRACK_START[track]+num-1).get(0);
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
    private void order(String action,int id){
        if(confirm==id){confirm=-1;send(action,id);}
        else confirm=id;
    }
    private void exchange(){
        boolean gems=page==15;
        // No real-world checkout. All displayed prices are debited from the other wallet.
        for(int i=0;i<6;i++){
            int id=i+(gems?0:6),x=(gems?383:378)+351*(i%3),y=(gems?310:305)+(gems?186:187)*(i/3);
            if(gems && i>0){
                int discount=100-Shop.COST[id]*5/Shop.QUANTITY[id];
                art.box(x+52,y+4,104,35,AMBER);
                art.text("−"+discount+" %",x+104,y+21,19,WHITE,89);
            }

            if(gems){
                clear(x-88,y+84,176,35);
                art.text(Shop.QUANTITY[id]+" Gems",x,y+100,23,WHITE,171);
            }else{
                clear(x-6,y+5,151,98);
                art.text(Shop.QUANTITY[id]+" pièces",x+70,y+36,21,GOLD,128);
                if(i>0)art.text("−"+(Math.round(100-Shop.COST[id]*1000f/Shop.QUANTITY[id]))+" %",x+70,y+75,19,GREEN,116);
            }
            int top=y+(gems?121:104);
            clear(x-128,top-5,271,51);
            String label=Shop.COST[id]+(gems?" pièces":" cristaux");
            art.box(x-117,top,234,39,PURPLE);
            art.icon(gems?4:1,x-90,top+20,30);
            art.text(purchaseText(id,label),x+17,top+19,19,WHITE,180);
            area(x-155,y,310,166,Shop.QUANTITY[id]+(gems?" cristaux":" pièces")+" contre "+label,()->order("exchange",id));
        }
    }
    private void link(String command){minecraft.player.connection.sendCommand(command);}
    @Override public boolean charTyped(char c,int modifiers) {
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
        if(typing) {
            if(key==259 && !query.isEmpty()) query=query.substring(0,query.length()-1);
            else if(key==256 || key==257) { typing=false;dirty=true;return true; }
            else if(key!=259) return false;
            resetSearch();
            return true;
        }
        if(key==256 && page>=CATALOGUE) { go(page==FIND?0:14);return true; }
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
        var hits=MarketSearch.rewards(query,allTracks?-1:track);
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

    private String offerHint(int id) {
        return "Ajouter au panier • "+Shop.OFFERS[id].name()+"\n"+java.util.Arrays.stream(Shop.OFFERS[id].items())
                .map(Prize::title).collect(java.util.stream.Collectors.joining("\n"));
    }
    private void marketLinks(int y) {
        int n=java.util.Arrays.stream(Shop.basket(state)).sum();
        button(232,y,242,49,page==CATALOGUE?PURPLE:TILE,-1,"Catalogue • Recherche","",()->go(CATALOGUE));
        button(483,y,228,49,page==CART?PURPLE:TILE,92,"Panier ("+n+")","",()->go(CART));
        button(720,y,204,49,page==RECEIPTS?PURPLE:TILE,12,"Historique","",()->go(RECEIPTS));
        long now=state.getLong("now");
        long seconds=Math.max(0,3600-now%3600-(System.currentTimeMillis()-synced)/1000);
        button(933,y,296,49,AMBER,23,"Flash −25 %% • %02d:%02d".formatted(seconds/60,seconds%60),
                Shop.OFFERS[Shop.flash(now)].name(),()->{go(CATALOGUE);query=Shop.OFFERS[Shop.flash(now)].name();typing=false;});
    }
    private void market() {
        marketLinks(115);
        button(229,183,177,43,TILE,28,"Boutique","",()->go(14));
        long now=state.getLong("now");
        if(page==RECEIPTS) {
            var lines=state.getString("purchases").lines().toList();
            art.text("Mes 30 derniers achats",805,204,24,GOLD,660);
            browse(478,604,514,lines.size(),5);
            for(int i=0;i<5 && offset+i<lines.size();i++) {
                String[] parts=lines.get(offset+i).split("\t",2);
                int y=239+i*71;
                art.box(232,y,994,61,TILE);
                art.text(parts[0],730,y+17,18,LILAC,960);
                if(parts.length==2) art.text(parts[1],730,y+42,20,WHITE,960);
                area(232,y,994,61,String.join("\n",parts),()->{});
            }
            return;
        }
        int[] counts=Shop.basket(state);
        int cost=Shop.total(counts,now),balance=value("gems")-cost;
        boolean cart=page==CART;
        if(cart) button(425,183,196,43,PANEL,-1,"Vider le panier","",()->send("emptyCart",0));
        else searchField(422,181,450);
        art.text("Solde • "+value("gems")+" ◆",1064,204,21,GOLD,322);
        List<Integer> ids=MarketSearch.offers(query);
        if(cart) ids.removeIf(i->counts[i]==0);
        browse(235,604,286,ids.size(),5);
        for(int i=0;i<5 && i+offset<ids.size();i++) {
            int id=ids.get(i+offset),y=240+i*66;
            var offer=Shop.OFFERS[id];
            boolean flash=id==Shop.flash(now);
            art.box(232,y,994,56,flash?LUXE:TILE);
            art.icon(offer.items()[0].item(),270,y+28,49);
            art.text(offer.name(),464,y+28,21,WHITE,314);
            art.text((flash?"−25 %   ":"")+Shop.price(id,now)+" ◆",718,y+28,20,flash?GOLD:LILAC,169);
            area(232,y,567,56,offerHint(id),()->send("addCart",id));
            button(814,y+7,49,42,PANEL,-1,"−","Retirer un article",()->send("subCart",id));
            art.text("× "+counts[id],910,y+28,21,WHITE,76);
            button(956,y+7,49,42,PURPLE,-1,"+",offerHint(id),()->send("addCart",id));
            art.text(counts[id]*Shop.price(id,now)+" ◆",1112,y+28,20,GOLD,179);
        }
        if(ids.isEmpty()) art.text(cart?"Ton panier est vide":"Aucune offre trouvée",727,402,26,LILAC,750);
        art.text("Total • "+cost+" ◆",740,599,22,WHITE,386);
        art.text("Après achat • "+balance+" ◆",740,631,20,balance<0?0xff7070:GREEN,386);
        String quote=Shop.quote(state,now);
        button(955,590,266,58,cart && balance>=0 && cost>0?READY:PURPLE,92,
                !cart?"Voir le panier":quote.equals(approvedQuote)?"Confirmer":"Acheter","",()->{
            if(!cart) go(CART);
            else if(cost==0 || balance<0) notifyPlayer(cost==0?"Panier vide":"Cristaux insuffisants");
            else if(!quote.equals(approvedQuote)) approvedQuote=quote;
            else { approvedQuote="";PassNetwork.checkout(state); }
        });
    }

    private void store(){
        int[] starts={216,365,507,654,820,974,1124,1254};
        for(int i=0;i<7;i++){
            int tab=i;
            area(starts[i],98,starts[i+1]-starts[i],68,"",()->{
                switch(tab){
                    case 2 -> link("crates");
                    case 4 -> link("familier");
                    case 5 -> {back=14;go(15);}
                    case 6 -> go(11);
                    default -> {category=tab;confirm=-1;}
                }
            });
        }
        if(category!=0){
            clear(222,104,144,63);
            button(227,108,129,51,PANEL,0,"Accueil","",()->category=0);
            art.box(starts[category]+3,105,starts[category+1]-starts[category]-7,55,PURPLE);
            art.text(category==1?"Packs":"Cosmétiques",(starts[category]+starts[category+1])/2,132,20,WHITE,130);
        }
        int[] offers=category==0?new int[]{0,1,2,3}:category==1?new int[]{0,2,3,6}:new int[]{4,5,6,3};
        int flash=Shop.flash(state.getLong("now"));
        int swap=0;
        for(int i=1;i<offers.length;i++) if(offers[i]==flash) swap=i;
        if(category==0) {
            offers[swap]=offers[0];
            offers[0]=flash;
        }
        // Keep the entire welcome banner above the market controls.
        var sheet=CrateArt.sheet("pass0");
        art.g.drawImage(sheet,207,171,1255,317,
                207*sheet.getWidth()/1280,171*sheet.getHeight()/720,
                1255*sheet.getWidth()/1280,344*sheet.getHeight()/720,null);
        clear(207,317,1048,62);
        marketLinks(323);
        for(int i=0;i<4;i++){
            int id=offers[i],x=347+258*i;
            var offer=Shop.OFFERS[id];
            clear(x-109,391,218,139);
            art.text(offer.name(),x,405,20,WHITE,205);
            art.icon(offer.items()[0].item(),x,457,66);
            if(id==flash) art.text("−25 %",x+72,447,17,GOLD,64);
            art.box(x-87,495,174,37,PURPLE);
            art.text("+  "+Shop.price(id,state.getLong("now"))+" ◆",x,514,19,WHITE,155);
            area(x-118,382,236,155,offerHint(id),()->send("addCart",id));
        }
        area(224,550,490,124,"Boutique du Pass",()->go(6));
        area(728,550,517,124,"Crates",()->link("crates"));
    }
    private void shop(){
        int[] destinations={0,6,1,2,3,4};
        int[] positions={211,377,602,760,944,1123,1265};
        for(int i=0;i<6;i++){
            int dest=destinations[i];
            area(positions[i],97,positions[i+1]-positions[i],72,"",()->go(dest));
        }
        int[] destinationsByRow={0,1,2,3,9,11,14};
        String[] categoryLabels={"Recommandé","Passes","Niveaux","Packs d’avancement","Bonus & utilitaires","Récompenses exclusives","Cosmétiques"};
        int[] categoryIcons={19,11,27,93,0,24,91};
        clear(213,349,222,316);
        sections.layout(220,354,210,302,categoryLabels.length,5,category);
        for(int i=sections.first();i<sections.end();i++){
            int dest=destinationsByRow[i],y=354+62*(i-sections.first());
            art.tab(220,y,184,54,categoryIcons[i],categoryLabels[i],i==category);
            area(220,y,184,54,categoryLabels[i],()->{
                if(dest>=9){go(dest);category=3;}
                else {category=dest;offset=0;confirm=-1;}
            });
        }
        paintRail(art,sections);
        clear(456,310,786,201);
        art.text(category<2?"Pass de la saison • "+(offset+1)+" – "+(offset+3)+" / "+(TRACKS.length-1):"Packs et progression",761,330,23,GOLD,580);
        for(int i=0;i<3;i++){
            int row=offset+1+i,x=480+247*i;
            if(category>=2){
                int id=i+1;
                String[] names={"Premium + 10 niv.","Élite + 25 niv. + couronne","+10 niveaux"};
                int[] prices={1390,2490,900};
                art.box(x,354,223,148,TILE);
                art.icon(25,x+112,398,77);
                art.text(names[i],x+112,448,18,GOLD,208);
                art.text(purchaseText(id,"◆ "+prices[i]),x+112,478,21,WHITE,205);
                area(x,354,223,148,"Acheter ce pack",()->order("pack",id));
                continue;
            }
            boolean active=unlocked(state,row);
            art.box(x,354,223,148,active?READY:TILE);
            art.icon(TRACK_ICONS[row],x+112,394,70);
            art.text("Pass "+TRACKS[row],x+112,438,21,GOLD,209);
            art.box(x+14,457,195,36,PURPLE);
            art.text(active?"Voir le pass":purchaseText(row,"◆ "+PRICES[row]),x+112,475,19,WHITE,180);
            area(x,354,223,148,"Pass "+TRACKS[row]+"\n"+trackLength(row)+" niveaux"+(row==2?" • +50 % XP":""),()->{
                if(active)chooseTrack(row);
                else order("track",row);
            });
        }
        if(category<2)rail(354,146,offset,Shop.LAST_PAGE);
        int[] quantity={1,10,25};
        int[] prices={100,900,1990};
        String[] labels={"+1 niveau","+10 niveaux","+25 niveaux","Bonus XP","Missions","Packs"};
        int[] icons={19,19,19,27,12,25};
        clear(451,552,790,126);
        for(int i=0;i<6;i++){
            int tile=i,x=457+130*i;
            art.box(x,558,118,113,TILE);
            art.icon(icons[i],x+59,585,49);
            art.text(labels[i],x+59,619,16,WHITE,109);
            art.text(i<3?purchaseText(100+quantity[i],"◆ "+prices[i]):"Voir",x+59,649,17,LILAC,107);
            area(x,558,118,113,"",()->{
                if(tile<3)order("pack",100+quantity[tile]);
                else if(tile==5){category=3;confirm=-1;offset=0;}
                else go(tile==3?9:1);
            });
        }
    }
    private void settings(){
        int[] destinations={13,6,10,7,9,11,12};
        String[] labels={"Accueil","Boutique du Pass","Notifications","Archives","Améliorations","Collection","Administration"};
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
                        "+"+boost(state,500)+" XP  •  25 cristaux",flag("eventDone"),flag("off"),()->send("event",0));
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
                row(5,11,"Parcours et bonus de saison","Boutique du Pass",()->go(6));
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
            case 9 -> {
                offer(0,1);
                offer(1,2);
                for(int i=3;i<6;i++) offer(i,i);
                row(2,12,"Les bonus s’appliquent aux missions de la saison","Missions",()->go(1));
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
        art.icon(83,255,140,51);
        art.text("Administration du Pass",506,140,28,GOLD,417);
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
}
