package fr.dylan59991.starling;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import java.time.Instant;
import java.util.Arrays;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import static fr.dylan59991.starling.Catalog.Prize;

final class Shop {
    static final int LAST_PAGE=Catalog.TRACKS.length-4; // Three paid tracks visible at a time.
    static int pageFor(int track){
        return Math.max(0,Math.min(LAST_PAGE,track-2));
    }
    // All exchanges use the shared in-game wallet. Even the largest bundles
    // have a spread so a round trip cannot generate either currency.
    static final int[] QUANTITY={250,500,1200,2500,5000,10000,500,1250,2750,6000,13000,28000};
    static final int[] COST={5000,9500,21600,42500,80000,150000,50,120,255,540,1100,2200};
    static String exchange(CompoundTag t,int id){
        if(id<0 || id>=QUANTITY.length)return "Offre invalide";
        String debit=id<6?"coins":"gems",credit=id<6?"gems":"coins";
        if(t.getInt(credit)>Integer.MAX_VALUE-QUANTITY[id])return "Plafond atteint";
        if(!Pets.pay(t,debit,COST[id]))return "Solde insuffisant";
        Pets.add(t,credit,QUANTITY[id]);
        return "+"+QUANTITY[id]+(id<6?" cristaux":" pièces");
    }
    record Offer(String name,int cost,Prize... items){}
    static final Offer[] OFFERS={
        new Offer("Pack Aventurier",490,new Prize(55,1),new Prize(50,1),new Prize(820,8)),
        new Offer("Clé Cosmique",350,new Prize(245,1)),
        new Offer("Pack Ressources",290,new Prize(820,8),new Prize(821,32),new Prize(823,64)),
        new Offer("Œuf Stellaire",390,new Prize(811,1)),
        new Offer("Couronne céleste",150,new Prize(76,1)),
        new Offer("Cape royale",250,new Prize(8,1)),
        new Offer("Œuf Brillant",290,new Prize(810,1)),
        new Offer("Clé Épique",120,new Prize(241,1)),
        new Offer("Clé Anniversaire",180,new Prize(Loot.BIRTHDAY_TOKEN,1))
    };
    static final int LIMIT=64;
    static int flash(long now) { return Math.floorMod(now/3600,OFFERS.length); }
    static int price(int id,long now) {
        int base=OFFERS[id].cost();
        return id==flash(now)?(base*3+2)/4:base;
    }

    static int[] basket(CompoundTag t) {
        return Arrays.copyOf(t.getIntArray("basket"),OFFERS.length);
    }

    static int total(int[] counts,long now) {
        int sum=0;
        for(int i=0;i<counts.length;i++) sum+=counts[i]*price(i,now);
        return sum;
    }

    static String change(CompoundTag t,int id,int delta) {
        if(id<0 || id>=OFFERS.length || (delta!=1 && delta!=-1)) return "Offre invalide";
        int[] counts=basket(t);
        if(delta>0 && Arrays.stream(counts).sum()>=LIMIT) return "Panier plein • 64 articles";
        if(counts[id]+delta<0) return "Article absent";
        counts[id]+=delta;
        t.putIntArray("basket",counts);
        Pets.add(t,"basketRev",1);
        return "";
    }

    static String clear(CompoundTag t) {
        t.remove("basket");
        Pets.add(t,"basketRev",1);
        return "";
    }

    // Only the server stores quantities and computes prices. A new sale or a
    // previously processed checkout invalidates the client's confirmation.
    static String quote(CompoundTag t,long now) {
        return t.getInt("basketRev")+"/"+now/3600+"/"+Club.discount(t,now);
    }

    static String checkout(PassData.State state,ServerPlayer p,String expected,long now) {
        return checkout(state.tag(),expected,now,item->Rewards.deliver(p,state,item));
    }

    static String checkout(CompoundTag t,String expected,long now,Consumer<Prize> deliver) {
        if(!quote(t,now).equals(expected)) return "Panier ou prix modifié • Confirme à nouveau";
        return purchase(t,basket(t),now,true,deliver);
    }

    static String buy(PassData.State state,ServerPlayer p,int id) {
        if(id<0 || id>=OFFERS.length) return "Offre invalide";
        int[] counts=new int[OFFERS.length];
        counts[id]=1;
        return purchase(state.tag(),counts,Instant.now().getEpochSecond(),false,item->Rewards.deliver(p,state,item));
    }

    private static String purchase(CompoundTag t,int[] counts,long now,boolean cart,Consumer<Prize> deliver) {
        int quantity=0;
        for(int n:counts) {
            if(n<0 || n>LIMIT-quantity) return "Quantité invalide";
            quantity+=n;
        }
        if(quantity==0) return "Panier vide";
        int cost=total(counts,now);
        if(cart)cost=Club.due(t,cost,now);
        if(!Pets.pay(t,"gems",cost)) return "Cristaux insuffisants";
        Club.credit(t,cost,cart);
        if(cart) clear(t);
        var names=new java.util.StringJoiner(", ");
        for(int i=0;i<counts.length;i++) {
            if(counts[i]==0) continue;
            var offer=OFFERS[i];
            names.add(counts[i]+" × "+offer.name());
            for(int j=0;j<counts[i];j++) for(var item:offer.items()) deliver.accept(item);
        }
        return receipt(t,names.toString(),cost,now);
    }

    static String receipt(CompoundTag t,String name,int cost,long now) {
        String balance="Solde • "+t.getInt("gems")+" cristaux";
        String line=Instant.ofEpochSecond(now).toString().substring(0,16).replace('T',' ')+" UTC • "+cost+" ◆ • "+balance+"\t"+name;
        t.putString("purchases",(line+"\n"+t.getString("purchases")).lines().limit(30).collect(Collectors.joining("\n")));
        return "Achat effectué • "+cost+" ◆\n"+balance;
    }
}
