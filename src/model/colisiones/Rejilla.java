package model.colisiones;

import model.objetos.DinamicObject;
import java.util.ArrayList;
import java.util.List;

/**
 * El mapa cortado en celdas cuadradas (cuadrantes): cada una guarda los objetos cuyo centro cae dentro.
 * Para buscar choques solo se miran la celda del objeto y las 8 vecinas, en vez de todo el mapa.
 */
public class Rejilla {
    private static final int LADO = 200;   // lado de la celda, en píxeles; mayor que cualquier asteroide
    private final int columnas;
    private final int filas;
    // Una lista por celda, todas seguidas (fila 0, luego fila 1...): la celda (f, c) es la f * columnas + c
    private final List<List<DinamicObject>> celdas = new ArrayList<>();

    public Rejilla(int anchoMundo, int altoMundo){
        columnas = anchoMundo / LADO + 1;
        filas = altoMundo / LADO + 1;
        for (int i = 0; i < filas*columnas; i++) {
            celdas.add(new ArrayList<>());
        }
    }
    /** Vacía todas las celdas, para volver a repartir. */
    public void limpiar() {
        for (List<DinamicObject> celda : celdas) {
            celda.clear();
        }
    }

    /** Apunta el objeto en la celda donde está su centro. */
    public void anadir(DinamicObject o) {
        int columna = (int) (o.getX() + o.getSize() / 2.0) / LADO;
        int fila = (int) (o.getY() + o.getSize() / 2.0) / LADO;
        celdas.get(fila * columnas + columna).add(o);
    }


    /** Los objetos de la celda de "o" y de las 8 que la rodean. */
    public List<DinamicObject> cercanos(DinamicObject o) {
        int columna = (int) (o.getX() + o.getSize() / 2.0) / LADO;       // igual que en anadir
        int fila = (int) (o.getY() + o.getSize() / 2.0) / LADO;

        List<DinamicObject> cerca = new ArrayList<>();
        for (int f = fila - 1; f <= fila+1; f++) {
            for (int c = columna - 1; c <= columna+1; c++) {
                // en los bordes del mapa, algunas vecinas no existen
                if (f >= 0 && f < filas && c >= 0 && c < columnas) {
                    cerca.addAll(celdas.get(f*columnas+c));
                }
            }
        }
        return cerca;
    }
}
