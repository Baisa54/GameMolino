package ar.edu.unlu.molino195157.Vista;

import ar.edu.unlu.molino195157.Controlador.Controlador;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public abstract class VistaBase extends JFrame implements IVista {
    protected static final String[][] DISENO_TABLERO = {
            {"A1", "—", "—", "D1", "—", "—", "G1"},
            {"|", "B2", "—", "D2", "—", "F2", "|"},
            {"|", "|", "C3", "D3", "E3", "|", "|"},
            {"A4", "B4", "C4", "", "E4", "F4", "G4"},
            {"|", "|", "C5", "D5", "E5", "|", "|"},
            {"|", "B6", "—", "D6", "—", "F6", "|"},
            {"A7", "—", "—", "D7", "—", "—", "G7"}
    };

    protected Controlador controlador;
    protected final Map<String, JButton> botonesPorPosicion = new HashMap<>();
    protected JPanel panelTablero;

    protected final JPanel construirTableroBase() {
        if (panelTablero == null) {
            panelTablero = new JPanel(new GridLayout(7, 7));
            panelTablero.setPreferredSize(new Dimension(450, 450));
        } else {
            panelTablero.removeAll();
            panelTablero.setLayout(new GridLayout(7, 7));
        }
        botonesPorPosicion.clear();

        for (int i = 0; i < 7; i++) {
            for (int j = 0; j < 7; j++) {
                String celda = DISENO_TABLERO[i][j];
                switch (celda) {
                    case "—" -> panelTablero.add(new PanelLinea(true, false));
                    case "|" -> panelTablero.add(new PanelLinea(false, true));
                    case "" -> panelTablero.add(new JPanel());
                    default -> {
                        JButton boton = crearBotonCasillaBase(celda);
                        configurarBotonCasilla(boton, celda);
                        botonesPorPosicion.put(celda, boton);
                        panelTablero.add(boton);
                    }
                }
            }
        }

        panelTablero.revalidate();
        panelTablero.repaint();
        return panelTablero;
    }

    private JButton crearBotonCasillaBase(String posicion) {
        JButton boton = new JButton(posicion);
        boton.setFocusable(false);
        boton.setContentAreaFilled(false);
        boton.setOpaque(true);
        boton.setBackground(Color.GRAY);
        boton.setForeground(new Color(0x0077FF));
        boton.setBorderPainted(false);
        boton.setFocusPainted(false);
        return boton;
    }

    protected abstract void configurarBotonCasilla(JButton boton, String posicion);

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
        JButton boton = botonesPorPosicion.get(posicion);
        if (boton != null) {
            boton.setBackground(color);
        }
    }

    @Override
    public void mostrarFichaMovida(String desde, String hasta, Color color) {
        JButton bDesde = botonesPorPosicion.get(desde);
        JButton bHasta = botonesPorPosicion.get(hasta);
        if (bDesde != null && bHasta != null) {
            bDesde.setBackground(Color.GRAY);
            bDesde.setText(desde);
            bHasta.setBackground(color);
        } else {
            mostrarMensaje("Error al mover ficha");
        }
    }

    @Override
    public void mostrarFichaEliminada(String posicion) {
        JButton boton = botonesPorPosicion.get(posicion);
        if (boton != null) {
            boton.setText(posicion);
            boton.setBackground(Color.GRAY);
        }
    }

    @Override
    public void reiniciarTablero() {
        for (Map.Entry<String, JButton> entry : botonesPorPosicion.entrySet()) {
            entry.getValue().setText(entry.getKey());
            entry.getValue().setBackground(Color.GRAY);
        }
        mostrarMensaje("El tablero ha sido reiniciado.");
    }
}
