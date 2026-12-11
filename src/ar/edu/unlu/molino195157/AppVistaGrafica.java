package ar.edu.unlu.molino195157;

import ar.edu.unlu.molino195157.Vista.IVista;
import ar.edu.unlu.molino195157.Vista.VistaGrafica;

public class AppVistaGrafica extends AppClienteBase {
    @Override
    protected IVista crearVista() {
        return new VistaGrafica();
    }

    public static void main(String[] args) {
        new AppVistaGrafica().iniciarCliente();
    }
}
