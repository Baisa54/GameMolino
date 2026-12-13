package ar.edu.unlu.molino195157.Modelo.Clases;

import java.io.Serializable;
import java.util.Objects;

public class CombinacionDeMolino implements Serializable {

    //-------------------------------------------------------------------------------------
    // Atributos
    //-------------------------------------------------------------------------------------

    private Casilla p1;
    private Casilla p2;
    private Casilla p3;
    private boolean combinacionMolinoOcupada;

    //-------------------------------------------------------------------------------------
    // Constructor
    //-------------------------------------------------------------------------------------

    public CombinacionDeMolino(Casilla p1, Casilla p2, Casilla p3) {
        this.p1 = p1;
        this.p2 = p2;
        this.p3 = p3;
        this.combinacionMolinoOcupada = false;
    }

    //-------------------------------------------------------------------------------------
    // Getters y Setters
    //-------------------------------------------------------------------------------------

    public boolean isCombinacionMolinoOcupada() {
        return this.combinacionMolinoOcupada;
    }

    public Casilla[] getCasillas() {
        return new Casilla[] { p1, p2, p3 };
    }

    //-------------------------------------------------------------------------------------
    // Metodos
    //-------------------------------------------------------------------------------------

    public boolean contieneCasilla(Casilla casilla) {
        return casilla != null && (p1 == casilla || p2 == casilla || p3 == casilla);
    }

    public boolean estaFormandoMolino() {
        return p1.isOcupado() && p2.isOcupado() && p3.isOcupado()
                && Objects.equals(p1.getBando(), p2.getBando())
                && Objects.equals(p2.getBando(), p3.getBando());
    }

    public boolean estaFormandoMolinoDe(String bando) {
        return bando != null && estaFormandoMolino() && Objects.equals(p1.getBando(), bando);
    }

    public boolean isMolino() {
        if (p1.isOcupado() && p2.isOcupado() && p3.isOcupado()) {
            if (p1.getBando().equals(p2.getBando()) && p2.getBando().equals(p3.getBando())) {
                this.combinacionMolinoOcupada = true;
                return true;
            }
        }
        return false;
    }

    public void actualizarEstado() {
        if (p1.isOcupado() && p2.isOcupado() && p3.isOcupado()) {
            if (p1.getBando().equals(p2.getBando()) && p2.getBando().equals(p3.getBando())) {
                //this.combinacionMolinoOcupada = true;
            } else {
                this.combinacionMolinoOcupada = false;
            }
        } else {
            this.combinacionMolinoOcupada = false;
        }
    }
}
