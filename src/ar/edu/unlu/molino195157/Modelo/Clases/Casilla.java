package ar.edu.unlu.molino195157.Modelo.Clases;

import ar.edu.unlu.molino195157.Modelo.Enums.Posicion;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Casilla implements Serializable
{
    //-------------------------------------------------------------------------------------
    // Atributos
    //-------------------------------------------------------------------------------------

    private boolean ocupado;
    private String bando;
    private List<Posicion> listaAdyacente;

    //-------------------------------------------------------------------------------------
    // Constructor
    //-------------------------------------------------------------------------------------

    public Casilla()
    {
        this.ocupado = false;
    }

    //-------------------------------------------------------------------------------------
    // Getters y Setters
    //-------------------------------------------------------------------------------------

    public String getBando()
    {
        return this.bando;
    }

    public List<Posicion> getListaAdyacente()
    {
        return listaAdyacente == null ? Collections.emptyList() : Collections.unmodifiableList(listaAdyacente);
    }

    public void setListaAdyascenteAdyascente(Posicion p1, Posicion p2)
    {
        this.listaAdyacente = new ArrayList<>();
        this.listaAdyacente.add(p1);
        this.listaAdyacente.add(p2);
    }

    public void setListaAdyascenteAdyascente(Posicion p1, Posicion p2, Posicion p3)
    {
        this.listaAdyacente = new ArrayList<>();
        this.listaAdyacente.add(p1);
        this.listaAdyacente.add(p2);
        this.listaAdyacente.add(p3);
    }

    public void setListaAdyascenteAdyascente(Posicion p1, Posicion p2, Posicion p3, Posicion p4)
    {
        this.listaAdyacente = new ArrayList<>();
        this.listaAdyacente.add(p1);
        this.listaAdyacente.add(p2);
        this.listaAdyacente.add(p3);
        this.listaAdyacente.add(p4);
    }

    //-------------------------------------------------------------------------------------
    // Metodos
    //-------------------------------------------------------------------------------------

    public boolean isOcupado()
    {
        return this.ocupado;
    }

    public void asignarCasillaConFicha(String alias)
    {
        this.bando = alias;
        this.ocupado = true;
    }

    public void eliminarFichaDeCasilla()
    {
        this.ocupado = false;
        this.bando = null;
    }

    public boolean esPosicionAdyacente(Posicion posicion) {
        return listaAdyacente.contains(posicion);
    }
}
