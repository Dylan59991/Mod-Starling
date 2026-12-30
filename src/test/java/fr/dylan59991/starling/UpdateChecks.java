package fr.dylan59991.starling;

import net.minecraft.nbt.CompoundTag;
import java.util.HashSet;
import java.util.Random;
import static fr.dylan59991.starling.Catalog.*;

final class UpdateChecks {
    static void run(){
        tracks();
        migration();
        odds();
        exchange();
        pets();
        System.out.println("OK: 18 pass licenses, 13 crate pools, pity thresholds, exchanges, talents, fusion, breeding and team trips.");
    }
    private static void tracks(){
        var t=new CompoundTag();
        var state=new PassData.State(null,t);
        assert level(0)==0 && !PassData.available(t,0);
        state.earn(999,0);
        assert !PassData.available(t,0);
        state.earn(1,0);
        assert PassData.available(t,0);
        var all=new HashSet<Integer>();
        for(int i=0;i<TRACKS.length;i++){
            int first=TRACK_START[i];
            int page=Shop.pageFor(i);
            assert page>=0 && page+3<TRACKS.length;
            if(i!=0)assert page<i && i<=page+3;

            if(i!=0){
                state.act(null,"track",i);
                assert !PassData.available(t,first);
                t.putInt("gems",PRICES[i]*2);
                state.act(null,"track",i);
                state.act(null,"track",i);
                assert t.getInt("gems")==PRICES[i] && PassData.available(t,first);
                t.putInt("gems",0);
            }
            int vanilla=0,keys=0;
            for(int j=first;j<first+trackLength(i);j++){
                for(var p:bundle(j)){
                    assert p.amount()>0 && !p.title().isBlank();
                    all.add(p.item());
                    if(p.item()>=820)vanilla++;
                    if(p.item()>=226 && p.item()<250)keys++;
                }
            }
            assert vanilla>0 && keys>0 : i;
        }
        for(int i=226;i<400;i++) assert all.contains(i):i;
        state.earn(MAX_XP,0);
        for(int i=0;i<REWARD_COUNT;i++)assert PassData.available(t,i);
        assert !PassData.available(t,REWARD_COUNT);
    }
    private static void migration(){
        // A 0.6.x player may be anywhere in a rotated day, including at the old limit.
        for(int group=0;group<4;group++)for(int done=0;done<=SETS;done++){
            var t=new CompoundTag();
            int start=127;
            t.putInt("migration"+group,-1);
            t.putInt("sets"+group,done);
            t.putInt("start"+group,start);
            t.putInt("base"+group,base(group,(start+done)%SETS));
            t.putInt("n"+3*group,4);
            var prior=t.copy();
            PassData.migrateGroup(t,group);
            if(done<SETS){
                assert t.getInt("n"+3*group)==4;
                assert t.getInt("base"+group)==prior.getInt("base"+group);
            }else assert t.getInt("base"+group)>=1800 && t.getInt("n"+3*group)==0;
            var ids=new HashSet<Integer>();
            for(int i=0;i<done;i++)ids.add(base(group,(start+i)%SETS));
            for(int i=done;i<Seasons.limit(group);i++){
                t.putInt("sets"+group,i);
                PassData.resetGroup(t,group);
                int id=t.getInt("base"+group);
                assert id>=0 && id<MISSIONS.size() && ids.add(id):group+" / "+done+" / "+id;
            }
        }
    }
    private static void odds(){
        Random rng=new Random(21231);
        for(int c=0;c<Loot.TYPES.length;c++){
            for(int rank=0;rank<8;rank++){
                assert !Loot.POOLS.get(c).get(rank).isEmpty();
                var prize=Loot.select(c,rank,rng);
                assert Loot.rank(prize.item())==rank && !prize.title().isBlank();
            }
            var t=new CompoundTag();
            for(int i=0;i<10000;i++){
                int previous=t.getInt("miss"+c);
                int r=Loot.roll(t,c,Loot.weights(c,Loot.DEFAULT),10,rng);
                assert r>=2 || previous<9;
                assert t.getInt("miss"+c)==(r<2?previous+1:0);
            }
            assert t.getInt("total")==10000;
            assert Loot.roll(t,c,Loot.DEFAULT,1,rng)>=2;
        }
        for(int item:Loot.ALL) assert !Loot.name(item).isBlank();
    }
    private static void exchange(){
        for(int i=0;i<12;i++){
            var t=new CompoundTag();
            Shop.exchange(t,i);
            assert t.isEmpty();
            String key=i<6?"coins":"gems";
            t.putInt(key,Shop.COST[i]);
            Shop.exchange(t,i);
            assert t.getInt(key)==0 && t.getInt(i<6?"gems":"coins")==Shop.QUANTITY[i];
        }
    }
    private static void pets(){
        var w=new CompoundTag();
        var t=Pets.data(w);
        var rng=new Random(8);
        Pets.act(w,"labTree",0,0,1,rng);
        Pets.act(w,"labTree",0,0,1,rng);
        assert PetLab.points(t,0)==0 && t.getInt("branch0_0")==1;
        Pets.award(t,0);
        t.putInt("dust",15);
        Pets.act(w,"labFuse",0,0,1,rng);
        assert t.getInt("fusion0")==1 && t.getInt("copy0")==0;
        Pets.act(w,"labBreed",0,1,1,rng);
        Pets.act(w,"labBirth",0,0,100,rng);
        assert t.contains("birth");
        Pets.act(w,"labBirth",0,0,43201,rng);
        assert !t.contains("birth");
        Pets.act(w,"labJoin",0,1,1,rng);
        Pets.act(w,"labTrip",0,0,1,rng);
        Pets.act(w,"release",1,0,2,rng);
        assert Pets.owned(t,1) && PetLab.busy(t,1);
        Pets.act(w,"labCollect",0,0,7201,rng);
        Pets.act(w,"labCollect",0,0,7202,rng);
        assert !PetLab.busy(t,1) && w.getInt("coins")==500;
    }
}
