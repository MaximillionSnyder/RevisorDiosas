package com.revisordiosas.app.model

/** Origen de un doble x2 de fragmentos. */
enum class DoubleSource(val code: String, val label: String, val fullLabel: String) {
    TRAINING("E", "Entreno", "x2 Entreno"),
    RACE("C", "Carrera", "x2 Carrera"),
    OTHER("O", "Otro", "x2 Otro");

    companion object {
        fun fromCode(code: String?): DoubleSource? = entries.firstOrNull { it.code == code }
    }
}

/** Las tres diosas de Grandmasters. */
enum class Goddess(
    val code: String,
    val label: String,
    val fullLabel: String,
    val godName: String,
    val oneTurnEffect: String,
    val tip: String,
) {
    BLUE(
        code = "AZ",
        label = "Azul",
        fullLabel = "Diosa azul",
        godName = "Godolphin Barb",
        oneTurnEffect = "Cada carta del entrenamiento da pista de skill y stats/SP extra; suben los eventos de amistad y grupo.",
        tip = "Muy útil al principio para subir lazos y conseguir pistas.",
    ),
    RED(
        code = "RO",
        label = "Roja",
        fullLabel = "Diosa roja",
        godName = "Darley Arabian",
        oneTurnEffect = "+50 de energía, ánimo al máximo, instalaciones por encima del nivel 5 y +35 % de stats en carreras.",
        tip = "Guárdala para el final de diciembre o para cuando vayas justa de energía.",
    ),
    YELLOW(
        code = "AM",
        label = "Amarilla",
        fullLabel = "Diosa amarilla",
        godName = "Byerley Turk",
        oneTurnEffect = "Todas las cartas hacen entrenamiento de amistad, sin importar su tipo ni su lazo.",
        tip = "Brilla en campamentos o cuando muchas cartas comparten instalación.",
    );

    companion object {
        fun fromCode(code: String?): Goddess? = entries.firstOrNull { it.code == code }
    }
}

/** Lo que puede estar marcado en un turno. */
data class TurnMarks(
    val doubleSource: DoubleSource? = null,
    val goddess: Goddess? = null,
    val readyUnused: Boolean = false,
) {
    val isEmpty: Boolean get() = doubleSource == null && goddess == null && !readyUnused

    /** Una activación ejecutada en el turno no puede contar también como "lista sin usar". */
    fun normalized(): TurnMarks = if (goddess != null) copy(readyUnused = false) else this
}

/**
 * Una carrera de Grandmasters en curso o archivada.
 *
 * [turn] es el turno actual (1..78) y [marks] guarda, por número de turno, lo
 * registrado: un x2 como máximo, una diosa como máximo y/o la marca de lista
 * sin usar. Los turnos siempre avanzan de uno en uno; no se puede saltar.
 */
