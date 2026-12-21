package com.revisordiosas.app.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RunCodecTest {

    private val validMarks: Map<Int, TurnMarks> = mapOf(
        3 to TurnMarks(doubleSource = DoubleSource.RACE),
        4 to TurnMarks(doubleSource = DoubleSource.TRAINING),
        5 to TurnMarks(doubleSource = DoubleSource.OTHER),
        6 to TurnMarks(doubleSource = DoubleSource.RACE, goddess = Goddess.RED),
        9 to TurnMarks(doubleSource = DoubleSource.TRAINING),
        12 to TurnMarks(doubleSource = DoubleSource.RACE),
    )

    @Test
    fun `viaje de ida y vuelta de una carrera valida`() {
        val original = RunState(
            id = 123456789L,
            startedAt = 1_700_000_000_000L,
            turn = 14,
            marks = validMarks,
        )
        assertNull(original.firstRuleViolation())
        val encoded = RunCodec.encode(original)
        assertTrue(encoded.startsWith("#run|123456789|1700000000000|14"))
        assertEquals(original, RunCodec.decode(encoded))
        // La espera de los turnos 13 y 14 no se guarda: se deriva de los rombos.
        assertEquals(listOf(13, 14), RunCodec.decode(encoded)!!.waitingTurns())
    }

    @Test
    fun `una carrera sin marcas se conserva`() {
        val original = RunState.newRun(9L, 42L)
        assertEquals(original, RunCodec.decode(RunCodec.encode(original)))
        assertNull(RunCodec.decode(""))
        assertNull(RunCodec.decode(null))
        assertNull(RunCodec.decode("   "))
    }

    @Test
    fun `lista de carreras se conserva en orden`() {
        val runs = listOf(
            RunState(id = 1L, startedAt = 10L, turn = 78, marks = mapOf(3 to TurnMarks(doubleSource = DoubleSource.RACE))),
            RunState(id = 2L, startedAt = 20L, turn = 13),
            RunState.newRun(id = 3L, startedAt = 30L),
        )
        val decoded = RunCodec.decodeList(RunCodec.encodeList(runs))
        assertEquals(runs, decoded)
        assertEquals(listOf(11, 12, 13), decoded[1].waitingTurns())
    }

    @Test
    fun `datos corruptos y marcas antiguas no rompen la carga`() {
        val raw = listOf(
            "basura antes de la cabecera",
            "#run|abc|10|5",
            "#run|1|10|5",
            "3|C||1",       // x2 válido; el cuarto campo (lista manual antigua) se ignora
            "4|E||0",
            "4|C|RO|1",     // el último evento del turno 4 sustituye al anterior; diosa inválida
            "99|E||0",
            "sin formato",
            "#run|2|12|14",
            "14||AM|0",     // diosa válida: la sabiduría lleva llena desde el turno 10
        ).joinToString("\n")
        val runs = RunCodec.decodeList(raw)
        assertEquals(2, runs.size)

        val first = runs[0]
        assertEquals(1L, first.id)
        assertEquals(5, first.turn)
        assertEquals(TurnMarks(doubleSource = DoubleSource.RACE), first.marksAt(3))
        // El turno 4 tenía 2 rombos: el x2 es válido, la diosa no.
        assertEquals(TurnMarks(doubleSource = DoubleSource.RACE), first.marksAt(4))
        assertNull(first.marks[99])
        assertNull(first.firstRuleViolation())
        assertTrue(first.waitingTurns().isEmpty())

        val second = runs[1]
        assertEquals(14, second.turn)
        assertEquals(Goddess.YELLOW, second.marksAt(14)?.goddess)
        assertEquals(listOf(11, 12, 13), second.waitingTurns())
        assertNull(second.firstRuleViolation())
    }

    @Test
    fun `una linea antigua solo de lista sin usar se descarta`() {
        val raw = "#run|3|10|5\n4|||1\n3|C||1"
        val run = RunCodec.decode(raw)!!
        assertEquals(5, run.turn)
        assertNull(run.marks[4])
        assertEquals(TurnMarks(doubleSource = DoubleSource.RACE), run.marksAt(3))
        assertEquals(1, run.marks.size)
    }

    @Test
    fun `el codificador normaliza marcas invalidas y descarta turnos futuros`() {
        val original = RunState(
            id = 5L,
            startedAt = 50L,
            turn = 3,
            marks = mapOf(
                2 to TurnMarks(goddess = Goddess.RED),   // antes del turno 3: inválida
                3 to TurnMarks(doubleSource = DoubleSource.RACE),
                9 to TurnMarks(doubleSource = DoubleSource.RACE), // futuro
            ),
        )
        val decoded = RunCodec.decode(RunCodec.encode(original))!!
        assertEquals(3, decoded.turn)
        assertEquals(1, decoded.marks.size)
        assertEquals(TurnMarks(doubleSource = DoubleSource.RACE), decoded.marksAt(3))
        assertNull(decoded.marks[2])
        assertNull(decoded.marks[9])
    }
}
