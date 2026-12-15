package presenter.comandos;

import presenter.IPresenter;

/** Al pulsar →/D: apunta que la derecha está pulsada y pide al presenter girar a la derecha. */
public class GirarDerecha implements Comando {
    private final IPresenter presenter;
    private final EstadoGiro estadoGiro;

    public GirarDerecha(IPresenter presenter,EstadoGiro estadoGiro){
        this.presenter=presenter;
        this.estadoGiro=estadoGiro;
    }

    @Override
    public void ejecutar() {
        presenter.girarDerecha();
        estadoGiro.setDerecha(true);
    }
}
