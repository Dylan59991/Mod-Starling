# Starling

[Télécharger Starling 0.3.0 pour Forge 1.20.1](releases/starling-1.20.1-0.3.0.jar)

Mod pour Minecraft Java 1.20.1 avec Forge 47.4.0 et un JDK 17.
Le mod inclut l’onglet créatif Starling et un pass accessible avec `/pass`. L’étoile du Nether sert uniquement d’icône.

## Compilation et contrôle en jeu

1. Depuis la racine, lancer `./gradlew build`. Le JAR attendu est `build/libs/starling-1.20.1-0.3.0.jar`.
2. Lancer `./gradlew runClient`. Sous Windows, remplacer `./gradlew` par `.\gradlew.bat`.
3. Créer un monde en mode Créatif, ouvrir l’inventaire avec E et parcourir les pages avec les flèches.
4. Survoler l’étoile pour vérifier le nom Starling, puis cliquer dessus. La grille de la catégorie doit être vide. La barre d’accès rapide conserve les objets du joueur.
5. Prendre une capture avec F2 au survol puis une autre après sélection. Les fichiers se trouvent dans `run/screenshots/`.

## Captures en jeu

![Onglet Starling vide](docs/starling.png)

![Infobulle Starling](docs/infobulle.png)

## Starling Pass

Installer le même JAR sur le serveur et les clients. Utiliser `/pass` dans le chat et Échap pour fermer. Les zones de clic suivent le cadre 16:9 quelle que soit l’échelle de l’interface.

- Récompenses : 100 niveaux gratuits, 100 Premium et 150 Élite. Compter 1 000 XP par niveau, départ au niveau 1. Chaque case comprend un lot de 1 à 3 récompenses. Les flèches et la molette parcourent les niveaux. Une carte donne sa récompense. « Tout récupérer » traite tous les paliers accessibles, y compris les pages hors écran. Les objets en surplus tombent aux pieds du joueur.
- Missions : 15 types d’actions avec des objectifs gradués, soit 375 missions par catégorie. Chaque catégorie suit trois objectifs en parallèle. Valider chaque mission terminée puis cliquer sur le coffre bonus pour passer à la série suivante. Les missions quotidiennes se renouvellent à minuit UTC et les hebdomadaires tous les sept jours depuis le début de la saison.
- Boutique Pass : les cristaux se gagnent via les récompenses, missions, événements et défis. Il n’existe plus d’achat de cristaux. Cliquer deux fois sur une offre pour confirmer. Le Premium coûte 1 000 cristaux. L’Élite coûte 1 800 cristaux et inclut le Premium, le plafond de niveau 150 et +50 % d’XP sur les objectifs. Les tarifs sont fixes, même pour les joueurs déjà Premium.
- Packs : Démarrage (Premium et 10 niveaux) à 1 300, Prestige (Élite, 25 niveaux et couronne) à 2 400, Progression (10 niveaux) à 300 cristaux. Un niveau à l’unité coûte 100 cristaux. Un achat qui dépasse le plafond est refusé.
- Collection : dans la boutique, ouvrir « Collection • 50 objets ». Cliquer sur un objet pour aller à son premier palier Élite. Les 50 objets se répètent sur les 150 niveaux. Le bâton lance une boule de feu et la potion de mana réinitialise son délai. La clé ouvre le coffre astral de la collection. La cloche affiche les 30 derniers changements de niveau.
- Défis d’Élite : cinq rangs de 100 défis accessibles à tous. Trois objectifs avancent en parallèle par rang. Après validation, un nouvel objectif prend la place du précédent. Cliquer sur les coffres de palier tous les 20 défis. Pour les donjons, détruire un générateur. Les boss sont le Wither et le dragon, le boss d’ombre est le Warden.
- Administration : en Créatif, cliquer sur la roue dentée. Sur serveur, seuls les opérateurs de niveau 2 ou supérieur peuvent modifier les saisons, la maintenance du pass, les délégations et les événements. En solo, le propriétaire du monde a aussi ces droits. Un joueur délégué en Créatif peut attribuer des coffres, des cristaux ou de l’XP aux joueurs connectés. Les commandes et le journal concernent uniquement le pass. Une action administrative demande un second clic. La nouvelle saison réinitialise la progression saisonnière pour tous les joueurs et conserve les soldes.
- Améliorations : bonus de 20 % sur les missions et de 10 % sur celles de marche, cumulables pour la saison.
- Défis d’Élite, Événements et Saison : cliquer sur la ligne de l’objectif atteint pour le valider. Le défi des 5 000 monstres est commun au monde. Le classement affiche les 30 premiers participants.
- Chaque saison dure 38 jours calendaires UTC. Les pièces et cristaux sont conservés. Les Archives gardent les 12 dernières saisons jouées. Les paliers, achats saisonniers et missions sont réinitialisés au changement de saison. Les données sont stockées dans `data/starling_pass.dat` dans le monde.

Les réglages par défaut sont définis dans `Catalog.java` et `PassData.java`. Les contrôles automatisés de progression, de catalogue et de retrait s’exécutent avec `./gradlew passChecks` et lors du build.

## Captures F2 de la version 0.3.0

Dans une copie du monde de test en solo, le joueur commence avec 3 250 cristaux et une récompense gratuite déjà récupérée. Le panneau administrateur lui accorde un niveau. Le Pass Élite coûte 1 800 cristaux et les cinq lots restants lui rapportent 20 cristaux supplémentaires.

![Les trois parcours après activation du Pass Élite](docs/elite-parcours.png)

[Après le retrait groupé en Créatif](docs/elite-retrait.png) · [Le même écran en Survie sans la roue dentée](docs/elite-survie.png) · [Notifications](docs/elite-notifications.png)

![Boutique Pass](docs/elite-boutique.png)

![Collection des 50 objets](docs/elite-collection.png)

![Défis d’Élite au rang Or](docs/elite-defis.png)

[Voir les défis du rang Bronze](docs/elite-bronze.png)

![Tableau de bord administrateur](docs/elite-admin.png)

## Captures F2 de la version 0.2.0

[Début de partie au niveau 1](docs/pass-debut.png). Les images suivantes proviennent d’une copie locale du monde préparée au niveau 12. Les bonus de mission et de marche sont actifs. La mission de minage rapporte donc 300 XP au lieu de 250.

![Récompenses gratuites et Premium](docs/pass-recompenses.png)

![Mission disponible](docs/pass-missions.png)

![Après validation du minage](docs/pass-validation.png)
