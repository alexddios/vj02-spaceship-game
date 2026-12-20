# Tema 2: Videojuego de naves (Java Swing + MVP) — en desarrollo

Juego de naves en dos dimensiones. El jugador **gira** y **empuja** su nave con el teclado, y la nave sigue moviéndose por **inercia** cuando se suelta el motor. Puede **disparar torpedos** contra los **300 asteroides** que cruzan un mundo de 5000 × 5000 píxeles. En el mapa hay **cuatro planetas** que atraen a la nave con su **gravedad**. La cámara tiene una **zona muerta**: la nave se mueve libre por el centro de la pantalla y la cámara solo la sigue cuando se acerca al borde. El jugador tiene **3 vidas**; al perder la última sale **GAME OVER** y con la tecla **R** empieza una partida nueva. El fondo de estrellas se repite por todo el mapa.

Cada objeto tiene **su propio hilo** y se mueve con física **MRUA**: cada paso mide el tiempo real que ha pasado (`dt`), así que las velocidades van en píxeles por segundo y no dependen de lo rápido que gire el hilo. Las cuentas no las hace el objeto, sino un **motor físico** que recibe al crearse (patrón **Strategy**). Otro hilo comprueba los **choques** unas 60 veces por segundo y usa una **rejilla** para no comparar cada objeto con todos los demás.

