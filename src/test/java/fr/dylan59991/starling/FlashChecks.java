package fr.dylan59991.starling;

import net.minecraft.nbt.CompoundTag;
import java.util.*;

final class FlashChecks {
    static void run(){
        var rules=new CompoundTag();
        var wallet=new CompoundTag();
        var data=new PassData(new CompoundTag());
        var state=new PassData.State(data,wallet);
        long now=3600L*226*5; // Both rotations start at their first slot.
        var m=new Market(rules,now);
        assert m.all().size()==850;
        var physical=new HashSet<Integer>();
        var seen=new HashSet<Integer>();
        for(int id:FlashSales.ITEMS){
            var product=m.get(id);
            assert product.prizes().size()==1;
            assert physical.add(product.prizes().get(0).item());
        }
        assert physical.size()==226 && physical.containsAll(List.of(815,816,817));
        assert !physical.contains(1) && !physical.contains(4);
        for(int hour=0;hour<226;hour++){
            long start=now+hour*3600L;
            int active=0;
            for(int id:FlashSales.ITEMS){
                int eta=FlashSales.hoursUntil(id,start);
                assert eta>=0 && eta<=45;
                assert FlashSales.discount(id,start+eta*3600)>0;
                if(FlashSales.discount(id,start)>0){
                    active++;
                    if(hour<46)seen.add(id);
                }
            }
            assert active==5;
        }
        assert seen.size()==226;
        var f=new MarketFilters();
        f.physical=true;
        f.sort=4;
        assert f.select(m,wallet,"",false,now).size()==226;
        assert f.select(m,wallet,"anniversaire",false,now).size()==1;
        f.promo=true;
        var active=f.select(m,wallet,"",false,now);
        assert active.size()==5;
        for(var p:active)assert p.price()<m.original(p);
        f.physical=false;f.sort=1;f.min=1000;f.max=20000;f.mask=(1<<3)|(1<<4);
        var selected=f.select(m,wallet,"",false,now);
        assert !selected.isEmpty();
        for(var p:selected){
            assert p.price()>=1000 && p.price()<=20000 && (p.rank()==3 || p.rank()==4);
            assert FlashSales.discount(p.id(),now)>0;
        }
        for(int i=930;i<938;i++)assert m.get(i).tab()==Market.PREMIUM_PAGE;
        assert m.get(940).price()==9950 && m.get(943).price()==1000;
        wallet.putInt("gems",50000);wallet.putInt("coins",50000);
        for(int i:new int[]{930,936,940,925,900})m.update(wallet,"addCart",i);
        var receipt=Market.quote(wallet,rules,now);
        var rewards=new ArrayList<Catalog.Prize>();
        var goods=new ArrayList<Integer>();
        var before=wallet.copy();
        rules.putBoolean("off12",true);
        m.checkout(state,rules,receipt,now,rewards::add,goods::add);
        assert wallet.equals(before) && rewards.isEmpty() && goods.isEmpty();
        rules.remove("off12");
        new Market(rules,now+3600).checkout(state,rules,receipt,now+3600,rewards::add,goods::add);
        assert wallet.equals(before) && rewards.isEmpty();
        m.checkout(state,rules,receipt,now,rewards::add,goods::add);
        assert goods.equals(List.of(930,940)) && rewards.size()==3;
        assert rewards.contains(new Catalog.Prize(Loot.virtual(6),10));
        assert wallet.getInt("gems")==50000-4990-4490;
        assert wallet.getInt("coins")==50000-9950-2100-100;
        wallet.put("sales",data.root.getCompound("marketSales"));
        assert new MarketFilters().select(m,wallet,"",false,now).get(0).id()==900;
        m.update(wallet,"favorite",900);wallet.putBoolean("alerts",true);
        assert Club.alert(wallet,now).contains(m.get(900).name());
        assert Club.alert(wallet,now+3600).isEmpty();
        System.out.println("OK: 850 offers, 226 distinct physical items, full hourly cycle, filters, pricing, mixed delivery and disabled keys.");
    }
}
