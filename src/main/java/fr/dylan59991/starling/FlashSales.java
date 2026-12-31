package fr.dylan59991.starling;

import java.util.*;
import net.minecraft.nbt.CompoundTag;

/** Every Starling item has one stable offer in this schedule, including physical keys and currency items. */
final class FlashSales {
    static final int BATCH=5;
    static final List<Integer> ITEMS;
    private static final Map<Integer,Integer> ORDER=new HashMap<>();
    static final int[] DISCOUNT={50,40,35,60,45};
    static {
        List<Integer> ids=new ArrayList<>();
        for(int i=0;i<Catalog.ITEMS.length;i++)ids.add(900+i);
        for(int i=0;i<Catalog.STARLING_ITEMS.length;i++)ids.add(30+i);
        for(int i=0;i<Loot.TYPES.length;i++)ids.add(913+i);
        for(int i=0;i<150;i++)ids.add(750+i);
        ITEMS=List.copyOf(ids);
        for(int i=0;i<ids.size();i++)ORDER.put(ids.get(i),i);
    }

    static int giftId(int i){return i==1?815:i==4?816:i;}
    static boolean physical(int id){return ORDER.containsKey(id);}
    static int start(long now){return Math.floorMod(now/3600*BATCH,ITEMS.size());}
    static int hoursUntil(int id,long now){
        return Math.floorMod(ORDER.get(id)-start(now),ITEMS.size())/BATCH;
    }
    static int discount(int id,long now){
        if(id==Shop.flash(now))return 25;
        if(id>=10 && id<15)return Market.sale(id-10,now);
        if(id>=940 && id<945)return DISCOUNT[Math.floorMod(id-940+now/3600,5)];
        if(!physical(id))return 0;
        int slot=Math.floorMod(ORDER.get(id)-start(now),ITEMS.size());
        return slot<BATCH?DISCOUNT[slot]:0;
    }
    static int price(int id,int base,long now){
        return Math.max(1,(base*(100-discount(id,now))+50)/100);
    }
    static int keyType(int item){
        if(item==Loot.BIRTHDAY_KEY || item==Loot.BIRTHDAY_TOKEN)return Loot.BIRTHDAY;
        return item>=226 && item<250?(item-226)%12:-1;
    }
    static String alert(CompoundTag t,long now){
        for(int i=0;i<BATCH;i++){
            int id=ITEMS.get((start(now)+i)%ITEMS.size());
            if(Market.favorite(t,id)){
                var p=new Market(new CompoundTag(),now).get(id);
                return p.name()+" • −"+discount(id,now)+" % • "+p.price()+p.unit();
            }
        }
        return "";
    }
}
