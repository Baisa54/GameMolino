package ar.edu.unlu.molino195157.Modelo.Bot;

import ar.edu.unlu.molino195157.Modelo.Clases.Casilla;
import ar.edu.unlu.molino195157.Modelo.Clases.Tablero;
import ar.edu.unlu.molino195157.Modelo.Enums.Posicion;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Estrategia intermedia: prioriza completar molinos propios, bloquear molinos
 * rivales, conservar molinos activos y dominar intersecciones de mayor conectividad.
 */
public class BotIntermedio implements EstrategiaBot {
    private static final long serialVersionUID = 1L;

    @Override
    public Posicion elegirPosicionIngreso(Tablero tablero, String aliasBot, String aliasRival) {
        List<Posicion> libres = tablero.obtenerPosicionesLibres();
        if (libres.isEmpty()) {
            return null;
        }

        // 1. Completar molino propio
        Posicion completar = buscarCasillaCritica(tablero, libres, aliasBot, aliasRival);
        if (completar != null) {
            return completar;
        }

        // 2. Bloquear molino inminente del rival
        Posicion bloquear = buscarCasillaCritica(tablero, libres, aliasRival, aliasBot);
        if (bloquear != null) {
            return bloquear;
        }

        // 3. Avanzar líneas propias (1 ficha propia + 2 libres) ponderado por conectividad
        Posicion mejorLinea = null;
        int mejorPuntaje = Integer.MIN_VALUE;
        for (Posicion candidata : libres) {
            int puntaje = conectividad(tablero, candidata) * 10;
            for (Posicion[] trio : tablero.getCombinacionesMolinoPosiciones()) {
                if (!contiene(trio, candidata)) {
                    continue;
                }
                ConteoLinea conteo = contarLinea(tablero, trio, aliasBot, aliasRival, null, null);
                if (conteo.propias == 1 && conteo.rivales == 0) {
                    puntaje += 25;
                } else if (conteo.propias == 0 && conteo.rivales == 1) {
                    puntaje += 10;
                }
            }
            if (puntaje > mejorPuntaje) {
                mejorPuntaje = puntaje;
                mejorLinea = candidata;
            }
        }
        return mejorLinea != null ? mejorLinea : libres.get(0);
    }

    @Override
    public MovimientoBot elegirMovimiento(Tablero tablero, String aliasBot, String aliasRival) {
        List<MovimientoBot> legales = obtenerMovimientosLegales(tablero, aliasBot);
        if (legales.isEmpty()) {
            return null;
        }

        MovimientoBot mejor = null;
        int mejorPuntaje = Integer.MIN_VALUE;

        for (MovimientoBot mov : legales) {
            int puntaje = 0;

            boolean formaMolino = formsMillWithMove(tablero, mov, aliasBot, aliasRival);
            if (formaMolino) {
                puntaje += 1000;
            }

            if (blocksRivalThreatOnDestination(tablero, mov.getDestino(), aliasRival, aliasBot)) {
                puntaje += 400;
            }

            // Evitar desarmar un molino existente salvo que forme otro o no haya alternativa
            if (tablero.estaEnMolino(mov.getOrigen()) && !formaMolino) {
                puntaje -= 120;
            }

            // Valorar construir líneas con 2 fichas propias tras mover
            puntaje += contarNuevasAmenazas(tablero, mov, aliasBot, aliasRival) * 45;
            puntaje += conectividad(tablero, mov.getDestino()) * 8;

            if (puntaje > mejorPuntaje) {
                mejorPuntaje = puntaje;
                mejor = mov;
            }
        }

        return mejor != null ? mejor : legales.get(0);
    }

    @Override
    public Posicion elegirFichaAEliminar(Tablero tablero, String aliasBot, String aliasRival) {
        List<Posicion> candidatas = new ArrayList<>();
        for (Posicion pos : Posicion.values()) {
            if (pos != Posicion.POSICION_NULA && tablero.puedeEliminarseFicha(aliasBot, pos)) {
                candidatas.add(pos);
            }
        }
        if (candidatas.isEmpty()) {
            return null;
        }

        Posicion mejor = null;
        int mejorPuntaje = Integer.MIN_VALUE;

        for (Posicion pos : candidatas) {
            int puntaje = conectividad(tablero, pos) * 10;

            // Priorizar piezas rivales que forman amenaza (2 rivales + 1 libre)
            for (Posicion[] trio : tablero.getCombinacionesMolinoPosiciones()) {
                if (!contiene(trio, pos)) {
                    continue;
                }
                ConteoLinea conteo = contarLinea(tablero, trio, aliasRival, aliasBot, null, null);
                if (conteo.propias == 2 && conteo.libres == 1) {
                    puntaje += 300;
                } else if (conteo.propias == 1 && conteo.rivales == 0) {
                    puntaje += 30;
                }
            }

            if (puntaje > mejorPuntaje) {
                mejorPuntaje = puntaje;
                mejor = pos;
            }
        }

        return mejor != null ? mejor : candidatas.get(0);
    }

