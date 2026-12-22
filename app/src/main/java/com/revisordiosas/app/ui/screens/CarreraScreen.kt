package com.revisordiosas.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.revisordiosas.app.R
import com.revisordiosas.app.floating.FloatingSettings
import com.revisordiosas.app.floating.FloatingSize
import com.revisordiosas.app.model.DoubleSource
import com.revisordiosas.app.model.Goddess
import com.revisordiosas.app.model.Grandmasters
import com.revisordiosas.app.model.RunState
import com.revisordiosas.app.model.RunStats
import com.revisordiosas.app.model.TurnFragments
import com.revisordiosas.app.model.currentFragments
import com.revisordiosas.app.model.stats
import com.revisordiosas.app.ui.components.AppFooter
import com.revisordiosas.app.ui.components.BulletRow
import com.revisordiosas.app.ui.components.ChoiceChip
import com.revisordiosas.app.ui.components.CompactButton
import com.revisordiosas.app.ui.components.DiamondBadge
import com.revisordiosas.app.ui.components.GlassCard
import com.revisordiosas.app.ui.components.GroupLabel
import com.revisordiosas.app.ui.components.MarkChips
import com.revisordiosas.app.ui.components.NoticeBanner
import com.revisordiosas.app.ui.components.PrimaryButton
import com.revisordiosas.app.ui.components.RunTimeline
import com.revisordiosas.app.ui.components.ScreenColumn
import com.revisordiosas.app.ui.components.SecondaryButton
import com.revisordiosas.app.ui.components.SectionTitle
import com.revisordiosas.app.ui.components.TagPill
import com.revisordiosas.app.ui.components.TextLink
import com.revisordiosas.app.ui.components.TogglePill
import com.revisordiosas.app.ui.theme.DiosaPalette
import com.revisordiosas.app.ui.theme.goddessColor
import kotlin.math.roundToInt

@Composable
fun CarreraScreen(
    current: RunState?,
    floatingActive: Boolean,
    onEnableFloating: () -> Unit,
    onDisableFloating: () -> Unit,
    onStart: () -> Unit,
    onNext: () -> Unit,
    onDouble: (DoubleSource) -> Unit,
    onGoddess: (Goddess) -> Unit,
    onReady: () -> Unit,
    onEditTurn: (Int) -> Unit,
    onOpenGuide: () -> Unit,
) {
    ScreenColumn {
        FloatingWidgetCard(
            active = floatingActive,
            onEnable = onEnableFloating,
            onDisable = onDisableFloating,
        )
        Spacer(Modifier.height(14.dp))
        if (current == null) {
            EmptyRunState(onStart = onStart, onOpenGuide = onOpenGuide)
        } else {
            RunHero(current)
            Spacer(Modifier.height(16.dp))
            QuickActionsPanel(
                run = current,
                onStart = onStart,
                onNext = onNext,
                onDouble = onDouble,
                onGoddess = onGoddess,
                onReady = onReady,
            )
            Spacer(Modifier.height(24.dp))
            StatsSection(current)
            Spacer(Modifier.height(24.dp))
            TimelineSection(run = current, onEditTurn = onEditTurn)
            Spacer(Modifier.height(22.dp))
            AppFooter()
        }
    }
}

