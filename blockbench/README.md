# Familiers de Starling

Chaque projet Blockbench contient les cubes, la hiérarchie des os, la texture 128 × 128 et les animations de repos, de déplacement et d’attaque. Ouvrir le fichier `.bbmodel` dans Blockbench 5.2.4 ou une version compatible. Dans l’onglet **Animer**, choisir une piste puis lancer la lecture.

Les 150 espèces classiques utilisent 59 formes de base avec des variantes de pelage, de bois, de cornes, de crêtes, d’ailes et de proportions. Chaque numéro correspond à l’identifiant permanent du bestiaire. Garder ces numéros pour conserver les collections des joueurs.

![Les 150 portraits dans l’ordre du bestiaire, de gauche à droite](../docs/familiers-3d.png)

Les identifiants 250 à 299 sont les variantes brillantes et 300 à 349 les variantes stellaires. Les identifiants 150 à 199 correspondent à Halloween et 200 à 249 à Noël. Leurs portraits se trouvent dans `textures/gui/festive`. Les fichiers d’accessoires sont indépendants des espèces. GeckoLib lie les géométries de `geo/gear` aux os animés de la tête ou du corps.

![Halloween puis Noël dans l’ordre du bestiaire](../docs/familiers-fetes.png)

## Pour modifier un familier

Les fichiers de jeu se trouvent dans [les ressources de Starling](../src/main/resources/assets/starling). Pour le renard de braise, les fichiers à exporter sont `geo/pets/0.geo.json` (géométrie Bedrock), `animations/pets/0.animation.json` et `textures/entity/pets/0.png`. Le menu affiche `textures/gui/pets/0.png` en 160 × 160. Garder les noms des animations `animation.familier.idle`, `animation.familier.move` et `animation.familier.attack`. Les deux premières tournent en boucle.

**Le jeu charge les exports.** Enregistrer uniquement le projet Blockbench ne met pas à jour le JAR. Après une modification manuelle, exporter les ressources, actualiser le portrait et vérifier le résultat avec `./gradlew build` et `./gradlew runClient`.

## Régénération par lot

La compilation Java utilise les fichiers déjà exportés. Les outils de génération sont facultatifs. Ils écrasent les fichiers correspondants, y compris les retouches manuelles. Pour conserver une retouche lors des prochaines générations, la reporter dans [les scripts](../tools/familiers).

