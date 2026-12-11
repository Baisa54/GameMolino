package ar.edu.unlu.molino195157;

import ar.edu.unlu.molino195157.Vista.IVista;
import ar.edu.unlu.molino195157.Vista.VistaGrafica;

public class AppVistaGrafica2 extends AppClienteBase {
    @Override
    protected IVista crearVista() {
        return new VistaGrafica();
    }

    @Override
    protected int getPuertoClientePorDefecto() {
        return 9998;
    }

    public static void main(String[] args) {
        new AppVistaGrafica2().iniciarCliente();
    }
}
