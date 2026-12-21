package com.revisordiosas.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.revisordiosas.app.model.Grandmasters
import com.revisordiosas.app.model.RunState
import com.revisordiosas.app.model.TurnFragments
import com.revisordiosas.app.model.fragmentTimeline
import com.revisordiosas.app.ui.theme.DiosaPalette
import com.revisordiosas.app.ui.theme.goddessColor

/**
 * Mapa de los 78 turnos en 12 columnas. Cada fila es medio año (6 meses) y
 * cada año ocupa dos filas. Los turnos futuros se ven apagados. Si [editable]
 * es true, tocar un turno alcanzado llama a [onTurnClick] para revisarlo.
 */
@Composable
fun RunTimeline(
    run: RunState,
    modifier: Modifier = Modifier,
    editable: Boolean = false,
    onTurnClick: ((Int) -> Unit)? = null,
) {
    val fragments = run.fragmentTimeline()
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(9.dp),
    ) {
        TimelineLegend()
        YearGrid("JUNIOR", 1, 24, run, fragments, editable, onTurnClick)
        YearGrid("CLÁSICO", 25, 48, run, fragments, editable, onTurnClick)
        YearGrid("SENIOR", 49, 72, run, fragments, editable, onTurnClick)
        YearGrid("FINAL", 73, 78, run, fragments, editable, onTurnClick)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TimelineLegend() {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        LegendSwatch(DiosaPalette.Gold, "x2 doble")
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                listOf(DiosaPalette.Blue, DiosaPalette.Red, DiosaPalette.Yellow).forEach { color ->
                    Box(
                        Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(color),
                    )
                }
            }
            Text(
                text = "Diosa",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = DiosaPalette.TextMuted,
            )
        }
        LegendSwatch(DiosaPalette.Teal, "Lista sin usar (auto)")
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Box(
                Modifier
                    .size(11.dp)
                    .border(1.5.dp, DiosaPalette.Gold, RoundedCornerShape(3.dp)),
            )
            Text(
                text = "Actual",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = DiosaPalette.TextMuted,
            )
        }
    }
}

@Composable
private fun LegendSwatch(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Box(
            Modifier
                .width(12.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(color),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
            color = DiosaPalette.TextMuted,
        )
    }
}

@Composable
private fun YearGrid(
    title: String,
    start: Int,
    end: Int,
    run: RunState,
    fragments: List<TurnFragments>,
    editable: Boolean,
    onTurnClick: ((Int) -> Unit)?,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = DiosaPalette.Gold.copy(alpha = 0.9f),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = "turnos $start–$end",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.5.sp),
                color = DiosaPalette.TextMuted,
            )
        }
        val rows = ((end - start + 1) + 11) / 12
        repeat(rows) { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                repeat(12) { col ->
                    val turn = start + row * 12 + col
                    if (turn <= end) {
                        TurnCell(
                            turn = turn,
                            run = run,
                            fragments = fragments,
                            editable = editable,
                            onTurnClick = onTurnClick,
                            modifier = Modifier.weight(1f),
                        )
                    } else {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun TurnCell(
    turn: Int,
    run: RunState,
    fragments: List<TurnFragments>,
    editable: Boolean,
    onTurnClick: ((Int) -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val rawMarks = run.marksAt(turn)
    val info = fragments.getOrNull(turn - 1)
    val double = rawMarks.doubleSource?.takeIf { info?.double == true }
    val goddess = rawMarks.goddess?.takeIf { info?.activation == true }
    val waiting = info?.waiting == true
    val hasEvents = double != null || goddess != null || waiting
    val isFuture = turn > run.turn
    val isCurrent = turn == run.turn
    val canEdit = editable && !isFuture && onTurnClick != null
    val shape = RoundedCornerShape(7.dp)

    val eventColor = when {
        goddess != null -> goddessColor(goddess)
        double != null -> DiosaPalette.Gold
        waiting -> DiosaPalette.Teal
        else -> null
    }
    val background = when {
        isFuture -> DiosaPalette.SurfaceInset
        eventColor != null -> eventColor.copy(alpha = 0.20f)
        else -> DiosaPalette.SurfaceSoft
    }
    val borderColor = when {
        isCurrent -> DiosaPalette.Gold
        isFuture -> Color.Transparent
        eventColor != null -> eventColor.copy(alpha = 0.45f)
        else -> DiosaPalette.OutlineSoft.copy(alpha = 0.65f)
    }
    val numberColor = when {
        isCurrent -> DiosaPalette.GoldSoft
        isFuture -> DiosaPalette.TextDisabled.copy(alpha = 0.55f)
        !hasEvents -> DiosaPalette.TextSecondary
        else -> DiosaPalette.TextPrimary
    }
    val description = turnDescription(turn, double, goddess, waiting, isCurrent, isFuture)

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(shape)
            .background(background)
            .border(if (isCurrent) 1.5.dp else 1.dp, borderColor, shape)
            .then(
                if (canEdit) {
                    Modifier
                        .semantics { contentDescription = description }
                        .clickable(
                            role = Role.Button,
                            onClickLabel = "Editar turno $turn",
                        ) { onTurnClick?.invoke(turn) }
                } else {
                    Modifier.semantics { contentDescription = description }
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = turn.toString(),
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 9.sp,
                lineHeight = 11.sp,
                letterSpacing = 0.sp,
            ),
            color = numberColor,
            fontWeight = if (!hasEvents && !isCurrent) FontWeight.Medium else FontWeight.Bold,
            maxLines = 1,
        )
        if (hasEvents) {
            EventStrip(
                doubleSource = double,
                goddess = goddess,
                waiting = waiting,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(3.dp)
                    .padding(horizontal = 4.dp),
            )
        }
    }
}

@Composable
private fun EventStrip(
    doubleSource: com.revisordiosas.app.model.DoubleSource?,
    goddess: com.revisordiosas.app.model.Goddess?,
    waiting: Boolean,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(1.dp),
    ) {
        doubleSource?.let {
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(2.dp))
                    .background(DiosaPalette.Gold),
            )
        }
        goddess?.let { g ->
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(2.dp))
                    .background(goddessColor(g)),
            )
        }
        if (waiting) {
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(2.dp))
                    .background(DiosaPalette.Teal),
            )
        }
    }
}

private fun turnDescription(
    turn: Int,
    doubleSource: com.revisordiosas.app.model.DoubleSource?,
    goddess: com.revisordiosas.app.model.Goddess?,
    waiting: Boolean,
    isCurrent: Boolean,
    isFuture: Boolean,
): String {
    val parts = mutableListOf<String>()
    parts.add("Turno $turn")
    if (isCurrent) parts.add("turno actual")
    if (isFuture) parts.add("turno futuro")
    Grandmasters.todayTitle(turn)?.let { parts.add(it) }
    doubleSource?.let { parts.add("doble x2 ${it.label.lowercase()}") }
    goddess?.let { parts.add("${it.fullLabel.lowercase()} activada") }
    if (waiting) parts.add("lista sin usar automática")
    if (!isFuture && doubleSource == null && goddess == null && !waiting) parts.add("sin eventos")
    return parts.joinToString(", ")
}
