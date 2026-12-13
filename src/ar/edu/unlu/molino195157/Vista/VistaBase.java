package ar.edu.unlu.molino195157.Vista;

import ar.edu.unlu.molino195157.Controlador.Controlador;

import javax.swing.*;
import java.awt.*;

public abstract class VistaBase extends JFrame implements IVista {
    protected Controlador controlador;
    protected PanelTableroGrafico panelTableroGrafico;
    protected JPanel panelTablero;

    protected final JPanel construirTableroBase() {
        if (panelTableroGrafico == null) {
            panelTableroGrafico = new PanelTableroGrafico();
            panelTablero = panelTableroGrafico;
        }
        panelTableroGrafico.setInteractivo(esTableroInteractivo());
        panelTableroGrafico.setOnCasillaClick(this::alHacerClickEnCasilla);
        return panelTablero;
    }

    protected boolean esTableroInteractivo() {
        return true;
    }

    protected abstract void alHacerClickEnCasilla(String posicion);

    @Override
    public void setControlador(Controlador controlador) {
        this.controlador = controlador;
    }

    @Override
    public void iniciar() {
        setVisible(true);
    }

    @Override
    public void mostrarFichaIngresada(String posicion, Color color) {
        if (panelTableroGrafico != null) {
            panelTableroGrafico.colocarFicha(posicion, color);
        }
    }

    @Override
    public void mostrarFichaMovida(String desde, String hasta, Color color) {
        if (panelTableroGrafico != null) {
            panelTableroGrafico.moverFicha(desde, hasta, color);
        }
    }

    @Override
    public void mostrarFichaEliminada(String posicion) {
        if (panelTableroGrafico != null) {
            panelTableroGrafico.eliminarFicha(posicion);
        }
    }

    @Override
    public void reiniciarTablero() {
        if (panelTableroGrafico != null) {
            panelTableroGrafico.reiniciar();
        }
        mostrarMensaje("El tablero ha sido reiniciado.");
    }
}
