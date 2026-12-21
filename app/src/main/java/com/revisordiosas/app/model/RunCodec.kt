package com.revisordiosas.app.model

/**
 * Códec de texto plano para guardar carreras en SharedPreferences sin añadir
 * dependencias de JSON. El formato sólo contiene números y códigos controlados:
 *
 * ```
 * #run|id|startedAt|turn
 * 12|E|RO|0
 * 14|C||0
 * ```
 *
 * Cada línea de evento es `turno|códigoDoble|códigoDiosa|0`. El cuarto campo
 * se conserva por compatibilidad con la v1.0.0 (allí era la marca manual de
 * «lista sin usar»); ahora se ignora y las esperas se calculan solas. Varias
 * carreras se concatenan; cada cabecera `#run|` empieza una nueva. Es tolerante
 * a datos corruptos y normaliza las marcas con las reglas de rombos actuales.
 */
object RunCodec {
    private const val HEADER = "#run"
    private const val HEADER_PREFIX = "$HEADER|"

    fun encode(run: RunState): String {
        val safe = run.normalizedToFragmentRules()
        val sb = StringBuilder()
        sb.append(HEADER).append('|')
            .append(safe.id).append('|')
            .append(safe.startedAt).append('|')
            .append(safe.turn)
        safe.marks.toSortedMap().forEach { (turn, marks) ->
            if (turn in 1..safe.turn && !marks.isEmpty) {
                sb.append('\n')
                    .append(turn).append('|')
                    .append(marks.doubleSource?.code.orEmpty()).append('|')
                    .append(marks.goddess?.code.orEmpty()).append("|0")
            }
        }
        return sb.toString()
    }

    fun decode(text: String?): RunState? {
        if (text.isNullOrBlank()) return null
        return decodeList(text).firstOrNull()
    }

    fun encodeList(runs: List<RunState>): String =
        runs.joinToString(separator = "\n") { encode(it) }

    fun decodeList(text: String?): List<RunState> {
        if (text.isNullOrBlank()) return emptyList()
        val result = mutableListOf<RunState>()
        var header: String? = null
        val eventLines = mutableListOf<String>()

        fun flush() {
            val h = header ?: return
            decodeBlock(h, eventLines)?.let { result.add(it) }
            header = null
            eventLines.clear()
        }

        text.lineSequence().forEach { raw ->
            val line = raw.trim()
            if (line.isEmpty()) return@forEach
            if (line.startsWith(HEADER_PREFIX)) {
                flush()
                header = line
            } else if (header != null) {
                eventLines.add(line)
            }
        }
        flush()
        return result
    }

    private fun decodeBlock(header: String, eventLines: List<String>): RunState? {
        val parts = header.split('|')
        if (parts.size != 4 || parts[0] != HEADER) return null
        val id = parts[1].toLongOrNull() ?: return null
        val startedAt = parts[2].toLongOrNull() ?: return null
        val turn = parts[3].toIntOrNull() ?: return null
        if (id < 0 || startedAt < 0 || turn !in 1..Grandmasters.TOTAL_TURNS) return null

        val base = RunState(id = id, startedAt = startedAt, turn = turn)
        var result = base
        eventLines.forEach { line ->
            val fields = line.split('|')
            if (fields.size != 3 && fields.size != 4) return@forEach
            val eventTurn = fields[0].toIntOrNull() ?: return@forEach
            if (eventTurn !in 1..turn) return@forEach
            val double = DoubleSource.fromCode(fields[1].ifEmpty { null })
            val goddess = Goddess.fromCode(fields[2].ifEmpty { null })
            val marks = TurnMarks(doubleSource = double, goddess = goddess)
            if (!marks.isEmpty) result = result.replaceMarks(eventTurn, marks)
        }
        return result.normalizedToFragmentRules()
    }
}
