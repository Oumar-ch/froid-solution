# Le Code du Ranch

Application Android de suivi d'habitudes, construite autour d'un caractere
precis : celui du vieux proprietaire de ranch — lever avant le soleil, parole
tenue, famille protegee, territoire defendu, colere maitrisee.

Ce n'est pas une application de motivation. Elle ne felicite pas. Elle affiche
ce qui a ete tenu et ce qui a ete lache.

> Application personnelle, sans lien avec une serie televisee ou ses ayants
> droit. Les textes sont des ecrits originaux.

## Ce qu'elle fait

**Six piliers.** Chaque habitude appartient a un pilier : Discipline, Le Corps,
La Parole, La Famille, Le Territoire, Le Sang-froid. Le bilan montre lequel tu
nourris et lequel tu laisses crever.

**Un programme de depart de 24 habitudes** (modifiable et extensible) : debout
a 5h, lit fait, entrainement de force, douche froide, promesses tenues, un non
par jour, un vrai moment avec les siens, une heure sur le projet, comptes
verifies, aucune plainte a voix haute, bilan du soir ecrit...

**Ecran "Aujourd'hui".** La phrase du jour, l'anneau de progression, le verdict
du soir, ton rang, et les habitudes du jour groupees par pilier. Les fleches
permettent de revenir sur les jours passes pour corriger un oubli.

**Series et poids.** Chaque habitude porte une importance (ordinaire,
importante, non negociable) qui pese dans le score. Une journee compte comme
"tenue" a partir de 80 % du poids du jour — 100 % en mode dur.

**Rangs.** Ouvrier saisonnier, Homme de main, Cow-boy, Chef d'equipe,
Contremaitre, Bras droit, Maitre du ranch — a la journee tenue, pas a
l'intention.

**Le Code.** Dix regles, consultables a tout moment.

**Bilan du soir.** Trois questions chaque soir : ce que j'ai tenu, ou j'ai
plie, la seule chose qui compte demain. Plus une note de durete de la journee.

**Suivi.** Serie en cours, jours tenus, taux a 7 et 30 jours, grille des 30
derniers jours, taux par pilier, record par habitude.

**Rappels.** Un le matin (la regle du jour), un le soir (ce qui reste ouvert),
a l'heure de ton choix.

Toutes les donnees restent sur le telephone (Room + DataStore). Aucun reseau,
aucun compte, aucune permission en dehors des notifications.

## Technique

- Kotlin, Jetpack Compose, Material 3 (theme sombre unique : cuir, laiton, os)
- Room (habitudes, coches, journal) + DataStore Preferences (reglages)
- WorkManager pour les deux rappels quotidiens
- Architecture MVVM, injection manuelle (`AppContainer`), aucune dependance
  de DI externe
- `minSdk 26`, `targetSdk 35`, AGP 8.7.3 / Gradle 8.11.1

## Construire

```bash
cd dutton-ranch-android
./gradlew assembleDebug        # APK dans app/build/outputs/apk/debug/
./gradlew installDebug         # sur un appareil branche
./gradlew test                 # tests unitaires du calcul des series
```

Ou : ouvrir le dossier `dutton-ranch-android` dans Android Studio, laisser la
synchronisation Gradle telecharger les dependances, puis Run.

## Organisation du code

```
data/local     entites Room, DAO, base, programme de depart
data/prefs     reglages (DataStore)
data/repo      depots habitudes et journal
domain         calcul des series, scores, rangs ; textes et regles (Voice)
ui/today       ecran du jour
ui/habits      gestion des habitudes + Le Code
ui/journal     bilan du soir et historique
ui/stats       suivi et statistiques
ui/settings    nom, rappels, mode dur
work           notifications et planification WorkManager
```

Le calcul des series et des journees tenues est couvert par
`app/src/test/java/com/ranchcode/app/domain/DisciplineTest.kt`.
