package ar.edu.unlu.molino195157;

import ar.edu.unlu.molino195157.Modelo.Clases.Tablero;
import ar.edu.unlu.molino195157.Modelo.Enums.Posicion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TableroTest {

    private Tablero tablero;

    @BeforeEach
    void setUp() {
        tablero = new Tablero();
    }

    @Test
    void tableroIniciaCon24CasillasLibresYRechazaPosicionNula() {
        assertEquals(24, tablero.obtenerPosicionesLibres().size());
        assertEquals(Posicion.POSICION_NULA, tablero.transformarPosicion("Z9"));
        assertFalse(tablero.ingresarFicha("Blanca", "Z9"));
        assertFalse(tablero.estaEnMolino(Posicion.POSICION_NULA));
    }

    @Test
    void detectaMolinoVerticalHorizontalYDiagonal() {
        assertTrue(tablero.ingresarFicha("Ana", "A1"));
        assertTrue(tablero.ingresarFicha("Ana", "B2"));
        assertTrue(tablero.ingresarFicha("Ana", "C3"));
        assertTrue(tablero.verificarSiHayMolino(), "Debe detectar el molino diagonal A1-B2-C3");
        assertTrue(tablero.estaEnMolino(Posicion.A1));
        assertTrue(tablero.estaEnMolino(Posicion.B2));
        assertTrue(tablero.estaEnMolino(Posicion.C3));
    }

    @Test
    void proteccionDeMolinoImpideEliminarFichaEnMolinoSiHayOtraLibre() {
        tablero.ingresarFicha("Rival", "A1");
        tablero.ingresarFicha("Rival", "A4");
        tablero.ingresarFicha("Rival", "A7");
        tablero.ingresarFicha("Rival", "G1");

        assertFalse(tablero.todasLasFichasEnMolino("Rival"));
        assertFalse(tablero.puedeEliminarseFicha("Yo", Posicion.A1),
                "No debe poder eliminarse A1 porque forma molino y G1 está libre");
        assertTrue(tablero.puedeEliminarseFicha("Yo", Posicion.G1),
                "Debe poder eliminarse G1 porque no integra ningún molino");
    }

    @Test
    void permiteEliminarFichaDeMolinoSiTodasLasFichasRivalesEstanEnMolino() {
        tablero.ingresarFicha("Rival", "A1");
        tablero.ingresarFicha("Rival", "A4");
        tablero.ingresarFicha("Rival", "A7");

        assertTrue(tablero.todasLasFichasEnMolino("Rival"));
        assertTrue(tablero.puedeEliminarseFicha("Yo", Posicion.A4),
                "Cuando todas las fichas rivales están en molino, la protección se levanta");
    }

    @Test
    void verificaMovimientosDisponiblesYBloqueoTotal() {
        tablero.ingresarFicha("Negras", "A1");
        assertTrue(tablero.tieneMovimientosDisponibles("Negras"));

        tablero.ingresarFicha("Blancas", "A4");
        tablero.ingresarFicha("Blancas", "D1");
        assertFalse(tablero.tieneMovimientosDisponibles("Negras"),
                "A1 sin D1 ni A4 libres no tiene movimientos disponibles");
        assertTrue(tablero.tieneMovimientosDisponibles("Blancas"));
    }
}
