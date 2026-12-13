package ar.edu.unlu.molino195157.Vista;

import javax.swing.*;
import java.awt.*;

public class VistaConsola extends VistaBase {
    private JPanel panelPrincipal;
    private JTextArea txtSalida;
    private JTextField txtEntrada;
    private JButton btnEnter;

    public VistaConsola() {
        setTitle("Molino - Consola Visual");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);

        // PANEL PRINCIPAL HORIZONTAL: tablero izquierda, consola derecha
        panelPrincipal = new JPanel(new BorderLayout());

        // PANEL IZQUIERDO: tablero
        inicializarTablero();
        panelTablero.setVisible(false);  // Oculta el tablero al inicio
        panelPrincipal.add(panelTablero, BorderLayout.WEST);

        // PANEL DERECHO: consola y entrada abajo
        JPanel panelDerecho = new JPanel(new BorderLayout());

        // CONSOLA DE TEXTO (CENTRO)
        txtSalida = new JTextArea();
        txtSalida.setEditable(false);
        txtSalida.setFont(new Font("Monospaced", Font.PLAIN, 14));
        JScrollPane scrollPane = new JScrollPane(txtSalida);
        panelDerecho.add(scrollPane, BorderLayout.CENTER);

        // PANEL INFERIOR: entrada de texto + botón
        JPanel panelEntrada = new JPanel(new BorderLayout());
        txtEntrada = new JTextField();
        txtEntrada.setFont(new Font("Arial", Font.PLAIN, 16));
        btnEnter = new JButton("Enviar");
        btnEnter.setFont(new Font("Arial", Font.BOLD, 16));

        panelEntrada.add(txtEntrada, BorderLayout.CENTER);
        panelEntrada.add(btnEnter, BorderLayout.EAST);
        panelEntrada.setPreferredSize(new Dimension(400, 50));

        panelDerecho.add(panelEntrada, BorderLayout.SOUTH);

        // Añadir panel derecho al principal
        panelPrincipal.add(panelDerecho, BorderLayout.CENTER);

        setContentPane(panelPrincipal);

        // Acción del botón
        btnEnter.addActionListener(e -> {
            procesarEntrada(txtEntrada.getText());
            txtEntrada.setText("");
        });
    }

    public void inicializarTablero() {
        construirTableroBase();
        panelTablero.setPreferredSize(new Dimension(460, 460));
        panelTablero.setBackground(new Color(0x0B1120));
    }

    @Override
    protected boolean esTableroInteractivo() {
        return false;
    }

    @Override
    protected void alHacerClickEnCasilla(String posicion) {
        // La vista consola se controla exclusivamente mediante comandos de texto.
    }

    private void procesarEntrada(String comando) {
        String[] partes = comando.trim().split("\\s+");
        if (partes.length == 0 || partes[0].isEmpty()) return;

        switch (partes[0].toLowerCase()) {
            case "registrarse" -> {
                if (partes.length == 3) {
                    controlador.registrarse(partes[1], partes[2]);
                } else {
                    mostrarMensaje("Uso: registrarse <alias> <contraseña>");
                }
            }
            case "iniciarsesion" -> {
                if (partes.length == 3) {
                    controlador.iniciarSesion(partes[1], partes[2]);
                } else {
                    mostrarMensaje("Uso: iniciarSesion <alias> <contraseña>");
                }
            }
            case "ingresar" -> {
                if (partes.length == 2) {
                    controlador.ingresarFicha(partes[1]);
                } else {
                    mostrarMensaje("Uso: ingresar <posicion>");
                }
            }
            case "mover" -> {
                if (partes.length == 3) {
                    controlador.moverFicha(partes[1], partes[2]);
                } else {
                    mostrarMensaje("Uso: mover <desde> <hasta>");
                }
            }
            case "eliminar" -> {
                if (partes.length == 2) {
                    controlador.eliminarFicha(partes[1]);
                } else {
                    mostrarMensaje("Uso: eliminar <posicion>");
                }
            }
            case "unirseblancas" -> {
                controlador.unirseAJuegoBlancas();
            }
            case "unirsenegras" -> {
                controlador.unirseAJuegoNegras();
            }
            case "jugarbot" -> {
                if (partes.length == 2) {
                    controlador.jugarContraBot(partes[1]);
                } else {
                    controlador.jugarContraBot("intermedio");
                }
            }
            case "top5" -> {
                controlador.top5();
            }
            case "rendirse" -> {
                controlador.rendirse();
            }
            case "continuar" -> {
                controlador.cargarPartida();
            }

            case "help" -> {
                mostrarMensaje("""
                        Comandos disponibles:
                        • registrarse <alias> <contraseña>    - Crea un nuevo usuario
                        • iniciarSesion <alias> <contraseña>  - Inicia sesión con un alias
                        • ingresar <posicion>                 - Coloca una ficha en el tablero
                        • mover <desde> <hasta>               - Mueve una ficha del jugador
                        • eliminar <posicion>                 - Elimina una ficha del rival
                        • unirseBlancas                       - Se une al juego como jugador blanco
                        • unirseNegras                        - Se une al juego como jugador negro
                        • jugarBot <facil|intermedio>         - Inicia partida en solitario vs Bot
                        • rendirse                            - te rendis y gana el rival.
                        • continuar                           - carga partida anterior.
                        • top5                                - muestra un listado del top5
                        • help                                - Muestra este mensaje.
                       \s""");
            }
            default -> mostrarMensaje("Comando no reconocido.");
        }
    }

    @Override
    public void mostrarMensaje(String mensaje) {
        txtSalida.append(mensaje + "\n");
        txtSalida.setCaretPosition(txtSalida.getDocument().getLength());
    }

    @Override
    public void mostrarPanelJuego() {
        panelTablero.setVisible(true);
    }

    @Override
    public void mostrarPanelInicio() {
        panelTablero.setVisible(false);
    }
}


