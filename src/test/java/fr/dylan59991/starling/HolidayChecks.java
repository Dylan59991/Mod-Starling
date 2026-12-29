package fr.dylan59991.starling;

import net.minecraft.nbt.CompoundTag;
import java.util.*;
import static fr.dylan59991.starling.Pets.*;
import static fr.dylan59991.starling.Bestiary.*;

final class HolidayChecks {
    private final CompoundTag wallet=new CompoundTag();
    private final CompoundTag pets=data(wallet);
    private final Random rng=new Random(937);
    private long time=200;

    static void run() {
        var test=new HolidayChecks();
        test.eggs();
        test.shop();
        test.pass();
        System.out.println("OK: 100 seasonal pets, 120 accessories, themed pools, shop, gear, pass and duplicates.");
    }

    private void act(String action,int id,int option) {
        Pets.act(wallet,action,id,option,time,rng);
    }

    private void eggs() {
        assert COUNT==350 && POOLS.length==14;
        wallet.putInt("coins",1000);
        act("holidayEgg",5,0);
        act("holidayEgg",8,0);
        act("incubate",0,8);
        assert wallet.getInt("coins")==1000 && !pets.contains("timer0");
        for(int theme=6;theme<=7;theme++) {
            for(int i=0;i<COUNT;i++) {
                int first=theme==6?150:200;
                assert inPool(i,theme+4)==(i>=first && i<first+50);
                if(i>=150) for(int p=0;p<10;p++) assert !inPool(i,p);
            }
            act("holidayEgg",theme,0);
            assert pets.getInt("egg"+theme)==1;
            act("incubate",0,theme);
            assert pets.getInt("egg"+theme)==0 && pets.getLong("timer0")==time+HATCH;
            time+=HATCH;
            pets.putInt("capacity",ownedCount(pets));
            act("hatch",0,0);
            assert pets.contains("timer0");
            pets.putInt("capacity",120);
            act("hatch",0,0);
            int id=pets.getIntArray("last")[0];
            assert owned(pets,id) && element(id)==theme;
        }
        assert wallet.getInt("coins")==0;
        act("holidayEgg",7,0);
        assert pets.getInt("egg7")==0;
        for(int i=0;i<COUNT;i++) pets.putInt("xp"+i,0);
        wallet.putInt("coins",23000);
        for(int i=0;i<24;i++) act("shop",7,0);
        assert pets.getInt("capacity")==350 && wallet.getInt("coins")==0;
        pets.putInt("egg6",1);
        act("incubate",0,6);
        time+=HATCH;
        act("hatch",0,0);
        assert !pets.contains("timer0") && pets.getInt("dust")==5;
    }

    private void shop() {
        assert PetGear.SIZE==180;
        act("holidayGear",60,0);
        assert PetGear.power(pets,60)==0;
        wallet.putInt("coins",48000);
        act("holidayGear",59,0);
        act("holidayGear",180,0);
        assert wallet.getInt("coins")==48000;
        var names=new HashSet<String>();
        for(int p=60;p<180;p++) {
            int theme=p<120?6:7;
            int id=p<120?150:249;
            assert PetGear.set(p)==theme && names.add(PetGear.name(p));
            act("holidayGear",p,0);
            act("holidayGear",p,0);
            assert PetGear.power(pets,p)==1 && wallet.getInt("coins")==400*(179-p);
            act("equip",id,p);
            assert PetGear.owner(pets,p)==id && PetGear.worn(pets,id,PetGear.slot(p))==p;
        }
        for(int id:new int[]{150,249}) {
            int theme=id==150?6:7;
            assert PetGear.pieces(pets,id,theme)==5;
            assert PetGear.bonus(pets,id,theme==6?1:2,100)==118;
            assert PetGear.bonus(pets,id,3,100)==129;
            for(int i=0;i<5;i++) {
                int piece=PetGear.worn(pets,id,i);
                act("remove",id,piece);
                assert PetGear.owner(pets,piece)==-1;
            }
        }
        act("upgrade",249,179);
        Holiday.deliver(wallet,new Catalog.Prize(225,1));
        assert pets.getInt("dust")==10 && PetGear.power(pets,179)==2;
    }

    private void pass() {
        var account=new CompoundTag();
        var inventory=data(account);
        var pieces=new HashSet<Integer>();
        for(int track=0;track<3;track++) {
            int length=track==2?15:10;
            for(int section=0;section<10;section++) {
                int first=100*track+length*section;
                int[] eggs=new int[2], gear=new int[2];
                for(int id=first;id<first+length;id++) for(var prize:Catalog.bundle(id)) {
                    int item=prize.item();
                    if(item<104 || item>=226) continue;
                    Holiday.deliver(account,prize);
                    if(item<106) {
                        eggs[item-104]++;
                        assert prize.amount()==track+1 && prize.title().contains(ELEMENT[item-98]);
                    } else {
                        int p=Holiday.piece(item);
                        assert pieces.add(p) && prize.amount()==1 && prize.title().contains(PetGear.name(p));
                        assert PetGear.power(inventory,p)==1;
                        gear[PetGear.set(p)-6]++;
                    }
                }
                assert eggs[0]==1 && eggs[1]==1 && gear[0]==2 && gear[1]==2;
            }
        }
        assert inventory.getInt("egg6")==60 && inventory.getInt("egg7")==60 && pieces.size()==120;
    }
}
