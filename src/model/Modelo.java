package model;

import model.colisiones.Colisiones;
import model.colisiones.Rejilla;
import model.objetos.DinamicObject;
import model.objetos.Meteorito;
import model.objetos.Nave;
import model.objetos.Planeta;
import model.objetos.Torpedo;
import model.motor.MotorFisico;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Modelo: guarda los objetos del juego y su estado (posición, velocidad, ángulo, tamaño).
 * No carga ni guarda imágenes: de cada objeto solo sabe el id de la suya.
 */
public class Modelo implements IModel{
    private Nave nave;      // la nave del jugador
    private final List<DinamicObject> meteoritos = new ArrayList<>();   // los objetos que vuelan solos
    // Los torpedos en vuelo. Se añaden desde el hilo del teclado mientras el hilo de repintado
    // recorre la lista, por eso es CopyOnWriteArrayList: un ArrayList lanzaría ConcurrentModificationException.
    private final List<DinamicObject> torpedos = new CopyOnWriteArrayList<>();

    private final int anchoMundo;
    private final int altoMundo;

    private final MotorFisico motorNave;
    private final MotorFisico motorMeteorito;
    private final MotorFisico motorTorpedo;

    private final List<Planeta> planetas;
    private final Random random = new Random();   // dónde reaparece un asteroide destruido

    private final Rejilla rejilla;          // cuadrantes para buscar choques sin comparar con todo
    private static final long PROTECCION = 3_000_000_000L;   // 3 segundos, en nanosegundos
    private static final int VIDAS_INICIALES = 3;
    private volatile int vidas = VIDAS_INICIALES;
    private volatile long inicioProteccion;
    private static final double DISTANCIA_MINIMA = 1500;


    public Modelo(int anchoMundo, int altoMundo,List<Planeta> planetas, MotorFisico motorNave,MotorFisico motorMeteorito, MotorFisico motorTorpedo){
        this.anchoMundo = anchoMundo;
        this.altoMundo = altoMundo;
        this.planetas = planetas;
        this.motorNave = motorNave;
        this.motorMeteorito = motorMeteorito;
        this.motorTorpedo = motorTorpedo;
        rejilla = new Rejilla(anchoMundo,altoMundo);
    }
    /** Crea la nave en el centro del mundo, con su velocidad, su ángulo (grados) y su tamaño (píxeles). Empieza sin empuje y sin girar. */
    @Override
    public void crearNave(double vx, double vy, double angle, int size){
        nave = new Nave("Nave", (double) anchoMundo /2 - (double) size /2, (double) altoMundo /2 - (double) size /2, vx, vy, angle, size,anchoMundo,altoMundo, motorNave);
    }


    @Override
    public List<Planeta> getPlanetas() {
        return planetas;
    }

    @Override
    public Nave getNave(){
        return nave;
    }

    @Override
    public void crearMeteorito(String id, double x, double y, double vx, double vy, int size, double giro) {
        DinamicObject meteorito = new Meteorito(id,x,y,vx,vy,size,anchoMundo,altoMundo, motorMeteorito,giro);
        meteoritos.add(meteorito);
    }

    @Override
    public List<DinamicObject> getMeteoritos() {
        return meteoritos;
    }

    /** Crea el torpedo con los datos que le da el Presenter y lo añade a la lista. */
    @Override
    public void crearTorpedo(String id,double x,double y, double vx, double vy, double angle,int size,double vida){
        DinamicObject torpedo = new Torpedo(id,x,y,vx,vy,angle,size,anchoMundo,altoMundo,vida,motorTorpedo);
        // Primero start() y luego add(): así, al entrar en la lista ya está vivo y getTorpedos() no lo quita por error.
        torpedo.start();
        torpedos.add(torpedo);
    }

    /** Los torpedos en vuelo. Antes de devolver la lista quita los que ya han muerto (se les acabó la vida). */
    @Override
    public List<DinamicObject> getTorpedos() {
        // En una CopyOnWriteArrayList se puede quitar mientras se recorre: el for trabaja sobre una copia
        for (DinamicObject t: torpedos){
            if (!t.estaVivo()){
                torpedos.remove(t);
            }
        }
        return torpedos;
    }

    /** Arranca el hilo de colisiones (daemon: no impide cerrar el programa). */
    @Override
    public void iniciarColisiones() {
        Thread hilo = new Thread(new Colisiones(this),"colisiones");
        hilo.setDaemon(true);
        inicioProteccion = System.nanoTime();
        hilo.start();
    }

    @Override
    public int getVidas() {
        return vidas;
    }

    @Override
    public void reiniciar() {
        vidas = VIDAS_INICIALES;
        nave.reaparecer((double) anchoMundo/2-(double) nave.getSize()/2 , (double) altoMundo / 2 - (double) nave.getSize() / 2,0,0);
        inicioProteccion = System.nanoTime();
        nave.start();
    }

    @Override
    public boolean estaProtegida() {
        return System.nanoTime() - inicioProteccion < PROTECCION;
    }

    /**
     * Una pasada: si un torpedo toca un asteroide, el torpedo muere y el asteroide se reutiliza
     * apareciendo en otro punto del mapa. Si la nave toca un asteroide pierde una vida y reaparece
     * en el centro con unos segundos de protección (con 0 vidas se queda parada); durante la
     * protección los asteroides que se le acercan se reutilizan en vez de chocar.
     */
    public void  comprobarColisiones() {
        // 1. Vaciar y volver a repartir los asteroides
        rejilla.limpiar();
        for (DinamicObject m : meteoritos) {
            rejilla.anadir(m);
        }

        // 2. Cada torpedo, solo contra los de su zona
        for (DinamicObject t : getTorpedos()) {
            for (DinamicObject m : rejilla.cercanos(t)) {
                if (t.chocaCon(m)) {
                    t.stop();
                    reutilizar(m);
                    break;      // este torpedo ya está gastado
                }
            }
        }
        // 3. La nave
        if (nave != null && vidas > 0) {
            for (DinamicObject m : rejilla.cercanos(nave)) {
                if (estaProtegida()) {
                    reutilizar(m);
                } else if (nave.chocaCon(m)) {
                    vidas--;
                    if (vidas > 0) {
                        nave.reaparecer((double) anchoMundo / 2 - (double) nave.getSize() / 2,
                                (double) altoMundo / 2 - (double) nave.getSize() / 2, 0, 0);
                        inicioProteccion = System.nanoTime();
                    } else {
                        nave.stop();    // sin vidas: la nave se queda parada
                    }
                    reutilizar(m);
                    break;
                }
            }
        }
    }
    /** Manda el asteroide a otro punto del mapa, lejos de la nave. */
    private void reutilizar(DinamicObject m) {
        double x;
        double y;
        do {
            x = random.nextDouble(anchoMundo);
            y = random.nextDouble(altoMundo);
        } while (nave != null && Math.hypot(x - nave.getX(), y - nave.getY()) < DISTANCIA_MINIMA);
        m.reaparecer(x, y);
    }
}
