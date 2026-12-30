package fr.dylan59991.starling;

import net.minecraft.nbt.CompoundTag;
import java.util.ArrayList;
import java.util.List;
import static fr.dylan59991.starling.Catalog.*;

/** Additional content for the standard mission rotation and reward grid. */
final class Festival {
    private record Objective(String key,String title,int target,int icon) {}

    private static void series(List<Objective> list,String key,String label,int step,int icon) {
        for(int n=1;n<=5;n++) {
            int target=step*n;
            list.add(new Objective(key,label.formatted(target),target,icon));
        }
    }

    static void appendMissions(List<Mission> missions) {
        var list=new ArrayList<Objective>();
        series(list,"hPumpkin","Récolter %d citrouilles",3,104);
        series(list,"hWeb","Briser %d toiles d’araignée",2,104);
        series(list,"hWitch","Vaincre %d sorcières",1,106);
        series(list,"hSpider","Éliminer %d araignées de nuit",5,112);
        series(list,"hZombie","Éliminer %d zombies de nuit",8,13);
        series(list,"hSkeleton","Vaincre %d squelettes",6,111);
        series(list,"hSoul","Creuser %d blocs de sable des âmes",8,120);
        series(list,"hLantern","Fabriquer %d citrouilles-lanternes",2,109);
        series(list,"hEgg","Faire éclore des œufs d’Halloween × %d",1,104);
        series(list,"hWalk","Marcher %d m avec un familier Halloween",200,156);
        series(list,"xSnow","Pelleter %d couches de neige",10,105);
        series(list,"xBlock","Miner %d blocs de neige",5,105);
        series(list,"xIce","Briser %d blocs de glace",5,168);
        series(list,"xSpruce","Couper %d bûches de sapin",10,166);
        series(list,"xCookie","Préparer %d biscuits",8,166);
        series(list,"xCake","Préparer %d gâteaux",1,172);
        series(list,"xLight","Fabriquer %d lanternes",2,179);
        series(list,"xStray","Vaincre des vagabonds des neiges × %d",1,169);
        series(list,"xEgg","Faire éclore des œufs de Noël × %d",1,105);
        series(list,"xWalk","Marcher %d m avec un familier de Noël",200,170);
        for(Goal goal:Goal.values())
            series(list,petKey(goal),goal.text+" avec un familier",goal.count,goal.icon);
        series(list,"petDraw","Ouvrir des œufs de familier instantanément × %d",2,98);
        series(list,"petHatch","Faire éclore des œufs × %d",1,98);
        series(list,"petTrip","Terminer des expéditions × %d",1,22);
        series(list,"petSkill","Améliorer des compétences × %d",1,26);
        series(list,"petEvolve","Faire évoluer des familiers × %d",1,24);
        for(int i=0;i<50;i++) {
            String name=STARLING_ITEMS[i];
            list.add(new Objective("found"+i,"Posséder • "+name,1,32+i));
            String action=switch(i) {
                case 13,14,15,16,17,49 -> "Tenir en main sur 100 m";
                case 18,19,20,21 -> "Casser 10 blocs avec";
                case 22 -> "Pêcher avec";
                case 23,24,25,26 -> "Vaincre 3 monstres en main";
                case 28,29,30,31,44 -> "Vaincre 3 monstres en portant";
                case 32,33,34,35,36,37 -> "Manger";
                case 38,39,40,41 -> "Boire";
                case 46,47 -> "Ouvrir un coffre avec";
                default -> i<13?"Poser":"Utiliser";
            };
            int target=transport(i)?100:i>=18 && i<=21?10:weapon(i) || armor(i)?3:1;
            list.add(new Objective("use"+i,action+" • "+name,target,32+i));
        }
        // Each new trio mixes a holiday objective, a pet objective and a Starling item.
        // Rotate the order across the four groups to distribute both themes evenly.
        for(int group=0;group<GROUPS.length;group++) {
            for(int round=0;round<EXTRA_SETS;round++) {
                int n=round*GROUPS.length+(group+round)%GROUPS.length;
                int holiday=(n%2)*50+(n/2)%10*5+n/20;
                int pet=100+n%20*5+n/20;
                int item=200+n;
                for(int index:new int[]{holiday,pet,item}) {
                    var q=list.get(index);
                    missions.add(new Mission(missions.size(),q.key,q.target,250+group*250+round*10,q.title,q.icon));
                }
            }
        }
    }

    static boolean transport(int i) { return i>=13 && i<=17 || i==49; }
    static boolean weapon(int i) { return i>=23 && i<=26; }
    static boolean armor(int i) { return i>=28 && i<=31 || i==44; }

    static void itemProgress(CompoundTag t,int item,int n) {
        if(item<0 || item>=STARLING_ITEMS.length || n<=0) return;
        PassData.advance(t,"found"+item,1);
        PassData.advance(t,"use"+item,n);
    }

    static String petKey(Goal goal) { return "pet_"+goal.name(); }
    static void withPet(CompoundTag t,Goal goal,int amount) {
        if(!t.contains("pets")) return;
        var pets=t.getCompound("pets");
        int id=pets.getInt("active");
        if(!Pets.owned(pets,id)) return;
        PassData.advance(t,petKey(goal),amount);
        if(goal==Goal.WALK && id>=Bestiary.ORIGINAL && id<250) PassData.advance(t,Bestiary.element(id)==6?"hWalk":"xWalk",amount);
    }
    // One egg, three different accessories and coins per five levels. The 50
    // Starling items are distributed across odd levels on each free track.
    static List<Prize> bundle(int id) {
        if(id<0 || id>=2*100) throw new IllegalArgumentException("Palier de fête inconnu");
        int theme=id/100,index=id%100;
        int offset=index%5;
        Prize prize=switch(offset) {
            case 0 -> new Prize(104+theme,1);
            case 3 -> new Prize(4,200);
            default -> new Prize(Holiday.GEAR_PRIZE+theme*Holiday.PER_THEME+index/5*3+(offset==4?2:offset-1),1);
        };
        return index%2==0?List.of(prize,new Prize(32+index/2,1)):List.of(prize);
    }
}
