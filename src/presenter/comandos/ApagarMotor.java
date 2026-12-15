package presenter.comandos;

import presenter.IPresenter;

public class ApagarMotor implements Comando {
    private final IPresenter presenter;

    public ApagarMotor(IPresenter presenter){
        this.presenter=presenter;
    }
    @Override
    public void ejecutar() {
        presenter.apagarMotor();
    }
}
