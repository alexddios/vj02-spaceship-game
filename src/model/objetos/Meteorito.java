package model.objetos;

import model.motor.MotorFisico;

/**
 * Objeto que vuela solo por el mundo, con la velocidad con la que se crea, y gira sobre sí mismo.
 * No tiene empuje ni vida limitada. El tamaño y el giro se eligen al crearlo.
 */
public class Meteorito extends DinamicObject {

    // Velocidad angular en grados por segundo (negativa = hacia el otro lado). No cambia, por eso no es volatile.
    private final double giro;

    public Meteorito(String idImagen, double x, double y, double vx, double vy, int size, int anchoMundo, int altoMundo, MotorFisico motor,double giro) {
        super(idImagen, x, y, vx, vy, Math.toDegrees(Math.atan2(vy,vx)), size, anchoMundo, altoMundo,motor);
        this.giro = giro;
    }

    @Override
    protected double getGiro() {
        return giro;
    }
}
