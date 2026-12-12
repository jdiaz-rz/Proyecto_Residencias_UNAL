package unal.residencias.ui;

import unal.residencias.Estudiante;
import unal.residencias.GestorResidencias;
import unal.residencias.estructuras.ArbolAVL;
import unal.residencias.estructuras.NodoAVL;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Stroke;

/**
 * Dibuja el arbol AVL real del sistema. Con muchos datos solo se dibujan los primeros niveles
 * (se elige cuantos) para que se pueda leer. Cada circulo muestra el puntaje; debajo, el final del ID;
 * arriba a la derecha, el factor de balance (fb), que en un AVL siempre es -1, 0 o 1.
 */
public class PanelArbolAVL extends JPanel {

    static final int ALTO_NIVEL = 80;
    static final int RADIO = 22;
    static final int ANCHO_MIN_NODO = 56;
    /** Maximo de niveles que se pueden dibujar (10 niveles = hasta 1.023 nodos; mas no se alcanzaria a leer). */
    static final int MAX_NIVELES = 10;

    private final GestorResidencias gestor;
    private final VentanaPrincipal ventana;
    private final JSpinner niveles = new JSpinner(new SpinnerNumberModel(5, 1, MAX_NIVELES, 1));
    private final Lienzo lienzo = new Lienzo();
    private Estudiante resaltado;

