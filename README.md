# Mod-Starling

**Starling** ajoute une économie, des pass de saison, des familiers, un arbre de fabrication et des événements à Minecraft Java. Le serveur conserve la progression des joueurs et décide des achats, des déblocages et des récompenses.

| Référence | Valeur |
|---|---|
| Code de référence | [Dylan59991/Mod-Starling, branche main](https://github.com/Dylan59991/Mod-Starling/tree/main) |
| État importé | 0.23.0 en développement, après la distribution 0.22.0 |
| Environnement | Minecraft Java 1.20.1, Forge 47.3.0, JDK 17 |
| Compilation | Gradle 8.8 et ForgeGradle 6.0.36 |
| Identifiant | `starling` |
| Licence déclarée | All Rights Reserved |

![Sélection des quatorze pass dans la partie de test](docs/images/list23.png)

## Premiers pas

1. Sauvegarder le monde et le dossier de configuration avant toute mise à niveau.
2. Installer la même version du JAR dans le dossier `mods` du serveur et des clients. Retirer l’ancienne copie du JAR pour éviter un doublon.
3. Essayer dans un monde de test. Utiliser `/boutique` pour ouvrir le marché et `/craft` pour étudier une recette avant d’utiliser un objet verrouillé.
4. Consulter `/pass` pour les objectifs puis `/familiers`, `/crates` et `/lucky` pour les collections et les tirages.

| Système | Accès et usage |
|---|---|
| Économie | `/money`, `/pay`, `/sell hand`, `/sell all` et `/boutique` pour les prix, stocks, offres, favoris et échanges entre joueurs |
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

Sous Windows, utiliser `gradlew.bat` et `py -3`. Le résultat de cette version est `build/libs/starling-1.20.1-0.23.0.jar`. Lancer `./gradlew runClient` pour tester le client ou `./gradlew runServer` pour vérifier un serveur dédié isolé, sous réserve d’acceptation personnelle du contrat Minecraft. Les contrôles Python utilisent la bibliothèque standard.

Pour tester l’intégration graphique, suivre [la procédure de test](ARCHITECTURE.md#vérification). Les textures, modèles et données générés sont déjà versionnés. Les outils artistiques sont facultatifs.

## Configurer et conserver la progression

Le fichier `config/starling-pass-09.properties` règle la saison et les récompenses. Le fichier `config/starling-lucky.json` règle les tirages, les stocks, les saisons et les zones. Les valeurs par défaut figurent dans les ressources et le code du mod. Les administrateurs peuvent recharger leurs modifications avec `/pass admin reload` et `/lucky admin reload`.

Le dépôt sauvegarde le projet de développement. Les données individuelles de jeu restent dans le monde du serveur. Sauvegarder séparément le monde complet avec ses données Forge et ses configurations privées.

## Documentation

- [Fonctionnalités et règles de progression](FONCTIONNALITES.md)
- [Interfaces et captures de jeu](INTERFACES.md)
- [Architecture, dépendances et tests](ARCHITECTURE.md)
- [Historique des changements](CHANGELOG.md)
- [Limites et travail restant](TODO.md)
- [Consignes de maintenance et synchronisation pour les agents](AGENTS.md)

Les guides et tableaux portant un numéro de version décrivent leur état historique. Pour le fonctionnement actuel, consulter les documents Markdown et les sources sur `main`.
