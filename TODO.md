# Travail restant et limites connues

État de la sauvegarde initiale de la version 0.23.0 en développement. Les points suivants sont à vérifier ou à traiter dans des tâches distinctes.

## Vérifications prioritaires

- [ ] Mesurer la densité des moulins sur plusieurs graines, tester les interactions simultanées et les protections de terrain. Vérifier les quatre talents en conditions réelles sur un serveur dédié.

- [ ] Tester sur un serveur dédié à plusieurs joueurs. Vérifier les achats simultanés sur le dernier stock, les contributions communes et la séparation des inventaires et des soldes.
- [ ] Charger une copie de monde 0.22.0 et comparer avant et après sauvegarde les licences, prestiges, quêtes, familiers, recettes, historiques, lots en attente et paramètres personnalisés.
- [ ] Redémarrer un serveur avec une relance scellée en attente et reprendre une série en inventaire plein. Vérifier une seule attribution par bloc.
- [ ] Vérifier les cinq plans du Restaurateur sur plusieurs jours. Reproduire notamment le cas de deux positions de mêmes coordonnées dans deux dimensions après un changement de chantier. La clé de position locale et la clé de site terminé ont des formats différents. L’impact éventuel sur le crédit d’XP reste à établir.
- [ ] Tester les changements d’échelle et les petites résolutions dans toutes les vues, avec une collection vide et un profil avancé.

## Limites fonctionnelles

- Les restaurations contrôlent les matériaux et les emplacements. La détection automatique d’une ruine et la reconnaissance de sa forme ne sont pas implémentées.
- La compatibilité des verrous de craft dépend des menus, machines et types de recette exposés par les autres mods. Vérifier chaque intégration avant d’annoncer sa prise en charge.
- Les zones Lucky dépendent de la configuration du serveur. Vérifier les extensions de protection de terrain et les règles de chaque arène avant mise en production.

## Maintenance technique

- [ ] Refaire une compilation à partir d’un cache vide avec les services de Minecraft accessibles. Le contrôle initial a réussi avec les dépendances en cache et un avertissement de récupération de l’index des ressources.
- [ ] Actualiser les anciennes notices de vérification. Le scénario de référence est désormais `CHECK23`. La tâche Gradle `test` ne lance aucun test de jeu.
- [ ] Rendre les générateurs graphiques historiques indépendants des chemins externes avant de les réutiliser. Les ressources déjà générées sont présentes dans les sources.
- [ ] Vérifier les API Gradle dépréciées avant tout changement de version majeure du wrapper.
