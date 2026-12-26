# Architecture de Starling

## Jardin 1.3.3

Les seize blocs utilisent SylGarden.Field. Seul le générateur exécute la simulation. La propriété tier est conservée sur le butin par BlockStateTag. Le prédicat client starling:tier suit les mêmes variantes que les blocs. Les niveaux de même fonction sont regroupés par maximum. Un événement de bloc renouvelle brièvement les animations côté client. GardenRenderer anime les deux engrenages en sens inverse.

HybridSeeds valide les deux mains sur le serveur intégré. Les hybrides prolongent les indices 18 à 21 de SylFarm.product, la fin de MillLoot et les quinze décorations de la liste de bonus du pass. Ne pas déplacer les 59 premières lignes de syl_items.txt. ModelTest vérifie les coûts, les croisements et la production accélérée.

## Catalogue 3D en 1.3.2

- Les JSON Forge et la texture commune sont livrés dans les ressources. Aucun outil d’édition supplémentaire n’est requis pour jouer. Dans une copie de travail avec Node.js et pngjs 7, lancer `node tools/starling_models.cjs` depuis la racine pour régénérer les modèles. Le script réutilise les PNG du mod, les identifiants du catalogue et la géométrie du contrôleur. `tools/syl_models.py` conserve les repères sans objet de la structure et appelle le même générateur.
- Le modèle d’un bloc est le parent de sa représentation en inventaire. Les produits pointent vers le modèle du dernier stade. Les reliefs utilisent la distance au bord des pixels opaques et regroupent les rectangles de profondeur identique. Les autres volumes sont assemblés pièce par pièce. L’atlas de matériaux est `textures/block/syl_workshop.png`.
- `SylGarden.roles` associe les 16 machines aux six indicateurs historiques. Les huit nouvelles récoltes sont ajoutées à la fin de `SylFarm.product`. Les identifiants de caisse de la 1.3.1 conservent leur position dans `MillLoot.ITEMS`. Les variantes de la 1.3.2 suivent. Préserver cet ordre pour toute extension.
- `Pass.millBonus` dessert aussi les nouveaux paliers gratuits. Les 59 entrées de `syl_items.txt` sont suivies des quinze décorations dans l’ordre des indices. Conserver cet ordre pour préserver les bonus. L’aperçu et le paiement emploient la même fonction.
- `verification/ModelTest.java` teste les rôles, une récolte accélérée, un inventaire plein, le double clic, le catalogue et les pages agricoles. `SylTest` rouvre un monde et vérifie le pass et le champ. `SylWorldTest` contrôle la génération naturelle. Ces scénarios se lancent séparément dans une copie de test.

## Rendu de Sylvarëa en 1.3.1

- Les faces de `SylMesh` sont préparées une seule fois par modèle. `SylRenderer` et `SylGuardianRenderer` animent des sous-ensembles autour de pivots locaux. La tête et les accessoires suivent les mouvements des elfes. Le dragon ne dépend plus du modèle des montures.
- `SylScreen` prélève les portraits et vignettes dans les planches d’origine sur une grille de 960 unités de large. Les onglets, prix et boutons partagent le même repère que les clics. `Syl.action` continue de vérifier le service, la réputation et les coûts.
- `LuckyScreen` anime le modèle de bloc et des exemples de lots. Seul le premier résultat scellé alimente la case finale. Fermer ou passer la séquence ne valide aucun tirage. `CrateScreen` réutilise les vues du coffre fermé et ouvert.
- Le générateur historique de jardin est remplacé en 1.3.2. Travailler dans une copie isolée pour les régénérations. Comparer les 59 positions de repères du gabarit avant remplacement.

## Royaume des Cimes et migration 1.3

