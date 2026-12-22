# Mod-Starling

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

## Village évolutif • version 1.2.0 de la branche principale

Explore les plaines, les prairies et les savanes encore vierges. Dans le village en ruine, fais un clic droit sur Aldric ou sur la table entre les deux lanternes. La première mission demande quatre planches de chêne. Il en faut huit autres et huit blocs de pierre pour restaurer la mairie.

[Guide du village](VILLAGE.md) · [Les 15 spécialistes](docs/images/village-tab-2.png) · [Les 12 objets](docs/images/village-tab-11.png) · [Les 4 boss](docs/images/village-tab-5.png)

![Gestion du village](docs/images/village-tab-0.png)

La version 1.2.0 se compile depuis les sources de la branche principale. Les téléchargements de la 1.0.0 ci-dessus sont antérieurs au village.

## Meunier Arcaniste • depuis la version 1.1.2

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

Sous Windows, utiliser `gradlew.bat` et `py -3`. La compilation de la branche actuelle produit `build/libs/starling-1.20.1-1.2.0.jar`. Lancer `./gradlew runClient` pour tester la partie solo. Les contrôles Python utilisent la bibliothèque standard.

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
