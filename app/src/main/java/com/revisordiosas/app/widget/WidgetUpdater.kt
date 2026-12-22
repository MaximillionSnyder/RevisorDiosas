package com.revisordiosas.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.widget.RemoteViews
import androidx.core.content.ContextCompat
import com.revisordiosas.app.MainActivity
import com.revisordiosas.app.R
import com.revisordiosas.app.data.AppState
import com.revisordiosas.app.data.TrackerRepository
import com.revisordiosas.app.model.DoubleSource
import com.revisordiosas.app.model.Goddess
import com.revisordiosas.app.model.Grandmasters
import com.revisordiosas.app.model.RunState
import com.revisordiosas.app.model.currentFragments
import com.revisordiosas.app.model.stats

/** Construye y publica el RemoteViews del widget con el estado actual. */
object WidgetUpdater {
    fun updateAll(
        context: Context,
        state: AppState = TrackerRepository.get(context).state.value,
        feedback: String? = null,
    ) {
        val appContext = context.applicationContext
        val manager = AppWidgetManager.getInstance(appContext)
        val ids = manager.getAppWidgetIds(ComponentName(appContext, TrackerWidgetProvider::class.java))
        if (ids.isEmpty()) return
        val views = buildViews(appContext, state, feedback)
        ids.forEach { id -> manager.updateAppWidget(id, views) }
    }

    /**
     * Vista previa que usa el smoke test de CI (solo en builds debug) para
     * inflar exactamente el mismo RemoteViews del widget. No la usa la app
     * release.
     */
    fun buildPreview(context: Context, state: AppState, feedback: String? = null): RemoteViews =
        buildViews(context.applicationContext, state, feedback)

