package fr.dylan59991.starling;

import net.minecraft.nbt.CompoundTag;
import java.util.Comparator;
import java.util.List;
import static fr.dylan59991.starling.Market.*;

final class MarketFilters {
    static final String[] RANKS={"Commun","Peu commun","Rare","Épique","Légendaire","Mythique","Divin","Astral"};
    static final String[] SORTS={"Popularité","Prix croissant","Prix décroissant","Nom","Prochaine offre","Remise ↓"};
    static final int LIMIT=50000;
    int mask,min,max=LIMIT,sort;
    boolean stock=true,promo,physical,rows;

    List<Product> select(Market market,CompoundTag state,String query,boolean stars,long now){
        var list=market.list(state,ALL,query,-1,stars,0);
        var rules=state.getCompound("studio");
        list.removeIf(p->physical && !FlashSales.physical(p.id())
                || mask!=0 && (mask & 1<<p.rank())==0
                || p.price()<min || max<LIMIT && p.price()>max
                || stock && !available(p,state,rules)
                || promo && market.rate(p.id())==0);
        var sales=state.getCompound("sales");
        Comparator<Product> byPrice=Comparator.comparingInt(Product::price);
        list.sort(switch(sort){
            case 1 -> Comparator.comparing(Product::coins).thenComparing(byPrice);
            case 2 -> Comparator.comparing(Product::coins).thenComparing(byPrice.reversed());
            case 3 -> Comparator.comparing(p->MarketSearch.normalize(p.name()));
            case 5 -> Comparator.<Product>comparingInt(p->market.rate(p.id())).reversed();
            case 4 -> Comparator.comparingInt(p->FlashSales.hoursUntil(p.id(),now));
            default -> Comparator.<Product>comparingLong(p->sales.getLong(""+p.id())).reversed()
                    .thenComparingInt(p->p.id()>=950 && p.id()<960?p.id():1000+p.id());
        });
        return list;
    }
}
