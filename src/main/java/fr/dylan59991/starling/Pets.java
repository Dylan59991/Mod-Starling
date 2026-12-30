package fr.dylan59991.starling;

import net.minecraft.nbt.CompoundTag;
import java.util.*;
import java.util.random.RandomGenerator;
import static fr.dylan59991.starling.Bestiary.*;

/** All mutations happen on the server thread. A companion belongs to the player, not the season. */
final class Pets {
    static final String[] ELEMENT={"Feu","Glace","Nature","Ombre","Lumière","Astral","Halloween","Noël","Brillant","Stellaire"};
    static final String[] RARITY={"Commun","Peu commun","Rare","Épique","Légendaire","Mythique"};
    static final String[] MODE={"Défensif","Offensif","Passif"};
    static final String[] SKILLS={"Impact","Instinct","Égide","Étoile filante"};
    static final String[] ROUTES={"Clairière","Mines de cristal","Ruines royales"};
    static final int[] ODDS={41,25,17,10,5,2};
    static final int[] TRAVEL={300,1800,7200};
    static final int FESTIVE_EGG_PRICE=500;
    static final int HATCH=3*3600;

    static int eggPrice(int egg) {
        return egg<6?200:egg<8?FESTIVE_EGG_PRICE:900;
    }

    static CompoundTag data(CompoundTag wallet) {
        if(!wallet.contains("pets")) {
            var t=new CompoundTag();
            t.putInt("capacity",120);
            t.putInt("active",-1);
            t.putInt("away",-1);
            t.putBoolean("slot0",true);
            for(int i=0;i<6;i++) t.putInt("egg"+i,i<2?4:3);
            for(int i=0;i<14;i++) t.putInt("power"+i,1);
            for(int i=0;i<4;i++) award(t,i);
            wallet.put("pets",t);
        }
        var pets=wallet.getCompound("pets");
        // Pre-0.7.3 balances migrate once, without granting seasonal eggs.
        if(pets.contains("keys")) {
            int keys=Math.max(0,pets.getInt("keys"));
            for(int i=0;i<6;i++) add(pets,"egg"+i,keys/6+(i<keys%6?1:0));
            pets.remove("keys");
        }
        return pets;
    }

    static void add(CompoundTag t,String key,int n) {
        t.putInt(key,t.getInt(key)+n);
    }

    static boolean pay(CompoundTag t,String key,int cost) {
        if(cost<0 || t.getInt(key)<cost) return false;
        add(t,key,-cost);
        return true;
    }

    static boolean owned(CompoundTag t,int id) {
        return id>=0 && id<COUNT && t.contains("xp"+id);
    }

    static int ownedCount(CompoundTag t) {
        int n=0;
        for(int i=0;i<COUNT;i++) if(owned(t,i)) n++;
        return n;
    }

    static int level(CompoundTag t,int id) { return 1+t.getInt("xp"+id)/100; }
    static int stage(CompoundTag t,int id) { return 1+t.getInt("stage"+id); }
    static int skill(CompoundTag t,int id,int slot) { return t.getInt("skill"+id+"_"+slot); }
    static int stat(CompoundTag t,int id,int slot) {
        int base=level(t,id)+stage(t,id)*4+rarity(id)*2;
        int value=switch(slot) {
            case 0 -> 60+base*4;
            case 1 -> 10+base+skill(t,id,0)*5;
            case 2 -> 5+base/2+skill(t,id,2)*4;
            case 3 -> 30+base/2+skill(t,id,1)*4;
            default -> 12+base+skill(t,id,3)*10;
        };
        return PetLab.stat(t,id,slot,PetGear.bonus(t,id,slot,value));
    }

    static void train(CompoundTag t,int id,int xp) {
        if(owned(t,id)) t.putInt("xp"+id,Math.min(9900,t.getInt("xp"+id)+xp));
    }

