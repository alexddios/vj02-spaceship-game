package model;

import model.motor.MotorFisico;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Modelo: guarda los objetos del juego y su estado (posición, velocidad, ángulo, tamaño).
 * No carga ni guarda imágenes: de cada objeto solo sabe el id de la suya.
 */
public class Modelo implements IModel{
    private Nave nave;      // la nave del jugador
    private Planeta planeta;
    private List<DinamicObject> meteoritos = new ArrayList<>();   // los objetos que vuelan solos
    // Los torpedos en vuelo. Se añaden desde el hilo del teclado mientras el hilo de repintado
    // recorre la lista, por eso es CopyOnWriteArrayList: un ArrayList lanzaría ConcurrentModificationException.
    private List<DinamicObject> torpedos = new CopyOnWriteArrayList<>();

    private final int anchoMundo;
    private final int altoMundo;

    private final MotorFisico motorNave;
    private final MotorFisico motorMeteorito;
    private final MotorFisico motorTorpedo;

    public Modelo(int anchoMundo, int altoMundo, MotorFisico motorNave,MotorFisico motorMeteorito, MotorFisico motorTorpedo){
        this.anchoMundo = anchoMundo;
        this.altoMundo = altoMundo;
        this.motorNave = motorNave;
        this.motorMeteorito = motorMeteorito;
        this.motorTorpedo = motorTorpedo;
    }
    /** Crea la nave en el centro del mundo, con su velocidad, su ángulo (grados) y su tamaño (píxeles). Empieza sin empuje y sin girar. */
    @Override
    public void crearNave(double vx, double vy, double angle, int size){
        nave = new Nave("Nave", (double) anchoMundo /2 - (double) size /2, (double) altoMundo /2 - (double) size /2, vx, vy, angle, size,anchoMundo,altoMundo, motorNave);
    }

    @Override
    public void crearPlaneta(String id, int size) {
        planeta = new Planeta(id, (anchoMundo - size) / 2.0, (altoMundo - size) / 2.0, size);
    }

    @Override
    public Planeta getPlaneta() {
        return planeta;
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
}
