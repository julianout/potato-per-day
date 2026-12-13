# Patate par jour

Version **1.2.5** pour **Minecraft Java** de **26.1** à **26.4**, avec **NeoForge** ou **Fabric** et **Java 25**.

## Installation

1. Installe [NeoForge](https://projects.neoforged.net/neoforged/neoforge) ou [Fabric Loader](https://fabricmc.net/use/installer/) pour ta version de Minecraft. Sur Fabric, ajoute aussi [Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api).
2. Mets le JAR de la bonne version **et** du bon chargeur dans le dossier `mods` du profil.
3. Lance ce profil. Pour un serveur dédié, installe le même JAR et ses dépendances sur le serveur et chaque client.

| Minecraft | NeoForge minimum | JAR |
|---|---|---|
| 26.4 | 26.4.0.25-beta | `patateparjour-1.2.5.jar` |
| 26.3 | 26.3.0.119 | `patateparjour-1.2.5-mc26.3.jar` |
| 26.2 | 26.2.0.95 | `patateparjour-1.2.5-mc26.2.jar` |
| 26.1.2 | 26.1.2.130 | `patateparjour-1.2.5-mc26.1.2.jar` |
| 26.1.1 | 26.1.1.15-beta | `patateparjour-1.2.5-mc26.1.1.jar` |
| 26.1 | 26.1.0.19-beta | `patateparjour-1.2.5-mc26.1.jar` |

Pour **Fabric Loader 0.20.1** ou plus récent, prends le fichier `patateparjour-fabric-1.2.5-mc<version>.jar` correspondant.

| Minecraft | Fabric API minimum |
|---|---|
| 26.4 | 0.169.3+26.4 |
| 26.3 | 0.169.0+26.3 |
| 26.2 | 0.161.1+26.2 |
| 26.1.2 | 0.155.4+26.1.2 |
| 26.1.1 | 0.145.4+26.1.1 |
| 26.1 | 0.145.1+26.1 |

## Le défi

1. Récupère le **dépôt à patates** offert à ta première connexion dans le monde. Si tu en veux un autre, assemble un tonneau et une plaque de pression en bois.
2. Pose le dépôt, une caisse en bois remplie de pommes de terre. Fais un clic droit dessus et clique sur **Commencer**.
3. Ramasse des pommes de terre crues. Au dépôt, clique sur **Déposer les patates**. Tu peux déposer dès le début du jour et en plusieurs fois. Seules les patates nécessaires au quota du jour sont prélevées dans ton inventaire.
4. Le quota **double chaque jour**. Dépose 1 patate le premier jour, puis 2, 4, 8, 16… La validation se fait à l’aube de l’Overworld. Dormir jusqu’au matin déclenche donc la validation.

## Journal et compte à rebours

Le message d’accueil explique comment poser le dépôt et contient un lien vers le journal. Ouvre-le à tout moment avec `/patates` ou `/potatoes`. Le jeu affiche les textes en français ou en anglais selon la langue choisie.

Le journal et la barre fixe en haut à gauche indiquent le jour, les patates livrées et le temps avant l’aube. Si le quota reste incomplet, le compte à rebours passe à l’orange à 30 secondes et clignote en rouge à 10 secondes. Quand le temps est suspendu, le compteur affiche **Temps en pause**. Le journal affiche aussi les patates restantes et leur équivalent en stacks de 64, avec les patates en vrac.

Un jour manqué reste visible en rouge avec une croix. Le défi se met en pause et le journal propose un choix. Si l’inventaire est ouvert à ce moment-là, le journal attend sa fermeture.

- Depuis la version 1.2.3, **Réessayer** rejoue le jour raté avec le même quota, un compteur remis à zéro et une nouvelle échéance à l’aube. Les jours déjà réussis restent dans le journal.
- **Arrêter** conserve l’historique. Pour repartir de zéro, choisis **Recommencer au jour 1** puis confirme avec **Effacer**. **Annuler** préserve l’historique.

## Sauvegardes

Chaque joueur possède sa propre progression dans le monde. Tous les dépôts sont utilisables. Quand la fiche d’un joueur est illisible, les autres joueurs gardent leur historique. À la prochaine connexion du joueur concerné, le mod conserve sa fiche d’origine dans la section `recovery` de `data/patateparjour/challenges.dat` et lui permet de repartir du début.

## Compilation

Avec un JDK 25, lance `.\gradlew.bat build` sur Windows ou `./gradlew build` sur Linux ou macOS. La compilation par défaut cible Minecraft 26.4 et écrit le JAR dans `build/libs/`.

Pour une version antérieure, ajoute `-Pminecraft_version` avec la version souhaitée. Par exemple, `.\gradlew.bat "-Pminecraft_version=26.2" build` écrit le JAR dans `build/ports/26.2/libs/`.

Pour Fabric, lance `.\gradlew.bat -p fabric "-Pminecraft_version=26.2" build` sur Windows ou `./gradlew -p fabric -Pminecraft_version=26.2 build` sur Linux ou macOS. Le JAR se trouve dans `fabric/build/26.2/libs/`. Omettre `-Pminecraft_version` cible Minecraft 26.4.
