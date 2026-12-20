package com.revisordiosas.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.unit.sp
import com.revisordiosas.app.model.DoubleSource
import com.revisordiosas.app.model.Goddess
import com.revisordiosas.app.model.Grandmasters
import com.revisordiosas.app.model.RunState
import com.revisordiosas.app.model.TurnMarks
import com.revisordiosas.app.ui.theme.DiosaPalette
import com.revisordiosas.app.ui.theme.goddessColor

/**
 * Diálogo para revisar o corregir lo registrado en un turno ya alcanzado.
 * Mantiene la misma regla que el widget: una diosa activada en el turno no
 * puede contar a la vez como "lista sin usar".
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
    var ready by remember(turn, run.marks) { mutableStateOf(initial.readyUnused) }

    val isCurrent = turn == run.turn
    val specialRace = Grandmasters.specialRace(turn)
    val todayTitle = Grandmasters.todayTitle(turn)
    val todayDetail = Grandmasters.todayDetail(turn)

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
                        text = "Los fragmentos (rombos) empiezan a caer en el turno 3. En los turnos 1 y 2 todavía no hay dobles.",
                        accent = DiosaPalette.Teal,
                    )
                }
                if (turn == Grandmasters.DEBUT_TURN) {
                    NoticeBanner(
                        text = "Make Debut es una carrera objetivo: si no estás en el tope de fragmentos, suele dar x2. Márcalo como Carrera.",
                        accent = DiosaPalette.Teal,
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    GroupLabel(
                        title = "DOBLE x2",
                        accent = DiosaPalette.Gold,
                        hint = "¿De dónde salió el doble?",
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TogglePill(
                            label = "Ninguno",
                            selected = doubleSource == null,
                            accent = DiosaPalette.TextSecondary,
                            onClick = { doubleSource = null },
                            modifier = Modifier.weight(1f),
                            leadingDiamond = false,
                        )
                        TogglePill(
                            label = "Entreno",
                            selected = doubleSource == DoubleSource.TRAINING,
                            accent = DiosaPalette.Gold,
                            onClick = { doubleSource = DoubleSource.TRAINING },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TogglePill(
                            label = "Carrera",
                            selected = doubleSource == DoubleSource.RACE,
                            accent = DiosaPalette.Gold,
                            onClick = { doubleSource = DoubleSource.RACE },
                            modifier = Modifier.weight(1f),
                        )
                        TogglePill(
                            label = "Otro",
                            selected = doubleSource == DoubleSource.OTHER,
                            accent = DiosaPalette.Gold,
                            onClick = { doubleSource = DoubleSource.OTHER },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    GroupLabel(
                        title = "DIOSA ACTIVADA",
                        accent = DiosaPalette.Violet,
                        hint = "¿Qué sabiduría usaste?",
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
                            onClick = {
                                goddess = Goddess.BLUE
                                ready = false
                            },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TogglePill(
                            label = "Roja",
                            selected = goddess == Goddess.RED,
                            accent = DiosaPalette.Red,
                            onClick = {
                                goddess = Goddess.RED
                                ready = false
                            },
                            modifier = Modifier.weight(1f),
                        )
                        TogglePill(
                            label = "Amarilla",
                            selected = goddess == Goddess.YELLOW,
                            accent = DiosaPalette.Yellow,
                            onClick = {
                                goddess = Goddess.YELLOW
                                ready = false
                            },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    GroupLabel(
                        title = "LISTA SIN USAR",
                        accent = DiosaPalette.Teal,
                        hint = "estaba lista y no la activaste",
                    )
                    TogglePill(
                        label = "La sabiduría estaba lista y no la activé en este turno",
                        selected = ready,
                        accent = DiosaPalette.Teal,
                        enabled = goddess == null,
                        onClick = { ready = !ready },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text(
                        text = when {
                            goddess != null -> "Ya activaste una diosa en este turno; no puede contar también como lista sin usar."
                            ready -> "Marcado: la sabiduría estaba lista y no se activó. Si luego la activas en otro turno, ese otro turno se marca como diosa."
                            else -> "Márcalo en cada turno en que la sabiduría estuvo lista y decidiste esperar. Al activarla, la lista del turno de activación se limpia automáticamente."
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
                            readyUnused = ready,
                        ).normalized(),
                    )
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DiosaPalette.Gold,
                    contentColor = DiosaPalette.Ink,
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
