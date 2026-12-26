# Travail restant et limites connues

## Agriculture 1.3.3

- [ ] Mesurer le coût du rendu animé de plusieurs jardins voisins avec des shaders.
- [ ] Vérifier la migration sur un monde de joueur contenant les seize machines de la 1.3.2.

## Suivi de la 1.3.2

- [x] Vérifier les modèles en inventaire, le lien avec les blocs, la pagination agricole et les variantes de machines.
- [ ] Mesurer les performances dans de grandes fermes avec shaders et comparer les objets en main sous différents champs de vision.
- [ ] Contrôler une copie de sauvegarde 1.3.1 avec une collection de caisses déjà avancée.

## Suivi de la 1.3

- [ ] Tester sur une copie de monde 1.2 possédant plusieurs mairies, des coffres déjà ouverts et des inventaires de mods tiers.
- [ ] Terminer les quinze quêtes en survie sans accélération. Vérifier la lisibilité des repères sous la neige et sur les terrains très accidentés.
- [ ] Mesurer les temps réels d’incubation jusqu’à 72 heures et vérifier l’équilibrage des six spécialisations.
- [x] Séparer les illustrations des commandes des dix écrans et différencier les silhouettes des trois gardiens et des habitations.
- [ ] Évaluer les performances de plusieurs jardins de 11 × 11 à maturité et la visibilité des ailes du dragon près des façades.

Suivi antérieur de la version 1.1.2. Les points suivants sont à vérifier ou à traiter dans des tâches distinctes.

## Vérifications prioritaires

- [ ] Mesurer la densité des moulins sur plusieurs graines, vérifier les quatre rotations et les interactions avec les mods de terrain. Vérifier les quatre talents en conditions réelles en survie solo.
- [ ] Charger une copie de monde 0.22.0 et comparer avant et après sauvegarde les licences, prestiges, quêtes, familiers, recettes, historiques, lots en attente et paramètres personnalisés.
- [x] Rouvrir le monde avec un choix Lucky scellé et un lot de caisse en attente, inventaire plein. Vérifier la remise unique après libération des places.
- [ ] Vérifier les cinq plans du Restaurateur sur plusieurs jours. Reproduire notamment le cas de deux positions de mêmes coordonnées dans deux dimensions après un changement de chantier. La clé de position locale et la clé de site terminé ont des formats différents. L’impact éventuel sur le crédit d’XP reste à établir.
- [ ] Tester les changements d’échelle et les petites résolutions dans toutes les vues, avec une collection vide et un profil avancé.

## Limites fonctionnelles

- Les restaurations contrôlent les matériaux et les emplacements. La détection automatique d’une ruine et la reconnaissance de sa forme ne sont pas implémentées.
- La compatibilité des verrous de craft dépend des menus, machines et types de recette exposés par les autres mods. Vérifier chaque intégration avant d’annoncer sa prise en charge.
- Les zones Lucky dépendent de la configuration locale. Vérifier les extensions de protection de terrain et les règles de chaque arène avant mise en production.

## Maintenance technique

- [ ] Refaire une compilation à partir d’un cache vide avec les services de Minecraft accessibles. Le contrôle initial a réussi avec les dépendances en cache et un avertissement de récupération de l’index des ressources.
- [ ] Actualiser les anciennes notices de vérification. Le scénario de référence est désormais `CHECK23`. La tâche Gradle `test` ne lance aucun test de jeu.
- [ ] Rendre les générateurs graphiques historiques indépendants des chemins externes avant de les réutiliser. Les ressources déjà générées sont présentes dans les sources.
- [ ] Vérifier les API Gradle dépréciées avant tout changement de version majeure du wrapper.
