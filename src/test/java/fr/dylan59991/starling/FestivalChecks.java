package fr.dylan59991.starling;

import net.minecraft.nbt.CompoundTag;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Random;
import static fr.dylan59991.starling.Catalog.*;

/** These objectives and rewards use the same slots, XP and claims as every other pass. */
final class FestivalChecks {
    static void run() {
        rotation();
        legacy();
        activeOnly();
        items();
        rewards();
        System.out.println("OK: 4 rotations, 800 extra missions, 18 tracks, shared XP, legacy saves.");
    }

    private static void rotation() {
        var ids=new HashSet<Integer>();
        int[] counts=new int[4];
        for(int group=0;group<4;group++) {
            var tag=new CompoundTag();
            tag.putInt("migration"+group,-1);
            tag.putInt("spring"+group,-1);
            var state=new PassData.State(null,tag);
            for(int set=0;set<Seasons.limit(group);set++) {
                tag.putInt("sets"+group,set);
                PassData.resetGroup(tag,group);
                for(int row=0;row<3;row++) {
                    int slot=3*group+row;
                    var m=PassData.mission(tag,slot);
                    if(group==3 && m.id()==1802)continue;
                    assert ids.add(m.id()) : m.id();
                    assert m.id()%3==row && m.target()>0;
                    assert tag.getInt("n"+slot)==0 && !tag.getBoolean("done"+slot);
                    if(m.id()<1500) continue;
                    if(m.id()>=1800)continue;
                    int type=row==0?(m.key().startsWith("h")?0:1):row+1;
                    counts[type]++;
                    int gems=tag.getInt("gems");
                    PassData.advance(tag,m.key(),m.target()-1);
                    state.act(null,"mission",m.id());
                    assert tag.getInt("gems")==gems;
                    PassData.advance(tag,m.key(),2);
                    assert tag.getInt("n"+slot)==m.target();
                    int xp=tag.getInt("xp");
                    state.act(null,"mission",m.id());
                    state.act(null,"mission",m.id());
                    assert tag.getInt("gems")==gems+5 && tag.getBoolean("done"+slot);
                    assert tag.getInt("xp")==Math.min(100000,xp+PassData.missionXp(tag,m));
                }
            }
        }
        assert ids.size()==2300;
        assert Arrays.equals(counts,new int[]{50,50,100,100});
    }

    private static void legacy() {
        for(int completed=0;completed<=125;completed++) {
            int g=2,start=101;
            var t=new CompoundTag();
            t.putInt("sets2",completed);
            t.putInt("start2",start);
            int current=(g*125+(start+Math.min(completed,124))%125)*3;
            t.putInt("base2",current);
            t.putInt("n6",12);
            t.putBoolean("done7",true);
            PassData.migrateGroup(t,g);
            if(completed<125) {
                assert t.getInt("base2")==current && t.getInt("n6")==12 && t.getBoolean("done7");
            } else assert t.getInt("base2")>=1500 && !t.getBoolean("done7");
            var seen=new HashSet<Integer>();
            for(int i=0;i<completed;i++) seen.add((g*125+(start+i)%125)*3);
            for(int i=completed;i<Seasons.limit(g);i++) {
                t.putInt("sets2",i);
                PassData.resetGroup(t,g);
                assert seen.add(t.getInt("base2")) : completed+" / "+i;
            }
            assert seen.size()==Seasons.limit(g);
        }
    }

    private static CompoundTag active(String key) {
        var t=new CompoundTag();
        var m=MISSIONS.stream().filter(q->q.key().equals(key)).findFirst().orElseThrow();
        t.putInt("base0",m.id()-m.id()%3);
        return t;
    }

