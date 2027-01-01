package fr.dylan59991.starling;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

import java.awt.Color;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static fr.dylan59991.starling.Market.*;
import static fr.dylan59991.starling.MarketOffice.*;
import static fr.dylan59991.starling.PassArt.*;
import static fr.dylan59991.starling.PassArt.Style.*;

/** Market pages sharing the parent screen's texture and click coordinates. */
final class MarketPanels {
    private static final DateTimeFormatter DATE=DateTimeFormatter.ofPattern("dd/MM  HH:mm").withZone(ZoneOffset.UTC);
    private static final DateTimeFormatter DAY_NAME=DateTimeFormatter.ofPattern("EEE dd/MM",Locale.FRENCH).withZone(ZoneOffset.UTC);
    private static final int[] DURATIONS={15,30,60,180,360,1440,10080,0};
    private final MarketScreen ui;
    private PassArt a;
    private Market market;
    private CompoundTag office;
    private long now;
    private int tab,selected=930,rate=20,stock=10,duration=2,hours=1,slotsPage;
    private long scheduled,viewTime;
    private boolean history;
    private int detail,part;
    private float rotation;
    private boolean spinning=true;
    private ItemStack preview=ItemStack.EMPTY;

    MarketPanels(MarketScreen ui){this.ui=ui;}
    private String date(long seconds){return DATE.format(Instant.ofEpochSecond(seconds))+" UTC";}
    private void text(String label,int x,int y,int size,int color,int w){a.text(label,x,y,size,color,w);}
    private void btn(int x,int y,int w,int h,Style style,String label,Runnable task){
        ui.button(x,y,w,h,style,label,"",task);
    }
    private void title(String name,String subtitle){
        a.box(272,112,984,583,LUXE);
        a.g.setColor(new Color(0x10071b));a.g.fillRect(278,118,972,571);
        a.g.drawImage(CrateArt.sheet("market_layers"),279,120,1249,214,3,226,1250,424,null);
        text(name,746,153,33,GOLD,450);
        text(subtitle,746,188,17,WHITE,444);
    }
    void draw(PassArt art,Market catalog,long time){
        a=art;market=catalog;office=market.office;now=time;
        if(ui.page==ADMIN)admin();
        if(ui.page==DETAIL)details();
        if(ui.page==AGENDA)agenda();
        a=null;
    }
    private void choose(int id){
        selected=id;
        rate=market.rate(id);
        stock=Math.max(0,market.stock(id));
    }
    private void admin(){
        title("Administration","Starling Market  •  "+date(now));
        String[] names={"Prix et stocks","Popularité","Vitrines","Export CSV"};
        for(int i=0;i<names.length;i++){
            int index=i;
            btn(292+238*i,225,230,41,tab==i?PURPLE:TILE,names[i],()->{
                tab=index;ui.offset=0;ui.typing=false;ui.query="";
            });
        }
        if(market.get(selected)==null)choose(930);
        switch(tab){
            case 0 -> editor();
            case 1 -> ranking();
            case 2 -> planner();
            case 3 -> export();
        }
    }
    private void editor(){
        btn(294,282,353,38,ui.typing?PURPLE:TILE,ui.query.isEmpty()?"Chercher une offre…":ui.query,()->ui.typing=true);
        btn(655,282,40,38,TILE,"×",()->{ui.query="";ui.offset=0;});
        var list=market.list(ui.state,ALL,ui.query,-1,false,0);
        ui.browse(list.size(),5,311,623,364);
        for(int i=0;i<5 && ui.offset+i<list.size();i++){
            var p=list.get(ui.offset+i);
            int y=333+56*i;
            a.box(294,y,401,49,p.id()==selected?PURPLE:PANEL);
            ui.productArt(p,324,y+25,42);
            text(p.name(),510,y+15,17,WHITE,308);
            text("#"+p.id()+"  •  "+p.price()+p.unit()+"  •  "+ui.stockLabel(p.id()),515,y+35,15,LILAC,319);
            ui.area(294,y,401,49,p.detail(),()->{choose(p.id());ui.typing=false;});
        }
        var p=market.get(selected);
        a.box(713,282,516,386,PANEL);
        ui.productArt(p,762,330,68);
        text(p.name(),1003,308,22,GOLD,363);
        text("Prix actuel • "+p.price()+p.unit()+"    "+ui.stockLabel(selected),1003,339,17,WHITE,388);
        text("Remise  •  "+market.rate(selected)+" % en cours",969,384,18,LILAC,442);
        btn(732,407,45,38,TILE,"−",()->rate=Math.max(0,rate-step()));
        text(rate+" %",829,426,21,GOLD,84);
        btn(880,407,45,38,TILE,"+",()->rate=Math.min(95,rate+step()));
        int minutes=DURATIONS[duration];
        btn(941,407,118,38,TILE,minutes==0?"Fixe":minutes<60?minutes+" min":minutes/60+" h",()->duration=(duration+1)%DURATIONS.length);
        btn(1071,407,143,38,READY,"Appliquer",()->ui.send("rate",selected,rate+","+DURATIONS[duration]));
        btn(735,459,479,35,TILE,"Rétablir le tarif automatique",()->ui.send("rate",selected,"-1,0"));
        text("Stock partagé  •  Maj pour modifier par 10",968,526,17,LILAC,454);
        btn(732,548,45,38,TILE,"−",()->stock=Math.max(0,stock-step()));
        text(""+stock,834,567,21,GOLD,100);
        btn(890,548,45,38,TILE,"+",()->stock=Math.min(1000000,stock+step()));
        btn(946,548,122,38,READY,"Enregistrer",()->ui.send("stock",selected,""+stock));
        btn(1079,548,135,38,TILE,"Illimité",()->ui.send("stock",selected,"-1"));
        btn(735,609,479,41,LUXE,"Programmer cet article en vitrine",()->{tab=2;ui.typing=false;});
    }
    private int step(){return net.minecraft.client.gui.screens.Screen.hasShiftDown()?10:1;}
    private void ranking(){
        var sales=ui.state.getCompound("sales");
        var list=popular(market,sales);
        long total=list.stream().mapToLong(p->sales.getLong(""+p.id())).sum();
        text(total+" unités vendues   •   "+list.size()+" offres achetées dans ce monde",758,300,21,GOLD,855);
        ui.browse(list.size(),5,558,624,390);
        if(list.isEmpty())text("Les ventes apparaîtront ici après le premier achat.",757,455,22,LILAC,810);
        for(int i=0;i<5 && i+ui.offset<list.size();i++){
            var p=list.get(i+ui.offset);
            int y=329+56*i;
            long units=sales.getLong(""+p.id());
            a.box(303,y,918,48,i+ui.offset==0?LUXE:TILE);
            text("#"+(i+ui.offset+1),347,y+24,18,GOLD,68);
            ui.productArt(p,407,y+24,42);
            text(p.name(),565,y+24,18,WHITE,265);
            a.bar(714,y+14,280,(int)(10000.0*units/sales.getLong(""+list.get(0).id())),10000,0xd18aff);
            text(units+"  •  "+String.format(Locale.FRANCE,"%.1f %%",100.0*units/total),1104,y+24,19,GOLD,190);
            ui.area(303,y,918,48,"Modifier cette offre",()->{choose(p.id());tab=0;ui.offset=0;});
        }
    }
    private void planner(){
        var p=market.get(selected);
        a.box(294,284,455,368,PANEL);
        ui.productArt(p,359,346,85);
        text(p.name(),564,320,20,GOLD,286);
        btn(415,341,300,36,TILE,"Sélectionner dans Prix et stocks",()->{tab=0;ui.offset=0;});
        long hour=now/HOUR;
        if(scheduled<=now)scheduled=0;
        text("Début de la vitrine",520,403,17,LILAC,376);
        btn(318,420,48,39,TILE,"−",()->scheduled=scheduled==0?0:scheduled-step()*HOUR);
        text(scheduled==0?"Maintenant":date(scheduled),520,440,20,WHITE,301);
        btn(674,420,48,39,TILE,"+",()->scheduled=Math.min((hour+168)*HOUR,(scheduled==0?hour*HOUR:scheduled)+step()*HOUR));
        btn(318,481,48,39,TILE,"−",()->hours=Math.max(1,hours-step()));
        text("Durée • "+hours+" h",520,501,20,WHITE,285);
        btn(674,481,48,39,TILE,"+",()->hours=Math.min(168,hours+step()));
        btn(318,541,404,45,READY,"Programmer sur l’accueil",()->ui.send("plan",selected,scheduled+","+hours));
        text("Maj pour avancer par 10 h • 7 jours maximum",518,618,16,LILAC,405);
        var list=slots(office,now);
        text("Programmation • "+list.size()+" créneau(x)",995,308,21,GOLD,425);
        slotsPage=Math.max(0,Math.min(slotsPage,list.size()-4));
        if(list.isEmpty())text("Aucune vitrine programmée",997,454,20,LILAC,420);
        for(int i=0;i<4 && i+slotsPage<list.size();i++){
            var s=list.get(i+slotsPage);
            var offer=market.get(s.id());
            int y=337+i*65;
            a.box(771,y,454,56,s.from()<=now?LUXE:TILE);
            text(offer==null?"#"+s.id():offer.name(),957,y+16,18,WHITE,338);
            text(date(s.from())+" → "+date(s.end()),957,y+39,15,LILAC,341);
            ui.button(1137,y+8,75,39,PANEL,"Retirer","Annuler cette vitrine",()->ui.send("cancel",s.id(),""+s.from()));
        }
        btn(887,613,91,36,TILE,"‹",()->slotsPage-=4);
        btn(1007,613,91,36,TILE,"›",()->slotsPage+=4);
    }
    private void export(){
        a.box(370,312,784,309,PANEL);
        a.icon(12,760,367,74);
        text("Journal des transactions",760,426,28,GOLD,699);
        text("Paniers validés, abonnements et échanges depuis la version 0.12.0",760,465,18,WHITE,712);
        text("Dossier du monde  /  starling-market  /  transactions-….csv",760,501,17,LILAC,699);
        btn(526,536,465,51,READY,"Exporter sur le serveur",()->ui.send("export",0,""));
    }
    String ownership(int id){
        var held=ui.state.getCompound("held");
        if(held.getBoolean("edition"+id))return "Possédé";
        return switch(id){
            case 935,942 -> {
                int count=Integer.bitCount(held.getInt("parts"+id));
                yield count==4?"Possédé":count==0?"":count+" / 4 pièces";
            }
            case 4 -> held.getBoolean("crown")?"Possédé":"";
            case 17 -> held.getBoolean("sword")?"Possédé":"";
            case 5 -> held.getBoolean("cape")?"Possédé":"";
            case 15 -> held.getBoolean("wings")?"Élytres en sac":"";
            case 16 -> held.getBoolean("pet228")?"Renard obtenu":"";
            case 130,131 -> Catalog.unlocked(ui.state,id-129)?"Pass actif":"";
            case 936,18,1,7,8 -> {
                int type=switch(id){case 936->6;case 18->5;case 1->7;case 7->3;default->12;};
                yield held.getInt("keys"+type)+" clé(s)";
            }
            case 3,6 -> held.getInt("eggs"+(id==3?9:8))+" œuf(s)";
            default -> "";
        };
    }
    void inspect(int id){
        detail=id;part=0;rotation=0;spinning=true;
        ui.page=DETAIL;ui.typing=false;
    }
    boolean overModel(double x,double y){
        return !preview.isEmpty() && x>=300 && x<760 && y>=289 && y<509;
    }
    private float angle(){
        return rotation+(spinning?System.currentTimeMillis()%12000/12000f*360:0);
    }
    void turn(double delta){rotation=angle()+(float)delta;spinning=false;}
    void model(GuiGraphics gg){
        if(preview.isEmpty())return;
        gg.pose().pushPose();
        gg.pose().translate(-640-469,-360+46,0);
        PrizePreview.render(gg,preview,0,angle());
        gg.pose().popPose();
    }
    private void details(){
        var p=market.get(detail);
        title(p.name(),"Boutique Premium  •  "+MarketFilters.RANKS[p.rank()]);
        a.box(296,238,466,412,PANEL);
        a.box(778,238,452,412,PANEL);
        boolean edition=p.kind()==Kind.GIFT && p.ref()>=930;
        boolean armor=detail==935 || detail==942;
        preview=edition?PremiumGoods.preview(detail,part):ItemStack.EMPTY;
        String owned=ownership(detail);
        text(owned.isEmpty()?"Aperçu de l’offre":owned,530,269,22,owned.isEmpty()?GOLD:GREEN,410);
        if(edition){
            ui.area(300,289,460,220,"Glisse pour tourner • Molette pour ajuster",()->turn(0));
            text(preview.getHoverName().getString(),530,517,19,WHITE,426);
            btn(323,546,78,38,TILE,"↶",()->turn(-30));
            btn(415,546,229,38,TILE,spinning?"Pause":"Rotation automatique",()->{
                float angle=System.currentTimeMillis()%12000/12000f*360;
                rotation+=spinning?angle:-angle;
                spinning=!spinning;
            });
            btn(658,546,77,38,TILE,"↷",()->turn(30));
            if(armor)btn(355,597,346,35,LUXE,"Pièce suivante  •  "+(part+1)+" / 4",()->part=(part+1)%4);
            else text("Glisse sur le modèle pour le tourner",530,612,16,LILAC,407);
        }else ui.productArt(p,529,421,188);
        text("Contenu et effets",1003,269,23,GOLD,400);
        String description=switch(detail){
            case 936 -> "10 clés virtuelles Divines\nOuvrir les coffres avec /crates";
            case 933 -> "Cristal à usage unique\nClic droit en terrain dégagé\nCheval lumineux, apprivoisé et sellé";
            case 937 -> "Cristal réutilisable\nCercle de particules violettes\nConserver le cristal dans une main";
            default -> p.detail().replace(" • ","\n");
        };
        int line=302;
        for(var item:description.split("\n")){
            text(item,1004,line,18,WHITE,405);line+=24;
        }
        int net=p.eligible()?Club.due(ui.state,p.price(),now):p.price();
        long estimate=(long)net*Shop.QUANTITY[6]/Shop.COST[6];
        text("Valeur estimée",1003,400,21,GOLD,400);
        text("Tarif normal • "+market.original(p)+" cristaux",1003,433,18,LILAC,395);
        text("Prix unitaire • "+net+" cristaux",1003,463,20,WHITE,394);
        text("≈ "+estimate+" pièces au taux de base",1003,492,17,LILAC,396);
        text(ui.stockLabel(detail)+"  •  Remise boutique "+market.rate(detail)+" %",1003,523,17,GOLD,403);
        btn(803,553,400,40,READY,"Ajouter au panier",()->ui.add(detail));
        btn(803,604,191,33,TILE,"Retour",()->ui.page=PREMIUM_PAGE);
        btn(1008,604,195,33,TILE,"Panier ("+ui.count()+")",()->ui.go(CART));
    }

