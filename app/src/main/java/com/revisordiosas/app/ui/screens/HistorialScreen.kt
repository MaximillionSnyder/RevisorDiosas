package com.revisordiosas.app.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.revisordiosas.app.model.DoubleSource
import com.revisordiosas.app.model.Goddess
import com.revisordiosas.app.model.Grandmasters
import com.revisordiosas.app.model.RunState
import com.revisordiosas.app.model.RunStats
import com.revisordiosas.app.model.stats
import com.revisordiosas.app.ui.components.AppFooter
import com.revisordiosas.app.ui.components.BulletRow
import com.revisordiosas.app.ui.components.DiamondBadge
import com.revisordiosas.app.ui.components.GlassCard
import com.revisordiosas.app.ui.components.GroupLabel
import com.revisordiosas.app.ui.components.RunTimeline
import com.revisordiosas.app.ui.components.ScreenColumn
import com.revisordiosas.app.ui.components.SecondaryButton
import com.revisordiosas.app.ui.components.SectionTitle
import com.revisordiosas.app.ui.components.TagPill
import com.revisordiosas.app.ui.components.formatRunDate
import com.revisordiosas.app.ui.theme.DiosaPalette
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun HistorialScreen(
    history: List<RunState>,
    onClearHistory: () -> Unit,
    onGoToCarrera: () -> Unit,
) {
    var expandedId by remember { mutableStateOf<Long?>(null) }

    ScreenColumn {
        SectionTitle(
            eyebrow = "HISTORIAL",
            title = "Carreras guardadas",
        )
        Spacer(Modifier.height(8.dp))
        if (history.isEmpty()) {
            HistoryEmptyState(onGoToCarrera = onGoToCarrera)
        } else {
            Text(
                text = "Cuando inicias una carrera nueva, la anterior se guarda aquí si tenía progreso. Así puedes comparar tus dobles, tus diosas y tus turnos de espera.",
                style = MaterialTheme.typography.bodySmall,
                color = DiosaPalette.TextMuted,
            )
            Spacer(Modifier.height(14.dp))
            HistorySummary(history)
            Spacer(Modifier.height(18.dp))
            GroupLabel(title = "ÚLTIMAS CARRERAS", accent = DiosaPalette.Gold)
            Spacer(Modifier.height(9.dp))
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                history.forEach { run ->
                    HistoryRunCard(
                        run = run,
                        expanded = expandedId == run.id,
                        onToggle = {
                            expandedId = if (expandedId == run.id) null else run.id
                        },
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            TextButton(
                onClick = onClearHistory,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            ) {
                Text(
                    text = "Borrar historial",
                    style = MaterialTheme.typography.labelLarge,
                    color = DiosaPalette.TextMuted,
                )
            }
            Spacer(Modifier.height(12.dp))
        }
        AppFooter()
    }
}

@Composable
private fun HistoryEmptyState(onGoToCarrera: () -> Unit) {
    GlassCard(padding = PaddingValues(22.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            DiamondBadge(DiosaPalette.Gold, 12.dp)
            Spacer(Modifier.width(10.dp))
            TagPill("SIN CARRERAS GUARDADAS", DiosaPalette.Gold)
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = "Todavía no hay nada\nque comparar.",
            style = MaterialTheme.typography.headlineMedium,
            color = DiosaPalette.TextPrimary,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = "Cuando pulses Iniciar para empezar una carrera nueva, la anterior se guardará aquí con sus dobles x2, sus diosas activadas y sus turnos de lista sin usar.",
            style = MaterialTheme.typography.bodyMedium,
            color = DiosaPalette.TextSecondary,
        )
        Spacer(Modifier.height(12.dp))
        BulletRow(
            text = "Verás promedios por carrera y podrás abrir el mapa de cada una.",
            accent = DiosaPalette.Violet,
        )
        Spacer(Modifier.height(18.dp))
        SecondaryButton(
            text = "Ir a mi carrera",
            onClick = onGoToCarrera,
            modifier = Modifier.fillMaxWidth(),
            leading = { DiamondBadge(DiosaPalette.Gold, 6.dp) },
        )
    }
}

@Composable
private fun HistorySummary(history: List<RunState>) {
    val statsList = remember(history) { history.map { it.stats() } }
    val count = history.size
    val avgDoubles = statsList.sumOf { it.doubleTurns }.toDouble() / count
    val avgGoddesses = statsList.sumOf { it.goddessActivations }.toDouble() / count
    val avgReady = statsList.sumOf { it.readyUnusedTurns }.toDouble() / count
    val avgTurn = history.sumOf { it.turn }.toDouble() / count

    GlassCard(padding = PaddingValues(16.dp)) {
        GroupLabel(title = "TU FORMA DE JUGAR", accent = DiosaPalette.Gold)
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Promedios de $count ${if (count == 1) "carrera guardada" else "carreras guardadas"}",
            style = MaterialTheme.typography.titleMedium,
            color = DiosaPalette.TextPrimary,
        )
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SummaryMetric(
                value = formatAverage(avgDoubles),
                label = "Dobles x2",
                caption = "por carrera",
                color = DiosaPalette.Gold,
                modifier = Modifier.weight(1f),
            )
            SummaryMetric(
                value = formatAverage(avgGoddesses),
                label = "Diosas",
                caption = "activadas",
                color = DiosaPalette.Violet,
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SummaryMetric(
                value = formatAverage(avgReady),
                label = "Listas sin usar",
                caption = "turnos por carrera",
                color = DiosaPalette.Teal,
                modifier = Modifier.weight(1f),
            )
            SummaryMetric(
                value = formatAverage(avgTurn),
                label = "Turno medio",
                caption = "alcanzado de ${Grandmasters.TOTAL_TURNS}",
                color = DiosaPalette.TextPrimary,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun SummaryMetric(
    value: String,
    label: String,
    caption: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium.copy(fontSize = 28.sp, lineHeight = 32.sp),
            color = color,
        )
        Spacer(Modifier.height(1.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = DiosaPalette.TextPrimary,
            maxLines = 1,
        )
        Text(
            text = caption,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
            color = DiosaPalette.TextMuted,
            maxLines = 1,
        )
    }
}

@Composable
private fun HistoryRunCard(
    run: RunState,
    expanded: Boolean,
    onToggle: () -> Unit,
) {
    val stats = run.stats()
    GlassCard(
        modifier = Modifier.fillMaxWidth().animateContentSize(),
        padding = PaddingValues(16.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClickLabel = if (expanded) "Cerrar detalle" else "Abrir detalle") { onToggle() }
                .padding(vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = formatRunDate(run.startedAt),
                        style = MaterialTheme.typography.bodySmall,
                        color = DiosaPalette.TextMuted,
                    )
                    if (run.isAtFinal) {
                        TagPill("COMPLETA", DiosaPalette.Gold, leadingDiamond = true)
                    } else {
                        TagPill("TURNO ${run.turn}/${Grandmasters.TOTAL_TURNS}", DiosaPalette.Violet)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    HistoryCount(DiosaPalette.Gold, stats.doubleTurns, "x2")
                    HistoryCount(DiosaPalette.Violet, stats.goddessActivations, "diosas")
                    HistoryCount(DiosaPalette.Teal, stats.readyUnusedTurns, "listas")
                }
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = if (expanded) "▴" else "▾",
                style = MaterialTheme.typography.titleLarge,
                color = DiosaPalette.TextMuted,
            )
        }

        if (expanded) {
            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = DiosaPalette.OutlineSoft)
            Spacer(Modifier.height(12.dp))
            HistoryDetails(stats)
            Spacer(Modifier.height(14.dp))
            Text(
                text = "MAPA DE LA CARRERA",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = DiosaPalette.Gold,
            )
            Spacer(Modifier.height(8.dp))
            RunTimeline(run = run, editable = false)
        }
    }
}

@Composable
private fun HistoryCount(
    color: Color,
    value: Int,
    label: String,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        DiamondBadge(color, 5.dp)
        Spacer(Modifier.width(5.dp))
        Text(
            text = value.toString(),
            style = MaterialTheme.typography.titleMedium,
            color = color,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.width(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
            color = DiosaPalette.TextMuted,
        )
    }
}

@Composable
private fun HistoryDetails(stats: RunStats) {
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        DetailLine(
            accent = DiosaPalette.Gold,
            text = "Dobles: ${stats.doublesBySource[DoubleSource.TRAINING] ?: 0} entreno · " +
                "${stats.doublesBySource[DoubleSource.RACE] ?: 0} carrera · " +
                "${stats.doublesBySource[DoubleSource.OTHER] ?: 0} otro",
        )
        DetailLine(
            accent = DiosaPalette.Violet,
            text = "Diosas: ${stats.activationsByGoddess[Goddess.BLUE] ?: 0} azul · " +
                "${stats.activationsByGoddess[Goddess.RED] ?: 0} roja · " +
                "${stats.activationsByGoddess[Goddess.YELLOW] ?: 0} amarilla",
        )
        DetailLine(
            accent = DiosaPalette.Teal,
            text = "Listas sin usar: ${stats.readyUnusedTurns} ${if (stats.readyUnusedTurns == 1) "turno" else "turnos"} · " +
                "racha actual ${stats.currentWaitStreak} · " +
                "máx ${stats.longestWait} · ${stats.waitEpisodes} ${if (stats.waitEpisodes == 1) "espera" else "esperas"}",
        )
        DetailLine(
            accent = DiosaPalette.TextMuted,
            text = "Turno alcanzado: ${stats.elapsedTurns} de ${Grandmasters.TOTAL_TURNS} · " +
                "${(stats.doubleShare * 100).roundToInt()} % de turnos con x2",
        )
    }
}

@Composable
private fun DetailLine(
    accent: Color,
    text: String,
) {
    Row(verticalAlignment = Alignment.Top) {
        DiamondBadge(accent, 4.dp, Modifier.padding(top = 6.dp))
        Spacer(Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = DiosaPalette.TextSecondary,
            modifier = Modifier.weight(1f),
        )
    }
}

private fun formatAverage(value: Double): String {
    val rounded = value.roundToInt()
    return if (abs(value - rounded) < 0.05) {
        rounded.toString()
    } else {
        String.format(Locale.forLanguageTag("es-ES"), "%.1f", value)
    }
}
