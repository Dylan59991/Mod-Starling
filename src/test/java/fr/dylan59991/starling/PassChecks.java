package fr.dylan59991.starling;

import net.minecraft.nbt.CompoundTag;
import java.util.HashSet;
import static fr.dylan59991.starling.Catalog.*;

/** Deterministic contract checks without a running game or a network. */
public final class PassChecks {
    public static void main(String[] args) {
        var titles = new HashSet<String>();
        assert MISSIONS.size() == 1500;
        for (int i=0;i<1500;i++) {
            Mission mission = MISSIONS.get(i);
            assert mission.id() == i && mission.xp()>0;
            assert titles.add(mission.title());
        }
        var tag = new CompoundTag();
        for (int n=1;n<=100;n++) {
            tag.putInt("xp", (n-1)*1000);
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
        assert level(Integer.MAX_VALUE)==100;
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
        player.tag().putInt("gems",600);
        player.act(null,"buy",0);
        player.act(null,"buy",0);
        assert player.tag().getBoolean("buy0") && player.tag().getInt("gems")==100;
        System.out.println("OK: 1500 missions, 100 levels, 200 rewards, duplicate and invalid claims, Premium.");
    }
}
