package presenter.comandos;

import presenter.IPresenter;

public class EncenderMotor implements Comando {
    private final IPresenter presenter;

    public EncenderMotor(IPresenter presenter) {
        this.presenter = presenter;
    }


    @Override
    public void ejecutar() {
        presenter.encenderMotor();
    }
}
