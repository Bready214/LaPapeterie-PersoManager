<div align="center">

# 🧍 La Papeterie — PersoManager

**Créez votre identité de jeu et un vrai skin sur mesure : visage, coiffure 3D, silhouette homme/femme, vêtements de marque portables par les joueurs comme par les PNJ.**

![Minecraft](https://img.shields.io/badge/Minecraft-1.20.1-62B47A)
![Forge](https://img.shields.io/badge/Forge-47.x-E04E14)
![Java](https://img.shields.io/badge/Java-17-007396)
![Version](https://img.shields.io/badge/version-1.7.0-6C5CE7)
![Licence](https://img.shields.io/badge/licence-All%20Rights%20Reserved-lightgrey)

</div>

---

## Sommaire

- [Fonctionnalités](#-fonctionnalités)
- [Installation](#-installation)
- [Prise en main](#-prise-en-main)
- [Commandes et configuration](#-commandes-et-configuration)
- [Données et compatibilité](#-données-et-compatibilité)
- [Compiler depuis les sources](#-compiler-depuis-les-sources)
- [La suite La Papeterie](#-la-suite-la-papeterie)
- [Crédits et licence](#-crédits-et-licence)

## ✨ Fonctionnalités

### 🆕 Nouveautés 1.7.0

- **Tous les vêtements redessinés en 512x512** d'après leur coupe (col, manches, boutons, fermeture, poches, coutures, lacets, semelles), puis réduits en 256, 128, 64 et 32 (plus de 16x16).
- Robe et bonnet tournesol, 5 crop tops, nouvelles pièces de marque fictives ; baskets Volta noires corrigées.
- Nez (forme et hauteur), nouveaux yeux et bouches, taille de la bouche, 4 nouvelles coiffures.
- ⚠️ **Non compatible avec Smooth Player Animations** : Forge refuse de lancer le jeu si les deux mods sont installés.
- Visage toujours personnalisé, toujours en sous-vêtements : options « Tête de mon skin » et « Nu » retirées.

### Nouveautés 1.6.0

- **Tenues Réaliste refaites de zéro** (512x512) : vraie matière (jean, maille, polaire, cuir, doudoune matelassée), plis, coutures, boutons cousus. Les niveaux inférieurs sont réduits depuis cette version ; le 64x64 reste celui d'origine.
- **15 tenues de marque** et 16 nouveaux coloris. Les marques sont fictives (Le Lézard, Volta, Félin, Comète, Nordik, Rivage, Urbain) ; plus la qualité monte, plus le logo est détaillé.
- **Visage en haute définition** (256x256) : peau lissée, yeux avec iris, sourcils en trait, nez, lèvres, barbe et cheveux en mèches.
- **Bouche réglable en hauteur**, indépendamment des yeux.
- **La bouche bouge quand on parle** dans Simple Voice Chat (seulement si ce mod est installé).
- **11 nouvelles coupes** : queue de cheval, dégradé, tresses, plaqué, frange sur le côté (cheveux longs), carré, afro, ondulé, couettes, undercut, mulet. Bouclé refait ; les mèches longues ne traversent plus les épaules.
- **Menu à vignettes** (comme un créateur d'avatar) pour la coiffure, les yeux, les sourcils, la bouche et la barbe : on voit le résultat avant de choisir.
- **Yeux** : 6 formes, hauteur sur 9 crans et écart sur 7 crans. **Bouche** : 8 formes.
- Les hauts suivent la poitrine de près ; rien n'est ajouté sous 10 % de poitrine.
- **Main à la première personne** : la main et la manche de la tenue portée.
- Niveau « Ultra » retiré : le 512x512 n'existe plus qu'en Réaliste.

### Nouveautés 1.5.0
- **16 nouvelles tenues** : sweats vert sapin et bleu ciel, t-shirts rouge et moutarde, polo bordeaux, doudoune bleue, manteau gris anthracite, robes bleu nuit et émeraude, chinos marine et olive, jogging bleu, jupe noire, bonnet jaune, casquettes verte et beige (106 vêtements).
- **Vêtements à chaque niveau de qualité** (avec La Papeterie - Qualité) : de 32x32 en Très basse (jamais moins) à 512x512 en Ultra et Réaliste, avec la matière du tissu (jean sergé, maille côtelée, cuir, doudoune matelassée, coton) et des coutures nettes.
- **Cheveux redessinés** : mèches fines et régulières qui ondulent, sans cassure entre les mèches, de 32x32 à 512x512.

### Nouveautés 1.4.0
- **Éditeur repensé et adaptatif** : onglets Infos, Morphologie, Visage, Peau et Tenue ; barre latérale ou onglets en haut selon la taille de la fenêtre, contenu qui défile à la molette, textes raccourcis proprement.
- **Skin entièrement personnalisé** : garder la tête de son skin (cheveux recolorables) ou tout créer — coupe, couleur des cheveux et des yeux, hauteur et écart des yeux, sourcils, bouche, barbe, taches de rousseur ou grain de beauté.
- **Coiffures en relief 3D**, mèche par mèche avec des pointes irrégulières : court, frange, mi-long, long jusqu'au milieu du dos, bouclé, chignon, crête. Sous un chapeau, seule la partie couverte disparaît, les mèches ressortent dessous.
- **Deux silhouettes** : homme (bras larges) et femme (bras fins, poitrine en relief façon MCA dont la taille se règle dans Morphologie, sous-vêtements féminins). Les hauts épousent la poitrine.
- **90 vêtements** dont des marques fictives (Volta, Le Lézard, Nordik, Rivage, Urbain), avec volumes en relief (visières, bords de chapeau, capuches, semelles…), grille de choix par catégorie et bouton Aléatoire.
- **Vêtements Curios** (4 emplacements : tête, haut, bas, pieds), aussi sur les zombies, villageois zombies et les **citoyens MineColonies** : clic droit avec un vêtement pour habiller un PNJ, accroupi main vide pour lui en retirer un.
- **API pour les autres mods** : un PNJ peut recevoir une apparence PersoManager et s'éditer avec le même éditeur (utilisé par les PNJ de CinemaTV).
- Date de naissance : les « / » se placent tout seuls ; préréglage « Petit gabarit ».

- Création du personnage avec aperçu visuel pendant la personnalisation.
- Choix du prénom et du nom RP.
- Personnalisation des proportions : taille, carrure et taille de la tête.
- Hitbox à la taille du personnage : un personnage de moins de 1,5 bloc passe debout sous un plafond de 1,5 bloc ; les personnages de 85 % ou moins passent accroupis sous un bloc.
- Plus de passage automatique en position « crawl » sous un plafond bas, quelle que soit la taille.
- Réglage de la couleur de peau.
- Informations de création supplémentaires : date et lieu de naissance, sexe (M, F ou X).
- Nom RP affiché en jeu et dans la liste des joueurs, accompagné du pseudo Minecraft.
- Modifications après la création contrôlées par les administrateurs.
- Avec MinePhone installé, intégration facultative de la carte d’identité et de la boîte mail.
- Avec MinePhone, un changement de prénom ou de nom change aussi l’adresse mail personnelle (prenom.nom@minemail.fr) partout : comptes MineChats et MineGram, messages, carte d’identité refaite au nouveau nom. Les mots de passe ne changent pas.
- Avec MinePhone, une identité révoquée efface le personnage : le joueur en crée un nouveau (tout de suite s’il est connecté, sinon à sa prochaine connexion).

## 📦 Installation

1. Préparez **Minecraft 1.20.1 avec Forge 47.x**.
2. Téléchargez [`lapapeterie_persomanager-1.6.0.jar`](../../releases/latest) depuis les [Releases](../../releases).
3. Placez le JAR dans `mods/` sur le serveur et les clients.
4. (Facultatif) Installez [MinePhone](https://github.com/Bready214/LaPapeterie-MinePhone) pour ses fonctions d’identité et de boîte mail.

**[Curios API](https://www.curseforge.com/minecraft/mc-mods/curios) 5.x est requis** (emplacements de vêtements).

## 🎮 Prise en main

1. Lors de votre première connexion, l’éditeur de personnage s’ouvre si aucune identité n’a encore été créée.
2. Choisissez votre apparence et votre nom RP; renseignez les autres champs affichés à la création.
3. Validez pour enregistrer le personnage. Les données sont conservées dans le monde et synchronisées par le serveur.
4. Après la création, demandez à un administrateur l’autorisation de modifier votre personnage.

Les champs d’état civil sont définis à la création; ils ne font pas partie de l’édition ordinaire du personnage.

## 💬 Commandes et configuration

| Commande | Permission | Effet |
|---|---:|---|
| `/perso` | Joueur autorisé | Ouvre l’éditeur du personnage. |
| `/perso autoriser <joueur>` | 2 | Autorise un joueur à modifier son personnage. |
| `/perso retirer <joueur>` | 2 | Retire cette autorisation. |
| `/perso ouvrir <joueur>` | 2 | Autorise le joueur et lui ouvre directement l’éditeur. |
| `/perso reset <joueur>` | 2 | Réinitialise le personnage et démarre le processus de création. |
| `/perso voir <joueur>` | 2 | Affiche un résumé des données et de l’état du personnage. |

L’autorisation de modification est consommée à l’enregistrement. L’administrateur doit la réaccorder pour une modification ultérieure.

Aucun fichier de configuration : les droits de modification se gèrent avec les commandes ci-dessus.

## 💾 Données et compatibilité

- Les données sont enregistrées dans les données persistantes du joueur, sous la clé `persomanager`.
- Le serveur valide et synchronise les changements; les dimensions affectent notamment la taille de la hitbox et la hauteur des yeux.
- Les valeurs sont limitées par le mod : taille 70–130 %, carrure 80–125 %, tête 80–130 %.
- ⚠️ **Incompatible avec Smooth Player Animations** (`spa_packs`) : déclaré dans `mods.toml`, Forge bloque le lancement si les deux sont présents.
- MinePhone est optionnel; sans lui, la création et la personnalisation du personnage restent disponibles.
- Aucune configuration Forge séparée ni commande de configuration n’est nécessaire.

## 🛠️ Compiler depuis les sources

Prérequis : **JDK 17**.

```bash
# Windows
./gradlew.bat build

# Linux / macOS
./gradlew build
```

Le JAR est généré dans `build/libs/`.

## 🧩 La suite La Papeterie

La Papeterie est une suite de mods développée par **Bready**, en collaboration avec **Yahiito**. Les projets restent indépendants : leurs dépendances sont indiquées dans chaque dépôt.

| Mod | Auteur | Description |
|---|---|---|
| [La Papeterie - ArchitectureCraft](https://github.com/Bready214/LaPapeterie-ArchitectureCraft) | Bready | Portage 1.20.1 d'ArchitectureCraft : toits, colonnes, arches, fenêtres, escaliers… |
| [La Papeterie - Casino](https://github.com/Bready214/LaPapeterie-Casino) | Bready | Jetons de casino et caisse de change pour MineVegas Casino. |
| [La Papeterie - CinemaTV](https://github.com/Bready214/LaPapeterie-CinemaTV) | Bready | Écrans de cinéma et télévisions avec un OS intégré et un navigateur web. |
| [La Papeterie - ColonyLife](https://github.com/Bready214/LaPapeterie-ColonyLife) | Bready | Citoyens MineColonies vivants : discussions par IA, mémoire, affinité. |
| [La Papeterie - EarthHudFix](https://github.com/Bready214/LaPapeterie-EarthHudFix) | Bready | Masque les lignes de debug d'Earth Platform quand l'écran F3 est fermé. |
| [La Papeterie - Économie](https://github.com/Yahiito/LaPapeterie-Economie) | Yahiito | Euros, comptes bancaires, cartes bancaires avec code, distributeurs. |
| [La Papeterie - Electricity](https://github.com/Bready214/LaPapeterie-Electricity) | Bready | Électricité réaliste : volts, ampères, câbles, générateurs, batteries et machines. |
| [La Papeterie - EssentialsX](https://github.com/Yahiito/LaPapeterie-EssentialsX) | Yahiito | Commandes essentielles (téléportation, admin, chat, modération) avec rôles et permissions. |
| [La Papeterie - FlenixRoads](https://github.com/Bready214/LaPapeterie-FlenixRoads) | Bready | Portage 1.20.1 de FlenixRoads : routes à hauteur variable, peintures au sol, trottoirs. |
| [La Papeterie - MalisisDoors](https://github.com/Bready214/LaPapeterie-MalisisDoors) | Bready | Portage 1.20.1 de MalisisDoors : portes animées et coulissantes, rideaux, digicode… |
| [La Papeterie - MinePhone](https://github.com/Bready214/LaPapeterie-MinePhone) | Bready | Téléphones fonctionnels : carte SIM, appels, messages, photos, store d'applications, MineChats. |
| [La Papeterie - MTR](https://github.com/Yahiito/LaPapeterie-MTR) | Yahiito | Addon Minecraft Transit Railway : rails tout droit et rapides, styles de voie, rames, écrans et annonces de gare. |
| [La Papeterie - NoCraft](https://github.com/Yahiito/LaPapeterie-NoCraft) | Yahiito | Désactivation des recettes de craft en jeu, par recette ou par mod. |
| [La Papeterie - PersoManager](https://github.com/Bready214/LaPapeterie-PersoManager) | Bready | Création et personnalisation du personnage (taille, carrure, tête, couleur, nom RP). |
| [La Papeterie - Qualité](https://github.com/Yahiito/LaPapeterie-Qualite) | Yahiito | Un seul écran pour choisir la qualité des textures de chaque mod, de 16x16 à 512x512. |
| [La Papeterie - Véhicules](https://github.com/Yahiito/LaPapeterie-Vehicules) | Yahiito | Addon Immersive Vehicles : stations-service, radars, avis de contravention, cartes grises. |
| [La Papeterie - WorldGuard](https://github.com/Yahiito/LaPapeterie-WorldGuard) | Yahiito | Régions protégées avec flags, membres et règles pour chaque mod installé. |

## 📄 Crédits et licence

Mod développé par **Bready** pour la suite La Papeterie.

Tous droits réservés.
