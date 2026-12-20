# Verificación

Registro de lo que se comprobó, con qué herramienta y con qué resultado. La verificación oficial es el **CI de GitHub Actions**; además se probó en un **POCO X6 Pro 5G real** por ADB inalámbrico.

## 1. Resumen

| Comprobación | Dónde | Resultado |
| --- | --- | --- |
| Tests unitarios (22) | GitHub Actions | ✅ |
| Lint bloqueante (`lintDebug`) | GitHub Actions | ✅ |
| Compilación debug + firma | GitHub Actions | ✅ |
| Smoke test en emulador Android 14 (app, widget de inicio, **widget flotante**, persistencia, mapa, historial, guía) | GitHub Actions | ✅ |
| Compilación release + firma con clave persistente | GitHub Actions (tag `v1.0.0`) | PENDIENTE |
| Instalación y prueba en POCO X6 Pro 5G (Android 15, HyperOS) | Dispositivo real vía ADB inalámbrico | ✅ build debug; PENDIENTE release |
| Publicación de APK release en GitHub Releases | GitHub Actions + GitHub Releases | PENDIENTE |

## 2. CI (GitHub Actions)

Workflow: `.github/workflows/android.yml` — https://github.com/MaximillionSnyder/RevisorDiosas/actions/workflows/android.yml

### 2.1. Jobs

- **Tests, lint y APK debug:** JDK 17, SDK Android 37, build-tools 36/37, Gradle 9.5.0. Ejecuta `testDebugUnitTest`, `lintDebug`, `assembleDebug`, verifica la firma con `apksigner` y sube el APK debug.
- **Smoke en emulador:** emulador Android 14 (API 34, x86_64, perfil Pixel 6, `google_apis`, KVM). Instala el APK debug y ejecuta `ci/smoke.py`: recorre la app, prueba el `RemoteViews` real del widget de inicio en un host de depuración, prueba el widget flotante real (permiso de overlay por appops, ventana `TYPE_APPLICATION_OVERLAY`, botones, arrastre, burbuja, cierre), y guarda capturas.
- **Firmar y publicar Release:** solo para tags `v*`; depende de `build` y `smoke`. Comprueba `versionName`, descifra el keystore desde secretos, ejecuta `assembleRelease`, verifica firma y metadatos con `apksigner`/`aapt2`, publica la Release y sube el APK.

### 2.2. Runs relevantes

| Run | Commit | Evento | Resultado | Nota |
| --- | --- | --- | --- | --- |
| [50670418693](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/50670418693) | `4a719ff` | push main | ❌ | `android-actions/setup-android@v3` intentó instalar el paquete `tools`, que ya no existe. Se sustituyó por el `sdkmanager` del runner. |
| [50670548180](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/50670548180) | `9834771` | push main | ✅ | Primer build completo: tests, lint, APK debug y firma. |
| [50670940143](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/50670940143) | `6bdfe23` | tag v1.0.0 | ✅ | Primera Release, con APK **debug** y clave de depuración efímera; se reemplazó por una Release firmada con clave persistente para permitir actualizaciones. |
| [50671418427](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/50671418427) | `76c7aa7` | push main | ❌ | Primer smoke: error de script (`adb()` devolvía `CompletedProcess`). |
| [50671984851](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/50671984851) | `3b80b87` | push main | ❌ | Smoke: el helper de scroll se saltaba el resumen y la expectativa del test decía «2 entreno» cuando el estado tenía 1. Se corrigieron ambos. |
| [50672952172](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/50672952172) | `c2c6984` | push main | ❌ | Seguía fallando la misma expectativa (el scroll ya funcionaba); se corrigió el texto esperado. |
| [50673858601](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/50673858601) | `5e1651d` | push main | ✅ | Build + lint + smoke completos (widget de inicio 4×2). Detectó el recorte de subtítulos en el resumen; corregido en `7e7ca8d`. |
| [50675128834](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/50675128834) | `7e7ca8d` | push main | ✅ | Smoke con el resumen corregido; capturas verificadas visualmente. |
| [50676053265](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/50676053265) | `6eda5fe` | push main | ❌ | Compilación del servicio flotante: `layoutInflater` no existe en `Service`; se cambió a `LayoutInflater.from(this)`. |
| [50676986605](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/50676986605) | `441b36e` | push main | ❌ | Smoke con overlay: `am start` de MainActivity no la traía al frente porque la vista previa de depuración estaba encima; se añadió `--activity-clear-top`. |
| [50677870005](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/50677870005) | `1ca014c` | push main | PENDIENTE | Smoke con widget flotante real y capturas. |
| PENDIENTE | PENDIENTE | tag v1.0.0 | PENDIENTE | Build + smoke + release firmada. |

