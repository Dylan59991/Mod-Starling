package fr.dylan59991.starling;

import net.minecraft.nbt.CompoundTag;
import java.util.*;
import static fr.dylan59991.starling.Pets.*;
import static fr.dylan59991.starling.Bestiary.*;

final class PetChecks {
    private final CompoundTag wallet=new CompoundTag();
    private final CompoundTag t=data(wallet);
    private final Random rng=new Random(3001);
    private long now=100;

    private void doIt(String action,int id,int option) { act(wallet,action,id,option,now,rng); }

    static void run() {
        var c=new PetChecks();
        c.pools();
        c.pass();
        c.eggStocks();
        c.actions();
        c.equipment();
        HolidayChecks.run();
        System.out.println("OK: 350 pets, 14 pools, 10 virtual egg stocks, migration, 70 permanent egg rewards, travel, hatching, release, evolution, gear.");
    }

    private void pools() {
        assert Arrays.stream(ODDS).sum()==100;
        Set<String> names=new HashSet<>();
        for(int i=0;i<COUNT;i++) {
            assert names.add(name(i)) : name(i);
            assert PetChecks.class.getResource("/assets/starling/textures/gui/"+PetArt.portraitPath(i)+".png")!=null;
        }
        for(int p=0;p<POOLS.length;p++) {
            Set<Integer> ids=new HashSet<>();
            for(int r=0;r<6;r++) {
                assert POOLS[p][r].length>0;
                for(int id:POOLS[p][r]) assert rarity(id)==r && ids.add(id);
            }
            for(int i=0;i<COUNT;i++) assert ids.contains(i)==inPool(i,p);
            for(int i=0;i<500;i++) assert ids.contains(draw(p,rng));
        }
    }

    private void pass() {
        int count=0;
        for(int i=0;i<350;i+=5) {
            int before=count;
            for(int j=i;j<i+5;j++) for(var prize:Catalog.bundle(j)) if(prize.item()>=98 && prize.item()<104) {
                assert prize.item()<104 && prize.amount()==(i<100?1:i<200?2:3);
                assert prize.title().startsWith("Œuf");
                count++;
            }
            assert count==before+1;
        }
        assert count==70;
    }

    private void eggStocks() {
        var old=new CompoundTag();
        var pets=new CompoundTag();
        old.put("pets",pets);
        pets.putInt("keys",13);
        pets.putInt("egg0",2);
        pets.putInt("egg7",1);
        Loot.account(old).putInt("key8",5);
        data(old);
        assert !pets.contains("keys") && pets.getInt("egg0")==5;
        for(int i=1;i<6;i++) assert pets.getInt("egg"+i)==2;
        assert pets.getInt("egg6")==0 && pets.getInt("egg7")==1;
        var migrated=old.copy();
        data(old);
        assert old.equals(migrated) && Loot.account(old).getInt("key8")==5;

        var state=new PassData.State(null,old);
        for(int item:new int[]{810,811,813}) {
            assert Loot.name(item).startsWith("Œuf");
            CrateItems.deliver(null,state,new Catalog.Prize(item,2));
        }
        assert pets.getInt("egg8")==2 && pets.getInt("egg9")==2 && pets.getInt("egg5")==4;
        assert !pets.contains("keys") && Loot.account(old).getInt("key8")==5;

        for(int egg=0;egg<ELEMENT.length;egg++) {
            var account=new CompoundTag();
            var bag=data(account);
            for(int i=0;i<ELEMENT.length;i++) bag.putInt("egg"+i,i==egg?0:20);
            var before=account.copy();
            act(account,"open",egg,1,now,rng);
            assert account.equals(before);
            bag.putInt("egg"+egg,9);
            before=account.copy();
            act(account,"open",egg,10,now,rng);
            assert account.equals(before);
            bag.putInt("egg"+egg,0);
            if(egg<8) Holiday.deliver(account,new Catalog.Prize(98+egg,11));
            else {
                account.putInt("coins",9900);
                for(int i=0;i<11;i++) act(account,"labEgg",egg,egg,now,rng);
            }
            bag.putInt("capacity",ownedCount(bag));
            before=account.copy();
            act(account,"open",egg,1,now,rng);
            assert account.equals(before);
            bag.putInt("capacity",120);
            int remaining=11;
            for(int count:new int[]{1,10}) {
                act(account,"open",egg,count,now,rng);
                assert bag.getInt("lastEgg")==egg && bag.getIntArray("last").length==count;
                for(int id:bag.getIntArray("last")) assert element(id)==egg && owned(bag,id);
                remaining-=count;
                for(int i=0;i<ELEMENT.length;i++) assert bag.getInt("egg"+i)==(i==egg?remaining:20);
            }
            before=account.copy();
            act(account,"open",egg,10,now,rng);
            act(account,"incubate",0,egg,now,rng);
            assert account.equals(before);
        }
    }

    private void actions() {
        assert ownedCount(t)==4 && !t.contains("keys");
        t.putInt("egg0",12);
        var before=wallet.copy();
        doIt("open",ELEMENT.length,1); doIt("open",2,9); doIt("open",-1,10); doIt("open",0,0);
        assert wallet.equals(before);
        doIt("open",0,10);
        assert t.getInt("egg0")==2 && t.getIntArray("last").length==10;
        doIt("open",0,10);
        assert t.getInt("egg0")==2 && t.getInt("draw")==1;
        doIt("incubate",1,0); assert !t.contains("timer1");
        doIt("incubate",0,0); doIt("incubate",0,0); doIt("hatch",0,0);
        assert t.getInt("egg0")==1 && t.getInt("draw")==1;
        wallet.putInt("gems",600);
        doIt("unlock",1,0); doIt("unlock",1,0); doIt("speed",0,0);
        doIt("hatch",0,0); doIt("hatch",0,0);
        assert t.getInt("draw")==2 && element(t.getIntArray("last")[0])==0 && wallet.getInt("gems")==0;
        doIt("incubate",1,2); now+=HATCH; doIt("hatch",1,0);
        assert t.getInt("draw")==3;
        doIt("collection",0,0); doIt("collection",0,0);
        assert wallet.getInt("gems")==50;
        doIt("summon",0,0); assert t.getInt("active")==0;
        doIt("travel",0,0); doIt("release",0,0); doIt("return",0,0);
        assert t.getInt("away")==0 && t.getInt("active")==-1 && owned(t,0);
        now+=300; doIt("return",0,0); doIt("return",0,0);
        assert wallet.getInt("coins")==100 && t.getInt("egg0")==2;
        doIt("shop",6,0); assert !t.contains("keys") && wallet.getInt("coins")==100;
        doIt("shop",8,0);
        train(t,0,500); t.putInt("dust",100);
        doIt("evolve",0,0); doIt("skill",0,1); doIt("skill",0,2);
        assert stage(t,0)==2 && skill(t,0,1)==1 && skill(t,0,2)==0;
    }

    private void equipment() {
        int speed=stat(t,0,3);
        for(int i=0;i<4;i++) doIt("equip",0,i);
        assert PetGear.pieces(t,0,0)==4 && stat(t,0,3)>speed;
        doIt("equip",1,0); assert PetGear.owner(t,0)==0;
        doIt("upgrade",0,0); assert PetGear.power(t,0)==2;
        doIt("remove",0,0); assert PetGear.owner(t,0)==-1;
        doIt("release",0,0);
        assert !owned(t,0) && t.getBoolean("paid0") && PetGear.owner(t,1)==-1;
        var copy=t.copy();
        doIt("equip",1,149);doIt("purchase",1,180);doIt("upgrade",1,-1);
        assert t.equals(copy);
    }
}
