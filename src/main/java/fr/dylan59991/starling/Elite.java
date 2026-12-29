package fr.dylan59991.starling;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import static fr.dylan59991.starling.Catalog.*;

/** Three independent lanes per rank. Each success advances its own lane by three. */
final class Elite {
    static final String[] RANKS={"Bronze","Argent","Or","Élite","Légendaire"};
    static final int GENERATOR=15, BOSS=16, SHADOW=17;
    static final int COUNT=500;
    record Challenge(int id,int type,int target,int xp,String title,int icon) {}

    static Challenge get(int id) {
        if(id<0 || id>=COUNT) throw new IllegalArgumentException();
        int rank=id/100, step=id%100;
        int type=(step+rank*3)%18;
        if(rank==2 && step<3) type=GENERATOR+step;
        int scale=1+rank+step/18;
        int xp=1000+rank*500+step*50;
        if(type<GENERATOR) {
            var goal=Goal.values()[type];
            int n=goal.count*scale+step;
            return new Challenge(id,type,n,xp,goal.text.formatted(n),goal.icon);
        }
        int n=switch(type) {
            case GENERATOR -> 3+rank+step/18;
            case BOSS -> scale;
            default -> 1+step/18;
        };
        String title=switch(type) {
            case GENERATOR -> "Détruire "+n+" générateurs de donjon";
            case BOSS -> "Vaincre "+n+" boss (Wither ou dragon)";
            default -> "Éliminer "+n+" gardien(s) Warden";
        };
        return new Challenge(id,type,n,type==SHADOW?5000:type==BOSS?xp+450:xp,title,type==GENERATOR?31:94);
    }

    static int active(CompoundTag t,int rank,int lane) {
        int step=lane+3*t.getInt("lane"+(rank*3+lane));
        return step>=100?-1:rank*100+step;
    }

    static void progress(CompoundTag t,int type,int amount) {
        for(int r=0;r<5;r++) for(int lane=0;lane<3;lane++) {
            int id=active(t,r,lane);
            if(id<0) continue;
            Challenge c=get(id);
            if(c.type==type) t.putInt("elite"+id,Math.min(c.target,t.getInt("elite"+id)+amount));
        }
    }

    static String claim(PassData.State state,ServerPlayer p,int id) {
        var t=state.tag();
        if(id<0 || id>=COUNT) return "Défi inconnu";
        int rank=id/100, lane=id%100%3;
        Challenge c=get(id);
        if(active(t,rank,lane)!=id || t.getInt("elite"+id)<c.target) return "Défi indisponible";
        String key="lane"+(rank*3+lane);
        t.putInt(key,t.getInt(key)+1);
        t.putInt("won"+rank,t.getInt("won"+rank)+1);
        t.remove("elite"+id);
        int xp=boost(t,c.xp);
        state.earn(xp,lane==1?20:0);
        if(lane==0) t.putInt("coins",t.getInt("coins")+50);
        if(lane==2) Rewards.deliver(p,state,new Prize(78,1));
        return "Défi validé • +"+xp+" XP";
    }

    static String milestone(PassData.State state,ServerPlayer p,int id) {
        var t=state.tag();
        if(id<0 || id>=25 || t.getBoolean("chest"+id) || t.getInt("won"+id/5)<(id%5+1)*20)
            return "Coffre verrouillé ou déjà reçu";
        t.putBoolean("chest"+id,true);
        Rewards.deliver(p,state,new Prize(0,1));
        state.earn(0,50);
        return "Coffre et 50 cristaux reçus";
    }
}
