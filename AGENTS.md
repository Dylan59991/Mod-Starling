# Consignes permanentes pour Starling

Ces règles s’appliquent à l’ensemble du dépôt et à chaque intervention de développement. Le dépôt GitHub `Dylan59991/Mod-Starling` est la référence principale. La branche de référence est `main`. Répondre au propriétaire en français.

## Avant de travailler

1. Lire ce fichier, le README, l’architecture et les documents du système concerné. Repérer aussi les instructions locales éventuelles.
2. Vérifier le dossier de travail, la branche, les changements locaux, l’identité du dépôt distant et sa branche par défaut. Exécuter `git fetch origin` si l’accès est disponible. Ne jamais afficher une URL contenant des identifiants.
3. Partir de la version GitHub à jour. Sur une branche propre en retard, employer une avance rapide. Conserver le travail local et les modifications de l’utilisateur. En cas de divergence, intégrer proprement ou isoler les changements sur une branche dédiée. Ne jamais écraser l’historique.
4. Maintenir Java 17, Forge 1.20.1, les identifiants de registre et la compatibilité des mondes, sauf évolution demandée et documentée. Ne changer aucune fonctionnalité dans une tâche de sauvegarde.

## Après chaque tâche terminée

Cette procédure est obligatoire après tout ajout de système, changement d’interface, ajout ou modification d’objet, bloc, minerai, boss ou familier, correction de bug, changement de code, ressource ou configuration et publication de version. Elle s’applique aussi aux changements de documentation. Le propriétaire a demandé la synchronisation sans rappel manuel.

1. Examiner `git status`, les différences et les fichiers nouveaux. Vérifier les ressources liées et les éventuelles migrations. Ne pas mélanger de travail étranger à la tâche.
2. Effectuer les tests pertinents. Pour le code ou les ressources, lancer `./gradlew clean build`, puis `python3 tools/verify_snapshot.py`. Utiliser `python3 check22.py` pour la référence du catalogue 0.22 et mettre à jour le contrôle si le catalogue évolue. Tester en jeu les écrans et parcours touchés. Pour la documentation seule, contrôler les liens et la concordance avec le projet. Indiquer les tests non exécutés et les échecs.
3. Actualiser les documents concernés parmi `README.md`, `ARCHITECTURE.md`, `FONCTIONNALITES.md`, `INTERFACES.md`, `TODO.md` et ces consignes. Mettre à jour `CHANGELOG.md` à chaque tâche. Distinguer travail en cours, version testée et version publiée.
4. Vérifier la confidentialité avant tout envoi. Ce dépôt est public. Exclure clés, jetons, mots de passe, fichiers de connexion, coordonnées privées, journaux, mondes, données individuelles, caches, captures sensibles et configurations réelles de production. Vérifier le contenu indexé avec `git diff --cached --stat`, `git diff --cached --check` et une revue adaptée des fichiers. Utiliser une identité de commit non confidentielle. Ne jamais inclure un secret dans un remote, un message de commit ou une PR.
5. Indexer explicitement les fichiers de la tâche et créer un commit descriptif en français. Aucune modification ne doit rester oubliée. Éviter les commits vides et les publications de version non demandées.
6. Si les droits et les règles de branche le permettent, pousser le commit sur la branche de travail autorisée. Sur `main`, employer `git push origin HEAD:refs/heads/main`. Ne jamais forcer un envoi. Si la branche est protégée ou si la tâche suit un flux de revue, pousser une branche dédiée et créer une pull request vers `main`. Inclure résumé, tests, changements de données et limites. Si aucune écriture distante n’est possible, conserver le commit, produire une sauvegarde Git locale et préparer le titre et le corps de la PR. Signaler précisément le droit manquant. Ne pas créer de fork public sans autorisation.
7. Vérifier la synchronisation avec `git rev-parse HEAD` puis `git ls-remote origin refs/heads/<branche>`. Les SHA complets doivent coïncider. Vérifier le commit sur GitHub et, si nécessaire, la branche source et la destination de la PR. Pour une PR non fusionnée, dire explicitement que `main` reste inchangée. Si le distant a avancé, contrôler l’ascendance du commit avant de conclure. Contrôler à nouveau `git status`.
8. Dans le bilan, indiquer ce qui a changé, tests, état de la synchronisation, branche, lien du commit ou de la PR et toute action manuelle nécessaire. Signaler toute erreur. Une copie locale seule ne confirme jamais un envoi réussi.

## Règles de réalisation

- Le serveur arbitre les coûts, droits, tirages et récompenses. Tester les doubles clics, les inventaires pleins, la déconnexion et la persistance lorsque ces mécanismes changent.
- Ne pas réordonner les familiers, pistes ou variantes enregistrés par index sans migration. Préserver les identifiants de sauvegarde. Ne jamais distribuer `verification/ClientTest.java` dans le JAR.
- Préserver les sources Java et les ressources nécessaires sous `src/main`, le wrapper et les scripts de compilation. Les anciens générateurs sont à exécuter uniquement dans une copie isolée.
- Pour une livraison de développement, fournir les fichiers demandés, les captures réellement vérifiées si l’interface change et 50 idées pour les prochaines évolutions de Starling, sauf consigne contraire. Une sauvegarde de code ne constitue pas une sortie de version.
- Si une règle de l’environnement empêche une opération, le signaler honnêtement. Ces consignes guident les agents qui ouvrent le dépôt. Elles n’installent aucun processus permanent et ne confèrent aucun droit d’écriture GitHub.
