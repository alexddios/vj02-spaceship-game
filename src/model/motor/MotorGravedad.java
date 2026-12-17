package model.motor;

import model.Planeta;

import java.util.List;

/**
 * Como el básico, pero con un punto que atrae siempre con la misma fuerza.
 * El centro se da como la posición (esquina de arriba a la izquierda) que dejaría el objeto centrado.
 */
public class MotorGravedad extends MotorBasico{
    private final List<Planeta> planetas;
    private final double radio;

    public MotorGravedad(int anchoMundo, int altoMundo, boolean daLaVuelta, List<Planeta> planetas, double radio) {
        super(anchoMundo, altoMundo, daLaVuelta);
        this.planetas = planetas;
        this.radio = radio;
    }

    @Override
    protected double gravedadX(double x, double y) {
        double total = 0;
        for (Planeta p : planetas) {
            // del centro de la nave al centro de este planeta
            double dx = p.x() + p.size() / 2.0 - (x + radio);
            double dy = p.y() + p.size() /2.0 - (y+radio);
            double distancia = Math.hypot(dx, dy);
            // solo tira si llego a su alcance
            if (distancia > 1 && distancia < p.alcance()) {
                double radioPlaneta = p.size() / 2.0;
// dentro del planeta no sigue creciendo: como mucho, la de la superficie
                double d = Math.max(distancia, radioPlaneta);
                double proporcion = radioPlaneta / d;
                double fuerza = p.gravedad() * proporcion * proporcion;

                total += fuerza * dx / distancia;
            }
        }
        return total;
    }

    @Override
    protected double gravedadY(double x, double y) {
        double total = 0;
        for (Planeta p : planetas) {
            // del centro de la nave al centro de este planeta
            double dx = p.x() + p.size() / 2.0 - (x + radio);
            double dy = p.y() + p.size() /2.0 - (y+radio);
            double distancia = Math.hypot(dx, dy);
            // solo tira si llego a su alcance
            if (distancia > 1 && distancia < p.alcance()) {
                double radioPlaneta = p.size() / 2.0;
// dentro del planeta no sigue creciendo: como mucho, la de la superficie
                double d = Math.max(distancia, radioPlaneta);
                double proporcion = radioPlaneta / d;
                double fuerza = p.gravedad() * proporcion * proporcion;

                total += fuerza * dy / distancia;
            }
        }
        return total;
    }
}
