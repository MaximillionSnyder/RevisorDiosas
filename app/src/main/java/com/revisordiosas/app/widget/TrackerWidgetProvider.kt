package com.revisordiosas.app.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import androidx.core.content.edit
import com.revisordiosas.app.data.TrackerActions
import com.revisordiosas.app.data.TrackerRepository
import com.revisordiosas.app.model.DoubleSource
import com.revisordiosas.app.model.Goddess

/**
 * Widget de inicio: pequeños cuadrados para registrar lo que pasa en el turno
 * actual sin salir del juego. Cada toque es un broadcast a este receptor, que
 * modifica la misma carrera que usa la app y vuelve a pintar el widget.
 */
class TrackerWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        WidgetUpdater.updateAll(context, TrackerRepository.get(context).state.value)
    }

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        if (action !in HANDLED_ACTIONS) {
            super.onReceive(context, intent)
            return
        }
        val appContext = context.applicationContext
        val repo = TrackerRepository.get(appContext)
        if (action != ACTION_START) clearPendingReset(appContext)
        val feedback = when (action) {
            ACTION_START -> handleStart(appContext, repo)
            ACTION_NEXT -> TrackerActions.nextTurn(repo)
            ACTION_DOUBLE_TRAINING -> TrackerActions.toggleDouble(repo, DoubleSource.TRAINING)
            ACTION_DOUBLE_RACE -> TrackerActions.toggleDouble(repo, DoubleSource.RACE)
            ACTION_GODDESS_BLUE -> TrackerActions.toggleGoddess(repo, Goddess.BLUE)
            ACTION_GODDESS_RED -> TrackerActions.toggleGoddess(repo, Goddess.RED)
            ACTION_GODDESS_YELLOW -> TrackerActions.toggleGoddess(repo, Goddess.YELLOW)
            ACTION_READY -> TrackerActions.toggleReady(repo)
            else -> return
        }
        WidgetUpdater.updateAll(appContext, repo.state.value, feedback)
    }

    /**
     * Un toque inicia una carrera si no hay ninguna o si la actual ya terminó.
     * Si hay una carrera en curso, el primer toque pide confirmación con un
     * segundo toque en menos de 5 segundos; así se evita perder una carrera
     * por un toque accidental sin salir del juego.
     */
    private fun handleStart(context: Context, repo: TrackerRepository): String {
        val current = repo.state.value.current
        val now = System.currentTimeMillis()
        return when {
            current == null || !current.hasProgress() -> {
                clearPendingReset(context)
                TrackerActions.startNewRun(repo)
            }

            current.isAtFinal -> {
                clearPendingReset(context)
                val outcome = repo.startNewRun(now)
                if (outcome.archived) "Final guardado · nueva carrera" else "Nueva carrera · turno 1"
            }

            else -> {
                val prefs = context.getSharedPreferences(PENDING_PREFS, Context.MODE_PRIVATE)
                val pendingAt = prefs.getLong(KEY_PENDING_AT, 0L)
                val pendingId = prefs.getLong(KEY_PENDING_RUN_ID, -1L)
                val withinWindow = now - pendingAt in 0..RESTART_WINDOW_MS
                if (pendingId == current.id && withinWindow) {
                    clearPendingReset(context)
                    TrackerActions.startNewRun(repo)
                } else {
                    // Se guarda de forma síncrona para que el segundo toque
                    // funcione aunque el proceso del widget se haya recreado.
                    prefs.edit(commit = true) {
                        putLong(KEY_PENDING_AT, now)
                        putLong(KEY_PENDING_RUN_ID, current.id)
                    }
                    "Toca Iniciar otra vez para reiniciar"
                }
            }
        }
    }

    private fun clearPendingReset(context: Context) {
        val prefs = context.getSharedPreferences(PENDING_PREFS, Context.MODE_PRIVATE)
        if (prefs.contains(KEY_PENDING_AT) || prefs.contains(KEY_PENDING_RUN_ID)) {
            prefs.edit(commit = true) { clear() }
        }
    }

    companion object {
        const val ACTION_START = "com.revisordiosas.app.action.START"
        const val ACTION_NEXT = "com.revisordiosas.app.action.NEXT"
        const val ACTION_DOUBLE_TRAINING = "com.revisordiosas.app.action.DOUBLE_TRAINING"
        const val ACTION_DOUBLE_RACE = "com.revisordiosas.app.action.DOUBLE_RACE"
        const val ACTION_GODDESS_BLUE = "com.revisordiosas.app.action.GODDESS_BLUE"
        const val ACTION_GODDESS_RED = "com.revisordiosas.app.action.GODDESS_RED"
        const val ACTION_GODDESS_YELLOW = "com.revisordiosas.app.action.GODDESS_YELLOW"
        const val ACTION_READY = "com.revisordiosas.app.action.READY"

        val HANDLED_ACTIONS = setOf(
            ACTION_START, ACTION_NEXT, ACTION_DOUBLE_TRAINING, ACTION_DOUBLE_RACE,
            ACTION_GODDESS_BLUE, ACTION_GODDESS_RED, ACTION_GODDESS_YELLOW, ACTION_READY,
        )

        private const val PENDING_PREFS = "revisora_widget_pending"
        private const val KEY_PENDING_AT = "pending_at"
        private const val KEY_PENDING_RUN_ID = "pending_run_id"
        private const val RESTART_WINDOW_MS = 5_000L
    }
}
