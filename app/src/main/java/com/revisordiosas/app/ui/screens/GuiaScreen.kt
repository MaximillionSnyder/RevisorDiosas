package com.revisordiosas.app.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.revisordiosas.app.R
import com.revisordiosas.app.model.Goddess
import com.revisordiosas.app.model.Grandmasters
import com.revisordiosas.app.ui.components.AppFooter
import com.revisordiosas.app.ui.components.BulletRow
import com.revisordiosas.app.ui.components.DiamondBadge
import com.revisordiosas.app.ui.components.GlassCard
import com.revisordiosas.app.ui.components.GroupLabel
import com.revisordiosas.app.ui.components.NoticeBanner
import com.revisordiosas.app.ui.components.ScreenColumn
import com.revisordiosas.app.ui.components.SectionTitle
import com.revisordiosas.app.ui.components.TagPill
import com.revisordiosas.app.ui.theme.DiosaPalette
import com.revisordiosas.app.ui.theme.goddessColor

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GuiaScreen() {
    val uriHandler = LocalUriHandler.current

    ScreenColumn {
        SectionTitle(
            eyebrow = "GUÍA RÁPIDA",
            title = "Todo lo que necesitas saber",
        )
        Spacer(Modifier.height(12.dp))

        GlassCard(padding = PaddingValues(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(R.drawable.ic_logo),
                    contentDescription = null,
                    modifier = Modifier.size(46.dp),
                )
                Spacer(Modifier.width(11.dp))
                Column {
                    Text(
                        text = "LA IDEA EN 30 SEGUNDOS",
                        style = MaterialTheme.typography.labelSmall,
                        color = DiosaPalette.Gold,
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "Grandmasters en 1 minuto",
                        style = MaterialTheme.typography.titleLarge,
                        color = DiosaPalette.TextPrimary,
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = "Entrenas dentro de una realidad virtual del grupo Satono. Cada acción desde el turno 3 te da fragmentos de conocimiento (los rombos) de tres colores. Con 8 fragmentos se forma la sabiduría de una diosa: tú decides cuándo activarla, obtienes un efecto de un solo turno y subes su nivel para siempre.",
                style = MaterialTheme.typography.bodyMedium,
                color = DiosaPalette.TextSecondary,
            )
            Spacer(Modifier.height(12.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                TagPill("78 turnos", DiosaPalette.Gold, leadingDiamond = true)
                TagPill("3 diosas", DiosaPalette.Violet, leadingDiamond = true)
                TagPill("8 fragmentos = 1 sabiduría", DiosaPalette.Teal, leadingDiamond = true)
                TagPill("5 turnos extra + final", DiosaPalette.Blue, leadingDiamond = true)
            }
        }

        Spacer(Modifier.height(16.dp))
        GuideCard(eyebrow = "CALENDARIO", title = "Los 78 turnos", accent = DiosaPalette.Gold) {
            Text(
                text = "Tres años de 24 turnos (enero a diciembre), más 5 turnos extra después de la SWBC y la carrera final. Make Debut cae en el turno 12 (junio, 2.ª mitad).",
                style = MaterialTheme.typography.bodySmall,
                color = DiosaPalette.TextMuted,
            )
            Spacer(Modifier.height(10.dp))
            ScheduleRow("3", "Empiezan los fragmentos", "Desde este turno, cada acción puede darte rombos.")
            ScheduleRow("12", "Make Debut", "Primera carrera objetivo de todas las umas.")
            ScheduleRow("24", "GUR · Grow Up Race", "Carrera especial al terminar el turno.")
            ScheduleRow("37–40", "Campamento de verano", "Cuatro turnos de campamento en Clásico.")
            ScheduleRow("48", "WBC · World Breeders' Cup", "Carrera especial al terminar el turno.")
            ScheduleRow("61–64", "Campamento de verano", "Cuatro turnos de campamento en Senior.")
            ScheduleRow("72", "SWBC · Super World Breeders' Cup", "Carrera especial al terminar el turno.")
            ScheduleRow("73–77", "5 turnos extra", "Entrenamiento antes de la final.")
            ScheduleRow("78", "Final de Grandmasters", "La carrera contra las tres diosas.")
            Spacer(Modifier.height(8.dp))
            NoticeBanner(
                text = "Las carreras GUR, WBC y SWBC se celebran después de la acción del turno. El turno 78 es solo la final. Ojo: las metas que solo piden fans no entregan fragmentos.",
                accent = DiosaPalette.Gold,
            )
        }

        Spacer(Modifier.height(16.dp))
        GuideCard(eyebrow = "FRAGMENTOS (ROMBOS)", title = "Cómo caen y cuándo son x2", accent = DiosaPalette.Gold) {
            Text(
                text = "Cada acción desde el turno 3 te da 1 fragmento; los dobles dan 2 iguales. Dos fragmentos forman un cristal y ocho completan la sabiduría de una diosa.",
                style = MaterialTheme.typography.bodyMedium,
                color = DiosaPalette.TextSecondary,
            )
            Spacer(Modifier.height(10.dp))
            BulletRow("Carreras objetivo: siempre x2 (si no estás en el tope).", accent = DiosaPalette.Gold)
            Spacer(Modifier.height(7.dp))
            BulletRow("Entrenamiento de amistad (arcoíris): suele dar x2; en Wit es aleatorio.", accent = DiosaPalette.Gold)
            Spacer(Modifier.height(7.dp))
            BulletRow("Entrenamiento normal: nunca da x2.", accent = DiosaPalette.Gold)
            Spacer(Modifier.height(7.dp))
            BulletRow("Descanso, salida u otras carreras: a veces dan x2.", accent = DiosaPalette.Gold)
            Spacer(Modifier.height(7.dp))
            BulletRow("Si tienes 7 fragmentos ya no salen dobles; con 8 no sale ninguno hasta que actives la sabiduría.", accent = DiosaPalette.Teal)
            Spacer(Modifier.height(10.dp))
            NoticeBanner(
                text = "Tope: si una carrera objetivo te pilla con 7 fragmentos, el doble se queda en 1; si te pilla con 8, no se gana ninguno. Por eso conviene activar la sabiduría antes de una carrera objetivo si puedes.",
                accent = DiosaPalette.Teal,
            )
            Spacer(Modifier.height(10.dp))
            BulletRow("La app suma 1 rombo por turno desde el turno 3 y 2 cuando marcas un x2. Al llegar a 8 llena la barra:", accent = DiosaPalette.Gold)
            Spacer(Modifier.height(7.dp))
            BulletRow("Con 7 u 8 rombos bloquea los x2; con menos de 8 bloquea las diosas; al activar una diosa consume los 8 y ese turno ya no suma rombos.", accent = DiosaPalette.Gold)
            Spacer(Modifier.height(7.dp))
            BulletRow("El color de la sabiduría no se calcula: el jugador elige qué diosa activó. Los fragmentos extra de la carta «Progenitors and Guides» no se registran aparte.", accent = DiosaPalette.TextSecondary)
            Spacer(Modifier.height(10.dp))
            Text(
                text = "¿De qué color sale la sabiduría? Manda el 1.º y el 5.º fragmento: si coinciden, sale ese color; si no, gana el que más veces aparezca de esos dos en la fila (empate = aleatorio). El tercer color no cuenta.",
                style = MaterialTheme.typography.bodySmall,
                color = DiosaPalette.TextMuted,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "En el widget flotante: un doble de amistad es «x2 Entreno», una carrera objetivo es «x2 Carrera». Descansos, salidas u otras carreras van como «x2 Otro» desde la app.",
                style = MaterialTheme.typography.bodySmall,
                color = DiosaPalette.TextMuted,
            )
        }

        Spacer(Modifier.height(16.dp))
        GuideCard(eyebrow = "LAS TRES DIOSAS", title = "Efecto de un turno y para qué sirve", accent = DiosaPalette.Violet) {
            Text(
                text = "Cada sabiduría sube el nivel de su diosa (hasta 5) y activa un efecto de un solo turno. El nivel da bonos permanentes; elegir cuándo activarla es la decisión clave.",
                style = MaterialTheme.typography.bodyMedium,
                color = DiosaPalette.TextSecondary,
            )
            Spacer(Modifier.height(12.dp))
            Goddess.entries.forEachIndexed { index, goddess ->
                Row(verticalAlignment = Alignment.Top) {
                    DiamondBadge(goddessColor(goddess), 9.dp, Modifier.padding(top = 4.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                        ) {
                            Text(
                                text = goddess.fullLabel,
                                style = MaterialTheme.typography.titleMedium,
                                color = goddessColor(goddess),
                            )
                            Text(
                                text = goddess.godName,
                                style = MaterialTheme.typography.bodySmall,
                                color = DiosaPalette.TextMuted,
                            )
                        }
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = goddess.oneTurnEffect,
                            style = MaterialTheme.typography.bodySmall,
                            color = DiosaPalette.TextSecondary,
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = goddess.tip,
                            style = MaterialTheme.typography.bodySmall,
                            color = DiosaPalette.TextMuted,
                        )
                    }
                }
                if (index != Goddess.entries.lastIndex) {
                    Spacer(Modifier.height(10.dp))
                    HorizontalDivider(color = DiosaPalette.OutlineSoft)
                    Spacer(Modifier.height(10.dp))
                }
            }
            Spacer(Modifier.height(12.dp))
            NoticeBanner(
                text = "La diosa roja da +35 % de stats en carreras: se busca tenerla lista para el final de diciembre (GUR, WBC y SWBC). La azul ayuda a subir lazos al principio; la amarilla brilla en campamentos o con muchas cartas juntas.",
                accent = DiosaPalette.Gold,
            )
        }

        Spacer(Modifier.height(16.dp))
        GuideCard(eyebrow = "LISTA SIN USAR", title = "Por qué se cuentan esos turnos", accent = DiosaPalette.Teal) {
            Text(
                text = "Cuando juntas 8 fragmentos, la sabiduría queda lista. Si no la activas, no puedes seguir recogiendo fragmentos: cada turno de espera es una oportunidad perdida. La app los cuenta por separado para que veas cuánto estás esperando.",
                style = MaterialTheme.typography.bodyMedium,
                color = DiosaPalette.TextSecondary,
            )
            Spacer(Modifier.height(10.dp))
            BulletRow("No hay que marcar nada: si la sabiduría está llena al empezar el turno y no activas una diosa, ese turno cuenta como lista sin usar.", accent = DiosaPalette.Teal)
            Spacer(Modifier.height(7.dp))
            BulletRow("En el widget flotante, el cuadrado «Lista sin usar» se ilumina solo en los turnos de espera. Si lo tocas, solo te informa; no se puede anotar a mano.", accent = DiosaPalette.Teal)
            Spacer(Modifier.height(7.dp))
            BulletRow("Si activas una diosa en ese turno, ese turno no cuenta como espera: se consumen los 8 rombos y el siguiente turno empieza de 0.", accent = DiosaPalette.Teal)
            Spacer(Modifier.height(7.dp))
            BulletRow("En el resumen ves el total de turnos de espera, la racha actual, la espera más larga y cuántos episodios hubo.", accent = DiosaPalette.Teal)
            Spacer(Modifier.height(10.dp))
            NoticeBanner(
                text = "Ejemplo: si la sabiduría se llena al final del turno 10 y la activas en el 13, los turnos 11 y 12 cuentan como lista sin usar (2 turnos de espera) y el 13 como diosa. Si la activas en el mismo turno 10, no hay espera.",
                accent = DiosaPalette.Teal,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Esperar puede valer la pena si se acerca un campamento, si el turno tiene pocas cartas o si buscas usar la roja en diciembre. La app no decide por ti: solo te muestra cuánto estás esperando.",
                style = MaterialTheme.typography.bodySmall,
                color = DiosaPalette.TextMuted,
            )
        }

        Spacer(Modifier.height(16.dp))
        GuideCard(eyebrow = "WIDGET FLOTANTE", title = "Sobre el juego, sin ocupar la pantalla", accent = DiosaPalette.Violet) {
            Text(
                text = "En la pestaña Carrera pulsa Activar en la tarjeta «Widget flotante». Android pedirá permiso para mostrar sobre otras apps; concédelo y vuelve a la app. Aparecerá un panel pequeño con los ocho cuadrados, encima de lo que tengas abierto.",
                style = MaterialTheme.typography.bodyMedium,
                color = DiosaPalette.TextSecondary,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "La cabecera muestra los rombos que llevas (Rombos X/8): con la barra llena los x2 se apagan y solo puedes activar una diosa; al activarla, ese turno no suma rombos y el siguiente empieza de 0. Al marcar un x2 o una diosa la app avanza sola al siguiente turno (salvo el x2 que llena la sabiduría y te deja elegir diosa). Arrástralo desde la cabecera para moverlo. Pulsa — para colapsarlo en un rombo de 58 dp; toca el rombo para volver a abrirlo. Pulsa × (o «Cerrar» en la notificación) para apagarlo.",
                style = MaterialTheme.typography.bodyMedium,
                color = DiosaPalette.TextSecondary,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "En la tarjeta «Widget flotante» de la app también eliges Fondo (Sólido o Translúcido) y Tamaño (Pequeño, Mediano o Grande). Se aplican al instante al panel flotante y se recuerdan; la burbuja colapsada sigue midiendo 58 dp. El modo translúcido deja ver el juego a través del panel sin bajar la opacidad del texto.",
                style = MaterialTheme.typography.bodyMedium,
                color = DiosaPalette.TextSecondary,
            )
            Spacer(Modifier.height(11.dp))
            WidgetActionRow(
                "Iniciar",
                "Empieza en el turno 1 al instante, con un solo toque. Si hay una carrera en curso, primero se archiva en el historial y luego empieza la nueva; si la carrera ya terminó, empieza una nueva directa.",
                DiosaPalette.Violet,
            )
            WidgetActionRow(
                "Turno +1",
                "Solo hace falta cuando no marcas ninguna opción (turno de espera) o cuando un x2 llena la sabiduría y decides no activar una diosa. Al marcar x2 o una diosa la app avanza sola al siguiente turno. Los turnos son incrementales: no se puede saltar ni retroceder; al llegar al 78 se detiene.",
                DiosaPalette.Gold,
            )
            WidgetActionRow(
                "x2 Entreno / x2 Carrera",
                "Marcan que el turno actual tuvo un doble de fragmentos (2 rombos) y la app avanza sola al siguiente turno. Solo se pueden marcar desde el turno 3 y con 6 rombos o menos: con 7 ya no salen dobles y con 8 no se gana ninguno. Si el x2 llena la sabiduría (6 rombos), la app se queda en el turno: puedes activar una diosa o pulsar Turno +1 para dejarla esperando.",
                DiosaPalette.Gold,
            )
            WidgetActionRow(
                "Diosa azul / roja / amarilla",
                "Registran qué sabiduría activaste y la app avanza sola al siguiente turno. Solo se puede marcar una diosa cuando la sabiduría está llena (u queda llena con la acción de este turno).",
                DiosaPalette.Violet,
            )
            WidgetActionRow(
                "Lista sin usar",
                "Es automático: se ilumina cuando la sabiduría estaba llena al empezar el turno y no activaste una diosa. No se marca a mano; si lo tocas, solo informa y no avanza. Mientras esperas, los x2 siguen bloqueados y para pasar de turno usas Turno +1.",
                DiosaPalette.Teal,
            )
            Spacer(Modifier.height(8.dp))
            NoticeBanner(
                text = "Avance automático: marcar un x2 o una diosa aplica la marca y pasa solo al siguiente turno. La única pausa es el x2 que llena la sabiduría con 6 rombos, porque aún puedes elegir activar una diosa en ese mismo turno o dejar la espera con Turno +1. En el turno 78 no hay siguiente: Iniciar archiva la carrera.",
                accent = DiosaPalette.Gold,
            )
            Spacer(Modifier.height(8.dp))
            NoticeBanner(
                text = "«x2 Otro» (descanso, salida u otra carrera) se marca desde la app y sigue las mismas reglas, incluido el avance automático. En el mapa puedes corregir cualquier turno pasado, aunque el widget flotante solo actúa sobre el turno actual.",
                accent = DiosaPalette.Violet,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "También hay un widget de inicio opcional de 4×2 (mantén pulsado en la pantalla de inicio → Widgets → Revisora de Diosas). El flotante es el pensado para usar durante la partida.",
                style = MaterialTheme.typography.bodySmall,
                color = DiosaPalette.TextMuted,
            )
        }

        Spacer(Modifier.height(16.dp))
        GuideCard(eyebrow = "FUENTES Y AVISO", title = "Investigación y créditos", accent = DiosaPalette.Gold) {
            Text(
                text = "Los datos de esta app salen de guías de la comunidad y de la web oficial; no hay datos extraídos del juego.",
                style = MaterialTheme.typography.bodySmall,
                color = DiosaPalette.TextMuted,
            )
            Spacer(Modifier.height(6.dp))
            SourceLink(
                title = "GameTora · Grandmasters Scenario",
                description = "Fragmentos, sabidurías, niveles, bonos y carreras especiales (en inglés).",
                url = "https://gametora.com/umamusume/grand-masters",
                onOpen = { uriHandler.openUri(it) },
            )
            SourceLink(
                title = "Latinuma · Guía de escenarios",
                description = "Resumen de Grand Masters en español: diosas, fragmentos y carreras.",
                url = "https://latinuma.com/guia-escenarios.html",
                onOpen = { uriHandler.openUri(it) },
            )
            SourceLink(
                title = "Kamigame · グランドマスターズ攻略",
                description = "Guía japonesa de estrategia y tiempos recomendados de sabiduría.",
                url = "https://kamigame.jp/umamusume/page/251718874821586120.html",
                onOpen = { uriHandler.openUri(it) },
            )
            SourceLink(
                title = "Game8 · グランドマスターズの攻略",
                description = "Guía japonesa del sistema, topes de fragmentos y carreras.",
                url = "https://game8.jp/umamusume/510269",
                onOpen = { uriHandler.openUri(it) },
            )
            SourceLink(
                title = "Nota de análisis · 78 turnos",
                description = "Cálculo de turnos de Grandmasters que confirma los 78 turnos y el calendario.",
                url = "https://note.com/tansui_carbs/n/n9a07437a914a",
                onOpen = { uriHandler.openUri(it) },
            )
            SourceLink(
                title = "Web oficial de Umamusume",
                description = "Página oficial del escenario: las carreras de fin de año van después del turno.",
                url = "https://umamusume.jp/contents/game/scenario/grandmasters/",
                onOpen = { uriHandler.openUri(it) },
            )
            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = DiosaPalette.OutlineSoft)
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Revisora de Diosas es una app personal no oficial, sin afiliación con Cygames. No usa internet ni pide permisos: todos tus registros se quedan en tu teléfono.",
                style = MaterialTheme.typography.bodySmall,
                color = DiosaPalette.TextSecondary,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Versión 1.0.0 · Hecha para uso personal.",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = DiosaPalette.TextDisabled,
            )
        }

        Spacer(Modifier.height(20.dp))
        AppFooter()
    }
}

