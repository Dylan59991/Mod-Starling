package fr.dylan59991.starling;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import static fr.dylan59991.starling.Catalog.*;

/** Stable offer IDs are independent of category order and displayed language. */
final class Market {
    static final String[] TABS={"Accueil","Blocs & Déco","Ressources","Armes","Armures","Outils",
            "Consommables","Familiers","Crates & Clés","Cosmétiques","Packs","Boosters","Événements",
            "Marché Noir","Battle Pass","Œufs","Accessoires","Catalogue","Panier","Historique","Club"};
    static final int PREMIUM_PAGE=24,FLASH=25;
    static final int ALL=17,CART=18,HISTORY=19,CLUB=20,COMPARE=21,COINS=22,GEMS=23;
    private static final int[] SALES={20,40,25,30,25};
    static int sale(int index,long now){
        return SALES[Math.floorMod(index+now/DAY,SALES.length)];
    }
    private static int regularPrice(int index){
        return switch(index){
            case 13 -> 56;
            case 18 -> 1600;
            case 48 -> 2250;
            case 38 -> 200;
            case 29 -> 5200;
            default -> index<18?50+index*5:250+index*45;
        };
    }
    static final String[] FEATURED={"Ailes Astrales","Familier Givrelin","Épée Céleste","Crate Mythique ×10"};
    static final int[] SPECIAL={4990,3490,5990,2990};
    static final int SIZE=1100;
    enum Kind { ITEM, PET, GEAR, PLACES, CUSTOM, TRACK, BOOST, PACK, GIFT }
    record Product(int id,int tab,String name,int icon,int rank,int price,boolean coins,
                   Kind kind,int ref,List<Prize> prizes) {
        String unit(){return coins?" pièces":" cristaux";}
        boolean unique(){return kind==Kind.PET || kind==Kind.GEAR || kind==Kind.TRACK || kind==Kind.BOOST || kind==Kind.PACK && ref<3;}
        boolean eligible(){return !coins && kind!=Kind.TRACK && kind!=Kind.BOOST && kind!=Kind.PACK;}
        String detail(){
            return switch(kind){
                case TRACK -> trackLength(ref)+" niveaux • Saison en cours";
                case GEAR -> "Équipement de familier • Niveau "+PetGear.required(ref);
                case PET -> Pets.RARITY[Bestiary.rarity(ref)]+" • "+Pets.ELEMENT[Bestiary.element(ref)];
                case PLACES -> "Capacité de collection • +10";
                case CUSTOM -> "Clé virtuelle du serveur";
                case BOOST -> "Bonus pour la saison en cours";
                case PACK -> "Progression du Battle Pass";
                case GIFT -> ref>=930?PremiumGoods.edition(ref).details():switch(ref){
                    case 0 -> "Élytres • Solidité III";
                    case 1 -> "Renard givré • 10 œufs Glace et 50 poudres";
                    default -> "Épée astrale • Tranchant V";
                };
                case ITEM -> prizes.stream().map(Prize::title).collect(Collectors.joining("\n"));
            };
        }
    }
    private final long time;
    final CompoundTag office;
    int rate(int id){return MarketOffice.rate(office,id,time);}
    int stock(int id){return MarketOffice.stock(office,id);}
    int priceAt(Product product,long instant){
        return discounted(product.id,original(product),instant);
    }
    private int discounted(int id,int base,long at){
        int rate=MarketOffice.rate(office,id,at);
        if(id>=10 && id<15 && MarketOffice.override(office,id,at)<0)
            return base*(100-rate)/1000*10;
        return Math.max(1,(base*(100-rate)+50)/100);
    }
    private final Map<Integer,Integer> regular=new HashMap<>();
    int original(Product p){return regular.getOrDefault(p.id,p.price);}
    private final Map<Integer,Product> entries=new LinkedHashMap<>();
    private void add(int id,int tab,String label,int icon,int rank,int price,boolean coins,Kind kind,int ref,Prize... items){
        if(rate(id)>0){
            regular.put(id,price);
            price=discounted(id,price,time);
        }
        if(entries.put(id,new Product(id,tab,label,icon,rank,price,coins,kind,ref,List.of(items)))!=null)
            throw new IllegalStateException("Offre en double "+id);
    }
    Product get(int id){return entries.get(id);}
    Collection<Product> all(){return entries.values();}
    Market(CompoundTag rules,long now){
        time=now;
        office=rules.getCompound(MarketOffice.KEY);
        int[] tabs={10,8,10,15,9,9,15,8,8};
        for(int i=0;i<Shop.OFFERS.length;i++){
            var o=Shop.OFFERS[i];
            add(i,tabs[i],o.name(),o.items()[0].item(),Club.RARITY[i],o.cost(),false,Kind.ITEM,0,o.items());
        }
        // Daily prices match the artwork. Use raw material rather than convertible wallet currency.
        int[] ids={45,50,80,70,61}, qty={64,1,1,8,1};
        for(int i=0;i<ids.length;i++){
            int price=regularPrice(ids[i]-32)*qty[i];
            add(10+i,12,Loot.name(ids[i])+" ×"+qty[i],ids[i],i+2,price,true,Kind.ITEM,0,new Prize(ids[i],qty[i]));
        }
        for(int i=0;i<3;i++)add(15+i,new int[]{9,7,3}[i],FEATURED[i],new int[]{8,628,55}[i],6,SPECIAL[i],false,Kind.GIFT,i);
        add(18,8,FEATURED[3],243,5,SPECIAL[3],false,Kind.ITEM,0,new Prize(243,10));
        for(int i=0;i<50;i++){
            int tab=i<10?1:i<18?2:i<23?5:i<28?3:i<32?4:i<42?6:i<46?9:13;
            add(30+i,tab,STARLING_ITEMS[i],32+i,Math.min(5,i/10),regularPrice(i),true,Kind.ITEM,0,new Prize(32+i,1));
        }
        for(int i=1;i<TRACKS.length;i++)add(100+i,14,"Pass "+TRACKS[i],TRACK_ICONS[i],4,
                Studio.price(rules,i),false,Kind.TRACK,i);
        for(int i=1;i<6;i++)add(120+i,11,EXTRAS[i],i<=2?27:OFFERS[i],3,COSTS[i],false,
                i<=2?Kind.BOOST:Kind.ITEM,i,new Prize(i<=2?1:OFFERS[i],1));
        int[] packs={1,2,101,110,125};
        String[] names={"Premium + 10 niveaux","Élite + 25 niveaux et couronne","+1 niveau","+10 niveaux","+25 niveaux"};
        for(int i=0;i<packs.length;i++)add(130+i,i<2?10:11,names[i],i<2?11:19,3,PassData.packPrice(packs[i]),false,Kind.PACK,packs[i]);
        for(int i=0;i<Loot.TYPES.length;i++)
            add(150+i,8,"Clé • "+Loot.TYPES[i],Loot.virtual(i),Math.min(7,i),Loot.keyPrice(i),true,Kind.ITEM,0,new Prize(Loot.virtual(i),1));
        for(int i=0;i<rules.getInt("count");i++)
            add(165+i,8,"Serveur • "+rules.getString("name"+i),93,4,rules.getInt("cost"+i),true,Kind.CUSTOM,i);
        for(int i=0;i<Pets.ELEMENT.length;i++){
            int icon=i<8?98+i:802+i;
            add(180+i,15,"Œuf • "+Pets.ELEMENT[i],icon,Math.min(5,1+i/2),Pets.eggPrice(i),true,Kind.ITEM,0,new Prize(icon,1));
        }
        add(191,7,"10 places de collection",22,2,1000,true,Kind.PLACES,0);
        add(192,6,"5 poudres astrales",812,2,100,true,Kind.ITEM,0,new Prize(812,5));
        add(193,10,"Pack Éclosion",811,4,1800,true,Kind.ITEM,0,new Prize(810,1),new Prize(811,1),new Prize(812,15));
        for(int i=0;i<Bestiary.COUNT;i++)add(200+i,7,Bestiary.name(i),400+i,Bestiary.rarity(i),
                PetLab.price(i),false,Kind.PET,i);
        for(int i=0;i<PetGear.SIZE;i++)add(550+i,16,PetGear.name(i)+(i<60?" • n°"+(i+1):""),
                i<60?750+i:106+i-60,i>=60?4:Math.min(3,i/15),PetGear.price(i),true,Kind.GEAR,i);
        for(int i=0;i<150;i++){
            int id=250+i;
            add(750+i,13,Loot.name(id),id,Loot.rank(id),125+50*Loot.rank(id),false,Kind.ITEM,0,new Prize(id,1));
        }
        for(int i=0;i<ITEMS.length;i++){
            int reward=FlashSales.giftId(i);
            add(900+i,13,NAMES[i]+" • Original",i,3,200+40*i,true,Kind.ITEM,0,new Prize(reward,1));
        }
        for(int i=0;i<Loot.TYPES.length;i++){
            int item=Loot.physical(i);
            add(913+i,8,Loot.name(item),item,Math.min(7,i),Loot.keyPrice(i),true,Kind.ITEM,0,new Prize(item,1));
        }
        for(var e:PremiumGoods.EDITIONS){
            int tab=e.id()<940?PREMIUM_PAGE:e.id()<945?FLASH:switch(e.id()){
                case 951,952 -> 5;
                case 954 -> 4;
                default -> 3;
            };
            add(e.id(),tab,e.name(),e.icon(),e.rank(),e.price(),e.coins(),Kind.GIFT,e.id());
        }
        add(936,PREMIUM_PAGE,"Crate Premium ×10",93,6,4490,false,Kind.ITEM,0,new Prize(Loot.virtual(6),10));
        add(941,FLASH,"Minerai Astral ×64",42,2,6400,true,Kind.ITEM,0,new Prize(42,64));
        add(943,FLASH,"Crate Flash ×5",93,3,2500,false,Kind.ITEM,0,new Prize(Loot.virtual(3),5));
        add(955,1,"Bloc Astral ×64",39,2,4800,true,Kind.ITEM,0,new Prize(39,64));
        add(956,2,"Minerai de Nébula ×32",44,3,6400,true,Kind.ITEM,0,new Prize(44,32));
        add(957,6,"Potion d’EXP+ ×8",73,3,2750,true,Kind.ITEM,0,new Prize(73,8));
        add(958,8,"Clé Mythique",Loot.physical(5),5,1990,true,Kind.ITEM,0,new Prize(Loot.physical(5),1),new Prize(812,50));
        add(959,8,"Crate Légendaire",93,4,2990,true,Kind.ITEM,0,new Prize(Loot.virtual(4),3));
    }

