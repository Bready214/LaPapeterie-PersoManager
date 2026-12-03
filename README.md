<div align="center">

# 🧍 La Papeterie — PersoManager

**Créez votre identité de jeu et personnalisez l’apparence de votre personnage : nom RP, taille, carrure, tête et couleur de peau.**

![Minecraft](https://img.shields.io/badge/Minecraft-1.20.1-62B47A)
![Forge](https://img.shields.io/badge/Forge-47.x-E04E14)
![Java](https://img.shields.io/badge/Java-17-007396)
![Version](https://img.shields.io/badge/version-1.2.0-6C5CE7)
![Licence](https://img.shields.io/badge/licence-All%20Rights%20Reserved-lightgrey)

</div>

---

## Sommaire

- [Fonctionnalités](#-fonctionnalités)
- [Installation](#-installation)
- [Créer son personnage](#-créer-son-personnage)
- [Commandes](#-commandes)
- [Données et compatibilité](#-données-et-compatibilité)
- [Compiler depuis les sources](#-compiler-depuis-les-sources)
- [La suite La Papeterie](#-la-suite-la-papeterie)

## ✨ Fonctionnalités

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
2. Téléchargez [`lapapeterie_persomanager-1.2.0.jar`](../../releases/latest) depuis les [Releases](../../releases).
3. Placez le JAR dans `mods/` sur le serveur et les clients.
4. (Facultatif) Installez [MinePhone](https://github.com/Bready214/LaPapeterie-MinePhone) pour ses fonctions d’identité et de boîte mail.

Aucun autre mod n’est requis pour la personnalisation de base.

## 🎮 Créer son personnage

1. Lors de votre première connexion, l’éditeur de personnage s’ouvre si aucune identité n’a encore été créée.
2. Choisissez votre apparence et votre nom RP; renseignez les autres champs affichés à la création.
3. Validez pour enregistrer le personnage. Les données sont conservées dans le monde et synchronisées par le serveur.
4. Après la création, demandez à un administrateur l’autorisation de modifier votre personnage.

Les champs d’état civil sont définis à la création; ils ne font pas partie de l’édition ordinaire du personnage.

## 💬 Commandes

| Commande | Permission | Effet |
|---|---:|---|
| `/perso` | Joueur autorisé | Ouvre l’éditeur du personnage. |
| `/perso autoriser <joueur>` | 2 | Autorise un joueur à modifier son personnage. |
| `/perso retirer <joueur>` | 2 | Retire cette autorisation. |
| `/perso ouvrir <joueur>` | 2 | Autorise le joueur et lui ouvre directement l’éditeur. |
| `/perso reset <joueur>` | 2 | Réinitialise le personnage et démarre le processus de création. |
| `/perso voir <joueur>` | 2 | Affiche un résumé des données et de l’état du personnage. |

L’autorisation de modification est consommée à l’enregistrement. L’administrateur doit la réaccorder pour une modification ultérieure.

## 💾 Données et compatibilité

- Les données sont enregistrées dans les données persistantes du joueur, sous la clé `persomanager`.
- Le serveur valide et synchronise les changements; les dimensions affectent notamment la taille de la hitbox et la hauteur des yeux.
- Les valeurs sont limitées par le mod : taille 70–130 %, carrure 80–125 %, tête 80–130 %.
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

## 🧩 Mods de la suite « La Papeterie »

La Papeterie est une suite de mods développée par **Bready**, en collaboration avec **Yahiito**. Les projets restent indépendants : leurs dépendances sont indiquées dans chaque dépôt.

| Mod | Auteur | Description |
|---|---|---|
| [Économie](https://github.com/Yahiito/LaPapeterie-Economie) | Yahiito | Euros, comptes bancaires, cartes bancaires et distributeurs. |
| [Véhicules](https://github.com/Yahiito/LaPapeterie-Vehicules) | Yahiito | Addon Immersive Vehicles : stations-service, radars, amendes et cartes grises. |
| [NoCraft](https://github.com/Yahiito/LaPapeterie-NoCraft) | Yahiito | Désactivation des recettes de craft en jeu, par recette ou par mod. |
| [EssentialsX](https://github.com/Yahiito/LaPapeterie-EssentialsX) | Yahiito | Commandes essentielles (téléportation, admin, chat, modération) avec rôles et permissions. |
| [WorldGuard](https://github.com/Yahiito/LaPapeterie-WorldGuard) | Yahiito | Régions protégées avec flags, membres et règles pour chaque mod installé. |
| [ArchitectureCraft](https://github.com/Bready214/LaPapeterie-ArchitectureCraft) | Bready | Formes et éléments de construction architecturale. |
| [Casino](https://github.com/Bready214/LaPapeterie-Casino) | Bready | Jetons de casino et caisse de change pour MineVegas Casino. |
| [CinemaTV](https://github.com/Bready214/LaPapeterie-CinemaTV) | Bready | Écrans, médias et équipements de cinéma. |
| [ColonyLife](https://github.com/Bready214/LaPapeterie-ColonyLife) | Bready | Des citoyens MineColonies avec mémoire et interactions. |
| [Electricity Age](https://github.com/Bready214/LaPapeterie-Electricity) | Bready | Réseaux et machines électriques pour Create. |
| [FlenixRoads](https://github.com/Bready214/LaPapeterie-FlenixRoads) | Bready | Routes et marquages routiers. |
| [Malisis’ Doors](https://github.com/Bready214/LaPapeterie-MalisisDoors) | Bready | Portage 1.20.1 de portes et mécanismes animés. |
| [MinePhone](https://github.com/Bready214/LaPapeterie-MinePhone) | Bready | Téléphone, applications et services en jeu. |
| [PersoManager](https://github.com/Bready214/LaPapeterie-PersoManager) | Bready | Création et personnalisation du personnage. |
| [EarthHudFix](https://github.com/Bready214/LaPapeterie-EarthHudFix) | Bready | Correctif client des lignes de debug d’Earth Platform. |

## 📄 Licence

Tous droits réservés.
