package model.motor;

import model.DatosDinamicObject;

/**
 * Movimiento normal (MRUA): empuje hacia donde mira el objeto, inercia y giro.
 * mover() fija los pasos; las hijas pueden cambiar la gravedad (Template Method).
 */
public class MotorBasico implements MotorFisico {
    private final int anchoMundo;
    private final int altoMundo;
    // true: al salir por un borde entra por el contrario. false: sigue fuera y el objeto lo detecta.
    private final boolean daLaVuelta;

    public MotorBasico(int anchoMundo, int altoMundo, boolean daLaVuelta) {
        this.anchoMundo = anchoMundo;
        this.altoMundo = altoMundo;
        this.daLaVuelta = daLaVuelta;
    }

    @Override
    public DatosDinamicObject mover(DatosDinamicObject d, long ahora, double dt, double empuje, double giro) {
        double accX = Math.cos(Math.toRadians(d.angle())) * empuje + gravedadX(d.posX(),d.posY());
        double accY = Math.sin(Math.toRadians(d.angle())) * empuje + gravedadY(d.posX(),d.posY());

        double nuevaVx = d.speedX() + accX * dt;
        double nuevaVy = d.speedY() + accY * dt;

        double nuevaX = d.posX() + (d.speedX() + nuevaVx) * 0.5 * dt;   // velocidad media
        double nuevaY = d.posY() + (d.speedY() + nuevaVy) * 0.5 * dt;

        if (nuevaX > anchoMundo || nuevaX < 0) {
            if (daLaVuelta) {
                if (nuevaX > anchoMundo) {
                    nuevaX = 0;
                } else {
                    nuevaX = anchoMundo;
                }
            }
        }
        if (nuevaY > altoMundo || nuevaY < 0) {
            if (daLaVuelta) {
                if (nuevaY > altoMundo) {
                    nuevaY = 0;
                } else {
                    nuevaY = altoMundo;
                }
            }
        }


        // Giro: avanza el ángulo con la velocidad angular que llega como parámetro
        // velocidad angular de este paso, en grados por segundo
        double nuevoAng = d.angle() + giro * dt;       // ángulo + velocidad · tiempo

        return new DatosDinamicObject(ahora, nuevaX, nuevaY, nuevaVx, nuevaVy, accX, accY,nuevoAng);
    }
    /** Aceleración de la gravedad en x para un objeto en (x, y), en px/s². El motor básico no tiene. */
    protected double gravedadX(double x, double y) { return 0; }
    /** Lo mismo en y. */
    protected double gravedadY(double x, double y) { return 0; }
}