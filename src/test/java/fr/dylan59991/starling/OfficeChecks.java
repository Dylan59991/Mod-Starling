package fr.dylan59991.starling;

import net.minecraft.nbt.CompoundTag;
import java.nio.file.Files;
import java.util.ArrayList;
import static fr.dylan59991.starling.MarketOffice.*;

final class OfficeChecks {
    private static CompoundTag view(CompoundTag root){
        var rules=new CompoundTag();
        rules.put(KEY,root.getCompound(KEY).copy());
        return rules;
    }
    private static CompoundTag wallet(){
        var t=new CompoundTag();
        t.putInt("gems",20000);
        return t;
    }
    static void run(){
        long now=3600*400L+70;
        assert PremiumGoods.daily(DAY-1)==PremiumGoods.daily(0);
        assert PremiumGoods.daily(DAY)!=PremiumGoods.daily(0);
        assert PremiumGoods.daily(6*DAY)==PremiumGoods.daily(0);
        var root=new CompoundTag();
        var data=new PassData(root);
        var base=new Market(view(root),now);
        assert stock(root.getCompound(KEY),930)==-1 && base.get(930).price()==4990;
        edit(root,base,"stock",930,"-2",now);
        edit(root,base,"rate",930,"100,10",now);
        edit(root,base,"stock",9999,"4",now);
        assert !root.contains(KEY);
        assert edit(root,base,"stock",930,"1",now).startsWith("OK");
        assert edit(root,base,"rate",930,"20,15",now).startsWith("OK");
        var office=root.getCompound(KEY);
        assert rate(office,930,now)==20 && until(office,930,now)==now+900;
        assert rate(office,930,now+900)==0;
        var rules=view(root);
        var market=new Market(rules,now);
        assert market.get(930).price()==3992 && market.original(market.get(930))==4990;
        var a=wallet();var b=wallet();
        var first=new PassData.State(data,a);
        var second=new PassData.State(data,b);
        for(var t:new CompoundTag[]{a,b}){
            market.update(t,"addTen",930);
            assert Market.basket(t)[930]==0;
            market.update(t,"addCart",930);
            assert Market.basket(t)[930]==1;
        }
        var deliveries=new ArrayList<Integer>();
        var quoteA=Market.quote(a,rules,now);
        var quoteB=Market.quote(b,rules,now);
        market.checkout(first,rules,quoteA,now+901,p->{},deliveries::add);
        assert a.getInt("gems")==20000 && stock(office,930)==1 && deliveries.isEmpty();
        a.putInt("gems",50);
        market.checkout(first,rules,quoteA,now,p->{},deliveries::add);
        assert a.getInt("gems")==50 && stock(office,930)==1;
        a.putInt("gems",20000);
        market.checkout(first,rules,quoteA,now,p->{},deliveries::add);
        assert a.getInt("gems")==16008 && stock(office,930)==0 && deliveries.equals(java.util.List.of(930));
        market.checkout(second,rules,quoteB,now,p->{},deliveries::add);
        assert b.getInt("gems")==20000 && deliveries.size()==1;
        var refreshed=view(root);
        var live=new Market(refreshed,now);
        live.checkout(second,refreshed,Market.quote(b,refreshed,now),now,p->{},deliveries::add);
        assert b.getInt("gems")==20000 && deliveries.size()==1;
        assert !Market.available(live.get(930),b,refreshed);
        assert popular(live,root.getCompound("marketSales")).get(0).id()==930;
        edit(root,base,"stock",930,"-1",now);
        assert stock(office,930)==-1;
        edit(root,base,"rate",930,"35,30",now+500);
        assert rate(office,930,now+450)==20 && rate(office,930,now+501)==35;
        edit(root,base,"rate",930,"-1,0",now+600);
        assert rate(office,930,now+599)==35 && rate(office,930,now+600)==0;
        edit(root,base,"rate",940,"0,0",now);
        assert new Market(view(root),now).get(940).price()==19900;
        var filters=new MarketFilters();
        filters.sort=5;filters.promo=true;
        var hits=filters.select(market,a,"",false,now);
        for(int i=1;i<hits.size();i++)assert market.rate(hits.get(i).id())<=market.rate(hits.get(i-1).id());
        assert edit(root,base,"plan",930,"0,3",now).startsWith("OK");
        assert !edit(root,base,"plan",931,(now+HOUR)+",2",now).startsWith("OK");
        assert edit(root,base,"plan",931,(now+3*HOUR)+",1",now).startsWith("OK");
        assert featured(office,now)==930 && featured(office,now+3*HOUR)==931 && featured(office,now+4*HOUR)==-1;
        edit(root,base,"cancel",930,""+now,now);
        assert featured(office,now)==-1;
        assert FlashSales.reminder(b,rules,now+600).isEmpty();
        b.putBoolean("remind",true);
        assert FlashSales.reminder(b,rules,now+599).isEmpty();
        assert FlashSales.reminder(b,rules,now+600).contains("Ailes du Néant");
        assert FlashSales.reminder(b,rules,now+620).isEmpty();
        assert !FlashSales.reminder(b,rules,(now/HOUR+1)*HOUR-300).isEmpty();
        try{
            var folder=Files.createTempDirectory("market-check");
            MarketJournal.append(folder,now,"demo","checkout","#3; \"test\"\n",75,200,70,199);
            var exported=MarketJournal.export(folder,now);
            var lines=Files.readAllLines(exported);
            assert lines.size()==2 && lines.get(1).contains("\"#3; \"\"test\"\" \";5;1;70;199");
            Files.delete(exported);Files.delete(folder.resolve("journal.csv"));Files.delete(folder);
        }catch(java.io.IOException e){throw new AssertionError(e);}
        System.out.println("OK: shared stock, last unit race, stale quote, sale history, timed reminders, ranking, schedule, CSV.");
    }
}
