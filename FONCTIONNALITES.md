# Fonctionnalités

## Agriculture 1.3.3

Les seize machines posées disposent de cinq niveaux et d’engrenages animés. Le jardin accepte vingt-deux cultures. Les quatre hybrides se croisent sur les deux modèles d’autel et figurent aussi dans les caisses, les Lucky Blocks, les coffres de moulin et le pass gratuit. Voir les [recettes et coûts](SYLVAREA.md).

## Objets 3D et agriculture 1.3.2

Le jeu utilise le même modèle pour chaque bloc de Starling en main et posé. Les récoltes montrent le dernier stade du plant. Les objets à usage spécifique conservent leurs interactions. Les surfaces des outils et des ressources gardent leurs dessins d’origine sur un relief adapté à la silhouette.

Les [16 machines](docs/images/syl-machines.png) assurent six fonctions. Les [18 plantations](docs/images/syl-crops.png) ont quatre stades de croissance. Le [guide](SYLVAREA.md) indique les équivalences des machines et les récompenses du pass gratuit.

## Présentation 1.3.1

Les dix pages du royaume affichent les données de la partie. Les gardiens, les seize elfes, les six machines et les dix cultures ont de nouveaux modèles. Chaque culture traverse quatre stades visuels. Les pavillons, le palais et les habitations changent lors des nouvelles constructions.

Dans Lucky Blocks, le bloc tourne sur le socle pendant le défilement des lots. **Passer** mène au choix entre conserver et relancer. La relance reste masquée jusqu’à sa confirmation. Les caisses retrouvent l’animation illustrée avec le coffre doré et le défilement classique.

## Changements 1.3

Consulter le [guide de Sylvarëa](SYLVAREA.md) pour le royaume, les gardiens, les services, les coûts et la migration.

Un clic droit transfère la pile de caisses, de Lucky Blocks ou d’œufs vers son solde. Une caisse physique donne une clé du même type. La caisse du meunier donne une clé aléatoire par clic. Maintenir la touche d’accroupissement pour poser un Lucky Block. Le stock virtuel est dépensé en premier lors des ouvertures et des fusions. L’animation de tirage peut être passée.

## Boutique et économie

Le joueur ouvre `/boutique`, recherche un objet par son nom, filtre les catégories et trie les prix. Les écrans présentent le prix de référence, la réduction applicable, la quantité, les stocks et les conditions d’usage. Le panier, les favoris, la prévisualisation d’équipement et les alertes accompagnent les achats. La boutique gère les promotions, les codes, les prix variables, les réapprovisionnements et des articles sans limite de stock. Dans **Mes dépôts**, placer le lot en main ou reprendre un ancien lot personnel. Les achats en boutique font progresser les six anciennes quêtes de marché.

- `/money` affiche le solde. Les paiements entre joueurs ont été retirés.
- `/sell hand` et `/sell all` appliquent les règles de revente aux objets admissibles.
- Les points de fidélité financent des conversions et le pass Fidélité. Les crédits et les cristaux de familiers ont leurs usages propres.
- Avec les commandes autorisées, `/eco give`, `/eco set` et `/eco remove` prennent le montant et agissent sur ton solde. Le tableau d’administration permet de gérer articles, stocks, compte et codes. Le mode créatif conditionne la visibilité des écrans d’administration et le serveur intégré contrôle les permissions.

## Pass et quêtes

Les quatorze pistes sont réunies dans `/pass` → **Tous les pass**. L’achat des licences se fait dans `/boutique` → **Acheter des pass**. Les lots déjà retirés restent marqués dans la saison du joueur. Les niveaux de chaque piste ont leurs propres conditions.

