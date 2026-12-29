package fr.dylan59991.starling;

import java.util.stream.IntStream;

/** Stable portrait IDs. First character of each entry is the elemental egg index. */
final class Bestiary {
    static final int COUNT=150;
    private static final String[] ENTRIES=("""
        0Renard de braise|1Loup de givre|3Dragon d’améthyste|2Cerf des bois|1Merle azur
        5Golem de pierre|2Sylvain|4Abeille royale|5Lapin lunaire|1Gelée de cristal
        3Chat du néant|0Molosse de lave|2Tortue de jade|5Axolotl céleste|0Phénix
        4Griffon|3Chauve-souris|2Ourson|4Lion du soleil|4Bélier doré
        2Panda des bambous|5Licorne ailée|2Amanite|4Chouette des granges|5Écureuil cosmique
        0Panda roux|1Ours polaire|2Grizzly|1Panthère des neiges|3Loup des brumes|2Élan feuillu|4Léopard doré|0Lion de feu
        0Raton des flammes|1Lézard bleu|3Panthère violette|0Renne incandescent|5Fée des airs|3Cobra royal|1Lynx givré|2Golem de mousse
        5Licorne de lilas|0Dragon écarlate|2Couleuvre|0Cheval ardent|5Gelée astrale|2Crocodile|5Pégase|3Chacal nocturne
        2Ent des forêts|3Éléphant de pierre|3Cheval d’ombre|4Tigre fauve|5Automate céleste|4Frelon d’or|2Bolet|0Cerf de lave
        2Sanglier|4Élan solaire|3Léviathan|2Grenouille|5Tatou de cristal|1Chien des neiges|4Cerf de bronze|5Crabe de quartz
        1Dinosaure marin|3Dragon du crépuscule|2Ours de mousse|2Panda des vallées|4Renard ailé|2Singe des lianes|3Chat d’obsidienne|5Poney rose
        1Dragon de glace|1Ours d’argent|3Hyène|1Renard polaire|4Lionceau|4Chien tricolore|2Tortue fleurie|5Licorne azur
        3Gorille nocturne|0Varan rubis|1Yack de glace|3Lion des ombres|2Troll de roche|1Dragon d’argent|4Girafe|0Lion de magma
        1Serpent des mers|0Oiseau de feu|4Caneton|2Tortue des marais|3Raton laveur|5Félin stellaire|4Cerf d’ivoire|4Papillon solaire
        1Antilope|4Chèvre des cimes|1Husky|5Écureuil volant|5Robot lunaire|2Gardien des arbres|2Capucin|0Étoile corail
        4Phénix d’or|3Singe violet|1Dragon des mers|5Lièvre ailé|1Golem de glace|2Bison|2Limace|5Raie stellaire
        1Loup de cristal|3Vampire|1Cerf de glace|3Corbeau|4Dragon royal|5Crabe astral|3Ours cendré|4Hamster
        1Robot de glace|3Chien du néant|2Gorille émeraude|1Ourson polaire|2Robot végétal|1Élan de saphir|0Renard roux|5Hérisson bleu
        2Veau champignon|2Cobra vert|1Robot cobalt|3Golem du néant|0Dragon de lave|1Lévrier blanc|3Vipère|0Coq de feu
        0Dragonnet rubis|4Bélier ailé|1Ours bleu|4Lion doré|3Lynx d’ombre|4Golem de cuivre|4Daim|0Scorpion rubis
        1Ogre des glaces|2Sentinelle des bois|0Chien volcanique|1Léopard des glaces|5Aigle céleste
        """).strip().split("[|\\n]");
    private static final int[] RANK=new int[COUNT];
    static final int[][][] POOLS=new int[10][6][];
    static final String[] HABITAT={"Forêts ardentes","Sommets gelés","Bois enchantés","Cavernes","Plaines dorées","Îles célestes"};

    static {
        int[] next={2,2,1,3,0,3};
        for(int i=0;i<COUNT;i++) RANK[i]=next[element(i)]++%6;
        for(int p=0;p<10;p++) for(int r=0;r<6;r++) {
            int pool=p,rank=r;
            POOLS[p][r]=IntStream.range(0,COUNT)
                    .filter(i->inPool(i,pool) && rarity(i)==rank).toArray();
            if(POOLS[p][r].length==0) throw new IllegalStateException("Pool "+p+" / "+r);
        }
    }

    static String name(int id) { return ENTRIES[id].substring(1); }
    static int element(int id) { return ENTRIES[id].charAt(0)-'0'; }
    static int rarity(int id) { return RANK[id]; }
    static boolean inPool(int id,int pool) {
        return pool>=4 ? element(id)==pool-4 : id/38==pool;
    }
}
