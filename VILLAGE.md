# Le village évolutif de Starling

Version solo 1.2.0 pour Minecraft Java 1.20.1 avec Forge 47.3.0. Les captures proviennent du client de vérification. La progression y est accélérée pour montrer les derniers rangs.

## Trouver la mairie et lancer le premier chantier

Dans des régions encore inexplorées, cherche un quadrillage de routes, des maisons en ruine et un puits sec dans les plaines, les plaines de tournesols, la savane ou les prairies. Une tentative de génération par région de 32 × 32 chunks, une séparation de 14 chunks et une exclusion autour des villages vanilla limitent la densité. Le biome et les autres structures influencent le résultat. Les villages Minecraft ordinaires restent indépendants.

![Village abandonné](docs/images/village-ruins.png)

1. Approche des deux lanternes et des particules au centre. Aldric et Thoren encadrent la reconstruction. Fais un clic droit sur Aldric ou sur la table de la mairie, main vide.
2. Apporte **12 planches de chêne et 8 blocs de pierre** (pierre obtenue en cuisant des pierres brutes, identifiant `minecraft:stone`). Dans **Quêtes**, livre quatre planches à Aldric pour gagner 100 XP et 300 pièces.
3. Dans **Ressources**, sélectionne la quantité 8 et dépose les huit autres planches et les huit pierres. Ouvre **Bâtiments**, puis lance le chantier de la mairie. Il rapporte 500 XP.
4. Dans **Évolution**, passe au hameau pour 250 pièces. Thoren monte les premiers rangs des bâtiments débloqués, un chantier à la fois. Les bâtiments deviennent actifs quand le dernier bloc est en place.
5. Pour les améliorations, chaque rang coûte huit planches et huit pierres multipliées par le rang visé. Il faut donc 16 de chaque pour le rang II puis 24, 32 et 40. Le rang maximal est le plus petit nombre entre le niveau du village et cinq.

Les parcelles sont fixes. Si la pose est interrompue, lis le message en bas de l’écran, libère le passage ou retire le bloc indiqué. Le jeu vérifie l’emplacement avant paiement et de nouveau pendant les travaux. Laisse les zones en construction chargées. Le chantier reprend au chargement du village.

## Dix étapes de développement

![Gestion du village](docs/images/village-tab-0.png)

| Niveau | XP cumulée | Pièces | Plafond | Bâtiments débloqués |
|---|---:|---:|---:|---|
| 1 · Village abandonné | 0 | 0 | 0 | Mairie |
| 2 · Hameau | 500 | 250 | 5 | Habitation, ferme, scierie, carrière, entrepôt, puits |
| 3 · Village agricole | 1 500 | 750 | 10 | Moulin, boulangerie, mine, forge |
| 4 · Village marchand | 3 000 | 2 000 | 20 | Auberge, marché, écurie |
| 5 · Village fortifié | 5 000 | 5 000 | 35 | Caserne, tour de garde et remparts, infirmerie, prison |
| 6 · Village arcanique | 7 000 | 10 000 | 60 | Laboratoire, tour des mages, bibliothèque, temple, jardin enchanté |
| 7 · Bourg prospère | 10 000 | 25 000 | 100 | Banque, guilde, atelier runique |
| 8 · Cité royale | 20 000 | 50 000 | 150 | Château et traités commerciaux |
| 9 · Cité mystique | 50 000 | 100 000 | 200 | Portail vers le lit, sanctuaire de familiers |
| 10 · Royaume légendaire | 100 000 | 250 000 | 300 | Cœur arcanique, expéditions dimensionnelles et Aetherion |

Les XP restent acquises. Termine les ouvrages d’un niveau avant le suivant. Le logement et les places des spécialistes limitent les recrutements. Le château s’améliore jusqu’au rang V. Le royaume se construit au sol. Les paysages du menu sont des illustrations de progression.

## Habitants et services

![Les quinze spécialistes](docs/images/village-tab-2.png)

Chaque spécialiste propose une histoire, un conseil, un échange avec stock personnel et une mission de livraison renouvelable de 4 à 8 unités. Les contrats et les stocks sont propres au village. Chaque livraison augmente la compétence de deux points, jusqu’à 100. Le rendement des échanges progresse tous les 30 points. La compétence de Thoren progresse aussi à chaque chantier. Les spécialistes de production travaillent le jour. Aldric, Thoren et Garrick restent disponibles de nuit.

La mairie gère les contrats, les finances et les services à distance dans le village. Le menu **Habitants** affiche aussi les fiches des spécialistes à venir. Les habitants ordinaires et les gardes sont comptabilisés dans la simulation. Pour limiter le nombre d’entités, huit habitants ordinaires et cinq sentinelles au maximum représentent ces effectifs à l’écran, en plus des spécialistes, de l’émissaire et des golems royaux.

**Magie** regroupe les services payés sur les réserves du village. Le portail exige un lit accessible dans le même monde. Les expéditions sont des missions de guilde de 180 secondes avec retour de ressources. Au niveau 10, elles demandent aussi 100 mana. Les traités du château ajoutent des revenus. Une caravane peut faire halte au marché de jour.

