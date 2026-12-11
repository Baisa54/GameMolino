package ar.edu.unlu.molino195157.Modelo.Persistencia;

import ar.edu.unlu.molino195157.Modelo.Clases.Juego;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

public class RepositorioJuegoSerializado implements IRepositorioJuego {
    private final String rutaArchivo;
    private final Serializador serializador;

    public RepositorioJuegoSerializado(String rutaArchivo) {
        this.rutaArchivo = rutaArchivo;
        this.serializador = new Serializador(rutaArchivo);
    }

    @Override
    public Optional<Juego> cargar() {
        if (rutaArchivo == null || !Files.exists(Path.of(rutaArchivo))) {
            return Optional.empty();
        }
        Object recuperado = serializador.readFirstObject();
        if (recuperado instanceof Juego juego) {
            return Optional.of(juego);
        }
        return Optional.empty();
    }

    @Override
    public boolean guardar(Juego juego) {
        if (juego == null) {
            return false;
        }
        return serializador.writeOneObject(juego);
    }
}
