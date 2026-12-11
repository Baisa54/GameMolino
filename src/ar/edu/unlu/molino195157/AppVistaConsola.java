package ar.edu.unlu.molino195157;

import ar.edu.unlu.molino195157.Vista.IVista;
import ar.edu.unlu.molino195157.Vista.VistaConsola;

public class AppVistaConsola extends AppClienteBase {
    @Override
    protected IVista crearVista() {
        return new VistaConsola();
    }

    @Override
    protected int getPuertoClientePorDefecto() {
        return 9997;
    }

    @Override
    protected void despuesDeIniciar(IVista vista) {
        vista.mostrarMensaje("escriba help para saber los comandos");
    }

    public static void main(String[] args) {
        new AppVistaConsola().iniciarCliente();
    }
}
