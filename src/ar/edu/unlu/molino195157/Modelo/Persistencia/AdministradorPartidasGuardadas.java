package ar.edu.unlu.molino195157.Modelo.Persistencia;

import ar.edu.unlu.molino195157.Modelo.Clases.Juego;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class AdministradorPartidasGuardadas implements Serializable {
    private static final long serialVersionUID = 1L;

    private final List<Juego.MementoJuego> historial = new ArrayList<>();

    public void guardar(Juego.MementoJuego memento) {
        if (memento != null) {
            historial.add(memento);
        }
    }

    public Juego.MementoJuego obtenerUltimo() {
        if (historial.isEmpty()) {
            return null;
        }
        return historial.remove(historial.size() - 1);
    }

    public boolean hayPartidasGuardadas() {
        return !historial.isEmpty();
    }

    public void limpiar() {
        historial.clear();
    }
}
