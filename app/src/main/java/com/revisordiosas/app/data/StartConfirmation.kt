package com.revisordiosas.app.data

import android.content.Context
import androidx.core.content.edit

/**
 * Lógica compartida del botón Iniciar (widget de inicio y widget flotante):
 *  - sin carrera, con una carrera vacía o tras la final: empieza directo;
 *  - con una carrera en curso: el primer toque pide confirmación y el segundo
 *    toque dentro de 5 segundos archiva la anterior y empieza en el turno 1.
 */
object StartConfirmation {
    data class Result(val feedback: String, val needsConfirmation: Boolean)

    fun request(
        context: Context,
        repo: TrackerRepository,
        now: Long = System.currentTimeMillis(),
    ): Result {
        val current = repo.state.value.current
        return when {
            current == null || !current.hasProgress() -> {
                clear(context)
                Result(TrackerActions.startNewRun(repo), needsConfirmation = false)
            }

            current.isAtFinal -> {
                clear(context)
                val outcome = repo.startNewRun(now)
                val message = if (outcome.archived) "Final guardado · nueva carrera" else "Nueva carrera · turno 1"
                Result(message, needsConfirmation = false)
            }

            else -> {
                val prefs = context.getSharedPreferences(PENDING_PREFS, Context.MODE_PRIVATE)
                val pendingAt = prefs.getLong(KEY_PENDING_AT, 0L)
                val pendingId = prefs.getLong(KEY_PENDING_RUN_ID, -1L)
                val withinWindow = now - pendingAt in 0..RESTART_WINDOW_MS
                if (pendingId == current.id && withinWindow) {
                    clear(context)
                    Result(TrackerActions.startNewRun(repo), needsConfirmation = false)
                } else {
                    // Se guarda de forma síncrona para que el segundo toque
                    // funcione aunque el proceso se haya recreado.
                    prefs.edit(commit = true) {
                        putLong(KEY_PENDING_AT, now)
                        putLong(KEY_PENDING_RUN_ID, current.id)
                    }
                    Result("Toca Iniciar otra vez para reiniciar", needsConfirmation = true)
                }
            }
        }
    }

    fun clear(context: Context) {
        val prefs = context.getSharedPreferences(PENDING_PREFS, Context.MODE_PRIVATE)
        if (prefs.contains(KEY_PENDING_AT) || prefs.contains(KEY_PENDING_RUN_ID)) {
            prefs.edit(commit = true) { clear() }
        }
    }

    private const val PENDING_PREFS = "revisora_widget_pending"
    private const val KEY_PENDING_AT = "pending_at"
    private const val KEY_PENDING_RUN_ID = "pending_run_id"
    private const val RESTART_WINDOW_MS = 5_000L
}
