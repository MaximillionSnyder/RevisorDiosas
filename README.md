# Revisora de Diosas

App Android personal para registrar cómo juegas el escenario **Grandmasters** de Umamusume: Pretty Derby.

Incluye un widget de inicio con cuadrados para marcar, sin salir del juego:

- **Iniciar** una carrera (turno 1 de 78).
- **Turno +1** para avanzar de uno en uno (los turnos son incrementales).
- **x2 Entreno** y **x2 Carrera** para los turnos con doble fragmento (rombo).
- **Diosa azul / roja / amarilla** para la activación de sabiduría.
- **Lista sin usar** para contar los turnos en que la activación estaba lista y no se ejecutó.

La app muestra el turno actual, el calendario de los 78 turnos, estadísticas, un mapa editable de la carrera, historial de carreras guardadas y una guía con las reglas investigadas.

**CI oficial:** GitHub Actions (`.github/workflows/android.yml`). Cada push ejecuta tests unitarios, lint, compila el APK debug y lo sube como artefacto. Un tag `v*` publica además una Release con el APK.

> App personal no oficial, sin afiliación con Cygames. Sin conexión, sin permisos y sin anuncios.
