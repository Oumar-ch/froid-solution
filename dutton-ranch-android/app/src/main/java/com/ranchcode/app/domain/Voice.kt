package com.ranchcode.app.domain

import java.time.LocalDate
import kotlin.math.absoluteValue

/**
 * La voix de l'application : seche, directe, sans consolation.
 * Ces textes sont des ecrits originaux, dans l'esprit d'un vieux proprietaire
 * de ranch. Ce ne sont pas des repliques d'une serie.
 */
object Voice {

    /** Une phrase par jour, stable pour une meme date. */
    fun quoteOfDay(date: LocalDate): String =
        QUOTES[(date.toEpochDay().hashCode().absoluteValue) % QUOTES.size]

    /** Le verdict du soir, en fonction de ce qui a ete tenu. */
    fun verdict(percent: Int, remaining: Int): String = when {
        percent >= 100 -> "Journee tenue. Entierement. C'est ce qu'on attend de toi, rien de plus."
        percent >= 80 -> "Solide. Il reste $remaining chose(s). Finis le travail avant de t'asseoir."
        percent >= 50 -> "La moitie du troupeau est encore dehors. Va le chercher."
        percent >= 25 -> "Tu as commence. Commencer n'a jamais nourri personne."
        percent > 0 -> "Presque rien. La journee n'est pas finie, mais elle n'attendra pas."
        else -> "Rien de fait. Le ranch ne se tient pas tout seul."
    }

    /** Ce qu'on te dit quand tu ouvres l'application le matin. */
    fun greeting(name: String, hour: Int): String {
        val who = if (name.isBlank()) "" else ", $name"
        return when (hour) {
            in 0..4 -> "Encore debout$who ? Alors que ce soit pour une bonne raison."
            in 5..8 -> "Le jour se leve$who. Le travail aussi."
            in 9..12 -> "La matinee file$who. Ce qui n'est pas fait maintenant se paiera ce soir."
            in 13..17 -> "L'apres-midi ne rattrape pas une matinee perdue$who. Elle la prolonge."
            in 18..21 -> "Le jour tombe$who. Regarde ce que tu as tenu."
            else -> "Il est tard$who. Ferme la journee proprement, puis dors."
        }
    }

    val QUOTES: List<String> = listOf(
        "On ne herite pas d'une terre, on la merite chaque matin.",
        "Un homme qui explique pourquoi il n'a pas pu se cherche deja un remplacant.",
        "La discipline, c'est la promesse que tu te fais quand personne ne regarde.",
        "Le confort n'a jamais eleve personne. Il entretient.",
        "Ta parole vaut ce que valent les fois ou elle t'a coute cher.",
        "Un homme calme n'est pas un homme sans colere. C'est un homme qui la tient en laisse.",
        "Il y a deux facons de perdre un territoire : le vendre, ou cesser de le surveiller.",
        "Ne demande jamais a quelqu'un un effort que tu n'as pas deja fourni.",
        "La fatigue est une information, pas une permission.",
        "Ceux qui parlent de ce qu'ils vont faire sont rarement ceux qui le font.",
        "Repare la cloture avant que le betail sorte. Apres, c'est de la course.",
        "On juge un homme a ce qu'il fait les jours ou rien ne l'y oblige.",
        "La loyaute ne se declare pas, elle se constate au bout de dix ans.",
        "Si tu ne decides pas de ta journee, quelqu'un d'autre la decidera pour toi.",
        "Un non clair vaut mieux que dix oui que tu regretteras.",
        "Le respect ne se demande pas. Il se laisse gagner, lentement.",
        "Ce qui est dur aujourd'hui te rendra utile demain.",
        "Le silence te dira ce que le bruit t'a cache.",
        "On ne se plaint pas du temps qu'il fait. On s'habille en consequence.",
        "Ta famille ne se souviendra pas de tes intentions.",
        "Un homme use vaut mieux qu'un homme rouille.",
        "L'argent que tu ne comptes pas est deja a quelqu'un d'autre.",
        "Chaque chose que tu laisses trainer finira par te commander.",
        "Ce n'est pas la chute qui compte, c'est le temps que tu passes au sol.",
        "Le monde ne te doit rien. C'est une bonne nouvelle : tu ne dois rien attendre.",
        "Prends la decision difficile pendant qu'elle est encore petite.",
        "Regarde les gens dans les yeux. Ce que tu as a dire merite ton visage.",
        "Un homme qui n'a rien a defendre n'a rien construit.",
        "L'excuse la plus dangereuse est celle que tu trouves bonne.",
        "Tiens ta parole surtout quand elle ne t'arrange plus.",
        "Le repos se gagne. Il ne se prend pas.",
        "Ce que tu tolères aujourd'hui deviendra la regle de demain."
    )

    /** Le code affiche dans l'application : dix regles, pas une de plus. */
    val CODE: List<Pair<String, String>> = listOf(
        "1. Debout avant le soleil" to
            "Le premier combat de la journee se gagne au reveil. Perds-le, et tu cours derriere jusqu'au soir.",
        "2. Ta parole est un contrat" to
            "Promets peu. Ce que tu promets, tu le livres, meme quand ca te coute.",
        "3. Ne te plains jamais a voix haute" to
            "On regle le probleme, ou on se tait. La plainte ne repare pas une cloture.",
        "4. Protege les tiens avant toi" to
            "La famille passe d'abord. Toujours. Sans conditions et sans publicite.",
        "5. Reste maitre de ta colere" to
            "La colere est un outil. Utilise-la froide, jamais chaude.",
        "6. Defends ton territoire" to
            "Ton temps, ton argent, ton corps, ton nom. Ce qui n'est pas defendu est deja perdu.",
        "7. Fais le travail que personne ne veut faire" to
            "L'autorite se gagne dans la boue, pas derriere un bureau.",
        "8. Dis la verite, meme quand elle coute" to
            "Un mensonge confortable devient une dette a interets.",
        "9. Ne laisse rien se degrader sous ta garde" to
            "Une maison, un outil, une relation, un corps : tout demande de l'entretien.",
        "10. Ferme chaque journee par un bilan" to
            "Ce que j'ai tenu, ou j'ai plie, et la seule chose qui compte demain."
    )
}
