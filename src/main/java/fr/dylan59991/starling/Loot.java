package fr.dylan59991.starling;

import net.minecraft.nbt.CompoundTag;
import java.util.*;
import java.util.random.RandomGenerator;
import static fr.dylan59991.starling.Catalog.Prize;

final class Loot {
    static final String[] TYPES={"Commune","Inhabituelle","Rare","Épique","Légendaire","Mythique","Divine","Cosmique","Familiers","Battle Pass","Événement","Mystère","Anniversaire"};
    static final String[] IDS={"commune","inhabituelle","rare","epique","legendaire","mythique","divine","cosmique","familiers","pass","event","mystere","anniversaire"};
    // 238 and 250 already belong to other rewards in existing saves.
    static final int BIRTHDAY=12, BIRTHDAY_KEY=817, BIRTHDAY_TOKEN=818;
    static int keyPrice(int type){return 300+150*type;}
    static int physical(int type){return type==BIRTHDAY?BIRTHDAY_KEY:226+type;}
    static int virtual(int type){return type==BIRTHDAY?BIRTHDAY_TOKEN:238+type;}
    static final int[] DEFAULT={400,250,150,100,60,30,9,1};
    static final String[] FAMILY={"Épée","Pioche","Plastron","Anneau","Talisman","Bloc","Cristal","Élixir","Lame","Sceptre"};
    static final String[] DESIGN={"de givre","du néant","lunaire","solaire","de feu","de jade","du ciel","de glace","du chaos","de foudre","royal","des ombres","des étoiles","de braise","du crépuscule"};
    static String name(int i) {
        if(i==BIRTHDAY_KEY || i==BIRTHDAY_TOKEN) return (i==BIRTHDAY_KEY?"Clé physique • ":"Clé virtuelle • ")+TYPES[BIRTHDAY];
        if(i>=820) return Catalog.VANILLA_NAMES[i-820];
        if(i<226) return new Prize(i,1).title().replace(" × 1","");
        if(i<250) return (i<238?"Clé physique • ":"Clé virtuelle • ")+TYPES[(i-226)%12];
        if(i<400) return FAMILY[(i-250)/15]+" "+DESIGN[(i-250)%15];
        if(i<750) return Bestiary.name(i-400);
        if(i<810) return PetGear.name(i-750);
        return switch(i){case 810,811->"Œuf • "+Pets.ELEMENT[i-802];case 812->"Poudre astrale";case 813->"Œuf • "+Pets.ELEMENT[5];case 814->"XP du Pass";case 815->"Cristal physique";default->"Pièce physique";};
    }
    static int rank(int id) {
        if(id==BIRTHDAY_KEY || id==BIRTHDAY_TOKEN) return 4;
        if(id>=400 && id<750) return Bestiary.rarity(id-400)+2;
        if(id>=226 && id<250) return Math.min(7,(id-226)%12);
        if(id==1 || id==4) return 0;
        return id%8;
    }
    static final List<Integer> ALL=new ArrayList<>();
    static final List<List<List<Integer>>> POOLS=new ArrayList<>();
    static {
        for(int i=0;i<=BIRTHDAY_TOKEN;i++) if(i<13 || i>=32 && i<82 || i>=98) ALL.add(i);
        for(int i=852;i<=855;i++) ALL.add(i);
        for(int c=0;c<TYPES.length;c++) {
            var pools=new ArrayList<List<Integer>>();
            for(int i=0;i<8;i++) pools.add(new ArrayList<>());
            for(int id:ALL) {
                if(c==BIRTHDAY && !(id==0 || id==1 || id==4 || id==11 || id==12 ||
                        id>=98 && id<=105 || id>=226 && id<250 || id>=810 && id<=814 || id>=852)) continue;
                if(c==8 && !(id>=98 && id<226 || id>=400 && id<=813)) continue;
                if(c==9 && !(id<82 || id>=226 && id<400 || id==814)) continue;
                if(c==10 && !(id>=104 && id<226 || id>=550 && id<750 || id==811)) continue;
                pools.get(rank(id)).add(id);
            }
            POOLS.add(pools);
        }
    }
    static CompoundTag account(CompoundTag wallet) {
        if(!wallet.contains("crates")) wallet.put("crates",new CompoundTag());
        return wallet.getCompound("crates");
    }
    static int[] weights(int c,int[] rates) {
        int[] values=rates.clone();
        if(c<8 && c!=4) {
            int move=c<4?-(4-c)*20:(c-4)*50;
            if(values[0]-move>0 && values[2]+move>0) {values[0]-=move;values[2]+=move;}
        }
        return values;
    }
    static int roll(CompoundTag t,int c,int[] weights,int pity,RandomGenerator rng) {
        int start=t.getInt("miss"+c)>=pity-1?2:0;
        int n=rng.nextInt(Arrays.stream(weights,start,8).sum());
        while(n>=weights[start]) n-=weights[start++];
        t.putInt("miss"+c,start>=2?0:t.getInt("miss"+c)+1);
        Pets.add(t,"total",1);
        Pets.add(t,"count"+start,1);
        return start;
    }
    static Prize select(int c,int rank,RandomGenerator rng) {
        var pool=POOLS.get(c).get(rank);
        int i=pool.get(rng.nextInt(pool.size()));
        return new Prize(i,switch(i){case 4->500;case 1->50;case 812->10;case 814->500;case 853->12;case 854->8;default->1;});
    }
    static int progress(CompoundTag t,int i) {
        return switch(i){case 0,1->t.getInt("total");case 2->t.getInt("used");case 3->t.getInt("count4");case 4->t.getInt("count3");default->t.getInt("unique");};
    }
    static final int[] GOALS={10,100,50,1,10,25,100,250,500};
    static final String[] LABELS={"Ouvreur novice","Collectionneur","Maître des clés","Chance légendaire","Chasseur épique","Découverte","Collection rare","Grand collectionneur","Collection céleste"};
}
