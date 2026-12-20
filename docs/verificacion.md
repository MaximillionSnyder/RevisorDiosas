# Verificación

Registro de lo que se comprobó, con qué herramienta y con qué resultado. La verificación oficial es el **CI de GitHub Actions**; además se probó en un **POCO X6 Pro 5G real** por ADB inalámbrico.

## 1. Resumen

| Comprobación | Dónde | Resultado |
| --- | --- | --- |
| Tests unitarios (22) | GitHub Actions | ✅ |
| Lint bloqueante (`lintDebug`) | GitHub Actions | ✅ |
| Compilación debug + firma | GitHub Actions | ✅ |
| Smoke en emulador Android 14: app, widget de inicio, **widget flotante**, persistencia, mapa, historial y guía | GitHub Actions | ✅ |
| Compilación release + firma persistente | GitHub Actions (tag `v1.0.0`) | ✅ |
| Publicación de APK release en GitHub Releases | GitHub Actions + GitHub Releases | ✅ [v1.0.0](https://github.com/MaximillionSnyder/RevisorDiosas/releases/tag/v1.0.0) |
| Instalación y prueba en POCO X6 Pro 5G (Android 15, HyperOS) | ADB inalámbrico | ✅ build debug y APK release final |

- **Run final de `main`:** [50678806215](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/50678806215) — build, lint, tests y smoke en verde (commit `5545599`).
- **Run del tag `v1.0.0`:** [50678935063](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/50678935063) — build, smoke y release firmada con clave persistente; APK publicado.
- **APK publicado:** `RevisoraDeDiosas-v1.0.0.apk` (8,411,949 bytes), SHA-256 `0cf1c5298123b4b2cb031e0af89695afc0d6811a8e7d794f5c19ef59e3fb7a1b`. Ver sección 4.

## 2. CI (GitHub Actions)

Workflow: [.github/workflows/android.yml](../.github/workflows/android.yml) — https://github.com/MaximillionSnyder/RevisorDiosas/actions/workflows/android.yml

### 2.1. Jobs

- **Tests, lint y APK debug:** JDK 17, SDK Android 37, build-tools 36/37, Gradle 9.5.0. Ejecuta `testDebugUnitTest`, `lintDebug`, `assembleDebug`, verifica la firma con `apksigner` y sube el APK debug.
- **Smoke en emulador:** emulador Android 14 (API 34, x86_64, perfil Pixel 6, `google_apis`, KVM). Instala el APK debug y ejecuta `ci/smoke.py`: recorre la app, prueba el `RemoteViews` real del widget de inicio en un host de depuración, prueba el **widget flotante real** (permiso de overlay, ventana `TYPE_APPLICATION_OVERLAY`, botones, arrastre, burbuja y cierre) y guarda capturas.
- **Firmar y publicar Release:** solo para tags `v*`; depende de `build` y `smoke`. Comprueba que el tag coincide con `versionName`, descifra el keystore desde secretos, ejecuta `assembleRelease`, verifica firma y metadatos con `apksigner`/`aapt2`, publica la Release y sube el APK.

### 2.2. Runs relevantes

| Run | Commit | Evento | Resultado | Nota |
| --- | --- | --- | --- | --- |
| [50670418693](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/50670418693) | `4a719ff` | push main | ❌ | `android-actions/setup-android@v3` intentó instalar el paquete `tools`, que ya no existe. Se sustituyó por el `sdkmanager` del runner. |
| [50670548180](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/50670548180) | `9834771` | push main | ✅ | Primer build completo: tests, lint, APK debug y firma. |
| [50670940143](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/50670940143) | `6bdfe23` | tag v1.0.0 | ✅ | Primera Release, con APK **debug** y clave de depuración efímera; se reemplazó por una Release firmada con clave persistente para permitir actualizaciones. |
| [50671418427](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/50671418427) | `76c7aa7` | push main | ❌ | Primer smoke: error de script (`adb()` devolvía `CompletedProcess`). |
| [50671984851](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/50671984851) | `3b80b87` | push main | ❌ | Smoke: el helper de scroll se saltaba el resumen y la expectativa decía «2 entreno» cuando el estado tenía 1. Corregidos ambos. |
| [50672952172](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/50672952172) | `c2c6984` | push main | ❌ | Seguía fallando la misma expectativa (el scroll ya funcionaba); se corrigió el texto esperado. |
| [50673858601](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/50673858601) | `5e1651d` | push main | ✅ | Build + lint + smoke completos (widget de inicio 4×2). Las capturas revelaron subtítulos recortados en el resumen; corregido en `7e7ca8d`. |
| [50675128834](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/50675128834) | `7e7ca8d` | push main | ✅ | Smoke con el resumen corregido; capturas revisadas visualmente. |
| [50676053265](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/50676053265) | `6eda5fe` | push main | ❌ | Compilación del servicio flotante: `layoutInflater` no existe en `Service`; se cambió a `LayoutInflater.from(this)`. |
| [50676986605](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/50676986605) | `441b36e` | push main | ❌ | Smoke con overlay: `am start` de MainActivity no la traía al frente porque la vista previa de depuración estaba encima; se añadió `--activity-clear-top`. |
| [50677870005](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/50677870005) | `1ca014c` | push main | ✅ | Primer smoke con el widget flotante real en verde. El script tocaba el texto «Carrera» y marcaba x2 Carrera por error; se corrigió para la siguiente ejecución. |
| [50678806215](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/50678806215) | `5545599` | push main | ✅ | **Run final de main:** tests, lint, APK debug y smoke limpio del widget flotante; release omitida por no ser tag. |
| [50678935063](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/50678935063) | `5545599` | tag v1.0.0 | ✅ | **Run de release:** build, smoke y firma/publicación de la Release v1.0.0. |

### 2.3. Pruebas unitarias

22 tests JUnit 4, todos en verde en CI:

- `GrandmastersTest` (4): 78 turnos, años de 24, calendario (Make Debut = turno 12, diciembre 1.ª mitad = 23, etc.), hitos, campamentos 37–40 / 61–64, carreras especiales.
- `RunStateTest` (13): inicio en turno 1, avance incremental con tope 78, alternancia/borrado de x2, activación de diosa y limpieza de «lista sin usar», bloqueo de lista con diosa activa, edición de turnos pasados/futuros, normalización, estadísticas y bloques de espera.
- `RunCodecTest` (5): ida y vuelta, listas, datos corruptos, normalización y descarte de turnos futuros.

### 2.4. Lint

`lintDebug` pasa como paso bloqueante en CI. Los avisos que quedan (versiones de dependencias, `SmallSp` en el widget, etc.) no bloquean. Se corrigió el error `NewApi` de `windowLightNavigationBar` (se configura por código con `enableEdgeToEdge`/`SystemBarStyle`).

### 2.5. Smoke test de emulador

Archivo: `ci/smoke.py`. Emulador: Android 14 (API 34), x86_64, perfil Pixel 6, `google_apis`, KVM. Artefacto: `revisora-de-diosas-smoke` de cada run.

Flujo comprobado (run final [50678806215](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/50678806215)):

1. Arranque de la app vacía; inicio de carrera; avance de turno con los botones de la app.
2. Inflado del **RemoteViews real** del widget de inicio en un host de depuración: tocados `x2 Carrera`, `Turno +1`, `Lista sin usar`, `x2 Entreno`, `Diosa azul`, bloqueo de lista con diosa activa, etc.; estado comprobado contra `SharedPreferences`.
3. Muerte del proceso y reapertura: la carrera persiste; resumen con `2` dobles, `2` diosas y `3` listas con racha `2`; capturas `10-carrera-turno-7.png` y `10b-resumen.png`.
4. Diálogo de edición del turno 3 desde el mapa; cancelación.
5. Historial vacío; reinicio desde la app con confirmación y archivado de la carrera; historial con una carrera y detalle expandido.
6. Guía y scroll.
7. Doble toque de `Iniciar` en el widget de inicio: archiva y empieza en turno 1.
8. **Widget flotante:** concesión de `SYSTEM_ALERT_WINDOW` por appops y `POST_NOTIFICATIONS`; activación desde la tarjeta de la app; servicio en primer plano; ventana overlay creada con ancho 840 px (320 dp) en una pantalla de 1080 px; sigue visible al pulsar Home; acciones `Turno +1`, `x2 Carrera`, `Diosa roja` con estado `2|C|RO|0`; arrastre desde la cabecera; colapso a burbuja de 152×152 px (58 dp); reapertura tocando la burbuja; cierre con `×` y parada del servicio.

Capturas del run final (artefacto `revisora-de-diosas-smoke`): `20-flotante-sobre-app.png`, `21-flotante-sobre-inicio.png` (incluida en `capturas/flotante-inicio.png`), `22-flotante-acciones.png`, `23-flotante-arrastrado.png`, `24-flotante-burbuja.png`, `25-flotante-cerrado.png`.

Observación: `uiautomator dump` no incluye la ventana flotante por ser `FLAG_NOT_FOCUSABLE`; el smoke calcula los centros de los botones a partir del frame de `dumpsys window` y de la geometría fija de `floating_panel.xml`, y confirma las acciones leyendo `SharedPreferences` con `run-as` (build debug). En la build release no se puede usar `run-as`; la comprobación es visual.

## 3. Verificación en dispositivo real (POCO X6 Pro 5G)

- **Equipo:** POCO X6 Pro 5G, modelo `2311DRK48G`, `duchamp_global`, Android 15 / HyperOS, pantalla 1220×2712 px, 480 dpi (407 dp de ancho). Emparejado por depuración inalámbrica (`adb pair`); sesión ADB en `192.168.1.73:44269`.
- **Pruebas:** builds debug del CI y, al final, el **APK release v1.0.0** publicado.

### 3.1. Comprobaciones realizadas con builds debug

- [x] Instalación por ADB (diálogo «Instalar vía USB» de HyperOS; se marcó «Recordar mi elección»).
- [x] Arranque de la app, `uiautomator dump` y capturas.
- [x] Acciones del widget de inicio por `am broadcast`: `START`, `NEXT`, `DOUBLE_RACE`, `GODDESS_RED`, `READY`, `NEXT`, `DOUBLE_TRAINING`, `GODDESS_BLUE`; estado en `SharedPreferences` y UI actualizada en vivo. `READY` fue rechazado correctamente cuando ya había una diosa activa en el turno.
- [x] Vista previa del `RemoteViews` real del widget en el teléfono: pulsados `x2 Carrera`, `Turno +1`, `Lista sin usar` y `Diosa roja`; prefs `1|C||0`, `2|||1` y después `2||RO|0` (la lista se limpió al activar la diosa).
- [x] Widget de inicio añadido al launcher de HyperOS: apareció en el selector de widgets y se renderizó. Con 4×3 se detectó una banda vacía inferior; se rediseñó a 4×2 con filas flexibles. El widget 4×2 se verificó en vista previa; el widget de inicio 4×2 no se dejó instalado en el teléfono (es opcional, el flotante es el principal).
- [x] Diálogo «¿Iniciar una nueva carrera?»: archivó la carrera del turno 4 en el historial y comenzó en el turno 1.
- [x] **Widget flotante:**
  - [x] Permiso de overlay: con el permiso denegado, pulsar **Activar** abrió `Settings$OverlaySettingsActivity`; se activó «Permitir mostrar sobre otras apps», se volvió a la app y el callback arrancó el servicio automáticamente (fue necesario volver desde la ficha de la app a la lista y de nuevo a la app).
  - [x] Ventana `TYPE_APPLICATION_OVERLAY` de 960×483 px (320×161 dp) en pantalla de 407 dp de ancho: no ocupa toda la pantalla. Servicio en primer plano con notificación de baja prioridad y acción «Cerrar».
  - [x] Botones del panel: `Iniciar`, `Turno +1` (×2), `x2 Carrera`, `Diosa roja`, `Lista sin usar`, `Turno +1`, `Lista sin usar`; prefs resultantes: turno 3 con `3|C|RO|0`, turno 4 con `4|||1`.
  - [x] Arrastre desde la cabecera: ventana movida de `(30,360)` a `(188,1065)`.
  - [x] Colapso con `—`: burbuja de 174×174 px (58 dp); tocar la burbuja reabrió el panel.
  - [x] Superposición sobre otra app: al pulsar Home, el panel siguió visible sobre el launcher.
  - [x] Cierre con `×`: la ventana desapareció y el servicio se detuvo.
  - [x] Doble toque de `Iniciar` en el panel: mostró «Toca Iniciar otra vez para reiniciar», archivó la carrera del turno 4 y empezó en el turno 1.
- [x] Capturas reales incluidas: `capturas/flotante.png` (panel activo sobre la app) y `capturas/flotante-burbuja.png` (burbuja).

### 3.2. Comprobaciones realizadas con la release final

- [x] Desinstalación de la build debug e instalación de `RevisoraDeDiosas-v1.0.0.apk` por ADB (con el diálogo de HyperOS). `dumpsys package` confirma `versionName=1.0.0`, `versionCode=1`, `minSdk=26`, `targetSdk=37`.
- [x] Con el permiso de overlay revocado (`pm clear` lo deja en `ignore`), pulsar **Activar** en la release abrió Ajustes («Mostrar sobre otras apps»).
- [x] Permiso concedido por `appops set … SYSTEM_ALERT_WINDOW allow`; activación desde la tarjeta **Activar**; servicio `FloatingWidgetService` en primer plano; ventana overlay en `(30,360)` de 960×483 px, también visible sobre el launcher.
- [x] Acciones sobre la release: `Iniciar`, `Turno +1`, `x2 Carrera`, `Diosa roja` → el panel mostró `Turno 2 / 78` y «Diosa roja activada · turno 2», con `x2 Carrera` y `Diosa roja` resaltados (captura de la prueba en `entrega/`, no versionada por incluir el inicio personal).
- [x] Cierre con `×`: la ventana desapareció.
- [x] Limpieza de datos de prueba (`pm clear`), permiso de overlay concedido de nuevo y widget flotante activado en estado limpio (`Sin carrera`, `78 turnos · 3 diosas · pulsa Iniciar`). La app quedó instalada con la release y el panel activo sobre el launcher, sin carrera de prueba. Captura: `capturas/flotante-release.png` (panel limpio sobre la app).
- [x] La APK descargada de la Release coincide con el digest publicado por GitHub (`sha256:0cf1c529…`) y su certificado es el de la clave persistente (sección 4).

### 3.3. Incidencias encontradas en el dispositivo real

1. **Widget de inicio 4×3 dejaba una banda vacía** en HyperOS (3 filas de ~269 dp para un contenido de ~160 dp) → se pasó a 4×2 con filas de peso flexible; el widget flotante aplicó el mismo criterio compacto (320×161 dp).
2. **El selector de widgets de HyperOS no indexaba la app en la búsqueda** recién instalada; apareció al recorrer la lista de «Aplicaciones con múltiples widgets». No afecta al widget flotante.
3. **El botón «Instalar vía USB» de HyperOS** pide confirmación al reinstalar por ADB; se automatizó el toque en «Instalar» y se marcó «Recordar mi elección».
4. **El panel flotante no aparece en `uiautomator dump`** por ser una ventana no enfocable; para el smoke se calculan sus coordenadas a partir del frame de `dumpsys window` y de la geometría fija del layout. Los botones se validaron por estado en `SharedPreferences` y por capturas.
5. **`pm clear` deja el permiso de overlay en `ignore`** (HyperOS/Android); tras limpiar datos hay que volver a conceder «Mostrar sobre otras apps». En la release se pulsó Activar sin permiso y se abrió Ajustes correctamente.
6. **La vista previa de depuración quedaba encima de MainActivity**: al lanzar MainActivity desde `am start`, Android traía la tarea al frente con la vista previa arriba. Se añadió `--activity-clear-top` en el smoke.
7. **El texto «Carrera» aparece dos veces en la pantalla Carrera** (pestaña inferior y botón x2 Carrera de acciones rápidas): el smoke tocaba la primera coincidencia y marcaba un doble sin querer. Se cambió la navegación del smoke para no depender de ese texto.

## 4. APK release final

| Dato | Valor |
| --- | --- |
| Release | [v1.0.0](https://github.com/MaximillionSnyder/RevisorDiosas/releases/tag/v1.0.0) |
| Asset | [RevisoraDeDiosas-v1.0.0.apk](https://github.com/MaximillionSnyder/RevisorDiosas/releases/download/v1.0.0/RevisoraDeDiosas-v1.0.0.apk) |
| Tamaño | 8,411,949 bytes (~8.0 MiB) |
| SHA-256 | `0cf1c5298123b4b2cb031e0af89695afc0d6811a8e7d794f5c19ef59e3fb7a1b` |
| Paquete / versión | `com.revisordiosas.app` · `versionName 1.0.0` · `versionCode 1` |
| SDK | `minSdk 26` · `targetSdk 37` · `compileSdk 37` |
| ABIs | `arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64` |
| Firma | APK Signature Scheme v2 ✅ y v3 ✅ (v1 desactivado). RSA 2048. |
| Certificado | `CN=RevisoraDeDiosas, OU=Personal, O=MaximillionSnyder, L=Lima, ST=Lima, C=PE` |
| SHA-256 del certificado | `94:E9:F6:4B:86:60:48:28:29:52:FF:DE:2D:A7:13:27:85:08:78:95:83:28:98:BD:A9:71:A1:7E:9C:2A:7A:DD` |
| Permisos | `SYSTEM_ALERT_WINDOW`, `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_SPECIAL_USE`, `POST_NOTIFICATIONS` + permiso interno de receivers. **Sin `INTERNET`**, sin accesibilidad ni captura de pantalla. |
| Componentes | `MainActivity`; `FloatingWidgetService` (`foregroundServiceType="specialUse"`); `TrackerWidgetProvider`; `provides-component: app-widget` |
| Job de publicación | [run 50678935063](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/50678935063), job «Firmar y publicar Release» ✅ |
| Publicada | 2026-12-20 21:05:24 UTC |
| Copia local | `entrega/RevisoraDeDiosas-v1.0.0.apk` (ignorada por git) |

Verificaciones sobre el archivo descargado:

- `sha256sum` coincide con el digest del asset en GitHub (`0cf1c529…`).
- `apksigner verify --verbose --print-certs` → «Verifies», v2 y v3; huella del certificado igual a la registrada en [firma.md](firma.md) y usada para firmar.
- `aapt2 dump badging` / `dump permissions` → paquete, versión, SDK, ABIs, permisos y componente de widget esperados.
- `aapt2 dump xmltree AndroidManifest.xml` → servicio con `foregroundServiceType=0x40000000` (`specialUse`).
- Instalada y probada en el POCO X6 Pro 5G (sección 3.2).

Nota: las notas de la Release se actualizaron manualmente para describir el widget flotante, los permisos y los hashes; el workflow quedó actualizado para que los próximos tags generen notas equivalentes. El tag `v1.0.0` apunta a `5545599`; las actualizaciones posteriores de documentación en `main` no cambian el APK.

## 5. Limitaciones de la verificación

- El smoke del emulador no usa el launcher para añadir el widget flotante: lo activa desde la app y valida la ventana real, el servicio y los toques. El widget de inicio se prueba con un host de depuración, no colocándolo en el launcher del emulador.
- No se probó en otros fabricantes/launchers; HyperOS añade permisos extra que pueden requerir activación manual.
- La app no lee el juego; todas las pruebas de datos son de registro manual.
- En la release no se puede leer `SharedPreferences` con `run-as`; las acciones del widget flotante de la release se verificaron visualmente (cabecera, resaltados y capturas), mientras que en la build debug se verificaron además contra el fichero de preferencias.
- El widget de inicio 4×2 no se dejó añadido al launcher del teléfono en la prueba final; el flujo principal es el widget flotante.
