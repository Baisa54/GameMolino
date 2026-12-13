package ar.edu.unlu.molino195157;

import ar.edu.unlu.molino195157.Modelo.Clases.Juego;
import ar.edu.unlu.molino195157.Modelo.Enums.Fase;
import ar.edu.unlu.molino195157.Modelo.Persistencia.IRepositorioJuego;
import ar.edu.unlu.molino195157.Modelo.Persistencia.RepositorioJuegoSerializado;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.rmi.RemoteException;

import static org.junit.jupiter.api.Assertions.*;

class MementoYPersistenciaTest {

    private Juego juego;

    @BeforeEach
    void setUp() throws RemoteException {
        juego = Juego.getInstancia();
        juego.reiniciar();
        juego.getJugadores().clear();
        juego.registrarNuevoJugador("Ana", "123");
        juego.registrarNuevoJugador("Luis", "123");
        juego.jugadorBlancas("Ana");
        juego.jugadorNegras("Luis");
    }

    @AfterEach
    void tearDown() throws RemoteException {
        juego.reiniciar();
        juego.getJugadores().clear();
    }

    @Test
    void mementoAislaEstadoProfundoYRestauraPartidaExacta() throws RemoteException {
        assertTrue(juego.ingresarFicha("A1", "Ana"));
        assertTrue(juego.ingresarFicha("G1", "Luis"));

        Juego.MementoJuego snapshot = juego.crearMemento();

        // Modificamos el estado posterior
        assertTrue(juego.ingresarFicha("D1", "Ana"));
        assertEquals(2, juego.posicionesJugador("Ana").length);
        assertEquals("Luis", juego.getTurnoDeJugador());

        // Restauramos
        juego.restaurarMemento(snapshot);

        assertEquals(Fase.PRIMERA_FASE, juego.consultarFase());
        assertEquals("Ana", juego.getTurnoDeJugador());
        assertEquals(1, juego.posicionesJugador("Ana").length);
        assertEquals("A1", juego.posicionesJugador("Ana")[0]);
        assertEquals(1, juego.posicionesJugador("Luis").length);
        assertEquals("G1", juego.posicionesJugador("Luis")[0]);
    }

    @Test
    void repositorioSerializadoGuardaYRecuperaJuegoEnArchivoTemporal(@TempDir Path tempDir) throws Exception {
        assertTrue(juego.ingresarFicha("B2", "Ana"));

        Path archivo = tempDir.resolve("partida_test.dat");
        IRepositorioJuego repositorio = new RepositorioJuegoSerializado(archivo.toString());
        assertTrue(repositorio.guardar(juego));

        Juego cargado = repositorio.cargar().orElseThrow();
        assertSame(Juego.getInstancia(), cargado, "readResolve debe mantener la unicidad del Singleton");
        assertEquals(1, cargado.posicionesJugador("Ana").length);
        assertEquals("B2", cargado.posicionesJugador("Ana")[0]);
    }
}
