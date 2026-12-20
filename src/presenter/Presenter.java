package presenter;

import model.objetos.DinamicObject;
import model.objetos.Planeta;
import config.Mundo;
import config.Recursos;
import model.IModel;
import presenter.comandos.*;
import view.IView;

import java.awt.event.KeyEvent;
import java.util.*;

/**
 * Presenter: coordina modelo y vista. Es el único que habla con los dos.
 * Del modelo saca números (qué imagen usa el objeto, dónde está y con qué ángulo)
 * y se los pasa a la vista como DinamicObjectDTO; la vista es quien tiene las imágenes y pinta.
 */
public class Presenter implements IPresenter{
    private final IModel model;
    private final IView view;
    // Hora (System.nanoTime) del último disparo. Empieza "hace 10 segundos" para que el primer disparo salga siempre.
    // Solo la usa el hilo del teclado, así que no necesita volatile.
    private long ultimoDisparo = System.nanoTime() - 1_000_000_000L * 10;
    /** Recibe modelo y vista ya creados (los crea Main): no los crea él. */
    public Presenter(IModel model, IView view) {
        this.model = model;
        this.view = view;
    }

    /** Arranque del programa: crea los comandos del teclado, conecta la vista, crea la nave y pone todo en marcha. */
    @Override
    public void start(){
        // Comandos: uno por acción. Los cuatro de giro comparten el mismo EstadoGiro (qué flechas están pulsadas).
        Comando encender = new EncenderMotor(this);
        Comando disparar = new Disparar(this);
        Comando apagar = new ApagarMotor(this);
        EstadoGiro estadoGiro = new EstadoGiro();
        Comando girarIzquierda = new GirarIzquierda(this,estadoGiro);
        Comando girarDerecha = new GirarDerecha(this,estadoGiro);
        Comando soltarIzquierda = new SoltarIzquierda(this,estadoGiro);
        Comando soltarDerecha = new SoltarDerecha(this,estadoGiro);
        Comando reiniciar = new Reiniciar(this);

        // Mapas código de tecla → comando. Dos teclas pueden compartir el mismo comando (←/A, →/D, ↑/W).
        Map<Integer,Comando> pulsar = new HashMap<>();
        Map<Integer,Comando> soltar = new HashMap<>();

        pulsar.put(KeyEvent.VK_W,encender);
        pulsar.put(KeyEvent.VK_UP,encender);
        pulsar.put(KeyEvent.VK_SPACE,disparar);
        soltar.put(KeyEvent.VK_W,apagar);
        soltar.put(KeyEvent.VK_UP,apagar);
        pulsar.put(KeyEvent.VK_A,girarIzquierda);
        pulsar.put(KeyEvent.VK_LEFT,girarIzquierda);
        soltar.put(KeyEvent.VK_A,soltarIzquierda);
        soltar.put(KeyEvent.VK_LEFT,soltarIzquierda);
        pulsar.put(KeyEvent.VK_D,girarDerecha);
        pulsar.put(KeyEvent.VK_RIGHT,girarDerecha);
        soltar.put(KeyEvent.VK_D,soltarDerecha);
        soltar.put(KeyEvent.VK_RIGHT,soltarDerecha);
        pulsar.put(KeyEvent.VK_R,reiniciar);

        view.setComandos(pulsar,soltar);

        // 1. La vista necesita al presenter para pedirle qué pintar (las teclas ya las gestionan los comandos)
        view.setPresenter(this);

        // Nave del jugador: también antes de mostrar la vista, porque su hilo ya la pide
        model.crearNave(Constantes.VX, Constantes.VY, Constantes.ANGULO, Constantes.SIZE);

        // Meteoritos (vuelan solos): imagen, posición, velocidad, tamaño y giro al azar
        Random random = new Random();
        for (int i = 0; i < Constantes.NUM_METEORITOS; i++) {
            String id = "Meteorito " + (random.nextInt(Recursos.NUM_VARIANTES_METEORITO) + 1);
            double x = random.nextDouble(Mundo.ANCHO);
            double y = random.nextDouble(Mundo.ALTO);
            double vx = random.nextDouble(-80, 80);
            double vy = random.nextDouble(-80,80);
            int size = random.nextInt(30, 121);
            double giro = random.nextDouble(-180,181);   // negativo: gira al revés
            model.crearMeteorito(id, x, y, vx, vy, size, giro);
        }

        // 2. Mostrar la ventana y poner la nave en marcha.
        //    Va después de crearla: el hilo de la vista ya la pide.
        view.start();
        play();
    }

    /** Un DTO por cada planeta. No giran, por eso el ángulo es 0. */
    @Override
    public List<DinamicObjectDTO> getPlanetas() {
        List<DinamicObjectDTO> dtos = new ArrayList<>();
        for (Planeta p : model.getPlanetas()) {
            dtos.add(new DinamicObjectDTO(p.idImagen(), (int) p.x(), (int) p.y(), 0,p.size()));
        }
        return dtos;
    }

