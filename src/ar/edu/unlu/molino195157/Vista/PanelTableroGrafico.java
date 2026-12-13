package ar.edu.unlu.molino195157.Vista;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;
import java.util.*;
import java.util.function.Consumer;

/**
 * Tablero gráfico antialiased con Graphics2D que dibuja los 3 cuadrados concéntricos,
 * los 4 puentes ortogonales y las 4 diagonales de El Molino, junto con las fichas y resaltados.
 */
public class PanelTableroGrafico extends JPanel {

    private static final Color BG_CANVAS = new Color(0x0B1120);
    private static final Color BG_BOARD = new Color(0x131C31);
    private static final Color BORDER_BOARD = new Color(0x283548);
    private static final Color LINE_COLOR = new Color(0x475569);
    private static final Color DIAGONAL_COLOR = new Color(0x3B4D6B);
    private static final Color NODE_EMPTY_FILL = new Color(0x1E293B);
    private static final Color NODE_EMPTY_RING = new Color(0x64748B);
    private static final Color LABEL_COLOR = new Color(0x94A3B8);
    private static final Color COLOR_SELECCION = new Color(0x38BDF8);
    private static final Color COLOR_DESTINO = new Color(0x10B981);
    private static final Color COLOR_MOLINO = new Color(0xF59E0B);

    private static final Map<String, int[]> COORDENADAS_GRID = crearMapaCoordenadas();

    private static final String[][] CONEXIONES_LINEAS = {
            // Cuadrado exterior
            {"A1", "G1"}, {"G1", "G7"}, {"G7", "A7"}, {"A7", "A1"},
            // Cuadrado medio
            {"B2", "F2"}, {"F2", "F6"}, {"F6", "B6"}, {"B6", "B2"},
            // Cuadrado interior
            {"C3", "E3"}, {"E3", "E5"}, {"E5", "C5"}, {"C5", "C3"},
            // Puentes ortogonales
            {"D1", "D3"}, {"D5", "D7"}, {"A4", "C4"}, {"E4", "G4"},
            // 4 líneas diagonales
            {"A1", "C3"}, {"G1", "E3"}, {"A7", "C5"}, {"G7", "E5"}
    };

    private final Map<String, Color> fichas = new LinkedHashMap<>();
    private final Set<String> destinosValidos = new LinkedHashSet<>();
    private final Set<String> posicionesEnMolino = new LinkedHashSet<>();
    private String posicionSeleccionada;
    private String posicionHover;
    private boolean interactivo = true;
    private Consumer<String> onCasillaClick;

