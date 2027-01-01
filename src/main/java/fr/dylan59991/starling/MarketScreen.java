package fr.dylan59991.starling;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import java.awt.Rectangle;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

import static fr.dylan59991.starling.Market.*;
import static fr.dylan59991.starling.MarketOffice.*;
import static fr.dylan59991.starling.PassArt.*;
import static fr.dylan59991.starling.PassArt.Style.*;

final class MarketScreen extends StarlingScreen {
    private record Area(Rectangle bounds,String hint,Runnable click){}
    private final List<Area> areas=new ArrayList<>();
    private final HoverCard hover=new HoverCard();
    private final MarketPanels panels=new MarketPanels(this);
    CompoundTag state;
    private Market market;
    long now,synced;
    private DynamicTexture texture;
    private ResourceLocation location;
    private PassArt art;
    int page,offset;
    private int ticks,banner,sort,rarity=-1,left=-1,right=-1,confirm=-1;
    String query="";
    private String approved="";
    boolean typing;
    private boolean favorites,sortFlash;
    private MarketFilters filters=new MarketFilters();
    private int premiumTab;
    private int priceDrag;
    private static final int[] NAV={0,ALL,1,2,3,4,5,6,7,8,9,10,PREMIUM_PAGE,11,FLASH,12,13,14,15,16,CART,HISTORY,CLUB};
    private static final int[] ICONS={96,22,32,45,55,61,50,70,10,78,8,93,11,27,19,20,30,11,98,76,92,12,11};
    private static final int[] COLORS={0xffe6bc,0x83ef65,0x71caff,0xe688ff,0xffbe53,0xff7660,0xb6acff,0xf4ddff};


