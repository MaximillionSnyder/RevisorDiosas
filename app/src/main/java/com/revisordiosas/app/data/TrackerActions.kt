package com.revisordiosas.app.data

import com.revisordiosas.app.model.DoubleSource
import com.revisordiosas.app.model.Goddess
import com.revisordiosas.app.model.Grandmasters
import com.revisordiosas.app.model.autoAdvanceAfterMark
import com.revisordiosas.app.model.currentFragments

/**
 * Acciones de registro compartidas por la app y el widget. Devuelven el texto
 * corto que se muestra como confirmación (toast en la app, cabecera del widget).
 */
object TrackerActions {

    /** Inicia una carrera nueva (archiva la anterior si tiene progreso). */
    fun startNewRun(repo: TrackerRepository): String {
        val outcome = repo.startNewRun()
        return if (outcome.archived) "Carrera guardada · nueva · turno 1" else "Nueva carrera · turno 1"
    }

    fun nextTurn(repo: TrackerRepository): String = when (repo.nextTurn()) {
        NextResult.NO_RUN -> "Primero pulsa Iniciar"
        NextResult.AT_FINAL -> "Ya estás en el turno final (78)"
        NextResult.ADVANCED -> "Turno ${repo.state.value.current?.turn ?: "?"} de 78"
    }

    fun toggleDouble(repo: TrackerRepository, source: DoubleSource): String {
        val current = repo.state.value.current ?: return "Primero pulsa Iniciar"
        val info = current.currentFragments()
        val before = current.currentMarks.doubleSource
        val wanted = if (before == source) null else source
        if (wanted != null && !info.canDouble) {
            return when {
                current.turn < Grandmasters.FRAGMENTS_START_TURN -> "Los rombos empiezan en el turno 3"
                info.fullAtStart && info.activation -> "Activada: este turno no suma rombos"
                info.fullAtStart -> "Rombos llenos: activa o espera"
                else -> "Con 7 rombos ya no salen dobles"
            }
        }
        val hadGoddess = current.currentMarks.goddess
        repo.toggleDouble(source)
        val afterState = repo.state.value.current ?: current
        val afterMarks = afterState.currentMarks
        val afterInfo = afterState.currentFragments()
        if (afterMarks.doubleSource == null && before == source) {
            return when {
                hadGoddess != null && afterMarks.goddess == null -> "x2 deshecho · activación quitada"
                else -> "${source.fullLabel} deshecho"
            }
        }
        val label = afterMarks.doubleSource?.fullLabel ?: source.fullLabel
        val pendingActivation = afterInfo.canActivate && !afterInfo.activation
        if (pendingActivation) {
            return if (afterState.isAtFinal) {
                "$label · 8/8 · activa diosa o Iniciar"
            } else {
                "$label · 8/8 · activa diosa o +1"
            }
        }
        val finalTurn = advanceIfNeeded(repo, afterState)
        return "$label · turno $finalTurn"
    }

    fun toggleGoddess(repo: TrackerRepository, goddess: Goddess): String {
        val current = repo.state.value.current ?: return "Primero pulsa Iniciar"
        val info = current.currentFragments()
        val before = current.currentMarks.goddess
        val deselect = before == goddess
        if (!deselect && !info.canActivate) {
            return when {
                current.turn < Grandmasters.FRAGMENTS_START_TURN -> "Los rombos empiezan en el turno 3"
                info.before == 6 && info.canDouble -> "Marca x2: con 6 rombos se llena"
                else -> "Aún no hay 8 rombos (${info.after}/8)"
            }
        }
        repo.toggleGoddess(goddess)
        val afterState = repo.state.value.current ?: current
        val after = afterState.currentMarks.goddess
        if (after == null) return "${goddess.fullLabel} deshecha"
        val finalTurn = advanceIfNeeded(repo, afterState)
        return "${after.fullLabel} activada · turno $finalTurn"
    }

    /**
     * Marcar una opción normalmente avanza sola al siguiente turno. Devuelve
     * el turno en el que queda la carrera (el mismo si era la final, o si el
     * x2 llenó la sabiduría y queda una diosa opcional por elegir).
     */
    private fun advanceIfNeeded(repo: TrackerRepository, afterState: com.revisordiosas.app.model.RunState): Int {
        val auto = afterState.autoAdvanceAfterMark()
        if (auto.turn > afterState.turn) {
            repo.nextTurn()
        }
        return repo.state.value.current?.turn ?: afterState.turn
    }

    /**
     * «Lista sin usar» es automático: este texto solo informa del estado al
     * pulsar el cuadrado; no modifica la carrera.
     */
    fun readyInfo(repo: TrackerRepository): String {
        val current = repo.state.value.current ?: return "Primero pulsa Iniciar"
        val info = current.currentFragments()
        return when {
            info.activation -> "Sabiduría activada en este turno"
            info.waiting -> "Automático: se cuenta sola"
            info.after >= Grandmasters.FRAGMENTS_PER_WISDOM -> "Se llena al final de este turno"
            else -> "Aún no hay 8 rombos (${info.after}/8)"
        }
    }
}
