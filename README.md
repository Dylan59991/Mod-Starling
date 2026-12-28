# Starling

Mod pour Minecraft Java 1.20.1 avec Forge 47.4.0 et un JDK 17.
Le seul ajout est l’onglet créatif Starling. L’étoile du Nether sert uniquement d’icône.

## Compilation et contrôle en jeu

1. Depuis la racine, lancer `./gradlew build`. Le JAR attendu est `build/libs/starling-1.20.1-0.1.0.jar`.
2. Lancer `./gradlew runClient`. Sous Windows, remplacer `./gradlew` par `.\gradlew.bat`.
3. Créer un monde en mode Créatif, ouvrir l’inventaire avec E et parcourir les pages avec les flèches.
4. Survoler l’étoile pour vérifier le nom Starling, puis cliquer dessus. La grille de la catégorie doit être vide. La barre d’accès rapide conserve les objets du joueur.
5. Prendre une capture avec F2 au survol puis une autre après sélection. Les fichiers se trouvent dans `run/screenshots/`.

## Captures en jeu

![Onglet Starling vide](docs/starling.png)

![Infobulle Starling](docs/infobulle.png)