    void openAgenda(boolean past){
        ui.go(AGENDA);
        history=past;
        viewTime=ui.now/HOUR*HOUR;
    }
    private void agenda(){
        title(history?"Historique des remises":"Calendrier hebdomadaire","Offres Flash  •  Horaires UTC");
        long current=now/HOUR*HOUR;
        long start=history?current-WEEK+HOUR:current;
        long end=start+WEEK-HOUR;
        viewTime=Math.max(start,Math.min(viewTime,end));
        for(int i=0;i<7;i++){
            long stamp=start+i*DAY;
            boolean selected=viewTime>=stamp && viewTime<stamp+DAY;
            btn(291+i*136,227,128,36,selected?PURPLE:TILE,DAY_NAME.format(Instant.ofEpochSecond(stamp+(viewTime-start)%DAY)),()->{
                viewTime=stamp+(viewTime-start)%DAY;ui.offset=0;
            });
        }
        btn(291,278,78,36,TILE,"−1 h",()->{viewTime-=HOUR;ui.offset=0;});
        btn(379,278,78,36,TILE,"−6 h",()->{viewTime-=6*HOUR;ui.offset=0;});
        long cutoff=history?Math.min(viewTime+HOUR,now):viewTime+HOUR;
        text(date(viewTime)+"  –  "+date(cutoff),761,295,21,GOLD,559);
        btn(1068,278,78,36,TILE,"+6 h",()->{viewTime+=6*HOUR;ui.offset=0;});
        btn(1156,278,78,36,TILE,"+1 h",()->{viewTime+=HOUR;ui.offset=0;});
        long instant=!history && viewTime==current?now:viewTime;
        var list=new ArrayList<Window>();
        for(var p:market.all()){
            long point=instant;
            var periods=office.getLongArray("rates"+p.id());
            for(int i=0;i<periods.length;i+=3){
                if(periods[i+1]<=point || periods[i]>=cutoff)continue;
                if(periods[i]>point)include(list,p,point,periods[i]);
                point=Math.max(point,periods[i]);
                long finish=Math.min(cutoff,periods[i+1]);
                include(list,p,point,finish);
                point=finish;
            }
            if(point<cutoff)include(list,p,point,cutoff);
        }
        list.sort(Comparator.comparingInt(Window::rate).reversed());
        ui.browse(list.size(),5,576,625,372);
        for(int i=0;i<5 && ui.offset+i<list.size();i++){
            int y=328+i*56;
            var row=list.get(ui.offset+i);
            var p=row.product;
            a.box(294,y,939,49,TILE);
            ui.productArt(p,333,y+24,43);
            text(p.name(),508,y+24,18,WHITE,287);
            text("−"+row.rate+" %",715,y+24,20,GREEN,94);
            text(market.priceAt(p,row.from)+p.unit(),870,y+24,17,GOLD,185);
            text(clock(row.from)+" – "+clock(row.to),1091,y+24,17,LILAC,209);
            ui.area(294,y,939,49,p.detail()+"\nVoir le prix actuel dans le catalogue",()->{
                ui.go(ALL);ui.query=p.name();
            });
        }
        if(list.isEmpty())text("Aucune remise sur ce créneau",761,471,21,LILAC,500);
        btn(297,625,222,38,TILE,"Offres Flash",()->ui.go(FLASH));
        btn(993,625,236,38,LUXE,history?"Calendrier":"Historique",()->openAgenda(!history));
    }
    private record Window(Product product,int rate,long from,long to){}
    private String clock(long seconds){return DATE.format(Instant.ofEpochSecond(seconds)).substring(7);}
    private void include(List<Window> rows,Product p,long from,long to){
        int rate=MarketOffice.rate(office,p.id(),from);
        if(rate>0 && to>from)rows.add(new Window(p,rate,from,to));
    }
}
