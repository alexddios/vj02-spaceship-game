package view;

import view.sprites.Llama;
import view.sprites.Sprite;
import view.sprites.SpriteSheet;
import assets.Catalogo;
import assets.HojaInfo;
import presenter.DinamicObjectDTO;
import presenter.IPresenter;
import presenter.comandos.Comando;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Vista: la ventana. Contiene el lienzo (ViewPanel), donde se pinta el juego.
 * Es la única parte del programa que tiene imágenes: al crearse carga las hojas del Catalogo.
 * Tiene su propio hilo, que cada FRAME_MS pide al Presenter qué hay y dónde está,
 * saca la imagen de cada una, actualiza la cámara (con zona muerta: solo se mueve si la nave
 * se acerca a un cuarto de pantalla del borde) y le pasa al lienzo la lista de Sprite.
 * También escucha el teclado (KeyListener), pero no sabe qué hace cada tecla: busca el código de la tecla
 * en dos mapas (uno al pulsar y otro al soltar) y ejecuta el Comando que encuentra (patrón Command).
 * Los mapas los crea el Presenter y se los pasa con setComandos.
 */
public class View implements IView, Runnable, KeyListener {
    private IPresenter presenter;
    private final JFrame frame;
    private final ViewPanel viewer;              // lienzo donde se pinta el juego
    private Map<String, SpriteSheet> hojas;              // id → hoja ya cargada y recortada

    private final int FRAME_MS = 16;             // ~60 repintados por segundo (1000 / 60)
    // Fuego de la cola mientras el motor está encendido
    private final Llama llama = new Llama();
    private static final int VUELTAS_POR_FRAME_LLAMA = 3;     // la llama cambia de frame cada 3 vueltas del hilo (~50 ms)
    private static final double SEPARACION_LLAMA = 0.7;       // del centro de la nave al centro de la llama, en tamaños de nave

    private final int anchoMundo;
    private final int altoMundo;

    private Map<Integer, Comando> pulsar;
    private Map<Integer, Comando> soltar;

    private int camaraX;
    private int camaraY;
    private boolean camaraColocada = false;
    // Si la nave se mueve más de esto (en píxeles) entre dos frames, no está volando: ha reaparecido
    private static final int SALTO_NAVE = 200;
    private int ultimaNaveX;
    private int ultimaNaveY;

    /**
     * @param catalogo             catálogo de hojas ya rellenado; lo crea Main y se lo pasa a la vista
     * @param anchoVista,altoVista tamaño del lienzo en píxeles (lo que se ve)
     * @param anchoMundo,altoMundo tamaño del mapa en píxeles; el mismo que recibe el modelo
     */
    public View(Catalogo catalogo, int anchoVista, int altoVista, int anchoMundo, int altoMundo) {
        // 1. Cargar todas las hojas del catálogo (una SpriteSheet por id), una sola vez al arrancar
        this.hojas = new HashMap<>();

        for (String id : catalogo.getAssetIds()) {                     // todos los ids del catálogo
            HojaInfo info = catalogo.get(id);                           // sus datos
            SpriteSheet hoja = new SpriteSheet(info.ruta(), info.columnas(), info.filas(), info.pasos());
            hojas.put(id, hoja);
        }

        // 2. Montar la ventana

        this.anchoMundo = anchoMundo;
        this.altoMundo = altoMundo;
        viewer = new ViewPanel();
        viewer.setFondo(hojas.get("Fondo").getFrame(0));
        viewer.setPreferredSize(new Dimension(anchoVista, altoVista));

        frame = new JFrame("Videojuego");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();

        // Lienzo: arriba, se queda con todo el espacio extra
        gc.gridx = 0;
        gc.gridy = 0;
        gc.weightx = 1.0;
        gc.weighty = 1.0;      // crece hacia abajo al agrandar la ventana
        gc.fill = GridBagConstraints.BOTH;
        p.add(viewer, gc);

        frame.add(p);
    }

