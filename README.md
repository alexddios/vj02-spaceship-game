# Videojuego de naves (en desarrollo)

Juego de naves en Java Swing con arquitectura **MVP**. La nave gira, empuja y sigue por inercia por un mundo de 5000 × 5000 píxeles, con la cámara siguiéndola. Dispara torpedos contra 300 asteroides, y cuatro planetas la atraen con su gravedad. Si un asteroide la toca, vuelve al centro con 3 segundos de protección.

Cada objeto tiene su propio hilo y se mueve con física **MRUA** según el tiempo real que pasa entre pasos. Las cuentas las hace un **motor físico** intercambiable (patrón **Strategy**), y otro hilo busca los choques con una **rejilla** de cuadrantes.

Práctica de *Introducción a los videojuegos* (2º DAM). **No está terminado**: faltan la puntuación, las vidas y el final de partida.

## Controles

| Tecla | Acción |
|---|---|
| ← / A, → / D | Girar |
| ↑ / W | Motor: sale fuego por la cola (al soltar, la nave sigue por inercia) |
| Espacio | Disparar (máximo 4 por segundo) |

## Ejecutarlo

Necesita **JDK 17** o superior (el proyecto de IntelliJ está configurado con `openjdk-26`).

- **IntelliJ IDEA**: File → Open, elegir esta carpeta y ejecutar la configuración **Videojuego**.
- **Terminal**, desde esta carpeta:
  ```bash
  javac -encoding UTF-8 -d out $(find src -name '*.java')
  java -cp out Main
  ```

Las imágenes se cargan con rutas relativas (`res/...`), así que hay que ejecutarlo **desde esta carpeta**. La ventana se abre maximizada.

## Estructura

| Paquete | Qué contiene |
|---|---|
| `assets` | `Catalogo` y `HojaInfo`: qué imágenes hay. Solo datos |
| `config` | `Mundo` (tamaño del mapa y los cuatro planetas) y `Recursos` (qué imágenes hay) |
| `model` | `Modelo`: los objetos y los choques |
| `model.objetos` | `DinamicObject` (clase abstracta con el hilo) y sus subclases `Nave`, `Torpedo` y `Meteorito`; `Planeta` y `DatosDinamicObject` (estado físico inmutable) |
| `model.motor` | Patrón **Strategy**: `MotorFisico`, `MotorBasico` (MRUA y bordes) y `MotorGravedad` (además, la atracción de los planetas) |
| `model.colisiones` | `Colisiones` (hilo que comprueba los choques) y `Rejilla` (el mapa en celdas, para comparar solo con los vecinos) |
| `presenter` | `Presenter` (crea la nave y los asteroides, monta los comandos del teclado y calcula los disparos), `Constantes` y `DinamicObjectDTO` |
| `presenter.comandos` | Patrón **Command**: `Comando` y una clase por acción (`EncenderMotor`, `Disparar`, `GirarIzquierda`, `SoltarIzquierda`…), más `EstadoGiro` |
| `view` | `View` (ventana, hilo de repintado, cámara y teclado: busca el comando de cada tecla y lo ejecuta) y `ViewPanel` (lienzo con doble buffer: fondo en baldosas y cada objeto girado) |
| `view.sprites` | `SpriteSheet`, `Sprite` y `Llama` (el fuego del motor) |
| `res` | Las imágenes en PNG |

## Documentación

La documentación completa (estado del desarrollo, física, gravedad, choques, disparos, hilos, referencia de clases y limitaciones conocidas) está en [`docs/T2 - VJ02 - Videojuego de naves.md`](docs/T2%20-%20VJ02%20-%20Videojuego%20de%20naves.md).

Se puede jugar en el navegador en [alexddios.github.io/proyectos/videojuego](https://alexddios.github.io/proyectos/videojuego).

## Licencia

Código bajo licencia [MIT](LICENSE) © 2026 Álex De Dios.
