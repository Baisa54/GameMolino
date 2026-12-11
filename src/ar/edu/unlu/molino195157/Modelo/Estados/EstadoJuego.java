package ar.edu.unlu.molino195157.Modelo.Estados;

import ar.edu.unlu.molino195157.Modelo.Clases.Juego;
import ar.edu.unlu.molino195157.Modelo.Enums.Fase;

import java.io.Serializable;
import java.rmi.RemoteException;

public interface EstadoJuego extends Serializable {
    Fase getFase();

    default boolean permiteEliminarFicha() {
        return false;
    }

    boolean ingresarFicha(Juego juego, String posicion, String alias) throws RemoteException;

    boolean moverFicha(Juego juego, String posicionA, String posicionB, String alias) throws RemoteException;

    boolean eliminarFicha(Juego juego, String posicion, String alias) throws RemoteException;

    boolean rendirse(Juego juego, String alias) throws RemoteException;
}
