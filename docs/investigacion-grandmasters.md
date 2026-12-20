# Investigación: Grandmasters de Umamusume

**Fecha:** 20 de diciembre de 2026  
**Objetivo:** convertir las mecánicas de Grandmasters en reglas concretas para la app: turnos, fragmentos (los «rombos»), dobles x2, activación de diosas y turnos con la activación lista sin ejecutar.

> Toda la información sale de fuentes públicas de la comunidad y de la web oficial. La app no lee datos del juego ni se conecta a internet.

## Resumen ejecutivo

| Dato | Resultado | Fuente principal |
| --- | --- | --- |
| Duración total | **78 turnos** | Nota de análisis (78 turnos), GameTora, web oficial |
| Estructura | 24 Junior + 24 Clásico + 24 Senior + 5 extra + final | Nota de análisis, GameTora, web oficial |
| Inicio de fragmentos | **Turno 3** | GameTora, Latinuma |
| Make Debut | **Turno 12** (junio, 2.ª mitad) | Magire Colabo, nota de análisis |
| GUR / WBC / SWBC | **Turnos 24 / 48 / 72**, después de la acción del turno | Web oficial, Game8, GameTora |
| Turnos extra | **73–77** (5 turnos de entrenamiento) | GameTora, nota de análisis |
| Final de Grandmasters | **Turno 78** | Nota de análisis, GameTora |
| Campamentos | **37–40** y **61–64** (4 turnos cada uno) | GameWith, nota de análisis |
| Sabiduría | **8 fragmentos**, se activa manualmente | GameTora, Kamigame, Game8, Latinuma |
| Tope de fragmentos | Con 7 ya no salen dobles; con 8 no sale ninguno | GameTora, Latinuma, Game8 |

## 1. Duración y calendario de los 78 turnos

### 1.1. Cómo se llega a 78

La nota de análisis de Grandmasters «続・やる気下げイベントを検証した結果（グランドマスターズ編）» trabaja explícitamente con **全78ターン** (78 turnos en total) y excluye:

- los **12 turnos anteriores a Make Debut**;
- los **4 turnos de campamento** de Clásico y los **4 de Senior**;
- los **6 turnos desde el 12 de diciembre de Senior en adelante (desde la SWBC)**;
- 8 turnos con eventos fijos.

