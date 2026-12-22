package fr.starling;

import net.minecraft.world.item.*;

/** Array positions are saved IDs. Append new entries instead of reordering them. */
final class VillageData {
  static final String[] STAGES = {
    "Village abandonné",
    "Hameau",
    "Village agricole",
    "Village marchand",
    "Village fortifié",
    "Village arcanique",
    "Bourg prospère",
    "Cité royale",
    "Cité mystique",
    "Royaume légendaire"
  };
  static final int[] XP = {0, 500, 1500, 3000, 5000, 7000, 10000, 20000, 50000, 100000},
      COST = {0, 250, 750, 2000, 5000, 10000, 25000, 50000, 100000, 250000},
      CAP = {0, 5, 10, 20, 35, 60, 100, 150, 200, 300};
  static final String[] BUILD = {
    "Mairie",
    "Habitation",
    "Moulin",
    "Boulangerie",
    "Ferme",
    "Scierie",
    "Carrière",
    "Mine",
    "Forge",
    "Entrepôt",
    "Puits",
    "Auberge",
    "Marché",
    "Banque",
    "Caserne",
    "Tour de garde",
    "Écurie",
    "Laboratoire",
    "Tour des mages",
    "Bibliothèque",
    "Temple",
    "Sanctuaire",
    "Guilde",
    "Infirmerie",
    "Atelier runique",
    "Portail magique",
    "Prison",
    "Jardin enchanté",
    "Château",
    "Cœur arcanique"
  };
  static final int[] OPEN = {
    1, 2, 3, 3, 2, 2, 2, 3, 3, 2, 2, 4, 4, 7, 5, 5, 4, 6, 6, 6, 6, 9, 7, 5, 7, 9, 5, 6, 8, 10
  };
  static final String[] USE = {
    "Débloque la gestion et accélère les chantiers",
    "Augmente la capacité de logement",
    "Elwyn transforme le blé en farine",
    "Cuit deux farines en un pain",
    "Récolte du blé",
    "Livre des planches de chêne",
    "Livre de la pierre",
    "Extrait du fer",
    "Forge une épée ou une armure en fer",
    "Augmente le plafond de chaque réserve",
    "Alimente les réserves en eau",
    "Accueille de nouveaux habitants",
    "Achète et revend les ressources",
    "Rend la trésorerie accessible au retrait",
    "Entraîne des soldats",
    "Renforce la surveillance des frontières",
    "Fournit un cheval sellé",
    "Distille une potion de soins",
    "Recharge la réserve de mana",
    "Accélère les recherches",
    "Accorde une bénédiction de résistance",
    "Invoque un œuf de familier",
    "Lance des contrats d’expédition",
    "Soigne le village et le joueur",
    "Inscrit une rune sur ton épée",
    "Rejoint ton lit dans ce monde",
    "Emprisonne les bandits du siège",
    "Récolte des plantes enchantées",
    "Négocie un traité commercial",
    "Génère du mana et des cristaux rares"
  };
  static final String[] MOOD = {
    "Nourriture", "Logement", "Sécurité", "Divertissement", "Santé", "Prospérité"
  };
  static final String[] RESOURCE = {
    "Planches",
    "Pierre",
    "Blé",
    "Farine",
    "Pain",
    "Fer",
    "Eau",
    "Herbes",
    "Cristaux",
    "Farine enchantée"
  };
  static final int[] PRICES = {4, 5, 3, 6, 15, 28, 2, 10, 65, 125};

  static ItemStack stack(int i) {
    var s =
        new ItemStack(
            switch (i) {
              case 0 -> Items.OAK_PLANKS;
              case 1 -> Items.STONE;
              case 2 -> Items.WHEAT;
              case 3 -> Mill.item("wheat_flour");
              case 9 -> Mill.item("enchanted_flour");
              case 4 -> Items.BREAD;
              case 5 -> Items.IRON_INGOT;
              case 6 -> Items.WATER_BUCKET;
              case 7 -> Items.ALLIUM;
              case 8 -> Mill.item("mana_crystal");
              default -> throw new IllegalArgumentException();
            });
    return s;
  }

  static final String[] BRANCH = {"Agriculture", "Militaire", "Commerce", "Magie et savoir"};
  static final String[] RESEARCH = {
    "Irrigation",
    "Fermes avancées",
    "Élevage amélioré",
    "Serres couvertes",
    "Fertilité magique",
    "Récolte automatique",
    "Fortifications",
    "Caserne renforcée",
    "Unités d’élite",
    "Tours de défense",
    "Golems royaux",
    "Arsenal avancé",
    "Marché étendu",
    "Routes commerciales",
    "Banque du village",
    "Contrats d’expédition",
    "Taxes et économie",
    "Marché noir contrôlé",
    "Laboratoire d’alchimie",
    "Tour des mages",
    "Runes anciennes",
    "Bibliothèque",
    "Énergie arcanique",
    "Portail magique"
  };
  static final String[] EFFECT = {
    "+2 eau par récolte",
    "+3 blés par récolte",
    "+2 pains par récolte",
    "+2 herbes par récolte",
    "Double le blé",
    "Double les planches et la pierre",
    "+12 en sécurité",
    "Double le recrutement",
    "Double la force des soldats",
    "+10 en sécurité",
    "Déploie un golem de garde",
    "Épées de forge enchantées",
    "Ventes à meilleur prix",
    "Achats moins chers",
    "Intérêts de la banque",
    "Double le gain des expéditions",
    "Revenus par habitant",
    "Contrebande de cristaux",
    "Potion de soins renforcée",
    "Double le mana produit",
    "Rune de niveau supérieur",
    "Durée de recherche réduite",
    "+500 mana maximum",
    "Voyage sans coût en mana"
  };
  static final int[] EXPERT = {11, 6, 8, 4};
  static final String[] BOSS = {"Gorzak", "Malakar", "Valthor", "Aetherion"};
  static final String[] TITLE = {
    "Roi des Gobelins", "Golem corrompu", "Roi maudit", "Dragon du Néant"
  };
  static final int[] DANGER = {5, 6, 8, 10};