    private MarketScreen(MarketNetwork.View view){
        super(Component.literal("Starling Market"),720);
        update(view);
        go(view.page());
    }
    static void receive(MarketNetwork.View r){
        var mc=Minecraft.getInstance();
        if(r.page()>=0)mc.setScreen(new MarketScreen(r));
        else if(mc.screen instanceof MarketScreen s)s.update(r);
    }
    private void update(MarketNetwork.View r){
        var previous=state;
        state=r.data();
        synced=System.currentTimeMillis();
        long next=state.getLong("now");
        if(page==ADMIN && !state.getBoolean("marketAdmin"))go(0);
        if(previous==null || next/3600!=now/3600 || !rules().equals(previous.getCompound("studio"))
                || revision(market.office,now)!=revision(market.office,next))
            market=new Market(rules(),next);
        now=next;
        if(!approved.equals(quote()))approved="";
        if(!r.message().isEmpty())note(r.message());
        dirty=true;
    }
    private CompoundTag rules(){return state.getCompound("studio");}
    private int value(String k){return state.getInt(k);}
    private String quote(){return Market.quote(state,rules(),now);}
    private void note(String s){hover.message(s,2500);}
    private void send(String action,int id){send(action,id,"");}
    void send(String action,int id,String text){
        MarketNetwork.NET.sendToServer(new MarketNetwork.Action(action,id,quote(),text));
    }
    void go(int next){
        page=next;offset=0;confirm=-1;
        query=approved="";
        filters=new MarketFilters();
        premiumTab=priceDrag=0;
        typing=false;
        favorites=false;rarity=-1;sort=0;
        dirty=true;
    }
    void area(int x,int y,int w,int h,String hint,Runnable click){
        areas.add(new Area(new Rectangle(x,y,w,h),hint,click));
    }
    void button(int x,int y,int w,int h,Style style,String label,String hint,Runnable action){
        art.box(x,y,w,h,style);
        art.text(label,x+w/2,y+h/2,h>42?20:17,WHITE,w-14);
        area(x,y,w,h,hint,action);
    }
    private Area at(double x,double y){
        for(var a:areas)if(a.bounds.contains(artX(x),artY(y)))return a;
        return null;
    }
    @Override protected boolean clickContent(double x,double y){
        var a=at(x,y);
        if(a==null)return false;
        a.click.run();dirty=true;return true;
    }
    @Override protected boolean scrollContent(double delta){
        int by=delta<0?1:-1;
        if(page==DETAIL)panels.turn(15*by);
        else if(page==0)banner=Math.floorMod(banner+by,4);
        else if(page==PREMIUM_PAGE)premiumTab=Math.floorMod(premiumTab+by,4);
        else offset=Math.max(0,offset+by);
        dirty=true;
        return true;
    }
    @Override public boolean charTyped(char c,int modifiers){
        if(!typing || Character.isISOControl(c) || query.length()>=40)return false;
        query+=c;offset=0;dirty=true;return true;
    }
    @Override public boolean keyPressed(int key,int scan,int mods){
        if(typing){
            if(isPaste(key))minecraft.keyboardHandler.getClipboard().chars().limit(40).forEach(c->charTyped((char)c,mods));
            else if(key==259 && !query.isEmpty())query=query.substring(0,query.length()-1);
            else if(key==256 || key==257)typing=false;
            else return false;
            offset=0;dirty=true;return true;
        }
        if(key==256 && page==DETAIL){page=PREMIUM_PAGE;dirty=true;return true;}
        if(key==256 && page!=0){go(0);return true;}
        return super.keyPressed(key,scan,mods);
    }
    @Override public boolean isPauseScreen(){return false;}
    @Override public void tick(){
        if(++ticks%20==0 && (page==0 || page==FLASH || page==ALL && (filters.promo || filters.physical)))dirty=true;
        if(ticks%100==0)send("sync",0);
    }
    @Override public void removed(){
        hover.release();
        if(location!=null)minecraft.getTextureManager().release(location);
        location=null;texture=null;dirty=true;
    }
    @Override public void render(GuiGraphics gg,int mx,int my,float partial){
        if(dirty)compose();
        gg.fill(0,0,width,height,0xe00c0519);
        gg.pose().pushPose();
        gg.pose().translate(width/2f,height/2f,0);
        gg.pose().scale(scale(),scale(),1);
        gg.blit(location,-640,-360,0,0,1280,720,1280,720);
        if(page==DETAIL)panels.model(gg);
        gg.pose().popPose();
        var a=at(mx,my);
        hover.render(gg,mx,my,width,height,scale(),a==null?"":a.hint);
    }
    @Override protected void compose(){
        beginMenu();areas.clear();dirty=false;
        art=new PassArt();
        art.g.drawImage(CrateArt.sheet("market"),0,0,1280,720,null);
        header();
        if(page==ADMIN || page==AGENDA || page==DETAIL)panels.draw(art,market,now);
        else if(page==0)home();
        else if(page==ALL || page==PREMIUM_PAGE || page==FLASH)showcase();
        else{
            art.g.setColor(new Color(0x100b1f));
            art.g.fillRect(798,116,338,24);
            art.box(288,128,857,555,PANEL);
            toolbar();
            switch(page){
                case HISTORY -> history();
                case CLUB -> club();
                case COMPARE -> comparison();
                case COINS,GEMS -> exchange();
                default -> catalogue();
            }
        }
        art.g.dispose();
        if(texture==null){
            texture=new DynamicTexture(1280,720,false);
            location=minecraft.getTextureManager().register("starling_market",texture);
        }
        NativeImage pixels=texture.getPixels();
        int[] rgb=((java.awt.image.DataBufferInt)art.image.getRaster().getDataBuffer()).getData();
        for(int i=0;i<rgb.length;i++){
            int c=rgb[i];
            pixels.setPixelRGBA(i%1280,i/1280,(c&0xff00ff00)|((c>>16)&255)|((c&255)<<16));
        }
        texture.upload();texture.setFilter(true,false);art=null;
    }
    private void header(){
        int[] x={796,964,1120},dest={COINS,GEMS,CLUB};
        String[] currencies={"coins","gems","points"},tips={"Obtenir des pièces","Obtenir des cristaux","Club • Points de fidélité"};
        for(int i=0;i<3;i++){
            int k=i;
            art.text(String.format(java.util.Locale.FRANCE,"%,d",value(currencies[i])).replace(' ',' '),x[i]+76,77,20,WHITE,80);
            area(x[i],58,146,40,tips[i],()->go(dest[k]));
        }
        area(489,0,303,116,"Accueil • Starling Market",()->go(0));
        if(state.getBoolean("marketAdmin"))
            button(919,17,178,33,page==ADMIN?PURPLE:LUXE,"Administration","Gérer le marché",()->go(ADMIN));
        int selected=-1;
        for(int i=0;i<NAV.length;i++)if(NAV[i]==page)selected=i;
        sidebar.layout(36,121,235,526,NAV.length,16,selected);
        art.g.setColor(new Color(0x10091b));
        art.g.fillRect(35,120,222,526);
        for(int i=sidebar.first();i<sidebar.end();i++){
            int id=NAV[i],y=122+(i-sidebar.first())*33;
            String name=id==PREMIUM_PAGE?"Boutique Premium":id==FLASH?"Offres Flash":TABS[id];
            art.box(40,y,205,29,id==page?PURPLE:PANEL);
            art.icon(ICONS[i],66,y+14,28);
            art.text(name,160,y+14,17,id==page?GOLD:WHITE,155);
            area(37,y,211,32,name,()->go(id));
        }
        paintRail(art,sidebar);
    }
    int count(){return java.util.Arrays.stream(basket(state)).sum();}
    private void toolbar(){
        int[] ids={ALL,14,CART,HISTORY,CLUB};
        int[] positions={306,468,616,788,965,1134};
        for(int i=0;i<ids.length;i++){
            int id=ids[i];
            button(positions[i],147,positions[i+1]-positions[i]-9,40,page==id?PURPLE:TILE,
                    TABS[id]+(id==CART?" ("+count()+")":""),"",()->go(id));
        }
    }
    String stockLabel(int id){
        int n=market.stock(id);
        return n<0?"Stock illimité":n==0?"Épuisé":"Stock • "+n;
    }
    private String hint(Product p){return p.name()+" • "+p.price()+p.unit()+"\n"+p.detail()+"\n"+stockLabel(p.id())+" • Ajouter au panier"+(p.unique()?"":" • Maj + clic pour 10");}
    void add(int id){
        var product=market.get(id);
        if(market.stock(id)==0){note("Stock épuisé");return;}
        if(closed(product,rules())){note("Crate fermée");return;}
        if(product.kind()==Kind.TRACK && !available(product,state,rules())){note("Pass indisponible ou déjà actif");return;}
        send(hasShiftDown()?"addTen":"addCart",id);
    }
    private void home(){
        int featured=featured(market.office,now);
        int[] slides={featured>=0 && market.get(featured)!=null?featured:0,14,Shop.flash(now),7};
        if(banner==0 && featured>=0){
            var offer=market.get(slides[0]);
            art.box(301,134,834,142,LUXE);
            productArt(offer,958,203,119);
            art.text("À la une • "+offer.name(),610,177,30,GOLD,487);
            art.text(offer.price()+offer.unit()+" • "+stockLabel(offer.id()),610,221,22,WHITE,478);
            art.icon(28,328,210,41);art.icon(29,1096,210,41);
        }
        if(banner>0){
            art.g.setColor(new Color(0x100b1f));
            art.g.fillRect(798,116,338,24);
            art.box(300,134,834,151,LUXE);
            String title=switch(banner){case 1->"Battle Pass";case 2->"Vente flash • −"+market.rate(slides[2])+" %";default->"Familiers et œufs";};
            String sub=switch(banner){case 1->Catalog.TRACKS.length+" parcours de saison";case 2->Shop.OFFERS[slides[2]].name()+" • "+market.get(slides[2]).price()+" cristaux";default->"Découvrir le bestiaire et les accessoires";};
            art.text(title,641,185,34,GOLD,535);
            art.text(sub,645,232,22,WHITE,555);
            art.icon(banner==1?11:banner==2?market.get(slides[2]).icon():410,992,209,111);
            art.icon(28,328,210,41);art.icon(29,1096,210,41);
        }
        for(int i=0;i<4;i++){
            int k=i;
            art.g.setColor(new Color(i==banner?0xffcd48:0xb29699));
            art.g.fillOval(639+27*i,280,14,14);
            area(632+27*i,273,27,25,"Offre "+(i+1),()->banner=k);
        }
        area(294,149,58,120,"Précédent",()->banner=(banner+3)%4);
        area(1078,149,58,120,"Suivant",()->banner=(banner+1)%4);
        area(353,140,720,132,banner==0?hint(market.get(slides[0])):"Découvrir",()->{
            if(banner==0)add(slides[0]);
            else if(banner==2)go(FLASH);
            else go(slides[banner]);
        });
        String[] labels={"Recherche","Pass","Panier ("+count()+")","Club","Historique"};
        int[] links={ALL,14,CART,CLUB,HISTORY};
        for(int i=0;i<links.length;i++){
            int k=i,x=528+90*i;
            art.text(labels[i],x+45,324,16,LILAC,85);
            area(x,307,89,34,labels[i],()->go(links[k]));
        }
        long seconds=Math.max(0,86400-now%86400-(System.currentTimeMillis()-synced)/1000);
        art.text("%02dh %02dm %02ds".formatted(seconds/3600,seconds/60%60,seconds%60),1054,324,17,WHITE,127);
        for(int i=0;i<5;i++){
            int id=10+i,x=317+i*163;
            var p=market.get(id);
            art.icon(4,x+22,444,24);
            art.text(""+p.price(),x+61,444,18,WHITE,52);
            art.g.setColor(new Color(0xb72d43));art.g.fillRoundRect(x+92,431,51,26,10,10);
            art.text("−"+market.rate(id)+"%",x+117,444,16,WHITE,48);
            if(i==0 || i==3)art.text(i==0?"×64":"×8",x+123,414,19,WHITE,42);
            area(x,347,151,117,hint(p),()->add(id));
        }
        for(int i=0;i<4;i++){
            int id=15+i,x=305+i*209;
            art.icon(1,x+66,665,29);
            art.text(""+market.get(id).price(),x+118,665,22,WHITE,78);
            if(i==3)art.text("×10",x+166,612,22,WHITE,48);
            area(x,528,198,157,hint(market.get(id)),()->add(id));
        }
        art.text("Flash −"+market.rate(Shop.flash(now))+" % • "+Shop.OFFERS[Shop.flash(now)].name(),915,498,18,GOLD,396);
        area(706,479,427,37,"Voir la vente flash",()->go(FLASH));
    }
    void browse(int length,int size,int x,int y,int width){
        int max=Math.max(0,length-size);
        offset=Math.min(max,offset);
        button(x,y,45,38,TILE,"‹","Précédent",()->offset=Math.max(0,offset-size));
        art.text(length==0?"Aucun résultat":(offset+1)+" – "+Math.min(offset+size,length)+" / "+length,x+width/2,y+19,17,WHITE,width-100);
        button(x+width-45,y,45,38,TILE,"›","Suivant",()->offset=Math.min(max,offset+size));
    }
    private void catalogue(){
        boolean cart=page==CART;
        int[] counts=basket(state);
        art.text(TABS[page],408,220,22,GOLD,206);
        if(cart){
            button(540,201,294,39,LUXE,"Club et coupons • −"+Club.discount(state,now)+" %","Sur les offres éligibles en cristaux",()->go(CLUB));
            button(856,201,268,39,TILE,confirm==90?"Confirmer":"Vider le panier","",()->order("emptyCart",90));
        }else{
            button(530,202,331,38,typing?PURPLE:TILE,(query.isEmpty()?"Rechercher…":query)+(typing?" ▏":""),"Chercher dans cette catégorie",()->typing=true);
            button(869,202,47,38,TILE,"×","Effacer",()->{query="";offset=0;typing=true;});
            button(926,202,198,38,favorites?AMBER:TILE,"★ Favoris","Mes favoris",()->{favorites=!favorites;offset=0;});
        }
        if(page==7 || page==15 || page==16){
            String[] subtabs={"Familiers","Œufs","Équipement","Poudres","Pack"};
            int[] targets={7,15,16,6,10};
            for(int i=0;i<5;i++){
                int k=i;
                button(306+165*i,251,156,33,page==targets[i]?PURPLE:PANEL,subtabs[i],"",()->{
                    go(targets[k]);
                    if(k==3)query="poudres astrales";
                    if(k==4)query="éclosion";
                });
            }
        }
        boolean pets=page==7||page==15||page==16;
        int rows=pets?4:5;
        int top=pets?294:253;
        if(!cart){
            button(306,top,245,32,TILE,new String[]{"Tri par prix","Prix croissant","Prix décroissant"}[sort],"Par monnaie",()->{sort=(sort+1)%3;offset=0;});
            button(562,top,263,32,rarity<0?TILE:PURPLE,rarity<0?"Toutes les raretés":MarketFilters.RANKS[rarity],"Changer la rareté",()->{rarity=rarity==7?-1:rarity+1;offset=0;});
            int n=(left<0?0:1)+(right<0?0:1);
            button(836,top,288,32,n==2?PURPLE:TILE,"Comparer • "+n+" / 2","Choisis deux offres avec ⇄",()->{
                if(n==2)go(COMPARE);
                else {left=right=-1;note("Sélectionne deux offres avec ⇄");}
            });
        }
        var list=market.list(state,page,query,rarity,favorites,sort);
        browse(list.size(),rows,308,611,259);
        for(int i=0;i<rows && i+offset<list.size();i++){
            var p=list.get(offset+i);
            int id=p.id(),y=cart?255+64*i:top+43+i*58;
            int h=cart?55:49;
            int discount=market.rate(id);
            boolean flash=discount!=0;
            art.box(306,y,818,h,flash?LUXE:TILE);
            productArt(p,338,y+h/2,h-4);
            art.text(p.name(),484,y+15,18,WHITE,226);
            art.text((flash?"−"+discount+" % • ":"")+MarketFilters.RANKS[p.rank()],484,y+35,15,flash?GOLD:LILAC,226);
            art.icon(p.coins()?4:1,624,y+h/2,27);
            art.text(""+p.price(),674,y+h/2,18,GOLD,62);
            area(306,y,399,h,hint(p),()->add(id));
            button(718,y+6,44,h-12,PANEL,"−","Retirer une unité",()->send("subCart",id));
            art.text("× "+counts[id],799,y+h/2,18,WHITE,56);
            button(837,y+6,45,h-12,PURPLE,"+",hint(p),()->add(id));
            if(cart)art.text((counts[id]*p.price())+p.unit(),1004,y+h/2,18,WHITE,208);
            else{
                boolean star=favorite(state,id);
                button(905,y+6,71,h-12,star?AMBER:PANEL,star?"★":"☆","Favori",()->send("favorite",id));
                button(989,y+6,121,h-12,id==left||id==right?PURPLE:PANEL,"⇄ Comparer","Comparer deux offres",()->{
                    if(id==left)left=-1;
                    else if(id==right)right=-1;
                    else if(left<0)left=id;
                    else right=id;
                    if(left>=0 && right>=0)go(COMPARE);
                });
            }
        }
        if(list.isEmpty())art.text(cart?"Ton panier est vide":"Aucune offre trouvée",709,422,24,LILAC,684);
        var bill=market.bill(state,now);
        if(bill==null){art.text("Panier invalide • Vider le panier",817,623,19,GOLD,500);return;}
        int coins=value("coins")-bill.coins(),gems=value("gems")-bill.gems();
        boolean ok=coins>=0 && gems>=0 && bill.size()>0;
        art.text("Total • "+bill.coins()+" pièces • "+bill.gems()+" cristaux",739,605,17,GOLD,317);
        art.text("Après • "+coins+" pièces • "+gems+" cristaux",739,632,17,coins<0||gems<0?0xff7070:GREEN,321);
        if(cart)art.text("Fidélité • +"+bill.eligible()/10+" points",733,654,15,LILAC,322);
        button(912,600,210,54,cart&&ok?READY:PURPLE,
                !cart?"Panier ("+count()+")":approved.equals(quote())?"Confirmer":"Acheter","",()->{
            if(!cart)go(CART);
            else if(!ok)note(bill.size()==0?"Panier vide":"Solde insuffisant");
            else if(!approved.equals(quote()))approved=quote();
            else {approved="";send("checkout",0);}
        });
    }
    private void showcase(){
        var sheet=CrateArt.sheet("market_layers");
        int section=page==PREMIUM_PAGE?0:page==ALL?1:2;
        int[] cuts={2,226,427,626};
        int bottom=section==0?271:section==1?232:296;
        art.box(272,112,984,583,LUXE);
        art.g.setColor(new Color(0x10071b));
        art.g.fillRect(278,118,972,571);
        art.g.drawImage(sheet,280,122,1248,bottom,2,cuts[section],1252,cuts[section+1]-2,null);
        art.g.setColor(new Color(GOLD));
        art.g.fillRect(278,bottom,972,3);
        // Keep the central crest above the new panels.
        var oldClip=art.g.getClip();
        art.g.clip(new java.awt.Polygon(new int[]{489,793,740,641,546},new int[]{102,102,122,136,122},5));
        art.g.drawImage(CrateArt.sheet("market"),0,0,1280,720,null);
        art.g.setClip(oldClip);
        button(1111,17,144,33,TILE,"Panier ("+count()+")","Voir ma commande",()->go(CART));
        switch(page){
            case PREMIUM_PAGE -> premium();
            case FLASH -> flash();
            default -> grid();
        }
    }