@Composable
private fun EmptyRunState(
    onStart: () -> Unit,
    onOpenGuide: () -> Unit,
) {
    Spacer(Modifier.height(2.dp))
    GlassCard(padding = androidx.compose.foundation.layout.PaddingValues(22.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            androidx.compose.foundation.Image(
                painter = androidx.compose.ui.res.painterResource(R.drawable.ic_logo),
                contentDescription = null,
                modifier = Modifier.size(54.dp),
            )
            Spacer(Modifier.width(12.dp))
            Column {
                TagPill("SIN CARRERA ACTIVA", DiosaPalette.Gold, leadingDiamond = true)
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Tu carrera,\nturno a turno.",
                    style = MaterialTheme.typography.headlineMedium,
                    color = DiosaPalette.TextPrimary,
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = "Revisora de Diosas es tu bitácora de Grandmasters: registra los dobles x2, las diosas que activas y los turnos en que la sabiduría estuvo lista sin usarla. El widget flotante te deja hacerlo sin salir del juego.",
            style = MaterialTheme.typography.bodyMedium,
            color = DiosaPalette.TextSecondary,
        )
        Spacer(Modifier.height(18.dp))
        PrimaryButton(
            text = "Iniciar carrera",
            onClick = onStart,
            modifier = Modifier.fillMaxWidth(),
            leading = { DiamondBadge(DiosaPalette.Ink, 6.dp) },
        )
        Spacer(Modifier.height(9.dp))
        Text(
            text = "Empiezas en el turno 1 de 78. Make Debut cae en el turno 12.",
            style = MaterialTheme.typography.bodySmall,
            color = DiosaPalette.TextMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }

    Spacer(Modifier.height(16.dp))
    GlassCard {
        GroupLabel(title = "QUÉ VAS A REGISTRAR", accent = DiosaPalette.Gold)
        Spacer(Modifier.height(12.dp))
        BulletRow(
            text = "Dobles x2: entreno de amistad, carrera objetivo o descanso/salida/otra carrera.",
            accent = DiosaPalette.Gold,
        )
        Spacer(Modifier.height(8.dp))
        BulletRow(
            text = "Activación de diosa: sabiduría azul, roja o amarilla, con su turno exacto.",
            accent = DiosaPalette.Violet,
        )
        Spacer(Modifier.height(8.dp))
        BulletRow(
            text = "Lista sin usar: se cuenta solo cuando la sabiduría está llena y no la activas.",
            accent = DiosaPalette.Teal,
        )
    }

    Spacer(Modifier.height(10.dp))
    TextLink(
        text = "Ver guía de Grandmasters",
        onClick = onOpenGuide,
        modifier = Modifier.offset(x = (-8).dp),
    )
    Spacer(Modifier.height(14.dp))
    AppFooter()
}

/**
 * Tarjeta para activar/ocultar el widget flotante. El permiso de "mostrar sobre
 * otras apps" lo pide Android al pulsar Activar; el panel aparece encima del
 * juego y se puede mover, colapsar o cerrar.
 */
@Composable
private fun FloatingWidgetCard(
    active: Boolean,
    onEnable: () -> Unit,
    onDisable: () -> Unit,
) {
    val context = LocalContext.current
    remember(context) { FloatingSettings.init(context); true }
    val appearance = FloatingSettings.state.collectAsState().value
    GlassCard(padding = androidx.compose.foundation.layout.PaddingValues(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (active) DiosaPalette.Teal.copy(alpha = 0.14f)
                        else DiosaPalette.Violet.copy(alpha = 0.16f),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                DiamondBadge(if (active) DiosaPalette.Teal else DiosaPalette.Gold, 9.dp)
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "WIDGET FLOTANTE",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = if (active) DiosaPalette.Teal else DiosaPalette.Gold,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (active) "Flotando sobre el juego" else "Cuadrados sobre el juego",
                    style = MaterialTheme.typography.titleMedium,
                    color = DiosaPalette.TextPrimary,
                )
                Spacer(Modifier.height(1.dp))
                Text(
                    text = if (active) {
                        "Arrástralo desde la cabecera; pulsa — para colapsarlo. Ajusta fondo y tamaño abajo."
                    } else {
                        "Elige fondo y tamaño aquí abajo. Se aplican al activar el widget."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = DiosaPalette.TextMuted,
                )
            }
            Spacer(Modifier.width(8.dp))
            CompactButton(
                text = if (active) "Ocultar" else "Activar",
                onClick = if (active) onDisable else onEnable,
                filled = !active,
                accent = if (active) DiosaPalette.TextSecondary else DiosaPalette.Gold,
            )
        }
        Spacer(Modifier.height(10.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = "FONDO",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, letterSpacing = 1.sp),
                color = DiosaPalette.TextMuted,
                modifier = Modifier.width(52.dp),
            )
            ChoiceChip(
                label = "Sólido",
                selected = !appearance.translucent,
                onClick = { FloatingSettings.setTranslucent(context, false) },
            )
            ChoiceChip(
                label = "Translúcido",
                selected = appearance.translucent,
                onClick = { FloatingSettings.setTranslucent(context, true) },
            )
        }
        Spacer(Modifier.height(6.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = "TAMAÑO",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, letterSpacing = 1.sp),
                color = DiosaPalette.TextMuted,
                modifier = Modifier.width(52.dp),
            )
            FloatingSize.entries.forEach { size ->
                ChoiceChip(
                    label = size.label,
                    selected = appearance.size == size,
                    onClick = { FloatingSettings.setSize(context, size) },
                )
            }
        }
    }
}

