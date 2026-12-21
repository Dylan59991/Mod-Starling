# Moulin en marche

![Moulin près du village dans le monde de vérification](docs/images/windmill.png)

## Trouver le contrôleur

Explore des **chunks encore jamais générés** dans les plaines, les plaines de tournesols, les plaines enneigées, les prairies ou les savanes. Les moulins peuvent apparaître près des villages. Ils ne dépendent pas de la présence d’un village. Une tentative par région de 24 × 24 chunks, avec une séparation réglée à 10 chunks, limite leur densité. Le biome peut faire échouer une tentative.

Entre par le tapis violet et monte l’échelle jusqu’au deuxième niveau. Fais un **clic droit sur le bloc lumineux marqué de pales**. Le plan du moulin (papier, engrenage et poche d’encre) ouvre aussi un contrôleur à huit blocs maximum par clic droit en main. Le contrôleur lui-même se découvre dans la structure. Il ne se fabrique pas et ne se récupère pas en survie.

Les [18 objets de survie du moulin](FONCTIONNALITES.md#objets-du-moulin-dans-les-tirages) se trouvent aussi parmi les récompenses Lucky et les caisses. Les règles de déblocage de `/craft` restent applicables.

![Pièces mécaniques, récoltes, ingrédients et contrôleur](docs/images/objets-moulin.png)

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

Les changements du décor portent sur les pièces endommagées d’origine. La machine conserve sa progression même si le bâtiment est ensuite modifié. Les pales extérieures sont statiques.

## Produire

![Production et stockage](docs/images/mill0.png)

Le moulin fonctionne sans combustible dans les chunks actifs. Charge les neuf cases de gauche ou utilise un entonnoir au-dessus ou sur un côté. Les produits sortent en dessous. Les flèches changent la page de stockage. En cas de verrou, étudie le produit et sa matière première, puis choisis **Statistiques → Utiliser mes déblocages** pour désigner le joueur dont les connaissances pilotent cette machine partagée.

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
