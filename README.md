# Mod-Starling

## Sylvarëa • code 1.3.2

Le [guide du Royaume des Cimes](SYLVAREA.md) détaille les seize personnages, les quinze quêtes, le rituel de classe, les cultures et les montures. Fais un clic droit sur la reine au centre du royaume pour commencer. Les caisses physiques, les œufs de familier et les Lucky Blocks se déposent par clic droit. Retrouve les [captures en jeu](INTERFACES.md).

La 1.3.2 donne du volume aux 276 objets. Les 16 machines et 18 cultures de Sylvarëa partagent leurs modèles avec les aperçus de l’onglet **Cultures**. Les huit nouvelles récoltes et les dix variantes de machines rejoignent les caisses, les Lucky Blocks, les coffres du moulin et le pass gratuit.

[Vue complète du royaume](docs/images/syl-panorama.png) · [Vue verticale](docs/images/syl-plan.png) · [Captures et inventaire 3D](INTERFACES.md)

L’ouverture des caisses retrouve son animation classique. Les nouvelles constructions apparaissent dans les zones encore inexplorées ou à l’achat d’un nouveau logement.

**Sauvegarde tes mondes avant la mise à jour.** Le village évolutif de la 1.2 a été retiré. Le moulin et les villages de Minecraft restent disponibles. La version publique 1.0 ci-dessous est antérieure à ces modifications. Pour la 1.3.2, utilise le JAR compilé avec cette branche.

**Starling** ajoute une économie, des pass de saison, des familiers, un arbre de fabrication et des événements à Minecraft Java. Cette version se joue uniquement en solo. La progression, les achats et les récompenses restent dans la sauvegarde locale.

## Télécharger Starling 1.0

