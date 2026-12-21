package com.revisordiosas.app.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RunStateTest {

    private fun run(turn: Int = 12, marks: Map<Int, TurnMarks> = emptyMap()): RunState =
        RunState(id = 1L, startedAt = 1_000L, turn = turn, marks = marks)

    @Test
    fun `una carrera nueva empieza en el turno 1 y avanza de uno en uno`() {
        val start = RunState.newRun(id = 7L, startedAt = 500L)
        assertEquals(1, start.turn)
        assertFalse(start.hasProgress())
        assertEquals(2, start.nextTurn().turn)
        assertEquals(78, run(turn = 78).nextTurn().turn)
        assertEquals(78, run(turn = 78).nextTurn().nextTurn().turn)
        assertTrue(run(turn = 78).isAtFinal)
        assertTrue(run(turn = 1).nextTurn().hasProgress())
    }

    @Test
    fun `x2 cambia de origen y se deshace al repetir desde el turno 3`() {
        val afterTraining = run(turn = 3).toggleDouble(DoubleSource.TRAINING)
        assertEquals(DoubleSource.TRAINING, afterTraining.currentMarks.doubleSource)

        val afterRace = afterTraining.toggleDouble(DoubleSource.RACE)
        assertEquals(DoubleSource.RACE, afterRace.currentMarks.doubleSource)
        assertEquals(1, afterRace.marks.size)

        val undone = afterRace.toggleDouble(DoubleSource.RACE)
        assertNull(undone.currentMarks.doubleSource)
        assertTrue(undone.marks.isEmpty())
    }

    @Test
    fun `x2 no se puede marcar antes del turno 3`() {
        assertEquals(run(turn = 2), run(turn = 2).toggleDouble(DoubleSource.RACE))
        assertEquals(run(turn = 1), run(turn = 1).toggleDouble(DoubleSource.TRAINING))
    }

    @Test
    fun `x2 se bloquea con 7 rombos o con la sabiduria llena`() {
        val at7 = run(
            turn = 7,
            marks = mapOf(
                3 to TurnMarks(doubleSource = DoubleSource.RACE),
                4 to TurnMarks(doubleSource = DoubleSource.RACE),
                5 to TurnMarks(doubleSource = DoubleSource.RACE),
            ),
        )
        assertEquals(at7, at7.toggleDouble(DoubleSource.TRAINING))

        val full = run(turn = 11)
        assertEquals(full, full.toggleDouble(DoubleSource.RACE))
    }

    @Test
    fun `la diosa se bloquea si la sabiduria no esta llena`() {
        val early = run(turn = 3)
        assertEquals(early, early.toggleGoddess(Goddess.BLUE))

        val sixWithoutDouble = run(
            turn = 6,
            marks = mapOf(
                3 to TurnMarks(doubleSource = DoubleSource.RACE),
                4 to TurnMarks(doubleSource = DoubleSource.RACE),
                5 to TurnMarks(doubleSource = DoubleSource.RACE),
            ),
        )
        assertEquals(sixWithoutDouble, sixWithoutDouble.toggleGoddess(Goddess.RED))
    }

    @Test
    fun `con 6 rombos el x2 habilita la activacion en el mismo turno`() {
        val base = run(
            turn = 6,
            marks = mapOf(
                3 to TurnMarks(doubleSource = DoubleSource.RACE),
                4 to TurnMarks(doubleSource = DoubleSource.RACE),
                5 to TurnMarks(doubleSource = DoubleSource.RACE),
            ),
        )
        val withDouble = base.toggleDouble(DoubleSource.RACE)
        assertTrue(withDouble.currentFragments().canActivate)
        val activated = withDouble.toggleGoddess(Goddess.RED)
        assertEquals(DoubleSource.RACE, activated.currentMarks.doubleSource)
        assertEquals(Goddess.RED, activated.currentMarks.goddess)
        assertEquals(0, activated.currentFragments().after)
        assertTrue(activated.currentFragments().activation)
        assertNull(activated.firstRuleViolation())
    }

    @Test
    fun `con 7 rombos la diosa se activa al llenar el turno sin x2`() {
        val base = run(
            turn = 7,
            marks = mapOf(
                3 to TurnMarks(doubleSource = DoubleSource.RACE),
                4 to TurnMarks(doubleSource = DoubleSource.RACE),
                5 to TurnMarks(doubleSource = DoubleSource.RACE),
            ),
        )
        assertFalse(base.currentFragments().canDouble)
        assertTrue(base.currentFragments().canActivate)
        val activated = base.toggleGoddess(Goddess.BLUE)
        assertEquals(Goddess.BLUE, activated.currentMarks.goddess)
        assertEquals(0, activated.currentFragments().after)
        assertNull(activated.firstRuleViolation())
    }

    @Test
    fun `activar con la sabiduria llena deja espera automatica y permite cambiar de color`() {
        val waiting = run(turn = 11)
        assertTrue(waiting.currentFragments().waiting)

        val activated = waiting.toggleGoddess(Goddess.BLUE)
        assertEquals(Goddess.BLUE, activated.currentMarks.goddess)
        assertFalse(activated.currentFragments().waiting)
        assertEquals(0, activated.currentFragments().after)

        val changed = activated.toggleGoddess(Goddess.YELLOW)
        assertEquals(Goddess.YELLOW, changed.currentMarks.goddess)
        assertTrue(changed.currentFragments().activation)
        assertEquals(1, changed.marks.size)

        val undone = changed.toggleGoddess(Goddess.YELLOW)
        assertNull(undone.currentMarks.goddess)
        assertTrue(undone.currentFragments().waiting)
    }

    @Test
    fun `en el turno de activacion llena no se puede marcar x2`() {
        val activated = run(turn = 11).toggleGoddess(Goddess.RED)
        val same = activated.toggleDouble(DoubleSource.RACE)
        assertEquals(activated, same)
        assertNull(same.currentMarks.doubleSource)

        val next = activated.nextTurn()
        assertEquals(0, next.currentFragments().before)
        assertTrue(next.currentFragments().canDouble)
    }

    @Test
    fun `quitar el x2 que llenaba la sabiduria quita tambien la diosa`() {
        val base = run(
            turn = 6,
            marks = mapOf(
                3 to TurnMarks(doubleSource = DoubleSource.RACE),
                4 to TurnMarks(doubleSource = DoubleSource.RACE),
                5 to TurnMarks(doubleSource = DoubleSource.RACE),
            ),
        )
        val activated = base
            .toggleDouble(DoubleSource.RACE)
            .toggleGoddess(Goddess.RED)
        assertEquals(Goddess.RED, activated.currentMarks.goddess)

        val undone = activated.toggleDouble(DoubleSource.RACE)
        assertNull(undone.currentMarks.doubleSource)
        assertNull(undone.currentMarks.goddess)
        assertTrue(undone.currentMarks.isEmpty)
        assertEquals(3, undone.marks.size)
        assertEquals(7, undone.currentFragments().after)
        assertNull(undone.firstRuleViolation())
    }

    @Test
    fun `cambiar el origen del x2 mantiene la diosa si la sabiduria sigue llenandose`() {
        val base = run(
            turn = 6,
            marks = mapOf(
                3 to TurnMarks(doubleSource = DoubleSource.RACE),
                4 to TurnMarks(doubleSource = DoubleSource.RACE),
                5 to TurnMarks(doubleSource = DoubleSource.RACE),
            ),
        )
        val state = base
            .toggleDouble(DoubleSource.RACE)
            .toggleGoddess(Goddess.RED)
            .toggleDouble(DoubleSource.TRAINING)
        assertEquals(DoubleSource.TRAINING, state.currentMarks.doubleSource)
        assertEquals(Goddess.RED, state.currentMarks.goddess)
        assertTrue(state.currentFragments().activation)
    }

    @Test
    fun `editar un turno pasado valido funciona y un turno futuro se ignora`() {
        val current = run(turn = 8, marks = mapOf(8 to TurnMarks(doubleSource = DoubleSource.RACE)))
        val edited = current.withMarks(
            turn = 3,
            marks = TurnMarks(doubleSource = DoubleSource.RACE),
        )
        assertEquals(8, edited.turn)
        assertEquals(2, edited.marks.size)
        assertEquals(DoubleSource.RACE, edited.marksAt(3).doubleSource)
        assertNull(edited.firstRuleViolation())

        val future = current.withMarks(9, TurnMarks(doubleSource = DoubleSource.RACE))
        assertEquals(current, future)
        val zero = current.withMarks(0, TurnMarks(doubleSource = DoubleSource.RACE))
        assertEquals(current, zero)
    }

    @Test
    fun `editar no permite marcas invalidas en el turno editado`() {
        val current = run(turn = 12)
        assertEquals(current, current.withMarks(3, TurnMarks(goddess = Goddess.RED)))
        assertEquals(current, current.withMarks(11, TurnMarks(doubleSource = DoubleSource.RACE)))
        assertEquals(current, current.withMarks(10, TurnMarks(doubleSource = DoubleSource.RACE)))
    }

    @Test
    fun `editar rechaza cambios que invalidan marcas posteriores`() {
        val current = run(turn = 8, marks = mapOf(8 to TurnMarks(doubleSource = DoubleSource.RACE)))
        // Añadir un x2 en el turno 3 adelanta los rombos y el x2 del turno 8 sigue siendo válido.
        val oneDouble = current.withMarks(3, TurnMarks(doubleSource = DoubleSource.RACE))
        assertTrue(oneDouble.marksAt(3).doubleSource == DoubleSource.RACE)
        assertNull(oneDouble.firstRuleViolation())

        // Un segundo x2 (turno 4) deja el turno 8 con 7 rombos: el x2 del 8 ya no sería válido.
        val twoDoubles = oneDouble.withMarks(4, TurnMarks(doubleSource = DoubleSource.RACE))
        assertEquals(oneDouble, twoDoubles)
        assertNull(twoDoubles.marksAt(4).doubleSource)
        assertEquals(DoubleSource.RACE, twoDoubles.marksAt(8).doubleSource)
    }

    @Test
    fun `editar a diosa en un turno lleno y quitarla vuelve a la espera automatica`() {
        val current = run(turn = 13)
        val withActivation = current.withMarks(13, TurnMarks(goddess = Goddess.YELLOW))
        assertEquals(Goddess.YELLOW, withActivation.marksAt(13).goddess)
        assertEquals(listOf(11, 12), withActivation.waitingTurns())

        val removed = withActivation.withMarks(13, TurnMarks())
        assertNull(removed.marksAt(13).goddess)
        assertEquals(listOf(11, 12, 13), removed.waitingTurns())
    }

    @Test
    fun `borrar todas las marcas de un turno elimina la entrada`() {
        val state = run(turn = 3, marks = mapOf(3 to TurnMarks(doubleSource = DoubleSource.OTHER)))
        val cleaned = state.withMarks(3, TurnMarks())
        assertTrue(cleaned.marks.isEmpty())
        assertEquals(3, cleaned.turn)
    }

    @Test
    fun `estadisticas cuentan dobles diosas y esperas automaticas`() {
        val marks = mapOf(
            3 to TurnMarks(doubleSource = DoubleSource.RACE),
            4 to TurnMarks(doubleSource = DoubleSource.TRAINING),
            5 to TurnMarks(doubleSource = DoubleSource.OTHER),
            6 to TurnMarks(doubleSource = DoubleSource.RACE, goddess = Goddess.RED),
            9 to TurnMarks(doubleSource = DoubleSource.TRAINING),
            12 to TurnMarks(doubleSource = DoubleSource.RACE),
        )
        val state = run(turn = 14, marks = marks)
        assertNull(state.firstRuleViolation())
        val stats = state.stats()

        assertEquals(14, stats.elapsedTurns)
        assertEquals(6, stats.doubleTurns)
        assertEquals(3, stats.doublesBySource[DoubleSource.RACE])
        assertEquals(2, stats.doublesBySource[DoubleSource.TRAINING])
        assertEquals(1, stats.doublesBySource[DoubleSource.OTHER])
        assertEquals(6.0 / 14.0, stats.doubleShare, 0.0001)

        assertEquals(1, stats.goddessActivations)
        assertEquals(1, stats.activationsByGoddess[Goddess.RED])
        assertEquals(0, stats.activationsByGoddess[Goddess.BLUE])

        assertEquals(2, stats.readyUnusedTurns)
        assertEquals(1, stats.waitEpisodes)
        assertEquals(listOf(WaitBlock(13, 14)), stats.waitBlocks)
        assertEquals(2, stats.currentWaitStreak)
        assertEquals(2, stats.longestWait)
    }

    @Test
    fun `activar el ultimo turno de espera corta la racha`() {
        val marks = mapOf(
            3 to TurnMarks(doubleSource = DoubleSource.RACE),
            4 to TurnMarks(doubleSource = DoubleSource.TRAINING),
            5 to TurnMarks(doubleSource = DoubleSource.OTHER),
            6 to TurnMarks(doubleSource = DoubleSource.RACE, goddess = Goddess.RED),
            9 to TurnMarks(doubleSource = DoubleSource.TRAINING),
            12 to TurnMarks(doubleSource = DoubleSource.RACE),
            14 to TurnMarks(goddess = Goddess.BLUE),
        )
        val stats = run(turn = 14, marks = marks).stats()
        assertEquals(2, stats.goddessActivations)
        assertEquals(1, stats.activationsByGoddess[Goddess.BLUE])
        assertEquals(1, stats.readyUnusedTurns)
        assertEquals(listOf(WaitBlock(13, 13)), stats.waitBlocks)
        assertEquals(0, stats.currentWaitStreak)
        assertEquals(1, stats.longestWait)
        assertEquals(6, stats.doubleTurns)
    }

    @Test
    fun `las marcas fuera del turno alcanzado no se cuentan`() {
        val stats = run(
            turn = 10,
            marks = mapOf(12 to TurnMarks(doubleSource = DoubleSource.RACE)),
        ).stats()
        assertEquals(10, stats.elapsedTurns)
        assertEquals(0, stats.doubleTurns)
        assertEquals(0, stats.goddessActivations)
        assertEquals(0, stats.readyUnusedTurns)
        assertEquals(0, stats.currentWaitStreak)
    }
}