- Le gabarit `sylvarea.nbt` contient 59 repères persistants. `Syl.Post` recrée les elfes à proximité et mémorise les trésors ouverts. Les sessions de dialogue contrôlent la distance, le PNJ et le jeton à chaque requête.
- `Syl`, `SylFarm`, `SylMagic` et `Sky` conservent la progression dans la section `sylvarea` de la fiche du joueur. `SylGarden.Field` enregistre séparément les cultures placées. `SylScreen` utilise les dix illustrations du dossier `textures/gui/syl`.
- `MillLoot` conserve les 18 indices du moulin. `Crates.bank` migre les entrées 67 à 78 de la 1.2 au premier accès. Le cristal et la farine restent distincts. Les entrées retirées deviennent des éclats. Préserver la correspondance des indices si le catalogue trié est étendu.
- Les générateurs `tools/sylvarea.py` et `tools/syl_models.py` produisent les ressources déjà livrées. Le premier utilise nbtlib. Pour les tests Forge, copier un seul scénario de `verification/` à la fois dans un projet de test isolé. `SylTest` couvre les transactions, le jardin, les entités, les écrans et le rechargement. `SylWorldTest` contrôle les postes et les trésors en génération naturelle.

## Projet Forge

Le module Gradle unique s’appelle `starling`. Le point d’entrée est [Starling.java](src/main/java/fr/starling/Starling.java), annoté `@Mod("starling")`. Les sources de production sont dans `src/main/java/fr/starling`. L’import initial comprend 34 fichiers Java de production et 1 187 fichiers de ressources. Les scripts historiques à la racine restent distincts du code chargé au démarrage.

| Responsabilité | Fichiers Java |
|---|---|
| Registres Forge, onglet créatif, anciens identifiants | `Starling`, `CollectionIndex`, `Relics` |
| Commandes et canal réseau | `Network` |
| Économie, panier et dépôts | `Economy`, `ShopScreen` |
| Progression et missions | `Pass`, `SpecialPasses`, `Restoration` et vues de `ShopScreen` |
| Artisanat | `CraftMastery`, `CraftScreen`, `CraftTracker` |
| Contrôle des menus et machines | `mixin/GridLock`, `MenuLock`, `DispenserLock`, `MachineTick`, `MachineRecipe` |
| Familiers | `Pets`, `PetScreen`, `Companion`, `CompanionRenderer`, `Wardrobe`, `Adventures` |
| Caisses et animations d’ouverture | `Crates`, `CrateScreen`, `RevealSequence` |
| Lucky Blocks et parchemins | `LuckRules`, `LuckyContent`, `Lucky`, `LuckyEffects`, `LuckyScreen` |
| Boss, équipements et rendu | `Santa`, `SantaRenderer`, `FlightTextures` |

## Jeu solo

Minecraft utilise un serveur intégré pour la simulation locale et les sauvegardes. Le canal Forge communique avec cette instance dans le même processus. Le point d’entrée refuse un environnement dédié. Les mixins client `SoloGame`, `LocalConnection` et `LocalWorld` désactivent respectivement le multijoueur, les connexions directes et la publication LAN, y compris via `/publish`.

`SpecialPasses` initialise une fois `special.communityXP` avec le total de saison historique puis progresse localement. Les dépôts restent sous la clé `market` et seul le propriétaire peut les retirer. Les quêtes `market` comptent une transaction de boutique réussie. Les anciens cadeaux déjà enregistrés restent récupérables.

`MillLoot` partage une liste ordonnée entre Lucky et les caisses. Les identifiants historiques 0 à 48 sont conservés. Les lots 49 à 66 ajoutent trois objets par rareté. La rareté se calcule avec `Crates.rank`, y compris dans le récapitulatif. Les tirages Lucky enregistrent l’éventuel bonus `mill` dans chaque choix scellé avant affichage. Un ancien tirage sans ce champ reste valide.

## Flux de jeu

