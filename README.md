# Starling

[Télécharger Starling 0.12.0 pour Forge 1.20.1](releases/starling-1.20.1-0.12.0.jar)

[Administration, aperçu Premium et calendrier Flash en jeu](docs/0.12.0/README.md) · [Boutique Premium, catalogue et offres flash en jeu](docs/0.11.0/README.md) · [Starling Market en jeu](docs/0.10.0/README.md) · [Atelier, Club et ouvertures ×50 en jeu](docs/0.9.0/README.md) · [Boutique, Pass et crate Anniversaire en jeu](docs/0.8.0/README.md) · [Menus défilants 0.7.4 en jeu](docs/0.7.4/README.md) · [Œufs virtuels 0.7.3 en jeu](docs/0.7.3/README.md) · [Infobulles 0.7.2 en jeu](docs/0.7.2/README.md) · [Battle Pass 0.7.1 en jeu](docs/0.7.1/README.md) · [Galerie de la version 0.7.0 en jeu](docs/0.7.0/README.md)

Minecraft Java 1.20.1 · Forge 47.4.0 · Java 17

**Depuis la version 0.5.0, GeckoLib est obligatoire.** Placer le JAR de Starling et [GeckoLib 4.8.6 pour Forge 1.20.1](https://modrinth.com/mod/geckolib/version/l8N3pwg6) dans le dossier `mods` du client et du serveur. Garder une seule version de chaque mod dans ce dossier. Pour compiler, Gradle récupère GeckoLib automatiquement.

[Projets Blockbench des 350 familiers](blockbench/README.md) · [150 portraits classiques](docs/familiers-3d.png) · [100 portraits de fête](docs/familiers-fetes.png) · [120 accessoires de fête](docs/accessoires-fetes.png)

Les commandes de départ sont `/boutique`, `/pass`, `/crates` et `/familier`. L’onglet créatif Starling contient les 226 objets enregistrés, dont les clés physiques et les 150 reliques. Les soldes virtuels et le bestiaire appartiennent au compte du joueur dans le monde.

## Administration, aperçu Premium et calendrier Flash • 0.12.0

Installer la même version sur le client et le serveur. Le protocole réseau de la boutique a changé.

### Gérer la boutique

Ouvrir **`/boutique admin`** ou cliquer sur **Administration** en haut de la boutique. Il faut être en Créatif et avoir les droits d’opérateur de niveau 2 ou être le propriétaire du monde solo. Le serveur vérifie les droits à chaque modification.

- **Prix et stocks** permet de rechercher puis sélectionner une offre. Choisir une remise de 0 à 95 %, cliquer sur la durée puis sur **Appliquer**. Les durées proposées vont de 15 minutes à 7 jours. **Fixe** maintient la remise jusqu’à modification. Une remise manuelle remplace la remise automatique de cette offre, y compris à 0 %. **Rétablir le tarif automatique** réactive la rotation.
- **Stock partagé** fixe le nombre de lots disponibles pour tout le monde. Régler la quantité puis cliquer sur **Enregistrer**. Zéro suspend les ventes. **Illimité** retire le plafond. Maj accélère les réglages par pas de dix. Le panier ne réserve aucune unité. Le serveur vérifie encore le tarif et la quantité à la confirmation.
- **Popularité** classe les offres par unités vendues dans ce monde et indique leur part des ventes. Cliquer sur une ligne ouvre son éditeur.
- **Vitrines** programme un article sur la première bannière de l’accueil dès maintenant ou à une heure UTC dans les sept prochains jours. La durée va de 1 à 168 heures. Le planning accepte 48 créneaux sans chevauchement. **Retirer** annule un créneau.
- **Export CSV** copie le journal des paniers validés, abonnements et échanges de devises depuis la version 0.12.0 dans `<monde>/starling-market/transactions-<horodatage>.csv` sur le serveur. Ouvrir en UTF-8 avec le séparateur point-virgule. Les prix de ligne précèdent les avantages personnels. Les débits et les soldes tiennent compte de ces avantages. Le journal contient les UUID des joueurs et reste dans le dossier du monde.

### Examiner un article Premium

Dans **`/boutique` → Boutique Premium**, cliquer sur l’illustration pour voir les effets, les enchantements et le contenu du lot. La zone du prix ajoute directement l’article au panier. Le bandeau présente un équipement différent chaque jour à minuit UTC. Les éditions utilisent leurs modèles d’objets en jeu. Cliquer pour arrêter la rotation, glisser horizontalement ou utiliser la molette, puis reprendre la rotation automatique. **Pièce suivante** parcourt les quatre pièces d’armure.

La possession reflète l’inventaire et les objets portés ou les droits et quantités virtuels du compte. Les coffres placés dans le monde ne sont pas inspectés. L’estimation utilise le taux de base de 10 pièces par cristal sur le prix unitaire après réductions applicables. Seul le panier détermine le total à payer.

### Suivre les offres Flash

Le compteur principal indique le prochain renouvellement horaire. Chaque offre a aussi son propre décompte ou la mention **Fixe**, **Hors promo** ou **Épuisé**. **Tri par remise** classe les cinq offres. **Promotions en cours** étend ce tri à tout le catalogue.

**Calendrier** et **Historique** couvrent chacun sept jours glissants par tranches horaires UTC, heure courante comprise. Les remises automatiques sont recalculées selon la rotation et les modifications manuelles sont conservées. Les montants sont estimés avec les tarifs de base actuels. Pour un prix réellement payé, consulter le reçu ou le CSV. Cliquer sur une offre retrouve son prix actuel dans le catalogue.

Activer **Rappel 5 min** pour recevoir un message en jeu dans les cinq dernières minutes. Le serveur vérifie les joueurs connectés toutes les 30 secondes, regroupe les échéances et ne répète pas le même rappel. Cette option est distincte des alertes de favoris du Club.

## Catalogue, Premium et offres flash • 0.11.0

Dans **/boutique**, utiliser la colonne de gauche pour ouvrir les nouveaux écrans. La boutique contient 850 offres de base, auxquelles s’ajoutent les clés des crates créées dans le monde.

- **Catalogue** propose deux présentations. La grille affiche dix produits par page et la liste cinq, avec un bouton de comparaison. Le tri par popularité compte les unités achetées dans ce monde depuis la mise à jour. Sélectionner une ou plusieurs raretés, déplacer les deux extrémités de la barre de prix ou filtrer les promotions et les favoris. La recherche ignore les accents. **En stock** masque notamment les Pass acquis, les équipements possédés et les clés de crates désactivées.
- **Boutique Premium** propose huit exclusivités, des packs, des cosmétiques et des articles rares. Les StarGems correspondent aux cristaux violets déjà gagnés dans le jeu. Aucun paiement en argent réel.
- **Offres Flash** affiche cinq offres spéciales dont les réductions tournent chaque heure. Le bouton **Objets du mod** ouvre la [liste complète des 226 objets physiques de Starling](docs/0.11.0/objets.md). Les cinq articles en tête de liste bénéficient d’une remise horaire de 35 à 60 %. Les autres restent au prix normal. Survoler un article pour connaître le délai avant sa prochaine remise. La sélection couvre tout le registre en 46 créneaux au maximum.
- **Promotions en cours** rassemble aussi les offres du jour et la vente horaire à −25 %. Un changement de tarif rend la confirmation précédente invalide. Vérifier le total avant de confirmer à nouveau.

La Monture Éthérée se présente sous forme de cristal. Un clic droit dans le vide en terrain dégagé consomme le cristal et invoque un cheval apprivoisé, sellé et lumineux. Tenir le cristal Aura Astrale dans l’une des mains pour afficher un cercle de particules. Les autres éditions utilisent les modèles existants avec des enchantements et des noms spécifiques. Les lots Crate Premium, Crate Flash et Crate Légendaire donnent respectivement dix clés Divines, cinq clés Épiques et trois clés Légendaires virtuelles.

## Starling Market • 0.10.0

**/boutique** ouvre le marché commun. Les anciens onglets de vente du Pass, des familiers et des crates ont été retirés. Les raccourcis pour obtenir des œufs, de l’équipement, des clés ou un Pass ouvrent directement la bonne catégorie. Les menus d’origine restent accessibles par **/pass**, **/familier** et **/crates**.

La colonne de gauche défile à la molette ou avec la barre verticale. Les raccourcis de l’accueil donnent aussi accès à la recherche, aux Pass, au panier, au Club et à l’historique. Cliquer sur le logo revient à l’accueil. Les trois compteurs indiquent les pièces, les cristaux et les points de fidélité. Leurs boutons **+** ouvrent respectivement les échanges de pièces, de cristaux et le Club.

| Rubrique | Contenu |
|---|---|
| Blocs & Déco, Ressources, Armes, Armures, Outils, Consommables | Objets Starling et lots de matériaux |
| Familiers | 350 espèces, places supplémentaires, raccourcis vers les œufs, l’équipement, les poudres et le pack Éclosion |
| Crates & Clés | 13 clés classiques et les clés virtuelles des crates personnalisées du monde |
| Cosmétiques | Ailes, cape, couronne et accessoires |
| Packs et Boosters | Packs d’objets, options Premium et Élite, niveaux et bonus d’XP |
| Événements | Offres du jour, œufs de fête et accessoires d’Halloween et de Noël |
| Marché Noir | Les 150 reliques et des objets spéciaux |
| Battle Pass | Les 17 parcours payants. Le parcours gratuit est actif dès le départ |
| Œufs et Accessoires | 10 types d’œufs virtuels et 180 équipements de familiers |

### Commande groupée

Cliquer sur un article ou sur **+** l’ajoute au panier. **Maj + clic** ajoute dix unités d’un article cumulable. Le panier conserve jusqu’à 64 unités, y compris les anciens articles de la version 0.9.0. Les prix en pièces et en cristaux sont calculés séparément. La recherche porte sur la rubrique ouverte. **Catalogue** recherche dans tout le marché. Le tri classe les prix par monnaie.

Le serveur vérifie le panier avant la distribution. Un achat impossible bloque toute la commande. Retirer la ligne concernée avec **−** puis confirmer à nouveau. Les œufs, clés, équipements, Pass et familiers sont crédités dans leur système d’origine. Pour les objets physiques, prévoir de la place dans l’inventaire. Le surplus tombe au sol aux pieds du joueur.

La réduction du Club, les coupons et les points de fidélité s’appliquent aux articles en cristaux, hors licences et progression du Pass, abonnements et échanges. L’historique réunit les 30 derniers paiements. Depuis les offres vedettes, cliquer sur **Flash → Promotions en cours** pour retrouver la promotion horaire. Les cinq remises en pièces changent de place chaque jour à minuit UTC. Le prix du lot est arrondi à la dizaine inférieure. Vérifier le total après un changement de promotion.

Les Ailes Astrales sont des élytres avec Solidité III. L’Épée Céleste est une épée astrale avec Tranchant V. Givrelin est un pack contenant le Renard givré, dix œufs de Glace et cinquante poudres. Un renard déjà obtenu suit les règles de doublon du bestiaire. Le lot Crate Mythique donne dix clés virtuelles Mythiques.

## Starling 0.9.0

Installer le même JAR sur le serveur et les clients. Les parcours existants gardent leurs identifiants. Les cinq nouveaux ajoutent 500 paliers, soit 2 250 au total.

### Atelier d’administration

Ouvrir **/pass → roue dentée → Atelier**. Il faut être en mode Créatif avec le niveau opérateur 2 ou être le propriétaire du monde solo. Une délégation de cadeaux ne donne pas accès à ces réglages. Cliquer une deuxième fois sur la validation pour enregistrer. Les paramètres sont communs au monde et restent en place lors d’un changement de saison.

- **Pass** — ajuster le prix d’un parcours payant et suspendre ou reprendre sa vente. La suspension conserve les accès déjà acquis et s’applique aussi aux packs donnant ce parcours. Les packs ont leur propre tarif.
- **Récompenses** — choisir un Pass, un niveau et un emplacement dans le lot. Saisir un nom puis utiliser les flèches pour sélectionner un objet et régler sa quantité. Une modification se retrouve dans la recherche 3D et dans les prochaines distributions. Elle ne redonne pas un lot déjà réclamé. **Restaurer le lot initial** retire la modification de cet emplacement.
- **Crates** — créer jusqu’à 12 coffres personnalisés. Choisir un nom, une des 13 tables existantes, un prix en pièces et un bonus garanti à chaque tirage. Les coffres peuvent être modifiés ou fermés sans effacer les clés des joueurs. Une table désactivée ferme également les coffres qui en dépendent.
- **Événements** — lancer une invasion de 20 monstres ou un assaut de 40, choisir la durée en heures, l’XP de base et les cristaux. Un seul événement de combat est actif à la fois. Changer d’événement conserve la progression du jour et la limite d’une récompense par jour. Le bouton Arrêter permet de le fermer plus tôt.
- **Sauvegardes** — à chaque sauvegarde du monde principal, le mod copie les données Starling dans `starling-backups/` dans le dossier du monde. Les dix copies les plus récentes sont conservées. Pour restaurer, arrêter le serveur, faire une copie de sécurité du monde puis copier le fichier choisi à la place de `data/starling_pass.dat`. Les inventaires Minecraft et la configuration Forge sont sauvegardés séparément. Restaurer les données de la même date pour éviter les écarts de solde et d’inventaire.

### Ouvertures groupées

Dans **/crates**, sélectionner une crate, cliquer sur **×50** puis confirmer. Les 50 clés du même type doivent être disponibles au départ. Chaque tirage compte pour la garantie de rareté, les statistiques et l’historique. Parcourir les résultats avec les flèches ou la molette. Les objets en excès tombent aux pieds du joueur. Prévoir de la place dans l’inventaire.

Le bouton **Serveur** ouvre les coffres personnalisés. Obtenir les clés virtuelles dans **/boutique → Crates & Clés** avant de choisir la quantité à ouvrir. Ce stock est indépendant de la clé de la table d’origine. Le bonus garanti est indiqué en haut des résultats.

### Boutique et Club

Dans **/boutique → Catalogue**, trier les prix actuels, choisir une rareté et cliquer sur l’étoile d’une offre pour l’enregistrer. Passer en vue liste puis sélectionner **Comparer** sur deux offres pour lire leur contenu côte à côte. Voir les conditions du Club dans le guide Starling Market.

| Avantage | Conditions |
|---|---|
| Abonnement 7 jours | 120 cristaux du jeu, réduction de 10 % |
| Abonnement 30 jours | 390 cristaux du jeu, réduction de 15 % |
| Coupons | `STARLING10` pour 10 % ou `DRAGON15` pour 15 %, chacun utilisable une fois par joueur dans le monde |
| Fidélité | 1 point par tranche de 10 cristaux payés par commande. Échanger 100 points contre 20 % |
| Alertes | Sur activation, un message en jeu par vente flash concernée, limité aux favoris si au moins un article de la rotation horaire figure parmi eux |

Les abonnements expirent sans renouvellement automatique, même hors connexion. Un seul coupon ou échange de points peut accompagner l’abonnement. Les deux taux s’additionnent après la remise flash. Le prix est arrondi au cristal. Seule la validation réussie du panier consomme le coupon ou les points. Ces avantages et les favoris survivent au changement de saison.

## Boutique, nouveaux Pass et crate Anniversaire • 0.8.0

Installer la même version sur le client et le serveur. Les anciens paliers et leurs récompenses conservent leurs identifiants.

### Panier de la boutique générale

Dans **/boutique**, cliquer sur une offre pour ajouter une unité. **Catalogue • Recherche** permet de saisir le nom d’une offre ou d’un objet inclus. Les boutons + et − ajustent les quantités. Le panier est sauvegardé par joueur et accepte 64 articles. Vérifier le total et le solde prévu avant de cliquer sur **Acheter**, puis **Confirmer**. Les objets physiques qui dépassent la capacité de l’inventaire tombent aux pieds du joueur avec leur propriétaire défini.

Une offre bénéficie de 25 % de réduction par heure, avec un prix arrondi au cristal le plus proche. Cliquer sur **Flash → Promotions en cours** pour la retrouver. Le serveur vérifie le prix au moment du paiement et demande une nouvelle confirmation si la promotion a changé. **Historique** conserve les 30 derniers achats effectués depuis la mise à jour dans la boutique générale et les achats de parcours et packs du Pass. Depuis la 0.10.0 les paiements des familiers et des crates sont également consignés dans cet historique.

### Recherche et aperçu 3D

Dans **/pass → Pass**, utiliser les flèches de la rangée supérieure pour parcourir les 18 Pass. **Recherche 3D** retrouve un objet, une récompense ou un parcours même sans accents. Cliquer sur **Tous les Pass** limite les résultats au parcours courant. La molette fait défiler les résultats. Cliquer sur une ligne pour voir l’objet en rotation et glisser sur le modèle pour le tourner. **Voir le palier** ouvre son emplacement sans le réclamer. Les récompenses virtuelles sans modèle sont représentées sur un cube illustré.

### Anniversaire

Dans **/crates**, sélectionner **Anniversaire** ou faire défiler les coffres. La clé virtuelle coûte 2 100 pièces dans **/boutique → Crates & Clés** ou 180 cristaux hors promotion dans la boutique générale. Chacun des cinq nouveaux parcours distribue une clé virtuelle aux niveaux 10, 30, 50, 70 et 90 et une clé physique aux niveaux 20, 40, 60, 80 et 100. Le coffre contient notamment des gâteaux, des cookies, des fusées, des œufs et des clés. Les commandes acceptent par exemple `/crates give @s anniversaire 1 physical` et `/crates simulate anniversaire 1000`.

## Menus défilants de la version 0.7.4

Survoler la colonne de gauche de `/familier`, `/pass` ou `/crates` et tourner la molette. Les flèches déplacent la liste d’un cran. On peut aussi cliquer dans la barre ou faire glisser le curseur violet. Cliquer sur un onglet pour l’ouvrir.

Le menu affiche neuf onglets à la fois pour les familiers, quatre pour le Pass et six pour les crates. L’ordre et les droits d’accès restent identiques. La liste **Mes œufs** dans **Ouverture** et les catégories de **Starling Market** disposent de leur propre barre. Faire défiler une colonne laisse la sélection et la progression intactes.

## Œufs virtuels de la version 0.7.3

Dans **/familier → Ouverture**, clique sur un type dans **Mes œufs** ou utilise la molette au centre de l’écran. La liste de droite montre les familiers possibles. Choisis **Ouvrir 1 œuf** ou **Ouvrir 10 œufs**. Par exemple, avec trois œufs de Noël et sept d’Halloween, tu peux ouvrir un œuf de chaque fête séparément. Pour en ouvrir dix ensemble, il en faut dix du même type.

Le Pass, les crates et la boutique créditent directement le stock du joueur. L’incubateur utilise ce même stock et prélève un seul œuf au lancement. L’éclosion reste gratuite. Les ouvertures immédiates comptent pour les missions d’ouverture et d’éclosion, y compris celles de la fête correspondante.

Installer la même version sur le client et le serveur. Lors du premier accès aux familiers, chaque ancienne clé de familier devient un œuf classique. Les œufs sont distribués à tour de rôle entre Feu, Glace, Nature, Ombre, Lumière et Astral. Les œufs déjà possédés et les incubations en cours sont conservés. Les crates qui donnaient une clé de familier donnent désormais un œuf Astral.

## Infobulles de la version 0.7.2

Dans `/pass`, `/crates` et `/familier`, les informations de survol apparaissent près du curseur. L’infobulle change de côté près des bords. Déplacer la souris hors de la zone la masque.

Dans le Pass, survoler une icône donne le nom de l’objet et son niveau. Une pile affiche aussi la quantité. Survoler le numéro du palier permet de voir le lot complet. Un clic sur une icône garde la même action qu’un clic sur le palier. Pour consulter la progression du défi communautaire, ouvrir **Événements** puis survoler sa carte.

## Correctif du Battle Pass 0.7.1

Toutes les pages de `/pass` utilisent les décors de la version 0.7 et le même menu latéral à cinq entrées. Depuis **Missions**, les onglets donnent accès aux défis d’élite, aux événements et à la saison. Depuis **Classement**, on retrouve les archives, les notifications, les améliorations et la collection. La roue dentée près de la cloche ouvre l’administration en Créatif. Les permissions restent contrôlées par le serveur.

Remplacer le précédent JAR de Starling dans `mods` avant de redémarrer. Ce correctif conserve les sauvegardes, les prix, les missions et les récompenses.

## Guide du Pass et des crates

### Les dix-huit Pass

Dans `/pass`, cliquer sur **Pass** pour afficher les récompenses, puis sur la bannière du parcours pour rejoindre la boutique. La molette et le curseur vertical permettent de parcourir les paliers, catégories de missions et offres. Survoler un palier affiche le détail du lot. **Tout** récupère les lots disponibles de tous les parcours actifs. Confirmer les achats par un second clic.

| Parcours | Niveaux | Cristaux par saison |
|---|---:|---:|
| Gratuit | 100 | 0 |
| Premium | 100 | 790 |
| Élite | 150 | 1 490 |
| Halloween | 100 | 890 |
| Noël | 100 | 890 |
| Pâques | 300 | 1 990 |
| Saint-Valentin | 250 | 1 690 |
| Été | 150 | 1 090 |
| Pirate | 100 | 890 |
| Médiéval | 100 | 890 |
| Spatial | 100 | 890 |
| Japonais | 100 | 890 |
| Préhistorique | 100 | 890 |
| Viking | 100 | 890 |
| Égyptien | 100 | 890 |
| Cyberpunk | 100 | 890 |
| Atlantide | 100 | 890 |
| Dragon | 100 | 890 |

Le premier monde commence en saison 1. Chaque joueur commence au niveau 0. Seul le parcours gratuit est actif. Les parcours partagent leur progression et chacun s’arrête à son propre plafond. Un achat donne accès aux niveaux déjà atteints. Les joueurs des versions précédentes gardent leur niveau, les paliers récupérés et les achats Premium et Élite. Noël et Halloween nécessitent désormais un déblocage pour retirer les lots restants.

Les boutons **+** des deux soldes ouvrent des échanges entre cristaux et pièces, sans argent réel. Les soldes sont communs au Pass, aux familiers et aux crates. La boutique générale contient également des packs, des clés, des œufs et des accessoires. La validation, la distribution et le débit ont lieu côté serveur.

Les **500 missions supplémentaires** déclinent 25 objectifs en 20 paliers de quantité. Pâques en reçoit 180, la Saint-Valentin 160 et l’été 160. Elles rejoignent les quatre rotations existantes. Pour garder trois objectifs par série, un objectif quotidien revient aussi dans la dernière série secrète. Les missions actives et leurs compteurs sont conservés à la migration.

### Crates et clés

Tenir une clé physique en main et faire un clic droit dans le vide pour créditer une clé virtuelle du même type. L’ouverture consomme les clés virtuelles. Le Pass et les crates fournissent les deux formes de clés. Ces clés servent uniquement aux crates.

| Commande | Fonction |
|---|---|
| `/crates` | Choisir le coffre puis ouvrir 1, 5, 10 ou 50 fois |
| `/crates keys` | Voir les clés, en fusionner trois, échanger des fragments |
| `/crates preview` | Parcourir le butin et les raretés |
| `/crates history` | Consulter les 50 derniers tirages |
| `/crates stats` | Voir les compteurs de rareté et de collection |
| `/crates simulate [type nombre]` | Simuler de 1 à 10 000 tirages sans toucher au compte |
| `/crates admin` | Gérer les coffres et l’événement de fragments doublés |
| `/crates give <joueur> <type> <quantité> [physical\|virtual]` | Donner de 1 à 1 024 clés, virtuelles par défaut |
| `/crates remove <joueur> <type> <quantité> [physical\|virtual]` | Retirer les clés si le solde suffit |
| `/crates reload` | Relire la configuration du serveur |

Les quatre dernières commandes exigent les droits opérateur de niveau 2. Exemple pour tester une conversion en solo avec les commandes activées, `/crates give @s legendaire 1 physical`.

Types disponibles dans les commandes — `commune`, `inhabituelle`, `rare`, `epique`, `legendaire`, `mythique`, `divine`, `cosmique`, `familiers`, `pass`, `event`, `mystere`, `anniversaire`.

Les crates généralistes couvrent les objets du mod, les monnaies, les familiers et leur équipement. Les trois collections Familiers, Pass et Événement ont des tables ciblées. Les 150 reliques se composent de 15 variantes par famille. Les épées, les lames, les pioches et les plastrons utilisent les mécaniques d’équipement Minecraft. Les autres reliques se consomment pour obtenir un effet temporaire.

Au premier démarrage, Forge crée `config/starling-crates.properties`. Le seuil `pity=10` garantit au moins une récompense rare au dixième tirage consécutif sans rareté supérieure ou égale à Rare. Chaque succès remet à zéro le compteur concerné. Le compteur est individuel et distinct pour chaque type de crate. Les huit poids `weights=400,250,150,100,60,30,9,1` vont de Commune à Cosmique. Les coffres ordinaires modulent les poids Commune et Rare suivant leur rang. Un tirage choisit d’abord le rang, puis un lot uniforme dans ce rang. Une configuration invalide conserve les réglages précédents.

### Familiers

Les 100 nouvelles espèces portent les numéros 250 à 349. Les œufs Brillant et Stellaire donnent accès à deux groupes de 50 espèces. La boutique permet aussi de les acheter directement. Les projets Blockbench sont fournis avec les exports GeckoLib.

- **Caractéristiques et talents** — Affecter les points disponibles aux trois branches. Chaque point apporte 2 % dans la branche choisie.
- **Fusion et ascension** — Dépenser un doublon et 10 poudres pour une fusion. L’ascension demande le stade IV et 40 poudres.
- **Reproduction** — Choisir deux parents différents et libres. Une naissance coûte 5 poudres et prend 12 heures.
- **Expéditions** — Composer une équipe de un à trois familiers, choisir une destination puis revenir réclamer les gains. Les trajets classiques restent accessibles.
- **Personnalisation** — Choisir une apparence, un effet de particules et une animation du compagnon.
- **Échanges** — Publier une offre pour une espèce manquante. Les deux joueurs doivent être en ligne, avec des familiers disponibles. Les accessoires équipés restent à leurs propriétaires. Une modification de la collection peut annuler une offre.
- **Administration** — Le panneau est réservé aux opérateurs de niveau 2 en Créatif.

## Compilation et contrôle en jeu

1. Depuis la racine, lancer `./gradlew build`. Le JAR attendu est `build/libs/starling-1.20.1-0.12.0.jar`.
2. Lancer `./gradlew runClient`. Sous Windows, remplacer `./gradlew` par `.\gradlew.bat`.
3. Créer un monde en mode Créatif, ouvrir l’inventaire avec E et parcourir les pages avec les flèches.
4. Survoler l’étoile pour vérifier le nom Starling, puis cliquer dessus. Vérifier la présence des objets, des clés et des blocs. La barre d’accès rapide conserve les objets du joueur.
5. Prendre une capture avec F2 au survol puis une autre après sélection. Les fichiers se trouvent dans `run/screenshots/`.
6. Tester `/familier`, invoquer un compagnon et vérifier sa présence en vue à la troisième personne. Essayer une ouverture, un changement d’équipement et une incubation. Relancer le monde pour contrôler la persistance.

## Captures historiques des anciennes versions

![Onglet Starling vide](docs/starling.png)

![Infobulle Starling](docs/infobulle.png)

## Familiers

Ouvrir **`/familier`** ou **`/familiers`** dans le chat. Installer la même version sur le serveur et les clients. Fermer avec Échap. Les menus s’adaptent à l’écran sur une base de 1 280 × 852. La collection et le Pass partagent les pièces et les cristaux. Les échanges de cristaux se font uniquement en monnaie du jeu.

### Halloween et Noël en 0.6.0

Les œufs et les accessoires de fête sont regroupés sous **/boutique → Événements**. Rechercher un accessoire par son nom. Ces collections restent disponibles toute l’année. Les achats utilisent les pièces Starling. Valider dans **Panier → Acheter → Confirmer**.

| Par fête | Prix unitaire | Où les retrouver |
|---|---:|---|
| Œuf spécial, 50 espèces possibles | 500 pièces | Ouverture ou Incubateur → Mes œufs |
| 60 accessoires | 400 pièces | Équipement → Halloween ou Noël |

Chaque œuf spécial donne uniquement une espèce de sa fête. Le bouton **Bestiaire** ouvre les 50 fiches correspondantes. Un œuf prêt attend dans son emplacement si la collection est pleine.

Les accessoires se portent dès le niveau 1, y compris sur les 150 espèces classiques. Les écharpes et colliers utilisent la case collier, les harnais la case plastron, les capes la case bottes et les coiffes la case médaillon. Les ailes ont leur propre case. Deux pièces Halloween ajoutent 10 % d’attaque, deux pièces Noël ajoutent 10 % de défense. Quatre pièces de la même fête ajoutent 20 % de vitesse. Les accessoires sont visibles sur le compagnon invoqué. Les portraits du menu représentent le modèle de base.

Dans les trois parcours classiques de **/pass**, chaque tranche de dix niveaux en Gratuit et Premium ou de quinze niveaux en Élite ajoute un lot de chaque œuf et deux accessoires de chaque fête. Les lots contiennent respectivement un, deux ou trois œufs du même thème. Les trois parcours classiques distribuent à eux trois les 120 accessoires, chacun une fois. Ils sont également tous disponibles en boutique. Un accessoire du Pass déjà possédé rapporte 10 poudres et conserve son niveau. Ces ajouts utilisent les places libres dans les paliers, sans dépasser trois récompenses par case. Les paliers déjà validés restent validés après la mise à jour.

[Consulter les paliers exacts des œufs et des accessoires](docs/paliers-fetes.md)

### Halloween et Noël dans le Starling Pass

Les parcours Halloween et Noël utilisent le niveau et l’XP du Pass. Chaque fête donne 20 œufs, ses 60 accessoires, 4 000 pièces et les 50 objets Starling. Le premier œuf et la première pierre astrale sont disponibles dès le niveau 1. **Tout récupérer** traite tous les parcours achetés et le Pass gratuit, y compris les paliers déverrouillés hors écran.

Les 300 missions de la version 0.6.0 restent dans la liste avec les 1 500 missions originales et les 500 nouveaux objectifs. Les mêmes règles de validation, d’XP, de bonus, de renouvellement et de confidentialité des missions secrètes s’appliquent.

| Thème | Ajouts | Exemples |
|---|---:|---|
| Halloween | 50 | Récolter des citrouilles, vaincre des sorcières ou faire éclore un œuf Halloween |
| Noël | 50 | Pelleter de la neige, préparer des biscuits ou faire éclore un œuf de Noël |
| Familiers | 100 | Combattre avec un familier invoqué, terminer une expédition ou améliorer une compétence |
| Objets Starling | 100 | Posséder un objet de la collection, poser un bloc astral ou pêcher avec la canne astrale |

Seuls les objectifs actifs progressent. Pour une mission de possession, garder l’objet dans l’inventaire au moins une seconde. Pour les missions de transport, tenir le matériau en main et parcourir la distance à pied. Au combat, tenir l’arme en main principale ou porter l’armure au moment de vaincre le monstre. Ouvrir un coffre astral compte aussi pour la clé.

Une partie commencée en 0.5.0 conserve le trio actif, ses compteurs et les récompenses déjà reçues. La rotation reprend avec les missions restantes et les ajouts. Au renouvellement suivant, chaque catégorie utilise directement la nouvelle liste.

### Première visite

Chaque joueur commence avec un renard de braise, un loup de givre, un dragon d’améthyste et un cerf des bois, 20 œufs classiques et 14 équipements. La clé astrale du coffre Starling conserve son usage.

- **Accueil** — Choisir un portrait ou utiliser les flèches et la molette. Invoquer un compagnon pour qu’il suive le joueur dans le monde, le rappeler ou changer de comportement. Libérer demande un second clic et supprime la progression du familier en échange de 10 poudres. Le dernier compagnon reste protégé et les équipements sont conservés.
- **Collection et bestiaire** — Parcourir 350 fiches avec les filtres de rareté, d’élément et la recherche sans accents. Cliquer sur la prime de 50 cristaux une fois par espèce acquise. Les silhouettes verrouillées donnent accès aux informations de découverte. La boutique permet d’étendre la capacité de 120 à 350 par groupes de 10 places.
- **Ouverture** — Chaque type propose un groupe différent d’espèces. Dépenser 1 ou 10 œufs du même type pour recevoir immédiatement le résultat côté serveur. Les portraits défilent puis le premier tirage s’arrête au centre. « Passer » ou Espace montre tous les résultats. Un doublon donne 100 XP au familier et 5 poudres. Le niveau maximal est 100. Tant que la capacité est inférieure à 350, il faut assez de place pour toutes les découvertes possibles avant l’ouverture.
- **Incubateur** — Sélectionner l’œuf puis cliquer sur « Incuber ». L’incubation dure 3 heures réelles, même hors connexion. Deux emplacements supplémentaires coûtent 500 et 1 000 cristaux. Terminer l’attente coûte 100 cristaux. « Faire éclore » révèle un familier de l’élément choisi.
- **Pass** — Chaque groupe de cinq niveaux contient une récompense d’œufs classiques au cinquième niveau ou au quatrième si le cinquième a déjà trois récompenses. Cela représente 20 lots gratuits d’un œuf, 20 lots Premium de deux et 30 lots Élite de trois. Les œufs sont crédités dans « Mes œufs », y compris avec « Tout récupérer ». Les paliers déjà récupérés restent validés.
- **Expéditions** — Envoyer un familier pour 5, 30 ou 120 minutes. Il devient indisponible jusqu’à récupération des pièces, des œufs et de l’XP. Une seule expédition à la fois.
- **/boutique → Familiers** — Dépenser des pièces pour obtenir des œufs, de la poudre ou des places supplémentaires. Confirmer les achats dans le panier.

| Rareté | Commun | Peu commun | Rare | Épique | Légendaire | Mythique |
|---|---:|---:|---:|---:|---:|---:|
| Probabilité par tirage | 41 % | 25 % | 17 % | 10 % | 5 % | 2 % |

Ces taux s’appliquent aux dix types d’œufs. Le serveur choisit uniformément parmi les espèces de la rareté tirée dans le groupe sélectionné.

### Combat, évolution et équipement

Le compagnon invoqué apparaît en 3D. Il se tourne dans la direction de son déplacement et vers sa cible en combat. GeckoLib anime son repos, son déplacement et son attaque. Les portraits des menus sont calculés à partir des mêmes cubes et textures. En mode défensif, il protège le joueur et réagit aux monstres qui le ciblent. En mode offensif, il attaque aussi les monstres à proximité. Le mode passif désactive son attaque et sa protection. Tuer un monstre avec le familier invoqué lui accorde 25 XP. Le familier est une projection invulnérable, sa vie et sa fidélité sont affichées à titre indicatif.

Les quatre stades débloquent successivement Impact, Instinct, Égide et Étoile filante. Évoluer aux niveaux 5, 10 et 15 coûte respectivement 10, 20 et 30 poudres. Chaque compétence est améliorable cinq fois.

Les 60 pièces classiques forment six ensembles de cinq emplacements, avec une version de base et une version étoilée par pièce. L’inventaire affiche aussi les pièces à acheter. Chaque pièce ne peut avoir qu’un porteur. Les bonus de deux pièces dépendent de l’ensemble. Quatre pièces augmentent la vitesse de 20 %. Une pièce peut atteindre la qualité 5. Les filtres du haut sélectionnent l’emplacement, les huit boutons du bas filtrent les ensembles. Les flèches et la molette parcourent les pages.

La sauvegarde est attachée à l’identifiant du joueur dans `data/starling_pass.dat`. Les saisons ne réinitialisent ni les compagnons ni les délais. Sauvegarder le monde avant une mise à jour.

## Starling Pass

Installer le même JAR sur le serveur et les clients. Utiliser `/pass` dans le chat et Échap pour fermer. Les zones de clic suivent le cadre 16:9 quelle que soit l’échelle de l’interface.

- **Récompenses** — Gratuit, Premium, Halloween et Noël comptent 100 niveaux chacun. Élite et Été en comptent 150, Saint-Valentin 250 et Pâques 300. Compter 1 000 XP par niveau, départ au niveau 0. Chaque case comprend un lot de 1 à 3 récompenses. Les flèches et la molette parcourent les niveaux. Une carte donne sa récompense. « Tout récupérer » traite tous les paliers accessibles, y compris les pages hors écran. Les objets en surplus tombent aux pieds du joueur.
- **Missions** — 2 300 missions. Chaque catégorie suit trois objectifs en parallèle. Valider chaque mission terminée puis cliquer sur le coffre bonus pour passer à la série suivante. Les missions quotidiennes se renouvellent à minuit UTC et les hebdomadaires tous les sept jours depuis le début de la saison.
- **/boutique → Battle Pass** — Ajouter le parcours au panier puis valider. Élite ajoute 50 % d’XP sur les objectifs. Chaque parcours se débloque séparément.
- **Packs** — Démarrage (Premium et 10 niveaux) à 1 390, Prestige (Élite, 25 niveaux et couronne) à 2 490, Progression (10 niveaux) à 900 cristaux. Un niveau coûte 100 cristaux et 25 niveaux en coûtent 1 990. Le serveur refuse les achats au-delà du plafond.
- Collection : dans les paramètres, ouvrir « Collection ». Cliquer sur un objet pour aller à son premier palier Élite. Les 50 objets se répètent sur les 150 niveaux. Le bâton lance une boule de feu et la potion de mana réinitialise son délai. La clé ouvre le coffre astral de la collection. La cloche affiche les 30 derniers changements de niveau.
- Défis d’Élite : cinq rangs de 100 défis accessibles à tous. Trois objectifs avancent en parallèle par rang. Après validation, un nouvel objectif prend la place du précédent. Cliquer sur les coffres de palier tous les 20 défis. Pour les donjons, détruire un générateur. Les boss sont le Wither et le dragon, le boss d’ombre est le Warden.
- Administration : en Créatif, cliquer sur la roue dentée. Sur serveur, seuls les opérateurs de niveau 2 ou supérieur peuvent modifier les saisons, la maintenance du pass, les délégations et les événements. En solo, le propriétaire du monde a aussi ces droits. Un joueur délégué en Créatif peut attribuer des coffres, des cristaux ou de l’XP aux joueurs connectés. Les commandes et le journal concernent uniquement le pass. Une action administrative demande un second clic. La nouvelle saison réinitialise la progression saisonnière pour tous les joueurs et conserve les soldes.
- Améliorations : bonus de 20 % sur les missions et de 10 % sur celles de marche, cumulables pour la saison.
- Défis d’Élite, Événements et Saison : cliquer sur la ligne de l’objectif atteint pour le valider. Le défi des 5 000 monstres est commun au monde. Le classement affiche les 30 premiers participants.
- Chaque saison dure 38 jours calendaires UTC. Les pièces et cristaux sont conservés. Les Archives gardent les 12 dernières saisons jouées. Les paliers, achats saisonniers et missions sont réinitialisés au changement de saison. Les données sont stockées dans `data/starling_pass.dat` dans le monde.

Les réglages par défaut sont définis dans `Catalog.java` et `PassData.java`. Les contrôles automatisés de progression, de catalogue et de retrait s’exécutent avec `./gradlew passChecks` et lors du build.

## Starling Pass en jeu avec la version 0.6.0

Captures du client Forge en solo. Pour cet essai, le personnage commence au niveau 4 avec les cinq lignes accessibles et trois missions terminées.

![Les cinq lignes dans la grille des récompenses](docs/pass-commun-recompenses.png)

Après le retrait d’une récompense Halloween puis un clic sur **Tout récupérer**, [le compteur passe de 20 à 0](docs/pass-commun-retrait.png).

![Missions quotidiennes de récolte de citrouilles, de combat avec un familier et de possession de pierre astrale](docs/pass-commun-missions.png)

Une fois les trois missions validées, [le coffre bonus devient disponible](docs/pass-commun-bonus.png). Son ouverture lance [la série suivante](docs/pass-commun-suite.png). Les [missions hebdomadaires](docs/pass-commun-hebdo.png) montrent aussi un exemple avec la neige de Noël, un familier et un bloc Starling.

## Collections de fête dans Minecraft 1.20.1 avec Starling 0.6.0

Captures du client Forge dans un monde de test avec soldes préparés. Les quatre compagnons ont été placés côte à côte pour montrer les accessoires. Un joueur peut invoquer un seul familier en partie normale.

![Chat sorcier, citrouille, renne et renard équipés](docs/fetes-monde.png)

[Boutique Halloween](docs/fetes-halloween.png) · [Boutique Noël](docs/fetes-noel.png) · [Équipement](docs/fetes-equipement.png) · [Incubation](docs/fetes-incubateur.png) · [Éclosion](docs/fetes-hibou.png)

## Familiers en 3D dans Minecraft 1.20.1 avec Starling 0.5.0

Captures du client Forge dans une copie du monde de test. Pour comparer leur taille, les quatre familiers de départ ont été placés côte à côte dans cette scène. En partie normale, un joueur invoque un seul familier à la fois.

![Renard de braise, loup de givre, dragon d’améthyste et cerf des bois](docs/compagnons-3d.png)

[Gros plan du renard](docs/renard-3d.png) · [Gros plan du dragon](docs/dragon-3d.png) · [Loup invoqué à la troisième personne](docs/loup-invoque-3d.png)

![Nouveau portrait du loup de givre dans le menu des familiers](docs/portrait-loup-3d.png)

## Captures F2 des familiers en 0.4.0

Ces captures viennent de deux copies d’un monde solo de test avec un Pass au niveau 12 et des cristaux préparés pour les essais. Les soldes ne sont pas ceux d’un nouveau joueur.

![Accueil des familiers](docs/familier-accueil.png)

[Renard invoqué dans le monde](docs/familier-monde.png) · [Statistiques après équipement](docs/familier-invocation.png) · [Œufs sur les parcours du Pass](docs/familier-pass.png)

![Équipement du renard et bonus du set Feu](docs/familier-equipement.png)

![Incubation d’un œuf de feu](docs/familier-incubateur.png)

![Ouverture des œufs de Noël](docs/0.7.3/stock.png)

![Animation de tirage](docs/familier-roulette.png)

[Résultat de dix ouvertures](docs/0.7.3/lot.png) · [Collection](docs/familier-collection.png) · [Bestiaire](docs/familier-bestiaire.png) · [Évolution](docs/familier-evolution.png) · [Compétences](docs/familier-competences.png) · [Expéditions](docs/familier-expeditions.png) · [Boutique](docs/familier-boutique.png)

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
