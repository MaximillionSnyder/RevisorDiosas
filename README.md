# Revisora de Diosas

[![Android CI](https://github.com/MaximillionSnyder/RevisorDiosas/actions/workflows/android.yml/badge.svg)](https://github.com/MaximillionSnyder/RevisorDiosas/actions/workflows/android.yml)

Bitácora personal para **Grandmasters** de *Umamusume: Pretty Derby*. Registra tus turnos con doble fragmento (x2), las diosas que activas y los turnos en que la sabiduría estaba lista pero no la ejecutaste. El registro principal se hace desde un **widget de la pantalla de inicio**, sin salir del juego.

> App personal, no oficial y sin afiliación con Cygames. Sin internet, sin permisos y sin anuncios: todos los registros se quedan en el teléfono.

## Descargar e instalar

La APK la compila y publica **GitHub Actions**; no hace falta compilar en local.

1. Entra en **[Releases](https://github.com/MaximillionSnyder/RevisorDiosas/releases/latest)** desde el teléfono.
2. Descarga `RevisoraDeDiosas-v1.0.0.apk`.
3. Ábrela y permite instalar desde esa fuente cuando Android lo pida. Es una build **release firmada** con la clave del proyecto; las próximas versiones se podrán instalar encima sin borrar tus datos.
4. Abre la app y añade el widget: mantén pulsado un hueco en la pantalla de inicio → **Widgets** → **Revisora de Diosas**. Ocupa 4×2.

En la pestaña **Actions** de cada run quedan además el artefacto debug (`revisora-de-diosas-debug-apk`), útil para probar cambios sin publicar Release, y el artefacto release (`revisora-de-diosas-release-apk`) cuando el run es de un tag.

## El widget

```
┌─ REVISORA DE DIOSAS ────────────────── [ Abrir ] ┐
│ Turno 12 / 78                                    │
│ x2 3 · Diosas 2 · Listas 1                       │
│ [ Iniciar ] [ Turno +1 ] [ x2 Entreno ] [ x2 Carrera ] │
│ [ Diosa azul ] [ Diosa roja ] [ Diosa amarilla ] [ Lista sin usar ] │
└──────────────────────────────────────────────────┘
```

El esquema es orientativo; el widget real usa el tema oscuro y los colores de las tres diosas.

| Cuadrado | Qué hace | Cómo se deshace |
| --- | --- | --- |
| **Iniciar** | Empieza una carrera nueva en el turno 1. Si ya hay una en curso, pide un **segundo toque en menos de 5 s** y archiva la anterior en el historial. Si la carrera ya llegó al turno 78, empieza una nueva directa. | — |
| **Turno +1** | Avanza exactamente un turno. No se puede saltar ni retroceder; se detiene en el 78. | No se deshace; se corrige la marca, no el turno |
| **x2 Entreno** | Marca que el turno actual tuvo un doble de fragmentos de entrenamiento/amistad. | Toca otra vez |
| **x2 Carrera** | Marca que el turno actual tuvo un doble de una carrera objetivo. | Toca otra vez |
| **Diosa azul / roja / amarilla** | Registra la sabiduría activada en el turno actual. | Toca el mismo color otra vez; tocar otro color la cambia |
| **Lista sin usar** | Marca que en este turno la sabiduría estaba lista y no la activaste. | Toca otra vez |
| **Abrir** (o la cabecera) | Abre la app: resumen, mapa de 78 turnos, historial y guía. | — |

Detalles de comportamiento:

- El widget actúa siempre sobre el **turno actual**. Las marcas se guardan al instante y sobreviven si se cierra la app o se reinicia el teléfono.
- Un turno admite **un x2** y **una diosa** como máximo. El x2 puede convivir con una diosa o con «Lista sin usar».
- Si activas una diosa en un turno, la marca de «Lista sin usar» de ese turno se limpia automáticamente: no puede ser a la vez «lista sin usar» y «ejecutada».
- Si ya activaste una diosa, el botón «Lista sin usar» no aplica y el widget te avisa.
- **x2 Otro** (descanso, salida u otra carrera con doble aleatorio) se marca desde la app. En el widget están los dos orígenes más habituales para que quepa en 4×2.
- Las marcas de turnos pasados se pueden corregir desde el **mapa de 78 turnos** de la app.

## La app

Tres pestañas:

### Carrera

- **Tarjeta de turno:** turno actual / 78, porcentaje, barra de progreso, año, fase, hito de hoy o próximo hito y marcas del turno actual.
- **Acciones rápidas:** Iniciar, +1 Turno, x2 Entreno/Carrera/Otro, Diosa azul/roja/amarilla y Lista sin usar. Es el mismo registro del widget, con x2 Otro incluido.
- **Resumen:** turnos con doble x2, diosas activadas y turnos con la lista sin usar. Debajo, el desglose por origen, por color de diosa y las esperas (racha actual, espera más larga y número de esperas). Avisa si la sabiduría lleva turnos lista sin usarse.
- **Mapa de los 78 turnos:** rejilla de 12 columnas agrupada por Junior, Clásico, Senior y Final. Cada cuadrado es un turno; las tiras de color indican x2 (dorado), diosa (azul/rojo/amarillo) y lista sin usar (turquesa); el borde dorado marca el turno actual. Tocar un turno alcanzado abre un diálogo para revisar o corregir sus marcas.

### Historial

Cada vez que inicias una carrera nueva, la anterior se guarda si tenía progreso. Verás:

- Promedios por carrera: dobles x2, diosas, listas sin usar y turno medio alcanzado.
- Tarjetas por carrera con fecha, turno alcanzado y contadores; al expandirlas muestran el desglose completo y el mapa de esa carrera.
- Botón para borrar el historial (con confirmación), sin tocar la carrera actual.

### Guía

Resumen en español de lo investigado: los 78 turnos y sus hitos, cómo caen los fragmentos y cuándo son x2, el tope de 7/8, la regla de color, las tres diosas y sus efectos, el significado de «Lista sin usar», cómo usar el widget y las fuentes con enlaces.

## Qué se investigó y por qué la app hace lo que hace

- **Duración:** 78 turnos = 3 años de 24 turnos + 5 turnos extra + la final. Make Debut es el turno 12; GUR/WBC/SWBC se celebran después de la acción de los turnos 24/48/72; los campamentos son 37–40 y 61–64; la final es el turno 78.
- **Fragmentos («rombos»):** empiezan en el turno 3; 8 fragmentos forman una sabiduría. Las carreras objetivo y la amistad suelen dar x2; el entrenamiento normal nunca; descanso/salida/otras carreras a veces. Con 7 fragmentos ya no salen dobles y con 8 no sale ninguno hasta activar.
- **Diosas:** azul (Godolphin Barb), roja (Darley Arabian) y amarilla (Byerley Turk); cada una tiene un efecto de un turno y sube su nivel permanente.
- **Lista sin usar:** los turnos en que la sabiduría estaba lista y no se ejecutó se registran a mano; la app los cuenta, mide la racha y los muestra en el mapa.

El detalle completo con enlaces y citas está en **[docs/investigacion-grandmasters.md](docs/investigacion-grandmasters.md)**. El registro de verificación del CI y del APK está en **[docs/verificacion.md](docs/verificacion.md)**.

## Privacidad y datos

- La app **no declara el permiso `INTERNET`** ni pide permisos de usuario. No hay analítica, anuncios ni cuentas.
- Los datos se guardan en `SharedPreferences` privadas de la app: carrera actual (hasta 78 turnos de marcas) e historial de hasta 50 carreras.
- El formato de persistencia es texto plano controlado (`#run|id|inicio|turno` + líneas de eventos), tolerante a datos corruptos; no usa JSON ni dependencias externas.
- `allowBackup=true`: Android puede incluir esos datos en la copia de seguridad del dispositivo si el usuario la tiene activada.

## Cómo está construido

- **Kotlin + Jetpack Compose (Material 3)** para la app; `minSdk 26`, `compileSdk 37`, `targetSdk 37`.
- **RemoteViews** para el widget (sin Glance), con un `AppWidgetProvider` que recibe las acciones por broadcast.
- **StateFlow + SharedPreferences** como única fuente de verdad compartida entre app y widget. Cada mutación persiste con `commit` síncrono (para no perder un toque del widget) y refresca el widget.
- Lógica de dominio pura y testeable en `app/src/main/java/com/revisordiosas/app/model/`: calendario, reglas de marcas, estadísticas y códec.
- 22 pruebas unitarias JUnit (calendario, acciones, estadísticas, códec y corrupción de datos).

```
app/src/main/java/com/revisordiosas/app/
├── MainActivity.kt                     # edge-to-edge + tema + RevisoraApp
├── model/
│   ├── Grandmasters.kt                 # 78 turnos, calendario, hitos, diosas y fuentes
│   ├── RunState.kt                     # marcas, acciones inmutables y estadísticas
│   └── RunCodec.kt                     # persistencia en texto plano
├── data/
│   ├── TrackerRepository.kt            # SharedPreferences + StateFlow + historial
│   └── TrackerActions.kt               # acciones y mensajes compartidos app/widget
├── widget/
│   ├── TrackerWidgetProvider.kt        # receptor del widget y doble toque de Iniciar
│   └── WidgetUpdater.kt                # RemoteViews: estados, colores y PendingIntents
└── ui/
    ├── RevisoraApp.kt                  # Scaffold, navegación, diálogos y toasts
    ├── theme/Theme.kt                  # paleta y tipografía
    ├── components/                     # tarjetas, píldoras, mapa de turnos, diálogo de turno
    └── screens/                        # Carrera, Historial y Guía
```

## CI: cómo se verifica

El workflow oficial es **[.github/workflows/android.yml](.github/workflows/android.yml)**. La verificación se hace en GitHub Actions, no en local.

- **Push a `main`, pull request o ejecución manual:**
  1. Tests unitarios: `gradle :app:testDebugUnitTest`.
  2. Lint: `gradle :app:lintDebug` (bloqueante).
  3. Compilación: `gradle :app:assembleDebug`.
  4. Verificación de firma con `apksigner`.
  5. Subida del APK como artefacto `revisora-de-diosas-debug-apk` y de los reportes si algo falla.
- **Tag `v*`:** además comprueba que el tag coincide con `versionName`, descifra la clave de release desde los secretos, compila `assembleRelease`, verifica la firma con `apksigner`, sube el APK y publica una Release de GitHub con notas.
- Para publicar una versión: subir `versionCode`/`versionName` en `app/build.gradle.kts`, pasar el CI en `main`, crear el tag (`git tag v1.0.0 && git push origin v1.0.0`) y esperar a los jobs de build y release.

### Firma y actualizaciones

- El APK release se firma con una clave RSA 2048 propia (`alias revisora`), guardada como secreto en el repositorio (`REVISORA_KEYSTORE_BASE64`, `REVISORA_KEYSTORE_PASSWORD`, `REVISORA_KEY_ALIAS`, `REVISORA_KEY_PASSWORD`). El keystore local de respaldo está fuera del repositorio, en `~/.revisora/revisora-release.jks`, junto a `keystore.env` (permisos 600).
- **No se pierde la clave:** si se pierde el keystore o los secretos, las versiones futuras tendrán que firmarse con otra clave y el teléfono pedirá desinstalar la app (y borrar sus datos) antes de instalar la nueva. Consérvalo.
- Los APK debug de los runs normales usan la clave de depuración del runner; son solo para probar y no están pensados para actualizar la app instalada.
- El procedimiento completo está en [docs/firma.md](docs/firma.md).

La app se compila con JDK 17, Gradle 9.5.0, AGP 9.3.0, SDK de Android 37 y build-tools 36/37. El detalle de los runs y del APK publicado está en [docs/verificacion.md](docs/verificacion.md).

## Limitaciones conocidas y siguientes pasos

- El registro es **manual**: la app no lee la pantalla del juego. Es una decisión de privacidad y simplicidad.
- El widget solo modifica el turno actual. Para corregir un turno pasado hay que abrir la app.
- «Lista sin usar» se marca turno a turno; no se deduce de un contador de fragmentos porque ese contador no forma parte del pedido inicial.
- No hay «x2 Otro» en el widget (sí en la app).
- La comprobación visual en el teléfono queda pendiente de instalar la APK desde la Release; el CI valida compilación, tests, lint, firma y manifiesto. Hay un smoke test en emulador planificado para la siguiente iteración.

Posibles siguientes iteraciones: contador de fragmentos 0–8 que marque automáticamente cuándo la sabiduría está lista y avise del tope 7/8; registrar el tercer fragmento de «Progenitors and Guides»; exportar/compartir el resumen; notificación o sonido al llegar a un hito.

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