1. Les enregistrements se font sur le bus de chargement du mod. Les actions de jeu et les commandes utilisent les événements Forge.
2. Une commande locale prépare la vue initiale. Le client reçoit des données NBT par le canal `starling:shop` et affiche l’écran correspondant.
3. Une action envoie un identifiant de session, une opération, une cible, une quantité et du texte. `Network` traite les demandes sur le thread principal, contrôle la session et distribue l’opération au domaine concerné.
4. Le serveur intégré lit l’état réel du joueur. Pour les opérations utilisant `Economy.Bag`, les changements d’inventaire sont simulés avant validation. Les coûts et limites sont recalculés côté serveur. Les choix Lucky en attente sont conservés sans révéler le deuxième résultat au client.
5. Le serveur intégré renvoie une vue actualisée. Tester dans un monde solo après toute modification du protocole.

## Données persistantes

Les sauvegardes `SavedData` sont attachées aux données du monde principal. Les clés des joueurs reposent sur leurs UUID.

| Stockage | Données |
|---|---|
| `starling_market` | Profils, soldes, dépôts, codes, saison, catalogue, progression du pass et du craft, caisses et données Lucky |
| `starling_pets` | Collection, équipe, niveau, affection, tenues, incubation, missions et expéditions |
| NBT des machines | Attribution à un joueur quand la machine est prise en charge par les contrôles de craft |

Les clés historiques telles que `lucky22` sont conservées. Les indices des pass, lots et espèces font partie du format des sauvegardes. Avant une migration, sauvegarder un monde de test représentatif et documenter la conversion. Le dépôt ne contient aucune donnée de joueur réel.

## Ressources et paramètres

- `src/main/resources/META-INF/mods.toml`, `pack.mcmeta` et `starling.mixins.json` décrivent le mod, le pack et les cinq mixins. Le manifeste Gradle déclare le fichier de mixins.
- `assets/starling` comprend les langues, états de blocs, 173 modèles d’objets et 46 modèles de blocs à l’import. Les textures vont dans `textures/{block,item,entity,models,gui}`.
- `companions.txt` est le catalogue chargé par le jeu. `assets/starling/companions.json`, `costumes.json` et `santa.json` décrivent les volumes des modèles. Les portraits numériques suivent l’ordre des espèces.
- `data/starling` rassemble recettes, progrès, butin, génération et modificateurs de biomes. `data/forge` et `data/minecraft` contiennent les tags.
- `starling-pass-09.properties` est la configuration fournie. `legacy12.properties` et `defaults15.properties` servent aux migrations. `LuckRules.defaults()` fournit les valeurs initiales Lucky. `Lucky-exemple.json` est une copie de référence.
- Les CSV, les guides datés par version et `roster.txt` documentent le contenu ou servent aux scripts. Les fichiers distribués dans le JAR proviennent de `src/main/resources`.

## Dépendances

Le wrapper Gradle 8.8, ses deux lanceurs et son JAR sont inclus. `settings.gradle` déclare les dépôts. `build.gradle` fixe ForgeGradle 6.0.36, Forge 1.20.1-47.3.0 et les mappings officiels 1.20.1, configure Java 17 et lie la réobfuscation à la tâche `jar`. Utiliser la version Forge de compilation pour reproduire les tests.

Les scripts historiques de création artistique ont été conservés avec leurs entrées. L’environnement d’import fournissait Node.js 24, `@napi-rs/canvas` 0.1.100, Python 3 et Pillow 13.0.0. Certains scripts demandent les polices Noto Serif et DejaVu Sans. Plusieurs utilisent des chemins relatifs hors du dossier courant ou réécrivent des fichiers entiers. Les exécuter uniquement dans une copie isolée après lecture de leurs entrées et sorties. Ils ne sont pas requis pour compiler et ne constituent pas une chaîne de régénération intégrale.

## Vérification

Depuis la racine, compiler avec `./gradlew clean build`. Exécuter `python3 tools/verify_snapshot.py` pour contrôler le wrapper, les JSON, les PNG, les modèles, les versions et la correspondance des classes et ressources dans le JAR. L’option `--sources-only` s’utilise avant compilation. `python3 check22.py` contrôle les prix et les dépendances du catalogue CSV historique. Les autres scripts numérotés restent attachés à leur version.

