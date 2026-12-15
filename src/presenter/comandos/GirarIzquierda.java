package presenter.comandos;

import presenter.IPresenter;

/** Al pulsar ←/A: apunta que la izquierda está pulsada y pide al presenter girar a la izquierda. */
public class GirarIzquierda implements Comando {
    private final IPresenter presenter;
    private final EstadoGiro estadoGiro;

    public GirarIzquierda(IPresenter presenter, EstadoGiro estadoGiro){
        this.presenter=presenter;
        this.estadoGiro = estadoGiro;
    }

    @Override
    public void ejecutar(){
        presenter.girarIzquierda();
        estadoGiro.setIzquierda(true);
    }
}
