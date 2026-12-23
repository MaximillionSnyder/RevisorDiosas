package com.revisordiosas.app.model

/**
 * Reglas de los rombos (fragmentos de conocimiento) de Grandmasters, aplicadas
 * turno a turno:
 *
 *  - A partir del turno 3, cada acción da 1 rombo.
 *  - Un x2 (carrera objetivo, amistad, etc.) da 2 rombos; por tanto suma 1
 *    rombo extra. Con 7 rombos ya no salen dobles y con 8 no sale ninguno.
 *  - Al llegar a 8 se forma la sabiduría. Se puede activar en ese mismo turno
 *    (si la acción la llenó) o en cualquier turno posterior.
 *  - Al activar una diosa se consumen los 8 rombos y ese turno ya no suma
 *    rombos; el siguiente turno empieza de 0.
 *  - Si la sabiduría está llena al empezar el turno y no se activa, el turno
 *    cuenta automáticamente como «lista sin usar».
 *
 * El color de la sabiduría no se calcula: depende de los colores de los
 * fragmentos (con el 1.º y el 5.º pesando más) y el jugador lo indica al
 * activar la diosa.
 */
data class TurnFragments(
    val turn: Int,
    /** Rombos al empezar el turno (0..8). */
    val before: Int,
    val fullAtStart: Boolean,
    /** ¿Se puede marcar x2 en este turno con las reglas del escenario? */
    val canDouble: Boolean,
    /** ¿El turno tiene realmente un x2 válido marcado? */
    val double: Boolean,
    /** ¿La sabiduría está o queda llena con lo marcado en este turno? */
    val canActivate: Boolean,
    /** ¿El turno tiene una activación de diosa válida? */
    val activation: Boolean,
    /** Rombos ganados en la acción de este turno (0, 1 o 2). */
    val gain: Int,
    /** Rombos al terminar el turno (0..8). */
    val after: Int,
    /** Sabiduría llena al empezar el turno y sin activar: lista sin usar. */
    val waiting: Boolean,
)

/** Analiza todos los turnos alcanzados de la carrera con las reglas de rombos. */
fun RunState.fragmentTimeline(): List<TurnFragments> {
    val result = ArrayList<TurnFragments>(turn)
    var carried = 0
    for (t in 1..turn) {
        val marks = marks[t] ?: TurnMarks()
        val fullAtStart = carried >= Grandmasters.FRAGMENTS_PER_WISDOM
        val canDouble = t >= Grandmasters.FRAGMENTS_START_TURN &&
            carried <= Grandmasters.FRAGMENTS_PER_WISDOM - 2
        val double = marks.doubleSource != null && canDouble
        val base = if (t >= Grandmasters.FRAGMENTS_START_TURN) 1 else 0
        val potential = if (fullAtStart) 0 else base + if (double) 1 else 0
        val canActivate = fullAtStart ||
            (potential > 0 && carried + potential >= Grandmasters.FRAGMENTS_PER_WISDOM)
        val activation = marks.goddess != null && canActivate
        val gain: Int
        val after: Int
        when {
            fullAtStart && activation -> {
                // Se absorbe la sabiduría al empezar el turno: no se ganan
                // rombos hasta el turno siguiente.
                gain = 0
                after = 0
            }

            fullAtStart -> {
                gain = 0
                after = carried
            }

            activation -> {
                // La acción de este turno llenó la barra y se absorbe en el
                // mismo turno.
                gain = potential
                after = 0
            }

            else -> {
                gain = potential
                after = (carried + potential).coerceAtMost(Grandmasters.FRAGMENTS_PER_WISDOM)
            }
        }
        result += TurnFragments(
            turn = t,
            before = carried,
            fullAtStart = fullAtStart,
            canDouble = canDouble,
            double = double,
            canActivate = canActivate,
            activation = activation,
            gain = gain,
            after = after,
            waiting = fullAtStart && !activation,
        )
        carried = after
    }
    return result
}

