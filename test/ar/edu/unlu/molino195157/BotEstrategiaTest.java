package ar.edu.unlu.molino195157;

import ar.edu.unlu.molino195157.Modelo.Bot.BotFacil;
import ar.edu.unlu.molino195157.Modelo.Bot.BotIntermedio;
import ar.edu.unlu.molino195157.Modelo.Bot.DificultadBot;
import ar.edu.unlu.molino195157.Modelo.Bot.MovimientoBot;
import ar.edu.unlu.molino195157.Modelo.Clases.Juego;
import ar.edu.unlu.molino195157.Modelo.Clases.Tablero;
import ar.edu.unlu.molino195157.Modelo.Enums.Fase;
import ar.edu.unlu.molino195157.Modelo.Enums.Posicion;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.rmi.RemoteException;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class BotEstrategiaTest {

    private Juego juego;

    @BeforeEach
    void setUp() throws RemoteException {
        juego = Juego.getInstancia();
        juego.reiniciar();
        juego.getJugadores().clear();
    }

    @AfterEach
    void tearDown() throws RemoteException {
        juego.reiniciar();
        juego.getJugadores().clear();
    }

    @Test
    void botFacilRespetaReglasDeTableroYProteccionDeMolinos() {
        Tablero tablero = new Tablero();
        tablero.ingresarFicha("Humano", "A1");
        tablero.ingresarFicha("Humano", "A4");
        tablero.ingresarFicha("Humano", "A7"); // molino protegido
        tablero.ingresarFicha("Humano", "G7"); // ficha libre
        tablero.ingresarFicha("Bot", "B2");

        BotFacil bot = new BotFacil(new Random(42L));
        assertEquals(DificultadBot.FACIL, bot.getDificultad());

        Posicion ingreso = bot.elegirPosicionIngreso(tablero, "Bot", "Humano");
        assertNotNull(ingreso);
        assertFalse(tablero.obtenerCasilla(ingreso).isOcupado());

        MovimientoBot mov = bot.elegirMovimiento(tablero, "Bot", "Humano");
        assertNotNull(mov);
        assertEquals(Posicion.B2, mov.getOrigen());
        assertTrue(tablero.obtenerCasilla(Posicion.B2).esPosicionAdyacente(mov.getDestino()));

        Posicion eliminable = bot.elegirFichaAEliminar(tablero, "Bot", "Humano");
        assertEquals(Posicion.G7, eliminable,
                "Solo debe elegir G7 porque A1-A4-A7 está protegido por molino");
    }

    @Test
    void botIntermedioCompletaMolinoPropioYBloqueaAmenazaRival() {
        BotIntermedio bot = new BotIntermedio();
        assertEquals(DificultadBot.INTERMEDIO, bot.getDificultad());

        // Caso 1: Bot puede completar A1-A4-A7
        Tablero tableroCompletar = new Tablero();
        tableroCompletar.ingresarFicha("Bot", "A1");
        tableroCompletar.ingresarFicha("Bot", "A4");
        tableroCompletar.ingresarFicha("Humano", "G1");
        tableroCompletar.ingresarFicha("Humano", "G4");
        assertEquals(Posicion.A7, bot.elegirPosicionIngreso(tableroCompletar, "Bot", "Humano"));

        // Caso 2: Bot no tiene molino inmediato y debe bloquear G1-G4-G7 del rival
        Tablero tableroBloquear = new Tablero();
        tableroBloquear.ingresarFicha("Humano", "G1");
        tableroBloquear.ingresarFicha("Humano", "G4");
        tableroBloquear.ingresarFicha("Bot", "A1");
        assertEquals(Posicion.G7, bot.elegirPosicionIngreso(tableroBloquear, "Bot", "Humano"));
    }

    @Test
    void botIntermedioEjecutaTurnosAutomaticosYFormaMolinoContraHumano() throws RemoteException {
        assertTrue(juego.registrarNuevoJugador("Salvador", "pass"));
        assertTrue(juego.jugarContraBot("Salvador", "intermedio"));

        assertEquals(Fase.PRIMERA_FASE, juego.consultarFase());
        assertEquals("Salvador", juego.getTurnoDeJugador());

        // Humano coloca en A1 -> Bot juega automáticamente y devuelve el turno a Salvador
        assertTrue(juego.ingresarFicha("A1", "Salvador"));
        assertEquals("Salvador", juego.getTurnoDeJugador());
        assertEquals(1, juego.posicionesJugador("Salvador").length);
        assertEquals(1, juego.posicionesContrarias("Salvador").length);
    }
}
