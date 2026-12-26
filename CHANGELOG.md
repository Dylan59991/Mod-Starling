# Historique de Starling

## 1.3.3 — Machines et croisements, version de développement solo

- Cinq niveaux pour les seize machines posées, bonus de vitesse, engrenages animés et niveau transféré au butin de minage.
- Quatre [croisements](SYLVAREA.md), troisième page agricole, nouvelles récompenses et conservation des indices existants.
- Aucun changement de version de Forge ni nouvelle publication GitHub Releases.

## Consignes de développement

- Chaque idée proposée dans le chat indique désormais le système concerné et précise s’il s’agit d’un nouveau système.

## 1.3.2 — Atelier et plantations, version de développement solo

- Refonte des 276 modèles d’objets en volume. Modèle partagé entre le bloc et son objet. Les cultures présentent leur dernier stade en inventaire.
- Dix variantes de machines et huit nouvelles récoltes. Deux pages de cultures et trois pages de machines chez Thalwen. [Vues en jeu](INTERFACES.md).
- Nouvelles entrées dans les caisses, les Lucky Blocks et les coffres du moulin. Ajout de 74 bonus de Sylvarëa sur la piste gratuite, sans réinitialiser les paliers réclamés ni les indices de collection.
- Les objets de la version précédente restent enregistrés. La structure de Sylvarëa est inchangée. Aucune nouvelle publication GitHub Releases.

## 1.3.1 — Refonte visuelle de Sylvarëa, version de développement

- Nouveaux modèles animés pour Malakar, Arachnë, Vaelthar et les elfes. Les six machines et les dix plantes sont modélisées en volume.
- Palais, pavillons, passerelles et logements retravaillés. Les 59 repères restent à leur place. Les constructions existantes restent intactes.
- Dix écrans de services illustrés avec les données de la partie. Ouverture Lucky avec bloc en rotation et défilement des lots. Retour à l’ouverture illustrée des caisses.
- Même format de sauvegarde que la 1.3.0. [Aperçus Forge](INTERFACES.md). Aucune nouvelle publication GitHub Releases.

## 1.3.0 — Sylvarëa, version de développement solo

