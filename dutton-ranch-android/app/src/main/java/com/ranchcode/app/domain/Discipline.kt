package com.ranchcode.app.domain

import com.ranchcode.app.data.local.HabitCheckEntity
import com.ranchcode.app.data.local.HabitEntity
import com.ranchcode.app.data.local.Pillar
import java.time.LocalDate

/** L'etat d'une habitude pour un jour donne. */
data class HabitStatus(
    val habit: HabitEntity,
    val done: Boolean,
    val streak: Int
)

/** Le bilan d'une journee : ce qui etait du, ce qui a ete tenu. */
data class DayReport(
    val date: LocalDate,
    val statuses: List<HabitStatus>,
    val doneWeight: Int,
    val totalWeight: Int,
    val heldThreshold: Float = DEFAULT_HELD_THRESHOLD
) {
    val doneCount: Int get() = statuses.count { it.done }
    val totalCount: Int get() = statuses.size
    val ratio: Float get() = if (totalWeight == 0) 0f else doneWeight.toFloat() / totalWeight
    val percent: Int get() = (ratio * 100).toInt()

    /** Une journee "tenue" : au moins le seuil exige (80%, ou 100% en mode dur). */
    val held: Boolean get() = totalWeight > 0 && ratio >= heldThreshold
}

/** Le seuil ordinaire d'une journee tenue. */
const val DEFAULT_HELD_THRESHOLD = 0.8f

/** Le seuil du mode dur : tout, ou rien. */
const val HARD_HELD_THRESHOLD = 1f

/** Le rang atteint, calcule sur le nombre total de journees tenues. */
enum class Rank(val label: String, val threshold: Int, val blurb: String) {
    SAISONNIER("Ouvrier saisonnier", 0, "Tu viens d'arriver. Personne ne connait encore ton nom."),
    HOMME_DE_MAIN("Homme de main", 7, "Une semaine tenue. On commence a compter sur toi."),
    COWBOY("Cow-boy", 21, "Trois semaines. Le troupeau t'ecoute."),
    CHEF_EQUIPE("Chef d'equipe", 50, "Cinquante jours tenus. On te suit sans discuter."),
    CONTREMAITRE("Contremaitre", 100, "Cent jours. Le ranch tourne parce que tu es la."),
    BRAS_DROIT("Bras droit", 200, "Deux cents jours. Ta parole vaut un contrat."),
    MAITRE("Maitre du ranch", 365, "Un an. La terre porte ton nom.");

    companion object {
        fun forHeldDays(heldDays: Int): Rank =
            entries.last { heldDays >= it.threshold }

        fun next(current: Rank): Rank? =
            entries.firstOrNull { it.threshold > current.threshold }
    }
}

object Discipline {

    private const val LOOKBACK_LIMIT = 500

    /** Les jours ou une habitude a ete cochee, indexes par habitude. */
    fun checksByHabit(checks: List<HabitCheckEntity>): Map<Long, Set<Long>> =
        checks.groupBy { it.habitId }
            .mapValues { (_, list) -> list.map { it.epochDay }.toSet() }

    /**
     * Serie en cours. Le jour meme ne casse pas la serie tant qu'il n'est pas
     * termine : tant que tu peux encore cocher, hier fait foi.
     */
    fun currentStreak(
        habit: HabitEntity,
        doneDays: Set<Long>,
        today: LocalDate
    ): Int {
        var day = today
        if (habit.isScheduledOn(today.dayOfWeek.value) && today.toEpochDay() !in doneDays) {
            day = today.minusDays(1)
        }
        var streak = 0
        var guard = 0
        while (guard < LOOKBACK_LIMIT) {
            guard++
            if (!habit.isScheduledOn(day.dayOfWeek.value)) {
                day = day.minusDays(1)
                continue
            }
            if (day.toEpochDay() in doneDays) {
                streak++
                day = day.minusDays(1)
            } else {
                break
            }
        }
        return streak
    }

