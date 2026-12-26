# Moulin en marche

![Moulin près du village dans le monde de vérification](docs/images/windmill.png)

## Trouver le contrôleur

Explore des **chunks encore jamais générés** dans les plaines, les plaines de tournesols, les plaines enneigées, les prairies ou les savanes. Les moulins peuvent apparaître près des villages. Ils ne dépendent pas de la présence d’un village. Une tentative par région de 24 × 24 chunks, avec une séparation réglée à 10 chunks, limite leur densité. Le biome peut faire échouer une tentative.

Entre par le tapis violet et monte l’échelle jusqu’au deuxième niveau. Fais un **clic droit sur le bloc lumineux marqué de pales**. Le plan du moulin (papier, engrenage et poche d’encre) ouvre aussi un contrôleur à huit blocs maximum par clic droit en main. Le contrôleur lui-même se découvre dans la structure. Il ne se fabrique pas. Même si tu trouves son objet parmi les récompenses, seule la génération du moulin installe la machine.

Depuis la 1.0.1, le contrôleur installé reprend le bois, les renforts violets, les pales dorées ajourées et le cristal bleu de l’objet en main. Le changement est visible dans les moulins déjà générés dès le chargement du monde.

![Contrôleur installé et objet en main dans le client Forge](docs/images/controller-hand.png)

[Voir de face](docs/images/controller-front.png) · [Voir de trois quarts](docs/images/controller-angle.png)

