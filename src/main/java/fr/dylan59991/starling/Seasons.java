package fr.dylan59991.starling;

import java.util.List;

/** Stable IDs 1800..2299. Each cycle alternates the three themes. */
final class Seasons {
    static int limit(int group) { return Catalog.SETS+(group==3?41:42); }

    private static final String[] TASKS={
        "carrots|Récolter des carottes|4","poppy|Cueillir des coquelicots|2","sand|Ramasser du sable|10",
        "wheat|Récolter du blé|4","rose_bush|Cueillir des rosiers|1","melon|Récolter des pastèques|2",
        "+cake|Préparer des gâteaux|1","+red_dye|Créer du colorant rouge|2","cactus|Couper des cactus|3",
        "+cookie|Préparer des biscuits|8","+pink_dye|Créer du colorant rose|2","sugar_cane|Couper des cannes à sucre|5",
        "dandelion|Cueillir des pissenlits|2","+pink_wool|Teindre de la laine rose|1","+melon|Assembler des pastèques|1",
        "+bread|Cuire du pain|3","peony|Cueillir des pivoines|1","+sandstone|Fabriquer du grès|4",
        "+yellow_dye|Créer du colorant jaune|2","+red_carpet|Fabriquer des tapis rouges|3","sunflower|Cueillir des tournesols|1",
        "+white_carpet|Tisser des tapis blancs|3","+flower_pot|Fabriquer des pots de fleurs|1","+oak_boat|Fabriquer des bateaux|1",
        "potatoes|Récolter des pommes de terre|4"
    };
    static void append(List<Catalog.Mission> missions) {
        for(int n=0;n<500;n++) {
            int kind=n%25;
            String[] def=TASKS[kind].split("[|]");
            int target=Integer.parseInt(def[2])*(1+n/25);
            boolean craft=def[0].startsWith("+");
            int track=5+kind%3;
            missions.add(new Catalog.Mission(missions.size(),(craft?"craft_":"break_")+"minecraft:"+def[0].replace("+",""),
                target,300+n/25*30,Catalog.TRACKS[track]+" • "+def[1]+" × "+target,Catalog.TRACK_ICONS[track]));
        }
    }
}
