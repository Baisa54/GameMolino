package ar.edu.unlu.molino195157.Modelo.Bot;

import java.util.Locale;

public enum DificultadBot {
    FACIL,
    INTERMEDIO;

    public static DificultadBot fromString(String valor) {
        if (valor == null) {
            return null;
        }
        String normalizado = valor.trim().toLowerCase(Locale.ROOT);
        return switch (normalizado) {
            case "facil", "fácil", "easy" -> FACIL;
            case "intermedio", "medio", "medium" -> INTERMEDIO;
            default -> null;
        };
    }
}