    static boolean closed(Product p,CompoundTag rules){
        for(Prize prize:p.prizes){
            int type=FlashSales.keyType(prize.item());
            if(type>=0 && rules.getBoolean("off"+type))return true;
        }
        return p.kind==Kind.CUSTOM && (rules.getBoolean("disabled"+p.ref) || rules.getBoolean("off"+rules.getInt("base"+p.ref)));
    }
    static boolean available(Product p,CompoundTag state,CompoundTag rules){
        if(closed(p,rules) || MarketOffice.stock(rules.getCompound(MarketOffice.KEY),p.id)==0)return false;
        int i=p.ref;
        return switch(p.kind){
            case TRACK -> !unlocked(state,i) && !rules.getBoolean("stop"+i);
            case PACK -> (i>2 || !unlocked(state,i) && !rules.getBoolean("stop"+i)) &&
                    level(state.getInt("xp"))+(i==1?10:i==2?25:i-100)<=Math.max(cap(state),i==2?150:100);
            case BOOST -> !state.getBoolean("buy"+i);
            case PET -> !state.getCompound("held").getBoolean("pet"+i) && state.getInt("room")>0;
            case GEAR -> !state.getCompound("held").getBoolean("gear"+i);
            case PLACES -> state.getInt("capacity")+10<=Bestiary.COUNT;
            default -> true;
        };
    }
    static int[] basket(CompoundTag t){return Arrays.copyOf(t.getIntArray("basket"),SIZE);}
    static boolean favorite(CompoundTag t,int id){
        return id<9?Club.favorite(t,id):t.getCompound("marketStars").getBoolean(""+id);
    }
    String update(CompoundTag t,String action,int id){
        var offer=get(id);
        if(offer==null)return "Offre inconnue";
        if(action.equals("favorite")){
            if(id<9)return Club.toggle(t,id);
            var stars=t.getCompound("marketStars");
            String key=""+id;
            if(stars.contains(key))stars.remove(key);else stars.putBoolean(key,true);
            t.put("marketStars",stars);
            return favorite(t,id)?"Favori ajouté":"Favori retiré";
        }
        int[] counts=basket(t);
        if(action.equals("addCart") || action.equals("addTen")){
            int amount=action.equals("addTen") && !offer.unique()?10:1;
            if(Arrays.stream(counts).sum()+amount>Shop.LIMIT)return "Panier plein • 64 articles";
            if(offer.unique() && counts[id]>0)return "Déjà dans le panier";
            if(stock(id)>=0 && counts[id]+amount>stock(id))return "Stock insuffisant • "+stock(id)+" disponible(s)";
            counts[id]+=amount;
        }else if(action.equals("subCart") && counts[id]>0) counts[id]--;
        else return "Article absent";
        t.putIntArray("basket",counts);
        Pets.add(t,"basketRev",1);
        return "";
    }
    List<Product> list(CompoundTag t,int tab,String query,int rarity,boolean favorites,int sort){
        var ids=basket(t);
        String term=MarketSearch.normalize(query);
        var list=new ArrayList<Product>();
        for(var p:entries.values()){
            if(tab==CART){if(ids[p.id]>0)list.add(p);continue;}
            if(tab!=ALL && p.tab!=tab && !(tab==12 && (p.tab==16 && p.ref>=60 || p.id==186 || p.id==187)))continue;
            if(rarity>=0 && p.rank!=rarity || favorites && !favorite(t,p.id))continue;
            if(!term.isBlank() && !MarketSearch.normalize(p.name+" "+p.detail()).contains(term))continue;
            list.add(p);
        }
        Comparator<Product> byPrice=Comparator.comparingInt(Product::price);
        if(sort!=0)list.sort(Comparator.comparing(Product::coins).thenComparing(sort==1?byPrice:byPrice.reversed()));
        return list;
    }
    record Bill(int coins,int gems,int eligible,int size){}
    Bill bill(CompoundTag t,long now){
        int coins=0,gems=0,eligible=0,size=0;
        var basket=basket(t);
        for(int i=0;i<basket.length;i++)if(basket[i]!=0){
            Product p=get(i);
            int n=basket[i];
            if(p==null || n<1 || n>Shop.LIMIT-size || n>1 && p.unique())return null;
            size+=n;
            if(p.coins)coins+=p.price*n;
            else if(p.eligible())eligible+=p.price*n;
            else gems+=p.price*n;
        }
        int net=Club.due(t,eligible,now);
        return new Bill(coins,gems+net,net,size);
    }
    static String quote(CompoundTag t,CompoundTag rules,long now){
        return Shop.quote(t,now)+"/"+t.getInt("coupon")+"/"+rules.getInt("rev")+"/"+t.getInt("season")+"/"+MarketOffice.revision(rules.getCompound(MarketOffice.KEY),now);
    }
    // Validate the entire order against a working copy before debiting or spawning any items.
    String checkout(PassData.State state,CompoundTag rules,String expected,long now,
                    Consumer<Prize> deliver,Consumer<Integer> gift){
        var t=state.tag();
        if(!quote(t,rules,now).equals(expected))return "Offres modifiées • Confirme à nouveau";
        var live=state.data()==null?office:state.data().root.getCompound(MarketOffice.KEY);
        if(MarketOffice.revision(live,now)!=MarketOffice.revision(office,time) || time/3600!=now/3600)
            return "Boutique actualisée • Vérifie les prix";
        Bill bill=bill(t,now);
        if(bill==null || bill.size==0)return "Panier vide ou invalide";
        var stage=t.copy();
        if(!Pets.pay(stage,"coins",bill.coins) || !Pets.pay(stage,"gems",bill.gems))return "Solde insuffisant";
        var pets=Pets.data(stage);
        var crates=Loot.account(stage);
        var amounts=basket(t);
        var names=new StringJoiner(", ");
        int levels=0;
        // Space expansions in the same order are available to newly purchased companions.
        int places=amounts[191]*10;
        if(places>0 && pets.getInt("capacity")+places>Bestiary.COUNT)return "Capacité maximale dépassée";
        Pets.add(pets,"capacity",places);
        for(Product p:entries.values()){
            int n=amounts[p.id],i=p.ref;
            if(n==0)continue;
            int available=MarketOffice.stock(live,p.id);
            if(available>=0 && available<n)return "Stock insuffisant • "+p.name;
            names.add(n+" × "+p.name);
            switch(p.kind){
                case ITEM -> { if(closed(p,rules))return "Crate fermée • "+p.name; }
                case CUSTOM -> {
                    if(closed(p,rules))return "Crate fermée • "+p.name;
                    Pets.add(crates,"customKey"+i,n);
                }
                case TRACK,PACK -> {
                    int row=p.kind==Kind.TRACK?i:i<=2?i:0;
                    if(row!=0){
                        if(rules.getBoolean("stop"+row) || unlocked(stage,row))return "Pass indisponible • "+TRACKS[row];
                        stage.putBoolean(license(row),true);
                    }
                    if(p.kind==Kind.PACK)levels+=n*(i==1?10:i==2?25:i-100);
                }
                case BOOST -> {
                    if(stage.getBoolean("buy"+i))return "Déjà activé • "+p.name;
                    stage.putBoolean("buy"+i,true);
                }
                case PET -> {
                    if(Pets.owned(pets,i))return "Déjà obtenu • "+p.name;
                    if(Pets.ownedCount(pets)>=pets.getInt("capacity"))return "Collection pleine";
                    Pets.award(pets,i);
                }
                case GEAR -> {
                    if(PetGear.power(pets,i)>0)return "Déjà équipé ou possédé • "+p.name;
                    pets.putInt("power"+i,1);
                }
                case GIFT -> {
                    if(i==1){
                        if(!Pets.owned(pets,228) && Pets.ownedCount(pets)>=pets.getInt("capacity"))return "Collection pleine";
                        for(int k=0;k<n;k++)Pets.award(pets,228);
                        Pets.add(pets,"egg1",n*10);
                        Pets.add(pets,"dust",n*50);
                    }
                }
                case PLACES -> { }
            }
        }
        if(levels>0 && level(stage.getInt("xp"))+levels>cap(stage))return "Plafond du Pass dépassé";
        Pets.add(crates,"rev",1);
        Pets.add(pets,"rev",1);
        MarketOffice.take(live,amounts);
        t.merge(stage);
        Shop.clear(t);
        if(levels>0)state.earn(levels*1000,0);
        Club.credit(t,bill.eligible,bill.eligible>0);
        for(var p:entries.values())for(int k=0;k<amounts[p.id];k++){
            if(p.kind==Kind.ITEM)p.prizes.forEach(deliver);
            if(p.kind==Kind.GIFT && p.ref!=1)gift.accept(p.ref);
            if(p.kind==Kind.PACK && p.ref==2)deliver.accept(new Prize(76,1));
        }
        if(state.data()!=null){
            var root=state.data().root;
            var sales=root.getCompound("marketSales");
            for(var p:entries.values())if(amounts[p.id]>0)
                sales.putLong(""+p.id,sales.getLong(""+p.id)+amounts[p.id]);
            root.put("marketSales",sales);
        }
        return receipt(t,names.toString(),bill.coins,bill.gems,now);
    }
    static String receipt(CompoundTag t,String name,int coins,int gems,long now){
        String total=coins+" pièces • "+gems+" cristaux";
        String balance=t.getInt("coins")+" pièces • "+t.getInt("gems")+" cristaux";
        String time=java.time.Instant.ofEpochSecond(now).toString().substring(0,16).replace('T',' ');
        String summary=name.length()>400?name.substring(0,399)+"…":name;
        String line=time+" UTC • "+total+" • Solde "+balance+"\t"+summary;
        t.putString("purchases",(line+"\n"+t.getString("purchases")).lines().limit(30).collect(Collectors.joining("\n")));
        return "Achat effectué • "+total+"\nSolde • "+balance;
    }
    static void special(ServerPlayer p,int id){
        if(id>=930){PremiumGoods.give(p,id);return;}
        var stack=id==0?net.minecraft.world.item.Items.ELYTRA.getDefaultInstance()
                :CollectionItems.TYPES.get(23).get().getDefaultInstance();
        stack.setHoverName(net.minecraft.network.chat.Component.literal(FEATURED[id]));
        stack.enchant(id==0?net.minecraft.world.item.enchantment.Enchantments.UNBREAKING:
                net.minecraft.world.item.enchantment.Enchantments.SHARPNESS,id==0?3:5);
        Rewards.give(p,stack);
    }
}