Le scénario graphique ne s’exécute pas avec la tâche Gradle `test`. Pour le reproduire dans un clone jetable avec un affichage disponible, utiliser les commandes suivantes.

```sh
mkdir -p run
cp verification/options.txt run/options.txt
cp verification/ClientTest.java src/main/java/fr/starling/ClientTest.java
./gradlew runClient
```

Le scénario crée une partie plate, simule des soldes et du contenu, teste des parcours solo et écrit ses captures dans `run`. Vérifier les messages `CHECK23`, dont `CHECK23 sealed UI, network OK`, `CHECK23 crate UI OK` et `CHECK23 saved world, pending roll and crate delivered once OK`, et l’absence d’erreur d’assertion. Ne jamais distribuer un binaire issu de cette copie. Compiler la version livrable depuis un arbre propre. Les notices plus anciennes du dossier `verification` restent archivées avec les sources d’origine.

## Moulin, métiers et familiers

`Mill` enregistre le bloc, les cultures et le plan. `MillEngine` persiste dans le chunk avec son inventaire, ses compteurs de durabilité et la progression du cycle en unités de 1/160 s. Le serveur intégré vérifie les études de l’opérateur, les quantités et l’espace avant de consommer. Les entonnoirs utilisent des capacités Forge par face. `Milling` décrit les recettes de type `starling:milling` accessibles au catalogue. `MillMenu` synchronise les cases et les indicateurs de `MillScreen`.

La structure utilise un pool jigsaw à une pièce. Pour modifier la tour, installer nbtlib 2 dans un environnement Python séparé et lancer `python3 tools/windmill.py` à la racine. Conserver les coordonnées relatives utilisées par `MillEngine.restore`. Les fichiers générés sont versionnés. Le réglage de fréquence figure dans `data/starling/worldgen/structure_set/windmill.json`.

Les deux métiers utilisent les indices 12 et 13 et les prix `price.12` et `price.13`. Les découvertes quotidiennes sont personnelles et limitées à dix par métier. `FieldPets` traite les indices 119 à 122 sans modifier le griffon à l’indice 118.

### Vérifications supplémentaires

Répéter la procédure graphique dans une copie isolée pour chaque scénario, en remplaçant le fichier ClientTest par un seul autre scénario à la fois. Ne jamais intégrer les scénarios au JAR distribué.

- `verification/MillTest.java` vérifie les six étapes, les coûts, l’étude verrouillée, le plan, les capacités Forge, les neuf transformations, les vitesses, la maintenance, la persistance NBT et les deux licences. Attendre `MILL OK`, `MILL UI OK` et `PETS UI OK`.
- `verification/WindmillWorldTest.java` utilise le monde standard de graine 9218 avec structures. Régler la distance d’affichage à cinq chunks pour la capture. Vérifier `NATURAL MILL OK` puis `run/windmill.png`. Le test localise une structure générée par Minecraft et vérifie son contrôleur.

## Moulin arcanique 1.0

- `MillSites` lit la pièce enregistrée par la génération du monde et applique sa rotation au masque des blocs du modèle NBT. Les événements Forge filtrent le minage, les pistons et les explosions. `mixin/MillProtection` intercepte la destruction et le remplacement sur le serveur intégré. Une réparation autorise uniquement la position en cours. Les zones vides restent libres.
- `MillEngine.Target` associe emplacement, bloc d’origine, remplacement et coût. Le masque `Installed` du contrôleur conserve les poses manuelles de l’étape et transite par deux entiers courts du menu. Les coûts restants sont recalculés côté jeu.
- `MillTreasure` définit l’entrée de butin `starling:mill_item`. Vanilla tire les lots, répartit les piles et conserve le résultat. `MillLootVersion` distingue les nouvelles structures et les anciennes réserves à traiter une fois. Le nom de la table est `starling:chests/windmill`.
- `Pass.millBonus` ajoute une pile au lot du pass Gratuit. La simulation d’inventaire précède la validation du lot complet. Les identifiants des pistes et les marques de retrait restent stables.
- `MillTest` exporte le registre actif dans `run/Loot-Moulin-1.0.csv`. Le comparer au fichier à la racine du dépôt. `WindmillWorldTest` vérifie la structure générée, la protection, la reprise des réserves et les réparations. `ClientTest` vérifie aussi l’aperçu au niveau 95. Exécuter chaque scénario dans une copie isolée avec un seul fichier de test à la fois.

