package model.colisiones;

import model.Modelo;

/** Hilo que pide al modelo que compruebe los choques unas 60 veces por segundo. */
public class Colisiones implements Runnable{

    private final Modelo modelo;

    public Colisiones(Modelo modelo){
        this.modelo = modelo;
    }

    @Override
    public void run() {
        while (true){
            modelo.comprobarColisiones();
            try {
                Thread.sleep(16);
            } catch (InterruptedException e) {
                return;
            }
        }
    }
}
