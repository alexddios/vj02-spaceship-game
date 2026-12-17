import assets.Catalogo;
import model.IModel;
import model.Modelo;
import model.motor.MotorBasico;
import model.motor.MotorFisico;
import model.motor.MotorGravedad;
import presenter.Constantes;
import presenter.IPresenter;
import presenter.Presenter;
import view.IView;
import view.View;

import javax.swing.*;
import java.awt.*;

/**
 * Punto de entrada: crea todas las piezas y se las pasa a quien las necesita (inyección de dependencias).
 * Es el único sitio donde se configura qué imágenes hay y cómo son.
 */
public class Main {
    // Píxeles de la altura de la pantalla que NO son lienzo: barra de título, panel de botones y barra de tareas
    private static final int MARGEN = 58;   // medido: 28 de título + 30 de barra de tareas

    public static void main(String[] args) {
        // Swing se crea y se maneja en su propio hilo (Event Dispatch Thread)
        SwingUtilities.invokeLater(
                () -> {
                    // 1. El catálogo: qué imágenes hay. Va primero porque la vista lo necesita al crearse.
                    //    id, ruta, columnas, filas, pasos
                    Catalogo catalogo = new Catalogo();
                    catalogo.registrar("Planeta","res/Planet.png",1,1,1);
                    catalogo.registrar("Nave","res/Spaceship.png",1,1,1);
                    catalogo.registrar("Meteorito 1","res/Meteorito1.png",1,1,1);
                    catalogo.registrar("Meteorito 2","res/Meteorito2.png",1,1,1);
                    catalogo.registrar("Meteorito 3","res/Meteorito3.png",1,1,1);
                    catalogo.registrar("Torpedo","res/Torpedo.png",1,1,1);
                    catalogo.registrar("Fondo","res/Fondo.png",1,1,1);

                    // 2. Tamaño del mundo: el de la pantalla, quitando al alto lo que no es lienzo.
                    //    Se calcula aquí y se pasa a modelo y vista para que siempre coincidan.
                    Dimension pantalla = Toolkit.getDefaultToolkit().getScreenSize();
                    int ancho = pantalla.width;
                    int alto = pantalla.height - MARGEN;
                    int anchoMundo = 5000;
                    int altoMundo = 5000;

                    // El modelo solo guarda números; la vista recibe además el catálogo para cargar las imágenes
                    MotorFisico motorNave = new MotorGravedad(anchoMundo, altoMundo, true,
                            (anchoMundo - Constantes.SIZE) / 2.0, (altoMundo - Constantes.SIZE) / 2.0);
                    MotorFisico motorMeteorito = new MotorBasico(anchoMundo, altoMundo, true);
                    MotorFisico motorTorpedo = new MotorBasico(anchoMundo, altoMundo, false);
                    IModel model = new Modelo(anchoMundo, altoMundo, motorNave, motorMeteorito, motorTorpedo);
                    IView view = new View(catalogo, ancho, alto, anchoMundo, altoMundo);

                    // 3. El presenter recibe modelo y vista y lo pone todo en marcha
                    IPresenter presenter = new Presenter(model,view);
                    presenter.start();

                }
        );
    }
}
