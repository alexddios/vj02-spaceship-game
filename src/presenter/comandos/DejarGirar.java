package presenter.comandos;

import presenter.IPresenter;

public class DejarGirar implements Comando {
    private final IPresenter presenter;

    public DejarGirar(IPresenter presenter){
        this.presenter=presenter;
    }

    @Override
    public void ejecutar(){
        presenter.dejarGirar();
    }
}