    private void sprite(int tile,int x,int y,int w,int h){
        var sheet=CrateArt.sheet("market_layers");
        int sx=tile%4*313,sy=tile<4?645:939;
        art.g.drawImage(sheet,x-w/2,y-h/2,x+(w+1)/2,y+(h+1)/2,sx+3,sy,sx+310,sy+242,null);
    }
    private static final class OriginalArt {
        static final java.awt.image.BufferedImage[] ITEMS=java.util.Arrays.stream(Catalog.ITEMS)
                .map(key->PassArt.load("../item/"+key)).toArray(java.awt.image.BufferedImage[]::new);
    }
    void productArt(Product p,int x,int y,int size){
        int id=p.id();
        if(id>=900 && id<=912){
            var original=OriginalArt.ITEMS[id-900];
            art.g.drawImage(original,x-size/2,y-size/2,size,size,null);
        }
        else if(id>=930 && id<=937)sprite(id-930,x,y,size,size);
        else if(id==942 || id==943 || id==944 || id==959)
            sprite(id==942?5:id==944?0:6,x,y,size,size);
        else art.icon(p.icon(),x,y,size);
    }
    private void cartIcon(int x,int y){
        art.box(x-17,y-14,34,28,LUXE);
        var g=art.g;
        g.setColor(new Color(GOLD));
        g.fillPolygon(new int[]{x-10,x+11,x+8,x-7},new int[]{y-6,y-6,y+3,y+3},4);
        g.fillRect(x-13,y-9,6,3);
        g.fillOval(x-7,y+5,5,5);
        g.fillOval(x+5,y+5,5,5);
    }
    private void purchaseZone(Product p,int x,int y,int w,int h,String extra){
        String text=hint(p);
        if(!extra.isEmpty())text=p.name()+" • "+p.price()+p.unit()+"\n"+extra+"\n"+p.detail()+"\n"+stockLabel(p.id())+" • Ajouter au panier";
        area(x,y,w,h,text,()->add(p.id()));
    }
    private void premium(){
        art.text("Boutique Premium",718,174,44,GOLD,398);
        int daily=PremiumGoods.daily(now);
        art.text("Équipement du jour  •  "+market.get(daily).name()+"  ›",718,222,20,WHITE,410);
        area(509,201,420,42,"Examiner l’équipement • Rotation à minuit UTC",()->panels.inspect(daily));
        String[] names={"Exclusivités","Packs Premium","Cosmétiques","Articles Rares"};
        int[] icons={19,93,8,1};
        int[][] groups={
                {930,931,932,933,934,935,936,937},
                {0,2,130,131,16,18,936,935},
                {930,931,932,937,15,4,5,944},
                {933,934,935,17,1,3,6,8}
        };
        for(int i=0;i<4;i++){
            int k=i,x=290+239*i;
            art.box(x,285,229,42,premiumTab==i?PURPLE:LUXE);
            art.icon(icons[i],x+30,306,36);
            art.text(names[i],x+131,306,20,WHITE,174);
            area(x,282,230,47,names[i],()->premiumTab=k);
        }
        for(int i=0;i<8;i++){
            int x=290+i%4*239,y=341+i/4*170;
            var p=market.get(groups[premiumTab][i]);
            art.box(x,y,229,159,LUXE);
            art.g.setColor(new Color(0x10071b));
            art.g.fillRect(x+6,y+7,217,144);
            if(p.id()>=930 && p.id()<=937)sprite(p.id()-930,x+115,y+53,155,94);
            else productArt(p,x+115,y+53,92);
            if(p.id()==936)art.text("×10",x+194,y+83,18,WHITE,50);
            art.text(p.id()==936?"Crate Premium":p.name(),x+115,y+107,18,WHITE,213);
            art.box(x+8,y+123,213,31,TILE);
            art.icon(1,x+77,y+138,28);
            art.text(""+p.price(),x+133,y+138,21,WHITE,100);
            String owned=panels.ownership(p.id());
            if(owned.isEmpty() && p.id()>=930 && p.id()<=937)owned="Non acquis";
            if(!owned.isEmpty()){
                art.box(x+8,y+7,93,22,PANEL);
                art.text(owned,x+54,y+18,13,owned.equals("Non acquis")?LILAC:GREEN,85);
            }
            art.text("ⓘ",x+209,y+20,21,GOLD,25);
            area(x,y,229,122,"Détails • "+p.name()+"\n"+p.detail(),()->panels.inspect(p.id()));
            purchaseZone(p,x,y+122,229,37,"");
        }
    }
    private void flash(){
        art.text("Offres Flash",628,178,54,GOLD,403);
        art.text("Des réductions exceptionnelles",633,222,22,WHITE,397);
        art.text("pendant une durée limitée !",633,248,22,WHITE,397);
        long seconds=Math.max(0,3600-now%3600-(System.currentTimeMillis()-synced)/1000);
        art.box(514,270,500,48,LUXE);
        art.text("Rotation dans   %02d min %02d s".formatted(seconds/60,seconds%60),765,294,23,WHITE,477);
        button(285,278,215,35,sortFlash?PURPLE:TILE,"Tri par remise ↓","",()->sortFlash=!sortFlash);
        button(1026,278,211,35,state.getBoolean("remind")?READY:TILE,
                "Rappel 5 min • "+(state.getBoolean("remind")?"Oui":"Non"),"Prévenir avant expiration",()->send("remind",0));
        var offers=new ArrayList<>(market.list(state,FLASH,"",-1,false,0));
        if(sortFlash)offers.sort(java.util.Comparator.<Product>comparingInt(p->market.rate(p.id())).reversed());
        for(int i=0;i<5;i++){
            int x=287+192*i,y=335;
            var p=offers.get(i);
            art.box(x,y,184,268,LUXE);
            art.g.setColor(new Color(0x10071b));
            art.g.fillRect(x+6,y+8,172,251);
            productArt(p,x+94,412,120);
            if(p.id()==941 || p.id()==943)art.text(p.id()==941?"×64":"×5",x+147,450,17,WHITE,51);
            var old=art.g.getTransform();
            art.g.rotate(-.22,x+42,358);
            art.g.setColor(new Color(0xc51729));
            art.g.fillRoundRect(x-3,340,86,36,9,9);
            art.text("−"+market.rate(p.id())+"%",x+40,358,25,WHITE,77);
            art.g.setTransform(old);
            art.text(p.name().split(" ×")[0],x+92,483,18,WHITE,168);
            art.text(MarketFilters.RANKS[p.rank()],x+47,509,14,COLORS[p.rank()],79);
            art.text(timer(p.id()),x+131,509,15,GOLD,89);
            art.icon(p.coins()?4:1,x+27,542,21);
            art.text(""+market.original(p),x+76,542,17,LILAC,70);
            art.g.setColor(new Color(0xff6262));
            art.g.fillRect(x+41,542,70,2);
            art.box(x+11,557,121,35,TILE);
            art.icon(p.coins()?4:1,x+29,574,25);
            art.text(""+p.price(),x+85,574,22,GOLD,78);
            cartIcon(x+154,574);
            purchaseZone(p,x,y,184,269,"");
        }
        button(291,627,199,44,TILE,"Promotions en cours","",()->{go(ALL);filters.promo=true;filters.sort=5;});
        button(501,627,189,44,LUXE,"Calendrier","Les 7 prochains jours",()->panels.openAgenda(false));
        button(702,627,319,44,PURPLE,"Objets du mod ("+FlashSales.ITEMS.size()+")","Liste complète et prochaines offres",()->{
            go(ALL);filters.physical=true;filters.stock=false;filters.sort=4;
        });
        button(1034,627,201,44,TILE,"Historique","Remises des 7 derniers jours",()->panels.openAgenda(true));
    }
    private void grid(){
        boolean mod=filters.physical;
        art.text(mod?"Objets du mod":"Catalogue des Articles",736,165,36,GOLD,448);
        art.text(mod?"Survole un objet pour voir sa prochaine promotion":"Parcourez tous les articles disponibles sur Starling !",
                739,201,17,WHITE,446);
        button(293,244,382,35,typing?PURPLE:PANEL,query.isEmpty()?"Rechercher un article…":query+(typing?" ▏":""),"Recherche sans accents",()->typing=true);
        if(!query.isBlank())button(680,244,30,35,TILE,"×","Effacer",()->{query="";offset=0;});
        button(717,244,192,35,TILE,"Trier • "+MarketFilters.SORTS[filters.sort],"Changer le tri",()->{
            filters.sort=(filters.sort+1)%6;if(!mod && filters.sort==4)filters.sort=5;offset=0;
        });
        String selection=filters.mask==0?"Toutes":Integer.bitCount(filters.mask)>1?"Multiple":MarketFilters.RANKS[Integer.numberOfTrailingZeros(filters.mask)];
        button(919,244,212,35,TILE,"Rareté • "+selection,"Changer la rareté",()->{
            filters.mask=filters.mask==0?1:Integer.bitCount(filters.mask)>1 || filters.mask==128?0:filters.mask<<1;offset=0;
        });
        button(1143,244,41,35,filters.rows?TILE:PURPLE,"▦","Grille",()->{filters.rows=false;offset=0;});
        button(1192,244,41,35,filters.rows?PURPLE:TILE,"☰","Liste",()->{filters.rows=true;offset=0;});
        filterPanel();
        var list=filters.select(market,state,query,favorites,now);
        int size=filters.rows?5:10;
        int pages=Math.max(1,(list.size()+size-1)/size);
        offset=Math.min(pages-1,offset);
        int first=offset*size;
        for(int i=0;i<size && first+i<list.size();i++){
            var p=list.get(first+i);
            if(filters.rows)row(p,295+i*63);
            else card(p,471+i%5*154,295+i/5*161);
        }
        if(list.isEmpty())art.text("Aucun résultat",850,443,25,LILAC,550);
        button(474,626,164,37,mod?PURPLE:TILE,mod?"Tout le catalogue":"Objets du mod","",()->{
            go(ALL);filters.physical=!mod;filters.stock=mod;filters.sort=mod?0:4;
        });
        button(653,626,41,37,TILE,"‹","Précédent",()->offset=Math.max(0,offset-1));
        int begin=Math.max(0,Math.min(pages-5,offset-2));
        for(int i=0;i<5 && begin+i<pages;i++){
            int k=begin+i;
            button(708+i*52,626,42,37,k==offset?PURPLE:TILE,""+(k+1),"Page "+(k+1),()->offset=k);
        }
        button(973,626,41,37,TILE,"›","Suivant",()->offset=Math.min(pages-1,offset+1));
        button(1030,626,199,37,TILE,"Panier ("+count()+")","",()->go(CART));
        art.text(list.size()+(list.size()==1?" article • Page ":" articles • Page ")+(offset+1)+" / "+pages,845,678,15,LILAC,465);
    }
    private void filterPanel(){
        art.box(288,290,169,386,LUXE);
        art.g.setColor(new Color(0x160b20));
        art.g.fillRect(294,297,157,371);
        art.text("Filtres",372,309,20,GOLD,148);
        for(int i=0;i<8;i++){
            int k=i;
            check(337+20*i,MarketFilters.RANKS[i],COLORS[i],(filters.mask & 1<<i)!=0,()->filters.mask^=1<<k);
        }
        art.text("Prix",373,501,17,GOLD,120);
        int x1=308+filters.min*128/MarketFilters.LIMIT,x2=308+filters.max*128/MarketFilters.LIMIT;
        art.g.setColor(new Color(0x493455));art.g.fillRect(308,516,128,6);
        art.g.setColor(new Color(0xf079fc));art.g.fillRect(x1,516,x2-x1,6);
        art.g.setColor(new Color(GOLD));art.g.fillOval(x1-7,512,14,14);art.g.fillOval(x2-7,512,14,14);
        art.text(filters.min+"  –  "+(filters.max==MarketFilters.LIMIT?"∞":filters.max),373,538,16,WHITE,146);
        check(561,"En stock",GOLD,filters.stock,()->filters.stock=!filters.stock);
        check(584,"Promotions",GOLD,filters.promo,()->filters.promo=!filters.promo);
        check(607,"Favoris",GOLD,favorites,()->favorites=!favorites);
        button(301,630,142,34,TILE,"Réinitialiser","Réinitialiser les filtres",()->{
            boolean mod=filters.physical;
            go(ALL);filters.physical=mod;filters.stock=!mod;filters.sort=mod?4:0;
        });
    }
    private void check(int y,String title,int color,boolean value,Runnable toggle){
        art.g.setColor(new Color(color));art.g.drawRoundRect(305,y-7,14,14,4,4);
        if(value)art.text("✓",312,y,18,GOLD,16);
        art.text(title,385,y,16,WHITE,118);
        area(300,y-9,146,19,"",()->{toggle.run();offset=0;});
    }
    private void price(double x){
        int value=(int)Math.round(Math.max(0,Math.min(1,(artX(x)-308)/128))*100)*500;
        if(priceDrag==0)priceDrag=value<(filters.min+filters.max)/2 || value==0?1:2;
        if(filters.min==filters.max)priceDrag=value<filters.min?1:2;
        if(priceDrag==1)filters.min=Math.min(value,filters.max);
        else filters.max=Math.max(value,filters.min);
        offset=0;dirty=true;
    }
    @Override public boolean mouseClicked(double x,double y,int button){
        if(page==ALL && button==0 && artX(x)>=299 && artX(x)<=446 && Math.abs(artY(y)-519)<=10){
            price(x);return true;
        }
        return super.mouseClicked(x,y,button);
    }
    @Override public boolean mouseDragged(double x,double y,int button,double dx,double dy){
        if(button==0 && page==DETAIL && panels.overModel(artX(x),artY(y))){
            panels.turn(dx/scale());dirty=true;return true;
        }
        if(button==0 && priceDrag!=0){price(x);return true;}
        return super.mouseDragged(x,y,button,dx,dy);
    }
    @Override public boolean mouseReleased(double x,double y,int button){
        priceDrag=0;
        return super.mouseReleased(x,y,button);
    }
    private String timer(int id){
        if(market.stock(id)==0)return "Épuisé";
        if(market.rate(id)==0)return "Hors promo";
        long end=until(market.office,id,now);
        if(end==Long.MAX_VALUE)return "Fixe";
        long left=Math.max(0,end-now-(System.currentTimeMillis()-synced)/1000);
        return "%02d:%02d:%02d".formatted(left/3600,left/60%60,left%60);
    }
    private String schedule(Product p){
        int rate=market.rate(p.id());
        if(rate>0)return "−"+rate+" % • "+timer(p.id());
        if(!filters.physical)return "";
        long remaining=FlashSales.hoursUntil(p.id(),now)*3600L-now%3600;
        long minutes=(remaining+59)/60;
        return "Prochaine offre dans "+minutes/60+" h "+minutes%60+" min";
    }
    private void card(Product p,int x,int y){
        int id=p.id(),rate=market.rate(id);
        boolean available=available(p,state,rules());
        art.box(x,y,141,148,LUXE);
        art.g.setColor(new Color(0x10071b));art.g.fillRect(x+6,y+7,129,134);
        productArt(p,x+71,y+49,85);
        art.text(p.name(),x+71,y+99,16,WHITE,131);
        art.box(x+7,y+112,127,30,TILE);
        art.icon(p.coins()?4:1,x+20,y+127,20);
        art.text(available?""+p.price():"Indispo.",x+63,y+127,17,WHITE,60);
        cartIcon(x+115,y+127);
        if(rate>0){
            art.g.setColor(new Color(0xad1630));art.g.fillRoundRect(x+80,y+6,56,22,6,6);
            art.text("−"+rate+"%",x+108,y+17,15,WHITE,50);
        }
        art.text(favorite(state,id)?"★":"☆",x+17,y+17,23,GOLD,26);
        area(x,y,33,33,"Favori",()->send("favorite",id));
        purchaseZone(p,x,y,141,148,schedule(p));
    }
    private void row(Product p,int y){
        int id=p.id();
        art.box(470,y,759,55,TILE);
        productArt(p,504,y+27,50);
        art.text(p.name(),643,y+16,17,WHITE,215);
        String extra=schedule(p);
        art.text(extra.isEmpty()?MarketFilters.RANKS[p.rank()]:extra,642,y+38,15,COLORS[p.rank()],218);
        art.icon(p.coins()?4:1,770,y+27,25);
        art.text(""+p.price(),829,y+27,18,GOLD,75);
        purchaseZone(p,470,y,401,55,extra);
        button(876,y+8,46,39,PURPLE,"+",hint(p),()->add(id));
        button(936,y+8,50,39,TILE,favorite(state,id)?"★":"☆","Favori",()->send("favorite",id));
        button(1000,y+8,211,39,id==left || id==right?PURPLE:PANEL,"Comparer","Sélectionner deux articles",()->{
            if(id==left)left=-1;
            else if(id==right)right=-1;
            else if(left<0)left=id;
            else right=id;
            if(left>=0 && right>=0)go(COMPARE);
        });
    }

