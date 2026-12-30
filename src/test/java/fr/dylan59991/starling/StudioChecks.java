package fr.dylan59991.starling;

import net.minecraft.nbt.CompoundTag;
import static fr.dylan59991.starling.Catalog.*;

final class StudioChecks {
    static void run(){
        var root=new CompoundTag();
        var t=new CompoundTag();
        var state=new PassData.State(new PassData(root),t);
        for(int i=13;i<18;i++) {
            assert trackLength(i)==100;
            for(int j=0;j<100;j++){
                var lots=bundle(TRACK_START[i]+j);
                assert lots.size()==3;
                int item=lots.get(0).item();
                assert item>=856+4*(i-13) && item<860+4*(i-13);
            }
        }
        assert Studio.edit(root,0,"0:17:790:1",100).startsWith("OK");
        t.putInt("gems",2000);
        state.act(null,"track",17);
        assert t.getInt("gems")==2000 && !unlocked(t,17);
        assert !Studio.edit(root,0,"0:17:650:0",100).startsWith("OK");
        assert Studio.edit(root,0,"1:17:790:0",100).startsWith("OK");
        state.act(null,"track",17);
        assert t.getInt("gems")==1210 && unlocked(t,17);
        var rules=root.getCompound("studio");
        var before=rules.copy();
        for(String bad:new String[]{"","2:1:0","2:-1:0:1:1","2:2250:0:1:1","2:1:0:999:1","2:1:0:1:-30","2:1:9:1:1"}){
            Studio.edit(root,1,bad,100);
            assert before.equals(rules);
        }
        int id=TRACK_START[17];
        assert Studio.limit(820)==64 && Studio.limit(875)==1 && Studio.limit(825)==16;
        assert Studio.edit(root,1,"2:"+id+":0:820:1",100).startsWith("OK");
        assert Studio.rewards(rules,id).get(0).item()==820 && bundle(id).get(0).item()!=820;
        assert MarketSearch.rewards("diamant",17,rules).stream().anyMatch(h->h.level()==1);
        assert Studio.edit(root,1,"3:"+id+":0:-1:0",100).startsWith("OK");
        assert Studio.rewards(rules,id).equals(bundle(id));
        assert Studio.edit(root,2,"4:0:1500:820:7:Solstice",100).startsWith("OK");
        assert rules.getInt("count")==1 && rules.getInt("bonus0")==820;
        assert !Studio.edit(root,2,"5:1:0:820:7:Solstice",100).startsWith("OK");
        assert Studio.edit(root,4,"5:0:0:0",100).startsWith("OK") && rules.getBoolean("disabled0");
        assert Studio.edit(root,3,"6:1:750:45:2",100).startsWith("OK");
        assert !Studio.closed(root,7299) && Studio.closed(root,7300);
        assert Studio.xp(rules)==750 && Studio.gems(rules)==45 && Studio.goal(root)==40;
        offers();
        System.out.println("OK: 5 themes, custom prices, reward edits, crates, events, coupons, filters, alerts and renewals.");
    }

    private static void offers() {
        var t=new CompoundTag();
        long now=3600*10;
        t.putInt("gems",10000);
        Club.subscribe(t,0,now);
        Club.subscribe(t,1,now);
        assert t.getInt("gems")==9880 && Club.membership(t,now)==10;
        assert Club.membership(t,now+7*DAY)==0;
        Club.toggle(t,1);
        assert Club.catalogue(t,"",7,true,2,now).equals(java.util.List.of(1));
        assert Club.catalogue(t,"",3,true,1,now).isEmpty();
        var sorted=Club.catalogue(t,"",-1,false,1,now);
        for(int i=1;i<sorted.size();i++)assert Shop.price(sorted.get(i-1),now)<=Shop.price(sorted.get(i),now);
        t.putBoolean("alerts",true);
        assert Club.alert(t,now+3600).isEmpty() && !Club.alert(t,now).isEmpty() && Club.alert(t,now).isEmpty();
        Shop.change(t,8,1);
        String quote=Shop.quote(t,now);
        Club.coupon(t,"starling10");
        Shop.checkout(t,quote,now,p->{throw new AssertionError();});
        assert t.getInt("gems")==9880 && Club.due(t,180,now)==144;
        Shop.checkout(t,Shop.quote(t,now),now,p->{assert p.item()==Loot.BIRTHDAY_TOKEN;});
        assert t.getInt("gems")==9736 && t.getInt("points")==14;
        Club.coupon(t,"STARLING10");
        Club.coupon(t,"FIDELITE");
        assert t.getInt("coupon")==0;
        t.putInt("points",100);
        Club.coupon(t,"FIDELITE");
        Shop.change(t,8,1);
        Shop.checkout(t,Shop.quote(t,now),now,p->{});
        assert t.getInt("points")==12 && t.getInt("gems")==9610;
        var next=new CompoundTag();
        Club.migrate(t,next);
        assert Club.favorite(next,1) && next.getBoolean("welcomeUsed") && next.getInt("points")==12;
    }
}