| Piste | Progression et accès |
|---|---|
| Gratuit | Accessible par défaut. L’XP de saison est distincte de l’expérience de Minecraft. |
| Premium, Noël, Halloween, Pâques, Été | Licences en monnaie du jeu, récompenses propres et progression de saison partagée. |
| Fidélité | Licence en points, même progression de saison. |
| Communautaire | Gratuit, 500 niveaux alimentés par ton XP. Le niveau du monde existant est repris à la première connexion. |
| Mineur | 100 niveaux. Extraction admissible de minerais naturels avec le bon outil. Plafond de base de 6 000 XP par jour. |
| Évolutif | 100 niveaux liés à l’XP de saison. Choix définitif par chapitre de dix niveaux entre Forge, Familiers et Fortune. |
| Bâtisseur | 100 niveaux. Poses distinctes et chantiers Pont de bois, Tour de garde et Village éclairé. Limite de 400 poses quotidiennes. |
| Restaurateur | 100 niveaux. Cinq plans de réparation en trois étapes, détaillés ci-dessous. |
| Cuisinier | `/pass cuisinier` • 22 000 pièces par défaut. Fabriquer un aliment ou le récupérer en sortie de cuisson rapporte 500 XP de base par aliment distinct. |
| Cartographe | `/pass cartographe` • 24 000 pièces par défaut. Tenir une carte remplie et modifiable couvrant sa position dans la bonne dimension rapporte 1 000 XP de base par biome distinct. |

Le [pass Gratuit](docs/images/mill-pass.png) conserve les lots existants et ajoute un bonus tous les cinq niveaux, sans réinitialiser les paliers déjà réclamés. Si le sac est plein, libérer de la place puis réessayer.

| Niveaux par pas de cinq | Bonus dans l’ordre |
|---|---|
| 5 à 30 | Maïs, orge, riz, sel brut, farine de blé, farine de maïs, par quatre |
| 35 à 60 | Farines d’orge et de riz, sel raffiné, poudres de cacao et de charbon, pâte, par quatre |
| 65 à 95 | Engrenage, meule, huile, axe, kit, plan, caisse du meunier, à l’unité |

Les deux nouvelles pistes comptent 100 niveaux de 1 000 XP et dix découvertes distinctes par jour chacune. La carte est contrôlée toutes les cinq secondes. La progression démarre avant l’achat, la licence permet de réclamer les lots. Chaque niveau rapporte dix fois son numéro en pièces et huit carottes dorées ou huit papiers selon le métier. Chaque dixième niveau remplace ce lot d’objets par deux pommes dorées ou deux perles de l’Ender avec une clé commune.

Les sept pistes classiques commencent avec 100 niveaux, puis cinq prestiges de 50 niveaux permettent d’atteindre 350 niveaux. Les lots comprennent notamment objets, argent, clés, œufs et boosters. Le pass dispose d’un atelier pour les boosters et recharges. Le doublement d’XP intervient au moment de la validation de la quête.

Le catalogue intégré comprend 1 500 quêtes. Les sélections comprennent 10 quotidiennes, 50 hebdomadaires et 150 saisonnières. La progression tient compte des événements de jeu et des quantités admissibles. Verrouiller une quête la protège au renouvellement. Les échanges disposent d’un quota quotidien et d’améliorations.

Les entrées directes comprennent `/pass quests`, `/pass history`, `/pass communautaire`, `/pass mineur`, `/pass evolutif`, `/pass batisseur` et `/pass restaurateur`. Les sous-commandes de `/pass admin` incluent `addxp <XP>`, `setlevel <niveau>`, `premium`, `start`, `stop` et `reload`. Démarrer une saison change la progression active. Sauvegarder le monde avant cette opération.

### Restauration

Le prix initial est de 26 000 pièces, paramètre `price.11`. Les objectifs peuvent progresser avant l’achat. La première pose doit se faire près d’un village reconnu ou à proximité d’un villageois vivant. Le plan est lié à la dimension et à la position de départ, dans un rayon de 16 blocs. Conserver les blocs posés aux étapes précédentes.

| Plan | Première étape | Deuxième étape | Troisième étape |
|---|---|---|---|
| Maison du meunier | 12 planches | 4 escaliers | 4 vitres |
| Puits du village | 10 pierres | 4 clôtures | 6 dalles |
| Forge abandonnée | 12 pierres | 6 blocs de briques | 2 fours |
| Bibliothèque | 12 planches | 6 bibliothèques | 2 lanternes |
| Remparts effondrés | 10 pierres taillées | 6 murets | 4 torches |