    private void history(){
        var lines=state.getString("purchases").lines().toList();
        art.text("Mes 30 derniers achats",715,227,25,GOLD,701);
        browse(lines.size(),5,525,608,385);
        if(lines.isEmpty())art.text("Aucun achat",719,417,25,LILAC,606);
        for(int i=0;i<5 && offset+i<lines.size();i++){
            String[] parts=lines.get(offset+i).split("\t",2);
            int y=265+i*66;
            art.box(306,y,816,56,TILE);
            art.text(parts[0],714,y+16,16,LILAC,789);
            if(parts.length==2){
                String label=parts[1];
                art.text(label.length()>72?label.substring(0,70)+"…":label,714,y+39,19,WHITE,772);
            }
            area(306,y,816,56,String.join("\n",parts),()->{});
        }
    }
    private void comparison(){
        for(int i=0;i<2;i++){
            int id=i==0?left:right,x=306+416*i;
            var p=market.get(id);
            if(p==null){left=right=-1;go(ALL);return;}
            art.box(x,221,397,428,LUXE);
            productArt(p,x+198,296,105);
            art.text(p.name(),x+198,383,23,GOLD,362);
            art.text(MarketFilters.RANKS[p.rank()]+" • "+p.price()+p.unit(),x+198,421,19,LILAC,360);
            int y=462;
            for(var line:p.detail().split("\n")){
                art.text(line,x+198,y,18,WHITE,365);
                y+=30;
            }
            button(x+18,570,192,50,READY,"Ajouter",hint(p),()->add(id));
            button(x+224,570,151,50,TILE,"Changer","",()->{if(id==left)left=-1;else right=-1;go(ALL);});
        }
    }
    private void order(String action,int id){
        if(confirm==id){confirm=-1;send(action,id);}else confirm=id;
    }
    private void club(){
        int rate=Club.membership(state,now);
        art.text("Club Starling",715,215,25,GOLD,693);
        for(int i=0;i<2;i++){
            int id=i,x=306+415*i;
            art.box(x,246,399,136,i==0?TILE:LUXE);
            art.text(Club.DAYS[i]+" jours • −"+Club.BONUS[i]+" %",x+200,274,22,GOLD,349);
            int after=value("gems")-Club.COST[i];
            String remaining="Actif • "+((state.getLong("memberUntil")-now+3599)/3600)+" h restantes";
            button(x+29,300,340,38,rate==0?PURPLE:PANEL,
                    rate==0?(confirm==id?"Confirmer • ":"")+Club.COST[i]+" cristaux":rate==Club.BONUS[i]?remaining:"Abonnement déjà actif",
                    "Sans renouvellement automatique",()->{if(rate==0)order("subscribe",id);});
            art.text(rate>0?"Sans renouvellement automatique":"Solde après achat • "+after,x+199,361,17,LILAC,357);
        }
        button(306,403,352,47,typing?PURPLE:PANEL,(query.isEmpty()?"Saisir un coupon":query)+(typing?" ▏":""),"Saisir un code",()->typing=true);
        button(668,403,197,47,TILE,"Appliquer","Un seul coupon par panier",()->{
            if(query.isBlank()){note("Saisis un code");return;}
            send("coupon",0,query);typing=false;
        });
        button(875,403,244,47,TILE,"Retirer • "+value("coupon")+" %","",()->{query="";send("coupon",0,"");});
        art.text(value("points")+" points • 1 point pour 10 cristaux éligibles",715,489,21,WHITE,795);
        button(306,524,399,50,value("points")>=100?READY:TILE,"100 points → −20 %","Débit à la validation",()->send("coupon",0,"FIDELITE"));
        button(720,524,399,50,state.getBoolean("alerts")?READY:TILE,"Alertes flash • "+(state.getBoolean("alerts")?"Oui":"Non"),"Favoris ou toutes les offres sans favoris",()->send("alerts",0));
        art.text("Remise • "+Club.discount(state,now)+" % sur les articles en cristaux hors Pass et progression",715,617,20,GOLD,798);
    }
    private void exchange(){
        boolean pieces=page==COINS;
        art.text(pieces?"Obtenir des pièces":"Obtenir des cristaux",715,229,27,GOLD,687);
        for(int i=0;i<6;i++){
            int id=pieces?6+i:i,x=307+i%3*276,y=275+i/3*185;
            art.box(x,y,265,165,LUXE);
            art.icon(pieces?4:1,x+132,y+38,58);
            art.text(Shop.QUANTITY[id]+(pieces?" pièces":" cristaux"),x+132,y+89,22,WHITE,234);
            button(x+15,y+112,235,40,confirm==id?READY:PURPLE,(confirm==id?"Confirmer • ":"")+Shop.COST[id]+(pieces?" cristaux":" pièces"),
                    "Solde après échange • "+(value(pieces?"gems":"coins")-Shop.COST[id]),()->order("exchange",id));
        }
    }
}
