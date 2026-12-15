package presenter.comandos;

/**
 * Qué flechas de giro están pulsadas ahora mismo. Lo comparten los cuatro comandos de giro:
 * al soltar una flecha hay que saber si la contraria sigue pulsada.
 * Solo lo tocan los eventos de teclado (el hilo de la ventana), así que no necesita volatile.
 */
public class EstadoGiro {
    private boolean izquierda;
    private boolean derecha;

    public boolean isIzquierda() {
        return izquierda;
    }

    public void setIzquierda(boolean izquierda) {
        this.izquierda = izquierda;
    }

    public boolean isDerecha() {
        return derecha;
    }

    public void setDerecha(boolean derecha) {
        this.derecha = derecha;
    }
}
