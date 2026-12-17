package config;

import assets.Catalogo;

/** Qué imágenes usa el juego y dónde están sus archivos. */
public class Recursos {
    // Imágenes de asteroide: ids "Meteorito 1" ... "Meteorito N", en res/Meteorito1.png ... MeteoritoN.png
    public static final int NUM_VARIANTES_METEORITO = 9;

    public static Catalogo crearCatalogo(){
        Catalogo catalogo = new Catalogo();
        catalogo.registrar("Planeta","res/Planet.png",1,1,1);
        catalogo.registrar("Tierra","res/Planet2.png",1,1,1);
        catalogo.registrar("Violeta","res/Planet3.png",1,1,1);
        catalogo.registrar("Rocoso","res/Planet4.png",1,1,1);
        catalogo.registrar("Nave","res/Spaceship.png",1,1,1);
        for (int i = 1; i <= NUM_VARIANTES_METEORITO; i++) {
            catalogo.registrar("Meteorito " + i,"res/Meteorito" + i + ".png",1,1,1);
        }
        catalogo.registrar("Torpedo","res/Torpedo.png",1,1,1);
        catalogo.registrar("Fondo","res/Fondo.png",1,1,1);
        return catalogo;
    }
}
