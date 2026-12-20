package com.revisordiosas.app.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.revisordiosas.app.R
import com.revisordiosas.app.floating.FloatingWidgetService
import com.revisordiosas.app.data.TrackerActions
import com.revisordiosas.app.data.TrackerRepository
import com.revisordiosas.app.model.RunState
import com.revisordiosas.app.ui.components.DiamondBadge
import com.revisordiosas.app.ui.components.TurnDetailDialog
import com.revisordiosas.app.ui.screens.CarreraScreen
import com.revisordiosas.app.ui.screens.GuiaScreen
import com.revisordiosas.app.ui.screens.HistorialScreen
import com.revisordiosas.app.ui.theme.DiosaPalette

private data class BottomTab(val label: String, val icon: Int)

private val TABS = listOf(
    BottomTab("Carrera", R.drawable.ic_tab_carrera),
    BottomTab("Historial", R.drawable.ic_tab_historial),
    BottomTab("Guía", R.drawable.ic_tab_guia),
)

@Composable
fun RevisoraApp() {
    val context = LocalContext.current
    val repo = remember { TrackerRepository.get(context) }
    val state by repo.state.collectAsState()

    var tab by rememberSaveable { mutableIntStateOf(0) }
    var detailTurn by remember { mutableStateOf<Int?>(null) }
    var showRestartDialog by remember { mutableStateOf(false) }
    var showClearHistoryDialog by remember { mutableStateOf(false) }

    val toast: (String) -> Unit = remember(context) {
        { message ->
            Toast.makeText(context.applicationContext, message, Toast.LENGTH_SHORT).show()
        }
    }

    val floatingActive by FloatingWidgetService.running.collectAsState()

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { /* si se deniega, el servicio flotante sigue funcionando sin notificación visible */ }

    // Al volver de Ajustes comprobamos el permiso real (algunos OEM devuelven
    // RESULT_CANCELED aunque el usuario lo haya concedido).
    val overlayPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) {
        if (Settings.canDrawOverlays(context)) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
            FloatingWidgetService.start(context)
            toast("Widget flotante activado")
        } else {
            toast("Sin permiso para mostrar sobre otras apps")
        }
    }

    val enableFloating: () -> Unit = {
        if (Settings.canDrawOverlays(context)) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
            FloatingWidgetService.start(context)
            toast("Widget flotante activado")
        } else {
            overlayPermissionLauncher.launch(
                Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:${context.packageName}"),
                ),
            )
        }
    }

    val disableFloating: () -> Unit = {
        FloatingWidgetService.stop(context)
        toast("Widget flotante oculto")
    }

    fun startRun() {
        val current = state.current
        if (current != null && current.hasProgress() && !current.isAtFinal) {
            showRestartDialog = true
        } else {
            detailTurn = null
            toast(TrackerActions.startNewRun(repo))
        }
    }

    BackHandler(enabled = tab != 0) { tab = 0 }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(DiosaPalette.BgTop, DiosaPalette.BgBottom),
                ),
            ),
    ) {
        BackgroundGlow()

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = { AppHeader() },
            bottomBar = {
                AppBottomBar(
                    selectedTab = tab,
                    onSelect = { selected -> tab = selected },
                )
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                when (tab) {
                    0 -> CarreraScreen(
                        current = state.current,
                        floatingActive = floatingActive,
                        onEnableFloating = enableFloating,
                        onDisableFloating = disableFloating,
                        onStart = { startRun() },
                        onNext = {
                            val message = TrackerActions.nextTurn(repo)
                            if (!message.startsWith("Turno ")) toast(message)
                        },
                        onDouble = { source ->
                            toast(TrackerActions.toggleDouble(repo, source))
                        },
                        onGoddess = { goddess ->
                            toast(TrackerActions.toggleGoddess(repo, goddess))
                        },
                        onReady = { toast(TrackerActions.toggleReady(repo)) },
                        onEditTurn = { turn -> detailTurn = turn },
                        onOpenGuide = { tab = 2 },
                    )

                    1 -> HistorialScreen(
                        history = state.history,
                        onClearHistory = { showClearHistoryDialog = true },
                        onGoToCarrera = { tab = 0 },
                    )

                    else -> GuiaScreen()
                }
            }
        }
    }

    val run = state.current
    val turnToEdit = detailTurn
    if (run != null && turnToEdit != null && turnToEdit in 1..run.turn) {
        TurnDetailDialog(
            run = run,
            turn = turnToEdit,
            onDismiss = { detailTurn = null },
            onSave = { marks ->
                val saved = repo.setMarks(turnToEdit, marks)
                detailTurn = null
                toast(if (saved) "Turno $turnToEdit actualizado" else "No se pudo guardar el turno")
            },
        )
    }

    if (showRestartDialog) {
        RestartRunDialog(
            current = state.current,
            onDismiss = { showRestartDialog = false },
            onConfirm = {
                showRestartDialog = false
                detailTurn = null
                toast(TrackerActions.startNewRun(repo))
            },
        )
    }

    if (showClearHistoryDialog) {
        ClearHistoryDialog(
            count = state.history.size,
            onDismiss = { showClearHistoryDialog = false },
            onConfirm = {
                showClearHistoryDialog = false
                repo.clearHistory()
                toast("Historial borrado")
            },
        )
    }
}

