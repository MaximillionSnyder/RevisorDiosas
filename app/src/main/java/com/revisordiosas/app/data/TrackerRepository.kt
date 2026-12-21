package com.revisordiosas.app.data

import android.content.Context
import androidx.core.content.edit
import com.revisordiosas.app.model.RunCodec
import com.revisordiosas.app.model.RunState
import com.revisordiosas.app.model.TurnMarks
import com.revisordiosas.app.model.firstRuleViolation
import com.revisordiosas.app.model.normalizedToFragmentRules
import com.revisordiosas.app.widget.WidgetUpdater
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Estado completo de la app: carrera en curso (si la hay) e historial de carreras guardadas. */
data class AppState(
    val current: RunState? = null,
    val history: List<RunState> = emptyList(),
)

data class StartOutcome(
    val archived: Boolean,
    val previousTurn: Int?,
)

enum class NextResult { ADVANCED, AT_FINAL, NO_RUN }

/**
 * Única fuente de verdad para la app y el widget.
 *
 * La app y el widget comparten proceso, así que ambos leen y escriben el mismo
 * singleton. Cada cambio se persiste en SharedPreferences (con `commit` para
 * que un toque del widget no se pierda si el proceso muere justo después) y se
 * publica en [state]; además se refresca el widget.
 */
class TrackerRepository private constructor(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val _state = MutableStateFlow(load())
    val state: StateFlow<AppState> = _state.asStateFlow()

    /** Inicia una carrera nueva. La actual, si tiene progreso, se guarda en el historial. */
    @Synchronized
    fun startNewRun(now: Long = System.currentTimeMillis()): StartOutcome {
        val previous = _state.value
        val previousRun = previous.current
        val archived = previousRun?.takeIf { it.hasProgress() }
        val history = (listOfNotNull(archived) + previous.history).take(MAX_HISTORY)
        val highestId = maxOf(
            now,
            previousRun?.id ?: 0L,
            history.maxOfOrNull { it.id } ?: 0L,
        )
        val newRun = RunState.newRun(id = highestId + 1L, startedAt = now)
        publish(newRun, history)
        return StartOutcome(archived = archived != null, previousTurn = previousRun?.turn)
    }

    @Synchronized
    fun nextTurn(): NextResult {
        val current = _state.value.current ?: return NextResult.NO_RUN
        if (current.isAtFinal) return NextResult.AT_FINAL
        publish(current.nextTurn(), _state.value.history)
        return NextResult.ADVANCED
    }

    @Synchronized
    fun toggleDouble(source: com.revisordiosas.app.model.DoubleSource): Boolean {
        val current = _state.value.current ?: return false
        publish(current.toggleDouble(source), _state.value.history)
        return true
    }

    @Synchronized
    fun toggleGoddess(goddess: com.revisordiosas.app.model.Goddess): Boolean {
        val current = _state.value.current ?: return false
        publish(current.toggleGoddess(goddess), _state.value.history)
        return true
    }

    /**
     * Reemplaza lo marcado en un turno ya alcanzado (edición desde el mapa).
     * Devuelve false si el cambio incumple las reglas de rombos en ese turno o
     * en alguno posterior.
     */
    @Synchronized
    fun setMarks(turn: Int, marks: TurnMarks): Boolean {
        val state = _state.value
        val current = state.current ?: return false
        if (turn !in 1..current.turn) return false
        val candidate = current.replaceMarks(turn, marks)
        if (candidate.firstRuleViolation() != null) return false
        publish(candidate, state.history)
        return true
    }

    @Synchronized
    fun clearHistory() {
        publish(_state.value.current, emptyList())
    }

    private fun publish(current: RunState?, history: List<RunState>) {
        // commit síncrono a propósito: un toque del widget debe quedar en disco
        // aunque el proceso muera justo después de onReceive.
        prefs.edit(commit = true) {
            putString(KEY_CURRENT, current?.let(RunCodec::encode).orEmpty())
            putString(KEY_HISTORY, RunCodec.encodeList(history))
        }
        _state.value = AppState(current = current, history = history)
        WidgetUpdater.updateAll(appContext, _state.value)
    }

    private fun load(): AppState {
        val rawCurrent = runCatching {
            RunCodec.decode(prefs.getString(KEY_CURRENT, null))
        }.getOrNull()
        val rawHistory = runCatching {
            RunCodec.decodeList(prefs.getString(KEY_HISTORY, null))
        }.getOrDefault(emptyList())
        // Migración de carreras guardadas con reglas antiguas (v1.0.0): se
        // conservan solo x2 y activaciones válidas y se recalculan las esperas.
        val current = rawCurrent?.normalizedToFragmentRules()
        val history = rawHistory.map { it.normalizedToFragmentRules() }
        if (current != rawCurrent || history != rawHistory) {
            prefs.edit(commit = true) {
                putString(KEY_CURRENT, current?.let(RunCodec::encode).orEmpty())
                putString(KEY_HISTORY, RunCodec.encodeList(history))
            }
        }
        return AppState(current = current, history = history)
    }

    companion object {
        private const val PREFS_NAME = "revisora_diosas"
        private const val KEY_CURRENT = "current_run"
        private const val KEY_HISTORY = "history_runs"
        private const val MAX_HISTORY = 50

        @Volatile
        private var instance: TrackerRepository? = null

        fun get(context: Context): TrackerRepository =
            instance ?: synchronized(this) {
                instance ?: TrackerRepository(context.applicationContext).also { instance = it }
            }
    }
}
