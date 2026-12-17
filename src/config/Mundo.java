package config;


import model.objetos.Planeta;
import java.util.ArrayList;
import java.util.List;

/** Cómo es el mundo del juego: su tamaño y lo que hay en él. */
public class Mundo {
    public static final int ANCHO = 5000;
    public static final int ALTO = 5000;
    // Píxeles por segundo² que vale cada m/s². Con 15, la Tierra tira con 147 y el empuje de la nave es 200.
    private static final double ESCALA_GRAVEDAD = 15;
    /** Los planetas del mapa. La lista la comparten el modelo (para pintarlos) y el motor de la nave. */
    public static List<Planeta> crearPlanetas(){
        List<Planeta> planetas = new ArrayList<>();
        //                       id, x, y (esquina de arriba a la izquierda), tamaño, gravedad, alcance
        // La gravedad es la real de cada planeta (m/s²) multiplicada por ESCALA_GRAVEDAD
        planetas.add(new Planeta("Planeta", (ANCHO-150)/2.0, (ALTO-150)/2.0, 150,  8.87 * ESCALA_GRAVEDAD,  900));   // Venus, en el centro
        planetas.add(new Planeta("Tierra",   770,  970, 260,  9.81 * ESCALA_GRAVEDAD, 1100));
        planetas.add(new Planeta("Violeta", 3810, 1310, 180, 11.15 * ESCALA_GRAVEDAD,  800));   // como Neptuno
        planetas.add(new Planeta("Rocoso",  3350, 3850, 100,  3.72 * ESCALA_GRAVEDAD,  600));   // como Marte
        return planetas;
    }
}
