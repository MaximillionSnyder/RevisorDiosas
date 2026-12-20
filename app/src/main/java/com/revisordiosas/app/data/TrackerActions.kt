package com.revisordiosas.app.data

import com.revisordiosas.app.model.DoubleSource
import com.revisordiosas.app.model.Goddess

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
        val before = current.currentMarks.doubleSource
        if (!repo.toggleDouble(source)) return "Primero pulsa Iniciar"
        val after = repo.state.value.current?.currentMarks?.doubleSource
        val turn = repo.state.value.current?.turn ?: current.turn
        return when {
            after == null -> "${source.fullLabel} deshecho"
            before == source -> "${source.fullLabel} deshecho"
            else -> "${after.fullLabel} · turno $turn"
        }
    }

    fun toggleGoddess(repo: TrackerRepository, goddess: Goddess): String {
        val current = repo.state.value.current ?: return "Primero pulsa Iniciar"
        val before = current.currentMarks.goddess
        if (!repo.toggleGoddess(goddess)) return "Primero pulsa Iniciar"
        val after = repo.state.value.current?.currentMarks?.goddess
        val turn = repo.state.value.current?.turn ?: current.turn
        return when {
            after == null -> "${goddess.fullLabel} deshecha"
            before == goddess -> "${goddess.fullLabel} deshecha"
            else -> "${after.fullLabel} activada · turno $turn"
        }
    }

    fun toggleReady(repo: TrackerRepository): String = when (repo.toggleReady()) {
        ReadyResult.NO_RUN -> "Primero pulsa Iniciar"
        ReadyResult.BLOCKED_BY_GODDESS -> "Ya activaste una diosa en este turno"
        ReadyResult.MARKED -> "Lista sin usar · turno ${repo.state.value.current?.turn ?: "?"}"
        ReadyResult.UNMARKED -> "Lista sin usar deshecha"
    }
}