Eso deja 44 turnos de cálculo y confirma que el escenario tiene 78 turnos. [Fuente](https://note.com/tansui_carbs/n/n9a07437a914a)

GameTora, por su parte, indica que la final de Grandmasters se celebra **cinco turnos después de la SWBC** y que la SWBC es la carrera de fin de año de Senior, después de la acción del turno de diciembre. [Fuente](https://gametora.com/umamusume/grand-masters)

La web oficial confirma que las carreras especiales GUR, WBC y SWBC se celebran **después de que termine el turno de la segunda mitad de diciembre** de Junior, Clásico y Senior, respectivamente. [Fuente](https://umamusume.jp/contents/game/scenario/grandmasters/)

### 1.2. Numeración de turnos

La app usa la misma numeración que se deduce de las fuentes:

- **Turno 1** = enero, 1.ª mitad de Junior.
- Cada año tiene **24 turnos** (dos por mes).
- Junior: 1–24; Clásico: 25–48; Senior: 49–72.
- Después de la SWBC quedan 5 turnos de entrenamiento (73–77) y el turno 78 es la final.

Comprobaciones con la nota de análisis (que cita números de turno concretos):

| Momento | Turno en la nota | Comprobación con nuestro calendario |
| --- | --- | --- |
| Junior, diciembre 1.ª mitad | 23 | Turno 23 = diciembre, 1.ª mitad de Junior |
| Clásico, marzo 2.ª mitad | 30 | Turno 30 = marzo, 2.ª mitad de Clásico |
| Clásico, junio 2.ª mitad | 36 | Turno 36 = junio, 2.ª mitad de Clásico |
| Senior, marzo 2.ª mitad | 54 | Turno 54 = marzo, 2.ª mitad de Senior |

La propia nota habla de **12 turnos antes de Make Debut** y de **6 turnos desde la SWBC en adelante**, lo que encaja con 78 turnos y con los turnos extra.

El blog Magire Colabo indica que Junior tiene 24 turnos, que hay 12 antes del debut y que **Make Debut es el turno 12 (junio, 2.ª mitad)**. [Fuente](https://magirecolabo.blog.jp/archives/28897269.html)

GameWith explica que el campamento de verano dura **4 turnos, de julio 1.ª mitad a agosto 2.ª mitad**. Con el calendario anterior eso da **37–40** en Clásico y **61–64** en Senior. [Fuente](https://gamewith.jp/uma-musume/article/show/257614)

### 1.3. Tabla final de hitos

| Turno(s) | Hito | Notas |
| --- | --- | --- |
| 3 | Empiezan los fragmentos | Antes no caen rombos |
| 12 | Make Debut | Carrera objetivo; junio 2.ª mitad |
| 24 | GUR (Grow Up Race) | Carrera especial después de la acción del turno |
| 37–40 | Campamento de verano (Clásico) | 4 turnos |
| 48 | WBC (World Breeders' Cup) | Carrera especial después de la acción del turno |
| 61–64 | Campamento de verano (Senior) | 4 turnos |
| 72 | SWBC (Super World Breeders' Cup) | Carrera especial después de la acción del turno |
| 73–77 | 5 turnos extra | Entrenamiento antes de la final |
| 78 | Final de Grandmasters | Contra las tres diosas |

## 2. Fragmentos (rombos), cristales y sabiduría

### 2.1. Qué son

En la versión en español que resume Latinuma, cada acción da **fragmentos de conocimiento** de uno de tres colores. Al juntar **8 fragmentos** se obtiene la **sabiduría** de una de las tres diosas, que se activa manualmente con «Obtener sabiduría» y otorga un efecto de un turno además de subir el nivel de esa diosa. [Fuente](https://latinuma.com/guia-escenarios.html)

GameTora lo detalla igual: los fragmentos empiezan a aparecer en el **turno 3** y se combinan en cristales y luego en sabiduría; la sabiduría **no se activa automáticamente**, hay que absorberla con el botón correspondiente. Mientras no se absorba, no se pueden obtener más fragmentos. [Fuente](https://gametora.com/umamusume/grand-masters)

En la app llamamos «rombos» a los fragmentos, porque el usuario usa esa palabra y el icono del juego tiene forma de rombo. «Doble rombos» se traduce como **x2**: una acción que entrega dos fragmentos iguales.

### 2.2. Cuándo salen dobles x2

GameTora enumera las fuentes de x2:

- **Carreras objetivo:** siempre dan dos fragmentos (los entrega la diosa correspondiente en un evento posterior a la carrera).
- **Entrenamiento de amistad (arcoíris):** siempre da dos, **excepto en Wit**, donde es aleatorio.
- **Descanso, salida (recreation) y otras carreras:** pueden dar dos de forma aleatoria.
- **Entrenamiento normal:** nunca da dos.

[Fuente](https://gametora.com/umamusume/grand-masters)

Game8 añade un matiz importante: las metas que **solo piden fans** no entregan fragmentos. [Fuente](https://game8.jp/umamusume/510269)

La app registra el origen con tres botones:

| Botón | Cuándo usarlo |
| --- | --- |
| **x2 Entreno** | Amistad (arcoíris) o cualquier doble obtenido entrenando |
| **x2 Carrera** | Carrera objetivo que dio dos fragmentos |
| **x2 Otro** (solo app) | Descanso, salida u otra carrera con doble aleatorio |

Un turno solo admite un x2 en la app. Es una simplificación deliberada: en el juego, cada turno tiene una acción principal y el x2 corresponde a esa acción; el evento extra de la carta «Progenitors and Guides» puede añadir un tercer fragmento, pero no convierte el turno en dos acciones distintas.

### 2.3. Tope de 8 fragmentos

- Con **7 fragmentos** ya no salen dobles: una carrera objetivo que caiga con 7 fragmentos solo entrega **1**.
- Con **8 fragmentos** no se obtiene ninguno hasta activar la sabiduría; una carrera objetivo en ese estado **desperdicia** sus dos fragmentos.
- La sabiduría se puede activar antes de la carrera para no perder fragmentos.

Fuentes: GameTora («If you currently have 7 fragments, a double cannot trigger. If you currently have 8, no action will award any fragments»), Latinuma («con 7 fragmentos ya no salen dobles y con 8 no sale ninguno») y Game8 (la carrera objetivo en 8 pierde los 2 fragmentos; con 7 se reduce a 1). [GameTora](https://gametora.com/umamusume/grand-masters) · [Latinuma](https://latinuma.com/guia-escenarios.html) · [Game8](https://game8.jp/umamusume/510269)

### 2.4. ¿De qué color sale la sabiduría?

La regla que usa la app (y que aparece en la guía):

1. Manda el **1.º y el 5.º fragmento**.
2. Si los dos son del mismo color, la sabiduría sale de ese color.
3. Si son de colores distintos, se cuentan cuántos fragmentos de esos **dos** colores hay entre los ocho; gana el que tenga más.
4. El tercer color no cuenta. Si hay empate, se decide al azar.

Fuentes: GameTora (sección «Combination Rules»), Latinuma («Del color que más tengas; si todos son iguales, seguro. El 1.º y el 5.º fragmento son los que más pesan») y Kamigame (la ley de la sabiduría). [GameTora](https://gametora.com/umamusume/grand-masters) · [Latinuma](https://latinuma.com/guia-escenarios.html) · [Kamigame](https://kamigame.jp/umamusume/page/251718874821586120.html)

## 3. Las tres diosas

Cada sabiduría sube el nivel de su diosa (de 0 a 5) y activa un efecto de un solo turno. Los bonos permanentes de nivel son acumulativos entre diosas. [Fuente: GameTora](https://gametora.com/umamusume/grand-masters) · [Latinuma](https://latinuma.com/guia-escenarios.html)

| Color | Diosa | Efecto de un turno | Consejo de uso |
| --- | --- | --- | --- |
| **Azul** | Godolphin Barb | Cada carta del entrenamiento da pista de skill y stats/SP extra; suben los eventos de amistad y grupo | Muy útil al principio para subir lazos y conseguir pistas |
| **Roja** | Darley Arabian | +50 de energía, ánimo al máximo, instalaciones por encima del nivel 5 y +35 % de stats en carreras | Guardarla para el final de diciembre (GUR/WBC/SWBC) o cuando vayas justa de energía |
| **Amarilla** | Byerley Turk | Todas las cartas hacen entrenamiento de amistad, sin importar tipo ni lazo | Brilla en campamentos o cuando muchas cartas comparten instalación |

La app permite marcar cuál de las tres se activó en el turno actual. Los contadores y el historial muestran el desglose por color. En el widget cada diosa tiene su propio cuadrado con el color correspondiente.

## 4. «Lista sin usar» y por qué se cuentan esos turnos

Cuando se juntan 8 fragmentos, la sabiduría queda **lista** pero no se ejecuta hasta pulsar el botón de obtener sabiduría. Mientras esté lista y sin usar:

- no se pueden ganar más fragmentos;
- los fragmentos de una carrera objetivo se pierden o se reducen;
- se retrasa la subida de nivel de la diosa.

Por eso el usuario quiere medir **cuántos turnos tiene la activación lista pero no la ejecuta**. En la app:

- El botón **Lista sin usar** se marca en **cada turno** en que la sabiduría estaba lista y no se activó.
- Si en el mismo turno se activa una diosa, la marca de «lista» de ese turno se limpia automáticamente: no puede ser a la vez «lista sin usar» y «diosa activada».
- El resumen muestra el total de turnos marcados, la racha actual, la espera más larga y el número de esperas.
- En el mapa de 78 turnos se ve la tira de color de cada turno y se puede corregir cualquier turno pasado.

La guía de la app incluye un ejemplo concreto: si la sabiduría estuvo lista en los turnos 20, 21 y 22 y se activó en el 23, se marcan 20–22 como «Lista sin usar» y el 23 como «Diosa»; el resumen contará 3 turnos de espera.

Kamigame y Game8 recomiendan usar la sabiduría pronto salvo excepciones concretas (campamento cerca, turno con pocas cartas, buscar la roja en diciembre). La app no juzga la decisión: solo mide la espera. [Kamigame](https://kamigame.jp/umamusume/page/251718874821586120.html) · [Game8](https://game8.jp/umamusume/510269)

## 5. Decisiones de producto e interpretación del pedido

| Lo que pidió el usuario | Cómo queda en la app |
| --- | --- |
| App Android para el teléfono | Kotlin + Jetpack Compose, `minSdk 26`, APK release firmado publicado por CI |
| Widget activo durante el juego | **Widget flotante** pequeño y arrastrable sobre el juego (overlay con `TYPE_APPLICATION_OVERLAY`), colapsable a un rombo de 58 dp; además, widget de inicio 4×2 opcional |
| «Turnos que tenemos doble rombos» | Botones x2 Entreno / x2 Carrera (y x2 Otro en la app); contador, desglose por origen, porcentaje y mapa por turno |
| «Activación de diosa» | Tres botones de color; contador total y por diosa; registro del turno |
| «Cuántos turnos tenemos lista la activación pero no la ejecutamos» | Botón Lista sin usar por turno; total, racha actual, espera más larga y número de esperas |
| «Turnos incrementales» | Solo existe Turno +1; no se puede saltar ni retroceder; se detiene en 78; cada marca queda ligada a un número de turno |
| «Un cuadrado para iniciar» | Botón Iniciar (en el widget flotante, el de inicio y la app): empieza en el turno 1; con una carrera en curso pide un segundo toque en menos de 5 s; la anterior se archiva en el historial |
| «Cuántos turnos tenemos en ese escenario» | 78 turnos, mostrados en cabecera, barra de progreso, mapa, guía y pruebas unitarias |
| «En algunas carreras nos dan 2 rombos» | Botón x2 Carrera; avisos de tope 7/8 en la guía y en el diálogo de Make Debut; explicación de carreras objetivo y metas de solo fans |

### Widget flotante: requisito posterior del usuario

El pedido inicial hablaba de un widget activo durante el juego. Tras probar el widget de inicio clásico, el usuario pidió que **fuera flotante y que no ocupara toda la pantalla**. La app se reorganizó alrededor de un **overlay** (`FloatingWidgetService` + `WindowManager`, `TYPE_APPLICATION_OVERLAY`):

- panel compacto de ~320 × 160 dp con los ocho cuadrados;
- arrastrable desde la cabecera;
- colapsable en un rombo de 58 dp;
- cerrable desde el panel o desde la notificación;
- posición recordada;
- el widget de inicio 4×2 se conserva como extra opcional.

Esto añade permisos que antes no estaban: `SYSTEM_ALERT_WINDOW` («Mostrar sobre otras apps»), `FOREGROUND_SERVICE` + `FOREGROUND_SERVICE_SPECIAL_USE` para mantener el panel vivo y `POST_NOTIFICATIONS` para la notificación del servicio. Sigue **sin** `INTERNET`, accesibilidad o captura de pantalla.

### Por qué el registro es manual

La app **no lee la pantalla del juego** ni usa accesibilidad o captura de pantalla. Eso evita permisos invasivos, consumo y fragilidad; el precio es que el usuario marca los eventos con los cuadrados del widget flotante. Es coherente con el pedido: «pequeños cuadrados para darle click y así informamos qué es lo que estamos haciendo».

### Simplificaciones conscientes

- **Un x2 por turno.** El juego puede dar un tercer fragmento con la carta «Progenitors and Guides», pero el turno sigue siendo un solo turno con doble. Si en el futuro se quiere registrar el tercio extra, se puede añadir un contador de fragmentos.
- **«Lista sin usar» se marca por turno.** No se deduce automáticamente de los fragmentos porque la app no lleva el conteo de fragmentos; el usuario indicó que esos datos se ingresan a mano. Se puede añadir un contador de fragmentos 0–8 en una siguiente iteración.
- **La final y las carreras especiales no se marcan automáticamente.** El widget registra lo que el usuario toca; la guía y el diálogo de turno explican qué hito cae en cada turno.
- **«x2 Otro» no está en el widget.** Se reserva para la app porque el caso más común es entreno o carrera; el widget tiene los 8 cuadrados principales para caber en 4×2 (y el flotante en ~320 × 160 dp).

## 6. Fuentes consultadas

Todas consultadas el 20 de diciembre de 2026.

1. **GameTora — Grandmasters Scenario** (inglés): fragmentos, cristales, reglas de combinación, dobles, topes, niveles, bonos, carreras especiales, 5 turnos tras la SWBC.  
   https://gametora.com/umamusume/grand-masters
2. **Latinuma — Guía de escenarios** (español): nombres en español, resumen de Grand Masters, las tres diosas, fragmentos, dobles, topes, 9–11 sabidurías por carrera, final 5 turnos después de la SWBC.  
   https://latinuma.com/guia-escenarios.html
3. **Kamigame — グランドマスターズ育成の攻略** (japonés): sistema de fragmentos, 8 fragmentos, 1.º y 5.º, dobles de amistad y carreras objetivo, topes, tiempos recomendados, diosas.  
   https://kamigame.jp/umamusume/page/251718874821586120.html
4. **Game8 — グランドマスターズの攻略と育成システム** (japonés): tope de 8 fragmentos, carreras objetivo con 2, metas de solo fans sin fragmentos, 7 fragmentos → 1, carreras de fin de año, roja en diciembre.  
   https://game8.jp/umamusume/510269
5. **Nota de análisis de 78 turnos** (japonés): confirma 全78ターン; 12 turnos antes de Make Debut; 4 turnos de campamento por año; 6 turnos desde la SWBC; números de turno 23, 30, 36 y 54.  
   https://note.com/tansui_carbs/n/n9a07437a914a
6. **Magire Colabo — guía de progresión** (japonés): Junior tiene 24 turnos; Make Debut es el turno 12 (junio, 2.ª mitad).  
   https://magirecolabo.blog.jp/archives/28897269.html
7. **GameWith — guía de entrenamiento** (japonés): el campamento de verano dura 4 turnos, de julio 1.ª mitad a agosto 2.ª mitad.  
   https://gamewith.jp/uma-musume/article/show/257614
8. **Web oficial de Umamusume — Grandmasters** (japonés): las carreras GUR, WBC y SWBC se celebran después del turno de la segunda mitad de diciembre; la final es después.  
   https://umamusume.jp/contents/game/scenario/grandmasters/

## 7. Incertidumbres y notas

- **Duración exacta de la final:** GameTora dice que hay 5 turnos de entrenamiento después de la SWBC y que la final va más allá del año 3; la nota de análisis confirma 78 turnos y 6 turnos desde la SWBC (incluyendo el turno 72). Por eso la app fija SWBC = 72, extra = 73–77 y final = 78. Es la interpretación que encaja con todas las fuentes.
- **Make Debut y x2:** GameTora dice que las carreras objetivo siempre dan 2; Game8 matiza que las metas de solo fans no dan fragmentos. La app muestra un aviso en Make Debut con la palabra «suele» para no prometer un x2 si el estado de fragmentos es 7 u 8; el registro siempre es manual.
- **Carreras especiales de fin de año y fragmentos:** las fuentes las describen como carreras con premios propios de stats/SP y eventos de diosa, separadas de las carreras objetivo; la app indica que no entregan fragmentos. Si una actualización de Global cambia esto, el texto de la guía se puede ajustar sin tocar la lógica de registro.
- **«Rombos»:** no es el término oficial en español; se usa en la interfaz para conectar con el vocabulario del usuario, acompañado de «fragmentos».
- **Global frente a JP:** las capturas y fechas de JP son la referencia porque Global va por detrás. La app no depende de fechas reales ni de calendario del servidor; solo del número de turno.
