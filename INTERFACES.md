# Interfaces de Starling

Les captures de cette page proviennent du client Forge de vérification (0.23.0, 1.0.0, 1.1.0, 1.1.1, 1.1.2 et 1.2.0). Les soldes et les progressions sont des valeurs de test. Les [règles de progression](FONCTIONNALITES.md) et les [instructions de reproduction](ARCHITECTURE.md#vérification) complètent ces vues.

## Boutique et pass

Les deux parcours se trouvent dans `ShopScreen.java`. Dans `/boutique`, rechercher un produit, modifier la quantité puis vérifier le prix total avant achat ou mise au panier. Les dépôts personnels, les favoris et les promotions ont leurs propres vues. L’administration visible en créatif reste soumise au contrôle du jeu solo.

La page [Acheter des pass](docs/images/shop23.png) regroupe les licences payantes. Le pass Gratuit et le Communautaire sont déjà accessibles. La boutique interne au pass sert aux boosters et aux recharges de quêtes.

![Sélecteur de pass](docs/images/list23.png)

La première page conserve les tailles d’origine. Utiliser **1 / 2 ›** pour voir les deux nouveaux pass dans le [sélecteur](docs/images/list23bis.png), les [licences](docs/images/shop23bis.png) et les [récompenses](docs/images/lots23bis.png). La molette change de page dans le sélecteur et les licences. Dans les récompenses, elle continue de parcourir les niveaux.

Dans `/pass`, choisir **Tous les pass** ou utiliser les flèches pour changer de piste. La bannière situe la saison. Les niveaux et la barre d’XP suivent la piste affichée. Sélectionner un lot accessible ou récupérer les lots disponibles. L’onglet [Récompenses](docs/images/lots23.png) réunit les pistes dans le même tableau. L’historique de saison reste accessible par commande.

| Vue | Action propre à la piste |
|---|---|
| [Classique](docs/images/classic23.png) | Comparer les lots gratuits avec ceux de la piste active. |
| [Communautaire](docs/images/community23.png) | Consulter sa contribution puis retirer ses récompenses. |
| [Mineur](docs/images/miner23.png) | Vérifier les gains d’extraction et le plafond journalier. |
| [Évolutif](docs/images/evo23.png) | Consulter les branches avant de confirmer un choix de chapitre. |
| [Bâtisseur](docs/images/builder23.png) | Vérifier les poses et les objectifs de chantier. |
| [Restaurateur](docs/images/rest23.png) | Ouvrir le plan, vérifier l’étape visible et les quantités requises. |

![Plan de restauration en cours](docs/images/plan23.png)

Dans **Quêtes**, changer de période pour consulter les objectifs, leur avancement et le renouvellement. Le verrou protège une quête au changement de période. Vérifier le nombre de remplacements avant un échange.

## Craft

`CraftScreen` affiche les cartes Facile, Normal et Difficile. Ouvrir un arbre, filtrer par catégorie puis choisir un nœud. Le détail distingue les prérequis, le coût d’étude et la recette. Utiliser le bouton de déblocage pour payer. La recherche, les favoris et la progression permettent de retrouver les fiches. `CraftTracker` affiche l’objectif suivi en jeu. Utiliser `/craft stop` pour le retirer.

## Familiers

`PetScreen` ouvre la collection. Rechercher un nom et choisir une espèce pour afficher le compagnon, ses compétences et son niveau. La garde-robe distingue l’achat d’un accessoire, son application et la sauvegarde d’une tenue. L’incubateur affiche les emplacements et les durées. Vérifier les doublons choisis avant une fusion et les durées avant une expédition.

## Caisses et œufs

`CrateScreen` regroupe le choix de la caisse, le solde de clés, les probabilités, les garanties et le détail des récompenses. Les animations en série des caisses et des œufs utilisent `RevealSequence`. Révéler le lot courant puis passer au suivant, ou accélérer la série. Comparer les gains avec l’historique après une ouverture multiple.

## Lucky Blocks

`LuckyScreen` sépare ouverture, fusion, améliorations, collection, paliers, statistiques, scores personnels et boutique. Vérifier la rareté active et les probabilités ajustées avant l’ouverture.

![Premier lot de la relance scellée](docs/images/seal23.png)

1. Examiner le premier lot. En série, prendre une décision pour chaque bloc.
2. Conserver pour valider immédiatement, ou ouvrir la [confirmation du risque](docs/images/risk23.png). Le deuxième résultat est secret et définitif après confirmation.
3. En cas de fermeture, rouvrir le menu pour reprendre le choix en attente. Consulter [l’historique](docs/images/log23.png) puis les lots en attente si l’inventaire est plein.

## Contrôles lors d’une modification

Vérifier l’alignement des zones cliquables et des textes à plusieurs échelles d’interface, la navigation entre pages, les états vides et bloqués, les quantités maximales et la fermeture en cours d’action. Confirmer dans la sauvegarde le solde et l’état enregistrés après reconnexion. Actualiser les captures touchées en évitant les données de joueurs réels.

## Moulin et nouveaux compagnons

Dans la 1.0, le [titre du moulin](docs/images/mill-title.png) signale la découverte. Le [panneau de restauration](docs/images/mill-repairs.png) présente les coûts restants. **Guide** ferme la fenêtre pour montrer les [blocs à réparer](docs/images/mill-guide.png). Le bouton [Inventaire](docs/images/mill-inventory.png) laisse les entrées et sorties visibles. Les [bonus du pass gratuit](docs/images/mill-pass.png) sont affichés dans les cases existantes.

Clic droit sur le contrôleur ou sur le plan à proximité. [Production](docs/images/mill0.png) permet de restaurer la machine puis de gérer les piles. Les flèches sous la sortie parcourent les pages de neuf cases. [Recettes](docs/images/mill1.png) affiche la durée de base. [Améliorations](docs/images/mill2.png) indique le prochain coût ou le niveau maximal. [Maintenance](docs/images/mill3.png) affiche les dégâts puis l’usure des pièces. [Statistiques](docs/images/mill4.png) indique la production cumulée et permet de changer d’opérateur.

La dernière page de [l’encyclopédie](docs/images/fieldpets.png) regroupe les quatre nouveaux familiers.

## Objets du moulin

Les [19 icônes](docs/images/objets-moulin.png) ont une texture individuelle de 256 × 256 pixels. La dernière représente le contrôleur en inventaire. Dans les caisses, ouvrir **Récompenses**, choisir le filtre des objets et parcourir les pages. Voir [le kit dans la caisse de Noël](docs/images/crate23.png).

## Meunier Arcaniste

Le [bandeau du meunier](docs/images/miller-welcome.png) apparaît quand tu arrives à son étage, à cinq blocs ou moins et à portée de vue. Le portrait accompagne 35 fiches de huit secondes. Le compteur indique la fiche en cours et la barre indique le temps restant. Le clic droit sur le meunier ouvre immédiatement le comptoir.

**← et →** changent de fiche. **↑** alterne pause et lecture. **↓** ferme le bandeau. [Le vent en pause](docs/images/miller-tour-wind.png) · [Les quêtes en lecture automatique](docs/images/miller-tour-quests.png)

Le clic droit sur le [PNJ et sa pièce](docs/images/miller-coin.png) ouvre un écran indépendant. Les quatre onglets sont [Échanger](docs/images/miller-0.png), [Quêtes](docs/images/miller-1.png), [Améliorations](docs/images/miller-2.png) et [Plans](docs/images/miller-3.png). Les prix sont exprimés en pièces. La barre du bas affiche le solde de l’inventaire et la réputation du site. La croix et Échap ferment le dialogue.

## Village évolutif 1.2.0

Un clic droit sur [Aldric](docs/images/village-chief.png) ou la mairie ouvre la gestion. Les boutons de gauche et les actions rapides ouvrent les pages. Le bouton Objets affiche les douze nouveautés. Un clic droit dans la fenêtre revient à l’accueil. La croix et Échap ferment le menu.

[Vue d’ensemble](docs/images/village-tab-0.png) · [Bâtiments](docs/images/village-tab-1.png) · [Habitants](docs/images/village-tab-2.png) · [Ressources](docs/images/village-tab-3.png) · [Quêtes](docs/images/village-tab-4.png) · [Défenses](docs/images/village-tab-5.png) · [Magie et services](docs/images/village-tab-6.png) · [Commerce](docs/images/village-tab-7.png) · [Recherches](docs/images/village-tab-8.png) · [Évolution](docs/images/village-tab-9.png) · [Dialogue](docs/images/village-tab-10.png) · [Objets](docs/images/village-tab-11.png) · [Production](docs/images/village-tab-12.png)

[Village abandonné](docs/images/village-ruins.png) · [Royaume](docs/images/village-kingdom.png) · [Gorzak](docs/images/village-boss-0.png) · [Malakar](docs/images/village-boss-1.png) · [Valthor](docs/images/village-boss-2.png) · [Aetherion](docs/images/village-boss.png) · [Guide](VILLAGE.md)

[Les douze objets dans les caisses](docs/images/village-crate.png) · [Pièces de Starling au niveau 18 du pass](docs/images/village-pass.png)
