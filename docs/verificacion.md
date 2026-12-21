# Verificación

Registro de lo comprobado, con qué herramienta y con qué resultado. La verificación oficial es el **CI de GitHub Actions**; el dispositivo real se usó cuando estaba accesible por ADB inalámbrico.

## 1. Resumen (v1.1.0)

| Comprobación | Dónde | Resultado |
| --- | --- | --- |
| Tests unitarios (42) | GitHub Actions | ✅ |
| Lint bloqueante (`lintDebug`) | GitHub Actions | ✅ |
| Compilación debug + firma | GitHub Actions | ✅ |
| Smoke en emulador Android 14: app, widget de inicio, **reglas de rombos**, espera automática, widget flotante, persistencia, mapa, historial y guía | GitHub Actions | ✅ |
| Compilación release + firma persistente | GitHub Actions (tag `v1.1.0`) | PENDIENTE |
| Publicación de APK release en GitHub Releases | GitHub Actions + GitHub Releases | PENDIENTE |
| Instalación de la v1.1.0 en POCO X6 Pro 5G | ADB inalámbrico | ⚠️ No se pudo: el teléfono dejó de responder a ADB (`No route to host`) el 2026-12-21. La v1.0.0 sí se había instalado y probado antes. |

- **Run de `main` con las reglas de rombos:** [50821100855](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/50821100855) (commit `5fa28fa`) — 42 tests, lint, APK debug y smoke en verde.
- **Run del tag `v1.1.0`:** PENDIENTE.
- **Release anterior:** [v1.0.0](https://github.com/MaximillionSnyder/RevisorDiosas/releases/tag/v1.0.0), firmada con la misma clave persistente; sin las reglas de rombos.

## 2. Cambio de reglas verificado

La v1.1.0 implementa el pedido: «cuando después de 8 turnos […] ya tendrías todos los fragmentos llenos y no deberías poder anotar otra opción».

- **1 rombo por acción desde el turno 3**; los turnos 1 y 2 no dan rombos ni permiten x2/diosa.
- **x2 = 2 rombos** (1 base + 1 extra). Se permite marcar x2 desde el turno 3 y con **6 rombos o menos** al empezar el turno.
- Con **7 rombos** ya no salen dobles (el doble no se puede marcar; la acción suma 1) y con **8** no se gana ninguno. Con la sabiduría llena no se puede anotar ningún x2.
- **Diosa:** solo se puede marcar cuando la sabiduría está llena al empezar el turno o cuando la acción del turno la llena (7 rombos + 1, o 6 rombos + x2). La activación consume los 8 rombos y **el turno de activación no suma rombos**; el siguiente empieza de 0.
- **Lista sin usar:** automática. Cuenta como espera todo turno que empieza con la sabiduría llena y en el que no se activa una diosa. No se marca a mano; el cuadrado del widget solo se ilumina e informa.
- Los botones bloqueados se ven apagados y, al tocarlos, explican el motivo. Las ediciones del mapa rechazan marcas inválidas o cambios que invaliden turnos posteriores.
- Los datos de v1.0.0 se migran al cargar: se conservan los x2 y las activaciones válidas, se descartan las marcas manuales de «lista sin usar» y se recalculan las esperas.

Base de las reglas: Latinuma («desde el turno 3, cada acción da uno», «con 7 fragmentos ya no salen dobles y con 8 no sale ninguno») y GameTora («You cannot obtain any more fragments until the turn after you do so»). El detalle está en [investigacion-grandmasters.md](investigacion-grandmasters.md).

## 3. CI (GitHub Actions)

Workflow: [.github/workflows/android.yml](../.github/workflows/android.yml) — https://github.com/MaximillionSnyder/RevisorDiosas/actions/workflows/android.yml

### 3.1. Jobs

- **Tests, lint y APK debug:** JDK 17, SDK Android 37, build-tools 36/37, Gradle 9.5.0. Ejecuta `testDebugUnitTest`, `lintDebug`, `assembleDebug`, verifica la firma con `apksigner` y sube el APK debug.
- **Smoke en emulador:** emulador Android 14 (API 34, x86_64, perfil Pixel 6, `google_apis`, KVM). Instala el APK debug y ejecuta `ci/smoke.py`.
- **Firmar y publicar Release:** solo para tags `v*`; depende de `build` y `smoke`. Comprueba que el tag coincide con `versionName`, descifra el keystore, compila `assembleRelease`, verifica firma y metadatos, publica la Release y sube el APK.

### 3.2. Runs relevantes

| Run | Commit | Evento | Resultado | Nota |
| --- | --- | --- | --- | --- |
| [50678935063](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/50678935063) | `5545599` | tag v1.0.0 | ✅ | Release v1.0.0 (widget flotante), firmada con la clave persistente. |
| [50819776551](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/50819776551) | `a71fc52` | push main | ❌ | Build, lint y 42 tests ✅; smoke ❌ porque el test intentaba «bloquear» el cambio de origen de un x2 en el mismo turno en que ese x2 llenaba la barra. Cambiar el origen del x2 ya marcado es una edición válida (mismos 2 rombos); el bloqueo real se probó en el turno 11, que empieza lleno. Se corrigió el test en `5fa28fa`. |
| [50821100855](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/50821100855) | `5fa28fa` | push main | ✅ | **Run de `main` de la v1.1.0:** 42 tests, lint, APK debug y smoke completo con rombos, bloqueos, activación, espera automática y widget flotante. |
| PENDIENTE | PENDIENTE | push main (docs) | PENDIENTE | Run de documentación final. |
| PENDIENTE | PENDIENTE | tag v1.1.0 | PENDIENTE | Build + smoke + release firmada v1.1.0. |

Las incidencias de infraestructura y smoke de la v1.0.0 (setup-android, expectativas de conteo, recorte de subtítulos, `layoutInflater`, vista previa encima de MainActivity) quedaron documentadas en el historial de runs y corregidas; la v1.0.0 terminó con [50678806215](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/50678806215) y [50678935063](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/50678935063) en verde.

### 3.3. Pruebas unitarias (42)

- `GrandmastersTest` (4): duración de 78 turnos, calendario, hitos y carreras especiales.
- `FragmentRulesTest` (13): inicio en el turno 3, 1 rombo por turno, x2 = 2, llenado al final del turno 10, topes de 7/8, activación al llenar o con la barra llena, consumo y reinicio a 0, esperas automáticas, validación y migración de datos antiguos.
- `RunStateTest` (19): avance incremental, bloqueo de x2 antes del turno 3/7/8, bloqueo de diosa sin 8 rombos, activación con 6 + x2 y 7 + 1, activación en turno lleno sin x2, quitar x2 que llenaba la sabiduría, edición válida/inválida de turnos, rechazo de cambios que invalidan turnos posteriores, estadísticas y rachas automáticas.
- `RunCodecTest` (6): ida y vuelta, listas, datos corruptos, formato antiguo con cuarto campo de «lista sin usar» ignorado, normalización y descarte de turnos futuros.

### 3.4. Smoke test de emulador (run 50821100855)

Flujo de `ci/smoke.py`, todo en verde:

1. App vacía → Iniciar carrera → turnos 1, 2 y 3 con la app. En el turno 3 el medidor muestra `1 / 8` y los x2 están disponibles; las diosas están apagadas.
2. Widget de inicio (`RemoteViews` real en host de depuración):
   - turno 3: `Rombos 1/8 · x2 0 · Diosas 0 · Listas 0`; `x2 Carrera` → `Rombos 2/8 · x2 1`; `Diosa roja` **bloqueada** (no escribe nada).
   - turnos 4 y 5: `x2 Entreno` en cada uno → `Rombos 4/8` y `6/8`.
   - turno 6: `x2 Carrera` → `Rombos 8/8 · x2 4`; captura `07-widget-lleno.png`; `Diosa roja` activa en el mismo turno que llena → `Rombos 0/8 · Diosas 1`; captura `08-widget-activacion.png`.
   - turnos 7–10: cuatro x2 más → `Rombos 8/8 · x2 8 · Diosas 1`.
   - turno 11: empieza lleno → `Listas 1`; captura `09-widget-espera.png`; `x2 Entreno` **bloqueado** (no escribe nada); `Lista sin usar` **no modifica** el estado (es automático).
   - turno 12: `Listas 2`; `Diosa azul` activa con la barra llena → `Rombos 0/8 · Diosas 2 · Listas 1`; captura `09b-widget-activacion-llena.png`.
   - turno 13: `Rombos 1/8 · x2 8 · Diosas 2 · Listas 1`.
3. Persistencia: matar el proceso y reabrir la app; turno 13, medidor `1 / 8`; resumen con 8 dobles (4 entreno, 4 carrera, 0 otro, 62 %), 2 diosas (1 azul, 1 roja) y 1 turno de espera (racha 0, máx 1, 1 espera); capturas `10-carrera-turno-13.png` y `10b-resumen.png`.
4. Mapa y diálogo: turno 6 muestra «Rombos: 6/8 → 0/8. Activas la sabiduría…»; captura `11-dialogo-turno.png`; Cancelar.
5. Historial vacío → reinicio desde la app con confirmación → carrera archivada en el turno 13; historial con la carrera y detalle con el mapa; capturas `15-historial.png` y `16-historial-detalle.png`.
6. Guía: se comprueban visibles los textos nuevos «La app suma 1 rombo por turno» y «No hay que marcar nada»; capturas `17-guia.png`, `18-guia-fragmentos.png`, `19-guia-espera.png`.
7. Doble toque de `Iniciar` en el widget: archiva el turno 2 y empieza en el turno 1; historial con 2 carreras; captura `20-widget-reinicio.png`.
8. Widget flotante real: activación desde la tarjeta, servicio en primer plano, ventana de 320 dp; sobre el inicio; `Turno +1` ×2 → turno 3; `x2 Carrera` → `3|C||0`; `Diosa roja` bloqueada; arrastre, colapso a burbuja de 58 dp, reapertura, cierre con `×` y parada del servicio; capturas `21`–`26`.
9. Capturas en el artefacto `revisora-de-diosas-smoke`.

## 4. Dispositivo real (POCO X6 Pro 5G)

- **Equipo:** POCO X6 Pro 5G, modelo `2311DRK48G`, Android 15 / HyperOS, 1220×2712 px, 480 dpi. Sesión ADB inalámbrica en `192.168.1.73:44269` durante la v1.0.0.

### 4.1. v1.0.0 (base del widget flotante y permisos)

Se instaló la release v1.0.0 y se probó: permiso de overlay pasando por Ajustes, activación, botones x2/diosa, doble toque de Iniciar, arrastre del panel, colapso a burbuja, superposición sobre el inicio y cierre; se verificaron las prefs con la build debug. Capturas de esa etapa: `flotante.png` y `flotante-burbuja.png` fueron tomadas en el teléfono real (luego quedaron reemplazadas en la galería por capturas del emulador con las reglas nuevas). Detalle en el historial de este documento; la release v1.0.0 sigue disponible en GitHub.

### 4.2. v1.1.0 (reglas de rombos)

- El APK se compiló y firmó en CI (PENDIENTE run) y se descargó/verificó localmente.
- **No se pudo instalar en el teléfono**: el 2026-12-21 la sesión ADB inalámbrica dejó de responder (`No route to host`) y el equipo no volvió a aparecer. Las pruebas de reglas de rombos, widget flotante y esperas automáticas son las del emulador del CI (sección 3.4).
- Al actualizar desde la v1.0.0, la app conserva los datos y los migra a las reglas de rombos; no hace falta desinstalar.

## 5. APK release v1.1.0

PENDIENTE de completar tras el tag `v1.1.0`:

- URL de la Release y del asset.
- Tamaño, SHA-256 y `aapt2 dump badging`.
- Firma V2/V3 y huella SHA-256 del certificado.
- Run del tag y del job de release.

## 6. Limitaciones de la verificación

- El smoke del emulador usa un host de depuración para el widget de inicio y el overlay real para el flotante; no añade el widget de inicio al launcher del emulador.
- La v1.1.0 no se pudo probar en el POCO X6 Pro 5G por pérdida de la conexión ADB; la lógica de rombos se validó con 42 tests unitarios, el smoke del emulador y revisión visual de capturas.
- La app no registra el color de cada fragmento (solo el color de la diosa activada) ni el fragmento extra ocasional de «Progenitors and Guides»; el contador de 8 rombos es global.
- La base de «1 rombo por acción desde el turno 3» y «sin rombos en el turno de activación» sigue a Latinuma y GameTora; si Global cambia esas reglas, se ajusta en `FragmentRules.kt`.
