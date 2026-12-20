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
    fun `doble x2 cambia de origen y se deshace al repetir`() {
        val afterTraining = run().toggleDouble(DoubleSource.TRAINING)
        assertEquals(DoubleSource.TRAINING, afterTraining.currentMarks.doubleSource)

        val afterRace = afterTraining.toggleDouble(DoubleSource.RACE)
        assertEquals(DoubleSource.RACE, afterRace.currentMarks.doubleSource)
        assertEquals(1, afterRace.marks.size)

        val undone = afterRace.toggleDouble(DoubleSource.RACE)
        assertNull(undone.currentMarks.doubleSource)
        assertTrue(undone.marks.isEmpty())
    }

    @Test
    fun `activar una diosa quita la marca de lista sin usar`() {
        val ready = run().toggleReady()
        assertTrue(ready.currentMarks.readyUnused)

        val activated = ready.toggleGoddess(Goddess.RED)
        assertEquals(Goddess.RED, activated.currentMarks.goddess)
        assertFalse(activated.currentMarks.readyUnused)
        assertFalse(activated.currentMarks.isEmpty)

        val undone = activated.toggleGoddess(Goddess.RED)
        assertNull(undone.currentMarks.goddess)
        assertFalse(undone.currentMarks.readyUnused)
    }

    @Test
    fun `cambiar de diosa en el mismo turno conserva una sola activacion`() {
        val blue = run().toggleGoddess(Goddess.BLUE)
        val yellow = blue.toggleGoddess(Goddess.YELLOW)
        assertEquals(Goddess.YELLOW, yellow.currentMarks.goddess)
        assertEquals(1, yellow.marks.size)
    }

    @Test
    fun `no se puede marcar lista sin usar si ya se activo una diosa`() {
        val activated = run().toggleGoddess(Goddess.BLUE)
        val unchanged = activated.toggleReady()
        assertEquals(activated, unchanged)
        assertFalse(unchanged.currentMarks.readyUnused)
    }

    @Test
    fun `lista sin usar se activa y desactiva`() {
        val ready = run().toggleReady()
        assertTrue(ready.currentMarks.readyUnused)
        assertFalse(ready.toggleReady().currentMarks.readyUnused)
        assertTrue(ready.marks.isNotEmpty())
    }

    @Test
    fun `doble y lista pueden convivir en el mismo turno`() {
        val state = run().toggleDouble(DoubleSource.RACE).toggleReady()
        assertEquals(DoubleSource.RACE, state.currentMarks.doubleSource)
        assertTrue(state.currentMarks.readyUnused)
    }

    @Test
    fun `editar un turno pasado funciona pero uno futuro se ignora`() {
        val current = run(turn = 5)
        val edited = current.withMarks(
            turn = 3,
            marks = TurnMarks(doubleSource = DoubleSource.RACE, goddess = null, readyUnused = false),
        )
        assertEquals(5, edited.turn)
        assertEquals(1, edited.marks.size)
        assertEquals(DoubleSource.RACE, edited.marksAt(3).doubleSource)

        val ignored = current.withMarks(
            turn = 6,
            marks = TurnMarks(doubleSource = DoubleSource.RACE),
        )
        assertEquals(current, ignored)

        val turnZero = current.withMarks(0, TurnMarks(readyUnused = true))
        assertEquals(current, turnZero)
    }

    @Test
    fun `editar un turno normaliza diosa y lista a la vez`() {
        val edited = run(turn = 8).withMarks(
            turn = 8,
            marks = TurnMarks(
                doubleSource = DoubleSource.TRAINING,
                goddess = Goddess.BLUE,
                readyUnused = true,
            ),
        )
        val marks = edited.marksAt(8)
        assertEquals(DoubleSource.TRAINING, marks.doubleSource)
        assertEquals(Goddess.BLUE, marks.goddess)
        assertFalse(marks.readyUnused)
    }

    @Test
    fun `borrar todas las marcas de un turno elimina la entrada`() {
        val state = run(turn = 1).toggleDouble(DoubleSource.OTHER)
        val cleaned = state.withMarks(1, TurnMarks())
        assertTrue(cleaned.marks.isEmpty())
        assertFalse(cleaned.hasProgress())
    }

    @Test
    fun `estadisticas cuentan dobles diosas y bloques de espera`() {
        val marks = mapOf(
            12 to TurnMarks(doubleSource = DoubleSource.RACE),
            13 to TurnMarks(doubleSource = DoubleSource.TRAINING, readyUnused = true),
            14 to TurnMarks(readyUnused = true),
            15 to TurnMarks(readyUnused = true),
            16 to TurnMarks(goddess = Goddess.RED),
            17 to TurnMarks(doubleSource = DoubleSource.OTHER, goddess = Goddess.BLUE),
            18 to TurnMarks(doubleSource = DoubleSource.TRAINING),
            19 to TurnMarks(readyUnused = true),
            20 to TurnMarks(readyUnused = true),
        )
        val stats = run(turn = 20, marks = marks).stats()

        assertEquals(20, stats.elapsedTurns)
        assertEquals(4, stats.doubleTurns)
        assertEquals(1, stats.doublesBySource[DoubleSource.RACE])
        assertEquals(2, stats.doublesBySource[DoubleSource.TRAINING])
        assertEquals(1, stats.doublesBySource[DoubleSource.OTHER])
        assertEquals(0.2, stats.doubleShare, 0.0001)

        assertEquals(2, stats.goddessActivations)
        assertEquals(1, stats.activationsByGoddess[Goddess.BLUE])
        assertEquals(1, stats.activationsByGoddess[Goddess.RED])
        assertEquals(0, stats.activationsByGoddess[Goddess.YELLOW])

        assertEquals(5, stats.readyUnusedTurns)
        assertEquals(2, stats.waitEpisodes)
        assertEquals(listOf(WaitBlock(13, 15), WaitBlock(19, 20)), stats.waitBlocks)
        assertEquals(2, stats.currentWaitStreak)
        assertEquals(3, stats.longestWait)
    }

    @Test
    fun `la racha actual solo cuenta si el turno actual esta en lista sin usar`() {
        val marks = mapOf(
            5 to TurnMarks(readyUnused = true),
            6 to TurnMarks(readyUnused = true),
            7 to TurnMarks(goddess = Goddess.YELLOW),
        )
        val stats = run(turn = 8, marks = marks).stats()
        assertEquals(0, stats.currentWaitStreak)
        assertEquals(2, stats.readyUnusedTurns)
        assertEquals(1, stats.waitEpisodes)
        assertEquals(2, stats.longestWait)
    }

    @Test
    fun `las marcas fuera del turno alcanzado no se cuentan`() {
        val marks = mapOf(
            5 to TurnMarks(readyUnused = true),
            30 to TurnMarks(goddess = Goddess.RED),
        )
        val stats = run(turn = 10, marks = marks).stats()
        assertEquals(1, stats.readyUnusedTurns)
        assertEquals(0, stats.goddessActivations)
    }
}