## Ressources, bonheur et production

![Production du moulin et de la boulangerie](docs/images/village-tab-12.png)

Chaque mairie possède ses propres réserves et sa trésorerie. La capacité initiale est de 128 unités par produit. Chaque rang de l’entrepôt ajoute 512 unités. La banque permet de retirer les versements. Une unité du solde de la boutique équivaut à une pièce de trésorerie. Les pièces d’échange du Meunier Arcaniste restent séparées.

Le bouton **Produire** indique la progression du moulin et permet de suspendre la boulangerie pour garder la farine. Le moulin du village consomme un blé par farine. Avec Elwyn en service et un rendement normal, ses cinq rangs donnent 16, 32, 64, 128 et 256 farines par heure de fonctionnement. Les rangs IV et V consomment deux mana par tour. Au rang V, chaque tour a une chance sur huit d’ajouter une farine enchantée. Le [moulin arcanique indépendant](MOULIN.md) conserve ses règles.

Nourriture, logement, sécurité, divertissement, santé et prospérité donnent le bonheur moyen. De 0 à 20 %, un habitant ordinaire peut partir à chaque entretien. Jusqu’à 40 %, la production tombe à 50 %. Elle atteint 75 % de 41 à 60, 100 % de 61 à 80, 115 % de 81 à 99 et 125 % à 100. Les horloges avancent dans les chunks actifs. Les inventaires pleins empêchent les retraits sans perte de la réserve.

## Recherches et défense

Les [24 recherches](docs/images/village-tab-8.png) se répartissent entre Faelan pour l’agriculture, Garrick pour l’armée, Dorian pour le commerce et Lyriana pour la magie. Sélectionne une technologie pour lire ses effets, le coût en pierre, en pièces et éventuellement en mana, puis confirme. Les deux colonnes de chaque branche se lisent de haut en bas. La progression attend le retour du spécialiste. La bibliothèque et les recherches de savoir réduisent les délais.

Des bandits attaquent à partir du niveau 5 en présence du joueur, hors difficulté Paisible. Les soldats, les golems et la prison contribuent à la défense. Les victoires rapportent des pièces et des XP. **Défenses** lance un siège à la demande. Les quatre [boss](docs/images/village-tab-5.png) ont des pouvoirs différents. Gorzak accélère, Malakar frappe le sol, Valthor inflige le flétrissement et Aetherion embrase sa cible. Leurs récompenses incluent respectivement une bannière royale, un engrenage arcanique, un sceau royal et un cœur du village.

## Douze objets du village

![Galerie des objets en jeu](docs/images/village-tab-11.png)

Ouvre **Objets** dans la barre supérieure pour retrouver les douze objets. Les [recettes](src/main/resources/data/starling/recipes/village) sont sans forme et passent par les études de `/craft`. Les fournitures s’utilisent par clic droit sur la mairie. Le plan et le coffre peuvent s’utiliser en main.

| Objet | Ingrédients | Usage |
|---|---|---|
| Plan de construction | 2 papiers, colorant bleu, poche d’encre | Ouvrir la mairie à six blocs |
| Sceau royal | Lingot d’or, rayon de miel, colorant rouge | 500 pièces |
| Cristal de mana | 2 éclats d’améthyste, lapis-lazuli | 50 mana |
| Marteau du bâtisseur | Lingots de fer et d’or, bâton, cristal de mana | Avancer le chantier sans consommer le marteau |
| Pièces de Starling | 3 lingots d’or et sceau royal | 250 pièces |
| Cœur du village | Diamant, cœur de la mer, cristal de mana | Restaurer la santé du village et le mana |
| Rune de prospérité | Ardoise des abîmes sculptée, poche d’encre luisante, cristal de mana | 1 000 pièces par rang du marché |
| Bannière royale | Bannière violette, sceau royal, pépite d’or | Recruter un garde si une place est disponible |
| Coffre de prospérité | Coffre, rune de prospérité, sceau royal | Deux objets « Pièces de Starling », trois cristaux de mana et un œuf mystère |
| Farine enchantée | Farine de blé, cristal de mana, sucre | Ajouter huit pains aux réserves |
| Contrat de village | Papier, plume et sceau royal | 500 XP |
| Engrenage arcanique | Engrenage en fer, cristal de mana, lingot d’or | Avancer la recherche de 30 secondes |

Le pass gratuit donne un objet du village tous les cinq niveaux, du niveau 8 au niveau 63. Les douze objets participent aussi aux tirages Lucky et aux caisses. Chaque [réserve du village](src/main/resources/data/starling/loot_tables/chests/lost_village.json) remplit ses 27 cases au premier accès avec quatre lots du village, un Lucky Block, une caisse du meunier, un œuf de familier et vingt tirages généraux. Les huit réserves sont indépendantes. Les vider ne relance aucun tirage.