    /**
     * Hilo de la vista: sin parar, mientras la ventana esté abierta, convierte lo que dice el Presenter
     * (un DTO por nave) en una lista nueva de Sprite y se la pasa al lienzo para que repinte.
     * El orden es el de pintado: planetas, torpedos, meteoritos y la nave encima.
     * La cámara se centra en la nave al empezar (y si salta de golpe al reaparecer) y después tiene
     * una zona muerta: solo se mueve cuando la nave se acerca a menos de un cuarto de pantalla del borde,
     * sin salirse del mapa.
     */
    @Override
    public void run() {
        int vueltaLlama = 0;   // cuenta las vueltas para saber qué frame de la llama toca
        while (true) {
            List<Sprite> sprites = new ArrayList<>();
            // El planeta va el primero para que todo lo demás pase por encima
            for (DinamicObjectDTO dto : presenter.getPlanetas()){
                sprites.add(crearSprite(dto));
            }
            for (DinamicObjectDTO dto : presenter.getTorpedos()) {
                sprites.add(crearSprite(dto));
            }
            for (DinamicObjectDTO dto : presenter.getMeteoritos()) {
                sprites.add(crearSprite(dto));
            }

            DinamicObjectDTO nave = presenter.getNave();
            // Si es el primer frame o la nave salta de golpe (al reaparecer), centramos la cámara en ella
            boolean saltoGrande = camaraColocada
                    && (Math.abs(nave.x() - ultimaNaveX) > SALTO_NAVE
                        || Math.abs(nave.y() - ultimaNaveY) > SALTO_NAVE);
            if (!camaraColocada || saltoGrande) {
                camaraX = nave.x() + nave.size() / 2 - viewer.getWidth() / 2;
                camaraY = nave.y() + nave.size() / 2 - viewer.getHeight() / 2;
                camaraColocada = true;
            }
            ultimaNaveX = nave.x();
            ultimaNaveY = nave.y();

            // Zona muerta: la cámara solo se mueve si la nave se acerca a un cuarto de pantalla del borde
            int margenX = viewer.getWidth() / 4;
            if (nave.x() < camaraX + margenX){
                camaraX = nave.x() - margenX;
            }
            if (nave.x() + nave.size() > camaraX + viewer.getWidth() - margenX){
                camaraX = nave.x() + nave.size() - viewer.getWidth() + margenX;
            }

            int margenY = viewer.getHeight() / 4;
            if (nave.y() < camaraY + margenY){
                camaraY = nave.y() - margenY;
            }
            if (nave.y() + nave.size() > camaraY + viewer.getHeight() - margenY){
                camaraY = nave.y() + nave.size() - viewer.getHeight() + margenY;
            }

            camaraX = Math.max(0,Math.min(camaraX,anchoMundo-viewer.getWidth()));
            camaraY = Math.max(0,Math.min(camaraY,altoMundo-viewer.getHeight()));
            viewer.setCamara(camaraX,camaraY);
            viewer.setVidas(presenter.getVidas());

            // La llama va antes que la nave para que la nave tape su base
            if (presenter.motorEncendido()) {
                sprites.add(crearLlama(nave, vueltaLlama / VUELTAS_POR_FRAME_LLAMA));
            }
            // Mientras está protegida parpadea: se ve y no se ve cada 150 ms
            boolean visible = true;
            if (presenter.naveProtegida()) {
                visible = (System.currentTimeMillis() / 150) % 2 == 0;
            }
            if (visible) {
                sprites.add(crearSprite(nave));
            }
            vueltaLlama = (vueltaLlama + 1) % (llama.getNumFrames() * VUELTAS_POR_FRAME_LLAMA);
            viewer.setSprites(sprites);
            try {
                Thread.sleep(FRAME_MS);
            } catch (InterruptedException e) {
                return;
            }
        }
    }

    /**
     * Sprite del fuego del motor: un cuadrado del tamaño de la nave, detrás de ella (en sentido contrario
     * al que mira) y girado con el mismo ángulo, así sale siempre por la cola.
     */
    private Sprite crearLlama(DinamicObjectDTO nave, int frame) {
        int lado = nave.size();
        double rad = Math.toRadians(nave.angle());
        double centroNaveX = nave.x() + nave.size() / 2.0;
        double centroNaveY = nave.y() + nave.size() / 2.0;
        double distancia = nave.size() * SEPARACION_LLAMA;
        double centroLlamaX = centroNaveX - distancia * Math.cos(rad);
        double centroLlamaY = centroNaveY - distancia * Math.sin(rad);
        return new Sprite(llama.getFrame(frame), (int) (centroLlamaX - lado / 2.0), (int) (centroLlamaY - lado / 2.0), nave.angle(), lado);
    }

    /**
     * Busca la imagen del objeto y junta todo lo que hace falta para pintarlo.
     */
    private Sprite crearSprite(DinamicObjectDTO dto) {
        SpriteSheet hoja = hojas.get(dto.idImagen());
        BufferedImage imagen = hoja.getFrame(0);
        return new Sprite(imagen, dto.x(), dto.y(), dto.angle(), dto.size());
    }

    /**
     * Guarda el presenter y conecta los botones y el teclado con esta vista como listener.
     */
    @Override
    public void setPresenter(IPresenter presenter) {
        this.presenter = presenter;
        viewer.addKeyListener(this);   // el teclado se escucha en el lienzo, que es quien recibe el foco
    }


    /**
     * Muestra la ventana, da el foco al lienzo para que reciba las teclas y arranca el hilo de repintado.
     */
    @Override
    public void start() {
        frame.pack();
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);   // la ventana se abre maximizada
        frame.setVisible(true);
        viewer.requestFocusInWindow();
        Thread thread = new Thread(this, "videojuego-view");
        thread.setDaemon(true);   // daemon: no impide que el programa termine al cerrar la ventana
        thread.start();
    }

    /** Recibe los mapas código de tecla → Comando que usa el teclado: uno para pulsar y otro para soltar. */
    @Override
    public void setComandos(Map<Integer, Comando> pulsar, Map<Integer, Comando> soltar) {
        this.pulsar = pulsar;
        this.soltar = soltar;
    }

    /**
     * No se usa: las flechas no generan "tecla escrita", así que se trabaja con keyPressed y keyReleased.
     */
    @Override
    public void keyTyped(KeyEvent e) {

    }

    /**
     * Pulsar una tecla: busca su Comando en el mapa de pulsar y lo ejecuta.
     * Si la tecla no está en el mapa, no hace nada.
     */
    @Override
    public void keyPressed(KeyEvent e) {
        Comando comando = pulsar.get(e.getKeyCode());
        if (comando != null) {
            comando.ejecutar();
        }
    }

    /**
     * Soltar una tecla: busca su Comando en el mapa de soltar y lo ejecuta.
     * Si la tecla no está en el mapa, no hace nada.
     */
    @Override
    public void keyReleased(KeyEvent e) {
        Comando comando = soltar.get(e.getKeyCode());
        if (comando != null) {
            comando.ejecutar();
        }
    }
}


