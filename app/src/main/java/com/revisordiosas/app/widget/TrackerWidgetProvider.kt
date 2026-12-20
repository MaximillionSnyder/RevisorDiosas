package com.revisordiosas.app.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import com.revisordiosas.app.data.StartConfirmation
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
        if (action != ACTION_START) StartConfirmation.clear(appContext)
        val feedback = when (action) {
            ACTION_START -> StartConfirmation.request(appContext, repo).feedback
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

    }
}
