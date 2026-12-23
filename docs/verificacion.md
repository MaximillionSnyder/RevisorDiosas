# Verificación

Registro de lo comprobado, con qué herramienta y con qué resultado. La verificación oficial es el **CI de GitHub Actions**. El teléfono real se usó cuando estaba accesible por ADB inalámbrico; en las últimas versiones no lo estuvo y el usuario instala los APK desde Descargas.

## 1. Resumen (v1.3.0)

| Comprobación | Dónde | Resultado |
| --- | --- | --- |
| Tests unitarios (46) | GitHub Actions | ✅ |
| Lint bloqueante (`lintDebug`) | GitHub Actions | ✅ |
| Compilación debug + firma | GitHub Actions | ✅ |
| Smoke en emulador Android 14: app, widget de inicio, reglas de rombos, **avance automático** al marcar x2/diosa, pausa del x2 que llena con 6 rombos, Iniciar de un toque, fondo translúcido, tamaños, widget flotante, historial y guía | GitHub Actions | ✅ |
| Compilación release + firma persistente | GitHub Actions (tag `v1.3.0`) | ✅ |
| Publicación de APK release en GitHub Releases | GitHub Actions + GitHub Releases | ✅ [v1.3.0](https://github.com/MaximillionSnyder/RevisorDiosas/releases/tag/v1.3.0) |
| Instalación en POCO X6 Pro 5G | ADB inalámbrico / manual | ⚠️ v1.0.0 se instaló y probó; v1.1.0+ no se instalaron por ADB (puerto `44269` rechazando conexión). Los APK se copian en Descargas para instalación manual del usuario. |

- **Run de `main` con v1.3.0:** [51425378473](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/51425378473) (commit `7f2ad54`) — build, 46 tests, lint y smoke en verde.
- **Run del tag `v1.3.0`:** [51427870738](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/51427870738) (commit `5eb60e8`) — build, 46 tests, lint, smoke y release firmada en verde; publicada el 2026-12-23 20:24:56 UTC.
- **Run de `main` con la documentación final:** [51427862638](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/51427862638) (commit `5eb60e8`) — build + smoke en verde.
- **Releases anteriores:** [v1.2.0](https://github.com/MaximillionSnyder/RevisorDiosas/releases/tag/v1.2.0), [v1.1.0](https://github.com/MaximillionSnyder/RevisorDiosas/releases/tag/v1.1.0) y [v1.0.0](https://github.com/MaximillionSnyder/RevisorDiosas/releases/tag/v1.0.0), firmadas con la misma clave persistente.

## 2. Cambios verificados en v1.3.0

### 2.1. Avance automático al marcar x2 o diosa

Pedido del usuario: «cuando le doy click a una diosa, a una carrera doble o entre x2, no se necesite hacer click también en turno +1; si ya estoy escogiendo una opción no necesite hacerle click a turno».

- Se añadió `RunState.autoAdvanceAfterMark()` en `FragmentRules.kt` y `TrackerActions` lo usa tras marcar con éxito:
  - **x2** (Entreno, Carrera u Otro en la app): aplica la marca y avanza solo al siguiente turno.
  - **Diosa** (azul/roja/amarilla): aplica la activación (con su consumo de 8 rombos) y avanza solo al siguiente turno.
  - Funciona igual en la app, el widget de inicio y el widget flotante, porque todos comparten `TrackerActions`.
- **Única pausa:** si el x2 deja la sabiduría llena (se empieza el turno con 6 rombos), la app **no avanza**: permite activar una diosa en ese mismo turno (combo x2 + diosa, p. ej. antes7 no hay x2; solo es posible con 6 + x2) o pulsar **Turno +1** para dejarla esperando. El feedback lo indica: `x2 Carrera · 8/8 · activa diosa o +1` (o «… o Iniciar» en el turno 78). Si se elige diosa, esa activación completa el turno y avanza sola.
- **Turno +1** se conserva para: turnos de espera sin opción marcada, salir de la pausa anterior, y avanzar tras la Lista sin usar automática. Los turnos no se saltan ni retroceden; en el 78 se detiene.
- **Lista sin usar** (automática) no avanza; tocarla solo informa.
- **Mapa:** la edición de un turno no avanza (se guarda con Guardar turno).
- **Turno 78:** no hay siguiente turno; marcar x2/diosa guarda la marca y se pulsa Iniciar para archivar e iniciar otra carrera.
- Feedback tras avanzar: `x2 Carrera · turno 4`, `Diosa roja activada · turno 7`, etc. El widget/overlay muestran ya el turno siguiente y su resumen de rombos.
- 4 tests unitarios nuevos en `FragmentRulesTest`: avance tras x2 normal, pausa cuando el x2 llena con 6 rombos y avance al elegir diosa, avance al activar con la sabiduría llena, y que no avance en el turno 78.

### 2.2. Se mantiene lo de v1.2.0 y v1.1.0

- **Iniciar inmediato:** un toque archiva la carrera actual en el historial y empieza otra en el turno 1 (sin segundo toque ni diálogo).
- **Apariencia del widget flotante:** Fondo `Sólido`/`Translúcido` y Tamaño `Pequeño`/`Mediano`/`Grande`, persistentes y en vivo; la burbuja colapsada sigue en 58 dp.
- **Reglas de rombos:** 1 rombo/acción desde el turno 3; x2 = 2; topes 7/8; diosa solo con la sabiduría llena o llenándose; activar consume los 8 y ese turno no suma rombos; lista sin usar automática; migración de datos de v1.0.0.

## 3. CI (GitHub Actions)

Workflow: [.github/workflows/android.yml](../.github/workflows/android.yml) — https://github.com/MaximillionSnyder/RevisorDiosas/actions/workflows/android.yml

### 3.1. Jobs

- **Tests, lint y APK debug:** JDK 17, SDK Android 37, build-tools 36/37, Gradle 9.5.0. `testDebugUnitTest`, `lintDebug`, `assembleDebug`, firma con `apksigner` y subida del APK debug.
- **Smoke en emulador:** Android 14 (API 34, x86_64, perfil Pixel 6, `google_apis`, KVM); instala el APK debug y ejecuta `ci/smoke.py`.
- **Firmar y publicar Release:** solo tags `v*`; depende de `build` y `smoke`; comprueba tag contra `versionName`, descifra el keystore, ejecuta `assembleRelease`, verifica firma/metadatos y publica la Release con el APK.

### 3.2. Runs de esta versión

| Run | Commit | Evento | Resultado | Nota |
| --- | --- | --- | --- | --- |
| [51425378473](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/51425378473) | `7f2ad54` | push main | ✅ | **Run de `main` de la v1.3.0:** build, 46 tests, lint y smoke completo con avance automático, pausa del x2 con 6 rombos, reglas, apariencia y tamaños. |
| [51427862638](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/51427862638) | `5eb60e8` | push main | ✅ | Documentación final v1.3.0: build + smoke en verde. |
| [51427870738](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/51427870738) | `5eb60e8` | tag v1.3.0 | ✅ | Build + 46 tests + lint + smoke + **release v1.3.0** firmada y publicada. |

Runs anteriores: [51102202060](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/51102202060) (main v1.2.0 ✅), [51105257163](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/51105257163) (tag v1.2.0 ✅), [51105250815](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/51105250815) (main docs v1.2.0 ✅), [51108742128](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/51108742128) (main docs v1.2.0 ✅). Los dos intentos previos de v1.2.0 fallaron por ANRs del Pixel Launcher del emulador, ajenos a la app ([51099133240](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/51099133240), [51100698552](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/51100698552)).

### 3.3. Pruebas unitarias (46)

- `GrandmastersTest` (4): 78 turnos, calendario, hitos y carreras especiales.
- `FragmentRulesTest` (17): turnos 1–2 sin rombos; 1 rombo/acción desde el 3; x2 = 2; llenado al final del turno 10; topes 7/8; activación al llenar o con barra llena; consumo y reinicio a 0; esperas automáticas; validación/migración; **avance automático tras x2/diosa, pausa con 6 rombos + x2 y sin avance en el turno 78**.
- `RunStateTest` (19): acciones, bloqueos, activaciones, edición válida/inválida, estadísticas y rachas.
- `RunCodecTest` (6): ida y vuelta, listas, corrupción, formato antiguo y normalización.

### 3.4. Smoke test de emulador (run 51425378473)

Flujo de `ci/smoke.py` (todo en verde; capturas en el artefacto `revisora-de-diosas-smoke`):

1. App vacía → captura `01-inicio.png` (tarjeta con Fondo y Tamaño); Iniciar carrera → turnos 1–3 con la app; medidor `1 / 8`.
2. Widget de inicio (`RemoteViews` real):
   - **x2 Carrera en turno 3** → la app avanza sola a **Turno 4** con `Rombos 3/8 · x2 1`; prefs `3|C||0`; captura `05-widget-x2-carrera.png`.
   - **x2 Entreno en turno 4** → avanza a turno 5 (`Rombos 5/8 · x2 2`, `4|E||0`).
   - **x2 Entreno en turno 5** → avanza a turno 6 (`Rombos 7/8 · x2 3`, `5|E||0`).
   - En turno 6 sin x2: `Diosa roja` bloqueada; no escribe ni avanza; captura `06-widget-diosa-bloqueada.png`.
   - **x2 Carrera en turno 6** (6 rombos) → llena (8/8) y **se queda en el turno 6**: `Rombos 8/8 · x2 4`; prefs `6|C||0`; captura `07-widget-lleno.png`.
   - **Diosa roja en turno 6** → activa, consume los 8 y avanza sola a **Turno 7** (`Rombos 1/8 · x2 4 · Diosas 1`); prefs `6|C|RO|0`; captura `08-widget-activacion.png`.
   - x2 en turnos 7, 8 y 9 → cada uno avanza solo; turno 10 con 6 rombos: `x2 Carrera` llena y **se queda en el turno 10** (`8/8 · x2 8`).
   - `Turno +1` manual → turno 11 lleno y en espera (`Listas 1`); captura `09-widget-espera.png`; x2 bloqueado; `Lista sin usar` no escribe ni avanza.
   - `Turno +1` → turno 12 (`Listas 2`); `Diosa azul` → activa y avanza sola a **Turno 13** (`Rombos 1/8 · x2 8 · Diosas 2 · Listas 1`); prefs `12||AZ|0`; captura `09b-widget-tras-diosa.png`.
3. Persistencia: matar proceso y reabrir; turno 13, 8 dobles (4 entreno · 4 carrera · 0 otro, 62 %), 2 diosas (1 azul, 1 roja) y 1 turno de espera (racha 0, máx 1, 1 espera); `10-carrera-turno-13.png`, `10b-resumen.png`.
4. Diálogo del mapa en turno 6: «Rombos: 6/8 → 0/8…»; `11-dialogo-turno.png`.
5. Historial vacío; **un toque en Iniciar** desde la app archiva el turno 13 y empieza en turno 1; historial y detalle; `12`, `14`–`16`.
6. Guía con avance automático, reglas, apariencia y espera; `17`–`19`.
7. **Un toque en Iniciar** en el widget: archiva el turno 2 y empieza en turno 1; historial 2; `20-widget-reinicio.png`.
8. Widget flotante: `Translúcido` guardado (`ui_translucent=true`, `20b-ajustes-widget.png`); overlay; `Turno +1` ×2 → turno 3; `x2 Carrera` → **avanza solo a Turno 4**; `Diosa roja` en turno 4 bloqueada (2 rombos); prefs turn 4 con `3|C||0` y sin marcas en 4; captura `23-flotante-acciones.png`; arrastre, burbuja de 58 dp, reapertura y cierre; `21`, `22`, `24`–`26`.
9. Tamaños: `Grande` (`ui_size=L`) → panel de 974 px (`27-flotante-grande.png`); `Pequeño` (`ui_size=S`) → 722 px (`28-flotante-pequeno.png`); cierre con ×.
10. Robustez del emulador: `hide_error_dialogs=1`, espera de `sys.boot_completed`, force-stop del launcher y cierre automático de ANR del launcher.

Capturas de referencia en `docs/verificacion/capturas/` (v1.2.0): `flotante.png` (translúcido en acción), `ajustes.png`, `flotante-burbuja.png`, `flotante-inicio.png`, `carrera.png`, `resumen.png`, `guia.png`, `historial.png`. Las capturas del run v1.3.0 están en el artefacto `revisora-de-diosas-smoke`.

## 4. Dispositivo real (POCO X6 Pro 5G)

- Modelo `2311DRK48G` (POCO X6 Pro 5G), Android 15 / HyperOS, 1220×2712 px, 480 dpi. Sesión ADB inalámbrica `192.168.1.73:44269` durante la v1.0.0.
- **v1.0.0:** instalada y probada en el teléfono (permiso de overlay vía Ajustes, activación, botones, arrastre, burbuja, cierre, reinicio). Es la última versión que se instaló por ADB.
- **v1.1.0, v1.2.0 y v1.3.0:** el puerto ADB `44269` rechaza conexión («Connection refused»); los APK se dejan copiados en **Descargas** (`/sdcard/Download/RevisoraDeDiosas-vX.Y.Z.apk`) y el usuario los instala manualmente encima de la versión instalada. La misma clave de firma conserva datos; desde v1.0.0 se migran las reglas de rombos.

## 5. APK release v1.3.0

| Dato | Valor |
| --- | --- |
| Release | [v1.3.0](https://github.com/MaximillionSnyder/RevisorDiosas/releases/tag/v1.3.0) |
| Asset | [RevisoraDeDiosas-v1.3.0.apk](https://github.com/MaximillionSnyder/RevisorDiosas/releases/download/v1.3.0/RevisoraDeDiosas-v1.3.0.apk) |
| Tamaño | 8,428,337 bytes (~8.0 MiB) |
| SHA-256 | `e7b543b91d624ae2b70ce9fa704af0163c06ac3039a68bf7063f65b3ca69547c` |
| Paquete / versión | `com.revisordiosas.app` · `versionName 1.3.0` · `versionCode 4` |
| SDK | `minSdk 26` · `targetSdk 37` · `compileSdk 37` |
| ABIs | `arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64` |
| Firma | APK Signature Scheme v2 ✅ y v3 ✅ (v1 desactivado). RSA 2048. |
| Certificado | `CN=RevisoraDeDiosas, OU=Personal, O=MaximillionSnyder, L=Lima, ST=Lima, C=PE` |
| SHA-256 del certificado | `94:E9:F6:4B:86:60:48:28:29:52:FF:DE:2D:A7:13:27:85:08:78:95:83:28:98:BD:A9:71:A1:7E:9C:2A:7A:DD` |
| Permisos | `SYSTEM_ALERT_WINDOW`, `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_SPECIAL_USE`, `POST_NOTIFICATIONS` + permiso interno de receivers. **Sin `INTERNET`**, sin accesibilidad ni captura de pantalla. |
| Componentes | `MainActivity`; `FloatingWidgetService` (`foregroundServiceType="specialUse"`); `TrackerWidgetProvider`; `provides-component: app-widget` |
| Job de publicación | [run 51427870738](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/51427870738), job «Firmar y publicar Release» ✅ |
| Publicada | 2026-12-23 20:24:56 UTC |
| Copia local | `entrega/RevisoraDeDiosas-v1.3.0.apk` (ignorada por git) |
| Copia en el teléfono | `/sdcard/Download/RevisoraDeDiosas-v1.3.0.apk` (Descargas), mismo SHA-256; para instalación manual del usuario |

Verificaciones sobre el archivo descargado:

- `sha256sum` coincide con el digest del asset en GitHub (`e7b543b9…547c`) tanto en la copia local como en `/sdcard/Download`.
- `apksigner verify --verbose --print-certs` → «Verifies», v2 y v3; huella del certificado igual a la clave persistente y a las releases anteriores.
- `aapt2 dump badging` / `dump permissions` → paquete, versión 1.3.0 (versionCode 4), SDK, ABIs, permisos y componente de widget esperados.
- Notas de la Release actualizadas a mano con las novedades, hashes y runs; el workflow queda actualizado para futuros tags.
- **No instalada por ADB** (puerto rechazado); el APK está en Descargas para que el usuario lo instale encima de la versión que tenga sin perder datos.

## 6. Limitaciones de la verificación

- La v1.3.0 se verificó en el emulador del CI y en las 46 pruebas unitarias, no en el POCO real (ADB no disponible). El APK release queda publicado, verificado en firma/metadatos y copiado en Descargas para instalación manual.
- **Avance automático:** no aplica en turnos de espera sin opción marcada, en la Lista sin usar, en la edición del mapa ni en el turno 78. En el x2 que llena la sabiduría con 6 rombos la app se detiene a propósito para permitir el combo x2 + diosa o dejar esperando con Turno +1.
- El fondo translúcido y los tamaños se aplican solo al widget flotante; el widget de inicio opcional mantiene su fondo y el tamaño que le asigna el launcher. El modo translúcido usa fondo del panel al ~59 %; sobre fondos muy claros del juego el contraste del texto puede bajar (el modo Sólido está a un toque). La burbuja colapsada mide siempre 58 dp.
- Iniciar es inmediato: archiva la carrera anterior en el historial; un toque accidental no borra datos.
- La app no registra el color de cada fragmento ni el extra de «Progenitors and Guides».
- El smoke del emulador sufrió ANRs del Pixel Launcher ajenos a la app; se añadieron supresión de diálogos y reinicio del launcher.