## Modèle du contrôleur 1.0.1

Le bloc utilise un modèle JSON orienté vers le nord. Les variantes de `blockstates/windmill.json` suivent la propriété `Mill.FACING`. Le modèle utilise les coordonnées UV de `textures/item/windmill.png` pour ses pièces. La texture historique du bloc reste celle des particules. La géométrie visuelle laisse apparaître les blocs voisins grâce à `noOcclusion()`. La collision, le clic droit et les données de sauvegarde sont inchangés.

Pour modifier les pièces, éditer `tools/mill_controller.py` puis lancer `python3 tools/mill_controller.py`. Le script écrit uniquement le modèle du bloc. Les rectangles de texture du script sont exprimés en pixels de l’illustration 256 × 256. `verification/MillTest.java` contrôle dans Forge la texture et la position du cristal pour chaque orientation.

## Meunier Arcaniste 1.1.2

- `Miller.attend` vérifie les abords du contrôleur et la structure naturelle tous les 40 ticks. Le champ `Miller.Corner` conserve le premier coin libre parmi quatre emplacements latéraux, en priorité près du tonneau. L’ancien indice `Station` de la 1.1.0 est ignoré afin de chercher un coin une seule fois. Le PNJ est recréé à cet emplacement au chargement. Son mouvement et sa vitesse sont bloqués, avec retour à la position initiale si une autre mécanique change ses coordonnées. Son modèle en volumes réutilise le rendu de Starling avec une fiole et une gemme lumineuses.
- `MillEngine` enregistre dans `Miller` les cinq compteurs de contrats, les références des statistiques de fabrication et de minage et le broyage local. Sans cette clé, le premier clic initialise ces compteurs. Les indices du catalogue et l’ordre des tirages déterminent la compatibilité des sauvegardes.
- `MillerWelcome` déroule 35 fiches localisées côté client, à raison de 160 ticks visibles par sujet. Les flèches ne pilotent la visite que lorsque son bandeau est visible. L’approche à cinq blocs la déclenche. Au-delà de sept blocs ou de deux blocs en hauteur, elle se ferme. Au-delà de neuf blocs ou de quatre blocs en hauteur, une nouvelle approche peut la relancer. Aucune lecture ne modifie la sauvegarde. Seul le clic droit ouvre une session et initialise les contrats.
- `MillerLedger` mélange cinq séries indépendantes de 300 objectifs avec la graine du monde, la dimension et la position. Chaque contrat associe une cible et une livraison. La dernière famille utilise neuf résultats de recette et un objectif toutes recettes confondues.
- `Network.Session` lie le dialogue au PNJ. Chaque transaction vérifie la proximité et l’offre côté serveur intégré, puis renouvelle le jeton. `Economy.Bag` simule les retraits et ajouts avant validation. L’écran ne reçoit que cinq identifiants de contrats et dix offres.
- `MillTest` exporte le catalogue dans `run/Quetes-Meunier.csv` et le registre des objets dans `run/Loot-Moulin-1.0.csv`. `WindmillWorldTest` teste les fiches, les touches, le clic droit et la persistance dans un monde naturel. Pour ajouter un sujet, compléter `TOPICS` et les deux traductions `starling.miller.tour.<sujet>` avec un titre puis trois lignes séparés par des sauts de ligne. `tools/verify_snapshot.py` contrôle les deux langues.
