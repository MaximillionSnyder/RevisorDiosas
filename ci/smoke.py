#!/usr/bin/env python3
"""Smoke test de Revisora de Diosas en un emulador Android (se ejecuta en CI).

Verifica:
  - que la app arranca y se puede iniciar/avanzar una carrera desde la UI;
  - que el RemoteViews real del widget se infla, se ve y responde a los toques
    (mediante un host de depuración que solo existe en la build debug);
  - que las acciones del widget actualizan la carrera y persisten al matar la app;
  - que las reglas de rombos bloquean x2/diosas cuando no corresponde y cuentan la espera solas;
  - que un toque en Iniciar archiva la carrera y empieza otra (sin confirmación);
  - que marcar x2 o diosa avanza solo al siguiente turno (salvo el x2 que llena la sabiduría y espera diosa);
  - que el resumen, el mapa, el diálogo de turno, el historial y la guía se abren;
  - que el widget flotante aplica fondo translúcido y tamaños Pequeño/Mediano/Grande.

Las capturas quedan en docs/verificacion/smoke/ y se suben como artefacto del CI.
"""
from __future__ import annotations

import os
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / "docs" / "verificacion" / "smoke"
OUT.mkdir(parents=True, exist_ok=True)
PKG = "com.revisordiosas.app"
APK = ROOT / "dist" / "app-debug.apk"
BOUNDS = re.compile(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]")


class SmokeError(RuntimeError):
    pass


def log(message: str) -> None:
    print(f"[smoke] {message}", flush=True)


def run(cmd, *, check=True, timeout=120, binary=False):
    log("$ " + " ".join(cmd))
    if binary:
        proc = subprocess.run(cmd, timeout=timeout)
    else:
        proc = subprocess.run(cmd, timeout=timeout, capture_output=True, text=True)
    if check and proc.returncode != 0:
        raise SmokeError(
            f"falló {' '.join(cmd)} (exit {proc.returncode})\n"
            f"stdout: {(proc.stdout or '')[-1500:] if not binary else '<binario>'}\n"
            f"stderr: {(proc.stderr or '')[-1500:] if not binary else ''}"
        )
    return proc


def adb(*args, check=True, timeout=60) -> str:
    return run(["adb", *args], check=check, timeout=timeout).stdout


def screenshot(name: str) -> None:
    path = OUT / name
    with open(path, "wb") as fh:
        subprocess.run(["adb", "exec-out", "screencap", "-p"], stdout=fh, timeout=60, check=True)
    log(f"captura -> {path.relative_to(ROOT)}")


def anr_dismiss_center(root: ET.Element):
    """Si hay un diálogo «X isn't responding», devuelve dónde pulsar para cerrarlo.

    Para el launcher (ANR típico del arranque del emulador) se pulsa «Close app»
    para que no vuelva a saltar; para el resto, «Wait».
    """
    texts = [(node.get("text") or "") for node in root.iter("node")]
    joined = " ".join(texts).lower()
    if not any("isn't responding" in t or "no responde" in t.lower() or "no está respondiendo" in t.lower() for t in texts):
        return None
    is_launcher = "launcher" in joined
    labels = ("Close app", "Cerrar app") if is_launcher else ("Wait", "Esperar", "Esperar respuesta")
    for node in root.iter("node"):
        if (node.get("text") or "").strip() in labels:
            center = node_center(node)
            if center:
                return center
    return None


def dump_ui() -> ET.Element:
    last_error = ""
    for attempt in range(20):
        proc = run(["adb", "shell", "uiautomator", "dump", "/sdcard/ui.xml"], check=False, timeout=40)
        combined = (proc.stdout or "") + (proc.stderr or "")
        if "dumped" in combined.lower() or proc.returncode == 0:
            xml = adb("exec-out", "cat", "/sdcard/ui.xml", check=False, timeout=20)
            if xml.strip().startswith("<"):
                try:
                    root = ET.fromstring(xml)
                    wait_center = anr_dismiss_center(root)
                    if wait_center is not None:
                        # ANR transitorio del launcher del emulador (p. ej. tras
                        # el arranque en frío): cerrarlo y seguir.
                        log(f"ANR del sistema detectado; pulso en {wait_center}")
                        adb("shell", "input", "tap", str(wait_center[0]), str(wait_center[1]))
                        time.sleep(1.5)
                        continue
                    return root
                except ET.ParseError as exc:
                    last_error = f"XML inválido: {exc}"
            else:
                last_error = "ui.xml vacío"
        else:
            last_error = combined.strip()[-300:]
        time.sleep(0.8)
    raise SmokeError(f"uiautomator dump no devolvió un árbol UI válido: {last_error}")