@Composable
private fun BackgroundGlow() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x557B62FF), Color.Transparent),
                center = Offset(width * 0.9f, height * 0.02f),
                radius = width * 0.85f,
            ),
            radius = width * 0.85f,
            center = Offset(width * 0.9f, height * 0.02f),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x22F6C453), Color.Transparent),
                center = Offset(0f, height * 0.62f),
                radius = width * 0.8f,
            ),
            radius = width * 0.8f,
            center = Offset(0f, height * 0.62f),
        )
    }
}

@Composable
private fun AppHeader() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .align(Alignment.Center)
                .padding(horizontal = 18.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(R.drawable.ic_logo),
                contentDescription = null,
                modifier = Modifier.size(40.dp),
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Revisora de Diosas",
                    style = MaterialTheme.typography.titleLarge,
                    color = DiosaPalette.TextPrimary,
                    maxLines = 1,
                )
                Text(
                    text = "GRANDMASTERS · 78 TURNOS",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 9.sp,
                        letterSpacing = 1.15.sp,
                    ),
                    color = DiosaPalette.Gold,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun AppBottomBar(
    selectedTab: Int,
    onSelect: (Int) -> Unit,
) {
    Surface(
        color = Color(0xF2100D1C),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Column {
            HorizontalDivider(color = DiosaPalette.OutlineSoft)
            NavigationBar(
                containerColor = Color.Transparent,
                tonalElevation = 0.dp,
            ) {
                TABS.forEachIndexed { index, item ->
                    val selected = selectedTab == index
                    NavigationBarItem(
                        selected = selected,
                        onClick = { onSelect(index) },
                        icon = {
                            Icon(
                                painter = painterResource(item.icon),
                                contentDescription = null,
                                modifier = Modifier.size(23.dp),
                            )
                        },
                        label = {
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            )
                        },
                        alwaysShowLabel = true,
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = DiosaPalette.Gold,
                            selectedTextColor = DiosaPalette.Gold,
                            indicatorColor = Color(0xFF2B2346),
                            unselectedIconColor = DiosaPalette.TextMuted,
                            unselectedTextColor = DiosaPalette.TextMuted,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun RestartRunDialog(
    current: RunState?,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DiosaPalette.Surface,
        shape = RoundedCornerShape(28.dp),
        icon = { DiamondBadge(DiosaPalette.Gold, 12.dp) },
        title = {
            Text(
                text = "¿Iniciar una nueva carrera?",
                style = MaterialTheme.typography.titleLarge,
                color = DiosaPalette.TextPrimary,
            )
        },
        text = {
            Text(
                text = "La carrera actual (turno ${current?.turn ?: 1} de 78) se guardará en el historial si tiene progreso. Después empezarás de nuevo en el turno 1.",
                style = MaterialTheme.typography.bodyMedium,
                color = DiosaPalette.TextSecondary,
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DiosaPalette.Gold,
                    contentColor = DiosaPalette.Ink,
                ),
            ) {
                Text(
                    text = "Iniciar nueva",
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

@Composable
private fun ClearHistoryDialog(
    count: Int,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DiosaPalette.Surface,
        shape = RoundedCornerShape(28.dp),
        icon = { DiamondBadge(DiosaPalette.Red, 12.dp) },
        title = {
            Text(
                text = "¿Borrar el historial?",
                style = MaterialTheme.typography.titleLarge,
                color = DiosaPalette.TextPrimary,
            )
        },
        text = {
            Text(
                text = "Se eliminarán ${if (count == 1) "la carrera guardada" else "las $count carreras guardadas"}. La carrera actual no se toca.",
                style = MaterialTheme.typography.bodyMedium,
                color = DiosaPalette.TextSecondary,
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DiosaPalette.Red,
                    contentColor = DiosaPalette.Ink,
                ),
            ) {
                Text(
                    text = "Borrar historial",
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
