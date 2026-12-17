package model.motor;


import model.objetos.Planeta;
import java.util.List;

/**
 * Como el básico, pero los planetas atraen. Cada uno según su gravedad (la de su superficie), que
 * disminuye con el cuadrado de la distancia, y solo hasta su alcance.
 */
public class MotorGravedad extends MotorBasico{
    private final List<Planeta> planetas;
    private final double radio;   // medio lado del objeto, para medir desde su centro

    public MotorGravedad(int anchoMundo, int altoMundo, boolean daLaVuelta, List<Planeta> planetas, double radio) {
        super(anchoMundo, altoMundo, daLaVuelta);
        this.planetas = planetas;
        this.radio = radio;
    }

    @Override
    protected double gravedadX(double x, double y) {
        return gravedad(x, y, true);
    }

    @Override
    protected double gravedadY(double x, double y) {
        return gravedad(x, y, false);
    }

    /** Suma el tirón de todos los planetas; devuelve la parte en x o en y. */
    private double gravedad(double x, double y, boolean componenteX) {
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

                total += fuerza * (componenteX ? dx : dy) / distancia;
            }
        }
        return total;
    }
}