    public PanelTableroGrafico() {
        setBackground(BG_CANVAS);
        setPreferredSize(new Dimension(560, 560));

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                if (!interactivo) {
                    return;
                }
                String nuevaHover = buscarCasillaEnPunto(e.getX(), e.getY());
                if (!Objects.equals(nuevaHover, posicionHover)) {
                    posicionHover = nuevaHover;
                    setCursor(nuevaHover != null
                            ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                            : Cursor.getDefaultCursor());
                    repaint();
                }
            }
        });

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseExited(MouseEvent e) {
                if (posicionHover != null) {
                    posicionHover = null;
                    setCursor(Cursor.getDefaultCursor());
                    repaint();
                }
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (!interactivo || onCasillaClick == null) {
                    return;
                }
                String casilla = buscarCasillaEnPunto(e.getX(), e.getY());
                if (casilla != null) {
                    onCasillaClick.accept(casilla);
                }
            }
        });
    }

    private static Map<String, int[]> crearMapaCoordenadas() {
        Map<String, int[]> mapa = new LinkedHashMap<>();
        mapa.put("A1", new int[]{0, 0});
        mapa.put("D1", new int[]{3, 0});
        mapa.put("G1", new int[]{6, 0});

        mapa.put("B2", new int[]{1, 1});
        mapa.put("D2", new int[]{3, 1});
        mapa.put("F2", new int[]{5, 1});

        mapa.put("C3", new int[]{2, 2});
        mapa.put("D3", new int[]{3, 2});
        mapa.put("E3", new int[]{4, 2});

        mapa.put("A4", new int[]{0, 3});
        mapa.put("B4", new int[]{1, 3});
        mapa.put("C4", new int[]{2, 3});
        mapa.put("E4", new int[]{4, 3});
        mapa.put("F4", new int[]{5, 3});
        mapa.put("G4", new int[]{6, 3});

        mapa.put("C5", new int[]{2, 4});
        mapa.put("D5", new int[]{3, 4});
        mapa.put("E5", new int[]{4, 4});

        mapa.put("B6", new int[]{1, 5});
        mapa.put("D6", new int[]{3, 5});
        mapa.put("F6", new int[]{5, 5});

        mapa.put("A7", new int[]{0, 6});
        mapa.put("D7", new int[]{3, 6});
        mapa.put("G7", new int[]{6, 6});
        return Collections.unmodifiableMap(mapa);
    }

    public void setOnCasillaClick(Consumer<String> onCasillaClick) {
        this.onCasillaClick = onCasillaClick;
    }

    public void setInteractivo(boolean interactivo) {
        this.interactivo = interactivo;
        if (!interactivo) {
            this.posicionHover = null;
            setCursor(Cursor.getDefaultCursor());
        }
        repaint();
    }

    public void colocarFicha(String posicion, Color color) {
        if (posicion != null && color != null) {
            fichas.put(posicion, color);
            repaint();
        }
    }

    public void moverFicha(String desde, String hasta, Color color) {
        if (desde != null && hasta != null && color != null) {
            fichas.remove(desde);
            fichas.put(hasta, color);
            limpiarSeleccion();
            repaint();
        }
    }

    public void eliminarFicha(String posicion) {
        if (posicion != null) {
            fichas.remove(posicion);
            repaint();
        }
    }

    public void setSeleccion(String posicionOrigen, Collection<String> destinos) {
        this.posicionSeleccionada = posicionOrigen;
        this.destinosValidos.clear();
        if (destinos != null) {
            this.destinosValidos.addAll(destinos);
        }
        repaint();
    }

    public void limpiarSeleccion() {
        this.posicionSeleccionada = null;
        this.destinosValidos.clear();
        repaint();
    }

    public void setPosicionesEnMolino(Collection<String> posiciones) {
        this.posicionesEnMolino.clear();
        if (posiciones != null) {
            this.posicionesEnMolino.addAll(posiciones);
        }
        repaint();
    }

    public void reiniciar() {
        fichas.clear();
        posicionesEnMolino.clear();
        limpiarSeleccion();
        posicionHover = null;
        repaint();
    }

    private GeometriaTablero calcularGeometria() {
        int w = Math.max(getWidth(), 260);
        int h = Math.max(getHeight(), 260);
        int ladoPanel = Math.min(w, h) - 24;
        int cardX = (w - ladoPanel) / 2;
        int cardY = (h - ladoPanel) / 2;
        int paddingGrid = Math.max(46, ladoPanel / 11);
        double gridSpan = Math.max(120, ladoPanel - paddingGrid * 2.0);
        double originX = cardX + paddingGrid;
        double originY = cardY + paddingGrid;
        double step = gridSpan / 6.0;
        double radioFicha = Math.max(12.0, Math.min(20.0, step * 0.24));
        return new GeometriaTablero(cardX, cardY, ladoPanel, originX, originY, step, radioFicha);
    }

    private Point2D.Double obtenerCentro(String posicion, GeometriaTablero geo) {
        int[] grid = COORDENADAS_GRID.get(posicion);
        if (grid == null) {
            return null;
        }
        return new Point2D.Double(geo.originX + grid[0] * geo.step, geo.originY + grid[1] * geo.step);
    }

    private String buscarCasillaEnPunto(int x, int y) {
        GeometriaTablero geo = calcularGeometria();
        double umbral = Math.max(22.0, geo.radioFicha + 8.0);
        String mejor = null;
        double mejorDist = Double.MAX_VALUE;
        for (String pos : COORDENADAS_GRID.keySet()) {
            Point2D.Double c = obtenerCentro(pos, geo);
            double dist = c.distance(x, y);
            if (dist <= umbral && dist < mejorDist) {
                mejorDist = dist;
                mejor = pos;
            }
        }
        return mejor;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

            GeometriaTablero geo = calcularGeometria();
            dibujarTarjetaTablero(g2, geo);
            dibujarLineas(g2, geo);
            dibujarCasillasYFichas(g2, geo);
        } finally {
            g2.dispose();
        }
    }

    private void dibujarTarjetaTablero(Graphics2D g2, GeometriaTablero geo) {
        RoundRectangle2D card = new RoundRectangle2D.Double(geo.cardX, geo.cardY, geo.ladoPanel, geo.ladoPanel, 24, 24);
        g2.setColor(BG_BOARD);
        g2.fill(card);
        g2.setColor(BORDER_BOARD);
        g2.setStroke(new BasicStroke(1.5f));
        g2.draw(card);
    }

    private void dibujarLineas(Graphics2D g2, GeometriaTablero geo) {
        for (int i = 0; i < CONEXIONES_LINEAS.length; i++) {
            String[] par = CONEXIONES_LINEAS[i];
            Point2D.Double p1 = obtenerCentro(par[0], geo);
            Point2D.Double p2 = obtenerCentro(par[1], geo);
            boolean esDiagonal = i >= CONEXIONES_LINEAS.length - 4;

            if (esDiagonal) {
                g2.setColor(DIAGONAL_COLOR);
                g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            } else {
                g2.setColor(LINE_COLOR);
                g2.setStroke(new BasicStroke(3.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            }
            g2.drawLine((int) Math.round(p1.x), (int) Math.round(p1.y),
                    (int) Math.round(p2.x), (int) Math.round(p2.y));
        }
    }

    private void dibujarCasillasYFichas(Graphics2D g2, GeometriaTablero geo) {
        Font labelFont = new Font("Segoe UI", Font.BOLD, 11);
        g2.setFont(labelFont);
        FontMetrics fm = g2.getFontMetrics();

        for (String pos : COORDENADAS_GRID.keySet()) {
            Point2D.Double c = obtenerCentro(pos, geo);
            Color ficha = fichas.get(pos);
            boolean seleccionada = pos.equals(posicionSeleccionada);
            boolean esDestinoValido = destinosValidos.contains(pos);
            boolean enMolino = posicionesEnMolino.contains(pos) && ficha != null;
            boolean enHover = interactivo && pos.equals(posicionHover);

            if (enMolino) {
                dibujarHalo(g2, c, geo.radioFicha + 6.5, new Color(245, 158, 11, 65), COLOR_MOLINO, 2.5f);
            }
            if (seleccionada) {
                dibujarHalo(g2, c, geo.radioFicha + 6.0, new Color(56, 189, 248, 70), COLOR_SELECCION, 3.0f);
            } else if (esDestinoValido) {
                dibujarHalo(g2, c, geo.radioFicha + 3.0, new Color(16, 185, 129, 75), COLOR_DESTINO, 2.5f);
            } else if (enHover) {
                dibujarHalo(g2, c, geo.radioFicha + 4.0, new Color(56, 189, 248, 35), new Color(56, 189, 248, 190), 1.8f);
            }

            if (ficha != null) {
                dibujarFicha(g2, c, geo.radioFicha, ficha);
            } else {
                double rNodo = Math.max(7.0, geo.radioFicha * 0.45);
                Ellipse2D nodo = new Ellipse2D.Double(c.x - rNodo, c.y - rNodo, rNodo * 2, rNodo * 2);
                g2.setColor(esDestinoValido ? new Color(0x064E3B) : NODE_EMPTY_FILL);
                g2.fill(nodo);
                g2.setColor(esDestinoValido ? COLOR_DESTINO : (enHover ? COLOR_SELECCION : NODE_EMPTY_RING));
                g2.setStroke(new BasicStroke(2.0f));
                g2.draw(nodo);
            }

            int textW = fm.stringWidth(pos);
            int labelX = (int) Math.round(c.x - textW / 2.0);
            int labelY = (int) Math.round(c.y + geo.radioFicha + 19);
            g2.setColor(seleccionada ? COLOR_SELECCION : (enMolino ? COLOR_MOLINO : LABEL_COLOR));
            g2.drawString(pos, labelX, labelY);
        }
    }

    private void dibujarHalo(Graphics2D g2, Point2D.Double centro, double radio, Color fill, Color stroke, float width) {
        Ellipse2D halo = new Ellipse2D.Double(centro.x - radio, centro.y - radio, radio * 2, radio * 2);
        g2.setColor(fill);
        g2.fill(halo);
        g2.setColor(stroke);
        g2.setStroke(new BasicStroke(width));
        g2.draw(halo);
    }

    private void dibujarFicha(Graphics2D g2, Point2D.Double centro, double radio, Color bando) {
        // Sombra suave
        Ellipse2D sombra = new Ellipse2D.Double(centro.x - radio + 2, centro.y - radio + 3, radio * 2, radio * 2);
        g2.setColor(new Color(0, 0, 0, 120));
        g2.fill(sombra);

        Ellipse2D circulo = new Ellipse2D.Double(centro.x - radio, centro.y - radio, radio * 2, radio * 2);
        Point2D foco = new Point2D.Double(centro.x - radio * 0.35, centro.y - radio * 0.35);

        if (Color.WHITE.equals(bando)) {
            RadialGradientPaint grad = new RadialGradientPaint(
                    foco, (float) (radio * 1.4),
                    new float[]{0.0f, 0.65f, 1.0f},
                    new Color[]{new Color(0xFFFFFF), new Color(0xE2E8F0), new Color(0xCBD5E1)});
            g2.setPaint(grad);
            g2.fill(circulo);
            g2.setColor(new Color(0xF8FAFC));
            g2.setStroke(new BasicStroke(1.8f));
            g2.draw(circulo);
        } else {
            RadialGradientPaint grad = new RadialGradientPaint(
                    foco, (float) (radio * 1.4),
                    new float[]{0.0f, 0.65f, 1.0f},
                    new Color[]{new Color(0x475569), new Color(0x1E293B), new Color(0x090D16)});
            g2.setPaint(grad);
            g2.fill(circulo);
            g2.setColor(new Color(0x94A3B8));
            g2.setStroke(new BasicStroke(1.8f));
            g2.draw(circulo);
        }
    }

    private static class GeometriaTablero {
        final int cardX;
        final int cardY;
        final int ladoPanel;
        final double originX;
        final double originY;
        final double step;
        final double radioFicha;

        GeometriaTablero(int cardX, int cardY, int ladoPanel, double originX, double originY, double step, double radioFicha) {
            this.cardX = cardX;
            this.cardY = cardY;
            this.ladoPanel = ladoPanel;
            this.originX = originX;
            this.originY = originY;
            this.step = step;
            this.radioFicha = radioFicha;
        }
    }
}