@Composable
private fun RunHero(run: RunState) {
    val shape = RoundedCornerShape(28.dp)
    val today = Grandmasters.todayTitle(run.turn)
    val progress = (run.turn / Grandmasters.TOTAL_TURNS.toFloat()).coerceIn(0f, 1f)
    val percent = (progress * 100f).roundToInt()
    val marks = run.currentMarks

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF2E2352),
                        Color(0xFF1B1530),
                        Color(0xFF12101F),
                    ),
                ),
            )
            .border(1.dp, DiosaPalette.Gold.copy(alpha = 0.32f), shape),
    ) {
        // Adornos geométricos que recuerdan a los rombos del escenario.
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 54.dp, y = (-66).dp)
                .size(190.dp)
                .rotate(45f)
                .background(DiosaPalette.Gold.copy(alpha = 0.055f), RoundedCornerShape(28.dp)),
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = (-44).dp, y = 48.dp)
                .size(135.dp)
                .rotate(45f)
                .background(DiosaPalette.Violet.copy(alpha = 0.07f), RoundedCornerShape(24.dp)),
        )

        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TagPill(
                    text = Grandmasters.yearFor(run.turn).label.uppercase(),
                    color = DiosaPalette.Gold,
                    leadingDiamond = true,
                )
                Spacer(Modifier.width(8.dp))
                if (run.isAtFinal) {
                    TagPill("FINAL", DiosaPalette.Red, leadingDiamond = true)
                } else {
                    TagPill("EN CURSO", DiosaPalette.Teal, leadingDiamond = true)
                }
                Spacer(Modifier.weight(1f))
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf(DiosaPalette.Blue, DiosaPalette.Red, DiosaPalette.Yellow).forEach { color ->
                        DiamondBadge(color.copy(alpha = 0.75f), 5.dp)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "TURNO ACTUAL",
                        style = MaterialTheme.typography.labelSmall,
                        color = DiosaPalette.Gold,
                    )
                    Spacer(Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = run.turn.toString(),
                            style = MaterialTheme.typography.displayLarge.copy(fontSize = 58.sp, lineHeight = 60.sp),
                            color = DiosaPalette.TextPrimary,
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "/ ${Grandmasters.TOTAL_TURNS}",
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp),
                            color = DiosaPalette.TextMuted,
                            modifier = Modifier.padding(bottom = 9.dp),
                        )
                    }
                }
                Column(
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier.padding(bottom = 8.dp),
                ) {
                    Text(
                        text = "$percent %",
                        style = MaterialTheme.typography.headlineMedium,
                        color = DiosaPalette.Gold,
                    )
                    Text(
                        text = "de la carrera",
                        style = MaterialTheme.typography.bodySmall,
                        color = DiosaPalette.TextMuted,
                    )
                }
            }

            Spacer(Modifier.height(6.dp))
            HeroProgress(progress)
            Spacer(Modifier.height(14.dp))
            Text(
                text = Grandmasters.focusText(run.turn),
                style = MaterialTheme.typography.titleMedium,
                color = if (today != null) DiosaPalette.Gold else DiosaPalette.TextPrimary,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = Grandmasters.phaseLabel(run.turn),
                style = MaterialTheme.typography.bodySmall,
                color = DiosaPalette.TextSecondary,
            )
            Spacer(Modifier.height(14.dp))
            val fragmentInfo = run.currentFragments()
            if (marks.isEmpty && !fragmentInfo.waiting) {
                Text(
                    text = "Aún no marcaste nada en este turno.",
                    style = MaterialTheme.typography.bodySmall,
                    color = DiosaPalette.TextMuted,
                )
            } else {
                MarkChips(marks, waiting = fragmentInfo.waiting)
            }
        }
    }
}

@Composable
private fun HeroProgress(progress: Float) {
    val shape = RoundedCornerShape(999.dp)
    Box(modifier = Modifier.fillMaxWidth().height(9.dp)) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .clip(shape)
                .background(DiosaPalette.SurfaceInset),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth(progress)
                .fillMaxHeight()
                .clip(shape)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(DiosaPalette.Violet, DiosaPalette.Gold),
                    ),
                ),
        )
        Canvas(modifier = Modifier.matchParentSize()) {
            val tickWidth = 1.5.dp.toPx()
            listOf(24, 48, 72).forEach { turn ->
                val x = size.width * (turn / Grandmasters.TOTAL_TURNS.toFloat())
                drawLine(
                    color = Color(0xAA0D0A18),
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = tickWidth,
                )
            }
        }
    }
}

