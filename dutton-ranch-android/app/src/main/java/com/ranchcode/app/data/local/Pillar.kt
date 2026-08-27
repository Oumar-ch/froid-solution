package com.ranchcode.app.data.local

/**
 * Les six piliers du caractere que l'application entraine.
 * Chaque habitude appartient a un pilier : c'est ce qui permet de voir
 * quelle partie de soi on nourrit et laquelle on laisse crever.
 */
enum class Pillar(
    val label: String,
    val motto: String,
    val colorHex: Long
) {
    DISCIPLINE(
        label = "Discipline",
        motto = "Le soleil ne t'attend pas.",
        colorHex = 0xFFC8892F
    ),
    CORPS(
        label = "Le Corps",
        motto = "Un homme use vaut mieux qu'un homme rouille.",
        colorHex = 0xFF9C4A2F
    ),
    PAROLE(
        label = "La Parole",
        motto = "Dis peu. Tiens tout.",
        colorHex = 0xFF6E7F5C
    ),
    FAMILLE(
        label = "La Famille",
        motto = "On protege les siens, ou on n'est rien.",
        colorHex = 0xFF7A5C8A
    ),
    TERRITOIRE(
        label = "Le Territoire",
        motto = "Ce qui n'est pas defendu est deja perdu.",
        colorHex = 0xFF3F6B7A
    ),
    SANG_FROID(
        label = "Le Sang-froid",
        motto = "La colere est un cheval : monte-la, ne la subis pas.",
        colorHex = 0xFF8A8073
    );

    companion object {
        fun fromName(value: String): Pillar =
            entries.firstOrNull { it.name == value } ?: DISCIPLINE
    }
}
