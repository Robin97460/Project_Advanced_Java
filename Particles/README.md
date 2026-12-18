# Particules

Simulation de 250 disques colores sur fond blanc, en plein ecran, sans panneau.
Les particules ont un rayon de 8 pixels et une vitesse initiale de 150 pixels/s.
Elles apparaissent sans contact initial, puis subissent des collisions elastiques.

## Lancement

Prerequis : un JDK 21 ou plus recent et Maven 3.9 ou plus recent.
JavaFX 21 est telecharge automatiquement par Maven ; aucun SDK JavaFX separe
n'est necessaire. Une session graphique est requise pour lancer l'application.

```shell
mvn javafx:run
```

- Espace : mettre en pause ou reprendre.
- Echap : quitter l'application.

Verifier le JDK utilise avec `mvn -version`. Si `java -version` affiche Java 8,
configurer `JAVA_HOME` et le `PATH` vers le JDK recent ; Maven et l'application
doivent utiliser un JDK compatible avec Java 21.

## Classes

| Classe | Role |
| --- | --- |
| `model.Particle` | Conserve la position, la vitesse et la couleur d'un disque et realise ses deplacements et ses rebonds. |
| `model.ParticleColor` | Represente une couleur RGB immuable, sans dependance graphique. |
| `model.Simulation` | Cree les 250 particules, expose une liste non modifiable et orchestre les pas de simulation et les collisions. |
| `view.ParticleApplication` | Ouvre la fenetre JavaFX, dessine le modele sur un Canvas et transmet les commandes clavier. |
| `model.SimulationTest` | Verifie sans fenetre les conditions initiales, les collisions, les bords et la conservation de l'energie. |
| `view.ParticleApplicationTest` | Verifie sur demande le plein ecran, la pause, la reprise et la fermeture dans une session graphique. |

## Choix de conception

**Bords : rebond sur les quatre bords**, et non reapparition du cote oppose.
Seule la composante de vitesse perpendiculaire au bord change de signe.

Le modele ne connait ni JavaFX ni la vue. Une particule n'est pas un cercle
graphique. Tous les attributs sont prives et les seuls champs statiques sont des
constantes immuables. Aucun `instanceof` n'est utilise. La liste est de taille fixe
apres construction, et ses elements ne sont modifiables que dans le paquetage modele.

La conception reste volontairement courte : pas de hierarchie de particules ni
d'interface de rebond pour un comportement unique. Les interfaces standard
`List` et `RandomGenerator` permettent de separer les contrats des implementations ;
les lambdas et les streams servent notamment au placement, aux parcours et au
calcul des vitesses maximales. Un generateur aleatoire injecte rend les tests reproductibles.

Pour un choc entre masses egales, les composantes normales des vitesses sont
echangees et les composantes tangentielles sont conservees. Les particules deja
en train de s'eloigner ne recoivent pas de nouvelle impulsion. Les chevauchements
numeriques sont corriges par un deplacement symetrique, sans modifier l'energie.

La vue avance a pas fixe de 1/120 seconde, independamment du rafraichissement.
Le modele subdivise encore ce pas, au maximum a 1/240 seconde, et limite le
deplacement a un quart de rayon par sous-pas selon la vitesse maximale courante.
Cela limite les traversees et les chevauchements dus a la discretisation. Il ne
s'agit pas d'un solveur analytique des collisions simultanees : l'ordre des paires
peut influencer un contact multiple. Les comparaisons sont en O(n^2), un choix
simple et suffisant pour 250 particules. Une longue interruption de l'affichage
ne provoque pas un rattrapage illimite au retour a la fenetre.

La taille physique est celle de l'ecran principal au demarrage ; la vue adapte son
echelle si la surface graphique change. L'image fournie guide les couleurs et le
fond d'origine ; le fond a ensuite ete passe en blanc et le nombre de particules
a 250 a la demande de l'utilisateur. Les medias de demonstration cites dans le
sujet n'etaient pas disponibles.

## Tests

```shell
mvn clean test
```

Les tests couvrent notamment le placement et la vitesse initiale, les quatre
bords, le choc frontal `(100, 0)` / `(-40, 0)`, un choc oblique, les particules
qui s'eloignent, les grandes vitesses et les donnees invalides. Sur trois graines
aleatoires, ils controlent a chaque pas, pendant 1 000 pas, le nombre de particules,
leur maintien dans l'ecran et la conservation de la somme des carres des vitesses
(tolerance relative de `1e-10`). Aucun affichage n'est necessaire pour ces tests.

Un test graphique optionnel ouvre brievement une vraie fenetre, compare les images
pendant la pause et apres la reprise, puis quitte avec le gestionnaire Echap :

```shell
mvn "-Djavafx.smoke=true" test
```
