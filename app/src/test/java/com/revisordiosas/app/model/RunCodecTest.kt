package com.revisordiosas.app.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RunCodecTest {

    @Test
    fun `viaje de ida y vuelta de una carrera`() {
        val original = RunState(
            id = 123456789L,
            startedAt = 1_700_000_000_000L,
            turn = 20,
            marks = mapOf(
                12 to TurnMarks(doubleSource = DoubleSource.RACE),
                13 to TurnMarks(doubleSource = DoubleSource.TRAINING, readyUnused = true),
                14 to TurnMarks(readyUnused = true),
                16 to TurnMarks(goddess = Goddess.RED),
                17 to TurnMarks(doubleSource = DoubleSource.OTHER, goddess = Goddess.BLUE),
                19 to TurnMarks(readyUnused = true),
                20 to TurnMarks(doubleSource = DoubleSource.TRAINING),
            ),
        )
        val encoded = RunCodec.encode(original)
        assertTrue(encoded.startsWith("#run|123456789|1700000000000|20"))
        assertEquals(original, RunCodec.decode(encoded))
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
            RunState(id = 1L, startedAt = 10L, turn = 78, marks = mapOf(12 to TurnMarks(doubleSource = DoubleSource.RACE))),
            RunState(id = 2L, startedAt = 20L, turn = 30, marks = mapOf(7 to TurnMarks(readyUnused = true))),
            RunState.newRun(id = 3L, startedAt = 30L),
        )
        val decoded = RunCodec.decodeList(RunCodec.encodeList(runs))
        assertEquals(runs, decoded)
    }

    @Test
    fun `datos corruptos no rompen la carga`() {
        val raw = listOf(
            "basura antes de la cabecera",
            "#run|abc|10|5",
            "#run|1|10|5",
            "3|X|ZZ|1",
            "4|E||0",
            "4|C|RO|1",
            "99|E||0",
            "sin formato",
            "#run|2|11|78",
            "78||AM|0",
        ).joinToString("\n")
        val runs = RunCodec.decodeList(raw)
        assertEquals(2, runs.size)

        val first = runs[0]
        assertEquals(1L, first.id)
        assertEquals(5, first.turn)
        assertEquals(TurnMarks(readyUnused = true), first.marksAt(3))
        // La segunda marca del turno 4 sustituye a la primera y normaliza lista sin usar.
        assertEquals(
            TurnMarks(doubleSource = DoubleSource.RACE, goddess = Goddess.RED),
            first.marksAt(4),
        )
        assertNull(first.marks[99])

        val second = runs[1]
        assertEquals(78, second.turn)
        assertEquals(Goddess.YELLOW, second.marksAt(78)?.goddess)
    }

    @Test
    fun `el codificador ignora marcas de turnos futuros y normaliza`() {
        val original = RunState(
            id = 5L,
            startedAt = 50L,
            turn = 3,
            marks = mapOf(
                2 to TurnMarks(goddess = Goddess.RED, readyUnused = true),
                9 to TurnMarks(doubleSource = DoubleSource.RACE),
            ),
        )
        val encoded = RunCodec.encode(original)
        val decoded = RunCodec.decode(encoded)!!
        assertEquals(3, decoded.turn)
        assertEquals(1, decoded.marks.size)
        assertEquals(TurnMarks(goddess = Goddess.RED), decoded.marksAt(2))
    }
}