def node_bounds(node: ET.Element):
    raw = node.get("bounds") or ""
    m = BOUNDS.match(raw)
    if not m:
        return None
    return tuple(int(v) for v in m.groups())


def node_center(node: ET.Element):
    b = node_bounds(node)
    if not b:
        return None
    l, t, r, btm = b
    return (l + r) // 2, (t + btm) // 2


def matching_nodes(text: str, *, contains: bool = False):
    root = dump_ui()
    found = []
    for node in root.iter("node"):
        values = [node.get("text") or "", node.get("content-desc") or ""]
        if contains:
            hit = any(text in value for value in values)
        else:
            hit = any(value == text for value in values)
        if hit and node_bounds(node):
            found.append(node)
    # Primero los clicables; luego los de área más pequeña (texto antes que contenedor).
    def sort_key(node):
        b = node_bounds(node)
        area = (b[2] - b[0]) * (b[3] - b[1]) if b else 10**9
        return (0 if node.get("clickable") == "true" else 1, area)

    found.sort(key=sort_key)
    return found


def find_node(text: str, *, contains: bool = False, timeout: int = 35) -> ET.Element:
    deadline = time.time() + timeout
    while time.time() < deadline:
        nodes = matching_nodes(text, contains=contains)
        if nodes:
            return nodes[0]
        time.sleep(0.6)
    raise SmokeError(f"no encontré en la UI: {text!r} (contains={contains})")


def tap_node(node: ET.Element) -> None:
    center = node_center(node)
    if not center:
        raise SmokeError("nodo sin bounds")
    log(f"tap en {center} sobre {node.get('text') or node.get('content-desc')!r}")
    adb("shell", "input", "tap", str(center[0]), str(center[1]))
    time.sleep(0.7)


def tap(text: str, *, contains: bool = False, timeout: int = 35) -> None:
    tap_node(find_node(text, contains=contains, timeout=timeout))


def wait_for(text: str, *, contains: bool = False, timeout: int = 40) -> None:
    find_node(text, contains=contains, timeout=timeout)
    log(f"OK texto: {text!r}")


def screen_size():
    out = adb("shell", "wm", "size")
    match = re.search(r"(\d+)x(\d+)", out)
    if not match:
        raise SmokeError(f"no pude leer el tamaño de pantalla: {out!r}")
    return int(match.group(1)), int(match.group(2))


def is_visible(node: ET.Element) -> bool:
    center = node_center(node)
    if not center:
        return False
    _, height = screen_size()
    return 80 <= center[1] <= height - 150


def swipe_content(up: bool = True) -> None:
    # Desplazamiento corto y lento (sin fling) para no saltarse tarjetas como
    # el resumen al buscar texto con wait_scrolling.
    width, height = screen_size()
    x = width // 2
    if up:
        start, end = int(height * 0.60), int(height * 0.43)
    else:
        start, end = int(height * 0.43), int(height * 0.60)
    adb("shell", "input", "swipe", str(x), str(start), str(x), str(end), "900")
    time.sleep(0.8)


def wait_scrolling(
    text: str,
    *,
    contains: bool = False,
    timeout: int = 40,
    direction: str = "down",
    max_swipes: int = 10,
) -> ET.Element:
    """Busca un texto visible; si está fuera de pantalla, hace scroll."""
    deadline = time.time() + timeout
    for attempt in range(max_swipes + 1):
        nodes = matching_nodes(text, contains=contains)
        visible = [node for node in nodes if is_visible(node)]
        if visible:
            log(f"visible tras {attempt} scroll(s): {text!r}")
            return visible[0]
        if time.time() >= deadline:
            break
        if attempt < max_swipes:
            swipe_content(up=(direction == "down"))
            time.sleep(0.4)
    raise SmokeError(f"no apareció visible tras hacer scroll: {text!r} (contains={contains})")