    @Override
    public DificultadBot getDificultad() {
        return DificultadBot.INTERMEDIO;
    }

    private Posicion buscarCasillaCritica(Tablero tablero, List<Posicion> libres, String objetivo, String otro) {
        Posicion mejor = null;
        int mejorConectividad = -1;
        for (Posicion[] trio : tablero.getCombinacionesMolinoPosiciones()) {
            ConteoLinea conteo = contarLinea(tablero, trio, objetivo, otro, null, null);
            if (conteo.propias == 2 && conteo.libres == 1) {
                for (Posicion p : trio) {
                    if (libres.contains(p)) {
                        int conn = conectividad(tablero, p);
                        if (conn > mejorConectividad) {
                            mejorConectividad = conn;
                            mejor = p;
                        }
                    }
                }
            }
        }
        return mejor;
    }

    private List<MovimientoBot> obtenerMovimientosLegales(Tablero tablero, String aliasBot) {
        List<MovimientoBot> movimientos = new ArrayList<>();
        for (Posicion pos : Posicion.values()) {
            if (pos == Posicion.POSICION_NULA) {
                continue;
            }
            Casilla casilla = tablero.obtenerCasilla(pos);
            if (casilla.isOcupado() && Objects.equals(aliasBot, casilla.getBando())) {
                for (Posicion destino : tablero.obtenerPosicionesAdyacentesLibres(pos)) {
                    movimientos.add(new MovimientoBot(pos, destino));
                }
            }
        }
        return movimientos;
    }

    private boolean formsMillWithMove(Tablero tablero, MovimientoBot mov, String aliasBot, String aliasRival) {
        for (Posicion[] trio : tablero.getCombinacionesMolinoPosiciones()) {
            if (!contiene(trio, mov.getDestino())) {
                continue;
            }
            ConteoLinea conteo = contarLinea(tablero, trio, aliasBot, aliasRival, mov.getOrigen(), mov.getDestino());
            if (conteo.propias == 3) {
                return true;
            }
        }
        return false;
    }

    private boolean blocksRivalThreatOnDestination(Tablero tablero, Posicion destino, String aliasRival, String aliasBot) {
        for (Posicion[] trio : tablero.getCombinacionesMolinoPosiciones()) {
            if (!contiene(trio, destino)) {
                continue;
            }
            ConteoLinea conteo = contarLinea(tablero, trio, aliasRival, aliasBot, null, null);
            if (conteo.propias == 2 && conteo.libres == 1) {
                return true;
            }
        }
        return false;
    }

    private int contarNuevasAmenazas(Tablero tablero, MovimientoBot mov, String aliasBot, String aliasRival) {
        int amenazas = 0;
        for (Posicion[] trio : tablero.getCombinacionesMolinoPosiciones()) {
            if (!contiene(trio, mov.getDestino())) {
                continue;
            }
            ConteoLinea conteo = contarLinea(tablero, trio, aliasBot, aliasRival, mov.getOrigen(), mov.getDestino());
            if (conteo.propias == 2 && conteo.libres == 1) {
                amenazas++;
            }
        }
        return amenazas;
    }

    private ConteoLinea contarLinea(
            Tablero tablero,
            Posicion[] trio,
            String bandoPropio,
            String bandoRival,
            Posicion simularVaciar,
            Posicion simularOcuparPorPropio) {
        int propias = 0;
        int rivales = 0;
        int libres = 0;
        for (Posicion p : trio) {
            if (p == simularVaciar) {
                libres++;
            } else if (p == simularOcuparPorPropio) {
                propias++;
            } else {
                Casilla casilla = tablero.obtenerCasilla(p);
                if (!casilla.isOcupado()) {
                    libres++;
                } else if (Objects.equals(bandoPropio, casilla.getBando())) {
                    propias++;
                } else if (Objects.equals(bandoRival, casilla.getBando())) {
                    rivales++;
                } else {
                    rivales++;
                }
            }
        }
        return new ConteoLinea(propias, rivales, libres);
    }

    private boolean contiene(Posicion[] trio, Posicion buscada) {
        return trio[0] == buscada || trio[1] == buscada || trio[2] == buscada;
    }

    private int conectividad(Tablero tablero, Posicion posicion) {
        return tablero.obtenerCasilla(posicion).getListaAdyacente().size();
    }

    private static class ConteoLinea {
        final int propias;
        final int rivales;
        final int libres;

        ConteoLinea(int propias, int rivales, int libres) {
            this.propias = propias;
            this.rivales = rivales;
            this.libres = libres;
        }
    }
}
