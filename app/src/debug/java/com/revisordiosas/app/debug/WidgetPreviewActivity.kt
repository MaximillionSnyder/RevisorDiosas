package com.revisordiosas.app.debug

import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import com.revisordiosas.app.data.AppState
import com.revisordiosas.app.data.TrackerRepository
import com.revisordiosas.app.widget.WidgetUpdater
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

/**
 * Solo existe en la build debug. Infla el RemoteViews REAL del widget en un
 * host propio para que el smoke test de CI pueda verlo y pulsar sus cuadrados
 * sin depender de añadir el widget al launcher del emulador.
 */
class WidgetPreviewActivity : ComponentActivity() {
    private lateinit var host: FrameLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val density = resources.displayMetrics.density

        val root = FrameLayout(this).apply {
            setBackgroundColor(Color.parseColor("#0D0A18"))
        }
        val caption = TextView(this).apply {
            text = "Widget 4×3 · RemoteViews real (host de depuración)"
            textSize = 11f
            setTextColor(Color.parseColor("#9B8FBF"))
            typeface = Typeface.create("sans-serif", Typeface.NORMAL)
            gravity = Gravity.CENTER
        }
        root.addView(
            caption,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.TOP or Gravity.CENTER_HORIZONTAL,
            ).apply { topMargin = (14 * density).toInt() },
        )

        host = FrameLayout(this)
        root.addView(
            host,
            FrameLayout.LayoutParams(
                (344 * density).toInt(),
                (188 * density).toInt(),
                Gravity.CENTER,
            ),
        )
        setContentView(root)

        lifecycleScope.launch {
            TrackerRepository.get(this@WidgetPreviewActivity).state.collect { state ->
                render(state)
            }
        }
    }

    private fun render(state: AppState) {
        val remoteViews = WidgetUpdater.buildPreview(this, state)
        host.removeAllViews()
        val view = remoteViews.apply(this, host)
        host.addView(view)
    }
}
