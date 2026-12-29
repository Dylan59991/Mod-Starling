# Starling — consignes pour les assistants IA

- Lire le code existant et vérifier Git avant toute intervention. Ne supprimer aucun code de Dylan et préserver ses modifications locales.
- Reprendre et étendre les classes et conventions existantes. Éviter les réécritures et les doublons. Rester sur Minecraft Java 1.20.1, Forge 47.4.0 et Java 17.
- Limiter chaque changement à la demande. Garder l’onglet Starling visible et vide jusqu’à demande explicite d’ajout de contenu.
- Exécuter `./gradlew build` et vérifier les changements visibles avec `./gradlew runClient`. Signaler précisément les échecs et les vérifications non réalisées.
- À la fin de chaque développement, répondre en français dans le chat avec 50 idées nouvelles et 50 améliorations distinctes. Ne pas les implémenter sans demande.
- Pour chaque amélioration proposée, préciser le ou les systèmes concernés, par exemple « Battle Pass — Filtrer les missions par difficulté ».
- Joindre des captures réelles en jeu du système développé, en contexte et en détail. Si le client est bloqué, expliquer pourquoi et indiquer comment reproduire la vérification. Ne jamais présenter une maquette comme une capture.
- À chaque livraison du mod, compiler avec `./gradlew build`, vérifier le JAR Forge réobfusqué de la version courante, le copier dans `releases/` avec `./gradlew stageRelease` et le publier sur GitHub dans le même commit que les sources. Conserver les versions déjà livrées. Vérifier la branche distante et signaler tout échec.
- Pour chaque nouvelle interface, suivre la méthode du Starling Pass (`PassScreen` et `PassArt`). Adapter le décor, les icônes et la disposition au système et aux références fournis. Dessiner les états dynamiques à la résolution de référence et utiliser les mêmes coordonnées mises à l’échelle pour les zones cliquables. Aucun bouton Minecraft superposé. Vérifier les actions et les permissions côté serveur, puis tester le rendu et les clics en jeu.