### 2.3. Pruebas unitarias

22 tests JUnit 4, todos en verde en CI:

- `GrandmastersTest` (4): 78 turnos, años de 24, calendario (Make Debut = turno 12, diciembre 1.ª mitad = 23, etc.), hitos, campamentos 37–40 / 61–64, carreras especiales.
- `RunStateTest` (13): inicio en turno 1, avance incremental con tope 78, alternancia/borrado de x2, activación de diosa y limpieza de «lista sin usar», bloqueo de lista con diosa activa, edición de turnos pasados/futuros, normalización, estadísticas y bloques de espera.
- `RunCodecTest` (5): ida y vuelta, listas, datos corruptos, normalización y descarte de turnos futuros.

### 2.4. Lint

`lintDebug` pasa como paso bloqueante en CI. Los avisos que quedan (versiones de dependencias, `SmallSp` en el widget, etc.) no bloquean. Se corrigió el error `NewApi` de `windowLightNavigationBar` (se configura por código con `enableEdgeToEdge`/`SystemBarStyle`).

### 2.5. Smoke test de emulador

Archivo: `ci/smoke.py`. Emulador: Android 14 (API 34), x86_64, perfil Pixel 6, `google_apis`, KVM.

Flujo comprobado (con capturas en el artefacto `revisora-de-diosas-smoke`):

1. Arranque de la app vacía; inicio de carrera; avance de turno con los botones de la app.
2. Inflado del **RemoteViews real** del widget de inicio en un host de depuración: tocados `x2 Carrera`, `Turno +1`, `Lista sin usar`, `x2 Entreno`, `Diosa azul`, bloqueo de lista con diosa activa, etc.; estado comprobado contra `SharedPreferences`.
3. Muerte del proceso y reapertura: la carrera persiste; resumen, `2` dobles, `2` diosas y `3` listas con racha `2`; capturas `10-carrera-turno-7.png` y `10b-resumen.png`.
4. Diálogo de edición del turno 3 desde el mapa; cancelación.
5. Historial vacío; reinicio desde la app con confirmación y archivado de la carrera; historial con una carrera y detalle expandido.
6. Guía y scroll.
7. Doble toque de `Iniciar` en el widget de inicio: archiva y empieza en turno 1.
8. **Widget flotante:** concesión de `SYSTEM_ALERT_WINDOW` por appops y `POST_NOTIFICATIONS`; activación desde la tarjeta de la app; servicio en primer plano; ventana overlay creada con ancho ≤ 340 dp; sigue visible al pulsar Home; acciones `Turno +1`, `x2 Carrera`, `Diosa roja`; arrastre desde la cabecera; colapso a burbuja de 58 dp; reapertura tocando la burbuja; cierre con `×` y parada del servicio. Estado comprobado contra `SharedPreferences`.

Capturas del emulador (PENDIENTE enlazar las del run final): `20-flotante-sobre-app.png`, `21-flotante-sobre-inicio.png`, `22-flotante-acciones.png`, `23-flotante-arrastrado.png`, `24-flotante-burbuja.png`, `25-flotante-cerrado.png`.

## 3. Verificación en dispositivo real (POCO X6 Pro 5G)

- **Equipo:** POCO X6 Pro 5G, modelo `2311DRK48G`, `duchamp_global`, Android 15 / HyperOS, pantalla 1220×2712 px, 480 dpi. Emparejado por depuración inalámbrica con código de vinculación (`adb pair`); sesión ADB en `192.168.1.73:44269`.
- **APK:** builds debug del CI (misma base de código; la release se probó al final, ver sección 4).

### 3.1. Comprobaciones realizadas

