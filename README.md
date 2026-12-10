# Patate par jour

Mod pour **Minecraft Java** de **26.1** à **26.4**, avec **NeoForge** ou **Fabric** et **Java 25**.

## Installation

1. Installe [NeoForge](https://projects.neoforged.net/neoforged/neoforge) ou [Fabric Loader](https://fabricmc.net/use/installer/) pour ta version de Minecraft. Sur Fabric, ajoute aussi [Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api).
2. Mets le JAR de la bonne version **et** du bon chargeur dans le dossier `mods` du profil.
3. Lance ce profil. Pour un serveur dédié, installe le même JAR et ses dépendances sur le serveur et chaque client.

| Minecraft | NeoForge minimum | JAR |
|---|---|---|
| 26.4 | 26.4.0.3-beta | `patateparjour-1.2.0.jar` |
| 26.3 | 26.3.0.119 | `patateparjour-1.2.0-mc26.3.jar` |
| 26.2 | 26.2.0.95 | `patateparjour-1.2.0-mc26.2.jar` |
| 26.1.2 | 26.1.2.130 | `patateparjour-1.2.0-mc26.1.2.jar` |
| 26.1.1 | 26.1.1.15-beta | `patateparjour-1.2.0-mc26.1.1.jar` |
| 26.1 | 26.1.0.19-beta | `patateparjour-1.2.0-mc26.1.jar` |

Pour **Fabric Loader 0.20.1** ou plus récent, prends le fichier `patateparjour-fabric-1.2.0-mc<version>.jar` correspondant.

| Minecraft | Fabric API minimum |
|---|---|
| 26.4 | 0.169.3+26.4 |
| 26.3 | 0.169.0+26.3 |
| 26.2 | 0.161.1+26.2 |
| 26.1.2 | 0.155.4+26.1.2 |
| 26.1.1 | 0.145.4+26.1.1 |
| 26.1 | 0.145.1+26.1 |

## Le défi

1. Récupère le **dépôt à patates** offert à ta première connexion avec cette version du mod dans le monde. Si tu en veux un autre, assemble un tonneau et une plaque de pression en bois.
2. Pose le dépôt, fais un clic droit et clique sur **Commencer**.
3. Ramasse des pommes de terre crues. Au dépôt, clique sur **Déposer les patates**. Tu peux déposer dès le début du jour et en plusieurs fois. Seules les patates nécessaires au quota du jour sont prélevées dans ton inventaire.
4. Le quota double à chaque jour du défi : **1, 2, 4, 8, 16…** La validation se fait à l’aube de l’Overworld. Dormir jusqu’au matin déclenche donc la validation.

En cas d’échec, la ligne du jour passe en rouge et le défi se met en pause. **Continuer** ouvre le jour suivant avec le quota doublé et une nouvelle échéance à l’aube. **Arrêter** conserve l’historique, avec la possibilité de recommencer au jour 1.

À ta première arrivée, le chat explique comment poser le dépôt et donne un lien vers le journal. Pendant le défi, le jour, le nombre de patates déposées et le temps avant l’aube s’affichent au-dessus de la barre d’inventaire. Si le quota manque encore, le compte à rebours devient orange à 30 secondes et pulse en rouge à 10 secondes. `/patates` et `/potatoes` ouvrent le journal à tout moment. Le texte suit la langue du jeu, avec des traductions françaises et anglaises. La progression est sauvegardée pour chaque joueur dans le monde, et tous les dépôts sont utilisables.

## Compilation

Avec un JDK 25, lance `.\gradlew.bat build` sur Windows ou `./gradlew build` sur Linux ou macOS. La compilation par défaut cible Minecraft 26.4 et écrit le JAR dans `build/libs/`.

Pour une version antérieure, ajoute `-Pminecraft_version` avec la version souhaitée. Par exemple, `.\gradlew.bat "-Pminecraft_version=26.2" build` écrit le JAR dans `build/ports/26.2/libs/`.

Pour Fabric, lance `.\gradlew.bat -p fabric "-Pminecraft_version=26.2" build` sur Windows ou `./gradlew -p fabric -Pminecraft_version=26.2 build` sur Linux ou macOS. Le JAR se trouve dans `fabric/build/26.2/libs/`. Omettre `-Pminecraft_version` cible Minecraft 26.4.
