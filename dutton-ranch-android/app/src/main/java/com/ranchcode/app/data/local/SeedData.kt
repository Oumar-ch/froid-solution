package com.ranchcode.app.data.local

private const val MON = 1 shl 0
private const val TUE = 1 shl 1
private const val WED = 1 shl 2
private const val THU = 1 shl 3
private const val FRI = 1 shl 4
private const val SAT = 1 shl 5
private const val SUN = 1 shl 6

private const val WEEKDAYS = MON or TUE or WED or THU or FRI

/**
 * Le programme de depart. Rien d'exotique : ce sont les gestes qu'un homme
 * qui tient son ranch fait sans y penser. Tout est modifiable ensuite.
 */
object SeedData {

    val habits: List<HabitEntity> = listOf(
        // --- Discipline -----------------------------------------------------
        seed("Debout a 5h00, sans negocier", "Pas de snooze. Les pieds au sol avant que le jour se leve.", Pillar.DISCIPLINE, weight = 3),
        seed("Lit fait, chambre en ordre", "La premiere chose que tu domines aujourd'hui, c'est ton propre bordel.", Pillar.DISCIPLINE),
        seed("Trois taches decidees la veille", "Tu ne demandes pas a la journee ce qu'elle veut. Tu lui dis.", Pillar.DISCIPLINE, weight = 2),
        seed("Zero ecran la premiere heure", "Personne ne dicte tes pensees avant toi.", Pillar.DISCIPLINE),

        // --- Le Corps -------------------------------------------------------
        seed("Entrainement de force", "Fonte, corde, sac. Le corps doit pouvoir encaisser.", Pillar.CORPS, daysMask = MON or TUE or THU or FRI or SAT, weight = 2),
        seed("Marche longue en exterieur", "Une heure dehors, par tous les temps. Le mauvais temps fait partie du contrat.", Pillar.CORPS),
        seed("Douche froide", "Deux minutes d'inconfort choisi, pour se rappeler qui commande.", Pillar.CORPS),
        seed("Coucher avant 22h30", "Un homme fatigue prend des decisions de lache.", Pillar.CORPS, weight = 2),
        seed("Aucun alcool aujourd'hui", "Coche si la journee est restee nette. Sinon laisse vide, et regarde le vide.", Pillar.CORPS),

        // --- La Parole ------------------------------------------------------
        seed("Tenu toutes mes promesses du jour", "Une parole non tenue est une dette. On ne s'endette pas.", Pillar.PAROLE, weight = 3),
        seed("Dit non a une chose que je ne voulais pas", "Chaque oui de complaisance vole du temps a ce qui compte.", Pillar.PAROLE),
        seed("Parle moins que les autres dans la piece", "Ecoute deux fois plus que tu ne parles. Tu apprendras deux fois plus.", Pillar.PAROLE),
        seed("Une conversation difficile en face", "Pas de message. En face, calmement, jusqu'au bout.", Pillar.PAROLE, daysMask = WEEKDAYS, weight = 2),

        // --- La Famille -----------------------------------------------------
        seed("Un vrai moment avec les miens", "Telephone range. Present pour de vrai, pas a cote.", Pillar.FAMILLE, weight = 2),
        seed("Un appel a un proche", "Le lien s'entretient comme une cloture : avant qu'il tombe.", Pillar.FAMILLE, daysMask = MON or WED or FRI or SUN),
        seed("Aide quelqu'un sans rien demander", "La loyaute se prouve, elle ne se raconte pas.", Pillar.FAMILLE),

        // --- Le Territoire --------------------------------------------------
        seed("Une heure sur mon vrai projet", "Le patrimoine ne se construit pas les jours ou tu es motive.", Pillar.TERRITOIRE, weight = 3),
        seed("Comptes verifies, depenses notees", "Tu ne peux pas defendre un territoire dont tu ignores les frontieres.", Pillar.TERRITOIRE, daysMask = WEEKDAYS),
        seed("Une chose reparee ou entretenue", "Maison, outil, vehicule, corps. Rien ne se degrade sous ta garde.", Pillar.TERRITOIRE),
        seed("Bilan de la semaine", "Dimanche soir : ce que j'ai gagne, ce que j'ai perdu, ce que je change.", Pillar.TERRITOIRE, daysMask = SUN, weight = 3),

        // --- Le Sang-froid --------------------------------------------------
        seed("Aucune plainte a voix haute", "On regle, ou on se tait. On ne geint pas.", Pillar.SANG_FROID, weight = 2),
        seed("Dix minutes de silence, seul", "Assis, sans rien. Le calme se travaille comme un muscle.", Pillar.SANG_FROID),
        seed("Encaisse sans repondre a chaud", "Entre la provocation et ta reponse, mets une nuit s'il le faut.", Pillar.SANG_FROID, weight = 2),
        seed("Bilan du soir ecrit", "Ce que j'ai tenu, ou j'ai plie, et la seule chose qui compte demain.", Pillar.SANG_FROID, weight = 2)
    ).mapIndexed { index, habit -> habit.copy(position = index) }

    private fun seed(
        title: String,
        detail: String,
        pillar: Pillar,
        daysMask: Int = ALL_DAYS_MASK,
        weight: Int = 1
    ) = HabitEntity(
        title = title,
        detail = detail,
        pillar = pillar,
        daysMask = daysMask,
        weight = weight
    )
}
