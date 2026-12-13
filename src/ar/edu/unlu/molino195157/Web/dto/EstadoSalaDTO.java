package ar.edu.unlu.molino195157.Web.dto;

import java.util.List;
import java.util.Map;

/**
 * Instantánea inmutable del estado actual de una sala web de El Molino.
 */
public record EstadoSalaDTO(
        String codigo,
        String modo,
        boolean esperandoOponente,
        String fase,
        boolean modoEliminar,
        String turno,
        String jugadorBlancas,
        String jugadorNegras,
        int porColocarBlancas,
        int porColocarNegras,
        int eliminadasBlancas,
        int eliminadasNegras,
        String ganador,
        Map<String, String> tablero,
        List<String> posicionesEnMolino,
        List<String> historial
) {
}