@Composable
private fun QuickActionsPanel(
    run: RunState,
    onStart: () -> Unit,
    onNext: () -> Unit,
    onDouble: (DoubleSource) -> Unit,
    onGoddess: (Goddess) -> Unit,
    onReady: () -> Unit,
) {
    val marks = run.currentMarks
    val info = run.currentFragments()
    GlassCard(padding = androidx.compose.foundation.layout.PaddingValues(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "ACCIONES RÁPIDAS",
                    style = MaterialTheme.typography.labelSmall,
                    color = DiosaPalette.Gold,
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "Marca lo que pasó en el turno ${run.turn}",
                    style = MaterialTheme.typography.titleMedium,
                    color = DiosaPalette.TextPrimary,
                )
            }
            TagPill("Turno ${run.turn}", DiosaPalette.Violet, leadingDiamond = true)
        }

        Spacer(Modifier.height(12.dp))
        FragmentMeter(info)

        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SecondaryButton(
                text = "Iniciar",
                onClick = onStart,
                modifier = Modifier.weight(1f),
                leading = { DiamondBadge(DiosaPalette.Violet, 6.dp) },
            )
            PrimaryButton(
                text = if (run.isAtFinal) "Turno final" else "+1 Turno",
                onClick = onNext,
                modifier = Modifier.weight(1f),
                enabled = !run.isAtFinal,
            )
        }

        if (run.isAtFinal) {
            Spacer(Modifier.height(10.dp))
            NoticeBanner(
                text = "Estás en el turno final. Pulsa Iniciar cuando termines para guardar esta carrera y empezar otra.",
                accent = DiosaPalette.Gold,
            )
        }

        Spacer(Modifier.height(16.dp))
        val doubleHint = when {
            run.turn < Grandmasters.FRAGMENTS_START_TURN -> "empiezan en el turno 3"
            info.canDouble -> "un origen por turno"
            info.fullAtStart && info.activation -> "sin rombos este turno"
            info.fullAtStart -> "sabiduría llena"
            else -> "con 7 ya no salen dobles"
        }
        GroupLabel(title = "DOBLE x2", accent = DiosaPalette.Gold, hint = doubleHint)
        Spacer(Modifier.height(7.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TogglePill(
                label = "Entreno",
                selected = marks.doubleSource == DoubleSource.TRAINING,
                accent = DiosaPalette.Gold,
                blocked = !info.canDouble,
                onClick = { onDouble(DoubleSource.TRAINING) },
                modifier = Modifier.weight(1f),
            )
            TogglePill(
                label = "Carrera",
                selected = marks.doubleSource == DoubleSource.RACE,
                accent = DiosaPalette.Gold,
                blocked = !info.canDouble,
                onClick = { onDouble(DoubleSource.RACE) },
                modifier = Modifier.weight(1f),
            )
            TogglePill(
                label = "Otro",
                selected = marks.doubleSource == DoubleSource.OTHER,
                accent = DiosaPalette.Gold,
                blocked = !info.canDouble,
                onClick = { onDouble(DoubleSource.OTHER) },
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(Modifier.height(14.dp))
        val goddessHint = when {
            info.activation -> "activada · usa su efecto"
            info.canActivate -> "sabiduría lista: elige color"
            info.before == 6 && info.canDouble -> "marca x2 para llenar la sabiduría"
            else -> "se activa con 8 rombos"
        }
        GroupLabel(title = "DIOSA ACTIVADA", accent = DiosaPalette.Violet, hint = goddessHint)
        Spacer(Modifier.height(7.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Goddess.entries.forEach { goddess ->
                TogglePill(
                    label = goddess.label,
                    selected = marks.goddess == goddess,
                    accent = goddessColor(goddess),
                    blocked = !info.canActivate,
                    onClick = { onGoddess(goddess) },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Spacer(Modifier.height(14.dp))
        GroupLabel(title = "LISTA SIN USAR", accent = DiosaPalette.Teal, hint = "automático")
        Spacer(Modifier.height(7.dp))
        AutoWaitRow(
            active = info.waiting,
            onClick = onReady,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(7.dp))
        Text(
            text = when {
                info.waiting -> "Cuenta sola: la sabiduría está llena y no la activaste. Si la activas en este turno, deja de contar como espera."
                info.activation -> "Este turno activaste la sabiduría; no cuenta como espera."
                info.after >= Grandmasters.FRAGMENTS_PER_WISDOM -> "Se llena al final de este turno; si no la activas, los próximos turnos contarán como espera."
                else -> "Se marca solo cuando hay 8 rombos y no activas ninguna diosa."
            },
            style = MaterialTheme.typography.bodySmall,
            color = if (info.waiting) DiosaPalette.Teal else DiosaPalette.TextMuted,
        )
    }
}

/**
 * Medidor de los 8 rombos de la sabiduría. Muestra cuántos llevas, avisa
 * cuándo se llena y explica por qué x2/diosas están bloqueados.
 */
@Composable
private fun FragmentMeter(info: TurnFragments) {
    val count = info.after
    val full = count >= Grandmasters.FRAGMENTS_PER_WISDOM
    val accent = if (info.waiting) DiosaPalette.Teal else DiosaPalette.Gold
    val shape = RoundedCornerShape(16.dp)
    val hint = when {
        info.turn < Grandmasters.FRAGMENTS_START_TURN ->
            "Los rombos empiezan en el turno 3: cada acción da 1 y un x2 da 2."
        info.activation ->
            "Sabiduría activada: este turno no suma rombos y la barra vuelve a 0 para el siguiente."
        info.waiting ->
            "Sabiduría llena y sin activar: este turno cuenta como lista sin usar."
        info.after >= Grandmasters.FRAGMENTS_PER_WISDOM ->
            "Con este turno se llena la sabiduría (8/8). Puedes activarla ahora o dejarla lista."
        info.before >= Grandmasters.FRAGMENTS_PER_WISDOM - 1 ->
            "Con 7 rombos ya no salen dobles; este turno suma 1."
        info.before == 6 ->
            "Estás a 2 rombos: con un x2 en este turno llenas la sabiduría."
        else ->
            "Cada turno suma 1 rombo; un x2 suma 2. Con 8 se llena la sabiduría."
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(DiosaPalette.SurfaceInset)
            .border(1.dp, accent.copy(alpha = 0.35f), shape)
            .padding(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "ROMBOS",
                style = MaterialTheme.typography.labelSmall,
                color = accent,
            )
            Spacer(Modifier.weight(1f))
            if (info.waiting) {
                TagPill("LISTA SIN USAR", DiosaPalette.Teal, leadingDiamond = true)
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = "$count / ${Grandmasters.FRAGMENTS_PER_WISDOM}",
                style = MaterialTheme.typography.titleMedium,
                color = if (full) accent else DiosaPalette.TextPrimary,
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            repeat(Grandmasters.FRAGMENTS_PER_WISDOM) { index ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(10.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (index < count) accent else DiosaPalette.SurfaceHigh),
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = hint,
            style = MaterialTheme.typography.bodySmall,
            color = if (info.waiting) DiosaPalette.Teal else DiosaPalette.TextMuted,
        )
    }
}

/** Fila de estado de «Lista sin usar»: informativa, no se marca a mano. */
@Composable
private fun AutoWaitRow(
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(if (active) DiosaPalette.Teal else DiosaPalette.SurfaceInset)
            .border(1.dp, if (active) DiosaPalette.Teal else DiosaPalette.OutlineSoft, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        DiamondBadge(if (active) DiosaPalette.Ink else DiosaPalette.Teal, 5.dp)
        Spacer(Modifier.width(6.dp))
        Text(
            text = "La sabiduría estaba lista y no la activé",
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp, lineHeight = 15.sp),
            color = if (active) DiosaPalette.Ink else DiosaPalette.TextSecondary,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = "AUTO",
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
            color = if (active) DiosaPalette.Ink.copy(alpha = 0.7f) else DiosaPalette.TextMuted,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun StatsSection(run: RunState) {
    val stats = run.stats()
    SectionTitle(
        eyebrow = "TU CARRERA EN NÚMEROS",
        title = "Resumen",
    )
    Spacer(Modifier.height(12.dp))
    GlassCard(padding = androidx.compose.foundation.layout.PaddingValues(16.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricBlock(
                value = stats.doubleTurns.toString(),
                label = "Dobles x2",
                sublabel = "turnos",
                color = DiosaPalette.Gold,
                modifier = Modifier.weight(1f),
            )
            MetricBlock(
                value = stats.goddessActivations.toString(),
                label = "Diosas",
                sublabel = "activadas",
                color = DiosaPalette.Violet,
                modifier = Modifier.weight(1f),
            )
            MetricBlock(
                value = stats.readyUnusedTurns.toString(),
                label = "Listas",
                sublabel = "sin usar",
                color = DiosaPalette.Teal,
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(14.dp))
        androidx.compose.material3.HorizontalDivider(color = DiosaPalette.OutlineSoft)
        Spacer(Modifier.height(12.dp))
        StatsDetailRows(stats)

        if (stats.currentWaitStreak > 0) {
            Spacer(Modifier.height(12.dp))
            val turns = if (stats.currentWaitStreak == 1) "1 turno" else "${stats.currentWaitStreak} turnos"
            NoticeBanner(
                text = "La sabiduría lleva $turns lista sin usarse. Con 8 fragmentos no se generan más: cada turno de espera es una oportunidad perdida.",
                accent = DiosaPalette.Teal,
            )
        }
    }
}

@Composable
private fun MetricBlock(
    value: String,
    label: String,
    sublabel: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    // Misma estructura que SummaryMetric (Historial), que se renderiza bien:
    // sin clip ni padding en el Column y con una línea explícita para el caption.
    Column(modifier = modifier) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineLarge.copy(fontSize = 34.sp, lineHeight = 38.sp),
            color = color,
        )
        Spacer(Modifier.height(1.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = DiosaPalette.TextPrimary,
            maxLines = 1,
        )
        Spacer(Modifier.height(1.dp))
        Text(
            text = sublabel,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
            color = DiosaPalette.TextMuted,
            maxLines = 1,
        )
    }
}

@Composable
private fun StatsDetailRows(stats: RunStats) {
    val percent = (stats.doubleShare * 100).roundToInt()
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        StatsDetailRow(
            accent = DiosaPalette.Gold,
            label = "DOBLES",
            value = "${stats.doublesBySource[DoubleSource.TRAINING] ?: 0} entreno · " +
                "${stats.doublesBySource[DoubleSource.RACE] ?: 0} carrera · " +
                "${stats.doublesBySource[DoubleSource.OTHER] ?: 0} otro · " +
                "$percent % de los turnos",
        )
        StatsDetailRow(
            accent = DiosaPalette.Violet,
            label = "DIOSAS",
            value = "${stats.activationsByGoddess[Goddess.BLUE] ?: 0} azul · " +
                "${stats.activationsByGoddess[Goddess.RED] ?: 0} roja · " +
                "${stats.activationsByGoddess[Goddess.YELLOW] ?: 0} amarilla",
        )
        StatsDetailRow(
            accent = DiosaPalette.Teal,
            label = "LISTAS SIN USAR",
            value = "${stats.readyUnusedTurns} ${if (stats.readyUnusedTurns == 1) "turno" else "turnos"} · " +
                "racha actual ${stats.currentWaitStreak} · " +
                "máx ${stats.longestWait} · ${stats.waitEpisodes} ${if (stats.waitEpisodes == 1) "espera" else "esperas"}",
        )
    }
}

@Composable
private fun StatsDetailRow(
    accent: Color,
    label: String,
    value: String,
) {
    Row(verticalAlignment = Alignment.Top) {
        DiamondBadge(accent, 5.dp, Modifier.padding(top = 6.dp))
        Spacer(Modifier.width(9.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, letterSpacing = 1.sp),
                color = accent,
            )
            Spacer(Modifier.height(1.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.bodySmall,
                color = DiosaPalette.TextSecondary,
            )
        }
    }
}

@Composable
private fun TimelineSection(
    run: RunState,
    onEditTurn: (Int) -> Unit,
) {
    SectionTitle(
        eyebrow = "MAPA DE LA CARRERA",
        title = "Los 78 turnos",
    )
    Spacer(Modifier.height(4.dp))
    Text(
        text = "Cada cuadrado es un turno. Las tiras de color indican x2, diosa y lista sin usar (automática); el borde dorado marca el turno actual.",
        style = MaterialTheme.typography.bodySmall,
        color = DiosaPalette.TextMuted,
    )
    Spacer(Modifier.height(12.dp))
    GlassCard(padding = androidx.compose.foundation.layout.PaddingValues(14.dp)) {
        RunTimeline(
            run = run,
            editable = true,
            onTurnClick = onEditTurn,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = "Toca cualquier turno alcanzado para revisarlo o corregir lo que registraste.",
            style = MaterialTheme.typography.bodySmall,
            color = DiosaPalette.TextMuted,
        )
    }
}