@Composable
private fun GuideCard(
    eyebrow: String,
    title: String,
    accent: Color,
    content: @Composable ColumnScope.() -> Unit,
) {
    GlassCard(padding = PaddingValues(18.dp)) {
        GroupLabel(title = eyebrow, accent = accent)
        Spacer(Modifier.height(5.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = DiosaPalette.TextPrimary,
        )
        Spacer(Modifier.height(12.dp))
        content()
    }
}

@Composable
private fun ScheduleRow(
    turn: String,
    title: String,
    detail: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
        verticalAlignment = Alignment.Top,
    ) {
        val shape = RoundedCornerShape(9.dp)
        Box(
            modifier = Modifier
                .width(58.dp)
                .clip(shape)
                .background(DiosaPalette.Gold.copy(alpha = 0.10f))
                .border(1.dp, DiosaPalette.Gold.copy(alpha = 0.26f), shape)
                .padding(vertical = 4.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = turn,
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                color = DiosaPalette.Gold,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = DiosaPalette.TextPrimary,
            )
            Text(
                text = detail,
                style = MaterialTheme.typography.bodySmall,
                color = DiosaPalette.TextMuted,
            )
        }
    }
}

@Composable
private fun WidgetActionRow(
    label: String,
    description: String,
    accent: Color,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.Top,
    ) {
        DiamondBadge(accent, 5.dp, Modifier.padding(top = 5.dp))
        Spacer(Modifier.width(9.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = accent,
            )
            Spacer(Modifier.height(1.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = DiosaPalette.TextSecondary,
            )
        }
    }
}

@Composable
private fun SourceLink(
    title: String,
    description: String,
    url: String,
    onOpen: (String) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClickLabel = "Abrir enlace") { onOpen(url) }
            .padding(vertical = 7.dp),
        verticalAlignment = Alignment.Top,
    ) {
        DiamondBadge(DiosaPalette.Gold, 5.dp, Modifier.padding(top = 5.dp))
        Spacer(Modifier.width(9.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = DiosaPalette.TextPrimary,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = DiosaPalette.TextMuted,
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = "↗",
            style = MaterialTheme.typography.titleMedium,
            color = DiosaPalette.Gold,
        )
    }
}