    private fun buildViews(context: Context, state: AppState, feedback: String?): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_layout)
        val current = state.current
        val colors = WidgetColors(context)

        views.setTextViewText(R.id.txt_brand, context.getString(R.string.widget_brand))
        views.setTextViewText(
            R.id.txt_turn,
            when {
                current == null -> "Sin carrera"
                current.isAtFinal -> "Final · ${Grandmasters.TOTAL_TURNS} / ${Grandmasters.TOTAL_TURNS}"
                else -> "Turno ${current.turn} / ${Grandmasters.TOTAL_TURNS}"
            },
        )

        val info = current?.currentFragments()
        val summary = when {
            feedback != null -> feedback
            current == null -> "78 turnos · 3 diosas · pulsa Iniciar"
            else -> {
                val stats = current.stats()
                "Rombos ${info?.after ?: 0}/8 · x2 ${stats.doubleTurns} · Diosas ${stats.goddessActivations} · Listas ${stats.readyUnusedTurns}"
            }
        }
        views.setTextViewText(R.id.txt_feedback, summary)
        views.setTextColor(
            R.id.txt_feedback,
            if (feedback != null) colors.gold else colors.muted,
        )

        val openApp = openAppIntent(context)
        views.setOnClickPendingIntent(R.id.widget_header, openApp)
        views.setOnClickPendingIntent(R.id.btn_open, openApp)

        val marks = current?.currentMarks

        // Iniciar: destaca en violeta; un toque inicia o reinicia (archiva la anterior).
        styleButton(
            views = views,
            id = R.id.btn_start,
            label = context.getString(R.string.widget_start),
            background = R.drawable.widget_btn_primary,
            textColor = colors.text,
        )
        bindAction(context, views, R.id.btn_start, TrackerWidgetProvider.ACTION_START, RequestCodes.START)

        // Turno +1: se desactiva visualmente al llegar al turno 78 o sin carrera.
        val canAdvance = current != null && !current.isAtFinal
        styleButton(
            views = views,
            id = R.id.btn_next,
            label = if (current?.isAtFinal == true) "Final" else context.getString(R.string.widget_next),
            background = if (canAdvance) R.drawable.widget_btn_accent else R.drawable.widget_btn_disabled,
            textColor = if (canAdvance) colors.text else colors.disabledText,
        )
        bindAction(context, views, R.id.btn_next, TrackerWidgetProvider.ACTION_NEXT, RequestCodes.NEXT)

        val doubleTrainingActive = marks?.doubleSource == DoubleSource.TRAINING
        val doubleRaceActive = marks?.doubleSource == DoubleSource.RACE
        val canDouble = current != null && info?.canDouble == true
        styleButton(
            views = views,
            id = R.id.btn_double_training,
            label = context.getString(R.string.widget_double_training),
            background = when {
                doubleTrainingActive -> R.drawable.widget_btn_gold
                !canDouble -> R.drawable.widget_btn_disabled
                else -> R.drawable.widget_btn_bg
            },
            textColor = when {
                doubleTrainingActive -> colors.darkText
                !canDouble -> colors.disabledText
                else -> colors.text
            },
        )
        bindAction(
            context, views, R.id.btn_double_training,
            TrackerWidgetProvider.ACTION_DOUBLE_TRAINING, RequestCodes.DOUBLE_TRAINING,
        )
        styleButton(
            views = views,
            id = R.id.btn_double_race,
            label = context.getString(R.string.widget_double_race),
            background = when {
                doubleRaceActive -> R.drawable.widget_btn_gold
                !canDouble -> R.drawable.widget_btn_disabled
                else -> R.drawable.widget_btn_bg
            },
            textColor = when {
                doubleRaceActive -> colors.darkText
                !canDouble -> colors.disabledText
                else -> colors.text
            },
        )
        bindAction(
            context, views, R.id.btn_double_race,
            TrackerWidgetProvider.ACTION_DOUBLE_RACE, RequestCodes.DOUBLE_RACE,
        )

        bindGoddessButton(
            context = context,
            views = views,
            id = R.id.btn_goddess_blue,
            goddess = Goddess.BLUE,
            label = context.getString(R.string.widget_goddess_blue),
            activeBackground = R.drawable.widget_btn_blue,
            marks = marks,
            hasRun = current != null,
            canActivate = info?.canActivate == true,
            colors = colors,
        )
        bindGoddessButton(
            context = context,
            views = views,
            id = R.id.btn_goddess_red,
            goddess = Goddess.RED,
            label = context.getString(R.string.widget_goddess_red),
            activeBackground = R.drawable.widget_btn_red,
            marks = marks,
            hasRun = current != null,
            canActivate = info?.canActivate == true,
            colors = colors,
        )
        bindGoddessButton(
            context = context,
            views = views,
            id = R.id.btn_goddess_yellow,
            goddess = Goddess.YELLOW,
            label = context.getString(R.string.widget_goddess_yellow),
            activeBackground = R.drawable.widget_btn_yellow,
            marks = marks,
            hasRun = current != null,
            canActivate = info?.canActivate == true,
            colors = colors,
        )

        // «Lista sin usar» es automático: se enciende cuando la sabiduría está
        // llena al empezar el turno y no se activó. El toque solo informa.
        val readyActive = info?.waiting == true
        styleButton(
            views = views,
            id = R.id.btn_ready,
            label = context.getString(R.string.widget_ready),
            background = if (readyActive) R.drawable.widget_btn_teal else R.drawable.widget_btn_disabled,
            textColor = if (readyActive) colors.darkText else colors.disabledText,
        )
        bindAction(context, views, R.id.btn_ready, TrackerWidgetProvider.ACTION_READY, RequestCodes.READY)

        return views
    }

    private fun bindGoddessButton(
        context: Context,
        views: RemoteViews,
        id: Int,
        goddess: Goddess,
        label: String,
        activeBackground: Int,
        marks: com.revisordiosas.app.model.TurnMarks?,
        hasRun: Boolean,
        canActivate: Boolean,
        colors: WidgetColors,
    ) {
        val active = marks?.goddess == goddess
        val available = hasRun && canActivate
        styleButton(
            views = views,
            id = id,
            label = label,
            background = when {
                active -> activeBackground
                !available -> R.drawable.widget_btn_disabled
                else -> R.drawable.widget_btn_bg
            },
            textColor = when {
                active -> colors.darkText
                !available -> colors.disabledText
                else -> colors.text
            },
        )
        val action = when (goddess) {
            Goddess.BLUE -> TrackerWidgetProvider.ACTION_GODDESS_BLUE
            Goddess.RED -> TrackerWidgetProvider.ACTION_GODDESS_RED
            Goddess.YELLOW -> TrackerWidgetProvider.ACTION_GODDESS_YELLOW
        }
        val requestCode = when (goddess) {
            Goddess.BLUE -> RequestCodes.GODDESS_BLUE
            Goddess.RED -> RequestCodes.GODDESS_RED
            Goddess.YELLOW -> RequestCodes.GODDESS_YELLOW
        }
        bindAction(context, views, id, action, requestCode)
    }

    private fun styleButton(
        views: RemoteViews,
        id: Int,
        label: String,
        background: Int,
        textColor: Int,
    ) {
        views.setTextViewText(id, label)
        views.setInt(id, "setBackgroundResource", background)
        views.setTextColor(id, textColor)
    }

    private fun bindAction(
        context: Context,
        views: RemoteViews,
        viewId: Int,
        action: String,
        requestCode: Int,
    ) {
        val intent = Intent(context, TrackerWidgetProvider::class.java).setAction(action)
        val pending = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        views.setOnClickPendingIntent(viewId, pending)
    }

    private fun openAppIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        return PendingIntent.getActivity(
            context,
            RequestCodes.OPEN_APP,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private class WidgetColors(context: Context) {
        val text: Int = ContextCompat.getColor(context, R.color.widget_text)
        val muted: Int = ContextCompat.getColor(context, R.color.widget_muted)
        val gold: Int = ContextCompat.getColor(context, R.color.widget_gold)
        val darkText: Int = ContextCompat.getColor(context, R.color.widget_dark_text)
        val disabledText: Int = ContextCompat.getColor(context, R.color.widget_disabled_text)
    }

    private object RequestCodes {
        const val OPEN_APP = 100
        const val START = 101
        const val NEXT = 102
        const val DOUBLE_TRAINING = 103
        const val DOUBLE_RACE = 104
        const val GODDESS_BLUE = 105
        const val GODDESS_RED = 106
        const val GODDESS_YELLOW = 107
        const val READY = 108
    }
}
