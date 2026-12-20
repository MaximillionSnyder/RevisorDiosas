package com.revisordiosas.app.model

/**
 * Datos verificados del escenario Grandmasters (グランドマスターズ) de Umamusume.
 *
 * El escenario dura 78 turnos:
 *  - 3 años de 24 turnos (enero a diciembre): Junior 1–24, Clásico 25–48, Senior 49–72.
 *  - Después de la SWBC (turno 72) hay 5 turnos extra de entrenamiento (73–77).
 *  - El turno 78 es la carrera final de Grandmasters.
 *
 * Los fragmentos de conocimiento (los "rombos") empiezan a caer en el turno 3.
 * Make Debut es el turno 12 (junio, 2.ª mitad).
 */
object Grandmasters {
    const val TOTAL_TURNS = 78
    const val JUNIOR_END = 24
    const val CLASSIC_END = 48
    const val SENIOR_END = 72
    const val EXTRA_FIRST_TURN = 73
    const val EXTRA_LAST_TURN = 77
    const val DEBUT_TURN = 12
    const val FRAGMENTS_START_TURN = 3
    const val FRAGMENTS_PER_WISDOM = 8

    val SUMMER_CAMPS: List<IntRange> = listOf(37..40, 61..64)

    fun yearFor(turn: Int): CareerYear = when {
        turn <= JUNIOR_END -> CareerYear.JUNIOR
        turn <= CLASSIC_END -> CareerYear.CLASSIC
        turn <= SENIOR_END -> CareerYear.SENIOR
        else -> CareerYear.FINAL
    }

    fun monthLabel(turn: Int): String? {
        if (turn !in 1..SENIOR_END) return null
        val index = (turn - 1) % 24
        return MONTHS[index / 2]
    }

    fun halfLabel(turn: Int): String? {
        if (turn !in 1..SENIOR_END) return null
        return if (((turn - 1) % 24) % 2 == 0) "1.ª mitad" else "2.ª mitad"
    }

    /** "Enero · 1.ª mitad" para turnos 1–72; null para los turnos extra y la final. */
    fun calendarLabel(turn: Int): String? {
        val month = monthLabel(turn) ?: return null
        val half = halfLabel(turn) ?: return null
        return "$month · $half"
    }

    fun dateLine(turn: Int): String {
        val calendar = calendarLabel(turn)
        return when {
            calendar != null -> "${yearFor(turn).label} · $calendar"
            turn in EXTRA_FIRST_TURN..EXTRA_LAST_TURN -> "Recta final · turno extra ${turn - SENIOR_END} de 5"
            else -> "Final de Grandmasters"
        }
    }

    fun phaseLabel(turn: Int): String = when {
        turn == DEBUT_TURN -> "Junior · Make Debut"
        turn == JUNIOR_END -> "Junior · GUR"
        turn in SUMMER_CAMPS[0] -> "Clásico · Campamento de verano"
        turn == CLASSIC_END -> "Clásico · WBC"
        turn in SUMMER_CAMPS[1] -> "Senior · Campamento de verano"
        turn == SENIOR_END -> "Senior · SWBC"
        turn in EXTRA_FIRST_TURN..EXTRA_LAST_TURN -> "Recta final · turno extra ${turn - SENIOR_END} de 5"
        turn >= TOTAL_TURNS -> "Final de Grandmasters"
        else -> {
            val cal = calendarLabel(turn)
            if (cal != null) "${yearFor(turn).label} · $cal" else yearFor(turn).label
        }
    }

    fun isSummerCamp(turn: Int): Boolean = SUMMER_CAMPS.any { turn in it }

    fun summerCampFor(turn: Int): IntRange? = SUMMER_CAMPS.firstOrNull { turn in it }

    /** Nombre del hito que se celebra exactamente en este turno, si lo hay. */
    fun todayTitle(turn: Int): String? = when (turn) {
        DEBUT_TURN -> "Make Debut"
        JUNIOR_END -> "GUR"
        in SUMMER_CAMPS[0], in SUMMER_CAMPS[1] -> "Campamento de verano"
        CLASSIC_END -> "WBC"
        SENIOR_END -> "SWBC"
        EXTRA_LAST_TURN -> "Elección de diosa"
        TOTAL_TURNS -> "Final de Grandmasters"
        else -> null
    }

    fun todayDetail(turn: Int): String? = when {
        turn in SUMMER_CAMPS[0] -> "Campamento de verano de Clásico: turnos 37–40."
        turn in SUMMER_CAMPS[1] -> "Campamento de verano de Senior: turnos 61–64."
        else -> MILESTONES.firstOrNull { it.turn == turn }?.detail
    }

    /** Siguiente hito estrictamente posterior al turno actual. */
    fun nextMilestone(turn: Int): Milestone? = MILESTONES.firstOrNull { it.turn > turn }

    /** Hito actual o siguiente, para la tarjeta principal. */
    fun focusText(turn: Int): String {
        val today = todayTitle(turn)
        if (today != null) return "Hoy · $today"
        val next = nextMilestone(turn) ?: return "Carrera completada"
        val remaining = next.turn - turn
        val unit = if (remaining == 1) "turno" else "turnos"
        return "Próximo · ${next.title} · turno ${next.turn} (en $remaining $unit)"
    }

    fun specialRace(turn: Int): String? = when (turn) {
        JUNIOR_END -> "GUR (Grow Up Race)"
        CLASSIC_END -> "WBC (World Breeders' Cup)"
        SENIOR_END -> "SWBC (Super World Breeders' Cup)"
        TOTAL_TURNS -> "Final de Grandmasters"
        else -> null
    }

    private val MONTHS = listOf(
        "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
        "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre",
    )
}

enum class CareerYear(val label: String, val range: IntRange) {
    JUNIOR("Junior", 1..24),
    CLASSIC("Clásico", 25..48),
    SENIOR("Senior", 49..72),
    FINAL("Final", 73..78),
}

data class Milestone(val turn: Int, val title: String, val detail: String)

val MILESTONES: List<Milestone> = listOf(
    Milestone(12, "Make Debut", "Primera carrera objetivo de todas las umas. Los fragmentos ya empiezan en el turno 3."),
    Milestone(24, "GUR", "Grow Up Race: carrera especial que se celebra al terminar el turno 24."),
    Milestone(37, "Campamento de verano", "Turnos 37–40: cuatro turnos de campamento en Clásico."),
    Milestone(48, "WBC", "World Breeders' Cup: carrera especial al terminar el turno 48."),
    Milestone(61, "Campamento de verano", "Turnos 61–64: cuatro turnos de campamento en Senior."),
    Milestone(72, "SWBC", "Super World Breeders' Cup: carrera especial al terminar el turno 72."),
    Milestone(77, "Elección de diosa", "Un turno antes de la final eliges a una diosa y recibes la pista de su skill."),
    Milestone(78, "Final de Grandmasters", "La carrera final contra las tres diosas."),
)
