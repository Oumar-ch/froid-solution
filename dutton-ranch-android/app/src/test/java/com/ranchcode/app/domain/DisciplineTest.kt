package com.ranchcode.app.domain

import com.ranchcode.app.data.local.HabitCheckEntity
import com.ranchcode.app.data.local.HabitEntity
import com.ranchcode.app.data.local.Pillar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/**
 * Le calcul des series et des journees tenues est le coeur de l'application :
 * s'il ment, tout le reste ment.
 */
class DisciplineTest {

    private val today: LocalDate = LocalDate.of(2026, 8, 27) // un jeudi

    private val daily = HabitEntity(id = 1, title = "Debout a 5h", pillar = Pillar.DISCIPLINE, weight = 3)
    private val weekdays = HabitEntity(id = 2, title = "Comptes", daysMask = 0b0011111, pillar = Pillar.TERRITOIRE)
    private val sunday = HabitEntity(id = 3, title = "Bilan hebdo", daysMask = 0b1000000, pillar = Pillar.TERRITOIRE)

    private fun days(vararg offsets: Long): Set<Long> =
        offsets.map { today.minusDays(it).toEpochDay() }.toSet()

    @Test
    fun `le masque de jours respecte la semaine ISO`() {
        assertTrue(daily.isScheduledOn(4))
        assertFalse(weekdays.isScheduledOn(6))
        assertTrue(sunday.isScheduledOn(7))
    }

    @Test
    fun `la journee en cours ne casse pas la serie tant qu'elle n'est pas finie`() {
        assertEquals(3, Discipline.currentStreak(daily, days(1, 2, 3), today))
        assertEquals(4, Discipline.currentStreak(daily, days(0, 1, 2, 3), today))
    }

    @Test
    fun `un jour manque casse la serie`() {
        assertEquals(0, Discipline.currentStreak(daily, days(2), today))
    }

    @Test
    fun `le week-end ne casse pas une habitude de semaine`() {
        assertEquals(6, Discipline.currentStreak(weekdays, days(0, 1, 2, 3, 6, 7), today))
    }

    @Test
    fun `le bilan du jour ne compte que les habitudes prevues ce jour-la`() {
        val report = Discipline.reportFor(
            today,
            listOf(daily, weekdays, sunday),
            Discipline.checksByHabit(listOf(HabitCheckEntity(habitId = 1, epochDay = today.toEpochDay())))
        )
        assertEquals(2, report.totalCount)
        assertEquals(4, report.totalWeight)
        assertEquals(3, report.doneWeight)
        assertEquals(75, report.percent)
        assertFalse(report.held)
    }

    @Test
    fun `le mode dur exige la journee entiere`() {
        val habits = listOf(daily, weekdays)
        val partial = Discipline.checksByHabit(
            listOf(HabitCheckEntity(habitId = 1, epochDay = today.toEpochDay()))
        )
        assertTrue(Discipline.reportFor(today, habits, partial, 0.7f).held)
        assertFalse(Discipline.reportFor(today, habits, partial, HARD_HELD_THRESHOLD).held)
    }

    @Test
    fun `les journees tenues s'enchainent`() {
        val habits = listOf(daily, weekdays)
        val checks = listOf(0L, 1L).flatMap { offset ->
            val day = today.minusDays(offset).toEpochDay()
            listOf(
                HabitCheckEntity(habitId = 1, epochDay = day),
                HabitCheckEntity(habitId = 2, epochDay = day)
            )
        }
        val byHabit = Discipline.checksByHabit(checks)
        assertEquals(2, Discipline.heldStreak(habits, byHabit, today))
        assertEquals(2, Discipline.heldDays(habits, byHabit, today.minusDays(10), today))
    }

    @Test
    fun `le record de serie est conserve`() {
        assertEquals(3, Discipline.bestStreak(daily, days(1, 2, 3), today.minusDays(30), today))
    }

    @Test
    fun `chaque pilier recoit un taux`() {
        val rates = Discipline.pillarRates(
            listOf(daily, weekdays, sunday),
            emptyMap(),
            today.minusDays(6),
            today
        )
        assertEquals(Pillar.entries.size, rates.size)
        assertEquals(0f, rates[Pillar.PAROLE]!!, 0.0001f)
    }

    @Test
    fun `les rangs suivent les journees tenues`() {
        assertEquals(Rank.SAISONNIER, Rank.forHeldDays(0))
        assertEquals(Rank.COWBOY, Rank.forHeldDays(25))
        assertEquals(Rank.MAITRE, Rank.forHeldDays(9_999))
        assertEquals(Rank.HOMME_DE_MAIN, Rank.next(Rank.SAISONNIER))
    }

    @Test
    fun `la citation du jour est stable`() {
        assertEquals(Voice.quoteOfDay(today), Voice.quoteOfDay(today))
        assertEquals(10, Voice.CODE.size)
    }
}
