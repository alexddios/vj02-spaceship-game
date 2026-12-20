package model;

import model.objetos.DinamicObject;
import model.objetos.Nave;
import model.objetos.Planeta;
import java.util.List;

/** Lo que el Presenter puede pedirle al modelo. */
public interface IModel {
    /** Crea la nave del jugador en el centro del mundo, con su velocidad, su ángulo (grados) y su tamaño (píxeles). Empieza sin empuje y sin girar. */
    void crearNave(double vx, double vy, double angle, int size);

    /** Los planetas del mapa. */
    List<Planeta> getPlanetas();

    /** La nave del jugador (null si todavía no se ha creado). */
    Nave getNave();

    /**
     * Crea un meteorito, que vuela solo y gira sobre sí mismo, y lo añade a la lista. No tiene empuje.
     *
     * @param id    id de su imagen en el Catalogo
     * @param x,y   posición inicial en píxeles
     * @param vx,vy velocidad en píxeles por segundo
     * @param size  tamaño en píxeles
     * @param giro  velocidad de giro en grados por segundo (negativa = hacia el otro lado)
     */
    void crearMeteorito(String id, double x, double y, double vx, double vy, int size, double giro);

    /** Los meteoritos (lo que vuela solo), en orden de creación. */
    List<DinamicObject> getMeteoritos();

    /**
     * Crea un torpedo y lo pone en marcha. Vuela por inercia con la velocidad con la que sale.
     *
     * @param id    id de su imagen en el Catalogo
     * @param x,y   posición donde nace, en píxeles
     * @param vx,vy velocidad con la que sale, en píxeles por segundo
     * @param angle ángulo en grados (el de la nave en el momento del disparo)
     * @param size  tamaño en píxeles
     * @param vida  segundos que vive el torpedo antes de desaparecer
     */
    void crearTorpedo(String id,double x,double y, double vx, double vy, double angle,int size,double vida);

    /** Los torpedos que hay en vuelo, en orden de creación. */
    List<DinamicObject> getTorpedos();

    /** Empieza a comprobar los choques. Se llama cuando ya están creados los objetos. */
    void iniciarColisiones();

    int getVidas();
    /** Empieza una partida nueva: vuelve a 3 vidas y la nave al centro, con protección. */
    void reiniciar();

    /** true mientras la nave está protegida (los primeros segundos tras empezar o reaparecer). */
    boolean estaProtegida();
}
