package ar.edu.unlu.molino195157.Web.dto;

/**
 * Contratos JSON para creación/unión a salas y envío de jugadas.
 */
public final class Requests {

    private Requests() {
    }

    public record CrearSalaRequest(String alias, String modo) {
    }

    public record UnirseSalaRequest(String alias) {
    }

    public record PosicionRequest(String token, String posicion) {
    }

    public record MoverRequest(String token, String desde, String hasta) {
    }

    public record TokenRequest(String token) {
    }

    public record SesionSalaResponse(
            String codigo,
            String token,
            String miBando,
            EstadoSalaDTO estado
    ) {
    }
}
