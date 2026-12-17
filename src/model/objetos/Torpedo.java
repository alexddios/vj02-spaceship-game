package model.objetos;

import model.motor.MotorFisico;

/**
 * El torpedo que dispara la nave: un DinamicObject que desaparece cuando se le acaba la vida o llega al borde del mundo.
 * No tiene empuje ni giro (los valores por defecto de la base), así que vuela por inercia con la velocidad con la que sale.
 */
public class Torpedo extends DinamicObject{
    private final double vida;           // segundos que vive desde que se crea; 0 = no expira
    private volatile long inicio;        // hora (System.nanoTime) a la que se creó


    public Torpedo(String idImagen, double x, double y, double vx, double vy, double angle, int size, int anchoMundo, int altoMundo, double vida, MotorFisico motor) {
        super(idImagen, x, y, vx, vy, angle, size, anchoMundo, altoMundo,motor);
        inicio = System.nanoTime();
        this.vida=vida;
    }
    /** true cuando han pasado los segundos de vida desde que se creó o cuando ha llegado al borde del mundo. El run() de la base lo comprueba en cada paso. */
    @Override
    public boolean haExpirado(){
        return (vida != 0 && (System.nanoTime() - inicio) / NANOS_POR_SEGUNDO >= vida) || isFueraDelMundo();
    }
}
