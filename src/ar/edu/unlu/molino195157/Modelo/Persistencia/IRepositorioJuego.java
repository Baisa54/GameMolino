package ar.edu.unlu.molino195157.Modelo.Persistencia;

import ar.edu.unlu.molino195157.Modelo.Clases.Juego;

import java.util.Optional;

public interface IRepositorioJuego {
    Optional<Juego> cargar();

    boolean guardar(Juego juego);
}
