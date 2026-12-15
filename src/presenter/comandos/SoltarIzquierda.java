package presenter.comandos;

import presenter.IPresenter;

/** Al soltar ←/A: si la derecha sigue pulsada gira hacia ella, y si no, deja de girar. */
public class SoltarIzquierda implements Comando {
    private final IPresenter presenter;
    private final EstadoGiro estadoGiro;

    public SoltarIzquierda(IPresenter presenter, EstadoGiro estadoGiro) {
        this.presenter = presenter;
        this.estadoGiro=estadoGiro;
    }

    @Override
    public void ejecutar() {
        estadoGiro.setIzquierda(false);
        if (estadoGiro.isDerecha()){
            presenter.girarDerecha();
        }else{
            presenter.dejarGirar();
        }
    }
}