# Donjon

Jeu de donjon au tour par tour en Java 17+ et JavaFX 21. Le niveau fixe
comporte 25 colonnes et 15 lignes. L'application démarre en plein écran,
avec la grille à gauche et les statistiques à droite.

## Prérequis et lancement

- Installer un **JDK 17 ou supérieur**, ainsi que Maven.
- Configurer `JAVA_HOME` vers le dossier du JDK et ajouter Maven au `PATH`.
- Exécuter les commandes depuis ce dossier, qui contient `pom.xml`.
- JavaFX 21 est fourni par les dépendances Maven, sans installation séparée du SDK.

```shell
java -version
mvn -version
mvn test
mvn javafx:run
```

Le plugin JavaFX lance `view.DungeonApplication`. `mvn test` exécute
les tests du modèle, sans ouvrir de fenêtre JavaFX.

Sur cette machine, `java -version` pointe initialement vers Java 8, mais
`mvn -version` utilise le JDK 25 installé avec Scoop. C'est le JDK indiqué
par Maven qui compte pour les commandes ci-dessus.

Un test graphique facultatif, nécessitant un bureau actif, est disponible :

```shell
mvn -Dtest=DungeonApplicationIT test
```

Il vérifie le plein écran, le rendu et les commandes de déplacement, d'attente,
de redémarrage et de fermeture. Il produit `target/javafx-smoke.png`.

## Commandes

| Touche | Action |
|---|---|
| Flèches | Se déplacer ou attaquer dans la direction indiquée |
| Espace | Attendre un tour |
| R | Recommencer la partie |
| Échap | Fermer l'application, même en plein écran |

Le panneau indique les vies et leur maximum, les clés, l'or, le tour,
les monstres vaincus et restants, le message du modèle et les touches.
La grille conserve des cases carrées et reste entièrement visible lors
du redimensionnement. Le panneau se réduit proportionnellement dans une
petite fenêtre ; à une taille extrême, sa lisibilité est nécessairement réduite.

## Structure et classes

Le paquetage `model` contient toutes les règles et ne dépend pas de JavaFX.
Le paquetage `view` lit le modèle et dessine son état, sans autoriser ni
interdire lui-même les actions. Les sources sont dans `src/main/java` et
les tests dans `src/test/java`.

| Classe | Rôle |
|---|---|
| `model.Rules` | Centralise les constantes des règles et les dimensions du niveau. |
| `model.Position` | Représente une position immuable par colonne et ligne. |
| `model.Direction` | Représente les quatre directions de déplacement. |
| `model.GameStatus` | Représente les états en cours, gagné et perdu avec leur message. |
| `model.Hero` | Porte la position, les vies, les clés et l'or du héros. |
| `model.Tile` | Définit le contrat commun des cases du donjon. |
| `model.Floor` | Représente une case de sol. |
| `model.Wall` | Représente un mur infranchissable. |
| `model.Door` | Gère la porte et son ouverture avec une clé. |
| `model.Exit` | Représente la sortie permettant de gagner. |
| `model.Item` | Définit le contrat commun des objets ramassables. |
| `model.Key` | Représente une clé à ramasser. |
| `model.Gold` | Représente un gain d'or à ramasser. |
| `model.Potion` | Représente une potion restaurant une vie dans la limite autorisée. |
| `model.Monster` | Définit l'état et le comportement communs aux monstres. |
| `model.Goblin` | Représente le gobelin et son choix de déplacement aléatoire. |
| `model.Ghost` | Représente le fantôme et sa poursuite du héros. |
| `model.Level` | Construit et contient le niveau fixe, ses cases et ses occupants. |
| `model.Game` | Orchestre les actions, les tours, les combats, la fin et le redémarrage. |
| `view.DungeonApplication` | Traduit le clavier en appels au modèle puis dessine la grille et le panneau. |
| `GameTest` | Vérifie les règles et les transitions du modèle sans interface graphique. |
| `DungeonApplicationIT` | Vérifie le démarrage et le clavier dans une vraie fenêtre JavaFX. |

## Choix de conception

- Le comportement des cases, objets et monstres appartient au modèle et à ses abstractions.
- `Tile`, `Item` et `Monster` sont des classes abstraites : chaque sous-classe définit son comportement, sans test de type dans les règles.
- Les positions sont immuables, les collections exposées sont non modifiables et tous les attributs sont privés ; les constantes statiques sont finales.
- Le générateur aléatoire est injectable pour rendre les tests reproductibles ; les gobelins restent aléatoires en partie normale.
- L'arrivée sur la sortie ou la mort termine immédiatement la partie, sans faire agir les monstres suivants.
- La vue appelle directement `move`, `waitTurn` ou `restart`, même après une fin de partie : le modèle décide de leur effet.
- Le `switch` sur les symboles dans la vue sélectionne uniquement un dessin ; il ne prend aucune décision de jeu et ne teste aucun type à l'exécution.
- Les attributs de la vue sont privés ; le maximum de vies affiché provient de `Rules.maxHealth()`.
- Un seul Canvas dessine les cases, puis les objets, les monstres, le héros et le panneau ; le rendu est recalculé après une action ou un redimensionnement.
- Il n'y a ni animation ni minuterie, et aucun chargement d'image, de police ou d'autre ressource externe.

## Références visuelles

`dungeon.md` décrit les règles et `Capture d'écran 2026-12-18 011620.png`
sert de référence visuelle : fond noir violet très sombre, murs taupe en
briques, sol violet sombre, héros rose, gobelin vert, fantôme lavande,
or et clé jaunes, potion rose et sortie verte.