1. Avec Node.js 24, depuis la racine du dépôt, exécuter `node tools/familiers/generate.cjs`. Le script génère les géométries, les textures, les animations et les portraits en projection orthographique à partir des profils. Exécuter `node tools/familiers/gear.cjs` pour les accessoires et les deux icônes d’œufs.
2. Pour régénérer les projets éditables, installer Playwright avec Chromium dans l’environnement de développement. Préparer un dossier local contenant la page [Blockbench Web](https://web.blockbench.net/) enregistrée en `bb.html` et son fichier `dist/bundle.js` enregistré en `bundle.js`. Version utilisée pour cette livraison, 5.2.4.
3. Exécuter `node tools/familiers/blockbench.cjs /chemin/du/dossier`. Ajouter `150` en dernier argument pour commencer aux espèces de fête. Définir la variable `CHROMIUM` pour utiliser un exécutable local. Le script utilise les codecs officiels hors ligne, importe les ressources et enregistre chaque projet avec sa texture intégrée.

4. Exécuter `node tools/familiers/verify.cjs` pour contrôler les projets, les textures, les géométries et les pistes d’animation.

## Index du bestiaire

| ID | Familier | Projet | Portrait |
|---:|---|---|---|
| 0 | Renard de braise | [0.bbmodel](0.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/0.png) |
| 1 | Loup de givre | [1.bbmodel](1.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/1.png) |
| 2 | Dragon d’améthyste | [2.bbmodel](2.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/2.png) |
| 3 | Cerf des bois | [3.bbmodel](3.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/3.png) |
| 4 | Merle azur | [4.bbmodel](4.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/4.png) |
| 5 | Golem de pierre | [5.bbmodel](5.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/5.png) |
| 6 | Sylvain | [6.bbmodel](6.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/6.png) |
| 7 | Abeille royale | [7.bbmodel](7.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/7.png) |
| 8 | Lapin lunaire | [8.bbmodel](8.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/8.png) |
| 9 | Gelée de cristal | [9.bbmodel](9.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/9.png) |
| 10 | Chat du néant | [10.bbmodel](10.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/10.png) |
| 11 | Molosse de lave | [11.bbmodel](11.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/11.png) |
| 12 | Tortue de jade | [12.bbmodel](12.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/12.png) |
| 13 | Axolotl céleste | [13.bbmodel](13.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/13.png) |
| 14 | Phénix | [14.bbmodel](14.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/14.png) |
| 15 | Griffon | [15.bbmodel](15.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/15.png) |
| 16 | Chauve-souris | [16.bbmodel](16.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/16.png) |
| 17 | Ourson | [17.bbmodel](17.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/17.png) |
| 18 | Lion du soleil | [18.bbmodel](18.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/18.png) |
| 19 | Bélier doré | [19.bbmodel](19.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/19.png) |
| 20 | Panda des bambous | [20.bbmodel](20.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/20.png) |
| 21 | Licorne ailée | [21.bbmodel](21.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/21.png) |
| 22 | Amanite | [22.bbmodel](22.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/22.png) |
| 23 | Chouette des granges | [23.bbmodel](23.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/23.png) |
| 24 | Écureuil cosmique | [24.bbmodel](24.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/24.png) |
| 25 | Panda roux | [25.bbmodel](25.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/25.png) |
| 26 | Ours polaire | [26.bbmodel](26.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/26.png) |
| 27 | Grizzly | [27.bbmodel](27.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/27.png) |
| 28 | Panthère des neiges | [28.bbmodel](28.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/28.png) |
| 29 | Loup des brumes | [29.bbmodel](29.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/29.png) |
| 30 | Élan feuillu | [30.bbmodel](30.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/30.png) |
| 31 | Léopard doré | [31.bbmodel](31.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/31.png) |
| 32 | Lion de feu | [32.bbmodel](32.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/32.png) |
| 33 | Raton des flammes | [33.bbmodel](33.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/33.png) |
| 34 | Lézard bleu | [34.bbmodel](34.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/34.png) |
| 35 | Panthère violette | [35.bbmodel](35.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/35.png) |
| 36 | Renne incandescent | [36.bbmodel](36.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/36.png) |
| 37 | Fée des airs | [37.bbmodel](37.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/37.png) |
| 38 | Cobra royal | [38.bbmodel](38.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/38.png) |
| 39 | Lynx givré | [39.bbmodel](39.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/39.png) |
| 40 | Golem de mousse | [40.bbmodel](40.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/40.png) |
| 41 | Licorne de lilas | [41.bbmodel](41.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/41.png) |
| 42 | Dragon écarlate | [42.bbmodel](42.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/42.png) |
| 43 | Couleuvre | [43.bbmodel](43.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/43.png) |
| 44 | Cheval ardent | [44.bbmodel](44.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/44.png) |
| 45 | Gelée astrale | [45.bbmodel](45.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/45.png) |
| 46 | Crocodile | [46.bbmodel](46.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/46.png) |
| 47 | Pégase | [47.bbmodel](47.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/47.png) |
| 48 | Chacal nocturne | [48.bbmodel](48.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/48.png) |
| 49 | Ent des forêts | [49.bbmodel](49.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/49.png) |
| 50 | Éléphant de pierre | [50.bbmodel](50.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/50.png) |
| 51 | Cheval d’ombre | [51.bbmodel](51.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/51.png) |
| 52 | Tigre fauve | [52.bbmodel](52.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/52.png) |
| 53 | Automate céleste | [53.bbmodel](53.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/53.png) |
| 54 | Frelon d’or | [54.bbmodel](54.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/54.png) |
| 55 | Bolet | [55.bbmodel](55.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/55.png) |
| 56 | Cerf de lave | [56.bbmodel](56.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/56.png) |
| 57 | Sanglier | [57.bbmodel](57.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/57.png) |
| 58 | Élan solaire | [58.bbmodel](58.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/58.png) |
| 59 | Léviathan | [59.bbmodel](59.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/59.png) |
| 60 | Grenouille | [60.bbmodel](60.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/60.png) |
| 61 | Tatou de cristal | [61.bbmodel](61.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/61.png) |
| 62 | Chien des neiges | [62.bbmodel](62.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/62.png) |
| 63 | Cerf de bronze | [63.bbmodel](63.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/63.png) |
| 64 | Crabe de quartz | [64.bbmodel](64.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/64.png) |
| 65 | Dinosaure marin | [65.bbmodel](65.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/65.png) |
| 66 | Dragon du crépuscule | [66.bbmodel](66.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/66.png) |
| 67 | Ours de mousse | [67.bbmodel](67.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/67.png) |
| 68 | Panda des vallées | [68.bbmodel](68.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/68.png) |
| 69 | Renard ailé | [69.bbmodel](69.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/69.png) |
| 70 | Singe des lianes | [70.bbmodel](70.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/70.png) |
| 71 | Chat d’obsidienne | [71.bbmodel](71.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/71.png) |
| 72 | Poney rose | [72.bbmodel](72.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/72.png) |
| 73 | Dragon de glace | [73.bbmodel](73.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/73.png) |
| 74 | Ours d’argent | [74.bbmodel](74.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/74.png) |
| 75 | Hyène | [75.bbmodel](75.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/75.png) |
| 76 | Renard polaire | [76.bbmodel](76.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/76.png) |
| 77 | Lionceau | [77.bbmodel](77.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/77.png) |
| 78 | Chien tricolore | [78.bbmodel](78.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/78.png) |
| 79 | Tortue fleurie | [79.bbmodel](79.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/79.png) |
| 80 | Licorne azur | [80.bbmodel](80.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/80.png) |
| 81 | Gorille nocturne | [81.bbmodel](81.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/81.png) |
| 82 | Varan rubis | [82.bbmodel](82.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/82.png) |
| 83 | Yack de glace | [83.bbmodel](83.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/83.png) |
| 84 | Lion des ombres | [84.bbmodel](84.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/84.png) |
| 85 | Troll de roche | [85.bbmodel](85.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/85.png) |
| 86 | Dragon d’argent | [86.bbmodel](86.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/86.png) |
| 87 | Girafe | [87.bbmodel](87.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/87.png) |
| 88 | Lion de magma | [88.bbmodel](88.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/88.png) |
| 89 | Serpent des mers | [89.bbmodel](89.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/89.png) |
| 90 | Oiseau de feu | [90.bbmodel](90.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/90.png) |
| 91 | Caneton | [91.bbmodel](91.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/91.png) |
| 92 | Tortue des marais | [92.bbmodel](92.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/92.png) |
| 93 | Raton laveur | [93.bbmodel](93.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/93.png) |
| 94 | Félin stellaire | [94.bbmodel](94.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/94.png) |
| 95 | Cerf d’ivoire | [95.bbmodel](95.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/95.png) |
| 96 | Papillon solaire | [96.bbmodel](96.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/96.png) |
| 97 | Antilope | [97.bbmodel](97.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/97.png) |
| 98 | Chèvre des cimes | [98.bbmodel](98.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/98.png) |
| 99 | Husky | [99.bbmodel](99.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/99.png) |
| 100 | Écureuil volant | [100.bbmodel](100.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/100.png) |
| 101 | Robot lunaire | [101.bbmodel](101.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/101.png) |
| 102 | Gardien des arbres | [102.bbmodel](102.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/102.png) |
| 103 | Capucin | [103.bbmodel](103.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/103.png) |
| 104 | Étoile corail | [104.bbmodel](104.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/104.png) |
| 105 | Phénix d’or | [105.bbmodel](105.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/105.png) |
| 106 | Singe violet | [106.bbmodel](106.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/106.png) |
| 107 | Dragon des mers | [107.bbmodel](107.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/107.png) |
| 108 | Lièvre ailé | [108.bbmodel](108.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/108.png) |
| 109 | Golem de glace | [109.bbmodel](109.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/109.png) |
| 110 | Bison | [110.bbmodel](110.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/110.png) |
| 111 | Limace | [111.bbmodel](111.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/111.png) |
| 112 | Raie stellaire | [112.bbmodel](112.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/112.png) |
| 113 | Loup de cristal | [113.bbmodel](113.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/113.png) |
| 114 | Vampire | [114.bbmodel](114.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/114.png) |
| 115 | Cerf de glace | [115.bbmodel](115.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/115.png) |
| 116 | Corbeau | [116.bbmodel](116.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/116.png) |
| 117 | Dragon royal | [117.bbmodel](117.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/117.png) |
| 118 | Crabe astral | [118.bbmodel](118.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/118.png) |
| 119 | Ours cendré | [119.bbmodel](119.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/119.png) |
| 120 | Hamster | [120.bbmodel](120.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/120.png) |
| 121 | Robot de glace | [121.bbmodel](121.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/121.png) |
| 122 | Chien du néant | [122.bbmodel](122.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/122.png) |
| 123 | Gorille émeraude | [123.bbmodel](123.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/123.png) |
| 124 | Ourson polaire | [124.bbmodel](124.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/124.png) |
| 125 | Robot végétal | [125.bbmodel](125.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/125.png) |
| 126 | Élan de saphir | [126.bbmodel](126.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/126.png) |
| 127 | Renard roux | [127.bbmodel](127.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/127.png) |
| 128 | Hérisson bleu | [128.bbmodel](128.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/128.png) |
| 129 | Veau champignon | [129.bbmodel](129.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/129.png) |
| 130 | Cobra vert | [130.bbmodel](130.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/130.png) |
| 131 | Robot cobalt | [131.bbmodel](131.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/131.png) |
| 132 | Golem du néant | [132.bbmodel](132.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/132.png) |
| 133 | Dragon de lave | [133.bbmodel](133.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/133.png) |
| 134 | Lévrier blanc | [134.bbmodel](134.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/134.png) |
| 135 | Vipère | [135.bbmodel](135.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/135.png) |
| 136 | Coq de feu | [136.bbmodel](136.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/136.png) |
| 137 | Dragonnet rubis | [137.bbmodel](137.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/137.png) |
| 138 | Bélier ailé | [138.bbmodel](138.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/138.png) |
| 139 | Ours bleu | [139.bbmodel](139.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/139.png) |
| 140 | Lion doré | [140.bbmodel](140.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/140.png) |
| 141 | Lynx d’ombre | [141.bbmodel](141.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/141.png) |
| 142 | Golem de cuivre | [142.bbmodel](142.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/142.png) |
| 143 | Daim | [143.bbmodel](143.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/143.png) |
| 144 | Scorpion rubis | [144.bbmodel](144.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/144.png) |
| 145 | Ogre des glaces | [145.bbmodel](145.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/145.png) |
| 146 | Sentinelle des bois | [146.bbmodel](146.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/146.png) |
| 147 | Chien volcanique | [147.bbmodel](147.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/147.png) |
| 148 | Léopard des glaces | [148.bbmodel](148.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/148.png) |
| 149 | Aigle céleste | [149.bbmodel](149.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/pets/149.png) |
| 150 | Chat sorcier | [150.bbmodel](150.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/150.png) |
| 151 | Chat citrouille | [151.bbmodel](151.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/151.png) |
| 152 | Chat maudit | [152.bbmodel](152.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/152.png) |
| 153 | Chat spectral | [153.bbmodel](153.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/153.png) |
| 154 | Chat vampire | [154.bbmodel](154.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/154.png) |
| 155 | Chien squelette | [155.bbmodel](155.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/155.png) |
| 156 | Loup des ténèbres | [156.bbmodel](156.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/156.png) |
| 157 | Loup spectral | [157.bbmodel](157.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/157.png) |
| 158 | Loup-garou | [158.bbmodel](158.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/158.png) |
| 159 | Loup infernal | [159.bbmodel](159.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/159.png) |
| 160 | Sorcièrette | [160.bbmodel](160.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/160.png) |
| 161 | Sorcier | [161.bbmodel](161.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/161.png) |
| 162 | Petit diable | [162.bbmodel](162.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/162.png) |
| 163 | Diablotin | [163.bbmodel](163.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/163.png) |
| 164 | Démon infernal | [164.bbmodel](164.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/164.png) |
| 165 | Fantôme curieux | [165.bbmodel](165.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/165.png) |
| 166 | Fantôme glacé | [166.bbmodel](166.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/166.png) |
| 167 | Fantôme sombre | [167.bbmodel](167.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/167.png) |
| 168 | Esprit errant | [168.bbmodel](168.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/168.png) |
| 169 | Âme perdue | [169.bbmodel](169.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/169.png) |
| 170 | Citrouille vivante | [170.bbmodel](170.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/170.png) |
| 171 | Citrouille rieuse | [171.bbmodel](171.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/171.png) |
| 172 | Citrouille maudite | [172.bbmodel](172.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/172.png) |
| 173 | Jack-o’-lanterne | [173.bbmodel](173.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/173.png) |
| 174 | Golem citrouille | [174.bbmodel](174.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/174.png) |
| 175 | Araignée géante | [175.bbmodel](175.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/175.png) |
| 176 | Araignée spectrale | [176.bbmodel](176.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/176.png) |
| 177 | Araignée venimeuse | [177.bbmodel](177.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/177.png) |
| 178 | Araignée maudite | [178.bbmodel](178.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/178.png) |
| 179 | Reine araignée | [179.bbmodel](179.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/179.png) |
| 180 | Chauve-souris d’Halloween | [180.bbmodel](180.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/180.png) |
| 181 | Chauve-souris sombre | [181.bbmodel](181.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/181.png) |
| 182 | Chauve-souris vampire | [182.bbmodel](182.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/182.png) |
| 183 | Chauve-souris spectrale | [183.bbmodel](183.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/183.png) |
| 184 | Vampirou | [184.bbmodel](184.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/184.png) |
| 185 | Vampire noble | [185.bbmodel](185.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/185.png) |
| 186 | Squelette | [186.bbmodel](186.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/186.png) |
| 187 | Squelette archer | [187.bbmodel](187.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/187.png) |
| 188 | Squelette chevalier | [188.bbmodel](188.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/188.png) |
| 189 | Squelette royal | [189.bbmodel](189.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/189.png) |
| 190 | Zombie | [190.bbmodel](190.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/190.png) |
| 191 | Zombie putride | [191.bbmodel](191.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/191.png) |
| 192 | Zombie enflammé | [192.bbmodel](192.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/192.png) |
| 193 | Zombie sorcier | [193.bbmodel](193.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/193.png) |
| 194 | Momie | [194.bbmodel](194.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/194.png) |
| 195 | Momie royale | [195.bbmodel](195.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/195.png) |
| 196 | Crâne flottant | [196.bbmodel](196.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/196.png) |
| 197 | Spectre des ombres | [197.bbmodel](197.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/197.png) |
| 198 | Reaper | [198.bbmodel](198.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/198.png) |
| 199 | Cavalier sans tête | [199.bbmodel](199.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/199.png) |
| 200 | Renne fidèle | [200.bbmodel](200.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/200.png) |
| 201 | Renne doré | [201.bbmodel](201.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/201.png) |
| 202 | Petit renne | [202.bbmodel](202.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/202.png) |
| 203 | Caribou gelé | [203.bbmodel](203.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/203.png) |
| 204 | Traîneau vivant | [204.bbmodel](204.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/204.png) |
| 205 | Lutin farceur | [205.bbmodel](205.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/205.png) |
| 206 | Lutin artisan | [206.bbmodel](206.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/206.png) |
| 207 | Lutin gardien | [207.bbmodel](207.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/207.png) |
| 208 | Lutin magique | [208.bbmodel](208.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/208.png) |
| 209 | Lutin roi | [209.bbmodel](209.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/209.png) |
| 210 | Père Noël | [210.bbmodel](210.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/210.png) |
| 211 | Mini Père Noël | [211.bbmodel](211.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/211.png) |
| 212 | Esprit de Noël | [212.bbmodel](212.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/212.png) |
| 213 | Bonhomme de neige | [213.bbmodel](213.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/213.png) |
| 214 | Bonhomme givré | [214.bbmodel](214.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/214.png) |
| 215 | Yéti festif | [215.bbmodel](215.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/215.png) |
| 216 | Ourson polaire de Noël | [216.bbmodel](216.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/216.png) |
| 217 | Ours de Noël | [217.bbmodel](217.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/217.png) |
| 218 | Ours givré | [218.bbmodel](218.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/218.png) |
| 219 | Panda de Noël | [219.bbmodel](219.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/219.png) |
| 220 | Pingouin festif | [220.bbmodel](220.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/220.png) |
| 221 | Pingouin glacé | [221.bbmodel](221.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/221.png) |
| 222 | Manchot joyeux | [222.bbmodel](222.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/222.png) |
| 223 | Hibou de Noël | [223.bbmodel](223.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/223.png) |
| 224 | Hibou givré | [224.bbmodel](224.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/224.png) |
| 225 | Hibou étoilé | [225.bbmodel](225.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/225.png) |
| 226 | Renard de Noël | [226.bbmodel](226.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/226.png) |
| 227 | Renard polaire de Noël | [227.bbmodel](227.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/227.png) |
| 228 | Renard givré | [228.bbmodel](228.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/228.png) |
| 229 | Renard étoilé | [229.bbmodel](229.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/229.png) |
| 230 | Loup de Noël | [230.bbmodel](230.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/230.png) |
| 231 | Loup givré | [231.bbmodel](231.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/231.png) |
| 232 | Loup polaire | [232.bbmodel](232.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/232.png) |
| 233 | Chat de Noël | [233.bbmodel](233.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/233.png) |
| 234 | Chat givré | [234.bbmodel](234.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/234.png) |
| 235 | Chat étoilé | [235.bbmodel](235.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/235.png) |
| 236 | Lapin de Noël | [236.bbmodel](236.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/236.png) |
| 237 | Lapin polaire | [237.bbmodel](237.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/237.png) |
| 238 | Écureuil festif | [238.bbmodel](238.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/238.png) |
| 239 | Écureuil givré | [239.bbmodel](239.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/239.png) |
| 240 | Faon de Noël | [240.bbmodel](240.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/240.png) |
| 241 | Biche givrée | [241.bbmodel](241.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/241.png) |
| 242 | Cerf lumineux | [242.bbmodel](242.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/242.png) |
| 243 | Dragonnet de Noël | [243.bbmodel](243.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/243.png) |
| 244 | Dragonnet givré | [244.bbmodel](244.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/244.png) |
| 245 | Dragonnet étoilé | [245.bbmodel](245.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/245.png) |
| 246 | Phénix de Noël | [246.bbmodel](246.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/246.png) |
| 247 | Griffon hivernal | [247.bbmodel](247.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/247.png) |
| 248 | Esprit des neiges | [248.bbmodel](248.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/248.png) |
| 249 | Corbeau de Noël | [249.bbmodel](249.bbmodel) | [Voir le portrait](../src/main/resources/assets/starling/textures/gui/festive/249.png) |