def tap_scrolling(text: str, *, contains: bool = False, timeout: int = 40, direction: str = "down") -> None:
    node = wait_scrolling(text, contains=contains, timeout=timeout, direction=direction)
    tap_node(node)


def read_prefs() -> dict:
    raw = adb("shell", "run-as", PKG, "cat", "shared_prefs/revisora_diosas.xml", check=False, timeout=20)
    if not raw.strip().startswith("<"):
        return {}
    root = ET.fromstring(raw)
    result = {}
    for item in root.findall("string"):
        result[item.get("name") or ""] = item.text or ""
    return result


def read_floating_prefs() -> dict:
    raw = adb("shell", "run-as", PKG, "cat", "shared_prefs/revisora_floating.xml", check=False, timeout=20)
    if not raw.strip().startswith("<"):
        return {}
    root = ET.fromstring(raw)
    result = {}
    for item in root:
        name = item.get("name") or ""
        result[name] = item.text if item.text is not None else (item.get("value") or "")
    return result


def parse_current(prefs: dict):
    raw = prefs.get("current_run", "")
    if not raw:
        return None
    lines = raw.strip().splitlines()
    parts = lines[0].split("|")
    if len(parts) != 4:
        return None
    return {
        "id": int(parts[1]),
        "startedAt": int(parts[2]),
        "turn": int(parts[3]),
        "marks": lines[1:],
        "raw": raw,
    }


def history_runs(prefs: dict):
    raw = prefs.get("history_runs", "")
    return [line for line in raw.splitlines() if line.startswith("#run|")]


def expect(condition: bool, message: str) -> None:
    if not condition:
        raise SmokeError(message)
    log(f"OK: {message}")


def check_turn(expected: int) -> None:
    prefs = read_prefs()
    current = parse_current(prefs)
    expect(current is not None and current["turn"] == expected,
           f"turno actual = {expected} (prefs: {current['turn'] if current else None})")


def widget_summary(rombos: int, x2: int, diosas: int, listas: int) -> str:
    return f"Rombos {rombos}/8 · x2 {x2} · Diosas {diosas} · Listas {listas}"


def screen_density() -> float:
    out = adb("shell", "wm", "density")
    match = re.search(r"(\d+)", out)
    if not match:
        raise SmokeError(f"no pude leer la densidad de pantalla: {out!r}")
    return int(match.group(1)) / 160.0


def overlay_frame():
    """Devuelve (x, y, ancho, alto) de la ventana TYPE_APPLICATION_OVERLAY, o None."""
    out = adb("shell", "dumpsys", "window", "windows")
    for block in re.split(r"\n  Window #", out):
        if PKG not in block or "ty=APPLICATION_OVERLAY" not in block:
            continue
        attrs = re.search(r"mAttrs=\{\((-?\d+),(-?\d+)\)\((\d+)x(wrap|\d+)\)", block)
        requested = re.search(r"Requested w=(\d+) h=(\d+)", block)
        if not attrs:
            continue
        x, y, width = int(attrs.group(1)), int(attrs.group(2)), int(attrs.group(3))
        if requested:
            height = int(requested.group(2))
        elif attrs.group(4) != "wrap":
            height = int(attrs.group(4))
        else:
            raise SmokeError("no pude leer la altura de la ventana flotante")
        return x, y, width, height
    return None


def dp(value: float, density: float) -> int:
    return int(round(value * density))


def floating_button_centers(frame, density: float):
    """Centros de los 8 cuadrados según la geometría fija de floating_panel.xml."""
    x, y, width, height = frame
    inner = width - 2 * dp(8, density)
    cell = inner / 4.0
    xs = [int(x + dp(8, density) + cell * (i + 0.5)) for i in range(4)]
    row1 = int(y + height - dp(80, density))
    row2 = int(y + height - dp(31, density))
    return xs, row1, row2


