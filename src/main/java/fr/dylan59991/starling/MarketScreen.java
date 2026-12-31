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
import static fr.dylan59991.starling.PassArt.*;
import static fr.dylan59991.starling.PassArt.Style.*;

final class MarketScreen extends StarlingScreen {
    private record Area(Rectangle bounds,String hint,Runnable click){}
    private final List<Area> areas=new ArrayList<>();
    private final HoverCard hover=new HoverCard();
    private CompoundTag state;
    private Market market;
    private long now,synced;
    private DynamicTexture texture;
    private ResourceLocation location;
    private PassArt art;
    private int page,offset,ticks,banner,sort,rarity=-1,left=-1,right=-1,confirm=-1;
    private String query="",approved="";
    private boolean typing,favorites;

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
        if(previous==null || next/3600!=now/3600 || !rules().equals(previous.getCompound("studio")))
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
    private void send(String action,int id,String text){
        MarketNetwork.NET.sendToServer(new MarketNetwork.Action(action,id,quote(),text));
    }
    private void go(int next){
        page=next;offset=0;confirm=-1;
        query=approved="";
        typing=page==ALL;
        favorites=false;rarity=-1;sort=0;
        dirty=true;
    }
    private void area(int x,int y,int w,int h,String hint,Runnable click){
        areas.add(new Area(new Rectangle(x,y,w,h),hint,click));
    }
    private void button(int x,int y,int w,int h,Style style,String label,String hint,Runnable action){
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
        if(page==0)banner=Math.floorMod(banner+by,4);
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
        if(key==256 && page!=0){go(0);return true;}
        return super.keyPressed(key,scan,mods);
    }
    @Override public boolean isPauseScreen(){return false;}
    @Override public void tick(){
        if(++ticks%20==0 && page==0)dirty=true;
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
        gg.pose().popPose();
        var a=at(mx,my);
        hover.render(gg,mx,my,width,height,scale(),a==null?"":a.hint);
    }
    @Override protected void compose(){
        beginMenu();areas.clear();dirty=false;
        art=new PassArt();
        art.g.drawImage(CrateArt.sheet("market"),0,0,1280,720,null);
        header();
        if(page==0)home();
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
        sidebar.layout(36,121,235,525,TABS.length,14,page);
        int[] icons={96,32,45,55,61,50,70,10,78,8,93,27,20,30,11,98,76,22,92,12,11};
        for(int i=sidebar.first();i<sidebar.end();i++){
            int k=i,y=121+(i-sidebar.first())*37+(i-sidebar.first())/2;
            if(page!=0 || sidebar.first()>0){
                art.g.setColor(new Color(0x110b1c));
                art.g.fillRect(36,y-1,215,39);
                art.tab(41,y+1,204,32,icons[i],TABS[i],i==page);
            }
            area(37,y,211,36,TABS[i],()->go(k));
        }
        paintRail(art,sidebar);
    }
    private int count(){return java.util.Arrays.stream(basket(state)).sum();}
    private void toolbar(){
        int[] ids={ALL,14,CART,HISTORY,CLUB};
        int[] positions={306,468,616,788,965,1134};
        for(int i=0;i<ids.length;i++){
            int id=ids[i];
            button(positions[i],147,positions[i+1]-positions[i]-9,40,page==id?PURPLE:TILE,
                    TABS[id]+(id==CART?" ("+count()+")":""),"",()->go(id));
        }
    }
    private String hint(Product p){return p.name()+" • "+p.price()+p.unit()+"\n"+p.detail()+"\nAjouter au panier"+(p.unique()?"":" • Maj + clic pour 10");}
    private void add(int id){send(hasShiftDown()?"addTen":"addCart",id);}
    private void home(){
        int[] slides={0,14,Shop.flash(now),7};
        if(banner>0){
            art.g.setColor(new Color(0x100b1f));
            art.g.fillRect(798,116,338,24);
            art.box(300,134,834,151,LUXE);
            String title=switch(banner){case 1->"Battle Pass";case 2->"Vente flash • −25 %";default->"Familiers et œufs";};
            String sub=switch(banner){case 1->Catalog.TRACKS.length+" parcours de saison";case 2->Shop.OFFERS[slides[2]].name()+" • "+Shop.price(slides[2],now)+" cristaux";default->"Découvrir le bestiaire et les accessoires";};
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
        area(353,140,720,132,banner==0?hint(market.get(0)):"Découvrir",()->{
            if(banner==0)add(0);
            else if(banner==2){go(ALL);query=Shop.OFFERS[Shop.flash(now)].name();typing=false;}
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
            art.text("−"+sale(i,now)+"%",x+117,444,16,WHITE,48);
            if(i==0 || i==3)art.text(i==0?"×64":"×8",x+123,414,19,WHITE,42);
            area(x,347,151,117,hint(p),()->add(id));
        }
        for(int i=0;i<4;i++){
            int id=15+i,x=305+i*209;
            art.icon(1,x+66,665,29);
            art.text(""+SPECIAL[i],x+118,665,22,WHITE,78);
            if(i==3)art.text("×10",x+166,612,22,WHITE,48);
            area(x,528,198,157,hint(market.get(id)),()->add(id));
        }
        art.text("Flash −25 % • "+Shop.OFFERS[Shop.flash(now)].name(),915,498,18,GOLD,396);
        area(706,479,427,37,"Voir la vente flash",()->{go(ALL);query=Shop.OFFERS[Shop.flash(now)].name();typing=false;});
    }
    private void browse(int length,int size,int x,int y,int width){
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
            button(562,top,263,32,rarity<0?TILE:PURPLE,rarity<0?"Toutes les raretés":Loot.TYPES[rarity],"Changer la rareté",()->{rarity=rarity==7?-1:rarity+1;offset=0;});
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
            boolean daily=id>=10 && id<15;
            boolean flash=id==Shop.flash(now) || daily;
            art.box(306,y,818,h,flash?LUXE:TILE);
            art.icon(p.icon(),338,y+h/2,h-4);
            art.text(p.name(),484,y+15,18,WHITE,226);
            art.text((flash?"−"+(daily?sale(id-10,now):25)+" % • ":"")+Loot.TYPES[p.rank()],484,y+35,15,flash?GOLD:LILAC,226);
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
            art.icon(p.icon(),x+198,296,105);
            art.text(p.name(),x+198,383,23,GOLD,362);
            art.text(Loot.TYPES[p.rank()]+" • "+p.price()+p.unit(),x+198,421,19,LILAC,360);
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
