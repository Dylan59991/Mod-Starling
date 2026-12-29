package fr.dylan59991.starling;

import java.util.ArrayList;
import java.util.List;

/** Stable IDs: four tracks, each with 125 sets of three missions. */
public final class Catalog {
    public static final int MAX_LEVEL = 150;
    public static final int SETS = 125;
    public static final int MAX_XP = (MAX_LEVEL - 1) * 1000;
    public static final long DAY = 86400;
    public static final int SEASON_DAYS = 38;
    public static final String[] GROUPS = {"Quotidiennes", "Hebdomadaires", "Saisonnières", "Secrètes"};
    public static final String[] ITEMS = {"coffre", "cristal", "elixir", "minerai", "piece", "grimoire",
            "banniere", "epee", "cape", "plastron", "dragon", "couronne", "bourse"};
    public static final String[] NAMES = {"Coffre astral", "Cristal astral", "Élixir astral", "Minerai astral",
            "Pièce étoilée", "Grimoire astral", "Bannière étoilée", "Épée astrale", "Cape royale",
            "Plastron lunaire", "Dragon astral", "Couronne astrale", "Bourse étoilée"};
    public static final int PREMIUM = 1000;
    public static final int[] COSTS = {PREMIUM, 100, 150, 50, 80, 120};
    public static final int[] OFFERS = {-1, -1, -1, 0, 2, 5};
    public static final String[] EXTRAS = {"Pass Premium", "Bonus missions +20 %", "Bonus exploration +10 %",
            NAMES[0], NAMES[2], NAMES[5]};

    public enum Goal {
        MONSTER("Éliminer %d monstres",25,300,13), ORE("Miner %d minerais",64,250,14),
        FISH("Pêcher %d poissons",10,200,15), LOG("Couper %d bûches",32,200,14),
        CRAFT("Fabriquer %d objets",40,180,12), WALK("Parcourir %d m à pied",500,250,6),
        SKELETON("Éliminer %d squelettes",8,220,13), ZOMBIE("Éliminer %d zombies",10,210,13),
        COAL("Miner %d minerais de charbon",20,200,3), IRON("Miner %d minerais de fer",16,220,3),
        CREEPER("Éliminer %d creepers",5,260,13), COOK("Cuire %d objets",24,180,4),
        BREED("Faire naître %d animaux",4,250,10), CROP("Récolter %d cultures mûres",32,180,6),
        SPIDER("Éliminer %d araignées",6,220,13);

        final String text;
        final int count, xp, icon;
        Goal(String text, int count, int xp, int icon) {
            this.text = text;
            this.count = count;
            this.xp = xp;
            this.icon = icon;
        }
    }

    public record Mission(int id, Goal goal, int target, int xp) {
        public String title() { return goal.text.formatted(target); }
    }

    public static final List<Mission> MISSIONS = catalog();

    private static List<Mission> catalog() {
        var list = new ArrayList<Mission>();
        var goals = Goal.values();
        for (int group = 0; group < GROUPS.length; group++) {
            for (int set = 0; set < SETS; set++) {
                for (int slot = 0; slot < 3; slot++) {
                    Goal goal = goals[((set + group) * 3 + slot) % goals.length];
                    int tier = set / 5 + group * 25;
                    int target = goal.count + tier * Math.max(1, goal.count / 10);
                    list.add(new Mission(list.size(), goal, target, goal.xp + 10 * tier));
                }
            }
        }
        return List.copyOf(list);
    }

    public record Prize(int item, int amount) {
        public String title() { return (item>=98?"Œuf • "+Pets.ELEMENT[item-98]:item>=32?CollectionItems.NAMES[item-32]:NAMES[item]) + " × " + amount; }
    }

    public static Prize prize(int index) {
        if (index < 0 || index >= 350) throw new IllegalArgumentException("Palier invalide");
        if (index >= 200) return new Prize(32+(index-200)%50,1);
        int slot = (index % 100 + 3) % 6;
        return new Prize(index < 100 ? slot : slot + 6,
                index >= 100 ? 1 : switch (slot) {
                    case 1 -> 30;
                    case 3 -> 63;
                    case 4 -> 1000;
                    default -> 1;
                });
    }

    static int cap(net.minecraft.nbt.CompoundTag t) { return t.getBoolean("elitePass")?150:100; }
    static int boost(net.minecraft.nbt.CompoundTag t,int xp) { return t.getBoolean("elitePass")?xp*3/2:xp; }

    static List<Prize> bundle(int id) {
        var result=new ArrayList<Prize>();
        result.add(prize(id));
        if(id%3>0) result.add(new Prize(32+(id+17)%50,1));
        if(id%3==2) result.add(new Prize(1,10));
        // One egg per group of five levels, moving to the preceding slot if the fifth is full.
        int level = id < 200 ? id % 100 + 1 : id - 199;
        if ((level%5==0 && id%3!=2) || (level%5==4 && id%3==1))
            result.add(new Prize(98+((level-1)/5)%6, id<100?1:id<200?2:3));
        return List.copyOf(result);
    }

    public static int level(int xp) { return 1 + Math.min(MAX_XP, xp) / 1000; }
}