    private static void activeOnly() {
        var t=active("hPumpkin");
        var state=new PassData.State(null,t);
        assert PassData.mission(t,0).key().equals("hPumpkin");
        assert PassData.mission(t,1).key().equals("pet_MONSTER");
        assert PassData.mission(t,2).key().equals("found0");
        var before=t.copy();
        PassData.advance(t,"xSnow",100);
        for(int id:new int[]{-1,1503,1800}) state.act(null,"mission",id);
        state.act(null,"quest",0);
        assert t.equals(before);
        t.putBoolean("buy1",true);
        PassData.advance(t,"hPumpkin",3);
        state.act(null,"mission",1500);
        assert t.getInt("xp")==300 && t.getInt("gems")==5;
        var pets=Pets.data(t);
        Festival.withPet(t,Goal.MONSTER,3);
        assert t.getInt("n1")==0;
        pets.putInt("active",0);
        Festival.withPet(t,Goal.MONSTER,3);
        assert t.getInt("n1")==3;
        var rng=new Random(42);
        var h=active("xEgg");
        Pets.data(h).putInt("egg7",1);
        Pets.act(h,"incubate",0,7,100,rng);
        Pets.act(h,"hatch",0,0,101,rng);
        assert h.getInt("n0")==0;
        Pets.act(h,"hatch",0,0,100+Pets.HATCH,rng);
        assert h.getInt("n0")==1;
        var direct=active("xEgg");
        Holiday.deliver(direct,new Catalog.Prize(105,1));
        Pets.act(direct,"open",6,1,1,rng);
        assert direct.getInt("n0")==0 && Pets.data(direct).getInt("egg7")==1;
        Pets.act(direct,"open",7,1,2,rng);
        assert direct.getInt("n0")==1 && Pets.data(direct).getInt("egg7")==0;
        var draw=active("petDraw");
        Pets.act(draw,"open",0,1,1,rng,false);
        assert draw.getInt("n1")==0;
        Pets.act(draw,"open",0,1,2,rng);
        assert draw.getInt("n1")==1;
    }

    private static void items() {
        for(int id=0;id<50;id++) {
            var found=active("found"+id);
            var use=active("use"+id);
            var q=PassData.mission(use,2);
            assert q.icon()==32+id && q.title().contains(STARLING_ITEMS[id]);
            Festival.itemProgress(found,id,1);
            assert found.getInt("n2")==1;
            Festival.itemProgress(use,id,q.target()-1);
            assert use.getInt("n2")==q.target()-1;
            Festival.itemProgress(use,id,1);
            assert use.getInt("n2")==q.target();
        }
    }

    private static void rewards() {
        var t=new CompoundTag();
        assert !PassData.available(t,-1) && !PassData.available(t,550);
        for(int theme=0;theme<=1;theme++) {
            t.putBoolean(license(theme+3),true);
            var gear=new HashSet<Integer>();
            var items=new HashSet<Integer>();
            int eggs=0,coins=0;
            for(int i=0;i<100;i++) {
                int id=TRACK_START[3+theme]+i;
                var rewards=bundle(id);
                assert !rewards.isEmpty() && rewards.size()<=3;
                for(var p:rewards) {
                    assert !p.title().isBlank();
                    if(p.item()>=226)continue;
                    if(p.item()>=106) {
                        int piece=Holiday.piece(p.item());
                        assert PetGear.set(piece)==theme+6 && gear.add(piece);
                    } else if(p.item()==104+theme) eggs+=p.amount();
                    else if(p.item()==4) coins+=p.amount();
                    else assert p.item()>=32 && p.item()<82 && items.add(p.item());
                }
                if(i>0) {
                    t.putInt("xp",(i+1)*1000-1);
                    assert !PassData.available(t,id);
                }
                t.putInt("xp",(i+1)*1000);
                assert PassData.available(t,id) && PassData.available(t,i);
                t.putBoolean("taken"+id,true);
                assert !PassData.available(t,id) && PassData.available(t,i);
            }
            assert eggs==20 && coins==4000 && items.size()==50 && gear.size()==60;
        }
        t.putBoolean("buy0",true);
        t.putBoolean("elitePass",true);
        t.putInt("xp",150000);
        for(int i=0;i<350;i++) t.putBoolean("taken"+i,true);
        assert new PassData.State(null,t).act(null,"all",0).startsWith("0 ");
    }
}