**[Télécharger le mod au format JAR](https://raw.githubusercontent.com/Dylan59991/Mod-Starling/refs/tags/fichiers-1.0.0/starling-1.20.1-1.0.0.jar)** · [ZIP avec notice en français](https://raw.githubusercontent.com/Dylan59991/Mod-Starling/refs/tags/fichiers-1.0.0/Starling-1.0.0-Forge-1.20.1.zip) · [Page de téléchargement](https://github.com/Dylan59991/Mod-Starling/releases/tag/v1.0.0)

Choisir un seul format. Avec le ZIP, extraire le JAR avant installation. Déposer uniquement le fichier `.jar` intact dans le dossier `mods` du profil **Minecraft Java 1.20.1 avec Forge 47.3.0**. Le bouton GitHub **Code → Download ZIP** télécharge les sources du projet.

| Référence | Valeur |
|---|---|
| Code de référence | [Dylan59991/Mod-Starling, branche main](https://github.com/Dylan59991/Mod-Starling/tree/main) |
| Version à télécharger | 1.0.0 solo |
| Environnement | Minecraft Java 1.20.1, Forge 47.3.0, JDK 17 |
| Compilation | Gradle 8.8 et ForgeGradle 6.0.36 |
| Identifiant | `starling` |
| Licence déclarée | All Rights Reserved |

## Meunier Arcaniste

Monte au deuxième niveau et cherche le meunier dans le coin près du tonneau. À ton approche, il [présente son moulin](docs/images/miller-welcome.png) en 35 fiches, du premier dépannage aux échanges. Utilise **← et →** pour feuilleter, **↑** pour mettre en pause ou reprendre, **↓** pour fermer. Fais un clic droit sur lui pour ouvrir son comptoir. Ses cinq contrats donnent des pièces utilisables dans tous les moulins. Les prix et les articles dépendent du lieu. [Guide du meunier](MOULIN.md#meunier-arcaniste) · [Liste des 1 500 quêtes](Quetes-Meunier.csv)

![Marché du Meunier Arcaniste](docs/images/miller-0.png)

## Moulin arcanique

Le correctif 1.0.1 de la branche principale ajoute un [contrôleur en relief assorti à l’objet en main](docs/images/controller-hand.png). Les téléchargements de la 1.0.0 conservent l’ancien cube.

![Interface en jeu du moulin mécanique](docs/images/mill0.png)

Le titre apparaît à l’entrée. Ouvre le contrôleur à l’étage, puis choisis **Guide** pendant la réparation du bâtiment ou des pales. Le [guide du moulin](MOULIN.md) détaille les réparations et la protection du bâtiment. Les huit coffres et tonneaux d’origine offrent 216 cases de butin. [Table JSON](src/main/resources/data/starling/loot_tables/chests/windmill.json) · [Liste des récompenses](Loot-Moulin-1.0.csv)

![Première page des pass dans la partie de test](docs/images/list23.png)

Les douze pistes d’origine gardent leur place. Le bouton **1 / 2 ›** donne accès aux pass [Cuisinier et Cartographe](docs/images/list23bis.png). Les [objets du moulin](docs/images/objets-moulin.png) peuvent aussi être obtenus dans les Lucky Blocks et les caisses.

## Premiers pas

1. Sauvegarder le monde et le dossier de configuration avant toute mise à niveau.
2. Placer le JAR dans le dossier `mods` du profil Forge solo. Ce profil désactive le multijoueur, Realms et le partage en réseau local. Le mod refuse le démarrage sur un serveur dédié. Retirer l’ancienne copie du JAR pour éviter un doublon.
3. Essayer dans un monde de test. Utiliser `/boutique` pour ouvrir la boutique et `/craft` pour étudier une recette avant d’utiliser un objet verrouillé.
4. Consulter `/pass` pour les objectifs puis `/familiers`, `/crates` et `/lucky` pour les collections et les tirages.

| Système | Accès et usage |
|---|---|
| Économie | `/money`, `/sell hand`, `/sell all` et `/boutique` pour les prix, stocks, offres, favoris et dépôts personnels |
| Pass | `/pass`, `/pass quests`, `/pass restaurateur`, `/pass cuisinier` et `/pass cartographe` pour les pistes classiques, les projets et les récompenses |
| [Moulin en marche](MOULIN.md) | Clic droit sur le contrôleur au deuxième niveau ou sur le plan à proximité. Neuf broyages et cinq niveaux. |
| Artisanat | `/craft`, `/crafts` et `/craft stop` pour les prérequis, le paiement et le suivi |
| Familiers | `/familiers` pour les œufs, les incubateurs, l’équipement, la fusion et les expéditions |
| Caisses | `/crates` et `/quetes` pour les probabilités, les garanties et les contrats de clés |
| Lucky Blocks | `/lucky`, `/lucky stock`, `/lucky boutique` et `/lucky archive` pour les lots, la relance scellée et la maîtrise |
| Exploration | Minerais et recettes supplémentaires, équipements, coffres et boss de Noël |

## Compiler depuis GitHub

Cloner le dépôt avec Git et installer un JDK 17. Le premier lancement nécessite un accès aux dépôts Gradle, Forge, Maven et aux services de distribution de Minecraft. Le projet fournit le wrapper et les déclarations de dépendances. Les caches des outils et les bibliothèques téléchargées sont reconstruits localement.

```sh
git clone https://github.com/Dylan59991/Mod-Starling.git
cd Mod-Starling
./gradlew --version
./gradlew clean build
python3 tools/verify_snapshot.py
python3 check22.py
```

Sous Windows, utiliser `gradlew.bat` et `py -3`. La compilation de la branche actuelle produit `build/libs/starling-1.20.1-1.3.2.jar`. Lancer `./gradlew runClient` pour tester la partie solo. Les contrôles Python utilisent la bibliothèque standard.

Pour tester l’intégration graphique, suivre [la procédure de test](ARCHITECTURE.md#vérification). Les textures, modèles et données générés sont déjà versionnés. Les outils artistiques sont facultatifs.

## Configurer et conserver la progression

Le fichier `config/starling-pass-09.properties` règle la saison et les récompenses. Le fichier `config/starling-lucky.json` règle les tirages, les stocks, les saisons et les zones. Les valeurs par défaut figurent dans les ressources et le code du mod. Les administrateurs peuvent recharger leurs modifications avec `/pass admin reload` et `/lucky admin reload`.

Le dépôt sauvegarde le projet de développement. Les données individuelles de jeu restent dans la sauvegarde du monde. Sauvegarder séparément le monde complet avec ses données Forge et ses configurations privées.

## Documentation

- [Fonctionnalités et règles de progression](FONCTIONNALITES.md)
- [Interfaces et captures de jeu](INTERFACES.md)
- [Architecture, dépendances et tests](ARCHITECTURE.md)
- [Historique des changements](CHANGELOG.md)
- [Limites et travail restant](TODO.md)
- [Consignes de maintenance et synchronisation pour les agents](AGENTS.md)

Les guides et tableaux portant un numéro de version décrivent leur état historique. Pour le fonctionnement actuel, consulter les documents Markdown et les sources sur `main`.
