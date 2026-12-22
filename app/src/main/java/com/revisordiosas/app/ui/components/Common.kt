package com.revisordiosas.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.revisordiosas.app.model.DoubleSource
import com.revisordiosas.app.model.Goddess
import com.revisordiosas.app.model.Grandmasters
import com.revisordiosas.app.model.TurnMarks
import com.revisordiosas.app.ui.theme.DiosaPalette
import com.revisordiosas.app.ui.theme.goddessColor
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Columna desplazable con ancho máximo, usada por las tres pestañas. */
@Composable
fun ScreenColumn(content: @Composable ColumnScope.() -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .padding(start = 18.dp, end = 18.dp, top = 6.dp, bottom = 28.dp),
            content = content,
        )
    }
}

@Composable
fun DiamondBadge(
    color: Color,
    size: Dp = 8.dp,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(size)
            .rotate(45f)
            .background(color, RoundedCornerShape(2.dp)),
    )
}

@Composable
fun TagPill(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
    leadingDiamond: Boolean = false,
) {
    val shape = RoundedCornerShape(999.dp)
    Row(
        modifier = modifier
            .clip(shape)
            .background(color.copy(alpha = 0.13f))
            .border(1.dp, color.copy(alpha = 0.30f), shape)
            .padding(horizontal = 9.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        if (leadingDiamond) DiamondBadge(color, 5.dp)
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 11.sp,
                lineHeight = 14.sp,
                letterSpacing = 0.1.sp,
            ),
            color = color,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
        )
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    padding: PaddingValues = PaddingValues(18.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(26.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(DiosaPalette.SurfaceHigh, DiosaPalette.Surface),
                ),
            )
            .border(1.dp, DiosaPalette.OutlineSoft, shape)
            .padding(padding),
        content = content,
    )
}

@Composable
fun SectionTitle(
    eyebrow: String,
    title: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Bottom,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = eyebrow.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = DiosaPalette.Gold,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = DiosaPalette.TextPrimary,
            )
        }
        trailing?.invoke()
    }
}

@Composable
fun OrnamentDivider(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        HorizontalDivider(modifier = Modifier.weight(1f), color = DiosaPalette.OutlineSoft)
        DiamondBadge(DiosaPalette.Gold.copy(alpha = 0.8f), 6.dp, Modifier.padding(horizontal = 10.dp))
        HorizontalDivider(modifier = Modifier.weight(1f), color = DiosaPalette.OutlineSoft)
    }
}

@Composable
fun GroupLabel(
    title: String,
    accent: Color,
    hint: String? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DiamondBadge(accent, 6.dp)
        Spacer(Modifier.width(7.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = accent,
        )
        if (hint != null) {
            Spacer(Modifier.width(8.dp))
            Text(
                text = hint,
                style = MaterialTheme.typography.bodySmall,
                color = DiosaPalette.TextMuted,
            )
        }
    }
}

/**
 * Botón con forma de píldora para marcar/desmarcar dobles y diosas.
 * [blocked] lo pinta apagado cuando las reglas de rombos no permiten esa
 * opción, pero sigue siendo pulsable para explicar el motivo con un aviso.
 */
@Composable
fun TogglePill(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    blocked: Boolean = false,
    leadingDiamond: Boolean = true,
) {
    val shape = RoundedCornerShape(14.dp)
    val background = when {
        selected -> accent
        enabled && !blocked -> DiosaPalette.SurfaceHigh
        else -> DiosaPalette.SurfaceInset
    }
    val contentColor = when {
        selected -> DiosaPalette.Ink
        enabled && !blocked -> DiosaPalette.TextPrimary
        else -> DiosaPalette.TextDisabled
    }
    val borderColor = when {
        selected -> accent
        enabled && !blocked -> DiosaPalette.OutlineSoft
        else -> DiosaPalette.SurfaceInset
    }
    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(background)
            .border(1.dp, borderColor, shape)
            .semantics {
                this.selected = selected
                stateDescription = if (selected) "Activado" else "Desactivado"
            }
            .clickable(
                enabled = enabled,
                role = Role.Checkbox,
                onClick = onClick,
            )
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        if (leadingDiamond) {
            DiamondBadge(if (selected) DiosaPalette.Ink else accent, 5.dp)
            Spacer(Modifier.width(6.dp))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp, lineHeight = 15.sp),
            color = contentColor,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            maxLines = 2,
        )
    }
}

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leading: (@Composable () -> Unit)? = null,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(52.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = DiosaPalette.Gold,
            contentColor = DiosaPalette.Ink,
            disabledContainerColor = DiosaPalette.SurfaceHigh,
            disabledContentColor = DiosaPalette.TextDisabled,
        ),
        contentPadding = PaddingValues(horizontal = 16.dp),
    ) {
        if (leading != null) {
            leading()
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leading: (@Composable () -> Unit)? = null,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(52.dp),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, DiosaPalette.Violet.copy(alpha = 0.55f)),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = DiosaPalette.SurfaceHigh.copy(alpha = 0.7f),
            contentColor = DiosaPalette.TextPrimary,
            disabledContentColor = DiosaPalette.TextDisabled,
        ),
        contentPadding = PaddingValues(horizontal = 14.dp),
    ) {
        if (leading != null) {
            leading()
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

/** Chip compacto de selección única para ajustes (fondo, tamaño). */
@Composable
fun ChoiceChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accent: Color = DiosaPalette.Gold,
    enabled: Boolean = true,
) {
    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier = modifier
            .height(36.dp)
            .clip(shape)
            .background(if (selected) accent else DiosaPalette.SurfaceInset)
            .border(1.dp, if (selected) accent else DiosaPalette.OutlineSoft, shape)
            .semantics {
                this.selected = selected
                stateDescription = if (selected) "Seleccionado" else "No seleccionado"
            }
            .clickable(enabled = enabled, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp, lineHeight = 14.sp),
            color = if (selected) DiosaPalette.Ink else DiosaPalette.TextSecondary,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
        )
    }
}

