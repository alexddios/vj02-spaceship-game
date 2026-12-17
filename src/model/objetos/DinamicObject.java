package model.objetos;

import model.motor.MotorFisico;

/**
 * Objeto que se mueve por el mundo (clase base de Nave, Torpedo y Meteorito): el id de su imagen en el Catalogo (ej. "Nave") y su estado físico (DatosDinamicObject).
 * Con su propio hilo, cada MS milisegundos calcula cuánto tiempo (dt) ha pasado y mueve el objeto
 * con el MotorFisico que recibe, como BasicPhysicsEngine de MVCGameEngine. Así la velocidad va en píxeles por segundo
 * y no depende de lo rápido que gire el hilo.
 * Cómo se mueve (inercia, gravedad, bordes) lo decide el motor.
 * El empuje y el giro los da getEmpuje() y getGiro(): aquí valen 0; Nave los sobrescribe y Meteorito sobrescribe el giro.
 */
public abstract class DinamicObject implements Runnable {
    private static final int MS = 16;                  // ~60 pasos por segundo
    private static final double DT_MAX = 0.5;          // segundos; si pasa más, se recorta (como en el motor del profesor)
    protected static final double NANOS_POR_SEGUNDO = 1_000_000_000.0;

    private final int size;          // lado del cuadrado que ocupa el objeto, en píxeles (como size en PhysicsValuesDTO)
    private final String idImagen;   // id de la hoja en el Catalogo: el modelo no tiene la imagen, solo su id
    // volatile: lo escribe el hilo del objeto y lo lee el hilo de la vista (a través del presenter)
    private volatile DatosDinamicObject datos;
    // volatile: lo cambia stop() desde otro hilo y lo lee el bucle de run()
    private volatile boolean running;

    // volatile: lo pone a true integrar() (hilo del objeto) y lo lee haExpirado() / la vista a través del modelo
    private volatile boolean fueraDelMundo = false;
    private final MotorFisico motor;


    private final int anchoMundo;
    private final int altoMundo;

    // "Recado" de reaparecer(): posición nueva sin aplicar (null si no hay). Así a "datos" solo le escribe su propio hilo.
    private volatile DatosDinamicObject pendiente;

    /**
     * Pide que el objeto aparezca en (x, y), conservando velocidad y ángulo. Se llama desde otro hilo
     * (el de colisiones): solo deja el recado y lo aplica el hilo del objeto en su siguiente paso.
     */
    // Versión corta: "usa la velocidad que ya llevabas"
    public void reaparecer(double x, double y) {
        reaparecer(x, y, datos.speedX(), datos.speedY());
    }

    // Versión larga: hace el trabajo de verdad
    public void reaparecer(double x, double y, double vx, double vy) {
        pendiente = new DatosDinamicObject(System.nanoTime(), x, y, vx, vy, 0, 0, datos.angle());
    }

    /**
     * @param x,y   posición inicial en píxeles
     * @param vx,vy velocidad inicial en píxeles por segundo
     * @param angle ángulo inicial en grados
     * @param size  lado del cuadrado que ocupa el objeto, en píxeles
     * El motor empieza apagado y no gira: lo cambian empujar() y girar().
     */
    public DinamicObject(String idImagen, double x, double y, double vx, double vy, double angle, int size, int anchoMundo, int altoMundo, MotorFisico motor) {
        this.size = size;
        this.idImagen = idImagen;
        this.datos = new DatosDinamicObject(System.nanoTime(), x, y, vx, vy, 0, 0, angle);   // accX y accY empiezan en 0: se calculan en cada paso
        this.anchoMundo = anchoMundo;
        this.altoMundo = altoMundo;
        this.running = false;
        this.motor = motor;
    }

