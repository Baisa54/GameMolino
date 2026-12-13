package ar.edu.unlu.molino195157.Vista;

import ar.edu.unlu.molino195157.Modelo.Enums.Fase;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.util.Arrays;
import java.util.Collection;

/**
 * Interfaz gráfica principal moderna con tablero Graphics2D, HUD de partida
 * y flujo guiado automáticamente según la fase y el turno del juego.
 */
public class VistaGrafica extends VistaBase {
    private static final Color BG_OSCURO = new Color(0x0B1120);
    private static final Color BG_CARD = new Color(0x131C31);
    private static final Color BG_CARD_ALT = new Color(0x1E293B);
    private static final Color BORDE_SUAVE = new Color(0x283548);
    private static final Color TEXTO_PRIMARIO = new Color(0xF8FAFC);
    private static final Color TEXTO_SECUNDARIO = new Color(0x94A3B8);
    private static final Color ACENTO_PRIMARIO = new Color(0x2563EB);
    private static final Color ACENTO_BOT_FACIL = new Color(0x0D9488);
    private static final Color ACENTO_BOT_MEDIO = new Color(0x4F46E5);
    private static final Color ACENTO_PELIGRO = new Color(0x991B1B);
    private static final Color ACENTO_EXITO = new Color(0x059669);
    private static final Color ACENTO_ALERTA = new Color(0xD97706);

    private JPanel panelPrincipal;
    private CardLayout layoutAcciones;
    private JPanel contenedorAcciones;
    private JPanel panelInicio;
    private JPanel panelJuego;

    // HUD Superior
    private JLabel lblNombreBlancas;
    private JLabel lblStatsBlancas;
    private JLabel lblNombreNegras;
    private JLabel lblStatsNegras;
    private JLabel lblFaseActual;
    private JLabel lblEstadoTurno;
    private JPanel badgeEstadoCentral;

    // Contexto lateral de juego
    private JTextArea txtGuiaAccion;
    private JLabel lblSeleccionActual;
    private JButton btnCancelarSeleccion;

    // Registro de eventos
    private JTextArea areaChat;

    private String posicionOrigen = null;

    public VistaGrafica() {
        setTitle("El Molino — Nine Men's Morris");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1140, 720);
        setMinimumSize(new Dimension(980, 640));
        setLocationRelativeTo(null);

        panelPrincipal = new JPanel(new BorderLayout(12, 12));
        panelPrincipal.setBackground(BG_OSCURO);
        panelPrincipal.setBorder(new EmptyBorder(12, 12, 12, 12));

        construirTableroBase();
        JPanel panelHud = construirHudSuperior();
        construirPanelAcciones();
        JPanel panelMensajes = construirPanelMensajes();

        panelPrincipal.add(panelHud, BorderLayout.NORTH);
        panelPrincipal.add(contenedorAcciones, BorderLayout.WEST);
        panelPrincipal.add(panelTablero, BorderLayout.CENTER);
        panelPrincipal.add(panelMensajes, BorderLayout.EAST);

