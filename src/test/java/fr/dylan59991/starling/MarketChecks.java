package fr.dylan59991.starling;

import net.minecraft.nbt.CompoundTag;
import java.util.Arrays;
import static fr.dylan59991.starling.Catalog.*;

final class MarketChecks {
    static void run() {
        var t=new CompoundTag();
        var state=new PassData.State(null,t);
        long now=8*3600+10;
        assert Shop.flash(now)==8 && Shop.price(8,now)==135 && Shop.price(8,now+3600)==180;
        assert Shop.price(1,now)==350;
        assert MarketSearch.offers("anniversaire").equals(java.util.List.of(8));
        assert MarketSearch.offers("oeuf").size()==2;
        assert MarketSearch.rewards("épée",0).equals(MarketSearch.rewards("epee",0));
        assert !MarketSearch.rewards("epee",-1).isEmpty();
        assert MarketSearch.rewards("trident",8).size()==4;
        assert MarketSearch.rewards("trident",9).isEmpty();
        assert MarketSearch.rewards("oeuf de renifleur",12).size()==40;
        assert TRACKS.length==13 && REWARD_COUNT==1750;
        for(int i=8;i<13;i++) {
            assert trackLength(i)==100 && TRACK_START[i]==1250+100*(i-8);
            for(int n=0;n<100;n++) {
                var bundle=bundle(TRACK_START[i]+n);
                assert bundle.get(0).item()>=832+(i-8)*4 && bundle.get(0).item()<836+(i-8)*4;
                if((n+1)%10==0) assert bundle.get(1).item()==((n+1)%20==0?817:818);
            }
        }
        assert Loot.TYPES.length==13 && Loot.IDS[12].equals("anniversaire");
        for(int i=0;i<13;i++) {
            assert Loot.name(Loot.physical(i)).equals("Clé physique • "+Loot.TYPES[i]);
            assert Loot.name(Loot.virtual(i)).equals("Clé virtuelle • "+Loot.TYPES[i]);
        }
        assert Loot.POOLS.get(12).get(Loot.rank(852)).contains(852);
        assert Loot.POOLS.get(12).get(Loot.rank(854)).contains(854);

        state.act(null,"addCart",8);
        state.act(null,"addCart",8);
        state.act(null,"addCart",1);
        String quote=Shop.quote(t,now);
        int cost=Shop.total(Shop.basket(t),now);
        assert cost==620;
        t.putInt("gems",cost-1);
        var before=t.copy();
        Shop.checkout(state,null,quote,now);
        assert t.equals(before);
        t.putInt("gems",cost+50);
        before=t.copy();
        Shop.checkout(state,null,quote,now+3600);
        Shop.checkout(state,null,"",now);
        assert t.equals(before);
        Shop.checkout(t,quote,now,item->CrateItems.deliver(null,state,item));
        assert t.getInt("gems")==50 && Loot.account(t).getInt("key12")==2 && Loot.account(t).getInt("key7")==1;
        assert Arrays.stream(Shop.basket(t)).sum()==0 && t.getString("purchases").contains("2 × Clé Anniversaire");
        before=t.copy();
        Shop.checkout(state,null,quote,now);
        state.act(null,"addCart",-1);
        state.act(null,"addCart",Shop.OFFERS.length);
        state.act(null,"subCart",2);
        assert t.equals(before);
        for(int n=0;n<70;n++) state.act(null,"addCart",8);
        assert Shop.basket(t)[8]==Shop.LIMIT;
        state.act(null,"subCart",8);
        assert Shop.basket(t)[8]==Shop.LIMIT-1;
        state.act(null,"emptyCart",0);
        assert Arrays.stream(Shop.basket(t)).sum()==0;
        for(int i=0;i<35;i++) Shop.receipt(t,"Reçu "+i,10,now);
        assert t.getString("purchases").lines().count()==30;
        System.out.println("OK: marketplace, stale quotes, stock, purchase history, search and anniversary keys.");
    }
}
