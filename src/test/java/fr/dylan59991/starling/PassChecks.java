package fr.dylan59991.starling;

import net.minecraft.nbt.CompoundTag;
import java.util.HashSet;
import static fr.dylan59991.starling.Catalog.*;

/** Deterministic contract checks without a running game or a network. */
public final class PassChecks {
    public static void main(String[] args) {
        String gui = "/assets/starling/textures/gui/";
        assert PassChecks.class.getResource(gui + "frame.png") == null : "Legacy Pass background packaged";
        for (int sheet = 0; sheet < 7; sheet++) {
            assert PassChecks.class.getResource(gui + "update/pass" + sheet + ".png") != null
                    : "Missing Pass artwork " + sheet;
        }
        var titles = new HashSet<String>();
        assert MISSIONS.size() == 2300;
        for (int i=0;i<MISSIONS.size();i++) {
            Mission mission = MISSIONS.get(i);
            assert mission.id() == i && mission.xp()>0;
            assert titles.add(mission.title()) : mission.title();
        }
        var tag = new CompoundTag();
        for (int n=1;n<=100;n++) {
            tag.putInt("xp", n*1000);
            assert level(tag.getInt("xp")) == n;
            for (int id=0;id<200;id++) {
                assert prize(id).amount() > 0;
                tag.putBoolean("buy0", false);
                assert PassData.available(tag,id) == (id<n);
                tag.putBoolean("buy0", true);
                assert PassData.available(tag,id) == (id%100<n);
                tag.putBoolean("taken"+id,true);
                assert !PassData.available(tag,id);
                tag.remove("taken"+id);
            }
        }
        assert level(Integer.MAX_VALUE)==300;
        for (int i=0;i<12;i++) assert prize(9+i%6+100*(i/6)).item()==i;
        var player = new PassData.State(null,new CompoundTag());
        player.act(null,"mission",1);
        assert player.tag().getInt("xp")==0;
        player.progress(Goal.ORE,64);
        player.act(null,"mission",1);
        player.act(null,"mission",1);
        assert player.tag().getInt("xp")==250 && player.tag().getInt("gems")==5;
        player.act(null,"buy",0);
        assert !player.tag().getBoolean("buy0");
        player.tag().putInt("gems",PREMIUM+100);
        player.act(null,"buy",0);
        player.act(null,"buy",0);
        assert player.tag().getBoolean("buy0") && player.tag().getInt("gems")==100;
        var items=new HashSet<Integer>();
        for(int id=0;id<REWARD_COUNT;id++) {
            var rewards=bundle(id);
            assert rewards.size()>=1 && rewards.size()<=3;
            for(var reward:rewards) {
                if(reward.item()>=32 && reward.item()<98) {
                    assert reward.item()<82;
                    items.add(reward.item());
                }
            }
        }
        assert items.size()==50;
        player.earn(100000,0);
        assert level(player.tag().getInt("xp"))==100;
        assert !PassData.available(player.tag(),200);
        player.act(null,"buy",6);
        player.act(null,"buy",7);
        assert player.tag().getInt("gems")==100;
        player.earn(0,PRICES[2]+800);
        player.act(null,"pack",0);
        player.act(null,"pack",0);
        assert player.tag().getInt("gems")==900 && cap(player.tag())==150;
        assert PassData.available(player.tag(),299) && !PassData.available(player.tag(),300);
        player.act(null,"pack",3);
        assert level(player.tag().getInt("xp"))==110 && player.tag().getBoolean("unread");
        player.act(null,"read",0);
        assert !player.tag().getBoolean("unread");
        player.earn(250000,1000);
        player.act(null,"pack",101);
        assert player.tag().getInt("gems")==1000 && PassData.available(player.tag(),349);
        assert !PassData.available(player.tag(),350) && !PassData.available(player.tag(),550);
        var ids=new HashSet<Integer>();
        for(int rank=0;rank<5;rank++) {
            for(int lane=0;lane<3;lane++) {
                for(int wave=0;wave<=34;wave++) {
                    tag.putInt("lane"+(rank*3+lane),wave);
                    int id=Elite.active(tag,rank,lane);
                    if(id<0) break;
                    assert ids.add(id) && Elite.get(id).target()>0;
                }
            }
        }
        assert ids.size()==500;
        var challenger=new PassData.State(null,new CompoundTag());
        challenger.act(null,"elite",0);
        assert challenger.tag().getInt("won0")==0;
        Elite.progress(challenger.tag(),0,25);
        challenger.act(null,"elite",0);
        challenger.act(null,"elite",0);
        assert challenger.tag().getInt("won0")==1 && challenger.tag().getInt("coins")==50;
        assert Elite.active(challenger.tag(),0,0)==3;
        PetChecks.run();
        FestivalChecks.run();
        ModelChecks.run();
        UpdateChecks.run();
        MarketChecks.run();
        StudioChecks.run();
        UnifiedMarketChecks.run();
        FlashChecks.run();
        OfficeChecks.run();
        HoverChecks.run();
        TabScrollChecks.run();
        System.out.println("OK: 2300 missions, 500 challenges, 2250 reward bundles, 50 items, caps, notifications, duplicate claims, currency.");
    }
}
