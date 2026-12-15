package presenter.comandos;

/** Una acción del jugador convertida en objeto (patrón Command). Quien la lanza no sabe qué hace. */
public interface Comando {
    /** Realiza la acción. */
    void ejecutar();
}