data class RunState(
    val id: Long,
    val startedAt: Long,
    val turn: Int = 1,
    val marks: Map<Int, TurnMarks> = emptyMap(),
) {
    val currentMarks: TurnMarks get() = marks[turn] ?: TurnMarks()
    val isAtFinal: Boolean get() = turn >= Grandmasters.TOTAL_TURNS
    val canMarkReady: Boolean get() = currentMarks.goddess == null

    fun marksAt(turn: Int): TurnMarks = marks[turn] ?: TurnMarks()

    fun hasProgress(): Boolean = turn > 1 || marks.isNotEmpty()

    fun nextTurn(): RunState =
        if (turn < Grandmasters.TOTAL_TURNS) copy(turn = turn + 1) else this

    /** Si el turno actual ya tiene ese origen, lo quita; si tiene otro, lo cambia. */
    fun toggleDouble(source: DoubleSource): RunState {
        val current = currentMarks
        val nextSource = if (current.doubleSource == source) null else source
        return withCurrentMarks(current.copy(doubleSource = nextSource))
    }

    /** Si el turno actual ya tiene esa diosa, deshace la activación; si no, la fija y quita "lista". */
    fun toggleGoddess(goddess: Goddess): RunState {
        val current = currentMarks
        val next = if (current.goddess == goddess) {
            current.copy(goddess = null)
        } else {
            current.copy(goddess = goddess, readyUnused = false)
        }
        return withCurrentMarks(next)
    }

    /** Marca o desmarca "lista sin usar" en el turno actual. No permite marcar si ya se activó una diosa. */
    fun toggleReady(): RunState {
        val current = currentMarks
        if (current.goddess != null) return this
        return withCurrentMarks(current.copy(readyUnused = !current.readyUnused))
    }

    /**
     * Sustituye lo marcado en un turno ya alcanzado (edición desde el mapa).
     * Ignora turnos futuros o fuera de rango.
     */
    fun withMarks(turn: Int, marks: TurnMarks): RunState {
        if (turn !in 1..this.turn) return this
        val clean = marks.normalized()
        val updated = this.marks.toMutableMap()
        if (clean.isEmpty) updated.remove(turn) else updated[turn] = clean
        return copy(marks = updated)
    }

    private fun withCurrentMarks(marks: TurnMarks): RunState {
        val clean = marks.normalized()
        val updated = this.marks.toMutableMap()
        if (clean.isEmpty) updated.remove(turn) else updated[turn] = clean
        return copy(marks = updated)
    }

    companion object {
        fun newRun(id: Long, startedAt: Long): RunState =
            RunState(id = id, startedAt = startedAt, turn = 1, marks = emptyMap())
    }
}

data class WaitBlock(val start: Int, val end: Int) {
    val length: Int get() = end - start + 1
}

data class RunStats(
    val elapsedTurns: Int,
    val doubleTurns: Int,
    val doublesBySource: Map<DoubleSource, Int>,
    val doubleShare: Double,
    val goddessActivations: Int,
    val activationsByGoddess: Map<Goddess, Int>,
    val readyUnusedTurns: Int,
    val waitBlocks: List<WaitBlock>,
    val currentWaitStreak: Int,
    val longestWait: Int,
    val waitEpisodes: Int,
)

fun RunState.stats(): RunStats {
    val elapsed = turn.coerceIn(0, Grandmasters.TOTAL_TURNS)
    val doubles = DoubleSource.entries.associateWith { 0 }.toMutableMap()
    val goddesses = Goddess.entries.associateWith { 0 }.toMutableMap()
    val readyTurns = mutableListOf<Int>()
    var doubleTurns = 0
    var activations = 0

    marks.toSortedMap().forEach { (turnNumber, marks) ->
        if (turnNumber !in 1..elapsed) return@forEach
        marks.doubleSource?.let {
            doubleTurns++
            doubles[it] = (doubles[it] ?: 0) + 1
        }
        marks.goddess?.let {
            activations++
            goddesses[it] = (goddesses[it] ?: 0) + 1
        }
        if (marks.readyUnused && marks.goddess == null) readyTurns.add(turnNumber)
    }

    val blocks = mutableListOf<WaitBlock>()
    readyTurns.forEach { t ->
        val last = blocks.lastOrNull()
        if (last != null && t == last.end + 1) {
            blocks[blocks.lastIndex] = last.copy(end = t)
        } else {
            blocks.add(WaitBlock(t, t))
        }
    }

    val currentStreak = blocks.lastOrNull()?.takeIf { it.end == elapsed }?.length ?: 0

    return RunStats(
        elapsedTurns = elapsed,
        doubleTurns = doubleTurns,
        doublesBySource = doubles,
        doubleShare = if (elapsed > 0) doubleTurns.toDouble() / elapsed.toDouble() else 0.0,
        goddessActivations = activations,
        activationsByGoddess = goddesses,
        readyUnusedTurns = readyTurns.size,
        waitBlocks = blocks,
        currentWaitStreak = currentStreak,
        longestWait = blocks.maxOfOrNull { it.length } ?: 0,
        waitEpisodes = blocks.size,
    )
}