/** Botón compacto para tarjetas y controles del widget flotante. */
@Composable
fun CompactButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    filled: Boolean = true,
    accent: Color = DiosaPalette.Gold,
    enabled: Boolean = true,
) {
    val shape = RoundedCornerShape(12.dp)
    val content: @Composable () -> Unit = {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
            fontWeight = FontWeight.SemiBold,
        )
    }
    if (filled) {
        Button(
            onClick = onClick,
            enabled = enabled,
            modifier = modifier.height(40.dp),
            shape = shape,
            colors = ButtonDefaults.buttonColors(
                containerColor = accent,
                contentColor = DiosaPalette.Ink,
                disabledContainerColor = DiosaPalette.SurfaceHigh,
                disabledContentColor = DiosaPalette.TextDisabled,
            ),
            contentPadding = PaddingValues(horizontal = 12.dp),
            content = { content() },
        )
    } else {
        OutlinedButton(
            onClick = onClick,
            enabled = enabled,
            modifier = modifier.height(40.dp),
            shape = shape,
            border = BorderStroke(1.dp, accent.copy(alpha = 0.6f)),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = DiosaPalette.SurfaceHigh.copy(alpha = 0.7f),
                contentColor = DiosaPalette.TextPrimary,
                disabledContentColor = DiosaPalette.TextDisabled,
            ),
            contentPadding = PaddingValues(horizontal = 12.dp),
            content = { content() },
        )
    }
}

@Composable
fun TextLink(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = DiosaPalette.Gold,
) {
    TextButton(
        onClick = onClick,
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = color,
        )
    }
}

/** Chips compactos con lo que está marcado en un turno. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MarkChips(
    marks: TurnMarks,
    modifier: Modifier = Modifier,
    waiting: Boolean = false,
) {
    if (marks.isEmpty && !waiting) return
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        marks.doubleSource?.let { source ->
            TagPill(source.fullLabel, DiosaPalette.Gold, leadingDiamond = true)
        }
        marks.goddess?.let { goddess ->
            TagPill(goddess.fullLabel, goddessColor(goddess), leadingDiamond = true)
        }
        if (waiting) {
            TagPill("Lista sin usar (auto)", DiosaPalette.Teal, leadingDiamond = true)
        }
    }
}

/** Fila de viñeta con rombo de color. */
@Composable
fun BulletRow(
    text: String,
    accent: Color = DiosaPalette.Gold,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        DiamondBadge(accent, 5.dp, Modifier.padding(top = 6.dp))
        Spacer(Modifier.width(10.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = DiosaPalette.TextSecondary,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
fun NoticeBanner(
    text: String,
    accent: Color = DiosaPalette.Teal,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(accent.copy(alpha = 0.09f))
            .border(1.dp, accent.copy(alpha = 0.26f), shape)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.Top,
    ) {
        DiamondBadge(accent, 6.dp, Modifier.padding(top = 5.dp))
        Spacer(Modifier.width(9.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = DiosaPalette.TextSecondary,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
fun AppFooter(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth().padding(top = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        OrnamentDivider(Modifier.fillMaxWidth(0.55f))
        Spacer(Modifier.height(12.dp))
        Text(
            text = "Hecha para jugar Grandmasters en el móvil.",
            style = MaterialTheme.typography.bodySmall,
            color = DiosaPalette.TextMuted,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = "App no oficial · sin conexión · sin permisos · v1.0.0",
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
            color = DiosaPalette.TextDisabled,
            textAlign = TextAlign.Center,
        )
    }
}

fun formatRunDate(millis: Long): String {
    val formatter = DateTimeFormatter.ofPattern("d MMM yyyy · HH:mm", Locale.forLanguageTag("es-ES"))
    return Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).format(formatter)
}

fun formatShortDate(millis: Long): String {
    val formatter = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.forLanguageTag("es-ES"))
    return Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).format(formatter)
}

fun DoubleSource.shortDescription(): String = when (this) {
    DoubleSource.TRAINING -> "amistad / entrenamiento"
    DoubleSource.RACE -> "carrera objetivo"
    DoubleSource.OTHER -> "descanso, salida u otra carrera"
}

fun Goddess.legendTitle(): String = "$fullLabel · $godName"

fun turnMilestoneLabel(turn: Int): String? = Grandmasters.todayTitle(turn)