  record Citizen(
      String name,
      String role,
      int post,
      String trait,
      String story,
      String tip,
      Item request,
      Item gift) {}

  static final Citizen[] PEOPLE = {
    new Citizen(
        "Aldric",
        "Chef du village",
        0,
        "Juste",
        "J’ai gardé le sceau de notre cité depuis l’exode.",
        "Apporte du chêne. Restaurons la mairie, puis fondons le hameau.",
        Items.OAK_PLANKS,
        Items.EMERALD),
    new Citizen(
        "Thoren",
        "Architecte",
        0,
        "Méticuleux",
        "J’ai dessiné chacune de ces rues avec mon père.",
        "Dépose bois et pierre dans Ressources. Laisse les parcelles libres.",
        Items.STONE,
        Items.BRICKS),
    new Citizen(
        "Elwyn",
        "Meunier",
        2,
        "Patient",
        "Mon grand-père savait lire le vent dans les épis.",
        "Je travaille le jour. Garde du blé en réserve et du mana dès le rang IV.",
        Items.WHEAT,
        Items.BREAD),
    new Citizen(
        "Brondar",
        "Forgeron",
        8,
        "Obstiné",
        "Je reconnais l’acier au son du marteau.",
        "La forge transforme le fer du village en armes et armures.",
        Items.IRON_INGOT,
        Items.CHAIN),
    new Citizen(
        "Lyriana",
        "Archimage",
        18,
        "Visionnaire",
        "J’ai vu le royaume flotter dans une mer d’étoiles.",
        "Notre tour régénère le mana. Étudie les runes pour renforcer ta lame.",
        Items.AMETHYST_SHARD,
        Items.EXPERIENCE_BOTTLE),
    new Citizen(
        "Sylvana",
        "Herboriste",
        27,
        "Rêveuse",
        "Ces fleurs ont survécu à la chute du palais.",
        "Le jardin fournit les herbes dont Morgane a besoin.",
        Items.ALLIUM,
        Items.GLOW_BERRIES),
    new Citizen(
        "Garrick",
        "Capitaine",
        14,
        "Loyal",
        "Je suis le dernier gardien de la porte du nord.",
        "Recrute des soldats avant de défier les quatre seigneurs.",
        Items.ARROW,
        Items.SPECTRAL_ARROW),
    new Citizen(
        "Morgane",
        "Alchimiste",
        17,
        "Curieuse",
        "J’ai appris mes recettes auprès des sorcières de la vallée.",
        "Un peu d’eau et quelques herbes, et tu tiendras debout.",
        Items.GLASS_BOTTLE,
        Items.GLOWSTONE_DUST),
    new Citizen(
        "Dorian",
        "Marchand",
        12,
        "Rusé",
        "Ma caravane a traversé les dunes pour retrouver ce marché.",
        "Vends tes surplus pour payer notre prochain agrandissement.",
        Items.BREAD,
        Items.GOLD_INGOT),
    new Citizen(
        "Kaelen",
        "Aventurier",
        22,
        "Intrépide",
        "J’ai cartographié les chemins au-delà du voile.",
        "Prépare des vivres pour nos expéditions de guilde.",
        Items.TORCH,
        Items.ENDER_PEARL),
    new Citizen(
        "Borin",
        "Mineur",
        7,
        "Tenace",
        "Sous ces pierres, j’ai trouvé les galeries royales.",
        "Agrandis la mine pour fournir davantage de fer à Brondar.",
        Items.COBBLESTONE,
        Items.RAW_IRON),
    new Citizen(
        "Faelan",
        "Agriculteur",
        4,
        "Jovial",
        "J’ai sauvé une poignée de graines pendant la fuite.",
        "Améliore les fermes pour nourrir les habitants et fournir le moulin.",
        Items.WHEAT_SEEDS,
        Items.CARROT),
    new Citizen(
        "Seraphina",
        "Prêtresse",
        20,
        "Bienveillante",
        "J’ai rallumé la première flamme du temple.",
        "Demande ma bénédiction avant une invasion.",
        Items.WHITE_WOOL,
        Items.HONEY_BOTTLE),
    new Citizen(
        "Nyx",
        "Invocateur",
        21,
        "Secret",
        "Un chat de lumière m’a guidé vers le sanctuaire.",
        "Mes invocations demandent des cristaux et du mana.",
        Items.LAPIS_LAZULI,
        Items.AMETHYST_SHARD),
    new Citizen(
        "Valerius",
        "Trésorier",
        13,
        "Prudent",
        "J’ai retrouvé nos registres sous les décombres.",
        "La banque permet de retirer les pièces versées à la trésorerie.",
        Items.PAPER,
        Items.GOLD_NUGGET)
  };
}