    static void award(CompoundTag t,int id) {
        if(owned(t,id)) {
            add(t,"copy"+id,1);
            train(t,id,100);
            add(t,"dust",5);
        } else {
            t.putInt("capacity",Math.max(t.getInt("capacity"),ownedCount(t)+1));
            t.putBoolean("seen"+id,true);
            t.putInt("xp"+id,0);
        }
    }

    // Every rarity has at least one candidate in every pool. No client-supplied result.
    static int draw(int pool,RandomGenerator rng) {
        int roll=rng.nextInt(100), rank=0;
        while(roll>=ODDS[rank]) roll-=ODDS[rank++];
        int[] choices=POOLS[pool][rank];
        return choices[rng.nextInt(choices.length)];
    }

    private static String reveal(CompoundTag wallet,CompoundTag t,int egg,int count,RandomGenerator rng,boolean track) {
        if(track) {
            PassData.advance(wallet,"petHatch",count);
            if(egg==6 || egg==7) PassData.advance(wallet,egg==6?"hEgg":"xEgg",count);
        }
        t.putInt("lastEgg",egg);
        int[] result=new int[count];
        int duplicates=0;
        for(int i=0;i<count;i++) {
            result[i]=draw(4+egg,rng);
            if(owned(t,result[i])) duplicates++;
            award(t,result[i]);
        }
        t.putIntArray("last",result);
        t.putInt("duplicates",duplicates);
        add(t,"draw",1);
        return "Ouverture terminée";
    }

