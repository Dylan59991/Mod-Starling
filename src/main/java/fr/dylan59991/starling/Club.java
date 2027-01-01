package fr.dylan59991.starling;

import net.minecraft.nbt.CompoundTag;
import java.util.*;

final class Club {
    static final int[] DAYS={7,30}, COST={120,390}, BONUS={10,15};
    static final int[] RARITY={2,7,0,4,4,3,3,3,4};
    static final String[] KEYS={"favorites","alerts","alertHour","remind","warned","memberUntil","memberRate","points","coupon","welcomeUsed","starUsed"};
    static void migrate(CompoundTag from,CompoundTag to) {
        for(var key:KEYS) if(from.contains(key))to.put(key,from.get(key).copy());
    }
    static int membership(CompoundTag t,long now) {
        return t.getLong("memberUntil")>now?t.getInt("memberRate"):0;
    }
    static int discount(CompoundTag t,long now) {
        return membership(t,now)+t.getInt("coupon");
    }
    static int due(CompoundTag t,int total,long now) {
        return total-(total*discount(t,now)+50)/100;
    }
    static String subscribe(CompoundTag t,int plan,long now) {
        if(plan<0 || plan>=DAYS.length || membership(t,now)>0)return "Abonnement indisponible";
        if(!Pets.pay(t,"gems",COST[plan]))return "Cristaux insuffisants";
        t.putLong("memberUntil",now+DAYS[plan]*Catalog.DAY);
        t.putInt("memberRate",BONUS[plan]);
        return Shop.receipt(t,"Club • "+DAYS[plan]+" jours",COST[plan],now);
    }
    static String coupon(CompoundTag t,String code) {
        int rate=switch(code.strip().toUpperCase(Locale.ROOT)) {
            case "" -> 0;
            case "STARLING10" -> t.getBoolean("welcomeUsed")?-1:10;
            case "DRAGON15" -> t.getBoolean("starUsed")?-1:15;
            case "FIDELITE" -> t.getInt("points")>=100?20:-1;
            default -> -1;
        };
        if(rate<0)return "Code invalide, déjà utilisé ou points insuffisants";
        t.putInt("coupon",rate);
        return rate==0?"Coupon retiré":"Coupon appliqué • −"+rate+" %";
    }
    static void credit(CompoundTag t,int paid,boolean cart) {
        if(cart) {
            switch(t.getInt("coupon")) {
                case 10 -> t.putBoolean("welcomeUsed",true);
                case 15 -> t.putBoolean("starUsed",true);
                case 20 -> Pets.pay(t,"points",100);
            }
            t.remove("coupon");
        }
        Pets.add(t,"points",paid/10);
    }
    static boolean favorite(CompoundTag t,int id) {
        return (t.getInt("favorites") & (1<<id))!=0;
    }
    static String toggle(CompoundTag t,int id) {
        if(id<0 || id>=Shop.OFFERS.length)return "Offre inconnue";
        t.putInt("favorites",t.getInt("favorites")^(1<<id));
        return favorite(t,id)?"Favori ajouté":"Favori retiré";
    }
    static List<Integer> catalogue(CompoundTag t,String query,int rarity,boolean favorites,int sort,long now) {
        var list=MarketSearch.offers(query);
        list.removeIf(id->rarity>=0 && RARITY[id]!=rarity || favorites && !favorite(t,id));
        Comparator<Integer> prices=Comparator.comparingInt(id->Shop.price(id,now));
        if(sort!=0)list.sort(sort==1?prices:prices.reversed());
        return list;
    }
    static String alert(CompoundTag t,long now) {
        return alert(t,now,new CompoundTag());
    }
    static String alert(CompoundTag t,long now,CompoundTag office) {
        int id=Shop.flash(now);
        if(!t.getBoolean("alerts") || t.getLong("alertHour")==now/3600)return "";
        String offer=FlashSales.alert(t,now,office);
        if(offer.isEmpty()){
            if(!favorite(t,id) && (t.getInt("favorites")!=0 || FlashSales.ITEMS.stream().anyMatch(key->Market.favorite(t,key))))return "";
            int rate=MarketOffice.rate(office,id,now);
            if(rate<=0 || MarketOffice.stock(office,id)==0)return "";
            int price=Math.max(1,(Shop.OFFERS[id].cost()*(100-rate)+50)/100);
            offer=Shop.OFFERS[id].name()+" • −"+rate+" % • "+price+" cristaux";
        }
        t.putLong("alertHour",now/3600);
        return "★ Vente flash • "+offer+" • /boutique";
    }
}
