package fr.dylan59991.starling;

import net.minecraft.nbt.CompoundTag;
import java.util.ArrayList;
import java.util.Arrays;

final class UnifiedMarketChecks {
    static void run(){
        long now=3600*10;
        CompoundTag rules=new CompoundTag(),wallet=new CompoundTag();
        rules.putInt("count",1);
        rules.putInt("cost0",1500);
        rules.putString("name0","Solstice");
        rules.putInt("base0",2);
        Market m=new Market(rules,now);
        var state=new PassData.State(null,wallet);
        wallet.putInt("coins",50000);wallet.putInt("gems",20000);
        for(int i=1;i<=Market.ALL;i++)assert !m.list(wallet,i,"",-1,false,0).isEmpty():i;
        for(var p:m.all()){
            assert p.price()>0 && !p.name().isBlank() && !p.detail().isBlank();
            assert p.rank()>=0 && p.rank()<8 && p.icon()>=0;
        }
        assert m.list(wallet,15,"noel",-1,false,0).stream().anyMatch(p->p.id()==187);
        assert m.list(wallet,14,"",-1,false,0).size()==17;
        assert m.list(wallet,7,"",-1,false,0).stream().filter(p->p.kind()==Market.Kind.PET).count()==350;
        assert m.list(wallet,16,"",-1,false,0).size()==180;
        assert m.list(wallet,8,"Solstice",-1,false,0).size()==1;
        wallet.putIntArray("basket",new int[]{0,0,0,0,0,0,0,0,2});
        assert m.bill(wallet,now).gems()==360;
        m.update(wallet,"favorite",728);
        m.update(wallet,"favorite",1);
        assert Club.favorite(wallet,1) && Market.favorite(wallet,728) && !Market.favorite(wallet,696);
        for(int id:new int[]{10,187,117,165,165,191,560+30,260})m.update(wallet,"addCart",id);
        assert m.bill(wallet,now).size()==10;
        int cost=360+890+PetLab.price(60), coins=m.get(10).price()+500+3000+1000+PetGear.price(40);
        assert m.bill(wallet,now).coins()==coins && m.bill(wallet,now).gems()==cost;
        var drops=new ArrayList<Catalog.Prize>();
        var before=wallet.copy();
        String quote=Market.quote(wallet,rules,now);
        m.checkout(state,rules,quote,now+3600,drops::add,i->{});
        assert before.equals(wallet) && drops.isEmpty();
        rules.putBoolean("off12",true);
        m.checkout(state,rules,quote,now,drops::add,i->{});
        assert before.equals(wallet) && drops.isEmpty();
        rules.remove("off12");
        rules.putBoolean("stop17",true);
        m.checkout(state,rules,quote,now,drops::add,i->{});
        assert before.equals(wallet) && drops.isEmpty();
        rules.remove("stop17");
        rules.putBoolean("disabled0",true);
        m.checkout(state,rules,quote,now,drops::add,i->{});
        assert before.equals(wallet) && drops.isEmpty();
        rules.remove("disabled0");
        m.checkout(state,rules,quote,now,drops::add,i->{});
        assert wallet.getInt("coins")==50000-coins && wallet.getInt("gems")==20000-cost;
        assert drops.size()==4 && drops.stream().anyMatch(p->p.item()==105);
        assert Catalog.unlocked(wallet,17) && Pets.owned(Pets.data(wallet),60);
        assert PetGear.power(Pets.data(wallet),40)==1 && Loot.account(wallet).getInt("customKey0")==2;
        assert Pets.data(wallet).getInt("capacity")==130;
        assert wallet.getInt("points")== (cost-890)/10;
        assert wallet.getString("purchases").lines().count()==1;
        before=wallet.copy();
        m.checkout(state,rules,quote,now,drops::add,i->{});
        assert wallet.equals(before);
        m.update(wallet,"addCart",187);
        m.update(wallet,"addCart",260);
        before=wallet.copy();
        m.checkout(state,rules,Market.quote(wallet,rules,now),now,drops::add,i->{});
        assert before.equals(wallet) && drops.size()==4;
        Shop.clear(wallet);
        m.update(wallet,"addTen",150);
        assert Market.basket(wallet)[150]==10;
        m.update(wallet,"addTen",117);
        assert Market.basket(wallet)[117]==1;
        Shop.clear(wallet);
        var tomorrow=new Market(rules,now+Catalog.DAY);
        assert m.get(10).price()!=tomorrow.get(10).price();
        for(int i=10;i<15;i++){
            var prize=m.get(i).prizes().get(0);
            assert m.get(i).price()<m.original(m.get(prize.item()-2))*prize.amount();
        }
        for(int i=0;i<70;i++)m.update(wallet,"addCart",16);
        assert Arrays.stream(Market.basket(wallet)).sum()==64;
        before=wallet.copy();
        m.checkout(state,rules,Market.quote(wallet,rules,now),now,drops::add,i->{throw new AssertionError();});
        assert wallet.equals(before);
        System.out.println("OK: "+m.all().size()+" offers, mixed cart, migration, custom keys, simultaneous ownership checks and duplicate checkout.");
    }
}