    /** La plus longue serie observee sur la fenetre d'historique fournie. */
    fun bestStreak(
        habit: HabitEntity,
        doneDays: Set<Long>,
        from: LocalDate,
        to: LocalDate
    ): Int {
        var best = 0
        var running = 0
        var day = from
        while (!day.isAfter(to)) {
            if (habit.isScheduledOn(day.dayOfWeek.value)) {
                if (day.toEpochDay() in doneDays) {
                    running++
                    if (running > best) best = running
                } else {
                    running = 0
                }
            }
            day = day.plusDays(1)
        }
        return best
    }

    /** Le bilan d'une journee, a partir des habitudes actives et des coches. */
    fun reportFor(
        date: LocalDate,
        habits: List<HabitEntity>,
        checksByHabit: Map<Long, Set<Long>>,
        threshold: Float = DEFAULT_HELD_THRESHOLD
    ): DayReport {
        val epochDay = date.toEpochDay()
        val statuses = habits
            .filter { it.isScheduledOn(date.dayOfWeek.value) }
            .map { habit ->
                val done = checksByHabit[habit.id].orEmpty()
                HabitStatus(
                    habit = habit,
                    done = epochDay in done,
                    streak = currentStreak(habit, done, date)
                )
            }
        return DayReport(
            date = date,
            statuses = statuses,
            doneWeight = statuses.filter { it.done }.sumOf { it.habit.weight },
            totalWeight = statuses.sumOf { it.habit.weight },
            heldThreshold = threshold
        )
    }

    /** Taux de reussite par pilier sur une periode. */
    fun pillarRates(
        habits: List<HabitEntity>,
        checksByHabit: Map<Long, Set<Long>>,
        from: LocalDate,
        to: LocalDate
    ): Map<Pillar, Float> {
        val due = mutableMapOf<Pillar, Int>()
        val done = mutableMapOf<Pillar, Int>()
        var day = from
        while (!day.isAfter(to)) {
            val dow = day.dayOfWeek.value
            val epochDay = day.toEpochDay()
            habits.forEach { habit ->
                if (habit.isScheduledOn(dow)) {
                    due[habit.pillar] = (due[habit.pillar] ?: 0) + habit.weight
                    if (epochDay in checksByHabit[habit.id].orEmpty()) {
                        done[habit.pillar] = (done[habit.pillar] ?: 0) + habit.weight
                    }
                }
            }
            day = day.plusDays(1)
        }
        return Pillar.entries.associateWith { pillar ->
            val total = due[pillar] ?: 0
            if (total == 0) 0f else (done[pillar] ?: 0).toFloat() / total
        }
    }

    /** Nombre de journees "tenues" sur une periode. */
    fun heldDays(
        habits: List<HabitEntity>,
        checksByHabit: Map<Long, Set<Long>>,
        from: LocalDate,
        to: LocalDate,
        threshold: Float = DEFAULT_HELD_THRESHOLD
    ): Int {
        var count = 0
        var day = from
        while (!day.isAfter(to)) {
            if (reportFor(day, habits, checksByHabit, threshold).held) count++
            day = day.plusDays(1)
        }
        return count
    }

    /** Serie de journees tenues consecutives, en terminant aujourd'hui ou hier. */
    fun heldStreak(
        habits: List<HabitEntity>,
        checksByHabit: Map<Long, Set<Long>>,
        today: LocalDate,
        threshold: Float = DEFAULT_HELD_THRESHOLD
    ): Int {
        var day = if (reportFor(today, habits, checksByHabit, threshold).held) {
            today
        } else {
            today.minusDays(1)
        }
        var streak = 0
        var guard = 0
        while (guard < LOOKBACK_LIMIT) {
            guard++
            if (!reportFor(day, habits, checksByHabit, threshold).held) break
            streak++
            day = day.minusDays(1)
        }
        return streak
    }
}
