package config;

import assets.Catalogo;

public class Recursos {
    public static Catalogo crearCatalogo(){
        Catalogo catalogo = new Catalogo();
        catalogo.registrar("Planeta","res/Planet.png",1,1,1);
        catalogo.registrar("Tierra","res/Planet2.png",1,1,1);
        catalogo.registrar("Violeta","res/Planet3.png",1,1,1);
        catalogo.registrar("Rocoso","res/Planet4.png",1,1,1);
        catalogo.registrar("Nave","res/Spaceship.png",1,1,1);
        catalogo.registrar("Meteorito 1","res/Meteorito1.png",1,1,1);
        catalogo.registrar("Meteorito 2","res/Meteorito2.png",1,1,1);
        catalogo.registrar("Meteorito 3","res/Meteorito3.png",1,1,1);
        catalogo.registrar("Torpedo","res/Torpedo.png",1,1,1);
        catalogo.registrar("Fondo","res/Fondo.png",1,1,1);
        return catalogo;
    }
}