        setContentPane(panelPrincipal);
    }

    private JPanel construirHudSuperior() {
        JPanel hud = new JPanel(new GridLayout(1, 3, 12, 0));
        hud.setOpaque(false);

        lblNombreBlancas = crearLabel("Blancas · Esperando", Font.BOLD, 14, TEXTO_PRIMARIO);
        lblStatsBlancas = crearLabel("Por colocar: 9  |  Capturadas: 0", Font.PLAIN, 12, TEXTO_SECUNDARIO);
        JPanel cardBlancas = crearCardJugador("FICHAS BLANCAS", Color.WHITE, lblNombreBlancas, lblStatsBlancas);

        lblFaseActual = crearLabel("SIN COMENZAR", Font.BOLD, 12, new Color(0x38BDF8));
        lblFaseActual.setHorizontalAlignment(SwingConstants.CENTER);
        lblEstadoTurno = crearLabel("Conectate y elegí modo de juego", Font.BOLD, 15, TEXTO_PRIMARIO);
        lblEstadoTurno.setHorizontalAlignment(SwingConstants.CENTER);

        badgeEstadoCentral = new JPanel(new GridLayout(2, 1, 2, 2));
        badgeEstadoCentral.setBackground(BG_CARD);
        badgeEstadoCentral.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDE_SUAVE, 1, true),
                new EmptyBorder(10, 14, 10, 14)));
        badgeEstadoCentral.add(lblFaseActual);
        badgeEstadoCentral.add(lblEstadoTurno);

        lblNombreNegras = crearLabel("Negras · Esperando", Font.BOLD, 14, TEXTO_PRIMARIO);
        lblStatsNegras = crearLabel("Por colocar: 9  |  Capturadas: 0", Font.PLAIN, 12, TEXTO_SECUNDARIO);
        JPanel cardNegras = crearCardJugador("FICHAS NEGRAS", new Color(0x1E293B), lblNombreNegras, lblStatsNegras);

        hud.add(cardBlancas);
        hud.add(badgeEstadoCentral);
        hud.add(cardNegras);
        return hud;
    }

    private JPanel crearCardJugador(String titulo, Color colorFicha, JLabel lblNombre, JLabel lblStats) {
        JPanel card = new JPanel(new BorderLayout(10, 0));
        card.setBackground(BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDE_SUAVE, 1, true),
                new EmptyBorder(10, 14, 10, 14)));

        JPanel indicador = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(colorFicha);
                g2.fillOval(4, 6, 22, 22);
                g2.setColor(new Color(0x94A3B8));
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawOval(4, 6, 22, 22);
                g2.dispose();
            }
        };
        indicador.setOpaque(false);
        indicador.setPreferredSize(new Dimension(30, 34));

        JPanel textos = new JPanel(new GridLayout(3, 1, 0, 1));
        textos.setOpaque(false);
        JLabel lblTit = crearLabel(titulo, Font.BOLD, 10, TEXTO_SECUNDARIO);
        textos.add(lblTit);
        textos.add(lblNombre);
        textos.add(lblStats);

        card.add(indicador, BorderLayout.WEST);
        card.add(textos, BorderLayout.CENTER);
        return card;
    }

    private void construirPanelAcciones() {
        layoutAcciones = new CardLayout();
        contenedorAcciones = new JPanel(layoutAcciones);
        contenedorAcciones.setPreferredSize(new Dimension(235, 600));
        contenedorAcciones.setBackground(BG_CARD);
        contenedorAcciones.setBorder(new LineBorder(BORDE_SUAVE, 1, true));

        construirPanelInicio();
        construirPanelJuego();

        contenedorAcciones.add(panelInicio, "INICIO");
        contenedorAcciones.add(panelJuego, "JUEGO");
    }

    private void construirPanelInicio() {
        panelInicio = new JPanel();
        panelInicio.setLayout(new BoxLayout(panelInicio, BoxLayout.Y_AXIS));
        panelInicio.setBackground(BG_CARD);
        panelInicio.setBorder(new EmptyBorder(16, 16, 16, 16));

        JLabel titulo = crearLabel("EL MOLINO", Font.BOLD, 20, TEXTO_PRIMARIO);
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel subtitulo = crearLabel("Nine Men's Morris · MVC", Font.PLAIN, 12, TEXTO_SECUNDARIO);
        subtitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnRegistrarse = crearBoton("Registrarse", ACENTO_PRIMARIO);
        JButton btnIniciarSesion = crearBoton("Iniciar Sesión", BG_CARD_ALT);
        JButton btnElegirBlancas = crearBoton("Elegir Blancas", BG_CARD_ALT);
        JButton btnElegirNegras = crearBoton("Elegir Negras", BG_CARD_ALT);
        JButton btnBotFacil = crearBoton("Jugar vs Bot Fácil", ACENTO_BOT_FACIL);
        JButton btnBotMedio = crearBoton("Jugar vs Bot Medio", ACENTO_BOT_MEDIO);
        JButton btnContinuar = crearBoton("Continuar Partida", BG_CARD_ALT);
        JButton btnTop5 = crearBoton("Top 5 Ranking", BG_CARD_ALT);

        btnRegistrarse.addActionListener(e -> mostrarVentanaRegistro());
        btnIniciarSesion.addActionListener(e -> mostrarVentanaInicioSesion());
        btnElegirBlancas.addActionListener(e -> controlador.unirseAJuegoBlancas());
        btnElegirNegras.addActionListener(e -> controlador.unirseAJuegoNegras());
        btnBotFacil.addActionListener(e -> controlador.jugarContraBot("facil"));
        btnBotMedio.addActionListener(e -> controlador.jugarContraBot("intermedio"));
        btnContinuar.addActionListener(e -> controlador.cargarPartida());
        btnTop5.addActionListener(e -> controlador.top5());

        panelInicio.add(titulo);
        panelInicio.add(Box.createVerticalStrut(2));
        panelInicio.add(subtitulo);
        panelInicio.add(Box.createVerticalStrut(16));
        panelInicio.add(crearSeccionTitulo("CUENTA Y SALA"));
        panelInicio.add(Box.createVerticalStrut(8));
        panelInicio.add(btnRegistrarse);
        panelInicio.add(Box.createVerticalStrut(8));
        panelInicio.add(btnIniciarSesion);
        panelInicio.add(Box.createVerticalStrut(8));
        panelInicio.add(btnElegirBlancas);
        panelInicio.add(Box.createVerticalStrut(8));
        panelInicio.add(btnElegirNegras);
        panelInicio.add(Box.createVerticalStrut(16));
        panelInicio.add(crearSeccionTitulo("MODO SOLITARIO (IA)"));
        panelInicio.add(Box.createVerticalStrut(8));
        panelInicio.add(btnBotFacil);
        panelInicio.add(Box.createVerticalStrut(8));
        panelInicio.add(btnBotMedio);
        panelInicio.add(Box.createVerticalStrut(16));
        panelInicio.add(crearSeccionTitulo("ARCHIVO Y RANKING"));
        panelInicio.add(Box.createVerticalStrut(8));
        panelInicio.add(btnContinuar);
        panelInicio.add(Box.createVerticalStrut(8));
        panelInicio.add(btnTop5);
        panelInicio.add(Box.createVerticalGlue());
    }

    private void construirPanelJuego() {
        panelJuego = new JPanel(new BorderLayout(0, 14));
        panelJuego.setBackground(BG_CARD);
        panelJuego.setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel centroInfo = new JPanel();
        centroInfo.setLayout(new BoxLayout(centroInfo, BoxLayout.Y_AXIS));
        centroInfo.setOpaque(false);

        JLabel tituloPanel = crearLabel("PARTIDA ACTIVA", Font.BOLD, 16, TEXTO_PRIMARIO);
        tituloPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtGuiaAccion = new JTextArea("Esperando comienzo del turno...", 5, 16);
        txtGuiaAccion.setEditable(false);
        txtGuiaAccion.setLineWrap(true);
        txtGuiaAccion.setWrapStyleWord(true);
        txtGuiaAccion.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtGuiaAccion.setForeground(TEXTO_PRIMARIO);
        txtGuiaAccion.setBackground(BG_CARD_ALT);
        txtGuiaAccion.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDE_SUAVE, 1, true),
                new EmptyBorder(10, 12, 10, 12)));
        txtGuiaAccion.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtGuiaAccion.setMaximumSize(new Dimension(210, 160));

        lblSeleccionActual = crearLabel("Origen: —", Font.BOLD, 12, new Color(0x38BDF8));
        lblSeleccionActual.setAlignmentX(Component.LEFT_ALIGNMENT);

        btnCancelarSeleccion = crearBoton("Limpiar Selección", BG_CARD_ALT);
        btnCancelarSeleccion.setEnabled(false);
        btnCancelarSeleccion.addActionListener(e -> limpiarSeleccionLocal());

        JTextArea leyenda = new JTextArea(
                "Indicadores del tablero:\n"
                        + "• Azul: casilla seleccionada\n"
                        + "• Verde: destinos válidos\n"
                        + "• Dorado: molino activo");
        leyenda.setEditable(false);
        leyenda.setLineWrap(true);
        leyenda.setWrapStyleWord(true);
        leyenda.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        leyenda.setForeground(TEXTO_SECUNDARIO);
        leyenda.setBackground(BG_CARD);
        leyenda.setBorder(new EmptyBorder(10, 0, 0, 0));
        leyenda.setAlignmentX(Component.LEFT_ALIGNMENT);

        centroInfo.add(tituloPanel);
        centroInfo.add(Box.createVerticalStrut(12));
        centroInfo.add(crearSeccionTitulo("ACCIÓN ACTUAL"));
        centroInfo.add(Box.createVerticalStrut(6));
        centroInfo.add(txtGuiaAccion);
        centroInfo.add(Box.createVerticalStrut(12));
        centroInfo.add(lblSeleccionActual);
        centroInfo.add(Box.createVerticalStrut(8));
        centroInfo.add(btnCancelarSeleccion);
        centroInfo.add(Box.createVerticalStrut(12));
        centroInfo.add(leyenda);

        JButton btnRendirse = crearBoton("Rendirse", ACENTO_PELIGRO);
        btnRendirse.addActionListener(e -> {
            int opcion = JOptionPane.showConfirmDialog(
                    this,
                    "¿Estás seguro de que querés rendirte?",
                    "Confirmar Rendición",
                    JOptionPane.YES_NO_OPTION);
            if (opcion == JOptionPane.YES_OPTION) {
                controlador.rendirse();
            }
        });

        panelJuego.add(centroInfo, BorderLayout.CENTER);
        panelJuego.add(btnRendirse, BorderLayout.SOUTH);
    }

    private JPanel construirPanelMensajes() {
        JPanel panelMensajes = new JPanel(new BorderLayout(0, 8));
        panelMensajes.setPreferredSize(new Dimension(260, 600));
        panelMensajes.setBackground(BG_CARD);
        panelMensajes.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDE_SUAVE, 1, true),
                new EmptyBorder(12, 12, 12, 12)));

        JLabel titulo = crearLabel("REGISTRO DE EVENTOS", Font.BOLD, 12, TEXTO_SECUNDARIO);
        panelMensajes.add(titulo, BorderLayout.NORTH);

        areaChat = new JTextArea();
        areaChat.setEditable(false);
        areaChat.setLineWrap(true);
        areaChat.setWrapStyleWord(true);
        areaChat.setBackground(BG_OSCURO);
        areaChat.setForeground(new Color(0xCBD5E1));
        areaChat.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        areaChat.setBorder(new EmptyBorder(8, 8, 8, 8));

        JScrollPane scrollChat = new JScrollPane(areaChat);
        scrollChat.setBorder(new LineBorder(BORDE_SUAVE, 1, true));
        scrollChat.getViewport().setBackground(BG_OSCURO);

        panelMensajes.add(scrollChat, BorderLayout.CENTER);
        return panelMensajes;
    }

    private JLabel crearLabel(String texto, int estilo, int tamano, Color color) {
        JLabel label = new JLabel(texto);
        label.setFont(new Font("Segoe UI", estilo, tamano));
        label.setForeground(color);
        return label;
    }

    private JLabel crearSeccionTitulo(String texto) {
        JLabel label = crearLabel(texto, Font.BOLD, 10, TEXTO_SECUNDARIO);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JButton crearBoton(String texto, Color fondo) {
        JButton boton = new JButton(texto);
        boton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        boton.setBackground(fondo);
        boton.setForeground(TEXTO_PRIMARIO);
        boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(fondo.brighter(), 1, true),
                new EmptyBorder(9, 12, 9, 12)));
        boton.setOpaque(true);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.setMaximumSize(new Dimension(210, 38));
        boton.setAlignmentX(Component.LEFT_ALIGNMENT);
        return boton;
    }

    @Override
    protected void alHacerClickEnCasilla(String posicion) {
        if (controlador == null) {
            return;
        }
        if (!controlador.esMiTurno()) {
            mostrarMensaje("Esperá tu turno.");
            limpiarSeleccionLocal();
            return;
        }

        if (controlador.consultarModoEliminar()) {
            limpiarSeleccionLocal();
            controlador.eliminarFicha(posicion);
            return;
        }

        Fase fase = controlador.consultarFaseActual();
        if (fase == Fase.PRIMERA_FASE) {
            limpiarSeleccionLocal();
            controlador.ingresarFicha(posicion);
            return;
        }

        if (fase == Fase.SEGUNDA_FASE) {
            if (posicionOrigen == null) {
                if (controlador.esFichaPropia(posicion)) {
                    seleccionarFichaOrigen(posicion);
                } else {
                    mostrarMensaje("Seleccioná una ficha propia para mover.");
                }
            } else if (posicion.equalsIgnoreCase(posicionOrigen)) {
                limpiarSeleccionLocal();
            } else if (controlador.esFichaPropia(posicion)) {
                seleccionarFichaOrigen(posicion);
            } else {
                String origen = posicionOrigen;
                limpiarSeleccionLocal();
                controlador.moverFicha(origen, posicion);
            }
        }
    }

    private void seleccionarFichaOrigen(String posicion) {
        this.posicionOrigen = posicion;
        String[] destinos = controlador.consultarAdyacentesLibres(posicion);
        panelTableroGrafico.setSeleccion(posicion, Arrays.asList(destinos));
        lblSeleccionActual.setText("Origen: " + posicion + " (" + destinos.length + " libres)");
        btnCancelarSeleccion.setEnabled(true);
    }

    private void limpiarSeleccionLocal() {
        this.posicionOrigen = null;
        if (panelTableroGrafico != null) {
            panelTableroGrafico.limpiarSeleccion();
        }
        if (lblSeleccionActual != null) {
            lblSeleccionActual.setText("Origen: —");
        }
        if (btnCancelarSeleccion != null) {
            btnCancelarSeleccion.setEnabled(false);
        }
    }

    @Override
    public void actualizarEstadoVisual(
            String turnoActual,
            String miAlias,
            Color miColor,
            Fase fase,
            boolean modoEliminar,
            String jugadorBlancas,
            String jugadorNegras,
            int porColocarBlancas,
            int porColocarNegras,
            int eliminadasPorBlancas,
            int eliminadasPorNegras,
            String[] posicionesEnMolino) {
        SwingUtilities.invokeLater(() -> {
            String nomB = jugadorBlancas != null ? jugadorBlancas : "Esperando...";
            String nomN = jugadorNegras != null ? jugadorNegras : "Esperando...";
            if (miAlias != null && miAlias.equals(jugadorBlancas)) {
                nomB += " (Vos)";
            } else if (miAlias != null && miAlias.equals(jugadorNegras)) {
                nomN += " (Vos)";
            }
            lblNombreBlancas.setText(nomB);
            lblNombreNegras.setText(nomN);
            lblStatsBlancas.setText("Por colocar: " + porColocarBlancas + "  |  Capturadas: " + eliminadasPorBlancas);
            lblStatsNegras.setText("Por colocar: " + porColocarNegras + "  |  Capturadas: " + eliminadasPorNegras);

            boolean esMiTurno = miAlias != null && miAlias.equals(turnoActual);
            if (modoEliminar) {
                lblFaseActual.setText("⚡ MOLINO ACTIVO · CAPTURA");
                lblFaseActual.setForeground(new Color(0xFBBF24));
                badgeEstadoCentral.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(ACENTO_ALERTA, 1, true),
                        new EmptyBorder(10, 14, 10, 14)));
            } else if (fase == Fase.PRIMERA_FASE) {
                lblFaseActual.setText("FASE 1 · COLOCACIÓN");
                lblFaseActual.setForeground(new Color(0x38BDF8));
                badgeEstadoCentral.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(esMiTurno ? ACENTO_EXITO : BORDE_SUAVE, 1, true),
                        new EmptyBorder(10, 14, 10, 14)));
            } else if (fase == Fase.SEGUNDA_FASE) {
                lblFaseActual.setText("FASE 2 · MOVIMIENTO");
                lblFaseActual.setForeground(new Color(0xA78BFA));
                badgeEstadoCentral.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(esMiTurno ? ACENTO_EXITO : BORDE_SUAVE, 1, true),
                        new EmptyBorder(10, 14, 10, 14)));
            } else {
                lblFaseActual.setText("SIN COMENZAR");
                lblFaseActual.setForeground(TEXTO_SECUNDARIO);
            }

            if (turnoActual == null) {
                lblEstadoTurno.setText("Esperando jugadores");
            } else if (esMiTurno) {
                lblEstadoTurno.setText("Tu turno (" + turnoActual + ")");
            } else {
                lblEstadoTurno.setText("Turno de " + turnoActual);
            }

            if (!esMiTurno) {
                txtGuiaAccion.setText("Esperando la jugada de " + (turnoActual != null ? turnoActual : "tu oponente") + "...");
            } else if (modoEliminar) {
                txtGuiaAccion.setText("¡Formaste un molino! Hacé clic sobre una ficha rival para eliminarla (las fichas en molino están protegidas si hay otras libres).");
            } else if (fase == Fase.PRIMERA_FASE) {
                txtGuiaAccion.setText("Hacé clic en cualquier casilla vacía del tablero para colocar una de tus fichas.");
            } else if (fase == Fase.SEGUNDA_FASE) {
                txtGuiaAccion.setText("Hacé clic en una ficha propia para ver en verde sus destinos adyacentes libres y luego clic en el destino.");
            }

            if (panelTableroGrafico != null) {
                panelTableroGrafico.setPosicionesEnMolino(
                        posicionesEnMolino != null ? Arrays.asList(posicionesEnMolino) : java.util.Collections.emptyList());
            }
        });
    }

    /**
     * Configura una selección y un conjunto de destinos válidos en el tablero (útil para previsualización).
     */
    public void mostrarSeleccionPreview(String origen, Collection<String> destinos) {
        if (panelTableroGrafico != null) {
            panelTableroGrafico.setSeleccion(origen, destinos);
        }
        if (lblSeleccionActual != null) {
            lblSeleccionActual.setText("Origen: " + (origen != null ? origen : "—")
                    + (destinos != null ? " (" + destinos.size() + " libres)" : ""));
        }
    }

    @Override
    public void mostrarMensaje(String mensaje) {
        Runnable tarea = () -> {
            areaChat.append("• " + mensaje + "\n");
            areaChat.setCaretPosition(areaChat.getDocument().getLength());
        };
        if (SwingUtilities.isEventDispatchThread()) {
            tarea.run();
        } else {
            SwingUtilities.invokeLater(tarea);
        }
    }

    private void mostrarVentanaRegistro() {
        JTextField alias = new JTextField();
        JPasswordField contrasena = new JPasswordField();

        Object[] mensaje = {
                "Alias:", alias,
                "Contraseña:", contrasena
        };

        int opcion = JOptionPane.showConfirmDialog(this, mensaje, "Registro", JOptionPane.OK_CANCEL_OPTION);
        if (opcion == JOptionPane.OK_OPTION) {
            controlador.registrarse(alias.getText(), new String(contrasena.getPassword()));
        }
    }

    private void mostrarVentanaInicioSesion() {
        JTextField alias = new JTextField();
        JPasswordField contrasena = new JPasswordField();

        Object[] mensaje = {
                "Alias:", alias,
                "Contraseña:", contrasena
        };

        int opcion = JOptionPane.showConfirmDialog(this, mensaje, "Iniciar Sesión", JOptionPane.OK_CANCEL_OPTION);
        if (opcion == JOptionPane.OK_OPTION) {
            controlador.iniciarSesion(alias.getText(), new String(contrasena.getPassword()));
        }
    }

    @Override
    public void mostrarPanelJuego() {
        limpiarSeleccionLocal();
        layoutAcciones.show(contenedorAcciones, "JUEGO");
    }

    @Override
    public void mostrarPanelInicio() {
        limpiarSeleccionLocal();
        layoutAcciones.show(contenedorAcciones, "INICIO");
        if (lblFaseActual != null) {
            lblFaseActual.setText("SIN COMENZAR");
            lblEstadoTurno.setText("Elegí bando o jugá contra el Bot");
        }
    }
}