- Retrait du village évolutif. Conservation du moulin arcanique et des villages Minecraft. [Précautions et migration](SYLVAREA.md#avant-de-lancer).
- Royaume dans les arbres avec seize PNJ, vingt coffres et quinze étapes principales. Ajout du rituel, de l’arbre druidique, des sorts, des gardiens, de l’agriculture, des logements et des montures.
- Dépôt physique des œufs, Lucky Blocks et caisses. Huit caisses à transporter, animation 3D et tirage Lucky animé. Les deux catalogues couvrent les objets du mod.
- Incubateurs à acheter, restauration et meunier corrigés, contrôleur unifié en main et posé, progression de fabrication à deux décimales et parchemins ciblés corrigés.
- Les illustrations de référence servent d’atlas. Les modèles et systèmes sont des adaptations. Aucune nouvelle publication GitHub Releases pour cette version.

## 1.2.0 — Historique

Le village évolutif introduit dans cette version a été retiré à la demande du propriétaire dans la version suivante.

## 1.1.2 — Visite guidée du moulin, branche principale

- Le [Meunier Arcaniste](docs/images/miller-welcome.png) présente le moulin en 35 fiches en français et en anglais, de la découverte du bâtiment aux [contrats](docs/images/miller-tour-quests.png).
- Les flèches permettent de feuilleter, de [suspendre la lecture](docs/images/miller-tour-wind.png), de la reprendre ou de fermer la visite. Le clic droit sur le meunier ouvre le comptoir à tout moment.
- Aucun changement des sauvegardes, des coûts, des contrats ou de l’emplacement du meunier. La version publique 1.0.0 reste disponible séparément.

## 1.1.1 — Accueil du meunier

- Le [meunier](docs/images/miller-npc.png) s’installe désormais dans un coin du deuxième niveau, en priorité près du tonneau. L’emplacement reste fixe après rechargement.
- À l’approche, une courte présentation du moulin précède le clic droit. Le comptoir, les quêtes, les prix et la réputation restent inchangés.

## 1.1.0 — Meunier Arcaniste

- [PNJ au deuxième niveau](docs/images/miller-npc.png) des moulins naturels. Le contrôleur enregistre son emplacement fixe. Le clic droit ouvre le [comptoir](docs/images/miller-0.png).
- [1 500 quêtes](Quetes-Meunier.csv) réparties en cinq familles. Chaque moulin présente une quête par famille et garde ses contrats, ses statistiques de broyage et sa réputation.
- Pièce d’échange, trois articles Starling, une variante de Lucky Block et la caisse du meunier existante. Les tarifs et la sélection dépendent du moulin. Accès aux plans, aux composants, à l’entretien et aux améliorations.
- Le mode solo et les anciennes sauvegardes restent pris en charge. La version publique 1.0.0 ne contient pas ces nouveautés.

## 1.0.1 — Correctif du contrôleur en jeu

- [Le contrôleur installé et l’objet en main](docs/images/controller-hand.png) utilisent désormais la même illustration. Le modèle en relief reprend les quatre pales dorées, le cristal turquoise, les coins rivetés et les axes latéraux.
- La façade suit les quatre orientations de la structure. Les moulins existants bénéficient du nouveau rendu sans migration. Les caisses, l’interface et la restriction de pose restent inchangées.
- Compilation Java 17 et vérifications des ressources. Essais de rendu sous Forge 47.3.0 et captures de face et de trois quarts. La version publique 1.0.0 conserve le modèle précédent.

## 1.0.0 — Moulin arcanique

- [Version solo pour Forge 47.3.0](https://github.com/Dylan59991/Mod-Starling/releases/tag/v1.0.0). Le JAR et le ZIP avec notice, table JSON et catalogue CSV se trouvent sous l’étiquette `fichiers-1.0.0`.
- Titre à chaque entrée dans un moulin naturel, protection du bâtiment et installation du contrôleur réservée à la génération. Les espaces libres restent aménageables.
- [Interface du moulin](MOULIN.md) avec tiroir d’inventaire et guide de pose. Les réparations manuelles et automatiques partagent le même décompte de matériaux.
- Huit contenants de 27 cases et un tonneau supplémentaire après réparation. Tirages indépendants avec Lucky Blocks, œufs et caisses du meunier. Reprise des anciens tonneaux vides une seule fois.
- Dix-neuf bonus du pass gratuit du niveau 5 au niveau 95. Les récompenses déjà récupérées restent acquises, sans second tirage.
- Compilation Java 17, audits et essais dans le client Forge. Le monde de test a permis de vérifier une structure naturelle, la protection, le guide et les coffres. La reprise des anciens tonneaux a été simulée sur ce monde.

## 0.23.0 — Préversion solo 1

- Distribution du JAR Forge et du ZIP avec notice française depuis [GitHub](https://github.com/Dylan59991/Mod-Starling/releases/tag/v0.23.0-pre.1). Le contenu de jeu reste celui de la compilation solo vérifiée.
- Liens de téléchargement directs dans le README et la fiche de préversion. Les fichiers vérifiés sont conservés sous l’étiquette `fichiers-0.23.0-pre.1`, séparément des sources.
- Mise à jour des [consignes de développement](AGENTS.md) pour préserver les interfaces, fusionner les travaux validés dans `main` et présenter dans le chat les captures en jeu et 50 propositions mêlant nouveautés et améliorations.

## 0.23.0 en développement — Solo et récompenses

- Jeu solo, blocage des connexions distantes et du partage LAN. Retrait de `/pay` et des échanges, reprise des anciens dépôts et du pass Communautaire. Les commandes administratives agissent sur le joueur local.
- Rétablissement des dimensions d’origine des pass et des licences. Cuisinier et Cartographe restent accessibles sur la seconde page.
- [19 textures du moulin](docs/images/objets-moulin.png) et 18 objets de survie ajoutés aux caisses et aux bonus Lucky. Conservation des anciens identifiants de récompense.
- Compilation Java 17 et audits réussis. Vérifications en jeu sous Forge 47.3.0 avec inventaire plein, double clic, réouverture du monde, pages des pass et interdiction du partage LAN.
- [50 idées de jeu solo](50-idees-solo.md). Aucune nouvelle version publiée.

## 0.23.0 en développement — Moulin en marche

- Génération et restauration du [moulin](MOULIN.md), broyage automatisé, entretien, trois cultures, farine en boutique et 26 recettes.
- Deux nouveaux pass de 100 niveaux et quatre familiers avec modèles et portraits. Les anciens indices restent inchangés.
- Scénarios Forge de production et de génération, captures en jeu et [50 pistes pour la suite](50-idees-moulin.md). Aucun changement de version publiée.

## Consignes de développement

- Chaque livraison de développement inclut désormais 50 idées au lieu de 20, sauf consigne contraire. Voir [les 50 propositions pour Starling](50-idees-023.md).

## Sauvegarde initiale sur GitHub

- Import de l’état de travail 0.23.0 avec sources Java, ressources, modèles, données, paramètres par défaut, projet Gradle, guides, outils historiques et scénario de vérification.
- Ajout des sept documents de référence, des captures de test et de la procédure de synchronisation dans [AGENTS.md](AGENTS.md).
- Ajout des exclusions de données locales, des règles de conservation des fichiers et du [contrôle de la sauvegarde](tools/verify_snapshot.py).
- Compilation propre avec les dépendances en cache et comparaison des entrées du JAR avec la copie de développement. Le code de jeu et ses ressources ont été conservés à l’identique. Aucune version publiée à cette occasion.

## 0.23.0 en développement avant la sauvegarde

- Regroupement des douze pistes dans le sélecteur commun du pass et affichage de leurs récompenses.
- Pass Restaurateur avec cinq chantiers, étapes et progression dédiées.
- Relance scellée des Lucky Blocks, choix persistants et traitement individuel des ouvertures multiples.

## Repères historiques

Les entrées ci-dessous résument les guides conservés. Elles ne constituent pas une reconstitution des anciens commits Git.

| Version | Évolution principale |
|---|---|
| [0.22.0](Guide-022.txt) | Lucky Blocks, familiers hybrides et spécialistes, parchemins de craft, pass Bâtisseur. |
| [0.21.0](Guide-021.txt) | Suivi des recettes et contrôles de verrouillage. |
| [0.20.0](Guide-020.txt) | Pass Communautaire, Mineur et Évolutif, progression des prérequis de craft. |
| [0.19.0](Guide-019.txt) | Arbres de maîtrise, étude des recettes et récompenses de progression. |
| [0.18.0](Guide-018.txt) | Double XP, verrouillage des quêtes, répartition des lots simples et multiples, révélations individuelles des caisses et œufs. |
| [0.17.0](Guide-017.txt) | Présentation des caisses et rendu du boss de Noël. |
| [0.16.0](Guide-016.txt) | Caisses, clés, contrats et boss de Noël. |
| [0.15.0](Guide-015.txt) | Quinze familiers, recherche, tenues, améliorations d’incubation et œuf Prisme. |
| [0.14.0](Guide-0140.txt) | Accessoires et interface des incubateurs. |
| [0.13.0](Guide-0130.txt) | Quêtes, récompenses de prestige, aperçu des équipements et expéditions des familiers. |
