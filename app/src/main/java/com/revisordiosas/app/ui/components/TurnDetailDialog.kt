package com.revisordiosas.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.revisordiosas.app.model.DoubleSource
import com.revisordiosas.app.model.Goddess
import com.revisordiosas.app.model.Grandmasters
import com.revisordiosas.app.model.RunState
import com.revisordiosas.app.model.TurnMarks
import com.revisordiosas.app.model.firstRuleViolation
import com.revisordiosas.app.model.fragmentTimeline
import com.revisordiosas.app.model.fragmentsBefore
import com.revisordiosas.app.ui.theme.DiosaPalette

/**
 * Diálogo para revisar o corregir lo registrado en un turno ya alcanzado.
 *
 * Aplica las reglas de rombos: x2 solo desde el turno 3 y hasta 6 rombos; una
 * diosa solo cuando la sabiduría está llena (u queda llena con la acción de
 * este turno). «Lista sin usar» no se marca: se muestra como estado automático.
 * Si el cambio deja inválido algún turno posterior, no se permite guardar.
 */
@Composable
fun TurnDetailDialog(
    run: RunState,
    turn: Int,
    onDismiss: () -> Unit,
    onSave: (TurnMarks) -> Unit,
) {
    val initial = remember(turn, run.marks) { run.marksAt(turn) }
    var doubleSource by remember(turn, run.marks) { mutableStateOf(initial.doubleSource) }
    var goddess by remember(turn, run.marks) { mutableStateOf(initial.goddess) }

    val isCurrent = turn == run.turn
    val specialRace = Grandmasters.specialRace(turn)
    val todayTitle = Grandmasters.todayTitle(turn)
    val todayDetail = Grandmasters.todayDetail(turn)

    val before = remember(run, turn, run.marks) { run.fragmentsBefore(turn) }
    val fullAtStart = before >= Grandmasters.FRAGMENTS_PER_WISDOM
    val canDoubleAtTurn = turn >= Grandmasters.FRAGMENTS_START_TURN &&
        before <= Grandmasters.FRAGMENTS_PER_WISDOM - 2
    val base = if (turn >= Grandmasters.FRAGMENTS_START_TURN) 1 else 0
    val localDouble = doubleSource?.takeIf { canDoubleAtTurn }
    val potential = if (fullAtStart) 0 else base + if (localDouble != null) 1 else 0
    val canActivateAtTurn = fullAtStart ||
        (potential > 0 && before + potential >= Grandmasters.FRAGMENTS_PER_WISDOM)

    fun updateDouble(newSource: DoubleSource?) {
        doubleSource = newSource?.takeIf { canDoubleAtTurn }
        // Si al quitar el x2 la sabiduría ya no se llena, la diosa deja de ser válida.
        val newLocalDouble = doubleSource
        val newPotential = if (fullAtStart) 0 else base + if (newLocalDouble != null) 1 else 0
        val stillCanActivate = fullAtStart ||
            (newPotential > 0 && before + newPotential >= Grandmasters.FRAGMENTS_PER_WISDOM)
        if (!stillCanActivate) goddess = null
    }

    val candidate = remember(run, turn, run.marks, doubleSource, goddess) {
        run.replaceMarks(turn, TurnMarks(doubleSource = doubleSource, goddess = goddess))
    }
    val error = remember(candidate) { candidate.firstRuleViolation() }
    val localInfo = remember(candidate, turn) { candidate.fragmentTimeline().getOrNull(turn - 1) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DiosaPalette.Surface,
        shape = RoundedCornerShape(28.dp),
        title = {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Turno $turn",
                        style = MaterialTheme.typography.titleLarge,
                        color = DiosaPalette.TextPrimary,
                    )
                    if (isCurrent) {
                        TagPill("Actual", DiosaPalette.Gold, leadingDiamond = true)
                    }
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = Grandmasters.dateLine(turn),
                    style = MaterialTheme.typography.bodySmall,
                    color = DiosaPalette.TextMuted,
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                when {
                    todayTitle != null && todayDetail != null -> {
                        NoticeBanner(
                            text = if (specialRace != null) {
                                "$todayTitle: $todayDetail Se celebra al terminar el turno y no entrega fragmentos."
                            } else {
                                "$todayTitle: $todayDetail"
                            },
                            accent = DiosaPalette.Gold,
                        )
                    }

                    specialRace != null -> {
                        NoticeBanner(
                            text = "$specialRace: se celebra al terminar el turno y no entrega fragmentos.",
                            accent = DiosaPalette.Gold,
                        )
                    }
                }

                if (turn < Grandmasters.FRAGMENTS_START_TURN) {
                    NoticeBanner(
                        text = "Los rombos empiezan en el turno 3. En los turnos 1 y 2 no hay x2 ni diosas.",
                        accent = DiosaPalette.Teal,
                    )
                }
                if (turn == Grandmasters.DEBUT_TURN) {
                    NoticeBanner(
                        text = "Make Debut es una carrera objetivo: si no estás en el tope de rombos, suele dar x2. Márcalo como Carrera.",
                        accent = DiosaPalette.Teal,
                    )
                }

                localInfo?.let { info ->
                    val accent = if (info.waiting) DiosaPalette.Teal else DiosaPalette.Gold
                    NoticeBanner(
                        text = "Rombos: ${info.before}/8 → ${info.after}/8. " + when {
                            info.waiting ->
                                "La sabiduría estaba llena al empezar el turno y no se activó: cuenta como lista sin usar (automático)."
                            info.activation ->
                                "Activas la sabiduría: se consumen los 8 rombos y este turno no suma rombos."
                            info.after >= Grandmasters.FRAGMENTS_PER_WISDOM ->
                                "La sabiduría queda llena al final de este turno."
                            info.gain == 2 ->
                                "Este turno suma 2 rombos por el x2."
                            else -> "Este turno suma ${info.gain} rombo."
                        },
                        accent = accent,
                    )
                }

                error?.let {
                    NoticeBanner(
                        text = "No se puede guardar: $it",
                        accent = DiosaPalette.Red,
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    GroupLabel(
                        title = "DOBLE x2",
                        accent = DiosaPalette.Gold,
                        hint = when {
                            !canDoubleAtTurn && turn < Grandmasters.FRAGMENTS_START_TURN -> "empiezan en el turno 3"
                            !canDoubleAtTurn && before >= Grandmasters.FRAGMENTS_PER_WISDOM -> "sabiduría llena: sin rombos"
                            !canDoubleAtTurn -> "con 7 rombos ya no salen dobles"
                            else -> "¿De dónde salió el doble?"
                        },
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TogglePill(
                            label = "Ninguno",
                            selected = doubleSource == null,
                            accent = DiosaPalette.TextSecondary,
                            onClick = { updateDouble(null) },
                            modifier = Modifier.weight(1f),
                            leadingDiamond = false,
                        )
                        TogglePill(
                            label = "Entreno",
                            selected = doubleSource == DoubleSource.TRAINING,
                            accent = DiosaPalette.Gold,
                            enabled = canDoubleAtTurn,
                            onClick = { updateDouble(DoubleSource.TRAINING) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TogglePill(
                            label = "Carrera",
                            selected = doubleSource == DoubleSource.RACE,
                            accent = DiosaPalette.Gold,
                            enabled = canDoubleAtTurn,
                            onClick = { updateDouble(DoubleSource.RACE) },
                            modifier = Modifier.weight(1f),
                        )
                        TogglePill(
                            label = "Otro",
                            selected = doubleSource == DoubleSource.OTHER,
                            accent = DiosaPalette.Gold,
                            enabled = canDoubleAtTurn,
                            onClick = { updateDouble(DoubleSource.OTHER) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    GroupLabel(
                        title = "DIOSA ACTIVADA",
                        accent = DiosaPalette.Violet,
                        hint = when {
                            canActivateAtTurn -> "sabiduría lista: elige color"
                            else -> "se activa con 8 rombos"
                        },
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TogglePill(
                            label = "Ninguna",
                            selected = goddess == null,
                            accent = DiosaPalette.TextSecondary,
                            onClick = { goddess = null },
                            modifier = Modifier.weight(1f),
                            leadingDiamond = false,
                        )
                        TogglePill(
                            label = "Azul",
                            selected = goddess == Goddess.BLUE,
                            accent = DiosaPalette.Blue,
                            enabled = canActivateAtTurn,
                            onClick = { goddess = Goddess.BLUE },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TogglePill(
                            label = "Roja",
                            selected = goddess == Goddess.RED,
                            accent = DiosaPalette.Red,
                            enabled = canActivateAtTurn,
                            onClick = { goddess = Goddess.RED },
                            modifier = Modifier.weight(1f),
                        )
                        TogglePill(
                            label = "Amarilla",
                            selected = goddess == Goddess.YELLOW,
                            accent = DiosaPalette.Yellow,
                            enabled = canActivateAtTurn,
                            onClick = { goddess = Goddess.YELLOW },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Text(
                        text = when {
                            canActivateAtTurn && before == 6 && localDouble == null ->
                                "Con 6 rombos necesitas marcar x2 en este turno para llenar la sabiduría."
                            canActivateAtTurn && !fullAtStart ->
                                "La acción de este turno llena la sabiduría; puedes activarla aquí mismo."
                            canActivateAtTurn ->
                                "La sabiduría está llena. Si no activas una diosa, este turno cuenta como lista sin usar."
                            else ->
                                "Aún no hay 8 rombos (${before}/8). La diosa solo se puede activar cuando la sabiduría está llena."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = DiosaPalette.TextMuted,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        TurnMarks(
                            doubleSource = doubleSource,
                            goddess = goddess,
                        ),
                    )
                },
                enabled = error == null,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DiosaPalette.Gold,
                    contentColor = DiosaPalette.Ink,
                    disabledContainerColor = DiosaPalette.SurfaceHigh,
                    disabledContentColor = DiosaPalette.TextDisabled,
                ),
            ) {
                Text(
                    text = "Guardar turno",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Cancelar",
                    style = MaterialTheme.typography.labelLarge,
                    color = DiosaPalette.TextSecondary,
                )
            }
        },
    )
}