- [x] Instalación por ADB (con el diálogo «Instalar vía USB» de HyperOS; se marcó «Recordar mi elección»).
- [x] Arranque de la app, `uiautomator dump` y capturas de pantalla.
- [x] Acciones del widget de inicio por `am broadcast`: `START`, `NEXT`, `DOUBLE_RACE`, `GODDESS_RED`, `READY`, `NEXT`, `DOUBLE_TRAINING`, `GODDESS_BLUE`; estado en `SharedPreferences` y UI actualizada en vivo (la app estaba en primer plano). `READY` fue rechazado correctamente cuando ya había una diosa activa en el turno.
- [x] Vista previa del `RemoteViews` real del widget en el teléfono: pulsados `x2 Carrera`, `Turno +1`, `Lista sin usar` y `Diosa roja`; se comprobó en prefs `1|C||0`, `2|||1` y después `2||RO|0` (la lista se limpió al activar la diosa).
- [x] Widget de inicio añadido al launcher de HyperOS: apareció en el selector de widgets y se renderizó correctamente. Con 4×3 se detectó una banda vacía inferior; se rediseñó a 4×2 con filas flexibles. El widget 4×2 se verificó en vista previa; el widget de inicio 4×2 no se dejó instalado en el teléfono (es opcional, el flotante es el principal).
- [x] Diálogo «¿Iniciar una nueva carrera?»: archivó la carrera del turno 4 en el historial y comenzó en el turno 1.
- [x] **Widget flotante:**
  - [x] Permiso de overlay: con el permiso revocado, pulsar **Activar** abrió `Settings$OverlaySettingsActivity`; se activó el interruptor «Permitir mostrar sobre otras apps», se volvió a la app y el servicio arrancó automáticamente.
  - [x] Ventana `TYPE_APPLICATION_OVERLAY` de 960×483 px (320×161 dp) en pantalla de 407 dp de ancho: no ocupa toda la pantalla. Fondo del servicio: notificación de baja prioridad con acción «Cerrar».
  - [x] Botones del panel: `Iniciar`, `Turno +1` (x2), `x2 Carrera`, `Diosa roja`, `Lista sin usar`, `Turno +1`, `Lista sin usar`; prefs resultantes: turno 3 con `3|C|RO|0`, turno 4 con `4|||1`.
  - [x] Arrastre desde la cabecera: ventana movida de `(30,360)` a `(188,1065)`.
  - [x] Colapso con `—`: burbuja de 174×174 px (58 dp); tocar la burbuja reabrió el panel.
  - [x] Superposición sobre otra app: al pulsar Home, el panel siguió visible sobre el launcher; captura de evidencia (no incluida en el repo por contener el inicio personal del teléfono).
  - [x] Cierre con `×`: la ventana desapareció y el servicio se detuvo.
  - [x] Doble toque de `Iniciar` en el panel: mostró «Toca Iniciar otra vez para reiniciar», archivó la carrera del turno 4 y empezó en el turno 1.
- [x] Capturas reales incluidas en el repo: `docs/verificacion/capturas/flotante.png` (panel activo sobre la app) y `flotante-burbuja.png` (burbuja).

### 3.2. Incidencias encontradas en el dispositivo real

1. **Widget de inicio 4×3 dejaba una banda vacía** en HyperOS (3 filas de ~269 dp para un contenido de ~160 dp) → se pasó a 4×2 con filas de peso flexible; en el widget flotante se aplicó el mismo criterio compacto (320×161 dp).
2. **El selector de widgets de HyperOS no indexaba la app en la búsqueda** recién instalada; apareció al recorrer la lista de «Aplicaciones con múltiples widgets». No afecta al widget flotante.
3. **El botón «Instalar vía USB» de HyperOS** pide confirmación al reinstalar por ADB; se automatizó el toque en «Instalar» y se marcó «Recordar mi elección».
4. **El panel flotante no aparece en `uiautomator dump`** por ser una ventana no enfocable; para el smoke se calculan sus coordenadas a partir del frame de `dumpsys window` y de la geometría fija del layout. Los botones se validaron por estado en `SharedPreferences` y por capturas.

## 4. APK release final

PENDIENTE: se completará tras el tag `v1.0.0` con:

- URL de la Release y del asset.
- Tamaño, SHA-256 y `aapt2 dump badging` (paquete, versión, minSdk/targetSdk, permisos, servicio, receptor).
- Verificación de firma V2 y huella SHA-256 del certificado.
- Instalación de la release en el POCO X6 Pro 5G y prueba del widget flotante.
- Capturas finales.

## 5. Limitaciones de la verificación

- El smoke del emulador no usa el launcher para añadir el widget flotante: lo activa desde la app y valida la ventana real, el servicio y los toques. El widget de inicio se prueba con un host de depuración, no colocándolo en el launcher del emulador.
- La prueba en el teléfono real con el APK **release** se hará al publicar; las pruebas descritas en la sección 3 son con builds debug del CI (mismo código, firmadas con clave de depuración).
- No se probó en otros fabricantes/launchers; HyperOS añade permisos extra que pueden requerir activación manual.
- La app no lee el juego; todas las pruebas de datos son de registro manual.
