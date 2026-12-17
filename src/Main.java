import model.objetos.Planeta;
import assets.Catalogo;
import config.Recursos;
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
import config.Mundo;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Punto de entrada: crea todas las piezas y se las pasa a quien las necesita (inyección de dependencias).
 * Aquí se decide qué motor usa cada cosa; las imágenes están en config.Recursos y el mapa en config.Mundo.
 */
public class Main {
    // Píxeles de la altura de la pantalla que NO son lienzo: barra de título, panel de botones y barra de tareas
    private static final int MARGEN = 58;   // medido: 28 de título + 30 de barra de tareas

    public static void main(String[] args) {
        // Swing se crea y se maneja en su propio hilo (Event Dispatch Thread)
        SwingUtilities.invokeLater(
                () -> {
                    // 1. El catálogo: qué imágenes hay. Va primero porque la vista lo necesita al crearse.
                    Catalogo catalogo = Recursos.crearCatalogo();

                    // 2. Tamaño de la ventana: el de la pantalla, quitando al alto lo que no es lienzo.
                    //    El mundo es mucho mayor (config.Mundo) y la cámara enseña un trozo.
                    Dimension pantalla = Toolkit.getDefaultToolkit().getScreenSize();
                    int ancho = pantalla.width;
                    int alto = pantalla.height - MARGEN;

                    List<Planeta> planetas = Mundo.crearPlanetas();

                    // Motores (patrón Strategy): solo la nave tiene gravedad; los torpedos no dan la vuelta.
                    // El modelo solo guarda números; la vista recibe además el catálogo para cargar las imágenes.
                    MotorFisico motorNave = new MotorGravedad(Mundo.ANCHO, Mundo.ALTO, true,planetas, Constantes.SIZE/2.0);
                    MotorFisico motorMeteorito = new MotorBasico(Mundo.ANCHO, Mundo.ALTO, true);
                    MotorFisico motorTorpedo = new MotorBasico(Mundo.ANCHO, Mundo.ALTO, false);
                    IModel model = new Modelo(Mundo.ANCHO, Mundo.ALTO,planetas, motorNave, motorMeteorito, motorTorpedo);
                    IView view = new View(catalogo, ancho, alto, Mundo.ANCHO, Mundo.ALTO);

                    // 3. El presenter recibe modelo y vista y lo pone todo en marcha
                    IPresenter presenter = new Presenter(model,view);
                    presenter.start();

                }
        );
    }
}