El proyecto sigue el patrón **Modelo–Vista–Presentador (MVP)**, con la misma idea que las [animaciones con sprites](https://github.com/alexddios/vj01-sprite-animations/blob/main/docs/T2%20-%20VJ01%20-%20Animaciones%20con%20sprites.md), de las que reutiliza el catálogo y la carga de imágenes: **el modelo solo maneja números; las imágenes solo existen en la vista.**

> **El juego no está terminado.** Este documento describe el estado del 20 de diciembre de 2026. Lo que falta está en [Estado del desarrollo](#estado-del-desarrollo).


---

## Índice

1. [Estado del desarrollo](#estado-del-desarrollo)
2. [Requisitos y ejecución](#requisitos-y-ejecución)
3. [Controles](#controles)
4. [Estructura del proyecto](#estructura-del-proyecto)
5. [Arquitectura MVP](#arquitectura-mvp)
6. [Los objetos del juego](#los-objetos-del-juego)
7. [Flujo de arranque](#flujo-de-arranque)
8. [La física: motores intercambiables](#la-física-motores-intercambiables)
9. [El mundo, los planetas y la gravedad](#el-mundo-los-planetas-y-la-gravedad)
10. [Los choques](#los-choques)
11. [Los disparos](#los-disparos)
12. [El teclado](#el-teclado)
13. [Cómo se pinta](#cómo-se-pinta)
14. [Hilos y sincronización](#hilos-y-sincronización)
15. [Referencia de clases](#referencia-de-clases)
16. [Parámetros](#parámetros)
17. [Limitaciones conocidas](#limitaciones-conocidas)

---

## Estado del desarrollo

| Hecho | Pendiente |
|-------|-----------|
| Giro, empuje e inercia con MRUA | Puntuación |
| Motores físicos intercambiables (patrón **Strategy**) | Choque con los planetas (ahora se atraviesan) |
| Mundo de 5000 × 5000 con fondo de estrellas | Sonido y más tipos de enemigos |
| Cámara con zona muerta: solo se mueve al acercarse la nave al borde | Que los asteroides choquen entre sí |
| Cuatro planetas con gravedad (solo atraen a la nave) | |
| 300 asteroides con 9 imágenes, tamaño y giro al azar | |
| Torpedos con vida limitada, cadencia mínima y que mueren al salir del mundo | |
| Choques torpedo–asteroide y nave–asteroide, con una rejilla de cuadrantes | |
| 3 vidas, contador en pantalla, **GAME OVER** y reinicio con **R** | |
| Al chocar, la nave vuelve al centro con 3 s de protección y parpadea mientras dura | |
| Fuego en la cola de la nave mientras acelera | |
| Teclado con el patrón **Command** (ver [El teclado](#el-teclado)) | |

Historial del proyecto, del más antiguo al más reciente:

| Commit | Cambio |
|--------|--------|
| `433a1fb` | Separa Animaciones y Videojuego, y añade naves que vuelan solas |
| `37ed522` | Mundo del tamaño de la pantalla y naves que vuelven por el otro lado |
| `438894e` | Constantes de la nave en una clase aparte |
| `c30d2c2` | Disparos de torpedos con vida limitada y sin botones |
| `7f20cdc` | Cadencia mínima entre disparos |
| `8f8fbd2` | `DinamicObject` abstracta con `Nave`, `Torpedo` y `Meteorito` |
| `00f3477` | El teclado usa el patrón Command |
| `979fa82` | Motor físico aparte (`MotorFisico`) y un planeta en el centro del mundo |
| `5d9fd9a` | Mundo más grande que la pantalla, cámara y fondo de estrellas |
| `cd92a36` | Planetas en `config.Mundo`, imágenes en `config.Recursos` y `MotorGravedad` |
| `e0efc51` | Dentro de un planeta la gravedad no sigue creciendo |
| `a227e5d` | `MotorGravedad` solo cambia la gravedad: el resto lo hereda de `MotorBasico` |
| `6cc0caa` | Paquetes `model.objetos`, `model.motor`, `model.colisiones` y `view.sprites`; choques con rejilla |
| `3c3d89f` | Protección de 3 s tras un choque de la nave; empuje 200 y torpedos de 50 px |

---

## Requisitos y ejecución

- **JDK 17** o superior: usa `record` y `switch` con flechas. Está probado con JDK 21; el proyecto de IntelliJ está configurado con `openjdk-26`.
- Solo usa la librería estándar (`javax.swing`, `java.awt`, `javax.imageio`).

Desde IntelliJ IDEA: **File → Open**, elegir la carpeta `vj02-spaceship-game` y ejecutar la configuración **Videojuego**. Si pide un SDK, se elige en **File → Project Structure → Project → SDK**.

Desde la terminal, **dentro de la carpeta del proyecto**:

```bash
cd vj02-spaceship-game
javac -encoding UTF-8 -d out $(find src -name '*.java')
java -cp out Main
```

Las imágenes se cargan con rutas relativas (`res/...`), así que el programa tiene que ejecutarse **desde la carpeta del proyecto**. La configuración de IntelliJ ya usa esa carpeta como directorio de trabajo.

Se abre una ventana **maximizada** titulada **"Videojuego"**. Al cerrarla termina el programa.

---

## Controles

| Tecla | Qué hace |
|-------|----------|
| **←** o **A** | Gira la nave a la izquierda mientras se mantiene pulsada (180 °/s). |
| **→** o **D** | Gira la nave a la derecha mientras se mantiene pulsada. |
| **↑** o **W** | Enciende el motor: la nave acelera hacia donde mira (200 px/s²). Mientras está encendido sale fuego por la cola. Al soltar, el motor se apaga pero la nave **no frena**: sigue con la velocidad que llevaba. |
| **Espacio** | Dispara un torpedo hacia donde mira la nave. Como máximo 4 por segundo. Si se mantiene pulsada, la repetición de teclas del sistema dispara en ráfaga. |
| **R** | Empieza una partida nueva. Solo hace algo cuando ya no quedan vidas (con GAME OVER en pantalla). |

Si se pulsan las dos flechas de giro a la vez, manda la última. Al soltarla, la nave vuelve a girar hacia la que sigue pulsada (ver [El teclado](#el-teclado)).

La nave empieza **parada en el centro del mundo**, encima del planeta central, y mirando hacia arriba, con **3 vidas** y 3 segundos de protección (parpadea mientras dura). Los asteroides aparecen repartidos al azar por todo el mapa. Arriba a la izquierda se ve el contador "Vidas: N". Sin vidas, la nave se queda parada, no dispara ni saca fuego, y sale **GAME OVER**.

---

## Estructura del proyecto

```
vj02-spaceship-game/
├── Videojuego.iml              Módulo de IntelliJ
├── .idea/                      Proyecto de IntelliJ y configuración de ejecución «Videojuego»
├── res/                        Imágenes en PNG
└── src/
    ├── Main.java               Mide la pantalla, elige los motores y crea Modelo, View y Presenter
    ├── assets/                 Descripción de las imágenes: solo datos (igual que en Animaciones)
    │   ├── Catalogo.java       Mapa id → HojaInfo
    │   └── HojaInfo.java       record (ruta, columnas, filas, pasos)
    ├── config/                 Cómo es el juego, en un solo sitio
    │   ├── Mundo.java          Tamaño del mundo (5000 × 5000) y los cuatro planetas
    │   └── Recursos.java       Qué imágenes hay: rellena el Catalogo
    ├── model/                  Solo estado y números
    │   ├── IModel.java         Interfaz del modelo
    │   ├── Modelo.java         La nave, los asteroides, los torpedos, los planetas y los choques
    │   ├── objetos/
    │   │   ├── DinamicObject.java       Clase abstracta: hilo propio; las cuentas se las pide a su motor
    │   │   ├── Nave.java                Empuje y giro que manda el teclado
    │   │   ├── Torpedo.java             Vive unos segundos y muere al salir del mundo
    │   │   ├── Meteorito.java           Vuela solo y gira sobre sí mismo
    │   │   ├── Planeta.java             record: no se mueve, atrae
    │   │   └── DatosDinamicObject.java  record con el estado físico en un instante
    │   ├── motor/              Patrón Strategy: cómo se mueve cada objeto
    │   │   ├── MotorFisico.java    Interfaz: mover(datos, ahora, dt, empuje, giro)
    │   │   ├── MotorBasico.java    MRUA, giro y bordes (dar la vuelta o no)
    │   │   └── MotorGravedad.java  Igual, más la atracción de los planetas
    │   └── colisiones/
    │       ├── Colisiones.java Hilo que pide al modelo comprobar los choques cada 16 ms
    │       └── Rejilla.java    El mapa en celdas de 200 px para buscar solo entre vecinos
    ├── presenter/
    │   ├── IPresenter.java     Interfaz del presentador
    │   ├── Presenter.java      Crea la nave y los asteroides, monta los comandos y calcula los disparos
    │   ├── comandos/           Patrón Command: una clase por acción del jugador
    │   │   ├── Comando.java    Interfaz con un solo método: ejecutar()
    │   │   ├── EncenderMotor, ApagarMotor, Disparar
    │   │   ├── GirarIzquierda, GirarDerecha, SoltarIzquierda, SoltarDerecha, DejarGirar
    │   │   └── EstadoGiro.java Qué flechas están pulsadas; lo comparten los comandos de giro
    │   ├── Constantes.java     Valores de la nave, del torpedo y de los asteroides
    │   └── DinamicObjectDTO.java  record (idImagen, x, y, angle, size): lo que viaja a la vista
    └── view/                   Todo lo visual
        ├── IView.java          Interfaz de la vista
        ├── View.java           Ventana, hilo de repintado, cámara y teclado (KeyListener que ejecuta Comandos)
        ├── ViewPanel.java      Canvas con doble buffer: fondo en baldosas y cada Sprite girado
        └── sprites/
            ├── SpriteSheet.java Carga un PNG y lo recorta (igual que en Animaciones)
            ├── Sprite.java      record: imagen ya cargada + dónde y cómo pintarla
            └── Llama.java       Fuego del motor: frames dibujados al arrancar, sin archivo
```

Las imágenes que registra `config.Recursos` (todas de un solo frame: rejilla 1 × 1):

| Id | Archivo | Tamaño original | Se pinta a | Lo usa |
|----|---------|-----------------|------------|--------|
| `Nave` | `res/Spaceship.png` | 193 × 193 | 50 × 50 | La nave del jugador |
| `Meteorito 1` … `Meteorito 9` | `res/Meteorito1.png` … `Meteorito9.png` | unos 50 × 50 | de 30 a 120 px, al azar | Los asteroides |
| `Torpedo` | `res/Torpedo.png` | 100 × 100 | 50 × 50 | Los torpedos |
| `Planeta` | `res/Planet.png` | 200 × 200 | 150 × 150 | El planeta del centro (como Venus) |
| `Tierra` | `res/Planet2.png` | 400 × 400 | 260 × 260 | Planeta arriba a la izquierda |
| `Violeta` | `res/Planet3.png` | 400 × 400 | 180 × 180 | Planeta arriba a la derecha (como Neptuno) |
| `Rocoso` | `res/Planet4.png` | 512 × 512 | 100 × 100 | Planeta abajo a la derecha (como Marte) |
| `Fondo` | `res/Fondo.png` | 1024 × 1024 | 1024 × 1024, repetido | Estrellas de fondo |

`res/spaceship-03.png`, `spaceship-07.png` y `spaceship-12.png` siguen en la carpeta, pero ya no se registran: eran las naves que volaban solas antes de los asteroides.

---

## Arquitectura MVP

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction BT
    class IModel {
        <<interface>>
        +crearNave(vx, vy, angle, size)
        +getNave() Nave
        +getPlanetas() List~Planeta~
        +crearMeteorito(id, x, y, vx, vy, size, giro)
        +getMeteoritos() List~DinamicObject~
        +crearTorpedo(id, x, y, vx, vy, angle, size, vida)
        +getTorpedos() List~DinamicObject~
        +iniciarColisiones()
        +getVidas() int
        +estaProtegida() boolean
        +reiniciar()
    }
    class IPresenter {
        <<interface>>
        +start()
        +getPlanetas() List~DinamicObjectDTO~
        +getNave() DinamicObjectDTO
        +getMeteoritos() List~DinamicObjectDTO~
        +getTorpedos() List~DinamicObjectDTO~
        +girarIzquierda()
        +girarDerecha()
        +dejarGirar()
        +encenderMotor()
        +apagarMotor()
        +disparar()
        +motorEncendido() boolean
        +getVidas() int
        +naveProtegida() boolean
        +reiniciar()
    }
    class IView {
        <<interface>>
        +setPresenter(IPresenter)
        +start()
        +setComandos(pulsar, soltar)
    }
    class MotorFisico {
        <<interface>>
        +mover(d, ahora, dt, empuje, giro) DatosDinamicObject
    }
    class MotorBasico {
        #gravedadX(x, y) double
        #gravedadY(x, y) double
    }
    class DinamicObject {
        <<abstract>>
        +reaparecer(x, y)
        +chocaCon(otro) boolean
        #getEmpuje() double
        #getGiro() double
        +haExpirado() boolean
    }
    class Planeta {
        <<record>>
    }

    IModel <|.. Modelo
    IPresenter <|.. Presenter
    IView <|.. View
    Runnable <|.. DinamicObject
    DinamicObject <|-- Nave
    DinamicObject <|-- Torpedo
    DinamicObject <|-- Meteorito
    DinamicObject --> DatosDinamicObject
    DinamicObject --> MotorFisico
    MotorFisico <|.. MotorBasico
    MotorBasico <|-- MotorGravedad
    MotorGravedad --> Planeta
    Modelo o-- DinamicObject
    Modelo o-- Planeta
    Modelo *-- Rejilla
    Modelo ..> Colisiones : arranca el hilo
    Runnable <|.. Colisiones
    Colisiones --> Modelo
    Presenter --> IModel
    Presenter --> IView
    Presenter ..> Constantes
    Presenter ..> DinamicObjectDTO
    Presenter ..> Comando : crea los mapas
    View --> IPresenter
    Runnable <|.. View
    KeyListener <|.. View
    View --> Comando
    View --> Catalogo
    View *-- SpriteSheet
    View *-- ViewPanel
    ViewPanel ..> Sprite
    Canvas <|-- ViewPanel
```

| Capa | Responsabilidad |
|------|-----------------|
| **Modelo** (`model`) | Guarda la nave, los asteroides, los torpedos y los planetas. De cada objeto sabe su posición, velocidad, aceleración, ángulo, tamaño y el **id** de su imagen. Cada objeto se mueve solo, en su hilo, con el motor que le toca. El modelo también comprueba los choques. No sabe nada de imágenes, de teclas ni de Swing. |
| **Presentador** (`presenter`) | Crea la nave y los asteroides y lo pone todo en marcha. Decide qué hace cada tecla: crea los comandos y los mapas tecla → comando que le pasa a la vista. Da las órdenes a la nave (girar, empujar) y calcula de dónde sale cada torpedo y con qué velocidad. En cada repintado convierte cada objeto y cada planeta en un `DinamicObjectDTO` para la vista. |
| **Vista** (`view`) | Carga las imágenes del `Catalogo`, monta la ventana, escucha el teclado (sin saber qué hace cada tecla: ejecuta el comando que le toca) y tiene su propio hilo de repintado. Coloca la cámara (con zona muerta), hace parpadear la nave mientras está protegida y, con cada DTO, busca la imagen por su id y la pinta girada y escalada. No sabe nada del modelo. |
| **Configuración** (`config`) | `Mundo` dice cómo es el mapa (tamaño y planetas) y `Recursos` qué imágenes hay. Así, cambiar el mapa o una imagen no obliga a tocar `Main`. |
| **Assets** (`assets`) | `Catalogo` y `HojaInfo` describen las imágenes. Solo los usa la vista. |

`Main` crea todas las piezas y se las inyecta: el catálogo, la lista de planetas, **los tres motores** y el modelo, la vista y el presentador. El modelo no elige cómo se mueve nada: recibe un motor para la nave, otro para los asteroides y otro para los torpedos.

---

## Los objetos del juego

Todo lo que se mueve es un `DinamicObject`, una clase **abstracta** con el hilo. Las subclases solo cambian lo que las hace distintas, sobrescribiendo **métodos gancho** que la base llama en cada paso y que por defecto no hacen nada:

| Método gancho | Por defecto (base) | `Nave` | `Torpedo` | `Meteorito` |
|---------------|--------------------|--------|-----------|-------------|
| `getEmpuje()` | 0: sin motor | El empuje que pide el jugador | — | — |
| `getGiro()` | 0: no gira | El giro que pide el jugador | — | Su giro, fijo, elegido al azar al crearlo |
| `haExpirado()` | `false`: vive siempre | — | `true` al pasar su vida (2,5 s) o al salir del mundo | — |

Lo que **no** decide el objeto es cómo se mueve: eso lo hace su `MotorFisico` (ver [La física](#la-física-motores-intercambiables)).

Los **planetas** no son `DinamicObject`: no se mueven ni tienen hilo. Cada uno es un `record Planeta(idImagen, x, y, size, gravedad, alcance)`.

El estado físico de cada objeto es un `DatosDinamicObject`, un `record` **inmutable**:

```java
record DatosDinamicObject(long timeStamp,
                          double posX, double posY,
                          double speedX, double speedY,
                          double accX, double accY,
                          double angle)
```

Cada paso no modifica los datos: crea un `DatosDinamicObject` nuevo y lo guarda en un campo `volatile`. Así, quien lea los datos desde otro hilo siempre ve un estado completo, nunca uno a medio actualizar. Es la misma idea que `PhysicsValuesDTO` en MVCGameEngine.

---

## Flujo de arranque

```mermaid
sequenceDiagram
    participant Main
    participant M as Modelo
    participant V as View
    participant P as Presenter

    Main->>Main: Recursos.crearCatalogo()  (16 imágenes)
    Main->>Main: lienzo = pantalla, alto − 58
    Main->>Main: Mundo.crearPlanetas()  (4 planetas)
    Main->>Main: motores: MotorGravedad (nave), MotorBasico (asteroides y torpedos)
    Main->>M: new Modelo(5000, 5000, planetas, 3 motores)
    Main->>V: new View(catalogo, lienzo, mundo)  (carga las imágenes)
    Main->>P: new Presenter(model, view)
    Main->>P: start()
    P->>P: crear comandos y mapas tecla → comando
    P->>V: setComandos(pulsar, soltar)
    P->>V: setPresenter(this)  (KeyListener en el lienzo)
    P->>M: crearNave(0, 0, 270°, 50)  (en el centro)
    P->>M: crearMeteorito(...) ×300  (al azar)
    P->>V: start()  (ventana maximizada, foco y hilo "videojuego-view")
    P->>P: play(): start() de la nave y de los asteroides
    P->>M: iniciarColisiones()  (hilo "colisiones" y 3 s de protección)
```

1. `Main` (dentro de `SwingUtilities.invokeLater`) pide el catálogo a `Recursos` y mide la pantalla. Al alto le resta `MARGEN = 58` píxeles: los que ocupan la barra de título y la barra de tareas. Eso es el **lienzo**; el **mundo** es mucho mayor (`Mundo.ANCHO × Mundo.ALTO`).
2. Pide los planetas a `Mundo` y crea los motores: la nave usa `MotorGravedad` (con los planetas) y da la vuelta por los bordes; los asteroides, `MotorBasico` dando la vuelta; los torpedos, `MotorBasico` sin dar la vuelta.
3. Crea el `Modelo` con el tamaño del mundo, los planetas y los motores; la `View` con el catálogo, el tamaño del lienzo y el del mundo; y el `Presenter`.
4. `Presenter.start()`:
   - Crea los comandos y los dos mapas tecla → comando y se los pasa a la vista. Va antes que nada para que la vista ya los tenga cuando llegue la primera tecla.
   - `view.setPresenter(this)`: la vista guarda el presentador y registra su `KeyListener` en el lienzo.
   - Crea la nave y 300 asteroides. Cada asteroide tiene una de las 9 imágenes, posición en cualquier punto del mundo, velocidad de −80 a 80 px/s en cada eje, tamaño de 30 a 120 px y giro de −180 a 180 °/s.
   - `view.start()`: muestra la ventana maximizada, le da el foco al lienzo y arranca el hilo de repintado.
   - `play()`: arranca el hilo de la nave y el de cada asteroide, y luego el de los choques. Al arrancar los choques empiezan también los **3 s de protección**, para que la nave no explote si nace con un asteroide encima.

Los torpedos no se crean aquí: nacen al disparar y arrancan solos.

---

## La física: motores intercambiables

Cada `DinamicObject` repite en su hilo, cada 16 ms, `datos = integrar(datos)`. `integrar()` solo mide el tiempo y le pide el paso a su motor:

```java
long ahora = System.nanoTime();
double dt = Math.min((ahora - d.timeStamp()) / NANOS_POR_SEGUNDO, DT_MAX);
DatosDinamicObject nuevo = motor.mover(d, ahora, dt, getEmpuje(), getGiro());
// si ha quedado fuera del mundo, fueraDelMundo = true
```

### Patrón Strategy

`MotorFisico` es una interfaz con un solo método, `mover(...)`, que recibe los datos actuales y devuelve los nuevos. Cada objeto recibe su motor en el constructor y no sabe cuál es: la nave, los asteroides y los torpedos se mueven distinto **sin un solo `if` en `DinamicObject`**. Para cambiar cómo se mueve algo basta con cambiar el motor que se le da en `Main`.

Los motores **no guardan nada de ningún objeto** (todo lo que necesitan llega por parámetro), así que varios objetos pueden compartir el mismo: los 300 asteroides usan un único `MotorBasico`.

| Motor | Lo usa | Gravedad | Bordes |
|-------|--------|----------|--------|
| `MotorGravedad(…, true, planetas, 25)` | La nave | Sí | Da la vuelta |
| `MotorBasico(…, true)` | Los asteroides | No | Da la vuelta |
| `MotorBasico(…, false)` | Los torpedos | No | No: sigue fuera y el torpedo muere |

### `MotorBasico`: MRUA

```
dt     = segundos desde el paso anterior (como mucho 0,5)

accX   = empuje · cos(ángulo) + gravedadX(x, y)
accY   = empuje · sin(ángulo) + gravedadY(x, y)

vx1    = vx0 + accX · dt
vy1    = vy0 + accY · dt

x1     = x0 + (vx0 + vx1) / 2 · dt        (velocidad media del paso)
y1     = y0 + (vy0 + vy1) / 2 · dt

ángulo1 = ángulo0 + giro · dt
```

- **`dt` real.** Se mide con `System.nanoTime()`. Si el hilo se retrasa, el paso siguiente es más largo y el objeto recorre más distancia: la velocidad en pantalla no depende de lo rápido que gire el hilo. Si pasan más de 0,5 s, se recorta a 0,5 para que el objeto no dé un salto enorme.
- **Ángulos.** En grados: 0 mira a la derecha y crecen en el sentido de las agujas del reloj, porque en la pantalla la `y` crece hacia abajo. Por eso 90 mira hacia abajo y 270 hacia arriba.
- **Inercia.** Sin empuje ni gravedad, `acc = 0` y la velocidad no cambia. No hay rozamiento ni velocidad máxima.
- **Velocidad media.** Usar `(v0 + v1) / 2` en lugar de `v0` hace el cálculo exacto cuando la aceleración es constante durante el paso.
- **Bordes.** Si el motor da la vuelta, una `x` que se sale por la derecha pasa a 0 y una que se sale por la izquierda pasa al ancho del mundo (igual con la `y`). Si no da la vuelta, la deja fuera, y es `DinamicObject` quien lo detecta y marca `fueraDelMundo`.
- **Empuje y giro llegan por parámetro.** `integrar()` llama una sola vez por paso a `getEmpuje()` y `getGiro()`, porque la `Nave` los cambia desde otro hilo: así `accX` y `accY` usan siempre el mismo valor.
- **Reanudar.** `start()` pone el `timeStamp` a la hora actual, para que el primer paso tras una pausa no cuente todo el tiempo que estuvo parado.

### `MotorGravedad`: lo mismo, más los planetas

`MotorBasico` deja dos **métodos gancho**, `gravedadX(x, y)` y `gravedadY(x, y)`, que devuelven 0. `MotorGravedad` **hereda** de él y solo los sobrescribe; el resto del paso es el mismo. Cómo se calcula la atracción está en el apartado siguiente.

---

## El mundo, los planetas y la gravedad

El mundo mide **5000 × 5000 píxeles** (`config.Mundo`), mucho más que la pantalla. La vista enseña solo el trozo que rodea a la nave (ver [Cómo se pinta](#cómo-se-pinta)).

Los planetas están en `Mundo.crearPlanetas()`. Su gravedad es la **real** de cada planeta en m/s² multiplicada por `ESCALA_GRAVEDAD = 15`, así que la Tierra tira con 147 px/s² y el motor de la nave empuja con 200: cerca de la superficie de la Tierra la nave aún puede escapar, pero le cuesta.

| Id | Como | Esquina (x, y) | Tamaño | Gravedad en la superficie | Alcance |
|----|------|----------------|--------|---------------------------|---------|
| `Planeta` | Venus | (2425, 2425): en el centro | 150 | 8,87 × 15 = 133 px/s² | 900 px |
| `Tierra` | Tierra | (770, 970) | 260 | 9,81 × 15 = 147 px/s² | 1100 px |
| `Violeta` | Neptuno | (3810, 1310) | 180 | 11,15 × 15 = 167 px/s² | 800 px |
| `Rocoso` | Marte | (3350, 3850) | 100 | 3,72 × 15 = 56 px/s² | 600 px |

La misma lista la usan el modelo (para que el presentador se la pase a la vista) y el motor de la nave.

### Cómo atrae un planeta

Para cada planeta, `MotorGravedad` mide la distancia `d` del **centro de la nave** al **centro del planeta** y suma su tirón:

```
R       = radio del planeta (size / 2)
si d < alcance:
    fuerza = gravedad · (R / max(d, R))²      (en px/s²)
    acc   += fuerza · (dx, dy) / d             (hacia el centro del planeta)
```

- **Cae con el cuadrado de la distancia**, como la gravedad de verdad: a dos radios del centro tira la cuarta parte que en la superficie.
- **Dentro del planeta no sigue creciendo.** Con `max(d, R)`, a menos de un radio la fuerza se queda en la de la superficie; sin eso, cerca del centro sería enorme y lanzaría la nave.
- **Solo hasta su alcance.** Más lejos no tira nada, así que en medio del mapa la nave vuela libre.
- **Se suman todos**: si la nave está al alcance de dos planetas, la aceleración es la suma de los dos tirones.
- Solo atrae a la nave: los asteroides y los torpedos usan `MotorBasico`.

---

## Los choques

### El hilo de colisiones

`Modelo.iniciarColisiones()` arranca el hilo **`colisiones`** (daemon). Su `run()` llama a `modelo.comprobarColisiones()` y duerme 16 ms, sin parar.

Dos objetos chocan si la distancia entre sus centros es menor que la suma de sus radios: se tratan como **círculos** del tamaño de su cuadrado.

```java
DatosDinamicObject a = this.datos;     // cada uno se lee una sola vez
DatosDinamicObject b = otro.datos;
double dx = (a.posX() + size / 2.0) - (b.posX() + otro.size / 2.0);
double dy = (a.posY() + size / 2.0) - (b.posY() + otro.size / 2.0);
return Math.hypot(dx, dy) < size / 2.0 + otro.size / 2.0;
```

### La rejilla

Comparar cada torpedo y la nave con los 300 asteroides en cada pasada sería mucho trabajo para casi nada: la mayoría están lejos. `Rejilla` corta el mundo en **celdas de 200 × 200 px** (26 × 26 celdas), más grandes que cualquier asteroide:

1. `limpiar()` vacía las celdas y `anadir(m)` apunta cada asteroide en la celda donde cae su **centro**.
2. `cercanos(o)` devuelve los asteroides de la celda de `o` y de sus **8 vecinas** (las que existen, en los bordes del mapa).

Así cada torpedo solo se compara con los asteroides de un cuadrado de 600 × 600 px a su alrededor. Las celdas son una sola lista de listas: la celda (fila, columna) es la `fila · columnas + columna`.

### Qué pasa en cada pasada

```mermaid
flowchart TD
    A["Repartir los asteroides en la rejilla"] --> B["Cada torpedo contra sus cercanos"]
    B -->|"choca"| C["El torpedo muere y el asteroide reaparece lejos"]
    B --> D{"¿Protección activa? (menos de 3 s)"}
    C --> D
    D -->|"sí"| E["Todos los asteroides cercanos a la nave reaparecen lejos"]
    D -->|"no"| F{"¿La nave choca con uno?"}
    F -->|"sí"| G["Pierde una vida; si quedan, vuelve al centro, parada, con otra protección; si no, se para. El asteroide reaparece lejos"]
    F -->|"no"| H["Nada"]
```

- **Torpedo contra asteroide.** El torpedo se para (`stop()`) y el asteroide **no se destruye: se reutiliza**. `reutilizar(m)` busca al azar un punto del mundo que esté a **más de 1500 px de la nave** y lo manda allí, con la misma velocidad. Así siempre hay 300 asteroides y no se crean ni se pierden hilos.
- **Nave contra asteroide.** Resta una vida. Si quedan, la nave reaparece en el centro del mundo con velocidad 0 (conserva el ángulo) y empieza una **protección de 3 s**; si no, se llama a `stop()` y se queda parada. En los dos casos el asteroide se reutiliza.
- **Protección.** Mientras dura, la nave no choca, y cada asteroide que entra en su zona de la rejilla se manda lejos aunque no la toque. Así, al volver al centro, no tiene asteroides encima ni cerca.

### `reaparecer()`: un recado, no un cambio

El hilo de colisiones no puede escribir `datos` de un asteroide o de la nave: lo escribe su propio hilo en cada paso y uno de los dos cambios se perdería. Por eso `reaparecer(x, y, vx, vy)` solo deja el **recado** en un campo `volatile pendiente`. En su siguiente paso, el hilo del objeto lo ve, lo copia a `datos` y lo borra, en lugar de integrar. Es la misma idea que el empuje y el giro de la nave: **solo un hilo escribe `datos`**.

### Vidas, fin de partida y reinicio

- **Vidas.** `Modelo.vidas` (`volatile`) empieza en `VIDAS_INICIALES = 3` y baja una con cada choque de la nave. La comprobación de la nave solo se hace mientras `vidas > 0`, así que nunca queda en negativo.
- **Fin de partida.** Con 0 vidas la nave se para (`stop()`) y ya no se comprueba. No hay un estado "partida terminada" aparte: la vista lo deduce de `vidas <= 0` y pinta **GAME OVER**; el presentador, con la misma condición, ignora `disparar()` y dice que el motor está apagado (así no sale fuego aunque la tecla siga pulsada).
- **Reinicio.** La tecla **R** ejecuta el comando `Reiniciar`, que llama a `presenter.reiniciar()`. El presentador solo lo deja pasar si `getVidas() <= 0` (en mitad de la partida sería trampa) y llama a `model.reiniciar()`: devuelve las vidas a 3, hace reaparecer la nave en el centro con velocidad 0, empieza otra protección y vuelve a arrancar su hilo con `start()`. Los asteroides siguen donde estaban y no se reparten otra vez.
- **Protección.** `Modelo.estaProtegida()` dice si siguen los 3 s. Lo usa el propio modelo en cada pasada y, por el presentador, la vista para hacer parpadear la nave.

---

## Los disparos

Al pulsar Espacio, `Presenter.disparar()`:

1. **Cadencia.** Si no han pasado 0,25 s (`CADENCIA_DISPARO`) desde el último disparo, no hace nada. El último disparo empieza «hace 10 segundos», para que el primero salga siempre.
2. **Velocidad.** La del disparo (300 px/s) en la dirección de la nave, **más la velocidad de la nave**. Si la nave va rápido hacia delante, el torpedo va todavía más rápido.

   ```
   vx = 300 · cos(ángulo) + vxNave
   vy = 300 · sin(ángulo) + vyNave
   ```

3. **Punto de salida.** A 50 píxeles (`DISTANCIA_DISPARO`) del centro de la nave, hacia donde apunta, para que no aparezca encima de ella. Como los objetos se colocan por su esquina de arriba a la izquierda, se resta la mitad del tamaño del torpedo:

   ```
   centro = (xNave + 25, yNave + 25)
   salida = centro + 50 · (cos(ángulo), sin(ángulo))
   torpedo en (salida.x − 25, salida.y − 25), de 50 × 50
   ```

4. Llama a `model.crearTorpedo(...)`, que crea el `Torpedo` con el motor de torpedos, **lo arranca y después lo añade** a la lista. En ese orden, cuando entra en la lista ya está vivo y `getTorpedos()` no lo quita por error.

Un torpedo muere por tres motivos:

- **Se le acaba la vida** (2,5 s, `VIDA_TORPEDO`).
- **Sale del mundo**: su motor no da la vuelta y `haExpirado()` también mira `isFueraDelMundo()`.
- **Choca con un asteroide**: el hilo de colisiones llama a `stop()`.

En los dos primeros casos, `run()` comprueba `haExpirado()` después de cada paso y sale del bucle; en el tercero, `running` ya es `false`. `Modelo.getTorpedos()` quita de la lista los que ya no están vivos cada vez que alguien la pide.

Con estos valores puede haber como mucho unos 10 torpedos a la vez (2,5 s de vida ÷ 0,25 s de cadencia).

---

## El teclado

La `View` implementa `KeyListener` y lo registra en el lienzo, que es quien tiene el foco. Se usan `keyPressed` y `keyReleased`; `keyTyped` no sirve, porque las flechas no generan «tecla escrita».

### Patrón Command

La vista **no sabe qué hace cada tecla**. Cada acción del jugador es un objeto que implementa `Comando`, una interfaz con un solo método, `ejecutar()`. La vista tiene dos mapas, código de tecla → comando (uno para pulsar y otro para soltar), y solo busca y ejecuta:

```java
@Override
public void keyPressed(KeyEvent e) {
    Comando comando = pulsar.get(e.getKeyCode());
    if (comando != null) {      // una tecla sin comando no hace nada
        comando.ejecutar();
    }
}
```

`keyReleased` es igual, con el mapa de soltar. Los mapas los monta el `Presenter` en `start()` y se los pasa con `view.setComandos(pulsar, soltar)`. Dos teclas pueden apuntar al **mismo** comando (← y A comparten un `GirarIzquierda`):

| Tecla | Al pulsar | Al soltar |
|-------|-----------|-----------|
| ← / A | `GirarIzquierda`: apunta que está pulsada y `presenter.girarIzquierda()` (−180 °/s) | `SoltarIzquierda`: si → sigue pulsada, `girarDerecha()`; si no, `dejarGirar()` |
| → / D | `GirarDerecha`: apunta que está pulsada y `presenter.girarDerecha()` (+180 °/s) | `SoltarDerecha`: si ← sigue pulsada, `girarIzquierda()`; si no, `dejarGirar()` |
| ↑ / W | `EncenderMotor`: `presenter.encenderMotor()` (empuje 200 px/s²) | `ApagarMotor`: `presenter.apagarMotor()` (empuje 0) |
| Espacio | `Disparar`: `presenter.disparar()` | — |

Para el caso de mantener las dos flechas hace falta saber cuáles están pulsadas: sin eso, al soltar una la nave dejaría de girar aunque la otra siguiera pulsada. Antes eran dos `boolean` de la vista; ahora es un objeto **`EstadoGiro`** que el `Presenter` crea una vez y comparten los cuatro comandos de giro. Solo lo tocan los eventos de teclado (el EDT), así que no necesita `volatile`.

Qué se gana:

- **La vista no depende de las acciones del juego.** Cambiar una tecla, poner dos para la misma acción o añadir una nueva es tocar los mapas del `Presenter`, no `View`.
- **Cada acción está en su clase**, con su nombre: en lugar de un `switch` con lógica dentro de cada `case`.
- **Los comandos solo llaman al presentador**: la vista sigue sin hablar con el modelo.

`DejarGirar` también existe como comando, pero ahora mismo no está en ningún mapa: al soltar una flecha decide `SoltarIzquierda` o `SoltarDerecha`.

El presentador no guarda el giro ni el empuje: se los pasa a la nave con `girar(gradosPorSegundo)` y `empujar(empuje)`, que solo guardan la orden en un campo `volatile`. El hilo de la nave la aplica en su siguiente paso.

---

## Cómo se pinta

Cada 16 ms, el hilo `videojuego-view`:

1. Pide al presentador los DTO de los **planetas**, de los **torpedos**, de los **asteroides** y de la **nave**, en ese orden: lo último que se pinta queda encima, así que los planetas quedan al fondo y la nave por encima de todo.
2. Con cada DTO crea un `Sprite`: busca la imagen por su id (`hojas.get(idImagen).getFrame(0)`) y le añade la posición, el ángulo y el tamaño.
3. Coloca la **cámara** con una **zona muerta**. La cámara es la esquina del trozo de mundo que se ve y la `View` se **acuerda** de dónde estaba (`camaraX`, `camaraY`). Solo la mueve si la nave se mete en el margen, que es un cuarto del lienzo (`margenX = anchoLienzo / 4`):

   ```java
   margenX = anchoLienzo / 4;
   if (nave.x < camaraX + margenX)                          // se pasa por la izquierda
       camaraX = nave.x − margenX;                          // la nave queda justo en el margen
   if (nave.x + nave.size > camaraX + anchoLienzo − margenX) // se pasa por la derecha
       camaraX = nave.x + nave.size − anchoLienzo + margenX;
   camaraX = max(0, min(camaraX, anchoMundo − anchoLienzo)); // sin enseñar lo que hay fuera
   ```

   Lo mismo con la Y. Así la nave se mueve libre por el centro y no da la sensación de estar siempre en medio. Dos casos la **recentran** (la nave en el centro de la pantalla): el primer fotograma y cualquier **salto de la nave** de más de `SALTO_NAVE = 200` px entre dos fotogramas, que solo pasa al reaparecer tras un choque (o al dar la vuelta por un borde del mundo). Cerca de un borde del mapa la cámara se para y es la nave la que se acerca al borde de la pantalla.
4. Si el motor está encendido, añade la llama **antes** que la nave (ver [Fuego de la cola](#fuego-de-la-cola)).
5. La **nave** solo se añade a la lista si toca verla. Mientras `presenter.naveProtegida()` es `true` parpadea: se ve cuando `(System.currentTimeMillis() / 150) % 2 == 0`, es decir, alterna cada 150 ms. La llama no parpadea.
6. Le pasa la cámara, las vidas y la lista de `Sprite` al `ViewPanel`, que pide un repintado.

`ViewPanel.paint()` pinta con **doble buffer**: todo en una imagen en memoria y volcado a la pantalla de una vez.

1. Fondo negro y `translate(−camaraX, −camaraY)`: desde ahí todo se pinta en **coordenadas del mundo**, y el pincel ya resta la cámara.
2. El **fondo de estrellas** (`res/Fondo.png`, 1024 × 1024) en baldosas, pero solo las que se ven: empieza en la baldosa donde cae la esquina de la cámara (`camaraX − camaraX % 1024`) y sigue hasta cubrir el lienzo.
3. Cada sprite, girado alrededor de su centro:

```java
AffineTransform original = g2.getTransform();          // guarda cómo estaba el pincel
g2.rotate(Math.toRadians(angulo), x + size / 2.0, y + size / 2.0);   // gira alrededor del centro
g2.drawImage(imagen, x, y, size, size, null);          // pinta escalado a size × size
g2.setTransform(original);                             // lo deja como estaba
```

Se gira **el pincel**, no la imagen: todo lo que se dibuje después sale girado, por eso hay que guardar la transformación antes y restaurarla después de cada sprite. Lo que cae fuera del lienzo también se manda a pintar, pero Java2D lo descarta.
4. El **contador de vidas**. Antes se deshace la cámara con `translate(camaraX, camaraY)`, para que el texto quede fijo en la pantalla y no en el mundo: `"Vidas: N"` arriba a la izquierda. Si `vidas <= 0` también se pinta **GAME OVER** en grande, centrado con `getFontMetrics().stringWidth(...)`.

### Fuego de la cola

El modelo solo sabe si el motor está encendido; cómo se ve es cosa de la vista. `Llama` dibuja al arrancar 6 frames de 64 × 64 con `Graphics2D` (tres gotas tumbadas: naranja, amarilla y casi blanca) con la base en el borde derecho, y cada frame tiene la llama de un largo distinto. Si `presenter.motorEncendido()` es `true`, `View` añade un `Sprite` con la llama:

- tamaño: el de la nave;
- centro: a 0,7 tamaños de nave por detrás del centro de la nave, en sentido contrario al ángulo (`centro − 0,7 · size · (cos, sin)`);
- ángulo: el de la nave, así `ViewPanel` la gira con ella y sale siempre por la cola;
- frame: cambia cada 3 vueltas del hilo (unos 50 ms), y al alternar largos parece que tiembla.

---

## Hilos y sincronización

| Hilo | Dónde se crea | Qué hace | Cuántos |
|------|---------------|----------|---------|
| **`dinamic-object`** | `DinamicObject.start()` | Aplica el recado de `reaparecer()` o hace `datos = integrar(datos)`, comprueba `haExpirado()` y duerme 16 ms | 1 por objeto: la nave, 300 asteroides y hasta unos 10 torpedos |
| **`colisiones`** | `Modelo.iniciarColisiones()` | `comprobarColisiones()` y duerme 16 ms | 1 |
| **`videojuego-view`** | `View.start()` | Pide los DTO, coloca la cámara, crea los `Sprite` y se los pasa al lienzo. Duerme 16 ms | 1 |
| **EDT** (Swing) | Swing | Ejecuta `Main`, el teclado (`keyPressed`, `keyReleased` y los comandos) y `ViewPanel.paint()` | 1 |

`videojuego-view` y `colisiones` son **daemon**. Los hilos de los objetos no lo son, pero la ventana usa `EXIT_ON_CLOSE`, que termina la JVM con todos sus hilos al cerrarla.

Cómo se evita que un hilo lea datos a medio escribir:

- **`DatosDinamicObject` inmutable + referencia `volatile`**
  - Solo el hilo del objeto escribe `datos`, y siempre con un objeto nuevo y completo. Los demás hilos leen la referencia y ven un estado entero, nunca posiciones de un paso y velocidades de otro.
  - `chocaCon()` lee `datos` de cada objeto **una sola vez**, para no mezclar la `x` de un paso con la `y` del siguiente.
- **`volatile pendiente` en `DinamicObject`**
  - Lo escribe el hilo de colisiones con `reaparecer()` y lo lee y borra el hilo del objeto. Así `datos` sigue teniendo un único escritor.
- **`volatile` en `Nave.giro` y `Nave.empuje`**
  - Los escribe el EDT (al pulsar una tecla) y los lee el hilo de la nave. Van aparte de `datos` por la misma razón.
- **`volatile` en `DinamicObject.running`**
  - Lo cambian `stop()` (desde el EDT o desde el hilo de colisiones) o el propio hilo al expirar, y lo leen `run()` y `estaVivo()`.
- **`CopyOnWriteArrayList` para los torpedos**
  - Se añaden desde el EDT (al disparar) mientras `videojuego-view` y `colisiones` recorren la lista 60 veces por segundo. Con un `ArrayList` saltaría `ConcurrentModificationException`.
  - En una `CopyOnWriteArrayList`, el `for` recorre una copia: por eso `getTorpedos()` puede quitar los muertos mientras la recorre.
- **Los asteroides y los planetas no cambian en marcha**
  - Sus listas son `ArrayList` normales: se crean antes de arrancar los hilos y después no se añade ni se quita nada (un asteroide alcanzado se reutiliza, no se borra).
- **La rejilla solo la usa el hilo de colisiones**, así que no necesita sincronización.
- **`volatile` en `Modelo.vidas` y `Modelo.inicioProteccion`**
  - Los escribe el hilo de colisiones (al chocar la nave) o el EDT (al pulsar R), y los leen `videojuego-view` y el EDT a través del presentador (contador, parpadeo, `disparar()`).
- **`volatile` en `ViewPanel.sprites`, `camaraX`, `camaraY` y `vidas`**
  - Los escribe `videojuego-view` y los lee el EDT en `paint()`, que copia la lista a una variable local al empezar.
- **`Presenter.ultimoDisparo` sin `volatile`**
  - Solo lo usa el EDT (desde `disparar()`), así que no lo comparte con ningún otro hilo.

---

## Referencia de clases

### `Main`
Punto de entrada. Dentro de `SwingUtilities.invokeLater`: pide el `Catalogo` a `Recursos`, mide el lienzo (pantalla menos `MARGEN = 58` de alto), pide los planetas a `Mundo`, crea los tres motores, `Modelo`, `View` y `Presenter(model, view)`, y llama a `presenter.start()`.

### Paquete `config`

#### `Mundo`
`ANCHO = ALTO = 5000`, `ESCALA_GRAVEDAD = 15` (privada) y `crearPlanetas()`, que devuelve una lista nueva con los cuatro planetas (ver [El mundo](#el-mundo-los-planetas-y-la-gravedad)).

#### `Recursos`
`NUM_VARIANTES_METEORITO = 9` y `crearCatalogo()`, que registra las 16 imágenes (ver [Estructura](#estructura-del-proyecto)). El presentador usa `NUM_VARIANTES_METEORITO` para elegir la imagen de cada asteroide.

### Paquete `assets`
`Catalogo` y `HojaInfo` son idénticos a los de las [animaciones con sprites](https://github.com/alexddios/vj01-sprite-animations/blob/main/docs/T2%20-%20VJ01%20-%20Animaciones%20con%20sprites.md#paquete-assets).

### Paquete `model`

#### `IModel`
| Método | Descripción |
|--------|-------------|
| `void crearNave(vx, vy, angle, size)` | Crea la nave del jugador en el centro del mundo. Empieza sin empuje y sin girar. |
| `Nave getNave()` | La nave del jugador (`null` si aún no se ha creado). |
| `List<Planeta> getPlanetas()` | Los planetas del mapa. |
| `void crearMeteorito(id, x, y, vx, vy, size, giro)` | Crea un asteroide que vuela solo y gira, y lo añade a la lista. |
| `List<DinamicObject> getMeteoritos()` | Los asteroides, en orden de creación. |
| `void crearTorpedo(id, x, y, vx, vy, angle, size, vida)` | Crea un torpedo, lo arranca y lo añade a la lista. |
| `List<DinamicObject> getTorpedos()` | Los torpedos en vuelo (antes quita los que han muerto). |
| `void iniciarColisiones()` | Arranca el hilo de colisiones y la primera protección de 3 s. |
| `int getVidas()` | Vidas que le quedan al jugador. |
| `boolean estaProtegida()` | `true` mientras dura la protección de la nave. |
| `void reiniciar()` | Partida nueva: 3 vidas, nave al centro con protección y su hilo en marcha. |

#### `Modelo` (implementa `IModel`)
- Recibe el tamaño del mundo, los planetas y los tres motores, y le da a cada objeto que crea el suyo.
- `torpedos` es una `CopyOnWriteArrayList`; `meteoritos`, un `ArrayList`.
- `comprobarColisiones()` (público, lo llama `Colisiones`): una pasada (ver [Los choques](#los-choques)).
- `reutilizar(m)` (privado): manda el asteroide a un punto al azar a más de `DISTANCIA_MINIMA = 1500` px de la nave.
- `PROTECCION` = 3 s en nanosegundos; `inicioProteccion` (`volatile`) guarda cuándo empezó la última.
- `VIDAS_INICIALES` = 3 y `vidas` (`volatile`): ver [Vidas, fin de partida y reinicio](#vidas-fin-de-partida-y-reinicio).

#### Paquete `model.objetos`

##### `DinamicObject` (abstracta, implementa `Runnable`)
| Miembro | Descripción |
|---------|-------------|
| `MS` = 16 | Milisegundos entre pasos (≈ 60 por segundo). |
| `DT_MAX` = 0,5 | Máximo `dt` de un paso, en segundos. |
| `NANOS_POR_SEGUNDO` | 1 000 000 000. `protected`: lo usa `Torpedo`. |
| `idImagen`, `size` | Id de su imagen en el catálogo y lado del cuadrado que ocupa. |
| `datos` (`volatile`) | Su estado físico (`DatosDinamicObject`). |
| `pendiente` (`volatile`) | Recado de `reaparecer()` sin aplicar (`null` si no hay). |
| `running` (`volatile`) | `true` mientras su hilo está en marcha. |
| `motor` | Su `MotorFisico`. |
| `fueraDelMundo` (`volatile`) | `true` desde que sale del mundo (solo le pasa a quien no da la vuelta). |
| `start()` | Si no está en marcha, reinicia el reloj y lanza el hilo `dinamic-object`. |
| `stop()` | `running = false`. El objeto se queda donde está. |
| `run()` | Mientras `running`: aplica el recado o `integrar()`, comprueba `haExpirado()` y duerme `MS`. |
| `integrar(d)` (privado) | Calcula `dt`, llama a `motor.mover(...)` y mira si ha salido del mundo. |
| `reaparecer(x, y)`, `reaparecer(x, y, vx, vy)` | Deja el recado de aparecer en otro sitio. La corta conserva la velocidad. |
| `chocaCon(otro)` | `true` si los dos círculos se tocan. |
| `getX()`, `getY()`, `getAngle()`, `getSpeedX()`, `getSpeedY()`, `getSize()`, `getIdImagen()` | Getters. |
| `estaVivo()`, `isFueraDelMundo()` | Estado del hilo y de los bordes. |
| `getEmpuje()`, `getGiro()` (`protected`) | Ganchos: 0 por defecto. |
| `haExpirado()` | Gancho: `false` por defecto. |

##### `Nave` (extiende `DinamicObject`)
- `girar(gradosPorSegundo)` y `empujar(empuje)` guardan la orden en los campos `volatile` `giro` y `empuje`. Se llaman desde el EDT.
- Sobrescribe `getEmpuje()` y `getGiro()` para devolverlos. `motorEncendido()` es `empuje > 0`.

##### `Torpedo` (extiende `DinamicObject`)
- Guarda su `vida` en segundos (0 = no expira) y la hora a la que se creó (`inicio`).
- Sobrescribe `haExpirado()`: `true` cuando han pasado `vida` segundos o cuando ha salido del mundo.

##### `Meteorito` (extiende `DinamicObject`)
- Recibe su `giro` (°/s) y lo devuelve en `getGiro()`.
- Su ángulo inicial es el de su velocidad (`atan2(vy, vx)`).

##### `Planeta`
`record Planeta(String idImagen, double x, double y, int size, double gravedad, double alcance)`. `(x, y)` es la esquina de arriba a la izquierda; la gravedad va en px/s² y el alcance en píxeles desde el centro.

##### `DatosDinamicObject`
`record` con `timeStamp`, `posX`, `posY`, `speedX`, `speedY`, `accX`, `accY` y `angle`. Ver [Los objetos del juego](#los-objetos-del-juego).

#### Paquete `model.motor`

| Clase | Descripción |
|-------|-------------|
| `MotorFisico` | Interfaz: `DatosDinamicObject mover(DatosDinamicObject d, long ahora, double dt, double empuje, double giro)`. |
| `MotorBasico` | MRUA, giro y bordes. Recibe el tamaño del mundo y `daLaVuelta`. Ganchos `protected` `gravedadX(x, y)` y `gravedadY(x, y)`, que devuelven 0. |
| `MotorGravedad` | Extiende `MotorBasico`. Recibe además los planetas y el `radio` del objeto (medio lado, para medir desde su centro), y sobrescribe los dos ganchos sumando el tirón de cada planeta. |

#### Paquete `model.colisiones`

| Clase | Descripción |
|-------|-------------|
| `Colisiones` | `Runnable`: llama a `modelo.comprobarColisiones()` cada 16 ms. Termina si lo interrumpen. |
| `Rejilla` | `LADO = 200`. `limpiar()`, `anadir(objeto)` y `cercanos(objeto)`: los de su celda y las 8 vecinas. |

### Paquete `presenter`

#### `IPresenter`
| Método | Descripción |
|--------|-------------|
| `void start()` | Crea los objetos, muestra la ventana y los pone en marcha. |
| `List<DinamicObjectDTO> getPlanetas()` | Imagen, posición y tamaño de cada planeta (ángulo 0). |
| `DinamicObjectDTO getNave()` | Imagen, posición, ángulo y tamaño de la nave. |
| `List<DinamicObjectDTO> getMeteoritos()`, `getTorpedos()` | Lo mismo para cada asteroide y cada torpedo. |
| `girarIzquierda()`, `girarDerecha()`, `dejarGirar()` | Órdenes de giro (←, →, al soltar). |
| `encenderMotor()`, `apagarMotor()` | Órdenes del motor (↑ pulsada y soltada). |
| `boolean motorEncendido()` | Si el motor está encendido (siempre `false` sin vidas); la vista lo pide en cada repintado para pintar el fuego de la cola. |
| `void disparar()` | Tecla Espacio. No hace nada sin vidas. |
| `int getVidas()` | Vidas que quedan; la vista lo pide en cada repintado. |
| `boolean naveProtegida()` | Si la nave está protegida; la vista la hace parpadear. |
| `void reiniciar()` | Tecla R. Solo funciona sin vidas. |

#### `Presenter` (implementa `IPresenter`)
- Recibe el modelo y la vista en el constructor: no los crea.
- `start()`: comandos y mapas → `view.setComandos(...)` → `view.setPresenter(this)` → `crearNave(...)` → 300 `crearMeteorito(...)` al azar → `view.start()` → `play()`.
- `play()` (privado): arranca la nave y los asteroides, y después `model.iniciarColisiones()`.
- Las órdenes de giro y motor llaman a `girar()` y `empujar()` de la nave con los valores de `Constantes`.
- `disparar()`: ver [Los disparos](#los-disparos).
- `getPlanetas()`, `getNave()`, `getMeteoritos()` y `getTorpedos()` convierten lo del modelo en `DinamicObjectDTO` (la posición se pasa a `int`).

#### Paquete `presenter.comandos`

| Clase | Qué hace al ejecutarse |
|-------|------------------------|
| `Comando` | Interfaz: `void ejecutar()`. |
| `EncenderMotor`, `ApagarMotor`, `Disparar`, `DejarGirar`, `Reiniciar` | Llaman al método del presentador con el mismo nombre. |
| `GirarIzquierda`, `GirarDerecha` | Llaman a `girarIzquierda()` / `girarDerecha()` y apuntan en `EstadoGiro` que esa flecha está pulsada. |
| `SoltarIzquierda`, `SoltarDerecha` | Quitan la marca en `EstadoGiro` y giran hacia la otra flecha si sigue pulsada, o llaman a `dejarGirar()`. |
| `EstadoGiro` | Dos `boolean` con getters y setters: qué flechas de giro están pulsadas. |

Todos reciben el `IPresenter` en el constructor: no conocen la clase `Presenter` ni el modelo.

#### `Constantes`
Clase `final` con constructor privado que reúne los valores de la nave, del torpedo y de los asteroides (ver [Parámetros](#parámetros)).

#### `DinamicObjectDTO`
`record DinamicObjectDTO(String idImagen, int x, int y, double angle, int size)`: lo que la vista necesita para pintar un objeto o un planeta.

### Paquete `view`

#### `IView`
| Método | Descripción |
|--------|-------------|
| `void setPresenter(IPresenter)` | Inyecta el presentador. |
| `void start()` | Muestra la ventana y arranca el hilo de repintado. |
| `void setComandos(Map<Integer, Comando> pulsar, Map<Integer, Comando> soltar)` | Inyecta los mapas tecla → comando del teclado. |

#### `View` (implementa `IView`, `Runnable`, `KeyListener`)
- El constructor recibe el `Catalogo`, el tamaño del lienzo y el del mundo. Crea una `SpriteSheet` por id, le pasa al lienzo la imagen `Fondo` y monta un `JFrame` ("Videojuego", `EXIT_ON_CLOSE`).
- `setPresenter()` guarda el presentador y registra la vista como `KeyListener` del lienzo.
- `start()`: `pack()`, ventana maximizada, `setVisible(true)`, foco al lienzo y lanza el hilo daemon `videojuego-view`.
- `run()`: planetas → torpedos → asteroides → cámara con zona muerta → (llama) → nave (parpadea si está protegida), y `setVidas(...)` y `setSprites(...)`; duerme `FRAME_MS = 16` ms.
- `keyPressed()` y `keyReleased()`: buscan el comando de la tecla y lo ejecutan (ver [El teclado](#el-teclado)).

#### `ViewPanel` (extiende `Canvas`)
- `setCamara(x, y)`, `setVidas(n)` y `setFondo(imagen)`.
- `setSprites(List<Sprite>)` guarda la lista (campo `volatile`) y llama a `repaint()`.
- `paint(Graphics)`: doble buffer, cámara, fondo en baldosas y cada sprite girado alrededor de su centro y, encima, el contador de vidas y el cartel GAME OVER (ver [Cómo se pinta](#cómo-se-pinta)).
- `update(Graphics)` llama directamente a `paint()` para evitar el parpadeo.

#### Paquete `view.sprites`
- **`SpriteSheet`**: idéntica a la de las [animaciones con sprites](https://github.com/alexddios/vj01-sprite-animations/blob/main/docs/T2%20-%20VJ01%20-%20Animaciones%20con%20sprites.md#spritesheet). Aquí todas las imágenes tienen un solo frame, así que siempre se pide `getFrame(0)`.
- **`Sprite`**: `record Sprite(BufferedImage imagen, int dinamicObjectX, int dinamicObjectY, double dinamicObjectAngulo, int dinamicObjectSize)`. Es de la vista porque lleva la imagen ya cargada.
- **`Llama`**: los 6 frames del fuego, dibujados al crearse (ver [Fuego de la cola](#fuego-de-la-cola)).

---

## Parámetros

En `Constantes` (se cambian desde un solo sitio):

| Constante | Valor | Qué es |
|-----------|-------|--------|
| `VX`, `VY` | 0, 0 | Velocidad inicial de la nave, en px/s. |
| `ANGULO` | 270 | Ángulo inicial de la nave, en grados (mirando hacia arriba). |
| `THRUST` | 200 | Empuje del motor, en px/s². |
| `GIRO` | 180 | Velocidad de giro, en °/s (una vuelta entera en 2 s). |
| `SIZE` | 50 | Lado de la nave en pantalla, en px. |
| `SIZE_TORPEDO` | 50 | Lado del torpedo en pantalla, en px. |
| `VELOCIDAD_DISPARO` | 300 | Velocidad del torpedo respecto a la nave, en px/s. |
| `DISTANCIA_DISPARO` | 50 (`SIZE`) | Distancia del centro de la nave a la que nace el torpedo, en px. |
| `VIDA_TORPEDO` | 2,5 | Segundos que vive un torpedo. |
| `CADENCIA_DISPARO` | 0,25 | Segundos mínimos entre dos disparos. |
| `NUM_METEORITOS` | 300 | Asteroides en el mundo (cada uno con su hilo). |

En `config`:

| Parámetro | Dónde | Valor |
|-----------|-------|-------|
| `ANCHO`, `ALTO` | `Mundo` | 5000 × 5000 px |
| `ESCALA_GRAVEDAD` | `Mundo` | 15 px/s² por cada m/s² |
| Los planetas | `Mundo.crearPlanetas()` | Ver [El mundo](#el-mundo-los-planetas-y-la-gravedad) |
| `NUM_VARIANTES_METEORITO` | `Recursos` | 9 imágenes de asteroide |

Fijos en otras clases:

| Parámetro | Dónde | Valor |
|-----------|-------|-------|
| `MARGEN` | `Main` | 58 px que se restan al alto de la pantalla |
| `MS` | `DinamicObject` | 16 ms entre pasos de física |
| `DT_MAX` | `DinamicObject` | 0,5 s |
| `PROTECCION` | `Modelo` | 3 s tras arrancar, tras cada choque de la nave y tras reiniciar |
| `VIDAS_INICIALES` | `Modelo` | 3 vidas |
| `SALTO_NAVE` | `View` | 200 px: si la nave se mueve más entre dos fotogramas, la cámara se recentra |
| Margen de la zona muerta | `View.run()` | Un cuarto del lienzo (`getWidth() / 4`, `getHeight() / 4`) |
| Parpadeo | `View.run()` | Cambia cada 150 ms mientras la nave está protegida |
| `DISTANCIA_MINIMA` | `Modelo` | 1500 px de la nave como mínimo al reaparecer un asteroide |
| `LADO` | `Rejilla` | Celdas de 200 px |
| Pausa del hilo de colisiones | `Colisiones` | 16 ms |
| `FRAME_MS` | `View` | 16 ms entre repintados |
| Asteroides al azar | `Presenter.start()` | Velocidad de −80 a 80 px/s por eje, tamaño de 30 a 120 px, giro de −180 a 180 °/s |

---

## Limitaciones conocidas

Además de lo pendiente en [Estado del desarrollo](#estado-del-desarrollo):

- **301 hilos o más.** Cada asteroide tiene su propio hilo y cada torpedo crea uno nuevo. Funciona, pero es mucho trabajo para el sistema: un único hilo de física que moviera todos los objetos en cada paso (como hace ya el de colisiones con los choques) escalaría mejor.
- **Los planetas se atraviesan.** La nave cae hacia el centro del planeta, lo cruza y sale por el otro lado. Dentro, la gravedad no sigue creciendo, pero la nave puede quedarse oscilando de un lado a otro.
- **La gravedad se corta de golpe en el alcance.** Justo antes del alcance aún tira un poco (en Venus, menos de 1 px/s²) y justo después nada. Es tan poco que no se nota, pero no es continua.
- **Los bordes miran la esquina, no el centro.** Un objeto que sale por la derecha desaparece de golpe cuando su esquina de arriba a la izquierda cruza el borde y reaparece entero por la izquierda.
- **Los choques no ven el otro lado del borde.** La rejilla no da la vuelta: un torpedo en el borde derecho no encuentra un asteroide pegado al borde izquierdo, aunque, como el mundo da la vuelta, estén tocándose. Con un mundo de 5000 px casi nunca pasa.
- **Choques entre pasos.** El hilo de colisiones mira cada 16 ms. Un objeto muy rápido podría pasar a través de un asteroide pequeño entre dos pasadas, aunque a las velocidades del juego (cientos de px/s, unos 5 px por pasada) no ocurre.
- **Los getters leen `datos` varias veces.** `Presenter.getNave()` llama a `getX()`, `getY()` y `getAngle()` por separado, y cada uno lee el campo `volatile` otra vez: la `x` y la `y` pueden ser de pasos distintos. La diferencia es de un paso (16 ms) y no se nota. `chocaCon()` ya lo evita leyendo `datos` una sola vez.
- **El fin de partida no es un estado.** La vista y el presentador lo deducen de `vidas <= 0`. Con más cosas que cambiar al acabar (puntuación, menú) sería mejor un estado explícito, por ejemplo con el patrón **State**.
- **No hay velocidad máxima ni rozamiento.** Manteniendo ↑, la nave acelera sin límite.
- **Cuidado al añadir una pausa.** Llamar a `stop()` y enseguida a `start()` puede dejar **dos hilos** moviendo el mismo objeto. Con el reinicio (**R**) sí se hace con la nave, pero solo después de un buen rato parada (el jugador tarda mucho más de 16 ms en pulsar la tecla), así que su hilo ya ha terminado. Si se añade una tecla de pausa, que sí podría pulsarse al instante, habrá que guardar el `Thread` y esperar a que termine (`interrupt()` + `join()`).
- **El margen de la pantalla está medido a mano** (58 px) para un escritorio concreto. En otro sistema el lienzo puede medir algo distinto. La cámara usa el tamaño real del lienzo, así que solo cambia cuánto se ve.
