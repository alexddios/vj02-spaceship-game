package presenter.comandos;

import presenter.IPresenter;

public class Reiniciar implements Comando {
    private final IPresenter presenter;

    public Reiniciar(IPresenter presenter) {
        this.presenter = presenter;
    }

    @Override
    public void ejecutar() {
        presenter.reiniciar();
    }
}
