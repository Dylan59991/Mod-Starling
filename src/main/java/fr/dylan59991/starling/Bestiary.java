package fr.dylan59991.starling;

import java.util.stream.IntStream;

/** Stable portrait IDs. First character of each entry is the elemental egg index. */
final class Bestiary {
    static final int ORIGINAL=150, COUNT=350;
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
        6Chat sorcier|6Chat citrouille|6Chat maudit|6Chat spectral|6Chat vampire|6Chien squelette|6Loup des ténèbres|6Loup spectral|6Loup-garou|6Loup infernal
        6Sorcièrette|6Sorcier|6Petit diable|6Diablotin|6Démon infernal|6Fantôme curieux|6Fantôme glacé|6Fantôme sombre|6Esprit errant|6Âme perdue
        6Citrouille vivante|6Citrouille rieuse|6Citrouille maudite|6Jack-o’-lanterne|6Golem citrouille|6Araignée géante|6Araignée spectrale|6Araignée venimeuse|6Araignée maudite|6Reine araignée
        6Chauve-souris d’Halloween|6Chauve-souris sombre|6Chauve-souris vampire|6Chauve-souris spectrale|6Vampirou|6Vampire noble|6Squelette|6Squelette archer|6Squelette chevalier|6Squelette royal
        6Zombie|6Zombie putride|6Zombie enflammé|6Zombie sorcier|6Momie|6Momie royale|6Crâne flottant|6Spectre des ombres|6Reaper|6Cavalier sans tête
        7Renne fidèle|7Renne doré|7Petit renne|7Caribou gelé|7Traîneau vivant|7Lutin farceur|7Lutin artisan|7Lutin gardien|7Lutin magique|7Lutin roi
        7Père Noël|7Mini Père Noël|7Esprit de Noël|7Bonhomme de neige|7Bonhomme givré|7Yéti festif|7Ourson polaire de Noël|7Ours de Noël|7Ours givré|7Panda de Noël
        7Pingouin festif|7Pingouin glacé|7Manchot joyeux|7Hibou de Noël|7Hibou givré|7Hibou étoilé|7Renard de Noël|7Renard polaire de Noël|7Renard givré|7Renard étoilé
        7Loup de Noël|7Loup givré|7Loup polaire|7Chat de Noël|7Chat givré|7Chat étoilé|7Lapin de Noël|7Lapin polaire|7Écureuil festif|7Écureuil givré
        7Faon de Noël|7Biche givrée|7Cerf lumineux|7Dragonnet de Noël|7Dragonnet givré|7Dragonnet étoilé|7Phénix de Noël|7Griffon hivernal|7Esprit des neiges|7Corbeau de Noël
        8Loup brillant|8Renard brillant|8Cerf brillant|8Dragon brillant|8Phénix brillant|8Griffon brillant|8Ours brillant|8Tigre brillant|8Panthère brillante|8Serpent brillant
        8Licorne brillante|8Pégase brillant|8Kitsune brillant|8Yéti brillant|8Roc brillant|8Basilic brillant|8Hydre brillante|8Manticore brillante|8Minotaure brillant|8Golem brillant
        8Hibou brillant|8Faucon brillant|8Chouette brillante|8Corbeau brillant|8Papillon brillant|8Libellule brillante|8Abeille brillante|8Scarabée brillant|8Araignée brillante|8Scorpion brillant
        8Lapin brillant|8Biche brillante|8Taureau brillant|8Sanglier brillant|8Lama brillant|8Panda brillant|8Éléphant brillant|8Rhinocéros brillant|8Mammouth brillant|8Loutre brillante
        8Carpe brillante|8Requin brillant|8Raie brillante|8Méduse brillante|8Poulpe brillant|8Dauphin brillant|8Baleine brillante|8Axolotl brillant|8Tortue brillante|8Dragon céleste brillant
        9Loup astral|9Renard stellaire|9Cerf céleste|9Dragon des astres|9Phénix stellaire|9Griffon astral|9Ours galactique|9Tigre solaire|9Panthère stellaire|9Léviathan céleste
        9Licorne astrale|9Pégase stellaire|9Kitsune céleste|9Yéti cosmique|9Roc étoilé|9Basilic astral|9Hydre stellaire|9Manticore lunaire|9Minotaure astral|9Golem d’étoiles
        9Hibou cosmique|9Faucon stellaire|9Chouette astrale|9Corbeau galactique|9Papillon stellaire|9Libellule cosmique|9Abeille astrale|9Scarabée céleste|9Araignée stellaire|9Scorpion astral
        9Serpent d’étoiles|9Kirin stellaire|9Biche lunaire|9Taureau cosmique|9Sanglier astral|9Lama stellaire|9Panda galactique|9Éléphant céleste|9Rhinocéros astral|9Mammouth stellaire
        9Carpe céleste|9Requin astral|9Raie galactique|9Méduse stellaire|9Poulpe cosmique|9Dauphin lunaire|9Baleine stellaire|9Axolotl astral|9Tortue céleste|9Dragon des constellations
        """).strip().split("[|\\n]");
    private static final int[] RANK=new int[COUNT];
    static final int[][][] POOLS=new int[14][6][];
    static final String[] HABITAT={"Forêts ardentes","Sommets gelés","Bois enchantés","Cavernes","Plaines dorées","Îles célestes","Manoir hanté","Village du Père Noël","Forêt brillante","Constellations"};

    static {
        int[] next={2,2,1,3,0,3,0,0,2,3};
        for(int i=0;i<COUNT;i++) RANK[i]=next[element(i)]++%6;
        for(int p=0;p<POOLS.length;p++) for(int r=0;r<6;r++) {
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
        return pool>=4 ? element(id)==pool-4 : id<ORIGINAL && id/38==pool;
    }
}