    /** Id de la imagen y posición actuales de la nave del jugador, para que la vista la pinte. */
    @Override
    public DinamicObjectDTO getNave() {
        DinamicObject a = model.getNave();
        return new DinamicObjectDTO(a.getIdImagen(), (int) a.getX(), (int) a.getY(), a.getAngle(), a.getSize());
    }

    /** Pone en marcha la nave, los meteoritos y el hilo de colisiones. Los torpedos se arrancan solos al crearse. */
    private void play() {
        model.getNave().start();
        for (DinamicObject d: model.getMeteoritos()){
            d.start();
        }
        model.iniciarColisiones();
    }


    /** Gira a la izquierda: velocidad angular negativa. */
    @Override
    public void girarIzquierda() {
        model.getNave().girar(-Constantes.GIRO);
    }

    /** Gira a la derecha: velocidad angular positiva. */
    @Override
    public void girarDerecha() {
        model.getNave().girar(Constantes.GIRO);
    }

    /** Deja de girar: velocidad angular 0. */
    @Override
    public void dejarGirar() {
        model.getNave().girar(0);
    }

    /** Enciende el motor con el empuje Constantes.THRUST. */
    @Override
    public void encenderMotor() {
        model.getNave().empujar(Constantes.THRUST);
    }

    /** Apaga el motor: empuje 0. La velocidad que ya tiene el objeto se mantiene. */
    @Override
    public void apagarMotor() {
        model.getNave().empujar(0);
    }

    /** Si la nave del jugador lleva el motor encendido. */
    @Override
    public boolean motorEncendido() {
        // Sin vidas la nave está parada: no se pinta la llama aunque la tecla siga pulsada
        return model.getVidas() > 0 && model.getNave().motorEncendido();
    }

    /** Un DTO por cada meteorito, con su imagen y posición actuales. */
    @Override
    public List<DinamicObjectDTO> getMeteoritos() {
        List<DinamicObjectDTO> dtos = new ArrayList<>();
        for (DinamicObject d: model.getMeteoritos()){
            dtos.add(new DinamicObjectDTO(d.getIdImagen(),(int) d.getX(),(int) d.getY(),d.getAngle(),d.getSize()));
        }
        return dtos;
    }

    /** Crea un torpedo por delante de la nave: sale hacia donde apunta, con la velocidad de la nave más la de disparo. No dispara si no ha pasado CADENCIA_DISPARO desde el anterior. */
    @Override
    public void disparar() {
        // Sin vidas la partida ha terminado: no se dispara
        if (model.getVidas() <= 0) {
            return;
        }
        // Cadencia: si no ha pasado el tiempo mínimo desde el último disparo, no se dispara
        long ahora = System.nanoTime();
        if ((ahora - ultimoDisparo) / 1_000_000_000.0 < Constantes.CADENCIA_DISPARO) {
            return;
        }
        ultimoDisparo = ahora;
        DinamicObject nave = model.getNave();
        double angulo = nave.getAngle();
        double rad = Math.toRadians(angulo);

        double vx = Constantes.VELOCIDAD_DISPARO * Math.cos(rad) + nave.getSpeedX();
        double vy = Constantes.VELOCIDAD_DISPARO * Math.sin(rad) + nave.getSpeedY();

        double centroX = nave.getX() + Constantes.SIZE/2.0;
        double centroY = nave.getY() + Constantes.SIZE/2.0;

        double salidaX = centroX + Constantes.DISTANCIA_DISPARO * Math.cos(rad);
        double salidaY = centroY + Constantes.DISTANCIA_DISPARO * Math.sin(rad);

        double x = salidaX-Constantes.SIZE_TORPEDO/2.0;
        double y = salidaY-Constantes.SIZE_TORPEDO/2.0;

        model.crearTorpedo("Torpedo", x,y, vx,vy,angulo,Constantes.SIZE_TORPEDO,Constantes.VIDA_TORPEDO);
    }

    /** Un DTO por cada torpedo en vuelo, con su imagen y posición actuales. */
    @Override
    public List<DinamicObjectDTO> getTorpedos() {
        List<DinamicObjectDTO> dtos = new ArrayList<>();
        for (DinamicObject d: model.getTorpedos()){
            dtos.add(new DinamicObjectDTO(d.getIdImagen(),(int) d.getX(),(int) d.getY(),d.getAngle(),d.getSize()));
        }
        return dtos;
    }

    @Override
    public int getVidas() {
        return model.getVidas();
    }

    @Override
    public void reiniciar() {
        // Solo se puede reiniciar cuando la partida ha terminado
        if (model.getVidas() >0){
            return;
        }
        model.reiniciar();
    }

    @Override
    public boolean naveProtegida() {
        return model.estaProtegida();
    }
}