    static String act(CompoundTag wallet,String action,int id,int option,long now,RandomGenerator rng) {
        return act(wallet,action,id,option,now,rng,true);
    }
    static String act(CompoundTag wallet,String action,int id,int option,long now,RandomGenerator rng,boolean track) {
        var t=data(wallet);
        if(id<0 || id>=COUNT || option<0 || option>=COUNT) return "Choix invalide";
        final String poor="Pièces insuffisantes", gems="Cristaux insuffisants", full="Agrandis ta collection dans la boutique";
        switch(action) {
            case "open" -> {
                if(id>=ELEMENT.length || (option!=1 && option!=10)) return "Ouverture invalide";
                if(t.getInt("capacity")<COUNT && ownedCount(t)+option>t.getInt("capacity")) return full;
                if(!pay(t,"egg"+id,option)) return "Stock insuffisant • Œuf "+ELEMENT[id];
                if(track) PassData.advance(wallet,"petDraw",option);
                return reveal(wallet,t,id,option,rng,track);
            }
            case "holidayEgg" -> {
                if(id<6 || id>=8) return "Œuf inconnu";
                if(!pay(wallet,"coins",eggPrice(id))) return poor;
                add(t,"egg"+id,1);
                return "Œuf • "+ELEMENT[id]+" ajouté au stock";
            }
            case "holidayGear" -> {
                if(id<Holiday.FIRST || id>=PetGear.SIZE) return "Accessoire inconnu";
                return PetGear.purchase(wallet,t,id);
            }
            case "shop" -> {
                if(id<6) {
                    if(!pay(wallet,"coins",eggPrice(id))) return poor;
                    add(t,"egg"+id,1);
                    return "Œuf • "+ELEMENT[id]+" ajouté au stock";
                }
                if(id==7 && t.getInt("capacity")<COUNT) {
                    if(!pay(wallet,"coins",1000)) return poor;
                    add(t,"capacity",10);
                    return "10 places débloquées";
                }
                if(id==8) {
                    if(!pay(wallet,"coins",100)) return poor;
                    add(t,"dust",5);
                    return "5 poudres astrales obtenues";
                }
                return "Offre indisponible";
            }
            case "unlock" -> {
                if(id>2 || t.getBoolean("slot"+id)) return "Emplacement indisponible";
                if(!pay(wallet,"gems",id*500)) return gems;
                t.putBoolean("slot"+id,true);
                return "Incubateur débloqué";
            }
            case "incubate","speed","hatch" -> {
                if(id>2 || !t.getBoolean("slot"+id)) return "Emplacement verrouillé";
                String timer="timer"+id;
                long end=t.getLong(timer);
                if(action.equals("incubate")) {
                    if(end!=0 || option>=ELEMENT.length || !pay(t,"egg"+option,1)) return "Œuf ou emplacement indisponible";
                    t.putLong(timer,now+HATCH);
                    t.putInt("element"+id,option);
                    return "Incubation lancée";
                }
                if(end==0) return "Choisis un œuf";
                if(action.equals("speed")) {
                    if(end<=now) return "Œuf prêt";
                    if(!pay(wallet,"gems",100)) return gems;
                    t.putLong(timer,now);
                    return "Œuf prêt à éclore";
                }
                if(end>now) return "Incubation en cours";
                if(t.getInt("capacity")<COUNT && ownedCount(t)>=t.getInt("capacity")) return full;
                t.remove(timer);
                return reveal(wallet,t,t.getInt("element"+id),1,rng,track);
            }
            case "return" -> {
                if(t.getInt("away")!=id || now<t.getLong("arrival")) return "Expédition en cours ou terminée";
                int n=t.getInt("route")+1;
                if(track) PassData.advance(wallet,"petTrip",1);
                t.putInt("away",-1);
                add(wallet,"coins",100*n*n);
                add(t,"egg"+(n-1),n);
                train(t,id,50*n);
                return "+"+(100*n*n)+" pièces • "+n+" × Œuf "+ELEMENT[n-1]+" • "+(50*n)+" XP";
            }
        }
        if(action.startsWith("lab"))return PetLab.act(wallet,t,action,id,option,now,track);
        if(!owned(t,id) || PetLab.busy(t,id)) return "Familier indisponible";
        boolean active=t.getInt("active")==id;
        switch(action) {
            case "summon" -> {
                t.putInt("active",active?-1:id);
                return active?"Familier rappelé":name(id)+" invoqué";
            }
            case "mode" -> {
                t.putInt("mode"+id,(t.getInt("mode"+id)+1)%3);
                return MODE[t.getInt("mode"+id)];
            }
            case "release" -> {
                if(ownedCount(t)<=1) return "Garde au moins un familier";
                if(active) t.putInt("active",-1);
                PetLab.clear(t,id);
                t.remove("xp"+id);
                t.remove("stage"+id);
                t.remove("mode"+id);
                for(int i=0;i<5;i++) PetGear.takeOff(t,id,i);
                for(int i=0;i<4;i++) {
                    t.remove("skill"+id+"_"+i);
                }
                add(t,"dust",10);
                return "Familier libéré • +10 poudres";
            }
            case "collection" -> {
                if(t.getBoolean("paid"+id)) return "Récompense déjà obtenue";
                t.putBoolean("paid"+id,true);
                add(wallet,"gems",50);
                return "+50 cristaux";
            }
            case "equip","remove","upgrade","purchase" -> {
                return PetGear.change(wallet,t,id,option,action);
            }
            case "skill" -> {
                if(option>=stage(t,id) || skill(t,id,option)>=5) return "Compétence bloquée ou au maximum";
                if(!pay(t,"dust",5)) return "Il faut 5 poudres astrales";
                add(t,"skill"+id+"_"+option,1);
                if(track) PassData.advance(wallet,"petSkill",1);
                return "Compétence améliorée";
            }
            case "evolve" -> {
                int s=stage(t,id);
                if(s>=4 || level(t,id)<s*5) return "Niveau requis non atteint ou stade maximal";
                if(!pay(t,"dust",10*s)) return "Poudre insuffisante";
                add(t,"stage"+id,1);
                if(track) PassData.advance(wallet,"petEvolve",1);
                return "Évolution réussie";
            }
            case "travel" -> {
                if(option>=3 || t.getInt("away")!=-1 || t.contains("team")) return "Expédition indisponible";
                if(active) t.putInt("active",-1);
                t.putInt("away",id);
                t.putInt("route",option);
                t.putLong("arrival",now+TRAVEL[option]);
                return "Expédition lancée";
            }
        }
        return "Action inconnue";
    }
}