/** Estado de rombos del turno actual (incluye lo marcado en el turno). */
fun RunState.currentFragments(): TurnFragments = fragmentTimeline().last()

/**
 * Decide si la carrera debe avanzar sola al siguiente turno después de marcar
 * una opción (x2 o diosa) con éxito:
 *
 *  - avanza si la marca completó la decisión del turno;
 *  - NO avanza si el x2 acaba de llenar la sabiduría y todavía se puede
 *    activar una diosa en este mismo turno (así se conserva el combo
 *    x2 + diosa cuando se empieza con 6 rombos); en ese caso el usuario
 *    elige una diosa o pulsa Turno +1 para dejarla esperando;
 *  - en el turno final (78) no hay siguiente turno.
 */
fun RunState.autoAdvanceAfterMark(): RunState {
    if (isAtFinal) return this
    val info = currentFragments()
    val pendingActivation = info.canActivate && !info.activation
    return if (pendingActivation) this else nextTurn()
}

/** Rombos con los que se empieza un turno (0..8). */
fun RunState.fragmentsBefore(turn: Int): Int {
    if (turn <= 1) return 0
    val timeline = fragmentTimeline()
    return timeline.getOrNull(turn - 2)?.after ?: 0
}

/** Turnos en que la sabiduría estuvo llena al empezar y no se activó. */
fun RunState.waitingTurns(): List<Int> = fragmentTimeline().filter { it.waiting }.map { it.turn }

/**
 * Primera regla incumplida por las marcas guardadas, o null si todo es válido.
 * Sirve para validar ediciones desde el mapa.
 */
fun RunState.firstRuleViolation(): String? {
    val timeline = fragmentTimeline()
    for (info in timeline) {
        val m = marks[info.turn] ?: continue
        if (m.doubleSource != null && !info.double) {
            return when {
                info.turn < Grandmasters.FRAGMENTS_START_TURN ->
                    "En el turno ${info.turn} todavía no caen rombos: no puede haber x2."
                info.fullAtStart ->
                    "En el turno ${info.turn} la sabiduría ya estaba llena: no puede haber x2."
                else ->
                    "En el turno ${info.turn} había ${info.before} rombos: ya no salen dobles."
            }
        }
        if (m.goddess != null && !info.activation) {
            return "En el turno ${info.turn} no se llena la sabiduría (${info.before}/8): no se puede activar una diosa."
        }
    }
    return null
}

/**
 * Migra una carrera guardada con reglas antiguas (o editada a mano) a las
 * reglas de rombos: conserva solo los x2 y las activaciones válidas y elimina
 * las marcas manuales de «lista sin usar», que ahora se calculan solas.
 */
fun RunState.normalizedToFragmentRules(): RunState {
    var carried = 0
    val rebuilt = sortedMapOf<Int, TurnMarks>()
    for (t in 1..turn) {
        val raw = marks[t] ?: TurnMarks()
        val fullAtStart = carried >= Grandmasters.FRAGMENTS_PER_WISDOM
        val canDouble = t >= Grandmasters.FRAGMENTS_START_TURN &&
            carried <= Grandmasters.FRAGMENTS_PER_WISDOM - 2
        val double = raw.doubleSource?.takeIf { canDouble }
        val base = if (t >= Grandmasters.FRAGMENTS_START_TURN) 1 else 0
        val potential = if (fullAtStart) 0 else base + if (double != null) 1 else 0
        val canActivate = fullAtStart ||
            (potential > 0 && carried + potential >= Grandmasters.FRAGMENTS_PER_WISDOM)
        val goddess = raw.goddess?.takeIf { canActivate }
        val after = when {
            fullAtStart && goddess != null -> 0
            fullAtStart -> carried
            goddess != null -> 0
            else -> (carried + potential).coerceAtMost(Grandmasters.FRAGMENTS_PER_WISDOM)
        }
        if (double != null || goddess != null) {
            rebuilt[t] = TurnMarks(doubleSource = double, goddess = goddess)
        }
        carried = after
    }
    return copy(marks = rebuilt)
}
