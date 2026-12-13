package ar.edu.unlu.molino195157;

import ar.edu.unlu.molino195157.Modelo.Clases.Juego;
import ar.edu.unlu.molino195157.Modelo.Enums.Eventos;
import ar.edu.unlu.molino195157.Modelo.Enums.Fase;
import ar.edu.unlu.rmimvc.observer.IObservableRemoto;
import ar.edu.unlu.rmimvc.observer.IObservadorRemoto;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ReglasJuegoTest {

    private Juego juego;
    private final List<IObservadorRemoto> observadoresRegistrados = new ArrayList<>();

    @BeforeEach
    void setUp() throws RemoteException {
        juego = Juego.getInstancia();
        juego.reiniciar();
        juego.getJugadores().clear();
        juego.registrarNuevoJugador("Blancas", "123");
        juego.registrarNuevoJugador("Negras", "123");
    }

    @AfterEach
    void tearDown() throws RemoteException {
        for (IObservadorRemoto obs : observadoresRegistrados) {
            juego.removerObservador(obs);
        }
        observadoresRegistrados.clear();
        juego.reiniciar();
        juego.getJugadores().clear();
    }

    private List<Eventos> adjuntarObservador() throws RemoteException {
        List<Eventos> eventos = new ArrayList<>();
        IObservadorRemoto obs = new IObservadorRemoto() {
            @Override
            public void actualizar(IObservableRemoto observable, Object arg) {
                if (arg instanceof Eventos evento) {
                    eventos.add(evento);
                }
            }
        };
        juego.agregarObservador(obs);
        observadoresRegistrados.add(obs);
        return eventos;
    }

    @Test
    void singletonMantieneUnicidadInclusoAlDeserializar() throws Exception {
        assertSame(juego, Juego.getInstancia());

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(juego);
        }
        Juego deserializado;
        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()))) {
            deserializado = (Juego) ois.readObject();
        }
        assertSame(Juego.getInstancia(), deserializado);
    }

    @Test
    void pasaASegundaFaseTras18ColocacionesSinMolinos() throws RemoteException {
        assertTrue(juego.jugadorBlancas("Blancas"));
        assertTrue(juego.jugadorNegras("Negras"));
        assertEquals(Fase.PRIMERA_FASE, juego.consultarFase());

        String[] blancas = {"A1", "A4", "G7", "G4", "D2", "D3", "B6", "F6", "C3"};
        String[] negras  = {"G1", "D1", "A7", "D7", "B2", "F2", "B4", "C4", "E4"};

        for (int i = 0; i < 9; i++) {
            assertTrue(juego.ingresarFicha(blancas[i], "Blancas"), "Fallo ingreso blancas " + blancas[i]);
            assertTrue(juego.ingresarFicha(negras[i], "Negras"), "Fallo ingreso negras " + negras[i]);
        }

        assertEquals(Fase.SEGUNDA_FASE, juego.consultarFase());
        assertEquals("Blancas", juego.getTurnoDeJugador());
    }

    @Test
    void noPermiteEliminarFichaEnMolinoCuandoExisteFichaRivalLibre() throws RemoteException {
        juego.jugadorBlancas("Blancas");
        juego.jugadorNegras("Negras");

        assertTrue(juego.ingresarFicha("A1", "Blancas"));
        assertTrue(juego.ingresarFicha("G1", "Negras"));
        assertTrue(juego.ingresarFicha("A4", "Blancas"));
        assertTrue(juego.ingresarFicha("G4", "Negras"));
        assertTrue(juego.ingresarFicha("B2", "Blancas"));
        assertTrue(juego.ingresarFicha("G7", "Negras")); // Molino G1-G4-G7
        assertTrue(juego.eliminarFicha("B2", "Negras"));

        assertTrue(juego.ingresarFicha("D2", "Blancas"));
        assertTrue(juego.ingresarFicha("E4", "Negras")); // Ficha rival libre fuera de molino

        assertTrue(juego.ingresarFicha("A7", "Blancas")); // Molino A1-A4-A7
        assertTrue(juego.consultarModoEliminar());

        assertFalse(juego.eliminarFicha("G1", "Blancas"),
                "G1 está protegido por molino mientras E4 está fuera de molino");
        assertTrue(juego.eliminarFicha("E4", "Blancas"),
                "E4 sí puede eliminarse al no formar parte de ningún molino");
    }

    @Test
    void permiteEliminarFichaDeMolinoSiTodasLasRivalesEstanEnMolino() throws RemoteException {
        juego.jugadorBlancas("Blancas");
        juego.jugadorNegras("Negras");

        assertTrue(juego.ingresarFicha("A1", "Blancas"));
        assertTrue(juego.ingresarFicha("G1", "Negras"));
        assertTrue(juego.ingresarFicha("A4", "Blancas"));
        assertTrue(juego.ingresarFicha("G4", "Negras"));
        assertTrue(juego.ingresarFicha("B2", "Blancas"));
        assertTrue(juego.ingresarFicha("G7", "Negras")); // Negras queda con todas sus fichas en molino
        assertTrue(juego.eliminarFicha("B2", "Negras"));

        assertTrue(juego.ingresarFicha("A7", "Blancas")); // Molino A1-A4-A7
        assertTrue(juego.consultarModoEliminar());
        assertTrue(juego.eliminarFicha("G7", "Blancas"),
                "Debe permitir eliminar G7 porque todas las fichas de Negras pertenecen a un molino");
    }

    @Test
    void jugadorSinMovimientosEnSegundaFasePierdePorBloqueo() throws RemoteException {
        List<Eventos> eventos = adjuntarObservador();
        juego.jugadorBlancas("Blancas");
        juego.jugadorNegras("Negras");

        // Blancas ocupará {B2, D2, F2, A4, D1, G4, D7, D6, F4} (9 fichas)
        // Negras colocará {F6, D5} + {A1, G1, A7} + {B4, B6, E5, E4}
        assertTrue(juego.ingresarFicha("B2", "Blancas"));
        assertTrue(juego.ingresarFicha("F6", "Negras"));
        assertTrue(juego.ingresarFicha("D2", "Blancas"));
        assertTrue(juego.ingresarFicha("D5", "Negras"));
        assertTrue(juego.ingresarFicha("F2", "Blancas")); // Molino #1 B2-D2-F2
        assertTrue(juego.eliminarFicha("F6", "Blancas")); // Captura 1

        assertTrue(juego.ingresarFicha("A1", "Negras"));
        assertTrue(juego.ingresarFicha("A4", "Blancas"));
        assertTrue(juego.ingresarFicha("G1", "Negras"));
        assertTrue(juego.ingresarFicha("D1", "Blancas"));
        assertTrue(juego.ingresarFicha("A7", "Negras"));
        assertTrue(juego.ingresarFicha("G4", "Blancas"));
        assertTrue(juego.ingresarFicha("B4", "Negras"));
        assertTrue(juego.ingresarFicha("D7", "Blancas"));
        assertTrue(juego.ingresarFicha("B6", "Negras"));
        assertTrue(juego.ingresarFicha("D6", "Blancas"));
        assertTrue(juego.ingresarFicha("E5", "Negras"));
        assertTrue(juego.ingresarFicha("F4", "Blancas"));
        assertTrue(juego.ingresarFicha("E4", "Negras"));

        assertEquals(Fase.SEGUNDA_FASE, juego.consultarFase());
        assertEquals(1, juego.consultarFichasEliminadas("Blancas"));

        // Blancas oscila D2 <-> D3 para capturar las 5 fichas móviles restantes (dejando a Negras con A1, G1, A7 bloqueadas)
        String[] objetivos = {"D5", "B4", "B6", "E5"};
        for (String objetivo : objetivos) {
            assertTrue(juego.moverFicha("D2", "D3", "Blancas"));
            assertTrue(juego.moverFicha("E4", "E3", "Negras"));
            assertTrue(juego.moverFicha("D3", "D2", "Blancas"));
            assertTrue(juego.eliminarFicha(objetivo, "Blancas"));
            assertTrue(juego.moverFicha("E3", "E4", "Negras"));
        }

        // Última captura: queda E3 solamente fuera de las esquinas bloqueadas A1, G1, A7
        assertTrue(juego.moverFicha("D2", "D3", "Blancas"));
        assertTrue(juego.moverFicha("E4", "E3", "Negras"));
        assertTrue(juego.moverFicha("D3", "D2", "Blancas"));
        assertTrue(juego.eliminarFicha("E3", "Blancas")); // Captura #6 (< 7) -> turno de Negras sin movimientos

        assertEquals(6, juego.consultarFichasEliminadas("Blancas"),
                "Debe ganar por bloqueo con 6 capturas, antes de llegar a 7");
        assertEquals(Fase.FINALIZADO, juego.consultarFase());
        assertEquals("Blancas", juego.consultarGanador());
        assertTrue(eventos.contains(Eventos.GANADOR));
    }

    @Test
    void rendirseFinalizaPartidaYOtorgaVictoriaAlRival() throws RemoteException {
        List<Eventos> eventos = adjuntarObservador();
        juego.jugadorBlancas("Blancas");
        juego.jugadorNegras("Negras");

        assertTrue(juego.rendirse("Blancas"));
        assertEquals(Fase.FINALIZADO, juego.consultarFase());
        assertEquals("Negras", juego.consultarGanador());
        assertEquals(1, juego.buscarJugador("Negras").getPartidasGanadas());
        assertTrue(eventos.contains(Eventos.GANADOR));
    }
}
