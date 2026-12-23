# Firma y publicación de releases

La APK que se descarga desde **Releases** es una build `release` firmada con una clave propia del proyecto. El CI usa GitHub Secrets; el keystore no está en el repositorio.

## Secretos del repositorio

Configurados en `Settings → Secrets and variables → Actions` de `MaximillionSnyder/RevisorDiosas`:

| Secreto | Contenido |
| --- | --- |
| `REVISORA_KEYSTORE_BASE64` | Keystore PKCS12 codificado en base64 |
| `REVISORA_KEYSTORE_PASSWORD` | Contraseña del keystore |
| `REVISORA_KEY_ALIAS` | Alias de la clave (`revisora`) |
| `REVISORA_KEY_PASSWORD` | Contraseña de la clave (misma que el keystore en PKCS12) |

## Respaldo local

Fuera del repositorio, en el teléfono/equipo de mantenimiento:

- `~/.revisora/revisora-release.jks` — keystore RSA 2048, alias `revisora`, validez hasta 2054.
- `~/.revisora/keystore.env` — las cuatro variables anteriores (permisos 600). **No compartir ni subir al repositorio.**
- Huella SHA-256 del certificado: `94:E9:F6:4B:86:60:48:28:29:52:FF:DE:2D:A7:13:27:85:08:78:95:83:28:98:BD:A9:71:A1:7E:9C:2A:7A:DD`.

Si se pierde esta clave, las actualizaciones futuras no podrán instalarse encima de la app existente: habría que desinstalar y se perderían los datos locales. Por eso conviene guardar una copia del keystore y de las contraseñas en un lugar seguro.

## Releases publicadas

| Versión | Tag | Commit | Run de CI | APK | SHA-256 |
| --- | --- | --- | --- | --- | --- |
| 1.0.0 | `v1.0.0` | `5545599` | [50678935063](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/50678935063) | `RevisoraDeDiosas-v1.0.0.apk` (8,411,949 bytes) | `0cf1c5298123b4b2cb031e0af89695afc0d6811a8e7d794f5c19ef59e3fb7a1b` |
| 1.1.0 | `v1.1.0` | `9305498` | [50823978999](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/50823978999) | `RevisoraDeDiosas-v1.1.0.apk` (8,428,333 bytes) | `9e31c2a9ccf92c0807b120759ff5692cfb03620f4acf831693be56db65d5e8a3` |
| 1.2.0 | `v1.2.0` | `64d6243` | [51105257163](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/51105257163) | `RevisoraDeDiosas-v1.2.0.apk` (8,428,333 bytes) | `533609a2b82249d19a0699c00e22deed5c5105c1d0e0c9d1fb5560dffb5bc7a1` |
| 1.3.0 | `v1.3.0` | `5eb60e8` | [51427870738](https://github.com/MaximillionSnyder/RevisorDiosas/actions/runs/51427870738) | `RevisoraDeDiosas-v1.3.0.apk` (8,428,337 bytes) | `e7b543b91d624ae2b70ce9fa704af0163c06ac3039a68bf7063f65b3ca69547c` |

- **v1.0.0** (2026-12-20): APK Signature Scheme v2 y v3 correctos con la huella de arriba, permisos esperados y sin `INTERNET`; instalada y probada en un POCO X6 Pro 5G (Android 15).
- **v1.1.0** (2026-12-21): v2 y v3 correctos con la misma huella, permisos esperados y sin `INTERNET`; build + 42 tests + lint + smoke de las reglas de rombos en CI. El APK se descargó y verificó; **no se pudo instalar en el teléfono** porque la conexión ADB inalámbrica se perdió (`No route to host`).
- **v1.2.0** (2026-12-22): v2 y v3 correctos con la misma huella; build + 42 tests + lint + smoke (Iniciar de un toque, translúcido y tamaños) + release. Se descargó, verificó y copió en `/sdcard/Download/RevisoraDeDiosas-v1.2.0.apk` para instalación manual; el puerto ADB `44269` seguía rechazando conexión.
- **v1.3.0** (2026-12-23): v2 y v3 correctos con la misma huella; build + 46 tests + lint + smoke (avance automático al marcar x2/diosa, pausa 6 + x2, apariencia, tamaños) + release. Se descargó, verificó y copió en `/sdcard/Download/RevisoraDeDiosas-v1.3.0.apk` para instalación manual.

Detalle en [verificacion.md](verificacion.md).

## Cómo se publica una versión

1. Actualizar `versionCode` y `versionName` en `app/build.gradle.kts`.
2. Hacer push a `main` y esperar a que pasen los jobs `Tests, lint y APK debug` y `Smoke en emulador` en GitHub Actions.
3. Crear y empujar el tag:
   ```bash
   git tag v1.3.0
   git push origin v1.3.0
   ```
4. El job `Firmar y publicar Release` (que depende de `build` y `smoke`) comprueba que el tag coincide con `versionName`, descifra el keystore, ejecuta `gradle :app:assembleRelease`, verifica la firma con `apksigner`, sube el artefacto y publica la Release con el archivo `RevisoraDeDiosas-vX.Y.Z.apk`.
5. Descargar el APK de la Release y comprobar la firma si se quiere:
   ```bash
   apksigner verify --verbose --print-certs RevisoraDeDiosas-v1.3.0.apk
   ```

## Compilación local de release (opcional)

Sin las variables de entorno, el release se genera sin firmar. Con el keystore local:

```bash
set -a; . ~/.revisora/keystore.env; set +a
./gradlew :app:assembleRelease --console=plain
```

El APK queda en `app/build/outputs/apk/release/app-release.apk`. La verificación oficial, de todos modos, es el CI.
