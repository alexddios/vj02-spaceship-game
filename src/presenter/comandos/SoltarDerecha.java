package presenter.comandos;

import presenter.IPresenter;

/** Al soltar →/D: si la izquierda sigue pulsada gira hacia ella, y si no, deja de girar. */
public class SoltarDerecha implements Comando {
    private final IPresenter presenter;
    private final EstadoGiro estadoGiro;

    public SoltarDerecha(IPresenter presenter, EstadoGiro estadoGiro) {
        this.presenter = presenter;
        this.estadoGiro=estadoGiro;
    }

    @Override
    public void ejecutar() {
        estadoGiro.setDerecha(false);
        if (estadoGiro.isIzquierda()){
            presenter.girarIzquierda();
        }else{
            presenter.dejarGirar();
        }
    }
}