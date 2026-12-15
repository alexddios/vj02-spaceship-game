package presenter.comandos;

import presenter.IPresenter;

public class Disparar implements Comando {
    private final IPresenter presenter;

    public Disparar(IPresenter presenter){
        this.presenter=presenter;
    }
    @Override
    public void ejecutar() {
        presenter.disparar();
    }
}
