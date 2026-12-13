package ar.edu.unlu.molino195157.Vista;

import ar.edu.unlu.molino195157.Controlador.Controlador;
import ar.edu.unlu.molino195157.Modelo.Enums.Fase;

import java.awt.*;

public interface IVista {

    void setControlador(Controlador controlador);

    void iniciar();

    // Nuevos métodos para actualizaciones visuales:
    public void mostrarFichaIngresada(String posicion, Color color);
    public void mostrarFichaMovida(String desde, String hasta, Color color);
    public void mostrarFichaEliminada(String posicion);
    public void mostrarMensaje(String mensaje);
    public void reiniciarTablero();
    public void mostrarPanelJuego();
    public void mostrarPanelInicio();

    default void actualizarEstadoVisual(
            String turnoActual,
            String miAlias,
            Color miColor,
            Fase fase,
            boolean modoEliminar,
            String jugadorBlancas,
            String jugadorNegras,
            int porColocarBlancas,
            int porColocarNegras,
            int eliminadasPorBlancas,
            int eliminadasPorNegras,
            String[] posicionesEnMolino) {
    }
}