def floating_header_controls(frame, density: float, scale: float = 1.0):
    x, y, width, height = frame
    header_center = int(y + dp(7 * scale, density) + (height - dp(115 * scale, density)) / 2.0)
    collapse = (int(x + width - dp(57 * scale, density)), header_center)
    close = (int(x + width - dp(23 * scale, density)), header_center)
    return collapse, close


def main() -> int:
    try:
        if not APK.exists():
            raise SmokeError(f"no existe {APK}")
        adb("shell", "settings", "put", "global", "window_animation_scale", "0")
        adb("shell", "settings", "put", "global", "transition_animation_scale", "0")
        adb("shell", "settings", "put", "global", "animator_duration_scale", "0")
        # Evitar que un ANR del launcher (frecuente en el arranque en frío del
        # emulador) tape la app con diálogos del sistema.
        adb("shell", "settings", "put", "global", "hide_error_dialogs", "1")
        adb("shell", "settings", "put", "secure", "anr_show_background", "0", check=False)
        for _ in range(20):
            if adb("shell", "getprop", "sys.boot_completed", check=False).strip() == "1":
                break
            time.sleep(1)
        time.sleep(3)
        # Si el launcher quedó atascado en el arranque, se reinicia al pulsar Home.
        for launcher_pkg in ("com.google.android.apps.nexuslauncher", "com.android.launcher3"):
            adb("shell", "am", "force-stop", launcher_pkg, check=False)
        adb("install", "-r", str(APK))

        # 1. App vacía.
        adb("shell", "am", "start", "-W", "-n", f"{PKG}/.MainActivity")
        wait_for("Iniciar carrera", timeout=60)
        expect(parse_current(read_prefs()) is None, "sin carrera al abrir por primera vez")
        screenshot("01-inicio.png")

        # 2. Iniciar y avanzar con los botones de la app.
        tap_scrolling("Iniciar carrera")
        wait_for("TURNO ACTUAL", timeout=30)
        wait_scrolling("Marca lo que pasó en el turno 1")
        check_turn(1)
        screenshot("02-carrera-turno-1.png")

        for expected in (2, 3):
            tap_scrolling("+1 Turno")
            wait_scrolling(f"Marca lo que pasó en el turno {expected}")
            check_turn(expected)
        screenshot("03-carrera-turno-3.png")

        # 3. Widget real (RemoteViews) en host de depuración: rombos, x2, tope,
        #    activación y avance automático al marcar x2/diosa.
        adb("shell", "am", "start", "-W", "-n", f"{PKG}/.debug.WidgetPreviewActivity")
        wait_for("Turno 3 / 78", timeout=30)
        wait_for(widget_summary(1, 0, 0, 0))
        screenshot("04-widget-turno-3.png")

        # x2 en turno 3 (2 rombos): se aplica y avanza solo al turno 4.
        tap("x2 Carrera")
        wait_for("Turno 4 / 78")
        wait_for(widget_summary(3, 1, 0, 0))
        current = parse_current(read_prefs())
        expect(current["turn"] == 4 and "3|C||0" in current["marks"],
               "x2 Carrera marcado en turno 3 y avance automático al turno 4")
        screenshot("05-widget-x2-carrera.png")

        # x2 en turno 4: avanza solo al turno 5.
        tap("x2 Entreno")
        wait_for("Turno 5 / 78")
        wait_for(widget_summary(5, 2, 0, 0))
        current = parse_current(read_prefs())
        expect(current["turn"] == 5 and "4|E||0" in current["marks"],
               "x2 Entreno marcado en turno 4 y avance automático al turno 5")

        # x2 en turno 5: avanza solo al turno 6 (6 rombos al empezar).
        tap("x2 Entreno")
        wait_for("Turno 6 / 78")
        wait_for(widget_summary(7, 3, 0, 0))
        current = parse_current(read_prefs())
        expect(current["turn"] == 6 and "5|E||0" in current["marks"],
               "x2 Entreno marcado en turno 5 y avance automático al turno 6")

        # En turno 6 sin x2 la diosa está bloqueada (no hay 8 rombos ni se llenan).
        tap("Diosa roja")
        time.sleep(0.8)
        current = parse_current(read_prefs())
        expect(current["turn"] == 6 and not any(line.startswith("6|") for line in current["marks"]),
               "Diosa bloqueada mientras la sabiduría no está llena")
        wait_for(widget_summary(7, 3, 0, 0))
        screenshot("06-widget-diosa-bloqueada.png")

        # x2 con 6 rombos llena la sabiduría y se queda en el turno: la diosa es opcional.
        tap("x2 Carrera")
        time.sleep(0.9)
        current = parse_current(read_prefs())
        expect(current["turn"] == 6 and "6|C||0" in current["marks"],
               "x2 en turno 6 llena la sabiduría y espera la decisión de diosa")
        wait_for(widget_summary(8, 4, 0, 0))
        screenshot("07-widget-lleno.png")

        # Activar la diosa completa el combo y avanza solo al turno 7.
        tap("Diosa roja")
        wait_for("Turno 7 / 78")
        wait_for(widget_summary(1, 4, 1, 0))
        current = parse_current(read_prefs())
        expect(current["turn"] == 7 and "6|C|RO|0" in current["marks"],
               "Diosa roja activada en turno 6 y avance automático al turno 7")
        screenshot("08-widget-activacion.png")

        # Segunda sabiduría con x2 en 7, 8 y 9: cada toque avanza solo.
        tap("x2 Entreno")
        wait_for("Turno 8 / 78")
        wait_for(widget_summary(3, 5, 1, 0))
        expect("7|E||0" in parse_current(read_prefs())["marks"], "x2 Entreno marcado en turno 7")

        tap("x2 Entreno")
        wait_for("Turno 9 / 78")
        wait_for(widget_summary(5, 6, 1, 0))
        expect("8|E||0" in parse_current(read_prefs())["marks"], "x2 Entreno marcado en turno 8")

        tap("x2 Carrera")
        wait_for("Turno 10 / 78")
        wait_for(widget_summary(7, 7, 1, 0))
        expect("9|C||0" in parse_current(read_prefs())["marks"], "x2 Carrera marcado en turno 9")

        # x2 en turno 10 con 6 rombos llena la sabiduría: se queda esperando decisión.
        tap("x2 Carrera")
        time.sleep(0.9)
        current = parse_current(read_prefs())
        expect(current["turn"] == 10 and "10|C||0" in current["marks"],
               "x2 en turno 10 llena la sabiduría y espera la decisión de diosa")
        wait_for(widget_summary(8, 8, 1, 0))

        # No se activa: Turno +1 avanza al turno 11, que empieza lleno y cuenta espera.
        tap("Turno +1")
        wait_for("Turno 11 / 78")
        wait_for(widget_summary(8, 8, 1, 1))
        screenshot("09-widget-espera.png")

        # Con la sabiduría llena al empezar el turno no se puede marcar ningún x2.
        tap("x2 Entreno")
        time.sleep(0.8)
        marks = parse_current(read_prefs())["marks"]
        expect("11|E||0" not in marks and not any(line.startswith("11|") for line in marks),
               "x2 bloqueado con la sabiduría llena")
        wait_for(widget_summary(8, 8, 1, 1))

        # «Lista sin usar» es automático: tocarlo no debe escribir nada.
        before = read_prefs().get("current_run", "")
        tap("Lista sin usar")
        time.sleep(0.9)
        expect(read_prefs().get("current_run", "") == before, "Lista sin usar no se marca a mano")
        wait_for(widget_summary(8, 8, 1, 1))

        # Segundo turno de espera y activación: Diosa azul avanza sola al turno 13.
        tap("Turno +1")
        wait_for("Turno 12 / 78")
        wait_for(widget_summary(8, 8, 1, 2))
        tap("Diosa azul")
        wait_for("Turno 13 / 78")
        wait_for(widget_summary(1, 8, 2, 1))
        current = parse_current(read_prefs())
        expect(current["turn"] == 13 and "12||AZ|0" in current["marks"],
               "Diosa azul activada en turno 12 y avance automático al turno 13")
        screenshot("09b-widget-tras-diosa.png")
        check_turn(13)

        # 4. Persistencia: matar el proceso y reabrir la app.
        adb("shell", "am", "force-stop", PKG)
        adb("shell", "am", "start", "-W", "-n", f"{PKG}/.MainActivity")
        wait_for("TURNO ACTUAL", timeout=45)
        screenshot("10-carrera-turno-13.png")
        wait_scrolling("Marca lo que pasó en el turno 13")
        wait_scrolling("4 entreno · 4 carrera · 0 otro", contains=True)
        wait_scrolling("1 azul · 1 roja · 0 amarilla", contains=True)
        wait_scrolling("1 turno · racha actual 0", contains=True)
        screenshot("10b-resumen.png")

        # 5. Diálogo de edición de un turno lleno desde el mapa.
        tap_scrolling("Turno 6, doble x2 carrera", contains=True)
        wait_for("Guardar turno", timeout=25)
        wait_for("Turno 6")
        wait_for("Rombos: 6/8 → 0/8", contains=True)
        screenshot("11-dialogo-turno.png")
        tap("Cancelar")
        time.sleep(0.8)

        # 6. Historial vacío.
        tap("Historial")
        wait_for("Carreras guardadas", timeout=25)
        wait_for("SIN CARRERAS GUARDADAS")
        screenshot("12-historial-vacio.png")

        # 7. Reinicio desde la app: un solo toque archiva la carrera y empieza otra.
        tap("Carrera")
        wait_for("TURNO ACTUAL")
        tap_scrolling("Iniciar")
        wait_scrolling("Marca lo que pasó en el turno 1", timeout=25)
        check_turn(1)
        expect(len(history_runs(read_prefs())) == 1, "un toque en Iniciar archivó la carrera anterior")
        screenshot("14-nueva-carrera.png")

        # 8. Historial con una carrera y detalle expandido.
        tap("Historial")
        wait_for("Carreras guardadas", timeout=25)
        wait_scrolling("TURNO 13/78", timeout=25)
        screenshot("15-historial.png")
        tap("TURNO 13/78")
        wait_scrolling("MAPA DE LA CARRERA", timeout=25)
        wait_scrolling("Listas sin usar: 1 turno · racha actual 0", contains=True)
        screenshot("16-historial-detalle.png")

        # 9. Guía.
        tap("Guía")
        wait_for("Todo lo que necesitas saber", timeout=25)
        screenshot("17-guia.png")
        wait_scrolling("La app suma 1 rombo por turno", contains=True, timeout=45)
        screenshot("18-guia-fragmentos.png")
        wait_scrolling("No hay que marcar nada", contains=True, timeout=45)
        screenshot("19-guia-espera.png")

        # 10. Un toque en Iniciar desde el widget: archiva y empieza de nuevo.
        adb("shell", "am", "start", "-W", "-n", f"{PKG}/.debug.WidgetPreviewActivity")
        wait_for("Turno 1 / 78", timeout=25)
        wait_for(widget_summary(0, 0, 0, 0))
        tap("Turno +1")
        wait_for("Turno 2 / 78")
        wait_for(widget_summary(0, 0, 0, 0))
        expect(len(history_runs(read_prefs())) == 1, "historial con 1 carrera antes de reiniciar")
        tap("Iniciar")
        wait_for("Turno 1 / 78", timeout=20)
        wait_for(widget_summary(0, 0, 0, 0))
        prefs = read_prefs()
        expect(parse_current(prefs)["turn"] == 1, "un toque reinicia en turno 1")
        expect(len(history_runs(prefs)) == 2, "un toque en Iniciar archivó la carrera anterior")
        screenshot("20-widget-reinicio.png")

        # 11. Widget flotante real (overlay) sobre la app y sobre el inicio.
        adb("shell", "appops", "set", PKG, "SYSTEM_ALERT_WINDOW", "allow")
        adb("shell", "pm", "grant", PKG, "android.permission.POST_NOTIFICATIONS", check=False)
        density = screen_density()
        # CLEAR_TOP: la vista previa de depuración quedó encima de MainActivity.
        adb("shell", "am", "start", "-W", "-n", f"{PKG}/.MainActivity", "--activity-clear-top")
        wait_for("Guía", timeout=35)
        # Si la app volvió en Guía/Historial, Atrás regresa a Carrera (BackHandler).
        # No se toca el texto "Carrera" porque también es el botón x2 Carrera de
        # las acciones rápidas y marcaría un doble sin querer.
        if not matching_nodes("WIDGET FLOTANTE"):
            adb("shell", "input", "keyevent", "KEYCODE_BACK")
            time.sleep(0.8)
        wait_scrolling("WIDGET FLOTANTE", timeout=35)
        wait_scrolling("Translúcido", timeout=20)
        tap("Translúcido")
        time.sleep(0.5)
        expect(read_floating_prefs().get("ui_translucent") == "true",
               "opción Translúcido guardada en los ajustes del widget")
        screenshot("20b-ajustes-widget.png")
        wait_scrolling("Activar", timeout=20)
        tap("Activar")
        time.sleep(2.2)

        services = adb("shell", "dumpsys", "activity", "services", PKG)
        expect("FloatingWidgetService" in services and "isForeground=true" in services,
               "servicio del widget flotante en primer plano")
        frame = overlay_frame()
        expect(frame is not None, "ventana flotante creada")
        assert frame is not None
        expect(frame[2] <= int(340 * density), f"el panel flotante no ocupa toda la pantalla (ancho {frame[2]} px)")
        screenshot("21-flotante-sobre-app.png")

        # Debe seguir visible sobre otra app (el inicio).
        adb("shell", "input", "keyevent", "KEYCODE_HOME")
        time.sleep(1.6)
        frame = overlay_frame()
        expect(frame is not None, "la ventana flotante sigue visible sobre el inicio")
        assert frame is not None
        screenshot("22-flotante-sobre-inicio.png")

        xs, row1, row2 = floating_button_centers(frame, density)
        # Turno +1 x2 (turno 1 -> 3); x2 Carrera marca y avanza solo al turno 4;
        # Diosa roja queda bloqueada en el turno 4 (solo 2 rombos).
        adb("shell", "input", "tap", str(xs[1]), str(row1))
        time.sleep(0.7)
        adb("shell", "input", "tap", str(xs[1]), str(row1))
        time.sleep(0.7)
        adb("shell", "input", "tap", str(xs[3]), str(row1))
        time.sleep(0.7)
        adb("shell", "input", "tap", str(xs[1]), str(row2))
        time.sleep(3.0)
        current = parse_current(read_prefs())
        expect(current is not None and current["turn"] == 4,
               "x2 Carrera desde el widget flotante avanzó del turno 3 al 4")
        expect("3|C||0" in current["marks"], "x2 Carrera marcado en turno 3 desde el widget flotante")
        expect(not any(line.startswith("4|") for line in current["marks"]),
               "Diosa bloqueada sin 8 rombos en turno 4 desde el widget flotante")
        screenshot("23-flotante-acciones.png")

        # Arrastrar desde la cabecera.
        header_y = int(frame[1] + dp(7, density) + (frame[3] - dp(115, density)) / 2.0)
        drag_x = int(frame[0] + dp(100, density))
        adb("shell", "input", "swipe", str(drag_x), str(header_y),
            str(drag_x + dp(60, density)), str(header_y + dp(90, density)), "700")
        time.sleep(1.0)
        moved = overlay_frame()
        expect(moved is not None, "panel flotante tras arrastrar")
        assert moved is not None
        expect((moved[0], moved[1]) != (frame[0], frame[1]), "el panel flotante se movió al arrastrarlo")
        screenshot("24-flotante-arrastrado.png")

        # Colapsar en burbuja.
        collapse, close = floating_header_controls(moved, density)
        adb("shell", "input", "tap", str(collapse[0]), str(collapse[1]))
        time.sleep(1.1)
        bubble = overlay_frame()
        expect(bubble is not None, "burbuja flotante creada")
        assert bubble is not None
        expect(abs(bubble[2] - dp(58, density)) <= 4 and abs(bubble[3] - dp(58, density)) <= 4,
               f"burbuja de 58 dp ({bubble[2]}x{bubble[3]} px, densidad {density})")
        screenshot("25-flotante-burbuja.png")

        # Tocar la burbuja vuelve a abrir el panel.
        adb("shell", "input", "tap", str(bubble[0] + bubble[2] // 2), str(bubble[1] + bubble[3] // 2))
        time.sleep(1.1)
        reopened = overlay_frame()
        expect(reopened is not None and reopened[2] > bubble[2] + dp(100, density),
               "tocar la burbuja reabre el panel")
        assert reopened is not None

        # Cerrar desde × y comprobar que desaparece la ventana y el servicio.
        _, close = floating_header_controls(reopened, density)
        adb("shell", "input", "tap", str(close[0]), str(close[1]))
        time.sleep(1.4)
        expect(overlay_frame() is None, "el panel flotante se cierra con ×")
        services = adb("shell", "dumpsys", "activity", "services", PKG)
        expect("FloatingWidgetService" not in services or "isForeground=true" not in services,
               "el servicio flotante se detiene al cerrar")
        screenshot("26-flotante-cerrado.png")

        # 12. Tamaño del widget: Grande y Pequeño se aplican en vivo y se recuerdan.
        adb("shell", "am", "start", "-W", "-n", f"{PKG}/.MainActivity", "--activity-clear-top")
        wait_for("Guía", timeout=35)
        if not matching_nodes("WIDGET FLOTANTE"):
            adb("shell", "input", "keyevent", "KEYCODE_BACK")
            time.sleep(0.8)
        wait_scrolling("WIDGET FLOTANTE", timeout=35)
        wait_scrolling("Grande", timeout=20)
        tap("Grande")
        time.sleep(0.5)
        expect(read_floating_prefs().get("ui_size") == "L", "tamaño Grande guardado")
        tap("Activar")
        time.sleep(2.4)
        frame = overlay_frame()
        expect(frame is not None, "panel Grande creado")
        assert frame is not None
        screen_width, _ = screen_size()
        base_width = dp(320, density)
        available = screen_width - dp(24, density)
        large_scale = min(1.16, available / base_width)
        expected_large = int(round(base_width * large_scale))
        expect(abs(frame[2] - expected_large) <= 6 and frame[2] > base_width + dp(20, density),
               f"panel Grande de {frame[2]} px (esperado ~{expected_large} px)")
        screenshot("27-flotante-grande.png")
        large_controls = floating_header_controls(frame, density, scale=frame[2] / base_width)
        adb("shell", "input", "tap", str(large_controls[1][0]), str(large_controls[1][1]))
        time.sleep(1.4)
        expect(overlay_frame() is None, "panel Grande se cierra con ×")

        wait_scrolling("Pequeño", timeout=25)
        tap("Pequeño")
        time.sleep(0.5)
        expect(read_floating_prefs().get("ui_size") == "S", "tamaño Pequeño guardado")
        tap("Activar")
        time.sleep(2.4)
        frame = overlay_frame()
        expect(frame is not None, "panel Pequeño creado")
        assert frame is not None
        small_scale = min(0.86, available / base_width)
        expected_small = int(round(base_width * small_scale))
        expect(abs(frame[2] - expected_small) <= 6 and frame[2] < base_width - dp(20, density),
               f"panel Pequeño de {frame[2]} px (esperado ~{expected_small} px)")
        screenshot("28-flotante-pequeno.png")
        small_controls = floating_header_controls(frame, density, scale=frame[2] / base_width)
        adb("shell", "input", "tap", str(small_controls[1][0]), str(small_controls[1][1]))
        time.sleep(1.4)
        expect(overlay_frame() is None, "panel Pequeño se cierra con ×")

        log("SMOKE OK: app + widget + flotante + rombos + avance automático + espera + translúcido + tamaños + historial + guía")
        return 0
    except Exception as exc:  # noqa: BLE001
        log(f"FALLO: {exc}")
        try:
            screenshot("99-fallo.png")
            xml = adb("exec-out", "cat", "/sdcard/ui.xml", check=False)
            (OUT / "99-fallo.xml").write_text(xml, encoding="utf-8")
            prefs = read_prefs()
            (OUT / "99-prefs.txt").write_text(prefs.get("current_run", "") + "\n---\n" + prefs.get("history_runs", ""), encoding="utf-8")
            log("prefs actuales:\n" + prefs.get("current_run", "<sin current_run>"))
        except Exception as inner:  # noqa: BLE001
            log(f"no se pudieron guardar los diagnósticos: {inner}")
        return 1


if __name__ == "__main__":
    sys.exit(main())
