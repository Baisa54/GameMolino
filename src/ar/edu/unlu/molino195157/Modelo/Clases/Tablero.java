package ar.edu.unlu.molino195157.Modelo.Clases;

import ar.edu.unlu.molino195157.Modelo.Enums.Posicion;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class Tablero implements Serializable {
    //-------------------------------------------------------------------------------------
    // Atributos
    //-------------------------------------------------------------------------------------

    // atributos de clase
    private TransformadorDePosiciones tdp;

    // atributos propios
    private HashMap<Posicion, Casilla> Casillas;
    private List<CombinacionDeMolino> molinos;
    private List<Posicion[]> combinacionesMolinoPosiciones;


    //-------------------------------------------------------------------------------------
    // Constructor
    //-------------------------------------------------------------------------------------

    public Tablero()
    {
        this.Casillas = new HashMap<>();
        this.molinos = new ArrayList<>();
        this.combinacionesMolinoPosiciones = new ArrayList<>();
        this.tdp = new TransformadorDePosiciones();

        // Llenar el HashMap con objetos Casilla, su clave sera Posicion.

        for (Posicion posicion : Posicion.values())
        {
            Casillas.put(posicion, new Casilla());
        }

        //Molinos verticales
        registrarMolino(Posicion.A1, Posicion.A4, Posicion.A7);
        registrarMolino(Posicion.B2, Posicion.B4, Posicion.B6);
        registrarMolino(Posicion.C3, Posicion.C4, Posicion.C5);
        registrarMolino(Posicion.D1, Posicion.D2, Posicion.D3);
        registrarMolino(Posicion.D5, Posicion.D6, Posicion.D7);
        registrarMolino(Posicion.E3, Posicion.E4, Posicion.E5);
        registrarMolino(Posicion.F2, Posicion.F4, Posicion.F6);
        registrarMolino(Posicion.G1, Posicion.G4, Posicion.G7);

        //Molinos horizontales
        registrarMolino(Posicion.A1, Posicion.D1, Posicion.G1);
        registrarMolino(Posicion.B2, Posicion.D2, Posicion.F2);
        registrarMolino(Posicion.C3, Posicion.D3, Posicion.E3);
        registrarMolino(Posicion.C5, Posicion.D5, Posicion.E5);
        registrarMolino(Posicion.A7, Posicion.D7, Posicion.G7);
        registrarMolino(Posicion.B6, Posicion.D6, Posicion.F6);
        registrarMolino(Posicion.A4, Posicion.B4, Posicion.C4);
        registrarMolino(Posicion.E4, Posicion.F4, Posicion.G4);

        //Molinos Diagonales
        registrarMolino(Posicion.A7, Posicion.B6, Posicion.C5);
        registrarMolino(Posicion.A1, Posicion.B2, Posicion.C3);
        registrarMolino(Posicion.E3, Posicion.F2, Posicion.G1);
        registrarMolino(Posicion.E5, Posicion.F6, Posicion.G7);

        // Establecer adyacentes para cada casilla
        obtenerCasilla(Posicion.A1).setListaAdyascenteAdyascente(Posicion.A4, Posicion.D1);
        obtenerCasilla(Posicion.A4).setListaAdyascenteAdyascente(Posicion.A1, Posicion.A7, Posicion.B4);
        obtenerCasilla(Posicion.A7).setListaAdyascenteAdyascente(Posicion.A4, Posicion.D7);
        obtenerCasilla(Posicion.B2).setListaAdyascenteAdyascente(Posicion.D2, Posicion.B4);
        obtenerCasilla(Posicion.B4).setListaAdyascenteAdyascente(Posicion.A4, Posicion.B2, Posicion.B6, Posicion.C4);
        obtenerCasilla(Posicion.B6).setListaAdyascenteAdyascente(Posicion.B4, Posicion.D6);
        obtenerCasilla(Posicion.C3).setListaAdyascenteAdyascente(Posicion.D3, Posicion.C4);
        obtenerCasilla(Posicion.C4).setListaAdyascenteAdyascente(Posicion.B4, Posicion.C3, Posicion.C5);
        obtenerCasilla(Posicion.C5).setListaAdyascenteAdyascente(Posicion.C4, Posicion.D5);
        obtenerCasilla(Posicion.D1).setListaAdyascenteAdyascente(Posicion.A1, Posicion.D2, Posicion.G1);
        obtenerCasilla(Posicion.D2).setListaAdyascenteAdyascente(Posicion.B2, Posicion.D1, Posicion.F2, Posicion.D3);
        obtenerCasilla(Posicion.D3).setListaAdyascenteAdyascente(Posicion.D2, Posicion.C3, Posicion.E3);
        obtenerCasilla(Posicion.D5).setListaAdyascenteAdyascente(Posicion.C5, Posicion.D6, Posicion.E5);
        obtenerCasilla(Posicion.D6).setListaAdyascenteAdyascente(Posicion.B6, Posicion.D5, Posicion.D7, Posicion.F6);
        obtenerCasilla(Posicion.D7).setListaAdyascenteAdyascente(Posicion.A7, Posicion.G7, Posicion.D6);
        obtenerCasilla(Posicion.E3).setListaAdyascenteAdyascente(Posicion.D3, Posicion.E4);
        obtenerCasilla(Posicion.E4).setListaAdyascenteAdyascente(Posicion.E3, Posicion.E5, Posicion.F4);
        obtenerCasilla(Posicion.E5).setListaAdyascenteAdyascente(Posicion.E4, Posicion.D5);
        obtenerCasilla(Posicion.F2).setListaAdyascenteAdyascente(Posicion.D2, Posicion.F4);
        obtenerCasilla(Posicion.F4).setListaAdyascenteAdyascente(Posicion.E4, Posicion.G4, Posicion.F2, Posicion.F6);
        obtenerCasilla(Posicion.F6).setListaAdyascenteAdyascente(Posicion.D6, Posicion.F4);
        obtenerCasilla(Posicion.G1).setListaAdyascenteAdyascente(Posicion.D1, Posicion.G4);
        obtenerCasilla(Posicion.G4).setListaAdyascenteAdyascente(Posicion.G1, Posicion.F4, Posicion.G7);
        obtenerCasilla(Posicion.G7).setListaAdyascenteAdyascente(Posicion.D7, Posicion.G4);
    }

    //-------------------------------------------------------------------------------------
    // Getters y Setters
    //-------------------------------------------------------------------------------------

    //-------------------------------------------------------------------------------------
    // Metodos
    //-------------------------------------------------------------------------------------

    public Posicion transformarPosicion(String posicion)
    {
        return this.tdp.stringToPosicion(posicion);
    }

    public Casilla obtenerCasilla(Posicion posicion)
    {
        return Casillas.get(posicion);
    }

    public Boolean ingresarFicha (String alias, String posicion)
    {
        Posicion posicionVariableLocal = this.tdp.stringToPosicion(posicion);
        if (posicionVariableLocal == Posicion.POSICION_NULA) return false;

        if (!obtenerCasilla(posicionVariableLocal).isOcupado())
        {
            obtenerCasilla(posicionVariableLocal).asignarCasillaConFicha(alias);
            return true;
        }
        return false;
    }

    public Boolean moverFicha (String alias, String posicionA, String posicionB)
    {
        Posicion posicionVariableLocalA = this.tdp.stringToPosicion(posicionA);
        Posicion posicionVariableLocalB = this.tdp.stringToPosicion(posicionB);

        if (posicionVariableLocalA == Posicion.POSICION_NULA) return false;
        if (posicionVariableLocalB == Posicion.POSICION_NULA) return false;

        if (obtenerCasilla(posicionVariableLocalA).isOcupado() && !obtenerCasilla(posicionVariableLocalB).isOcupado() && obtenerCasilla(posicionVariableLocalA).esPosicionAdyacente(posicionVariableLocalB))
        {
            if (Objects.equals(obtenerCasilla(posicionVariableLocalA).getBando(), alias))
            {
                obtenerCasilla(posicionVariableLocalB).asignarCasillaConFicha(obtenerCasilla(posicionVariableLocalA).getBando());
                obtenerCasilla(posicionVariableLocalA).eliminarFichaDeCasilla();
                actualizarMolinos();
                return true;
            }
            else
            {
                return false;
            }
        }
        else
        {
            return false;
        }
    }

    public Boolean eliminarFichaRival (String alias, String posicion)
    {
        Posicion posicionVariableLocal = this.tdp.stringToPosicion(posicion);
        if (posicionVariableLocal == Posicion.POSICION_NULA) return false;

        if (obtenerCasilla(posicionVariableLocal).isOcupado() && !Objects.equals(obtenerCasilla(posicionVariableLocal).getBando(), alias))
        {
            obtenerCasilla(posicionVariableLocal).eliminarFichaDeCasilla();
            actualizarMolinos();
            return true;
        }
        else
        {
            return false;
        }
    }

    public boolean verificarSiHayMolino()
    {
        for (CombinacionDeMolino molino : molinos)
        {
            if (!molino.isCombinacionMolinoOcupada() && molino.isMolino())
            {
                return true;
            }
        }
        return false;
    }

    private void actualizarMolinos() {
        for (CombinacionDeMolino molino : molinos) {
            molino.actualizarEstado();
        }
    }

    private void registrarMolino(Posicion p1, Posicion p2, Posicion p3) {
        molinos.add(new CombinacionDeMolino(obtenerCasilla(p1), obtenerCasilla(p2), obtenerCasilla(p3)));
        combinacionesMolinoPosiciones.add(new Posicion[] { p1, p2, p3 });
    }

    public List<Posicion[]> getCombinacionesMolinoPosiciones() {
        return Collections.unmodifiableList(combinacionesMolinoPosiciones);
    }

    public boolean estaEnMolino(Posicion posicion) {
        if (posicion == null || posicion == Posicion.POSICION_NULA) {
            return false;
        }
        Casilla casilla = obtenerCasilla(posicion);
        if (casilla == null || !casilla.isOcupado()) {
            return false;
        }
        for (CombinacionDeMolino molino : molinos) {
            if (molino.contieneCasilla(casilla) && molino.estaFormandoMolino()) {
                return true;
            }
        }
        return false;
    }

    public boolean todasLasFichasEnMolino(String alias) {
        if (alias == null) {
            return false;
        }
        int cantidadFichas = 0;
        for (Posicion pos : Posicion.values()) {
            if (pos == Posicion.POSICION_NULA) {
                continue;
            }
            Casilla casilla = obtenerCasilla(pos);
            if (casilla.isOcupado() && Objects.equals(alias, casilla.getBando())) {
                cantidadFichas++;
                if (!estaEnMolino(pos)) {
                    return false;
                }
            }
        }
        return cantidadFichas > 0;
    }

    public boolean puedeEliminarseFicha(String aliasAtacante, Posicion posicion) {
        if (aliasAtacante == null || posicion == null || posicion == Posicion.POSICION_NULA) {
            return false;
        }
        Casilla casilla = obtenerCasilla(posicion);
        if (casilla == null || !casilla.isOcupado() || Objects.equals(aliasAtacante, casilla.getBando())) {
            return false;
        }
        return !estaEnMolino(posicion) || todasLasFichasEnMolino(casilla.getBando());
    }

    public List<Posicion> obtenerPosicionesLibres() {
        List<Posicion> libres = new ArrayList<>();
        for (Posicion pos : Posicion.values()) {
            if (pos == Posicion.POSICION_NULA) {
                continue;
            }
            if (!obtenerCasilla(pos).isOcupado()) {
                libres.add(pos);
            }
        }
        return libres;
    }

    public List<Posicion> obtenerPosicionesAdyacentesLibres(Posicion origen) {
        if (origen == null || origen == Posicion.POSICION_NULA) {
            return Collections.emptyList();
        }
        Casilla casillaOrigen = obtenerCasilla(origen);
        if (casillaOrigen == null) {
            return Collections.emptyList();
        }
        List<Posicion> libres = new ArrayList<>();
        for (Posicion adyacente : casillaOrigen.getListaAdyacente()) {
            if (!obtenerCasilla(adyacente).isOcupado()) {
                libres.add(adyacente);
            }
        }
        return libres;
    }

    public boolean tieneMovimientosDisponibles(String alias) {
        if (alias == null) {
            return false;
        }
        for (Posicion pos : Posicion.values()) {
            if (pos == Posicion.POSICION_NULA) {
                continue;
            }
            Casilla casilla = obtenerCasilla(pos);
            if (casilla.isOcupado() && Objects.equals(alias, casilla.getBando())) {
                if (!obtenerPosicionesAdyacentesLibres(pos).isEmpty()) {
                    return true;
                }
            }
        }
        return false;
    }

    public List<String> obtenerPosicionesEnMolino() {
        Set<String> enMolino = new LinkedHashSet<>();
        for (Posicion[] trio : combinacionesMolinoPosiciones) {
            Casilla c1 = obtenerCasilla(trio[0]);
            Casilla c2 = obtenerCasilla(trio[1]);
            Casilla c3 = obtenerCasilla(trio[2]);
            if (c1.isOcupado() && c2.isOcupado() && c3.isOcupado()
                    && Objects.equals(c1.getBando(), c2.getBando())
                    && Objects.equals(c2.getBando(), c3.getBando())) {
                enMolino.add(trio[0].name());
                enMolino.add(trio[1].name());
                enMolino.add(trio[2].name());
            }
        }
        return new ArrayList<>(enMolino);
    }

    public List<String> obtenerPosicionesDeAlias(String alias) {
        List<String> posiciones = new ArrayList<>();

        for (Posicion pos : Posicion.values()) {
            if (pos == Posicion.POSICION_NULA) {
                continue;
            }
            Casilla casilla = Casillas.get(pos);
            if (casilla.isOcupado() && Objects.equals(alias, casilla.getBando())) {
                posiciones.add(pos.toString()); // toString para obtener el nombre como "A1", "D4", etc.
            }
        }

        return posiciones;
    }
}