    /** Arranca el hilo. Si ya está en marcha no hace nada (evita crear dos hilos). */
    public void start() {
        if (!running) {
            running = true;
            // El reloj empieza ahora: si estuvo parado, el dt del primer paso no cuenta todo el tiempo de la pausa
            DatosDinamicObject d = datos;
            datos = new DatosDinamicObject(System.nanoTime(), d.posX(), d.posY(), d.speedX(), d.speedY(), d.accX(), d.accY(),d.angle());
            new Thread(this, "dinamic-object").start();
        }
    }

    /** Para el hilo; el objeto se queda donde está; start() lo reanuda. */
    public void stop() {
        running = false;
    }

    @Override
    public void run() {
        while (running) {
            if (pendiente != null){
                datos = pendiente;
                pendiente = null;
            }else {
                datos = integrar(datos);
            }
            // Si se le ha acabado la vida (solo el Torpedo), el while termina y el hilo acaba
            if (haExpirado()) { running = false; }
            try {
                Thread.sleep(MS);
            } catch (InterruptedException e) {
                running = false;
            }
        }
    }

    /**
     * Un paso de movimiento. Las cuentas las hace el motor (patrón Strategy); aquí solo se calcula
     * el tiempo transcurrido y se mira si el objeto ha quedado fuera del mundo.
     * Devuelve los datos nuevos; no toca los antiguos.
     */
    private DatosDinamicObject integrar(DatosDinamicObject d) {
        long ahora = System.nanoTime();
        double dt = Math.min((ahora - d.timeStamp()) / NANOS_POR_SEGUNDO, DT_MAX);

        // El motor hace las cuentas
        DatosDinamicObject nuevo = motor.mover(d, ahora, dt, getEmpuje(), getGiro());

        // Si ha quedado fuera del mundo (solo le pasa a quien no da la vuelta)
        if (nuevo.posX() > anchoMundo || nuevo.posX() < 0
                || nuevo.posY() > altoMundo || nuevo.posY() < 0) {
            fueraDelMundo = true;
        }
        return nuevo;
    }

    public String getIdImagen() { return idImagen; }
    public int getSize() { return size; }
    public double getX() { return datos.posX(); }
    public double getY() { return datos.posY(); }
    public double getAngle() { return datos.angle(); }
    /** Velocidad en x, en píxeles por segundo. */
    public double getSpeedX(){
        return datos.speedX();
    }
    /** Velocidad en y, en píxeles por segundo. */
    public double getSpeedY(){
        return datos.speedY();
    }



    /** true mientras su hilo está en marcha; false si se ha parado (por stop() o porque se le acabó la vida). */
    public boolean estaVivo(){
        return running;
    }

    /** Empuje del motor, en píxeles por segundo al cuadrado. Por defecto 0 (sin motor); la Nave lo sobrescribe. */
    protected double getEmpuje() {
        return 0;
    }

    /** Velocidad angular, en grados por segundo. Por defecto 0 (no gira); Nave y Meteorito lo sobrescriben. */
    protected double getGiro() {
        return 0;
    }

    /** true si al objeto se le ha acabado la vida y debe desaparecer. Por defecto nunca; el Torpedo lo sobrescribe. */
    public boolean haExpirado(){
        return false;
    }

    /** true si el objeto ha llegado al borde del mundo y no da la vuelta (solo pasa si su motor no da la vuelta). */
    public boolean isFueraDelMundo() {
        return fueraDelMundo;
    }

    /** true si este objeto está tocando al otro (los dos se tratan como círculos). */
    public boolean chocaCon(DinamicObject otro) {
        // Cada uno se lee una sola vez, para no mezclar la x de un paso con la y del siguiente
        DatosDinamicObject a = this.datos;
        DatosDinamicObject b = otro.datos;

        // distancia en X y en Y entre los dos CENTROS
        double dx = (a.posX() + size / 2.0) - (b.posX() + otro.size / 2.0);
        double dy = (a.posY() + size / 2.0) - (b.posY() + otro.size / 2.0);

        // en línea recta
        double distancia = Math.hypot(dx, dy);

        // ¿están más cerca que la suma de los dos radios?
        return distancia < size / 2.0 + otro.size / 2.0;
    }
}
