package fr.dylan59991.starling;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import static fr.dylan59991.starling.Catalog.*;

final class MarketSearch {
    record Hit(int row,int level,Prize prize,String text) {}
    static String normalize(String s) {
        return Normalizer.normalize(s.toLowerCase(Locale.ROOT).replace("œ","oe"),Normalizer.Form.NFD)
                .replaceAll("\\p{M}","").strip();
    }
    private static final class Index {
        static final List<Hit> PRIZES=build(new net.minecraft.nbt.CompoundTag());
        private static List<Hit> build(net.minecraft.nbt.CompoundTag rules) {
            List<Hit> out=new ArrayList<>();
            for(int r=0;r<TRACKS.length;r++) for(int n=1;n<=trackLength(r);n++)
                for(Prize p:Studio.rewards(rules,TRACK_START[r]+n-1))
                    out.add(new Hit(r,n,p,normalize(Loot.name(p.item())+" "+TRACKS[r]+" "+n)));
            return List.copyOf(out);
        }
    }
    static List<Hit> rewards(String query,int row) {
        return rewards(query,row,new net.minecraft.nbt.CompoundTag());
    }
    static List<Hit> rewards(String query,int row,net.minecraft.nbt.CompoundTag rules) {
        String q=normalize(query);
        var source=rules.getAllKeys().stream().anyMatch(k->k.startsWith("r") && !k.equals("rev"))?Index.build(rules):Index.PRIZES;
        return source.stream().filter(h->(row<0 || h.row==row) && h.text.contains(q)).toList();
    }
    static List<Integer> offers(String query) {
        String q=normalize(query);
        var out=new ArrayList<Integer>();
        for(int i=0;i<Shop.OFFERS.length;i++) {
            var o=Shop.OFFERS[i];
            if(normalize(o.name()).contains(q) || java.util.Arrays.stream(o.items()).anyMatch(p->normalize(p.title()).contains(q))) out.add(i);
        }
        return out;
    }
}
