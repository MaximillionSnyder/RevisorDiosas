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

/**
 * Lo que puede estar marcado manualmente en un turno: como máximo un x2 y una
 * diosa activada. «Lista sin usar» ya no se marca: se deduce de los rombos.
 */
data class TurnMarks(
    val doubleSource: DoubleSource? = null,
    val goddess: Goddess? = null,
) {
    val isEmpty: Boolean get() = doubleSource == null && goddess == null
}

/**
 * Una carrera de Grandmasters en curso o archivada.
 *
 * [turn] es el turno actual (1..78) y [marks] guarda, por número de turno, lo
 * registrado a mano: un x2 como máximo y una diosa como máximo. Los turnos
 * siempre avanzan de uno en uno; no se puede saltar. Los rombos, las
 * activaciones válidas y los turnos de «lista sin usar» se calculan con
 * [fragmentTimeline] y las reglas de [FragmentRules.kt].
 */
data class RunState(
    val id: Long,
    val startedAt: Long,
    val turn: Int = 1,
    val marks: Map<Int, TurnMarks> = emptyMap(),
) {
    val currentMarks: TurnMarks get() = marks[turn] ?: TurnMarks()
    val isAtFinal: Boolean get() = turn >= Grandmasters.TOTAL_TURNS

    fun marksAt(turn: Int): TurnMarks = marks[turn] ?: TurnMarks()

    fun hasProgress(): Boolean = turn > 1 || marks.isNotEmpty()

    fun nextTurn(): RunState =
        if (turn < Grandmasters.TOTAL_TURNS) copy(turn = turn + 1) else this

    /**
     * Marca, cambia o quita el x2 del turno actual. Se bloquea si las reglas
     * de rombos no permiten doble (turnos 1–2, 7 rombos o sabiduría llena).
     * Si al quitar el x2 una diosa marcada en el mismo turno deja de ser
     * activable, la activación también se quita para mantener la carrera válida.
     */
    fun toggleDouble(source: DoubleSource): RunState {
        val current = currentMarks
        val nextSource = if (current.doubleSource == source) null else source
        if (nextSource != null && !currentFragments().canDouble) return this
        var next = current.copy(doubleSource = nextSource)
        if (next.goddess != null && !withCurrentMarks(next).currentFragments().activation) {
            next = next.copy(goddess = null)
        }
        return withCurrentMarks(next)
    }

    /**
     * Marca, cambia o quita la diosa activada en el turno actual. Solo se
     * permite si la sabiduría está llena o se llena con la acción de este turno.
     */
    fun toggleGoddess(goddess: Goddess): RunState {
        val current = currentMarks
        val deselect = current.goddess == goddess
        if (!deselect && !currentFragments().canActivate) return this
        val next = if (deselect) current.copy(goddess = null) else current.copy(goddess = goddess)
        return withCurrentMarks(next)
    }

    /** Reemplaza las marcas de un turno alcanzado sin validar (para el diálogo). */
    fun replaceMarks(turn: Int, marks: TurnMarks): RunState {
        if (turn !in 1..this.turn) return this
        val updated = this.marks.toMutableMap()
        if (marks.isEmpty) updated.remove(turn) else updated[turn] = marks
        return copy(marks = updated)
    }

    /**
     * Sustituye lo marcado en un turno ya alcanzado (edición desde el mapa).
     * Devuelve la carrera sin cambios si el resultado incumple las reglas de
     * rombos en ese turno o en cualquier turno posterior.
     */
    fun withMarks(turn: Int, marks: TurnMarks): RunState {
        if (turn !in 1..this.turn) return this
        val candidate = replaceMarks(turn, marks)
        return if (candidate.firstRuleViolation() == null) candidate else this
    }

    private fun withCurrentMarks(marks: TurnMarks): RunState {
        val updated = this.marks.toMutableMap()
        if (marks.isEmpty) updated.remove(turn) else updated[turn] = marks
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
    /** Turnos en que la sabiduría estaba llena al empezar y no se activó (automático). */
    val readyUnusedTurns: Int,
    val waitBlocks: List<WaitBlock>,
    val currentWaitStreak: Int,
    val longestWait: Int,
    val waitEpisodes: Int,
)

fun RunState.stats(): RunStats {
    val elapsed = turn.coerceIn(0, Grandmasters.TOTAL_TURNS)
    val timeline = fragmentTimeline()
    val doubles = DoubleSource.entries.associateWith { 0 }.toMutableMap()
    val goddesses = Goddess.entries.associateWith { 0 }.toMutableMap()
    var doubleTurns = 0
    var activations = 0

    timeline.forEach { info ->
        if (info.turn > elapsed) return@forEach
        val marks = marks[info.turn] ?: return@forEach
        // Solo cuentan las marcas que son válidas según las reglas de rombos.
        if (info.double) {
            marks.doubleSource?.let {
                doubleTurns++
                doubles[it] = (doubles[it] ?: 0) + 1
            }
        }
        if (info.activation) {
            marks.goddess?.let {
                activations++
                goddesses[it] = (goddesses[it] ?: 0) + 1
            }
        }
    }

    val readyTurns = timeline
        .filter { it.turn <= elapsed && it.waiting }
        .map { it.turn }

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
