# Consignes permanentes pour Starling

Ces règles s’appliquent à l’ensemble du dépôt et à chaque intervention de développement. Le dépôt GitHub `Dylan59991/Mod-Starling` est la référence principale. La branche de référence est `main`. Répondre au propriétaire en français.

## Avant de travailler

1. Lire ce fichier, le README, l’architecture et les documents du système concerné. Repérer aussi les instructions locales éventuelles.
2. Vérifier le dossier de travail, la branche, les changements locaux, l’identité du dépôt distant et sa branche par défaut. Exécuter `git fetch origin` si l’accès est disponible. Ne jamais afficher une URL contenant des identifiants.
3. Partir de la version GitHub à jour. Sur une branche propre en retard, employer une avance rapide. Conserver le travail local et les modifications de l’utilisateur. En cas de divergence, intégrer proprement ou isoler les changements sur une branche dédiée. Ne jamais écraser l’historique.
4. Maintenir Java 17, Forge 1.20.1, les identifiants de registre et la compatibilité des mondes, sauf évolution demandée et documentée. Ne changer aucune fonctionnalité dans une tâche de sauvegarde.

## Interfaces et visuels

- Avant d’étendre une interface, comparer l’écran existant, ses captures et ses composants. Conserver la disposition, les dimensions, les couleurs, la typographie, les bordures, les icônes et les interactions, sauf demande explicite de refonte.
- Réutiliser les boutons et styles de l’écran pour tout ajout, y compris les états survolé, sélectionné et désactivé. Si la place manque, privilégier la pagination ou le défilement existants. Éviter de déplacer ou de comprimer les éléments en place. Vérifier la lisibilité et les zones cliquables en jeu.

## Après chaque tâche terminée

Cette procédure est obligatoire après tout ajout de système, changement d’interface, ajout ou modification d’objet, bloc, minerai, boss ou familier, correction de bug, changement de code, ressource ou configuration et publication de version. Elle s’applique aussi aux changements de documentation. Le propriétaire a demandé la synchronisation sans rappel manuel.

1. Examiner `git status`, les différences et les fichiers nouveaux. Vérifier les ressources liées et les éventuelles migrations. Ne pas mélanger de travail étranger à la tâche.
2. Effectuer les tests pertinents. Pour le code ou les ressources, lancer `./gradlew clean build`, puis `python3 tools/verify_snapshot.py`. Utiliser `python3 check22.py` pour la référence du catalogue 0.22 et mettre à jour le contrôle si le catalogue évolue. Tester en jeu les écrans et parcours touchés. Pour la documentation seule, contrôler les liens et la concordance avec le projet. Indiquer les tests non exécutés et les échecs.
3. Actualiser les documents concernés parmi `README.md`, `ARCHITECTURE.md`, `FONCTIONNALITES.md`, `INTERFACES.md`, `TODO.md` et ces consignes. Mettre à jour `CHANGELOG.md` à chaque tâche. Distinguer travail en cours, version testée et version publiée.
4. Vérifier la confidentialité avant tout envoi. Ce dépôt est public. Exclure clés, jetons, mots de passe, fichiers de connexion, coordonnées privées, journaux, mondes, données individuelles, caches, captures sensibles et configurations réelles de production. Vérifier le contenu indexé avec `git diff --cached --stat`, `git diff --cached --check` et une revue adaptée des fichiers. Utiliser une identité de commit non confidentielle. Ne jamais inclure un secret dans un remote, un message de commit ou une PR.
5. Indexer explicitement les fichiers de la tâche et créer un commit descriptif en français. Aucune modification ne doit rester oubliée. Éviter les commits vides et les publications de version non demandées.
6. Si les droits et les règles de branche le permettent, pousser le commit sur la branche de travail autorisée. Sur `main`, employer `git push origin HEAD:refs/heads/main`. Ne jamais forcer un envoi. Si la branche est protégée ou si la tâche suit un flux de revue, pousser une branche dédiée et créer une pull request vers `main`. Inclure résumé, tests, changements de données et limites. Si aucune écriture distante n’est possible, conserver le commit, produire une sauvegarde Git locale et préparer le titre et le corps de la PR. Signaler précisément le droit manquant. Ne pas créer de fork public sans autorisation.
7. À chaque fin de développement, intégrer les nouveautés dans `main` sans attendre un rappel. Pour une branche de travail, vérifier les commits, la cible, les tests et le SHA de tête puis fusionner la PR de cette tâche dans `main` sur GitHub. Réutiliser la PR ouverte si elle correspond. Ne pas fusionner d’autres travaux ni contourner les protections. En cas de conflit, résoudre ce qui peut l’être sans perdre de modifications et refaire les vérifications. Si un contrôle ou une approbation obligatoire reste en attente, activer la fusion automatique si possible et signaler son état réel.
8. Comparer `git rev-parse HEAD` à `git ls-remote origin refs/heads/<branche>` après l’envoi. Récupérer ensuite `origin/main`, vérifier le statut de la PR et confirmer que le commit de fusion ou le commit envoyé directement est présent dans la branche principale distante. Contrôler à nouveau `git status`. Si l’intégration est bloquée, indiquer ce qui manque et si les nouveautés restent absentes de `main`.
9. Dans le bilan, décrire les changements, tests, erreurs et actions manuelles éventuelles. Donner le lien GitHub du commit ou de la PR et l’état vérifié de `main`. Distinguer une fusion d’une publication de version.

## Livraison dans le chat

À chaque fin de développement, sauf consigne contraire du propriétaire, fournir en français les éléments suivants directement dans le chat.

- **50 idées numérotées au total**, réparties entre nouveautés variées (systèmes, objets, créatures, structures, exploration, etc.) et améliorations concrètes des systèmes existants ou prévus (Crates, Lucky Blocks, familiers, pass, boutique, moulin, etc.). Pour chaque idée, indiquer explicitement **le système concerné** et **l’idée proposée**. Si l’idée crée un système, préciser son nom et le signaler comme nouveau. Distinguer clairement les propositions du contenu livré. Un fichier ou un lien peut compléter la liste, jamais la remplacer.
- **Aperçus en jeu** des interfaces créées ou modifiées, des objets, des textures, des créatures, des structures et des autres changements visibles. Afficher les captures dans le chat, avec des légendes et des liens vers les images en taille réelle. Vérifier les captures dans le client Forge de test et écarter les données personnelles. Identifier séparément les planches de textures et les maquettes. Si une capture est impossible, préciser laquelle et pourquoi.
- **Fichiers demandés et installation** avec un lien direct vers le JAR vérifié pour une livraison jouable. Quand une publication est autorisée, vérifier le téléchargement sur GitHub et distinguer le mod installable des archives du code source.

## Règles de réalisation

- Starling reste réservé au solo. Le serveur intégré de Minecraft arbitre les coûts, droits, tirages et récompenses. Tester les doubles clics, les inventaires pleins, la déconnexion et la persistance lorsque ces mécanismes changent.
- Ne pas réordonner les familiers, pistes ou variantes enregistrés par index sans migration. Préserver les identifiants de sauvegarde. Ne jamais distribuer `verification/ClientTest.java` dans le JAR.
- Préserver les sources Java et les ressources nécessaires sous `src/main`, le wrapper et les scripts de compilation. Les anciens générateurs sont à exécuter uniquement dans une copie isolée.
- Si une règle de l’environnement empêche une opération, le signaler honnêtement. Ces consignes guident les agents qui ouvrent le dépôt. Elles n’installent aucun processus permanent et ne confèrent aucun droit d’écriture GitHub.
