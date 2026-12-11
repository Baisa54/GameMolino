package ar.edu.unlu.molino195157.Modelo.Estados;

import ar.edu.unlu.molino195157.Modelo.Clases.Juego;
import ar.edu.unlu.molino195157.Modelo.Enums.Fase;

import java.rmi.RemoteException;

public class EstadoEliminandoFicha implements EstadoJuego {
    private static final long serialVersionUID = 1L;
    private final Fase fasePrevia;

    public EstadoEliminandoFicha(Fase fasePrevia) {
        this.fasePrevia = fasePrevia;
    }

    @Override
    public Fase getFase() {
        return fasePrevia;
    }

    @Override
    public boolean permiteEliminarFicha() {
        return true;
    }

    @Override
    public boolean ingresarFicha(Juego juego, String posicion, String alias) throws RemoteException {
        return false;
    }

    @Override
    public boolean moverFicha(Juego juego, String posicionA, String posicionB, String alias) throws RemoteException {
        return false;
    }

    @Override
    public boolean eliminarFicha(Juego juego, String posicion, String alias) throws RemoteException {
        return juego.ejecutarEliminacionFicha(posicion, alias, fasePrevia);
    }

    @Override
    public boolean rendirse(Juego juego, String alias) throws RemoteException {
        return juego.ejecutarRendicion(alias);
    }
}
