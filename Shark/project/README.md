# Wa-Tor

Simulation Java d'un ocean toroidal peuple de thons et de requins. L'interface
reprend les captures de reference : mer quadrillee a gauche, statistiques et
courbes turquoise/rouge sur fond bleu nuit a droite.

## Lancement

Prerequis : JDK 17 ou plus recent, Maven 3. Les dependances JavaFX sont telechargees
par Maven ; aucune installation separee de JavaFX n'est necessaire.

```sh
mvn test
mvn javafx:run
```

Executer ces commandes depuis le dossier `project` contenant `pom.xml`.
Verifier avec `mvn -version` que Maven utilise bien un JDK compatible. Sur la
machine de developpement, Maven utilise le JDK 25 alors que `java -version`
peut encore designer Java 8 : configurer `JAVA_HOME` et le `PATH` si necessaire.

L'application demarre en plein ecran, avec des cases de 10 pixels et 10 tours
par seconde. **Espace** suspend/reprend la simulation ; **Echap** la ferme.
Le graphique conserve les 300 derniers releves, avec une echelle verticale
automatique. Les proportions initiales sont arrondies a l'entier inferieur.

## Classes

### model

- `Rules` centralise les constantes de reproduction, famine, proportions et historique.
- `Position` est une valeur immuable representant les coordonnees d'une case.
- `CellState` decrit le contenu visible d'une case sans couleur ni dependance graphique.
- `Population` est un releve immuable des effectifs et du numero de tour.
- `Animal` encapsule la position et l'age reproductif et partage le mecanisme de reproduction.
- `Tuna` definit le deplacement aleatoire, la reproduction et le caractere comestible d'un thon.
- `Shark` definit la chasse prioritaire, la faim et la reproduction d'un requin.
- `Sea` gere la grille toroidale, l'ordre des actions, les operations spatiales et l'historique.

### view

- `WatorApplication` lance JavaFX, affiche la grille et les compteurs et gere le rythme et le clavier.
- `PopulationChart` dessine les deux courbes et leurs axes a partir des releves du modele.

### Tests

- `SeaTest` verifie les regles du modele sans ouvrir de fenetre, avec des graines aleatoires fixes.

## Choix de conception

Deux paquetages seulement : le modele ne connait ni JavaFX ni la vue. La vue
traduit `CellState` en couleurs via une table ; elle ne decide jamais d'une
action ou d'un comptage. Les collections exposees sont des copies immuables.
Les attributs sont prives et les constantes statiques sont non modifiables.

L'heritage mutualise la reproduction et le polymorphisme definit les actions,
les contributions aux comptages et la comestibilite : aucun `instanceof`,
`switch` ou test du type concret d'un animal. La selection comestible est une
capacite de l'animal, pas une identification de son espece.

Un tour utilise un instantane melange des animaux presents au debut du tour.
Chaque reference est traitee au plus une fois et seulement si elle occupe
encore sa case : une proie mangee ne joue pas, un nouveau-ne attend le prochain
tour. Les deplacements sont sequentiels, sans ecrasement d'une case occupee.
Les quatre voisins sont calcules modulo les dimensions ; sur une tres petite
grille, les doublons et la case d'origine sont exclus.

L'age reproductif augmente meme si l'animal est bloque, mais n'est remis a zero
qu'apres une naissance. Un requin mange avant de verifier la famine ; trois
tours consecutifs sans repas entrainent sa mort, prioritaire sur une naissance.
L'initialisation melange les emplacements pour garantir les proportions sans
superposition. Les effectifs sont agreges avec des streams dans le modele.

Pour une experience sans requins ou sans thons, utiliser
`Sea.populated(largeur, hauteur, new Random(graine), proportionThons, proportionRequins)`.
`Sea.advance()` fait progresser le modele sans fenetre. Les tests couvrent ces
experiences et la conservation du nombre de cases.

La simulation est aleatoire : les oscillations ne sont pas imposees et une
extinction reste possible, surtout sur une petite grille. Aucun animal n'est
reintroduit artificiellement apres extinction.

## Verification

`mvn clean verify` compile le projet et execute 26 tests sans fenetre.
Un controle graphique sur Windows a egalement verifie le plein ecran
1920 x 1080, la pause/reprise et la fermeture. Trois experiences de 1 000 tours
sur une grille de 90 x 72 (graines 0, 17, 2026) ont confirme les fluctuations
des deux populations et leur coexistence jusqu'a la fin de ces essais.

Avec le JDK 25, JavaFX 21 peut afficher des avertissements d'acces natif et
d'API depreciee : ils proviennent des bibliotheques JavaFX et n'empechent pas
le lancement. La version cible du projet reste Java 17.
