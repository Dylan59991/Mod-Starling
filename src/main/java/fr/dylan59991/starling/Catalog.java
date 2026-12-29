package fr.dylan59991.starling;

import java.util.ArrayList;
import java.util.List;

/** Four mission groups and five reward tracks. Existing save IDs stay stable. */
public final class Catalog {
    public static final int MAX_LEVEL = 150;
    static final int BASE_SETS=125, EXTRA_SETS=25;
    public static final int SETS=BASE_SETS+EXTRA_SETS;
    static final String[] TRACKS={"Gratuit","Premium","Élite","Halloween","Noël"};
    static final int[] TRACK_ICONS={26,11,91,104,105};
    static final int[] TRACK_START={0,100,200,350,450};
    static final int REWARD_COUNT=550;
    static int trackLength(int row) { return row==2?MAX_LEVEL:100; }
    public static final int MAX_XP = (MAX_LEVEL - 1) * 1000;
    public static final long DAY = 86400;
    public static final int SEASON_DAYS = 38;
    public static final String[] GROUPS = {"Quotidiennes", "Hebdomadaires", "Saisonnières", "Secrètes"};
    public static final String[] ITEMS = {"coffre", "cristal", "elixir", "minerai", "piece", "grimoire",
            "banniere", "epee", "cape", "plastron", "dragon", "couronne", "bourse"};
    public static final String[] NAMES = {"Coffre astral", "Cristal astral", "Élixir astral", "Minerai astral",
            "Pièce étoilée", "Grimoire astral", "Bannière étoilée", "Épée astrale", "Cape royale",
            "Plastron lunaire", "Dragon astral", "Couronne astrale", "Bourse étoilée"};
    static final String[] STARLING_ITEMS = {
        "Pierre astrale","Briques astrales","Pavés astraux","Bois astral","Planches astrales",
        "Verre astral","Pilier astral","Bloc de cristal","Lampe astrale","Autel astral",
        "Minerai astral","Minerai solaire","Minerai lunaire","Cristal brut","Gemme astrale","Gemme solaire",
        "Lingot astral","Lingot lunaire","Pioche astrale","Hache astrale","Pelle astrale","Houe astrale",
        "Canne à pêche astrale","Épée astrale","Dague astrale","Arc astral","Marteau astral","Bâton magique",
        "Casque astral","Plastron astral","Jambières astrales","Bottes astrales","Pomme astrale","Baie lunaire",
        "Pain magique","Champignon astral","Poisson céleste","Fruit solaire","Potion de soin","Potion de mana",
        "Potion de vitesse","Potion d’expérience","Anneau astral","Amulette lunaire","Couronne céleste",
        "Talisman du voyage","Clé astrale","Coffre astral","Grimoire astral","Pièce Starling"
    };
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

    public record Mission(int id,String key,int target,int xp,String title,int icon) {
        Mission(int id,Goal goal,int target,int xp) {
            this(id,goal.name(),target,xp,goal.text.formatted(target),goal.icon);
        }
        boolean exploration() {
            return key.equals(Goal.WALK.name()) || key.equals("pet_WALK") || key.equals("hWalk") || key.equals("xWalk");
        }
    }

    // One additional set every six sets, keeping all 1,500 original IDs intact.
    static int base(int group,int series) {
        int cycle=series/6, pos=series%6;
        if(pos==1) return (GROUPS.length*BASE_SETS+group*EXTRA_SETS+cycle)*3;
        return (group*BASE_SETS+cycle*5+(pos==0?0:pos-1))*3;
    }

    public static final List<Mission> MISSIONS = catalog();

    private static List<Mission> catalog() {
        var list = new ArrayList<Mission>();
        var goals = Goal.values();
        for (int group = 0; group < GROUPS.length; group++) {
            for (int set = 0; set < BASE_SETS; set++) {
                for (int slot = 0; slot < 3; slot++) {
                    Goal goal = goals[((set + group) * 3 + slot) % goals.length];
                    int tier = set / 5 + group * 25;
                    int target = goal.count + tier * Math.max(1, goal.count / 10);
                    list.add(new Mission(list.size(), goal, target, goal.xp + 10 * tier));
                }
            }
        }
        Festival.appendMissions(list);
        return List.copyOf(list);
    }

    public record Prize(int item, int amount) {
        public String title() { return (item>=Holiday.GEAR_PRIZE?Holiday.NAMES[item-Holiday.GEAR_PRIZE]:item>=98?"Œuf • "+Pets.ELEMENT[item-98]:item>=32?STARLING_ITEMS[item-32]:NAMES[item]) + " × " + amount; }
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

    private static final List<List<Prize>> BUNDLES=makeBundles();
    static List<Prize> bundle(int id) { return BUNDLES.get(id); }

    // Fill only empty slots. Each of the three tracks has ten sections, each with
    // both eggs and four different pieces, alternating between the two collections.
    private static List<List<Prize>> makeBundles() {
        var all=new ArrayList<List<Prize>>();
        for(int track=0;track<3;track++) {
            int length=track==2?15:10;
            for(int section=0;section<10;section++) {
                var slots=new ArrayList<List<Prize>>();
                for(int n=0;n<length;n++) {
                    var rewards=baseBundle(all.size());
                    all.add(rewards);
                    for(int i=rewards.size();i<3;i++) slots.add(rewards);
                }
                if(slots.size()<6) throw new IllegalStateException("Pass plein");
                for(int extra=0;extra<6;extra++) {
                    int number=(track*10+section)*2+Math.max(0,extra-2)/2;
                    int item=extra<2?104+extra:Holiday.GEAR_PRIZE+number+(extra%2)*Holiday.PER_THEME;
                    slots.get(extra*slots.size()/6).add(new Prize(item,extra<2?track+1:1));
                }
            }
        }
        for(int id=TRACK_START[3];id<REWARD_COUNT;id++) all.add(Festival.bundle(id-TRACK_START[3]));
        return all.stream().map(List::copyOf).toList();
    }

    private static List<Prize> baseBundle(int id) {
        var result=new ArrayList<Prize>();
        result.add(prize(id));
        if(id%3>0) result.add(new Prize(32+(id+17)%50,1));
        if(id%3==2) result.add(new Prize(1,10));
        // One egg per group of five levels, moving to the preceding slot if the fifth is full.
        int level = id < 200 ? id % 100 + 1 : id - 199;
        if ((level%5==0 && id%3!=2) || (level%5==4 && id%3==1))
            result.add(new Prize(98+((level-1)/5)%6, id<100?1:id<200?2:3));
        return result;
    }

    public static int level(int xp) { return 1 + Math.min(MAX_XP, xp) / 1000; }
}
