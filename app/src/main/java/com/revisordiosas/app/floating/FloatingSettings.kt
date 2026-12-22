package com.revisordiosas.app.floating

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Tamaños del panel flotante. El factor escala todo el panel (ancho, alto,
 * cuadrados y texto) sobre la base de 320 dp de ancho; la burbuja colapsada
 * sigue siendo un rombo de 58 dp. En pantallas muy estrechas el factor se
 * recorta para que el panel quepa con margen.
 */
enum class FloatingSize(val code: String, val label: String, val scale: Float) {
    SMALL("S", "Pequeño", 0.86f),
    MEDIUM("M", "Mediano", 1.0f),
    LARGE("L", "Grande", 1.16f);

    companion object {
        fun fromCode(code: String?): FloatingSize = entries.firstOrNull { it.code == code } ?: MEDIUM
    }
}

/** Apariencia del widget flotante. Sólido y mediano son los valores por defecto. */
data class FloatingWidgetSettings(
    val translucent: Boolean = false,
    val size: FloatingSize = FloatingSize.MEDIUM,
)

/**
 * Ajustes persistentes del widget flotante, compartidos en el proceso entre la
 * app (donde se eligen) y [FloatingWidgetService] (que los aplica en vivo).
 */
object FloatingSettings {
    private const val PREFS_NAME = "revisora_floating"
    private const val KEY_TRANSLUCENT = "ui_translucent"
    private const val KEY_SIZE = "ui_size"

    private val _state = MutableStateFlow(FloatingWidgetSettings())
    val state: StateFlow<FloatingWidgetSettings> = _state.asStateFlow()

    private var initialized = false

    @Synchronized
    fun init(context: Context) {
        if (initialized) return
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        _state.value = FloatingWidgetSettings(
            translucent = prefs.getBoolean(KEY_TRANSLUCENT, false),
            size = FloatingSize.fromCode(prefs.getString(KEY_SIZE, null)),
        )
        initialized = true
    }

    @Synchronized
    fun setTranslucent(context: Context, translucent: Boolean) {
        init(context)
        if (_state.value.translucent == translucent) return
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit(commit = true) { putBoolean(KEY_TRANSLUCENT, translucent) }
        _state.value = _state.value.copy(translucent = translucent)
    }

    @Synchronized
    fun setSize(context: Context, size: FloatingSize) {
        init(context)
        if (_state.value.size == size) return
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit(commit = true) { putString(KEY_SIZE, size.code) }
        _state.value = _state.value.copy(size = size)
    }
}
