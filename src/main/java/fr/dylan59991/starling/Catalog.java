package fr.dylan59991.starling;

import java.util.ArrayList;
import java.util.List;

/** Four mission groups and eighteen reward tracks. Existing save IDs stay stable. */
public final class Catalog {
    public static final int MAX_LEVEL = 300;
    static final int BASE_SETS=125, EXTRA_SETS=25;
    public static final int SETS=BASE_SETS+EXTRA_SETS;
    static final String[] TRACKS={"Gratuit","Premium","Élite","Halloween","Noël","Pâques","St-Valentin","Été","Pirate","Médiéval","Spatial","Japonais","Préhistorique","Viking","Égyptien","Cyberpunk","Atlantide","Dragon"};
    static final int[] TRACK_ICONS={26,11,91,104,105,100,64,69,55,60,103,65,58,51,76,39,67,10};
    static final int[] TRACK_START={0,100,200,350,450,550,850,1100,1250,1350,1450,1550,1650,1750,1850,1950,2050,2150};
    static final int REWARD_COUNT=2250;
    static int trackLength(int row) { return (row+1<TRACKS.length?TRACK_START[row+1]:REWARD_COUNT)-TRACK_START[row]; }
    public static final int MAX_XP = MAX_LEVEL * 1000;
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
    public static final int PREMIUM = 790;
    static final int[] PRICES={0,PREMIUM,1490,890,890,1990,1690,1090,890,890,890,890,890,890,890,890,890,890};
    static String license(int row) { return row==1?"buy0":row==2?"elitePass":"track"+row; }
    static boolean unlocked(net.minecraft.nbt.CompoundTag t,int row) {
        return row==0 || t.getBoolean(license(row));
    }
    static final String[] VANILLA={"diamond","gold_ingot","emerald","iron_ingot","golden_apple","ender_pearl","amethyst_shard","experience_bottle","name_tag","blaze_rod","glow_berries","netherite_scrap",
            "spyglass","nautilus_shell","heart_of_the_sea","trident",
            "iron_sword","iron_helmet","crossbow","golden_horse_armor",
            "end_crystal","echo_shard","nether_star","elytra",
            "pink_petals","paper","bamboo","cherry_boat",
            "bone","sniffer_egg","flint","turtle_helmet","cake","cookie","firework_rocket","honey_bottle",
            "iron_axe","cod","goat_horn","golden_axe","gold_nugget","rabbit_hide","glistering_melon_slice","golden_chestplate","redstone","repeater","comparator","netherite_helmet","prismarine_shard","prismarine_crystals","tropical_fish","turtle_egg","blaze_powder","ender_eye","dragon_breath","netherite_sword"};
    static final String[] VANILLA_NAMES={"Diamant","Lingot d’or","Émeraude","Lingot de fer","Pomme dorée","Perle de l’Ender","Éclat d’améthyste","Fiole d’expérience","Étiquette","Bâton de Blaze","Baies lumineuses","Fragment de Netherite",
            "Longue-vue","Coquille de nautile","Cœur de la mer","Trident",
            "Épée en fer","Casque en fer","Arbalète","Armure en or pour cheval",
            "Cristal de l’End","Éclat d’écho","Étoile du Nether","Élytres",
            "Pétales roses","Papier","Bambou","Bateau en cerisier",
            "Os","Œuf de renifleur","Silex","Carapace de tortue","Gâteau","Cookie","Fusée de feu d’artifice","Fiole de miel",
            "Hache en fer","Morue","Corne de chèvre","Hache en or","Pépite d’or","Peau de lapin","Tranche de pastèque scintillante","Plastron en or",
            "Redstone","Répéteur","Comparateur","Casque en Netherite","Éclat de prismarine","Cristaux de prismarine","Poisson tropical","Œuf de tortue",
            "Poudre de Blaze","Œil de l’Ender","Souffle de dragon","Épée en Netherite"};
    static final int[] VANILLA_AMOUNTS={2,8,4,16,1,3,8,4,1,2,12,1};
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
        Seasons.append(list);
        return List.copyOf(list);
    }

    public record Prize(int item, int amount) {
        public String title() { return (item>=226?Loot.name(item):item>=Holiday.GEAR_PRIZE?Holiday.NAMES[item-Holiday.GEAR_PRIZE]:item>=98?"Œuf • "+Pets.ELEMENT[item-98]:item>=32?STARLING_ITEMS[item-32]:NAMES[item]) + " × " + amount; }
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

    static int cap(net.minecraft.nbt.CompoundTag t) {
        int max=100;
        for(int i=2;i<TRACKS.length;i++) if(unlocked(t,i)) max=Math.max(max,trackLength(i));
        return max;
    }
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
        for(int id=TRACK_START[3];id<TRACK_START[5];id++) all.add(Festival.bundle(id-TRACK_START[3]));
        for(int track=5;track<8;track++) for(int i=0;i<trackLength(track);i++) {
            var set=new ArrayList<Prize>();
            set.add(new Prize(250+(i+50*(track-5))%150,1));
            if(i%3==0) set.add(new Prize((i/36%2==0?226:238)+(i/3+track-5)%12,1));
            if(i%5==0) set.add(new Prize(810+(i/5+track)%2,1));
            else set.add(new Prize(i%2==0?4:1,i%2==0?200:10));
            all.add(set);
        }
        // Append themes after the existing IDs. Rare trophies appear only at milestones.
        for(int row=8;row<TRACKS.length;row++) {
            int theme=row-8;
            for(int level=1;level<=trackLength(row);level++) {
                int variant=level%25==0?3:level%10==0?2:(level-1)%2;
                var set=new ArrayList<Prize>();
                set.add(new Prize((theme<5?832:836)+4*theme+variant,1));
                set.add(level%10==0?new Prize(level%20==0?Loot.BIRTHDAY_KEY:Loot.BIRTHDAY_TOKEN,1):
                        level%5==0?new Prize(238+(theme+level/5)%12,1):new Prize(250+30*(theme%5)+(level-1)%30,1));
                set.add(level%4==0?new Prize(98+(level/4+theme)%10,1):new Prize(4,200));
                all.add(set);
            }
        }
        // Keep old reward IDs and fill spare slots, alternating keys and vanilla loot.
        for(int row=0;row<TRACKS.length;row++) {
            int extra=0,vanilla=0;
            for(int i=0;i<trackLength(row);i++) {
                int id=TRACK_START[row]+i;
                var list=new ArrayList<>(all.get(id));
                if(list.size()==3) continue;
                if(row<5 && extra++%2==0) list.add(new Prize(226+(extra/2+row*4)%24,1));
                else {
                    int kind=(vanilla++ + row)%VANILLA_AMOUNTS.length;
                    list.add(new Prize(820+kind,VANILLA_AMOUNTS[kind]));
                }
                all.set(id,list);
            }
        }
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

    public static int level(int xp) { return Math.max(0, Math.min(MAX_XP, xp)) / 1000; }
}