    public PanelArbolAVL(GestorResidencias gestor, VentanaPrincipal ventana) {
        this.gestor = gestor;
        this.ventana = ventana;
        setLayout(new BorderLayout());

        JPanel controles = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        controles.setBackground(Color.WHITE);
        controles.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Estilo.BORDE_SUAVE));
        controles.add(new JLabel("Niveles a dibujar:  "));
        controles.add(niveles);
        niveles.setToolTipText("Cuántos niveles del árbol se dibujan (hasta " + MAX_NIVELES + "). "
                + "Si el árbol tiene menos niveles, se dibujan todos. Con muchos niveles use la barra horizontal.");
        controles.add(new JLabel("<html><span style='color:#5F6B76'>Círculo = puntaje · debajo: final del ID · "
                + "fb = factor de balance (siempre -1, 0 o 1)</span> &nbsp; "
                + "<span style='background:#D7F0DE'>&nbsp;con residencia&nbsp;</span> &nbsp; "
                + "<span style='background:#E3EEF9'>&nbsp;sin residencia&nbsp;</span> &nbsp; "
                + "<span style='background:#F2B544'>&nbsp;consultado&nbsp;</span></html>"));
        niveles.addChangeListener(e -> actualizar());

        add(controles, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(lienzo);
        scroll.setBorder(BorderFactory.createLineBorder(Estilo.BORDE_SUAVE));
        scroll.getHorizontalScrollBar().setUnitIncrement(20);
        add(scroll, BorderLayout.CENTER);
    }

    public void setResaltado(Estudiante e) {
        resaltado = e;
        lienzo.repaint();
    }

    public void actualizar() {
        lienzo.revalidate();
        lienzo.repaint();
    }

    private int nivelesVisibles() {
        return Math.max(1, Math.min((Integer) niveles.getValue(), gestor.getArbol().altura()));
    }

    /** Dibuja un circulo con texto centrado (se reutiliza tambien para el monticulo). */
    static void dibujarNodo(Graphics2D g, int x, int y, Color relleno, String centro, String abajo, String esquina) {
        g.setColor(relleno);
        g.fillOval(x - RADIO, y - RADIO, 2 * RADIO, 2 * RADIO);
        g.setColor(Estilo.NODO_BORDE);
        g.setStroke(new BasicStroke(1.5f));
        g.drawOval(x - RADIO, y - RADIO, 2 * RADIO, 2 * RADIO);

        g.setFont(g.getFont().deriveFont(Font.BOLD, 13f));
        FontMetrics fm = g.getFontMetrics();
        g.drawString(centro, x - fm.stringWidth(centro) / 2, y + fm.getAscent() / 2 - 2);

        g.setFont(g.getFont().deriveFont(Font.PLAIN, 10f));
        fm = g.getFontMetrics();
        if (abajo != null) {
            g.setColor(new Color(60, 60, 60));
            g.drawString(abajo, x - fm.stringWidth(abajo) / 2, y + RADIO + 12);
        }
        if (esquina != null) {
            g.setColor(new Color(30, 70, 160));
            g.drawString(esquina, x + RADIO - 4, y - RADIO + 2);
        }
    }

    static void mensaje(Graphics2D g, String texto) {
        g.setColor(Estilo.TEXTO_SUAVE);
        g.setFont(g.getFont().deriveFont(Font.PLAIN, 15f));
        g.drawString(texto, 20, 40);
    }

    private class Lienzo extends JPanel {
        Lienzo() {
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createEmptyBorder());
        }

        @Override
        public Dimension getPreferredSize() {
            int nv = nivelesVisibles();
            int ancho = Math.max(700, (1 << (nv - 1)) * ANCHO_MIN_NODO);
            return new Dimension(ancho, 70 + nv * ALTO_NIVEL);
        }

        @Override
        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0;
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            if (ventana.isOcupado()) {
                mensaje(g, "Procesando datos...");
                return;
            }
            ArbolAVL arbol = gestor.getArbol();
            if (arbol.getRaiz() == null) {
                mensaje(g, "El árbol está vacío. Registre, genere o cargue estudiantes.");
                return;
            }
            int nv = nivelesVisibles();
            g.setColor(Estilo.TEXTO_SUAVE);
            g.setFont(g.getFont().deriveFont(Font.PLAIN, 12f));
            g.drawString("Mostrando " + nv + " de " + arbol.altura() + " niveles · "
                    + VentanaPrincipal.formatoEntero(arbol.tamaño()) + " estudiantes · raíz = mitad del orden por puntaje", 12, 18);
            dibujar(g, arbol.getRaiz(), 0, 20, getWidth() - 20, nv);
        }

        private void dibujar(Graphics2D g, NodoAVL n, int nivel, int izq, int der, int nv) {
            int x = (izq + der) / 2;
            int y = 55 + nivel * ALTO_NIVEL;
            g.setColor(new Color(0xA9B4BE));
            g.setStroke(new BasicStroke(1.2f));

            if (nivel + 1 < nv) {
                if (n.izquierdo != null) {
                    g.drawLine(x, y, (izq + x) / 2, y + ALTO_NIVEL);
                    dibujar(g, n.izquierdo, nivel + 1, izq, x, nv);
                }
                if (n.derecho != null) {
                    g.setColor(new Color(0xA9B4BE));
                    g.setStroke(new BasicStroke(1.2f));
                    g.drawLine(x, y, (x + der) / 2, y + ALTO_NIVEL);
                    dibujar(g, n.derecho, nivel + 1, x, der, nv);
                }
            } else if (n.izquierdo != null || n.derecho != null) {
                // Hay mas niveles que no se dibujan: se indica con lineas punteadas cortas
                Stroke punteada = new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 1f, new float[]{3f, 3f}, 0f);
                g.setStroke(punteada);
                if (n.izquierdo != null) g.drawLine(x, y, x - 14, y + 36);
                if (n.derecho != null) g.drawLine(x, y, x + 14, y + 36);
            }

            // Con muchos niveles el dibujo es muy ancho: solo se pintan los circulos que estan en pantalla
            java.awt.Rectangle visible = g.getClipBounds();
            if (visible != null && (x < visible.x - 2 * ANCHO_MIN_NODO || x > visible.x + visible.width + 2 * ANCHO_MIN_NODO)) return;

            Estudiante e = n.estudiante;
            Color relleno = (e == resaltado) ? Estilo.RESALTADO : e.isAsignado() ? Estilo.CON_RESIDENCIA : Estilo.NODO;
            String id = e.getId();
            String finId = id.length() > 4 ? "…" + id.substring(id.length() - 4) : id;
            int fb = altura(n.izquierdo) - altura(n.derecho);
            dibujarNodo(g, x, y, relleno, String.valueOf(e.getPuntajeSocioeconomico()), finId, "fb=" + fb);
        }

        private int altura(NodoAVL n) {
            return n == null ? 0 : n.altura;
        }
    }
}