Les [18 objets de survie du moulin](FONCTIONNALITES.md#objets-du-moulin-dans-les-tirages) se trouvent aussi parmi les récompenses Lucky et les caisses. Le contrôleur et les matériaux des six étapes de restauration sont utilisables directement. Les autres règles de `/craft` restent applicables.

![Pièces mécaniques, récoltes, ingrédients et contrôleur](docs/images/objets-moulin.png)

## Meunier Arcaniste

![Le meunier au deuxième niveau](docs/images/miller-npc.png)

Au deuxième niveau, cherche le meunier dans le coin près du tonneau. Si ce coin est occupé lors de sa première apparition, il choisit un autre coin libre. Il se tourne vers toi et reste à sa place. Les poussées et les pistons ne le déplacent pas. Le contrôleur mémorise son coin. Si celui-ci est bloqué au rechargement, dégage les deux blocs de hauteur à cet endroit.

Approche-toi à cinq blocs ou moins, sans obstacle entre vous. Le meunier commence sa visite par écrit. Un **clic droit sur lui** ouvre immédiatement le comptoir et met fin à la visite. Tu peux donc lui parler sans attendre la dernière fiche. Lire les explications ne lance aucune quête.

Les 35 fiches avancent toutes les huit secondes. **← et →** changent de sujet, même en pause. **↑** suspend ou reprend la lecture. **↓** ferme le bandeau. Pour accéder rapidement aux échanges, pars de la première fiche et appuie trois fois sur **←**. Si tu ouvres l’inventaire ou masques l’interface, le compte à rebours se suspend.

| Fiches | Ce que le meunier te montre |
|---|---|
| 1 à 6 | Visite du bâtiment protégé, butin, caisse, contrôleur et plan |
| 7 à 11 | Restauration, repères de pose, matériaux et mise en marche |
| 12 à 16 | Déblocages, stockage, entonnoirs, [vent](docs/images/miller-tour-wind.png) et météo |
| 17 à 21 | Semis, neuf recettes de broyage, cuisine et vente |
| 22 à 28 | Niveaux, coûts, statistiques, usure, huile, pannes et réparation |
| 29 à 35 | [Quêtes](docs/images/miller-tour-quests.png), livraisons, réputation, pièces, échanges, plans et pass |

La visite se termine à la dernière fiche ou si tu t’éloignes. Pour la revoir depuis le début, change d’étage ou éloigne-toi de plus de neuf blocs, puis reviens.

![Présentation à l’approche du meunier](docs/images/miller-welcome.png)

Les moulins naturels déjà découverts conservent leurs offres, leur réputation et leurs contrats. À la première visite depuis la mise à jour 1.1.1, le meunier quitte son ancien poste près du contrôleur pour s’installer dans un coin libre. Il peut mettre deux secondes à apparaître.

### Cinq contrats à la fois

Le premier clic droit lance cinq quêtes, une par famille. Les [1 500 contrats du meunier](Quetes-Meunier.csv) associent chacun un objectif à une livraison complémentaire. Les deux premières familles demandent de donner les deux piles. Pour les trois autres, accomplis l’objectif puis apporte uniquement la fourniture indiquée sur la deuxième ligne.

| Famille | Objectif | Variantes |
|---|---|---:|
| Les greniers | Livrer des vivres et une fourniture | 300 |
| La charpente | Livrer des matériaux et une fourniture | 300 |
| L’atelier | Fabriquer un objet puis livrer une fourniture | 300 |
| La carrière | Extraire un type de bloc puis livrer une fourniture | 300 |
| Les meules | Produire dans ce moulin puis livrer une fourniture | 300 |

Les fabrications et les extractions utilisent tes statistiques Minecraft depuis l’activation du contrat. Pour les meules, la production automatique compte aussi. L’icône de meule indique que toutes les recettes conviennent. Rouvre le dialogue pour actualiser les compteurs. Place les livraisons dans ton inventaire principal ou dans ta barre rapide. Laisse de la place pour les pièces.

Survole les icônes de l’objectif pour lire les détails. **Valider** donne 4 à 12 pièces et 10 points de réputation locale, jusqu’à 1 000 points. Seule la ligne validée change. Chaque famille parcourt ses 300 contrats avant de recommencer. Chaque moulin conserve son ordre et sa progression dans la sauvegarde. Un même contrat peut revenir dans un autre moulin.

![Contrats locaux](docs/images/miller-1.png)

### Pièces et comptoir

Une **pièce d’échange** est un objet physique empilable par 64. Elle est valable chez tous les meuniers. Elle rejoint aussi le tirage général des coffres du moulin, qui inclut tous les objets actifs.

- [Échanger](docs/images/miller-0.png) propose trois articles Starling, une variante de Lucky Block et une caisse du meunier. Le clic droit sur cette caisse donne toujours une clé aléatoire.
- [Plans](docs/images/miller-3.png) vend le plan du moulin et quatre composants ou consommables mécaniques.
- [Améliorations](docs/images/miller-2.png) accède au contrôleur, à l’entretien et à la montée de niveau. Ces opérations utilisent les matériaux habituels du moulin.

Les sélections et les tarifs sont propres à chaque lieu et stables après rechargement. Des articles peuvent être communs à plusieurs sites. Un achat ne modifie pas les règles de déblocage de l’artisanat.

## Découverte et protection

Le titre **Moulin arcanique** apparaît quand tu entres dans la zone de la structure. Il peut revenir après une sortie et une nouvelle visite. Les blocs du plan sont protégés, y compris les pales, les rangements et le contrôleur. Tu peux toujours ouvrir les coffres et retirer les blocs que tu as placés dans les espaces libres.

![Titre de découverte](docs/images/mill-title.png)

## Butin

Chaque étage abrite un coffre et un tonneau. Le tonneau restauré à l’étape 2 s’ajoute à ces huit réserves. Chaque contenant tire indépendamment ses 27 piles au premier accès. Le vider et le rouvrir ne relance aucun tirage. Les mêmes objets peuvent apparaître dans plusieurs tirages.

| Cases par contenant | Sélection | Quantité par pile |
|---:|---|---:|
| 1 | Un des 20 Lucky Blocks | 1 à 8 |
| 1 | Caisse du meunier | 1 à 4 |
| 1 | Une des 13 variantes d’œuf de familier | 1 à 8 |
| 24 | Tous les objets actifs enregistrés par Minecraft, Starling et les autres mods, sauf l’air | 1 à 64 dans la limite de l’objet |

Un clic droit sur la **Caisse du meunier** consomme une caisse, crédite une clé aléatoire parmi les huit types sans ouvrir de menu. Les règles de déblocage de `/craft` restent applicables aux objets trouvés.

La [table JSON](src/main/resources/data/starling/loot_tables/chests/windmill.json) règle les tirages. Le [catalogue CSV](Loot-Moulin-1.0.csv) recense les 1 530 objets actifs de la partie de test. L’installation d’autres mods peut modifier la liste. La sélection générale inclut les objets techniques. Elle ne garantit ni enchantements ni données particulières des objets.

![Coffre du moulin](docs/images/mill-chest.png)

Pour les anciens moulins naturels, les tonneaux vides aux positions d’origine reçoivent la table une seule fois au chargement. Les réserves déjà utilisées avec du contenu sont préservées. Les anciens tonneaux gardent leur apparence.

## Remettre le moulin en service

Consulte **Maintenance** pour le diagnostic et **Production** pour fournir les matériaux. Les pièces et les produits s’étudient dans `/craft`. Les matériaux doivent se trouver dans l’inventaire principal ou la barre rapide.

| Étape | Action ou fournitures |
|---|---|
| 1. Nettoyage | Dégager les toiles et le mécanisme |
| 2. Bâtiment | 12 planches de chêne, 8 briques de pierre et 1 coffre |
| 3. Mécanique | 16 lingots de cuivre, 4 engrenages en fer et 1 axe mécanique |
| 4. Pales | 24 laines blanches |
| 5. Broyage | 2 meules en pierre |
| 6. Démarrage | Activer et effectuer un premier broyage pour autoriser les améliorations |

Aux étapes 2 et 4, utilise **Guide** pour faire apparaître des particules cyan puis fais un clic droit sur un bloc signalé avec le matériau indiqué en main. La barre d’action précise sa position et la quantité à tenir. Le guide privilégie le matériau tenu. Le bouton désactive aussi le guidage si tu le sélectionnes à nouveau. Il s’arrête en fin d’étape ou à 36 blocs du contrôleur.

- Chaque mur fissuré demande 4 briques de pierre. Chacune des deux poutres et chacune des deux parties du toit demandent 3 planches de chêne.
- Utilise un coffre sur le composteur endommagé et une laine blanche sur chaque panneau gris des pales.
- Pour les endroits difficiles à atteindre, retourne au contrôleur et choisis **Installer**. Seuls les matériaux restants seront débités. Les autres étapes se valident au contrôleur.

![Guide de pose](docs/images/mill-guide.png)

Les pales extérieures restent statiques.

## Produire

![Production et stockage](docs/images/mill0.png)

Le moulin fonctionne sans combustible dans les chunks actifs. Ouvre **Inventaire** pour afficher tes objets. Charge les neuf cases de gauche ou utilise un entonnoir au-dessus ou sur un côté. Les produits sortent en dessous. Les flèches changent la page de stockage. En cas de verrou, étudie le produit et sa matière première, puis choisis **Statistiques → Utiliser mes déblocages** pour désigner le joueur dont les connaissances pilotent cette machine partagée.

Chaque broyage prend une unité. Ces durées supposent le niveau artisanal, un vent normal et des pièces entretenues.

| Entrée | Sortie | Secondes |
|---|---|---:|
| Blé | 2 farines de blé | 10 |
| Maïs | 2 farines de maïs | 12 |
| Orge | 2 farines d’orge | 12 |
| Riz | 2 farines de riz | 15 |
| Canne à sucre | 2 sucres | 8 |
| Fève de cacao | 2 poudres de cacao | 15 |
| Os | 4 poudres d’os | 20 |
| Charbon | 2 poudres de charbon | 25 |
| Sel brut | 2 sels raffinés | 10 |

Combine des graines de blé avec du colorant jaune (maïs), du blé (orge) ou des algues (riz). Plante le grain sur la terre labourée. Récolte à maturité pour obtenir trois grains. Le sable et le seau d’eau donnent le sel brut. Mélange une farine avec de l’eau et du sel raffiné pour faire deux pâtes. Fais cuire la pâte ou ajoute du cacao pour des cookies. Les quatre farines sont aussi négociables en boutique.

## Améliorer et entretenir

| Niveau | Vitesse | Cases de sortie | Farines de blé/h | Engrenages + lingots d’or pour atteindre ce niveau |
|---|---:|---:|---:|---|
| Artisanal | ×1 | 9 | 720 | Restauration |
| Renforcé | ×1,5 | 18 | 1 080 | 2 + 4 |
| Mécanique | ×2 | 27 | 1 440 | 4 + 8 |
| Industriel | ×3 | 36 | 2 160 | 6 + 12 |
| Magistral | ×5 | 54 | 3 600 | 8 + 16 |

Ces débits supposent 20 ticks par seconde, un vent normal, un approvisionnement continu et de la place en sortie. Le vent simulé varie avec la position, la minute de jeu, le biome et l’altitude. Le calme arrête le moulin. Le vent faible donne 50 %, le vent normal 100 %, la pluie ou le vent fort 150 % et l’orage 200 %.

Les pales ont 5 000 points, les engrenages 10 000, les meules 8 000 et l’axe 15 000. Un cycle coûte un point par pièce, trois pendant un orage. Une huile protège 500 cycles, en limitant le coût à un point sous l’orage et zéro autrement. Sans huile, à 20 % ou moins, le moulin grince, vibre et ralentit. À 5 % il se bloque par intermittence. À zéro il s’arrête. Le kit rend 25 % de la capacité de chaque pièce. Remplacer une pièce la remet à neuf pour six laines blanches, un engrenage, une meule ou un axe selon le cas.
