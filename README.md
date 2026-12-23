# Revisora de Diosas

[![Android CI](https://github.com/MaximillionSnyder/RevisorDiosas/actions/workflows/android.yml/badge.svg)](https://github.com/MaximillionSnyder/RevisorDiosas/actions/workflows/android.yml)

Bitácora personal para **Grandmasters** de *Umamusume: Pretty Derby*. El registro principal se hace con un **widget flotante**: un panel pequeño que se superpone al juego, se arrastra, se colapsa en un rombo y no ocupa toda la pantalla. Sirve para anotar los turnos con doble fragmento (x2), las diosas que activas y los turnos en que la sabiduría estaba lista pero no la ejecutaste.

La app aplica las **reglas de rombos** del escenario: 1 rombo por turno desde el turno 3, 2 con x2, tope de 8. Cuando la sabiduría está llena bloquea más x2 y solo permite activar una diosa; al activarla consume los 8 y ese turno no suma rombos. Los turnos de «lista sin usar» se cuentan solos.

El panel flotante se puede poner **translúcido** y elegir su **tamaño** (Pequeño, Mediano o Grande) desde la misma tarjeta de la app. Todas las opciones se aplican **al primer toque**: no hay dobles toques ni diálogos de confirmación; **Iniciar** archiva la carrera en curso en el historial y empieza otra al instante.

Al marcar un **x2** o una **diosa**, la app aplica la marca y **avanza sola al siguiente turno**; no hace falta pulsar Turno +1. Turno +1 queda para los turnos de espera (sin marcar nada) y para cuando un x2 llena la sabiduría y decides no activar una diosa (así se conserva la opción de activarla en ese mismo turno).

> App personal, no oficial y sin afiliación con Cygames. Sin internet, sin cuentas y sin anuncios. Para el widget flotante Android pide permiso para mostrar sobre otras apps y un servicio en primer plano; todos los registros se quedan en el teléfono.

## Descargar e instalar

La APK la compila y publica **GitHub Actions**; no hace falta compilar en local.

1. Entra en **[Releases](https://github.com/MaximillionSnyder/RevisorDiosas/releases/latest)** desde el teléfono.
2. Descarga `RevisoraDeDiosas-v1.3.0.apk`.
3. Ábrela y permite instalar desde esa fuente cuando Android lo pida. Es una build **release firmada** con la clave del proyecto; las próximas versiones se podrán instalar encima sin borrar tus datos. Si vienes de la v1.0.0, v1.1.0 o v1.2.0, instálala encima: tus carreras se conservan y, si vienen de la v1.0.0, se migran a las reglas de rombos (se conservan los x2 y las activaciones válidas y se recalculan las esperas).
4. Abre la app, pulsa **Activar** en la tarjeta **Widget flotante** y concede el permiso para **mostrar sobre otras apps** cuando Android lo pida. Al volver, el panel aparecerá flotando sobre lo que tengas abierto.
5. Arrástralo desde la cabecera a la zona de la pantalla que quieras. Pulsa **—** para colapsarlo en un rombo de 58 dp y tócalo para abrirlo de nuevo; pulsa **×** (o «Cerrar» en la notificación) para apagarlo.

En la pestaña **Actions** de cada run quedan el artefacto debug (`revisora-de-diosas-debug-apk`), útil para probar cambios sin publicar Release, y el artefacto release (`revisora-de-diosas-release-apk`) en los runs de tag.

> En HyperOS/MIUI, si el panel no aparece, revisa también **Ajustes → Aplicaciones → Revisora de Diosas → Permisos especiales**: además de «Mostrar sobre otras apps», algunos modelos piden permitir ventanas emergentes en segundo plano. La app intenta pedir el permiso estándar; los interruptores extra del fabricante se activan a mano.

## Widget flotante

![Widget flotante en acción](docs/verificacion/capturas/flotante.png)

Así se ve el panel (el esquema es orientativo; el real usa el tema oscuro y los colores de las tres diosas):

```
┌ REVISORA DE DIOSAS ──────────────── [—] [×] ┐
│ Turno 12 / 78                              │
│ Rombos 5/8 · x2 3 · Diosas 2 · Listas 1    │
│ [ Iniciar ] [ Turno +1 ] [ x2 Entreno ] [ x2 Carrera ] │
│ [ Diosa azul ] [ Diosa roja ] [ Diosa amarilla ] [ Lista sin usar ] │
└────────────────────────────────────────────┘
```

- Ocupa **320 dp de ancho × ~160 dp de alto** (no toda la pantalla), se puede mover y se colapsa en un **rombo de 58 dp**.
- El panel se superpone a la app del juego; el juego sigue recibiendo los toques fuera del panel.
- La posición del panel y de la burbuja se recuerda entre sesiones.
- El servicio en primer plano mantiene el panel vivo mientras juegas y muestra una notificación de baja prioridad con la acción **Cerrar**. Tocar la notificación abre la app.
- Si cierras la app desde recientes, el widget puede seguir activo mientras el sistema mantenga el servicio; si se apaga, vuelve a pulsar **Activar** en la app.

### Apariencia: translúcido y tamaño

En la tarjeta **Widget flotante** de la pestaña Carrera, debajo de Activar/Ocultar, están los ajustes:

| Ajuste | Opciones | Efecto |
| --- | --- | --- |
| **Fondo** | **Sólido** / **Translúcido** | En translúcido baja la opacidad del fondo del panel (~59 %) y de los fondos de los botones (~80 %), dejando ver el juego detrás; el texto y los resaltados siguen nítidos. |
| **Tamaño** | **Pequeño** (0.86×) / **Mediano** (1.0×) / **Grande** (1.16×) | Escala todo el panel: ancho, alto, cuadrados y texto. Aproximadamente **275×139 dp**, **320×161 dp** y **371×187 dp** sobre la base de 320 dp de ancho. En pantallas muy estrechas, Grande se limita al ancho disponible con margen. |

- Se aplican **al instante** si el widget flotante está activo y se recuerdan entre sesiones. Si aún no está activo, se aplican al pulsar Activar.
- La **burbuja colapsada** (58 dp) y su posición no cambian con el tamaño; el tamaño afecta al panel abierto.
- El widget de inicio 4×2 opcional no usa estos ajustes; su tamaño lo controla el launcher.

### Avance automático al marcar

- En la app, el widget de inicio y el widget flotante, marcar un **x2** o una **diosa** aplica la marca y **pasa solo al siguiente turno**. Un toque = una opción registrada y el turno avanzado.
- **Única pausa:** si un x2 deja la sabiduría llena (empiezas el turno con 6 rombos), la app **se queda en el turno** para que puedas activar una diosa en ese mismo turno (combo x2 + diosa). Si no vas a activar, pulsa **Turno +1** para dejarla esperando; a partir de ahí los turnos de espera se cuentan solos.
- **Turno +1** sigue haciendo falta cuando no marcas ninguna opción (turno de espera) y para avanzar tras esa pausa. Otra vez: los turnos no se saltan ni retroceden; al llegar al 78 se detiene. En el turno 78 no hay siguiente: **Iniciar** archiva la carrera.
- **Lista sin usar** no avanza: es automática e informativa. Si la tocas, solo muestra el estado.
- En el **mapa** la edición no avanza sola: eliges las marcas y pulsas Guardar turno.
- En el turno 78 el avance automático no existe (no hay turno 79); la marca se guarda y luego Iniciar archiva la carrera.

### Reglas de rombos que aplica la app

| Regla del escenario | Cómo la aplica Revisora de Diosas |
| --- | --- |
| Cada acción da **1 rombo** desde el turno 3 | Se suma 1 rombo automáticamente en cada turno desde el 3; en los turnos 1–2 no hay rombos ni x2. |
| Un **x2** da 2 rombos | Se suma 1 rombo extra cuando marcas x2. Con **6 rombos o menos** al empezar el turno se puede marcar; con **7** ya no salen dobles y con **8** no se gana ninguno, así que el botón se bloquea y avisa. |
| **8 rombos** llenan la sabiduría | El medidor de la app y la cabecera del widget muestran `Rombos X/8`. Al llegar a 8 se bloquean los x2; solo se puede activar una diosa o esperar. |
| La diosa se activa manualmente | Solo se puede marcar una diosa cuando la sabiduría está llena al empezar el turno o cuando la acción de ese turno la llena (por ejemplo, 6 rombos + x2, o 7 rombos + 1). El color lo eliges tú; la app no calcula el color de los fragmentos. |
| Activar consume la sabiduría | Al activar una diosa se consumen los 8 rombos y **ese turno no suma rombos**; el siguiente turno empieza de 0. |
| Si está llena y no la activas, pierdes turnos | Esos turnos se cuentan solos como **lista sin usar**: si la sabiduría está llena al empezar el turno y no marcas una diosa, el turno cuenta como espera. No hay que marcar nada a mano. |

Ejemplo sin x2: la barra se llena al final del turno 10. Si no activas, los turnos 11 y 12 cuentan como lista sin usar; si activas en el 13, el 13 es diosa y el siguiente turno empieza de 0. Si activas en el mismo turno 10 en que se llena, no hay espera.

| Cuadrado | Qué hace | Cómo se deshace |
| --- | --- | --- |
| **Iniciar** | Empieza una carrera nueva en el turno 1 **al instante, con un solo toque**. Si ya hay una carrera en curso con progreso, se archiva primero en el historial y empieza la nueva; si la carrera llegó al turno 78, igual. No hay confirmación. | No se deshace; la carrera anterior queda en el historial |
| **Turno +1** | Avanza exactamente un turno. Solo hace falta cuando no marcas ninguna opción (turno de espera) o cuando un x2 llena la sabiduría y decides no activar una diosa. No se puede saltar ni retroceder; se detiene en el 78. | No se deshace; se corrigen las marcas, no el turno |
| **x2 Entreno** | Marca un doble de fragmentos de entrenamiento/amistad y **avanza solo al siguiente turno**. Solo está disponible desde el turno 3 y con 6 rombos o menos. Si con 6 rombos llena la sabiduría, se queda en el turno esperando diosa o Turno +1. | Toca otra vez (mientras la app siga en el turno) |
| **x2 Carrera** | Marca un doble de una carrera objetivo y **avanza solo**. Misma regla de rombos y misma pausa al llenar con 6 rombos. | Toca otra vez (mientras la app siga en el turno) |
| **Diosa azul / roja / amarilla** | Registra la sabiduría activada y **avanza solo al siguiente turno**. Solo se puede marcar con la sabiduría llena o si este turno la llena (6 + x2 o 7 + 1). | Toca el mismo color otra vez (si sigues en el turno, p. ej. tras editar en el mapa) |
| **Lista sin usar** | **Automático.** Se ilumina cuando la sabiduría estaba llena al empezar el turno y no activaste una diosa. No se marca a mano; si lo tocas, solo te informa y no avanza. | No aplica: se recalcula solo |

Detalles de comportamiento:

- Todas las opciones (Iniciar, Turno +1, x2, diosas y Lista sin usar) se aplican con **un solo toque**; no hay doble toque ni diálogo de confirmación. La carrera anterior se conserva en el historial.
- Los x2 y las diosas **avanzan el turno automáticamente**; la única pausa es el x2 que llena la sabiduría con 6 rombos, para no perder la opción de activar una diosa en ese mismo turno.
- El widget actúa siempre sobre el **turno actual**. Las marcas se guardan al instante y sobreviven si se cierra la app o se reinicia el teléfono.
- Un turno admite **un x2** y **una diosa** como máximo. El x2 puede convivir con una diosa cuando el turno se llena con ese x2.
- Los botones bloqueados se ven apagados; si los tocas, el panel explica el motivo (por ejemplo, «Rombos llenos: activa o espera» o «Aún no hay 8 rombos (2/8)»).
- **x2 Otro** (descanso, salida u otra carrera con doble aleatorio) se marca desde la app y sigue las mismas reglas. En el panel flotante están los dos orígenes más habituales para que quepa en los ocho cuadrados.
- Las marcas de turnos pasados se pueden corregir desde el **mapa de 78 turnos** de la app. El diálogo de edición rechaza marcas inválidas y cambios que invaliden turnos posteriores.
- La cabecera del panel es la zona de arrastre; los botones **—** y **×** no se mueven con el panel.
- La app **no calcula el color** de la sabiduría (depende de los colores de los 8 fragmentos; el jugador elige la diosa) ni suma el fragmento extra ocasional de la carta «Progenitors and Guides».

### Widget de inicio opcional (4×2)

Además del flotante, la app trae un widget de inicio clásico de 4×2 con los mismos ocho cuadrados y un botón **Abrir** para la app. Se añade manteniendo pulsado un hueco en la pantalla de inicio → **Widgets** → **Revisora de Diosas**. Es opcional: el flotante es el pensado para usar durante la partida.

## Capturas

<table>
  <tr>
    <td align="center"><img src="docs/verificacion/capturas/flotante.png" width="270" alt="Widget flotante translúcido con 2 rombos y un x2"><br><sub>Widget flotante translúcido en acción: Rombos 2/8 y un x2</sub></td>
    <td align="center"><img src="docs/verificacion/capturas/ajustes.png" width="270" alt="Tarjeta del widget con los ajustes Fondo y Tamaño"><br><sub>Ajustes: Fondo (Sólido/Translúcido) y Tamaño</sub></td>
    <td align="center"><img src="docs/verificacion/capturas/flotante-burbuja.png" width="270" alt="Widget flotante colapsado en un rombo"><br><sub>Colapsado en el rombo de 58 dp</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/verificacion/capturas/carrera.png" width="270" alt="Pantalla Carrera con medidor de rombos"><br><sub>Carrera con el medidor de rombos</sub></td>
    <td align="center"><img src="docs/verificacion/capturas/resumen.png" width="270" alt="Resumen de la carrera"><br><sub>Resumen: dobles, diosas y espera automática</sub></td>
    <td align="center"><img src="docs/verificacion/capturas/guia.png" width="270" alt="Guía de Grandmasters"><br><sub>Guía: reglas de rombos y espera</sub></td>
  </tr>
</table>

## La app

Tres pestañas:

### Carrera

- **Widget flotante:** tarjeta con **Activar/Ocultar**, el estado del overlay y los ajustes de **Fondo (Sólido/Translúcido)** y **Tamaño (Pequeño/Mediano/Grande)**. Al activarlo se pide el permiso de «mostrar sobre otras apps» si falta.
- **Tarjeta de turno:** turno actual / 78, porcentaje, barra de progreso, año, fase, hito de hoy o próximo hito y marcas del turno actual.
- **Acciones rápidas:** medidor de **rombos** (8 pips, `X/8` y explicación del estado), Iniciar, +1 Turno, x2 Entreno/Carrera/Otro, Diosa azul/roja/amarilla y estado automático de Lista sin usar. Es el mismo registro del widget, con x2 Otro incluido; marcar x2 o diosa avanza solo al siguiente turno (con la pausa del x2 que llena con 6 rombos).
- **Resumen:** turnos con doble x2, diosas activadas y turnos con la lista sin usar (automática). Debajo, el desglose por origen, por color de diosa y las esperas (racha actual, espera más larga y número de episodios). Avisa si la sabiduría lleva turnos lista sin usarse.
- **Mapa de los 78 turnos:** rejilla de 12 columnas agrupada por Junior, Clásico, Senior y Final. Cada cuadrado es un turno; las tiras de color indican x2 (dorado), diosa (azul/rojo/amarillo) y lista sin usar automática (turquesa); el borde dorado marca el turno actual. Tocar un turno alcanzado abre un diálogo que muestra los rombos antes/después y permite corregir x2/diosa con validación.

### Historial

Cada vez que inicias una carrera nueva, la anterior se guarda si tenía progreso. Verás:

- Promedios por carrera: dobles x2, diosas, listas sin usar y turno medio alcanzado.
- Tarjetas por carrera con fecha, turno alcanzado y contadores; al expandirlas muestran el desglose completo y el mapa de esa carrera.
- Botón para borrar el historial (con confirmación), sin tocar la carrera actual.

### Guía

Resumen en español de lo investigado: los 78 turnos y sus hitos, cómo caen los fragmentos y cuándo son x2, el tope de 7/8, la regla de color, las tres diosas y sus efectos, el significado de «Lista sin usar», cómo usar el widget flotante, el widget de inicio opcional y las fuentes con enlaces.

## Qué se investigó y por qué la app hace lo que hace

- **Duración:** 78 turnos = 3 años de 24 turnos + 5 turnos extra + la final. Make Debut es el turno 12; GUR/WBC/SWBC se celebran después de la acción de los turnos 24/48/72; los campamentos son 37–40 y 61–64; la final es el turno 78.
- **Fragmentos («rombos»):** empiezan en el turno 3; 8 fragmentos forman una sabiduría. Las carreras objetivo y la amistad suelen dar x2; el entrenamiento normal nunca; descanso/salida/otras carreras a veces. Con 7 fragmentos ya no salen dobles y con 8 no sale ninguno hasta activar.
- **Diosas:** azul (Godolphin Barb), roja (Darley Arabian) y amarilla (Byerley Turk); cada una tiene un efecto de un turno y sube su nivel permanente.
- **Lista sin usar:** los turnos en que la sabiduría estaba llena al empezar y no se activó se calculan automáticamente a partir de los rombos; la app los cuenta, mide la racha y los muestra en el mapa.

El detalle completo con enlaces y citas está en **[docs/investigacion-grandmasters.md](docs/investigacion-grandmasters.md)**. El registro de verificación del CI, del APK y de las pruebas en emulador y en el teléfono está en **[docs/verificacion.md](docs/verificacion.md)**.

## Privacidad, permisos y datos

- La app **no declara el permiso `INTERNET`**: no hay analítica, anuncios, cuentas ni envío de datos.
- **No lee la pantalla del juego** ni usa accesibilidad, captura de pantalla o permisos de accesibilidad: el registro es manual.
- Permisos que sí usa:
  - `SYSTEM_ALERT_WINDOW` («Mostrar sobre otras apps»): necesario para dibujar el panel flotante. Android lo pide desde Ajustes la primera vez.
  - `FOREGROUND_SERVICE` y `FOREGROUND_SERVICE_SPECIAL_USE`: mantienen el widget flotante activo mientras juegas, con una notificación persistente.
  - `POST_NOTIFICATIONS` (Android 13+): muestra esa notificación; si lo deniegas, el panel sigue funcionando pero sin notificación visible.
  - El widget de inicio clásico no necesita permisos adicionales.
- Los datos se guardan en `SharedPreferences` privadas de la app: carrera actual (hasta 78 turnos de marcas) e historial de hasta 50 carreras. La posición del widget flotante se guarda aparte.
- El formato de persistencia es texto plano controlado (`#run|id|inicio|turno` + líneas de eventos), tolerante a datos corruptos; no usa JSON ni dependencias externas.
- `allowBackup=true`: Android puede incluir esos datos en la copia de seguridad del dispositivo si el usuario la tiene activada.

## Cómo está construido

- **Kotlin + Jetpack Compose (Material 3)** para la app; `minSdk 26`, `compileSdk 37`, `targetSdk 37`.
- **Widget flotante:** `FloatingWidgetService` (servicio en primer plano) + `WindowManager` con `TYPE_APPLICATION_OVERLAY`, vistas XML compactas, arrastre por toque, colapso a burbuja, notificación con acción de cierre y recogida del `StateFlow` de la carrera. La apariencia se guarda en `FloatingSettings` (`FloatingSettings.kt`): el tamaño se aplica inflando el panel con una densidad escalada (todo el layout escala a la vez) y el modo translúcido baja la opacidad de fondos; todo se actualiza en vivo.
- **Widget de inicio opcional:** `RemoteViews` + `AppWidgetProvider`, sin Glance.
- **StateFlow + SharedPreferences** como única fuente de verdad compartida entre app, widget flotante y widget de inicio. Cada mutación persiste con `commit` síncrono (para no perder un toque) y refresca los widgets.
- Lógica de dominio pura y testeable en `app/src/main/java/com/revisordiosas/app/model/`: calendario, reglas de marcas, estadísticas y códec.
- 46 pruebas unitarias JUnit (calendario, reglas de rombos, avance automático, acciones, estadísticas, códec y corrupción de datos).

```
app/src/main/java/com/revisordiosas/app/
├── MainActivity.kt                     # edge-to-edge + tema + RevisoraApp
├── model/
│   ├── Grandmasters.kt                 # 78 turnos, calendario, hitos, diosas y fuentes
│   ├── FragmentRules.kt                # rombos, topes, activación y esperas automáticas
│   ├── RunState.kt                     # marcas, acciones inmutables y estadísticas
│   └── RunCodec.kt                     # persistencia en texto plano
├── data/
│   ├── TrackerRepository.kt            # SharedPreferences + StateFlow + historial
│   └── TrackerActions.kt               # acciones y mensajes compartidos
├── floating/
│   ├── FloatingSettings.kt             # fondo translúcido y tamaño persistentes
│   └── FloatingWidgetService.kt        # overlay, escala, transparencia, arrastre, burbuja
├── widget/
│   ├── TrackerWidgetProvider.kt        # receptor del widget de inicio
│   └── WidgetUpdater.kt                # RemoteViews del widget 4×2
└── ui/
    ├── RevisoraApp.kt                  # Scaffold, permisos, navegación, diálogos
    ├── theme/Theme.kt                  # paleta y tipografía
    ├── components/                     # tarjetas, píldoras, mapa de turnos, diálogo
    └── screens/                        # Carrera, Historial y Guía
```

## CI: cómo se verifica

El workflow oficial es **[.github/workflows/android.yml](.github/workflows/android.yml)**. La verificación se hace en GitHub Actions, no en local.

- **Push a `main`, pull request o ejecución manual:**
  1. Tests unitarios: `gradle :app:testDebugUnitTest`.
  2. Lint: `gradle :app:lintDebug` (bloqueante).
  3. Compilación: `gradle :app:assembleDebug` y verificación de firma con `apksigner`.
  4. **Smoke test en emulador Android 14:** instala el APK, recorre la app, infla el RemoteViews real del widget de inicio, llena la sabiduría con x2, comprueba los bloqueos (diosa sin rombos, x2 con la barra llena), la activación, las esperas automáticas, el **avance automático** al marcar x2/diosa (con la pausa de 6 rombos + x2), el widget flotante, el fondo translúcido, los tamaños Grande y Pequeño midiendo el ancho real de la ventana y que Iniciar reinicia con un solo toque; comprueba persistencia, mapa, diálogo, historial y guía. Guarda capturas en el artefacto `revisora-de-diosas-smoke`.
  5. Subida del APK debug como artefacto `revisora-de-diosas-debug-apk` y de los reportes si algo falla.
- **Tag `v*`:** además comprueba que el tag coincide con `versionName`, descifra la clave de release desde los secretos, compila `assembleRelease`, verifica la firma con `apksigner`, sube el APK y publica una Release de GitHub con notas. El job de release depende del build y del smoke test.
- Para publicar una versión: subir `versionCode`/`versionName` en `app/build.gradle.kts`, pasar el CI en `main`, crear el tag (`git tag v1.3.0 && git push origin v1.3.0`) y esperar a los jobs de build, smoke y release.

### Firma y actualizaciones

- El APK release se firma con una clave RSA 2048 propia (`alias revisora`), guardada como secreto en el repositorio (`REVISORA_KEYSTORE_BASE64`, `REVISORA_KEYSTORE_PASSWORD`, `REVISORA_KEY_ALIAS`, `REVISORA_KEY_PASSWORD`). El keystore local de respaldo está fuera del repositorio, en `~/.revisora/revisora-release.jks`, junto a `keystore.env` (permisos 600).
- **No se pierde la clave:** si se pierde el keystore o los secretos, las versiones futuras tendrán que firmarse con otra clave y el teléfono pedirá desinstalar la app (y borrar sus datos) antes de instalar la nueva. Consérvalo.
- Los APK debug de los runs normales usan la clave de depuración del runner; son solo para probar y no están pensados para actualizar la app instalada.
- El procedimiento completo está en [docs/firma.md](docs/firma.md).

La app se compila con JDK 17, Gradle 9.5.0, AGP 9.3.0, SDK de Android 37 y build-tools 36/37. El detalle de los runs y del APK publicado está en [docs/verificacion.md](docs/verificacion.md).

## Limitaciones conocidas y siguientes pasos

- El registro es **manual**: la app no lee la pantalla del juego. Es una decisión de privacidad y simplicidad.
- El widget flotante solo modifica el turno actual. Para corregir un turno pasado hay que abrir la app.
- «Lista sin usar» es automática; no se marca a mano.
- La app no registra el color de cada fragmento (solo el color de la diosa que activas) ni el fragmento extra de «Progenitors and Guides»; el contador de 8 rombos es global.
- No hay «x2 Otro» en el widget (sí en la app).
- Algunos fabricantes (HyperOS/MIUI incluidos) añaden permisos extra de ventanas emergentes en segundo plano o autostart; si el panel desaparece al salir de la app, hay que activarlos en Ajustes.
- La rotación con el panel abierto recoloca y limita la posición, pero el panel está pensado para usarse en vertical como el juego.
- El widget de inicio 4×2 (opcional) se probó en el host de vista previa del CI y en la vista previa real del teléfono, pero no se dejó añadido al launcher en la prueba final; el widget flotante sí se probó en el launcher de HyperOS.
- **Iniciar es inmediato:** un toque archiva la carrera actual en el historial y empieza otra; no hay confirmación. Si se pulsa por accidente, la anterior se recupera en el historial (no se pierde).
- **Avance automático:** marcar un x2 o una diosa avanza solo al siguiente turno. La excepción es el x2 que llena la sabiduría con 6 rombos: la app se queda en el turno para permitir el combo x2 + diosa; si no se activa, hay que pulsar Turno +1. Los turnos de espera (sin opción marcada) y la Lista sin usar automática no avanzan solos: usan Turno +1.
- En el mapa, el diálogo de edición sigue guardando con **Guardar turno** (no avanza solo, porque se editan turnos ya alcanzados).
- El fondo translúcido y los tamaños se aplican al **widget flotante**; el widget de inicio opcional mantiene su fondo y el tamaño que le da el launcher. La burbuja colapsada queda fija en 58 dp.
- La **v1.0.0** se instaló y probó en un POCO X6 Pro 5G con Android 15 (instalación, permiso de overlay, botones, arrastre, burbuja, cierre y reinicio). La **v1.1.0**, la **v1.2.0** y la **v1.3.0** se verificaron en el emulador del CI; el teléfono no estaba accesible por ADB al publicarlas, así que los APK se dejaron en la carpeta **Descargas** del teléfono (`/sdcard/Download/RevisoraDeDiosas-v1.3.0.apk`) para instalarlos manualmente encima de la versión instalada. El detalle, hashes y capturas están en [docs/verificacion.md](docs/verificacion.md).

Posibles siguientes iteraciones: registrar el color de los fragmentos para predecir la sabiduría (1.º y 5.º); añadir el tercer fragmento de «Progenitors and Guides»; niveles intermedios de opacidad; aplicar apariencia también al widget de inicio; opción para desactivar el avance automático; exportar/compartir el resumen.

## Fuentes

- GameTora — Grandmasters Scenario: <https://gametora.com/umamusume/grand-masters>
- Latinuma — Guía de escenarios: <https://latinuma.com/guia-escenarios.html>
- Kamigame — グランドマスターズ攻略: <https://kamigame.jp/umamusume/page/251718874821586120.html>
- Game8 — グランドマスターズの攻略: <https://game8.jp/umamusume/510269>
- Nota de análisis de 78 turnos: <https://note.com/tansui_carbs/n/n9a07437a914a>
- Magire Colabo — progresión y Make Debut: <https://magirecolabo.blog.jp/archives/28897269.html>
- GameWith — campamento de verano: <https://gamewith.jp/uma-musume/article/show/257614>
- Web oficial de Umamusume — Grandmasters: <https://umamusume.jp/contents/game/scenario/grandmasters/>

*Revisora de Diosas es un proyecto personal no oficial. Umamusume: Pretty Derby y sus marcas pertenecen a Cygames. Hecha para jugar Grandmasters en el móvil.*
