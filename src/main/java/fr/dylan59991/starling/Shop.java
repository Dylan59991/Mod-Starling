package fr.dylan59991.starling;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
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
        new Offer("Clé Épique",120,new Prize(241,1))
    };
    static String buy(PassData.State state,ServerPlayer p,int id){
        if(id<0 || id>=OFFERS.length)return "Offre invalide";
        Offer offer=OFFERS[id];
        if(!Pets.pay(state.tag(),"gems",offer.cost))return "Cristaux insuffisants";
        for(var item:offer.items)Rewards.deliver(p,state,item);
        return offer.name+" obtenu";
    }
}
