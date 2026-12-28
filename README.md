# Starling

Mod pour Minecraft Java 1.20.1 avec Forge 47.4.0 et un JDK 17.
Le mod inclut l’onglet créatif Starling et un pass accessible avec `/pass`. L’étoile du Nether sert uniquement d’icône.

## Compilation et contrôle en jeu

1. Depuis la racine, lancer `./gradlew build`. Le JAR attendu est `build/libs/starling-1.20.1-0.2.0.jar`.
2. Lancer `./gradlew runClient`. Sous Windows, remplacer `./gradlew` par `.\gradlew.bat`.
3. Créer un monde en mode Créatif, ouvrir l’inventaire avec E et parcourir les pages avec les flèches.
4. Survoler l’étoile pour vérifier le nom Starling, puis cliquer dessus. La grille de la catégorie doit être vide. La barre d’accès rapide conserve les objets du joueur.
5. Prendre une capture avec F2 au survol puis une autre après sélection. Les fichiers se trouvent dans `run/screenshots/`.

## Captures en jeu

![Onglet Starling vide](docs/starling.png)

![Infobulle Starling](docs/infobulle.png)

## Starling Pass

Installer le même JAR sur le serveur et les clients. Utiliser `/pass` dans le chat et Échap pour fermer. Les zones de clic suivent le cadre 16:9 quelle que soit l’échelle de l’interface.

- Récompenses : 100 niveaux de 1 000 XP, départ au niveau 1. Les flèches et la molette parcourent les niveaux. Une carte donne sa récompense. « Tout récupérer » traite tous les paliers accessibles, y compris les pages hors écran. Les objets en surplus tombent aux pieds du joueur.
- Missions : 15 types d’actions avec des objectifs gradués, soit 375 missions par catégorie. Chaque catégorie suit trois objectifs en parallèle. Valider chaque mission terminée puis cliquer sur le coffre bonus pour passer à la série suivante. Les missions quotidiennes se renouvellent à minuit UTC et les hebdomadaires tous les sept jours depuis le début de la saison.
- Boutique : chaque mission donne 5 cristaux en plus de son XP. Une émeraude ou 100 pièces s’échangent contre 10 cristaux. Cliquer une deuxième fois sur la même offre pour confirmer. Le Premium coûte 500 cristaux et ouvre aussi les paliers déjà franchis. Aucune transaction en argent réel.
- Améliorations : bonus de 20 % sur les missions et de 10 % sur celles de marche, cumulables pour la saison.
- Défis d’Élite, Événements et Saison : cliquer sur la ligne de l’objectif atteint pour le valider. Le défi des 5 000 monstres est commun au monde. Le classement affiche les 30 premiers participants.
- Chaque saison dure 38 jours calendaires UTC. Les pièces et cristaux sont conservés. Les Archives gardent les 12 dernières saisons jouées. Les paliers, achats saisonniers et missions sont réinitialisés au changement de saison. Les données sont stockées dans `data/starling_pass.dat` dans le monde.

Les réglages par défaut sont définis dans `Catalog.java` et `PassData.java`. Les contrôles automatisés de progression, de catalogue et de retrait s’exécutent avec `./gradlew passChecks` et lors du build.

## Captures F2 du Pass

[Début de partie au niveau 1](docs/pass-debut.png). Les images suivantes proviennent d’une copie locale du monde préparée au niveau 12. Les bonus de mission et de marche sont actifs. La mission de minage rapporte donc 300 XP au lieu de 250.

![Récompenses gratuites et Premium](docs/pass-recompenses.png)

![Mission disponible](docs/pass-missions.png)

![Après validation du minage](docs/pass-validation.png)
