package com.revisordiosas.app.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FragmentRulesTest {

    private fun run(turn: Int, marks: Map<Int, TurnMarks> = emptyMap()): RunState =
        RunState(id = 1L, startedAt = 1_000L, turn = turn, marks = marks)

    @Test
    fun `antes del turno 3 no hay rombos ni opciones`() {
        val info1 = run(1).currentFragments()
        assertEquals(0, info1.before)
        assertEquals(0, info1.after)
        assertFalse(info1.canDouble)
        assertFalse(info1.canActivate)
        assertFalse(info1.waiting)

        val info2 = run(2).currentFragments()
        assertEquals(0, info2.after)
        assertFalse(info2.canDouble)
        assertFalse(info2.canActivate)
    }

    @Test
    fun `una accion normal da un rombo desde el turno 3`() {
        val info = run(3).currentFragments()
        assertEquals(0, info.before)
        assertEquals(1, info.gain)
        assertEquals(1, info.after)
        assertTrue(info.canDouble)
        assertFalse(info.canActivate)
    }

    @Test
    fun `ocho turnos desde el 3 llenan la sabiduria al final del turno 10`() {
        val timeline = run(10).fragmentTimeline()
        assertEquals(1, timeline[2].after) // turno 3
        assertEquals(6, timeline[7].after) // turno 8
        assertEquals(8, timeline[9].after) // turno 10
        val t10 = timeline[9]
        assertEquals(7, t10.before)
        assertFalse(t10.fullAtStart)
        assertTrue(t10.canActivate)
        assertFalse(t10.activation)
        assertFalse(t10.waiting)
        assertFalse(t10.canDouble)
    }

    @Test
    fun `un x2 suma dos rombos y acelera el llenado`() {
        val marks = mapOf(
            3 to TurnMarks(doubleSource = DoubleSource.RACE),
            4 to TurnMarks(doubleSource = DoubleSource.RACE),
            5 to TurnMarks(doubleSource = DoubleSource.RACE),
            6 to TurnMarks(doubleSource = DoubleSource.RACE),
        )
        val timeline = run(6, marks).fragmentTimeline()
        assertEquals(2, timeline[2].after)
        assertEquals(4, timeline[3].after)
        assertEquals(6, timeline[4].after)
        assertEquals(8, timeline[5].after)
        assertTrue(timeline[5].double)
        assertEquals(2, timeline[5].gain)
        assertTrue(timeline[5].canActivate)
    }

    @Test
    fun `con 7 rombos no salen dobles pero el turno llena la sabiduria`() {
        // Turnos 3–5 con x2 (2+2+2=6) y turno 6 normal (7).
        val marks = mapOf(
            3 to TurnMarks(doubleSource = DoubleSource.RACE),
            4 to TurnMarks(doubleSource = DoubleSource.RACE),
            5 to TurnMarks(doubleSource = DoubleSource.RACE),
        )
        val info = run(7, marks).currentFragments()
        assertEquals(7, info.before)
        assertFalse(info.canDouble)
        assertTrue(info.canActivate)
        assertFalse(info.activation)
        assertEquals(8, info.after)
    }

    @Test
    fun `un x2 con 7 u 8 rombos es invalido`() {
        val at7 = run(
            turn = 7,
            marks = mapOf(
                3 to TurnMarks(doubleSource = DoubleSource.RACE),
                4 to TurnMarks(doubleSource = DoubleSource.RACE),
                5 to TurnMarks(doubleSource = DoubleSource.RACE),
                7 to TurnMarks(doubleSource = DoubleSource.TRAINING),
            ),
        )
        val info7 = at7.fragmentTimeline()[6]
        assertEquals(7, info7.before)
        assertFalse(info7.canDouble)
        assertFalse(info7.double)
        assertNotNull(at7.firstRuleViolation())

        val at8 = run(
            turn = 11,
            marks = mapOf(11 to TurnMarks(doubleSource = DoubleSource.RACE)),
        )
        val info8 = at8.fragmentTimeline()[10]
        assertEquals(8, info8.before)
        assertFalse(info8.canDouble)
        assertFalse(info8.double)
        assertNotNull(at8.firstRuleViolation())
    }

    @Test
    fun `la diosa solo se activa con la sabiduria llena o llenandose en el turno`() {
        // Turno 3: 1 rombo, no se puede activar.
        assertFalse(run(3).currentFragments().canActivate)
        // Turno 6 con 6 rombos y sin x2: este turno suma 1 (7), no se llena.
        val sixWithoutDouble = run(
            turn = 6,
            marks = mapOf(
                3 to TurnMarks(doubleSource = DoubleSource.RACE),
                4 to TurnMarks(doubleSource = DoubleSource.RACE),
                5 to TurnMarks(doubleSource = DoubleSource.RACE),
            ),
        ).currentFragments()
        assertEquals(6, sixWithoutDouble.before)
        assertEquals(7, sixWithoutDouble.after)
        assertFalse(sixWithoutDouble.canActivate)

        // Turno 6 con 6 rombos y x2: 6 + 2 = 8, sí se puede activar.
        val sixWithDouble = run(
            turn = 6,
            marks = mapOf(
                3 to TurnMarks(doubleSource = DoubleSource.RACE),
                4 to TurnMarks(doubleSource = DoubleSource.RACE),
                5 to TurnMarks(doubleSource = DoubleSource.RACE),
                6 to TurnMarks(doubleSource = DoubleSource.RACE),
            ),
        ).currentFragments()
        assertEquals(6, sixWithDouble.before)
        assertEquals(8, sixWithDouble.after)
        assertTrue(sixWithDouble.canActivate)

        // Turno 7 con 7 rombos y sin x2: 7 + 1 = 8, sí se puede activar.
        val seven = run(
            turn = 7,
            marks = mapOf(
                3 to TurnMarks(doubleSource = DoubleSource.RACE),
                4 to TurnMarks(doubleSource = DoubleSource.RACE),
                5 to TurnMarks(doubleSource = DoubleSource.RACE),
            ),
        ).currentFragments()
        assertTrue(seven.canActivate)
    }

    @Test
    fun `activar en el turno que se llena consume los 8 y deja la barra en cero`() {
        val marks = mapOf(
            3 to TurnMarks(doubleSource = DoubleSource.RACE),
            4 to TurnMarks(doubleSource = DoubleSource.RACE),
            5 to TurnMarks(doubleSource = DoubleSource.RACE),
            6 to TurnMarks(doubleSource = DoubleSource.RACE, goddess = Goddess.RED),
        )
        val timeline = run(6, marks).fragmentTimeline()
        val t6 = timeline[5]
        assertEquals(6, t6.before)
        assertEquals(0, t6.after) // se llenó y se consumió
        assertTrue(t6.activation)
        assertTrue(t6.double)
        assertFalse(t6.waiting)
        assertNull(run(6, marks).firstRuleViolation())

        // El turno 7 empieza de 0 y suma 1 normal.
        val t7 = run(7, marks).fragmentTimeline()[6]
        assertEquals(0, t7.before)
        assertEquals(1, t7.after)
        assertFalse(t7.waiting)
    }

    @Test
    fun `activar con la sabiduria llena no suma rombos ese turno`() {
        val timeline = run(11, mapOf(11 to TurnMarks(goddess = Goddess.BLUE))).fragmentTimeline()
        val t11 = timeline[10]
        assertTrue(t11.fullAtStart)
        assertTrue(t11.activation)
        assertEquals(0, t11.gain)
        assertEquals(0, t11.after)
        assertFalse(t11.waiting)

        val t12 = run(12, mapOf(11 to TurnMarks(goddess = Goddess.BLUE))).fragmentTimeline()[11]
        assertEquals(0, t12.before)
        assertEquals(1, t12.after)
    }

    @Test
    fun `activar con la sabiduria llena no permite x2 en ese turno`() {
        val state = run(
            turn = 11,
            marks = mapOf(11 to TurnMarks(doubleSource = DoubleSource.RACE, goddess = Goddess.RED)),
        )
        val info = state.currentFragments()
        assertTrue(info.canActivate)
        assertTrue(info.activation)
        assertFalse(info.canDouble)
        assertFalse(info.double)
        assertNotNull(state.firstRuleViolation())
    }

    @Test
    fun `las esperas se cuentan solas desde el turno siguiente a llenarse`() {
        val full = run(13)
        assertEquals(listOf(11, 12, 13), full.waitingTurns())
        val timeline = full.fragmentTimeline()
        assertFalse(timeline[9].waiting) // turno 10, se llenó al final
        assertTrue(timeline[10].waiting) // turno 11
        assertTrue(timeline[12].waiting) // turno 13
        assertTrue(full.currentFragments().waiting)

        val activatedLater = run(13, mapOf(13 to TurnMarks(goddess = Goddess.BLUE)))
        assertEquals(listOf(11, 12), activatedLater.waitingTurns())
        assertFalse(activatedLater.currentFragments().waiting)
        assertEquals(0, activatedLater.currentFragments().after)

        val activatedAt10 = run(10, mapOf(10 to TurnMarks(goddess = Goddess.RED)))
        assertTrue(activatedAt10.waitingTurns().isEmpty())
    }

    @Test
    fun `normalizar descarta marcas invalidas y conserva las validas`() {
        val legacy = run(
            turn = 12,
            marks = mapOf(
                3 to TurnMarks(doubleSource = DoubleSource.RACE),
                4 to TurnMarks(goddess = Goddess.RED), // inválida: solo 2 rombos
                10 to TurnMarks(goddess = Goddess.BLUE), // válida: llena en el turno 10
                11 to TurnMarks(doubleSource = DoubleSource.TRAINING), // válida: empieza de 0
                12 to TurnMarks(doubleSource = DoubleSource.RACE, goddess = Goddess.YELLOW), // diosa inválida
            ),
        )
        assertNotNull(legacy.firstRuleViolation())
        val fixed = legacy.normalizedToFragmentRules()
        assertNull(fixed.firstRuleViolation())
        assertEquals(
            mapOf(
                3 to TurnMarks(doubleSource = DoubleSource.RACE),
                10 to TurnMarks(goddess = Goddess.BLUE),
                11 to TurnMarks(doubleSource = DoubleSource.TRAINING),
                12 to TurnMarks(doubleSource = DoubleSource.RACE),
            ),
            fixed.marks,
        )
    }

    @Test
    fun `auto avanza tras marcar un x2 normal`() {
        val marked = run(3).toggleDouble(DoubleSource.TRAINING)
        val advanced = marked.autoAdvanceAfterMark()
        assertEquals(4, advanced.turn)
        assertEquals(marked.marks, advanced.marks)
        assertEquals(TurnMarks(doubleSource = DoubleSource.TRAINING), advanced.marksAt(3))
    }

    @Test
    fun `auto se detiene si el x2 llena la sabiduria y queda diosa opcional`() {
        val base = run(
            turn = 6,
            marks = mapOf(
                3 to TurnMarks(doubleSource = DoubleSource.RACE),
                4 to TurnMarks(doubleSource = DoubleSource.RACE),
                5 to TurnMarks(doubleSource = DoubleSource.RACE),
            ),
        )
        val filled = base.toggleDouble(DoubleSource.RACE)
        assertTrue(filled.currentFragments().canActivate)
        assertFalse(filled.currentFragments().activation)
        assertEquals(6, filled.autoAdvanceAfterMark().turn)

        // Si el usuario elige una diosa, el combo queda completo y avanza.
        val activated = filled.toggleGoddess(Goddess.RED)
        assertEquals(7, activated.autoAdvanceAfterMark().turn)
    }

    @Test
    fun `auto avanza al activar una diosa con la sabiduria llena`() {
        val activated = run(11).toggleGoddess(Goddess.BLUE)
        assertTrue(activated.currentFragments().activation)
        assertEquals(12, activated.autoAdvanceAfterMark().turn)
    }

    @Test
    fun `auto no avanza en el turno final`() {
        val activated = run(78).toggleGoddess(Goddess.YELLOW)
        assertEquals(78, activated.autoAdvanceAfterMark().turn)
        assertEquals(78, run(78).autoAdvanceAfterMark().turn)
    }

    @Test
    fun `firstRuleViolation senala el primer turno invalido`() {
        val invalidDiosa = run(
            turn = 5,
            marks = mapOf(5 to TurnMarks(goddess = Goddess.RED)),
        )
        assertTrue(invalidDiosa.firstRuleViolation()!!.contains("turno 5"))

        val invalidX2 = run(
            turn = 2,
            marks = mapOf(2 to TurnMarks(doubleSource = DoubleSource.RACE)),
        )
        assertTrue(invalidX2.firstRuleViolation()!!.contains("turno 2"))

        assertNull(run(11).firstRuleViolation())
        assertNull(run(11, mapOf(11 to TurnMarks(goddess = Goddess.YELLOW))).firstRuleViolation())
    }
}
