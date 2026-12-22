# Verificación

Registro de lo comprobado, con qué herramienta y con qué resultado. La verificación oficial es el **CI de GitHub Actions**. El teléfono real se usó cuando estaba accesible por ADB inalámbrico; en las últimas versiones no lo estuvo y el usuario instala el APK desde Descargas.

## 1. Resumen (v1.2.0)

| Comprobación | Dónde | Resultado |
| --- | --- | --- |
| Tests unitarios (42) | GitHub Actions | ✅ |
| Lint bloqueante (`lintDebug`) | GitHub Actions | ✅ |
| Compilación debug + firma | GitHub Actions | ✅ |
| Smoke en emulador Android 14: app, widget de inicio, reglas de rombos, esperas automáticas, Iniciar de un toque, fondo translúcido, tamaños Grande/Pequeño y widget flotante | GitHub Actions | ✅ |
| Compilación release + firma persistente | GitHub Actions (tag `v1.2.0`) | ✅ |
| Publicación de APK release en GitHub Releases | GitHub Actions + GitHub Releases | ✅ [v1.2.0](https://github.com/MaximillionSnyder/RevisorDiosas/releases/tag/v1.2.0) |
| Instalación en POCO X6 Pro 5G | ADB inalámbrico / manual | ⚠️ v1.0.0 se instaló y probó; v1.1.0 y v1.2.0 no se instalaron por ADB: el puerto `44269` da «Connection refused». La v1.2.0 quedó copiada en Descargas del teléfono para que el usuario la instale. |

- **Run de `main` con v1.2.0:** [51102202060](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/51102202060) (commit `5e01692`) — build, 42 tests, lint y smoke en verde.
- **Runs previos de la misma versión:** [51099133240](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/51099133240) y [51100698552](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/51100698552) fallaron en el smoke por un **ANR de Pixel Launcher** del emulador (no de la app): el diálogo del sistema tapaba la UI. Se corrigió la robustez del smoke en `2d70394` y `5e01692` (suprimir diálogos de error, esperar el arranque, reiniciar el launcher y cerrar ANRs del launcher).
- **Run del tag `v1.2.0`:** [51105257163](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/51105257163) (commit `64d6243`) — build, 42 tests, lint, smoke y release firmada en verde; publicada el 2026-12-22 16:22:34 UTC.
- **Run de `main` con la documentación final:** [51105250815](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/51105250815) (commit `64d6243`) — build + smoke en verde.
- **Releases anteriores:** [v1.1.0](https://github.com/MaximillionSnyder/RevisorDiosas/releases/tag/v1.1.0) (reglas de rombos) y [v1.0.0](https://github.com/MaximillionSnyder/RevisorDiosas/releases/tag/v1.0.0), firmadas con la misma clave.

## 2. Cambios verificados en v1.2.0

### 2.1. Todo se aplica al primer toque

- Se revisó el flujo completo: **x2, diosas y Lista sin usar ya se aplicaban al instante** en app, widget de inicio y widget flotante. El único que esperaba otro toque era **Iniciar**:
  - en el widget flotante y el de inicio pedía un segundo toque en menos de 5 s;
  - en la app abría un diálogo de confirmación con «Iniciar nueva».
- Se eliminó `StartConfirmation` y el diálogo. Ahora un toque en **Iniciar** (app, widget de inicio o flotante) archiva la carrera actual en el historial si tiene progreso y empieza la nueva en el turno 1. No se pierden datos: la anterior queda en el historial.
- El smoke lo comprueba: reinicio desde la app (sección 7, historial con 1 carrera y turno 1), un toque en Iniciar del widget (sección 10, historial pasa de 1 a 2 carreras) y el botón del widget flotante llama a la misma acción.

### 2.2. Fondo translúcido y tamaño del widget flotante

- Nuevo `FloatingSettings` (`revisora_floating` SharedPreferences): `translucent` (Sólido/Translúcido) y `size` (`FloatingSize`: Pequeño 0.86×, Mediano 1.0×, Grande 1.16×).
- Controles en la tarjeta **Widget flotante** de la app: `FONDO: Sólido | Translúcido` y `TAMAÑO: Pequeño | Mediano | Grande`, con `ChoiceChip`. Se guardan con `commit` y se aplican en vivo al servicio mediante un `StateFlow`.
- **Translúcido:** se baja la opacidad del fondo del panel (~59 %), de los fondos de los botones (~80 %) y de la burbuja (~84 %), manteniendo el texto nítido. El juego se ve detrás del panel.
- **Tamaño:** el panel se infla con una densidad multiplicada por la escala; se escalan ancho, alto, filas, botones y texto a la vez. La ventana usa el ancho escalado (722 px Pequeño, 840 px Mediano, 974 px Grande en el emulador de 1080 px y densidad 2.625). En pantallas estrechas Grande se limita al ancho disponible; la burbuja colapsada sigue fija en 58 dp y no cambia con el tamaño.
- Verificado en el smoke:
  - tras pulsar **Translúcido**, `ui_translucent=true` en `revisora_floating.xml`; las capturas `21`–`26` muestran el panel translúcido sobre la app/inicio.
  - con **Grande**: `ui_size=L`, ancho de ventana 974 px (±6), captura `27-flotante-grande.png`; se cierra con ×.
  - con **Pequeño**: `ui_size=S`, ancho 722 px (±6), captura `28-flotante-pequeno.png`; se cierra con ×.
  - Mediano (840 px) es el usado en el resto de la prueba del overlay (sección 3.5).

## 3. CI (GitHub Actions)

Workflow: [.github/workflows/android.yml](../.github/workflows/android.yml) — https://github.com/MaximillionSnyder/RevisorDiosas/actions/workflows/android.yml

### 3.1. Jobs

- **Tests, lint y APK debug:** JDK 17, SDK Android 37, build-tools 36/37, Gradle 9.5.0. `testDebugUnitTest`, `lintDebug`, `assembleDebug`, firma con `apksigner` y subida del APK debug.
- **Smoke en emulador:** Android 14 (API 34, x86_64, perfil Pixel 6, `google_apis`, KVM); instala el APK debug y ejecuta `ci/smoke.py`.
- **Firmar y publicar Release:** solo tags `v*`; depende de `build` y `smoke`; comprueba tag contra `versionName`, descifra el keystore, ejecuta `assembleRelease`, verifica firma/metadatos y publica la Release con el APK.

### 3.2. Runs de esta versión

| Run | Commit | Evento | Resultado | Nota |
| --- | --- | --- | --- | --- |
| [51099133240](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/51099133240) | `6673a6d` | push main | ❌ | Build, 42 tests y lint ✅. Smoke ❌: un diálogo «Pixel Launcher isn't responding» (ANR del launcher del emulador tras el arranque) tapaba la app. No era fallo de la app: la UI se veía correcta detrás. |
| [51100698552](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/51100698552) | `2d70394` | push main | ❌ | Se añadió cierre del diálogo ANR («Wait»), pero el launcher seguía sin responder y el diálogo reaparecía; el segundo +1 Turno no llegó a aplicarse. |
| [51102202060](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/51102202060) | `5e01692` | push main | ✅ | **Run de `main` de la v1.2.0:** build, 42 tests, lint y smoke completo en verde. Se suprimieron diálogos de error, se esperó el arranque, se reinició el launcher y se cerró el ANR del launcher si aparecía. |
| [51105250815](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/51105250815) | `64d6243` | push main | ✅ | Documentación v1.2.0: build + smoke en verde. |
| [51105257163](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/51105257163) | `64d6243` | tag v1.2.0 | ✅ | Build + 42 tests + lint + smoke + **release v1.2.0** firmada y publicada. |

Runs anteriores relevantes: [50823978999](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/50823978999) (tag v1.1.0 ✅), [50821100855](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/50821100855) (main v1.1.0 ✅), [50823973243](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/50823973243) (main docs v1.1.0 ✅). El historial completo de la v1.0.0 está en las notas de sus runs.

### 3.3. Pruebas unitarias (42)

- `GrandmastersTest` (4): duración de 78 turnos, calendario, hitos y carreras especiales.
- `FragmentRulesTest` (13): turnos 1–2 sin rombos; 1 rombo/acción desde el 3; x2 = 2; llenado al final del turno 10; topes de 7/8; activación al llenar o con barra llena; consumo y reinicio a 0; esperas automáticas; validación y migración.
- `RunStateTest` (19): acciones, bloqueos, activaciones, edición válida/inválida, estadísticas y rachas.
- `RunCodecTest` (6): ida y vuelta, listas, corrupción, formato antiguo y normalización.

Sin cambios en el modelo de datos para v1.2.0; la lógica nueva de apariencia y el Iniciar inmediato se verifican en el smoke (el servicio de overlay y SharedPreferences no son unit-testables sin Robolectric).

### 3.4. Smoke test de emulador (run 51102202060)

Flujo de `ci/smoke.py` (todo en verde; capturas en el artefacto `revisora-de-diosas-smoke`):

1. App vacía → captura `01-inicio.png` (tarjeta con Fondo y Tamaño); Iniciar carrera → turnos 1–3 con la app; medidor `1 / 8`.
2. Widget de inicio (`RemoteViews` real): diosa bloqueada sin rombos, `x2` ×4 hasta llenar (8/8), x2 bloqueado en turno de espera, activación, espera automática (`Listas`), `Lista sin usar` no escribe nada, activación con la sabiduría llena; capturas `04`–`09b`.
3. Persistencia: forzar parada y reabrir; turno 13, resumen con 8 x2, 2 diosas y 1 turno de espera; capturas `10-carrera-turno-13.png` y `10b-resumen.png`.
4. Diálogo del mapa en turno 6: «Rombos: 6/8 → 0/8…»; `11-dialogo-turno.png`; Cancelar.
5. Historial vacío; **un toque en Iniciar** desde la app archiva el turno 13 y empieza en el turno 1 (sin diálogo); historial con una carrera; detalle con mapa; `12`, `14`, `15`, `16`.
6. Guía: textos nuevos de reglas, apariencia y espera; `17`–`19`.
7. **Un toque en Iniciar** en el widget: archiva el turno 2 y empieza en el turno 1; historial pasa a 2 carreras; `20-widget-reinicio.png`.
8. Widget flotante: Translúcido seleccionado (prefs `ui_translucent=true`, captura `20b-ajustes-widget.png`); Activar; servicio en primer plano; overlay; Home; `Turno +1` ×2, `x2 Carrera` (2 rombos), `Diosa roja` bloqueada; prefs `3|C||0`; captura `23-flotante-acciones.png`; arrastre, burbuja de 58 dp, reapertura, cierre; `21`, `22`, `24`–`26`.
9. Tamaños: en la app Grande (`ui_size=L`) → panel de 974 px, captura `27-flotante-grande.png`, cierre; Pequeño (`ui_size=S`) → 722 px, captura `28-flotante-pequeno.png`, cierre.
10. Robustez del emulador: `hide_error_dialogs=1`, espera de `sys.boot_completed`, force-stop del launcher y cierre automático de ANR del launcher.

Capturas de referencia para la v1.2.0 en `docs/verificacion/capturas/`:
- `flotante.png` = `23-flotante-acciones.png` (panel translúcido en acción, Rombos 2/8 y x2).
- `ajustes.png` = `20b-ajustes-widget.png` (Fondo y Tamaño en la tarjeta).
- `flotante-burbuja.png` = `25-flotante-burbuja.png`.
- `flotante-inicio.png` = `22-flotante-sobre-inicio.png`.
- `carrera.png`, `resumen.png`, `guia.png`, `historial.png` de este run.

## 4. Dispositivo real (POCO X6 Pro 5G)

- Modelo `2311DRK48G` (POCO X6 Pro 5G), Android 15 / HyperOS, 1220×2712 px, 480 dpi. Sesión ADB inalámbrica en `192.168.1.73:44269` durante la v1.0.0.
- **v1.0.0:** instalada y probada en el teléfono (permiso de overlay vía Ajustes, activación, botones, arrastre, burbuja, cierre, reinicio). Es la última versión que se llegó a instalar allí.
- **v1.1.0 y v1.2.0:** el teléfono no se pudo actualizar por ADB. En la v1.1.0 dejó de responder (`No route to host`); después volvió a responder a ping pero el puerto `44269` da **«Connection refused»**: la depuración inalámbrica se reinició o cambió de puerto. El usuario indicó que instalará él mismo el APK desde Descargas.
- Los datos de la v1.0.0 se migran solos a las reglas de rombos; la v1.2.0 conserva la misma firma y datos.

## 5. APK release v1.2.0

| Dato | Valor |
| --- | --- |
| Release | [v1.2.0](https://github.com/MaximillionSnyder/RevisorDiosas/releases/tag/v1.2.0) |
| Asset | [RevisoraDeDiosas-v1.2.0.apk](https://github.com/MaximillionSnyder/RevisorDiosas/releases/download/v1.2.0/RevisoraDeDiosas-v1.2.0.apk) |
| Tamaño | 8,428,333 bytes (~8.0 MiB) |
| SHA-256 | `533609a2b82249d19a0699c00e22deed5c5105c1d0e0c9d1fb5560dffb5bc7a1` |
| Paquete / versión | `com.revisordiosas.app` · `versionName 1.2.0` · `versionCode 3` |
| SDK | `minSdk 26` · `targetSdk 37` · `compileSdk 37` |
| ABIs | `arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64` |
| Firma | APK Signature Scheme v2 ✅ y v3 ✅ (v1 desactivado). RSA 2048. |
| Certificado | `CN=RevisoraDeDiosas, OU=Personal, O=MaximillionSnyder, L=Lima, ST=Lima, C=PE` |
| SHA-256 del certificado | `94:E9:F6:4B:86:60:48:28:29:52:FF:DE:2D:A7:13:27:85:08:78:95:83:28:98:BD:A9:71:A1:7E:9C:2A:7A:DD` |
| Permisos | `SYSTEM_ALERT_WINDOW`, `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_SPECIAL_USE`, `POST_NOTIFICATIONS` + permiso interno de receivers. **Sin `INTERNET`**, sin accesibilidad ni captura de pantalla. |
| Componentes | `MainActivity`; `FloatingWidgetService` (`foregroundServiceType="specialUse"`); `TrackerWidgetProvider`; `provides-component: app-widget` |
| Job de publicación | [run 51105257163](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/51105257163), job «Firmar y publicar Release» ✅ |
| Publicada | 2026-12-22 16:22:34 UTC |
| Copia local | `entrega/RevisoraDeDiosas-v1.2.0.apk` (ignorada por git) |
| Copia en el teléfono | `/sdcard/Download/RevisoraDeDiosas-v1.2.0.apk` (Descargas), mismo SHA-256; para instalación manual del usuario |

Verificaciones sobre el archivo descargado:

- `sha256sum` coincide con el digest del asset en GitHub (`533609a2…bc7a1`) tanto en la copia local como en `/sdcard/Download`.
- `apksigner verify --verbose --print-certs` → «Verifies», v2 y v3; huella del certificado igual a la clave persistente y a las releases anteriores.
- `aapt2 dump badging` / `dump permissions` → paquete, versión 1.2.0 (versionCode 3), SDK, ABIs, permisos y componente de widget esperados.
- Notas de la Release actualizadas a mano con las novedades, hashes y runs; el workflow queda actualizado para futuros tags.
- **No instalada por ADB** (puerto rechazado); el APK está en Descargas para que el usuario lo instale sobre la v1.0.0/v1.1.0 sin perder datos.

## 6. Limitaciones de la verificación

- La v1.2.0 se verificó en el emulador del CI y en las 42 pruebas unitarias, no en el POCO real (ADB no disponible). El APK release queda publicado, verificado en firma/metadatos y copiado en Descargas del teléfono para instalación manual.
- El fondo translúcido y los tamaños se aplican solo al widget flotante; el widget de inicio opcional mantiene su fondo y el tamaño que le asigna el launcher.
- El modo translúcido usa fondo del panel al ~59 %; sobre fondos muy claros del juego el contraste del texto del panel puede bajar. El modo Sólido está a un toque.
- En pantallas estrechas, Grande se limita al ancho disponible; la burbuja colapsada mide siempre 58 dp.
- Iniciar es inmediato: archiva la carrera anterior en el historial. Un toque accidental no borra datos; se recupera en Historial.
- La app no registra el color de cada fragmento ni el extra de «Progenitors and Guides».
- El smoke del emulador sufrió ANRs del Pixel Launcher ajenos a la app; se añadieron supresión de diálogos y reinicio del launcher. Si el emulador va muy lento, un ANR del launcher podría seguir interfiriendo.