Une nouvelle position créditée rapporte 100 XP de base. Terminer un plan ajoute 2 000 XP. Le plafond est de quatre restaurations terminées par jour. Le plan suivant est révélé dans l’ordre du tableau. Recommencer ailleurs oublie le plan en cours et conserve l’XP. La validation repose sur les matériaux et leur position. Elle ne reconnaît pas la forme architecturale d’un bâtiment ni son état d’abandon.

## Moulin en marche

Au deuxième niveau, le [Meunier Arcaniste](MOULIN.md#meunier-arcaniste) explique le fonctionnement du moulin en 35 fiches avant toute interaction. Le [guide du moulin](MOULIN.md) décrit les réparations, les cultures et la production. Le plan du moulin, les pièces, les consommables et les produits de broyage sont intégrés aux études de fabrication.

## Craft et équipements

`/craft` rassemble les recettes publiées par le gestionnaire Minecraft. Les variantes produisant le même objet peuvent être regroupées. Le catalogue de référence contient 928 fiches pour 1 299 recettes, selon les mods et datapacks chargés. Les niveaux Facile, Normal et Difficile organisent les arbres. L’étude combine les prérequis, le niveau, la monnaie et les matériaux. Le joueur doit confirmer l’étude, puis fournir les ingrédients de fabrication.

Le joueur peut conserver un objet verrouillé. La fabrication, la pose, l’équipement, le combat, le minage et les machines prises en charge sont soumis aux contrôles. Le suivi affiche les manques pour l’étude puis les ingrédients du craft. `/craft stop` le désactive. Les paliers de maîtrise sont à 25, 50, 75 et 100 %.

Le parchemin mixte choisit une recette accessible en pondérant les difficultés 60/30/10, renormalisées selon les choix disponibles. Les trois parchemins ciblés peuvent débloquer une recette de leur difficulté même si les prérequis manquent. Les pourcentages affichent deux décimales. Sans choix valide le parchemin est conservé. Un objet reçu seul ne débloque pas son étude.

L’onglet créatif Starling regroupe les ajouts. Le catalogue comprend notamment minerais, lingots, blocs décoratifs, coffres, outils, armes, armures avec rendu porté, consommables, potions, ailes et reliques. Les nouvelles veines utilisent les fichiers de génération dans les nouveaux chunks.

## Familiers

`/familiers`, `/familier` et `/pets` ouvrent une collection de 123 espèces. Les sept raretés vont de Commun à Divin. Les œufs incluent les séries saisonnières, Mystère, Mythique, Boss, Divin, Prisme et Prestige. Les ouvertures en série ont un historique et des animations. Les 24 incubateurs se répartissent sur six pages. L’emplacement numéro N coûte 500 × N $. Les anciens emplacements utilisés ou améliorés restent débloqués. L’éclosion directe reste indépendante.

Les familiers gagnent des niveaux et de l’affection. Le joueur peut les chercher, les renommer, les masquer, les nourrir, les protéger, les équiper et les envoyer en expédition. Les missions, les bonus d’équipe et l’encyclopédie récompensent la collection. La fusion de trois exemplaires admissibles de même espèce et de même grade fait progresser de Normal à Amélioré, Shiny, Rainbow puis Céleste. La garde-robe propose 16 accessoires, cinq emplacements, des favoris et des tenues enregistrées.

Le Corbeau Archiviste mémorise les coffres consultés en étant accroupi. Utiliser `/lucky archive` avec un objet en main. La Loutre Exploratrice collecte des coquillages océaniques. Le Scarabée Mécanique signale les fours sans combustible. Le Griffon du hasard se récupère au palier des 250 Lucky Blocks.

Les quatre [nouveaux familiers](docs/images/fieldpets.png) rejoignent le tirage classique. Leurs talents fonctionnent quand ils sont équipés en survie.

- Le **Crabe serrurier** fouille le sable des plages. Cinq fragments créditent une clé commune.
- Le **Caméléon explorateur** mémorise cinq couleurs d’herbe de biomes et reprend une teinte connue en revenant dans le biome.
- L’**Axolotl sauveteur** rend jusqu’à 120 ticks d’air une fois par plongée. Il faut reprendre tout son souffle pour réarmer le secours.
- La **Luciole éclaireuse** indique avec des particules une zone sombre au sol à cinq blocs maximum. La détection est indicative.

## Caisses, contrats et boss

`/crates` et `/crate` donnent accès aux caisses Commune, Rare, Épique, Légendaire, Mythique, Divine, Noël et Halloween. Le joueur consulte les probabilités, dépense les clés du type choisi, suit les garanties et récupère les récompenses de collection. La séquence animée propose une révélation individuelle et une avance rapide. Les contrats de `/quetes` portent sur l’extraction, les monstres et les boss.

Le Père Noël utilise un modèle et des textures dédiés. L’œuf du boss fonctionne hors difficulté Paisible. Les phases à 70 %, 40 % et 10 % modifient ses attaques et renforts. Les gains incluent notamment équipement de Noël, canne, essences et cadeau. Les tables et commandes d’administration sont à tester dans un monde isolé.

### Objets du moulin dans les tirages

Les 280 objets de Starling apparaissent dans les deux systèmes, dont les 18 objets de survie du moulin détaillés ci-dessous. La pose du contrôleur est réservée à la génération de la structure. Dans une caisse, le jeu tire la rareté selon ses poids et sa garantie habituels, puis choisit parmi les lots équiprobables de cette rareté. La canne exclusive garde sa garantie Divine. Le pourcentage de collection tient compte des nouveaux lots éligibles, les paliers déjà payés restent acquis.

| Rareté du lot | Quantité | Objets |
|---|---:|---|
| Commune | 4 | Maïs, orge, riz |
| Rare | 4 | Sel brut, farine de blé, farine de maïs |
| Épique | 4 | Farine d’orge, farine de riz, sel raffiné |
| Légendaire | 4 | Poudre de cacao, poudre de charbon, pâte |
| Mythique | 1 | Engrenage en fer, meule, huile mécanique |
| Divine | 1 | Axe mécanique, kit de réparation, plan du moulin |

## Lucky Blocks

`/lucky` regroupe huit raretés principales, quatre éditions saisonnières et huit variantes spéciales. Les douze premières variantes sont aussi générées sous terre. Les autres sources incluent boutique, quêtes, boss et pass. La chance de 0 à 100 dépend de l’équipe, de la maîtrise, des talents, du porte-bonheur et de l’élixir. Les 200 entrées configurables correspondent à 20 familles d’effets. Une série de cinq résultats négatifs déclenche par défaut une garantie positive.

- Chaque résultat positif a une chance sur quatre de donner en plus un exemplaire de l’un des objets enregistrés par Starling. Les variantes Géant collectif et Guilde accordent leurs 1 000 $ au joueur seul, sans obligation d’équipe. Si l’inventaire est plein, les objets restent en attente.
- La relance scellée présente le premier lot. Les deux résultats sont fixés dans le monde solo. Conserver valide le premier. Confirmer une relance gratuite valide le second, même inférieur. Chaque bloc n’accorde qu’un résultat et une entrée d’historique. Fermer puis rouvrir le menu permet de reprendre le choix.
- La maîtrise monte à 50. La fusion devient disponible au niveau 10, les ouvertures multiples au niveau 20 et la fabrication avancée au niveau 30. Les fragments et les quantités de blocs dépendent de la recette.
- `/lucky stock` présente paliers, titres et lots en attente. L’historique conserve cent résultats. Les scores personnels portent sur la semaine, le mois ou l’ensemble des ouvertures.
- `/lucky boutique` tient compte des stocks et des limites quotidiennes. Les commandes `/lucky admin give <variante> <nombre>`, `stats` et `reload` exigent une permission d’opérateur.
- Les monstres Lucky demandent une arène autorisée. Le portail ouvre un défi temporaire contre un gardien. Définir les zones à protéger dans la configuration locale.

## Références de données

Les fichiers [Pass-018](Pass-018.csv), [Pass-020](Pass-020.csv), [Pass-022](Pass-022.csv) et [Pass-023](Pass-023.csv) détaillent les lots par génération de pass. Voir aussi le [catalogue des crafts](Crafts-022.csv), les [événements](Lucky-evenements.csv) et la [configuration Lucky de référence](Lucky-exemple.json). Les paramètres locaux peuvent changer ces valeurs.
