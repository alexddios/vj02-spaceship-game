package model.motor;

/**
 * Como el básico, pero con un punto que atrae siempre con la misma fuerza.
 * El centro se da como la posición (esquina de arriba a la izquierda) que dejaría el objeto centrado.
 */
public class MotorGravedad extends MotorBasico{
    private static final double G = 100;   // px/s²; menor que el empuje de la nave, para poder escapar
    private final double centroX;
    private final double centroY;

    public MotorGravedad(int anchoMundo, int altoMundo, boolean daLaVuelta,double centroX,double centroY) {
        super(anchoMundo, altoMundo, daLaVuelta);
        this.centroX = centroX;
        this.centroY = centroY;
    }

    @Override
    protected double gravedadX(double x, double y) {
        double dx = centroX - x;                 // cuánto falta hasta el centro
        double dy = centroY - y;
        double distancia = Math.hypot(dx, dy);
        if (distancia < 1) return 0;            // ya está en el centro
        return G * dx / distancia;          // la parte de G que va en X
    }

    @Override
    protected double gravedadY(double x, double y) {
        double dx = centroX - x;                 // cuánto falta hasta el centro
        double dy = centroY - y;
        double distancia = Math.hypot(dx, dy);
        if (distancia < 1) return 0;            // ya está en el centro
        return G * dy / distancia;          // la parte de G que va en Y
    }
}
