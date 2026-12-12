package unal.residencias.ui;

import unal.residencias.Estudiante;
import unal.residencias.GestorResidencias;
import unal.residencias.estructuras.MonticuloMin;

import javax.swing.JButton;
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

/**
 * Demostracion visual del monticulo minimo. Se construye una COPIA con los estudiantes del sistema
 * (heapify O(n)) y se puede extraer el minimo paso a paso para ver como se reorganiza.
 * Extraer aqui no cambia los datos del sistema.
 */
public class PanelMonticulo extends JPanel {

    private static final int ALTO_NIVEL = PanelArbolAVL.ALTO_NIVEL;
    private static final int CELDA = 44;

    private final GestorResidencias gestor;
    private final VentanaPrincipal ventana;
    private final JSpinner niveles = new JSpinner(new SpinnerNumberModel(5, 1, 6, 1));
    private final JLabel extraidosEtiqueta = new JLabel(" ");
    private final Lienzo lienzo = new Lienzo();
    private MonticuloMin monticulo = new MonticuloMin();
    private final StringBuilder extraidos = new StringBuilder();
    private int cantidadExtraidos;

    public PanelMonticulo(GestorResidencias gestor, VentanaPrincipal ventana) {
        this.gestor = gestor;
        this.ventana = ventana;
        setLayout(new BorderLayout());

        JButton reconstruir = Estilo.boton("Reconstruir (heapify O(n))", Estilo.Tipo.SECUNDARIO,
                "Vuelve a armar el montículo con todos los estudiantes del sistema en O(n) (heapify de Floyd).",
                this::reconstruir);
        JButton extraer = Estilo.boton("Extraer mínimo (O(log n))", Estilo.Tipo.PRIMARIO,
                "Saca la raíz (el menor puntaje) y reorganiza el montículo. Repítalo para ver cómo salen en orden.",
                this::extraer);
        niveles.addChangeListener(e -> { lienzo.revalidate(); lienzo.repaint(); });
        niveles.setToolTipText("Cuántos niveles del montículo se dibujan.");

        JPanel fila1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        fila1.setOpaque(false);
        fila1.add(new JLabel("Niveles a dibujar:  "));
        fila1.add(niveles);
        fila1.add(reconstruir);
        fila1.add(extraer);
        fila1.add(new JLabel("<html><span style='color:#5F6B76'>Copia de demostración: extraer aquí no cambia los datos del sistema.</span></html>"));

        JPanel fila2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        fila2.setOpaque(false);
        extraidosEtiqueta.setForeground(Estilo.TEXTO);
        fila2.add(extraidosEtiqueta);

        JPanel controles = new JPanel(new BorderLayout());
        controles.setBackground(Color.WHITE);
        controles.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Estilo.BORDE_SUAVE), BorderFactory.createEmptyBorder(0, 0, 6, 0)));
        controles.add(fila1, BorderLayout.NORTH);
        controles.add(fila2, BorderLayout.SOUTH);
        add(controles, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(lienzo);
        scroll.setBorder(BorderFactory.createLineBorder(Estilo.BORDE_SUAVE));
        add(scroll, BorderLayout.CENTER);
    }

    /** Construye de nuevo el monticulo con los datos actuales (en el orden de la tabla hash, sin ordenar). */
    public void reconstruir() {
        if (ventana.isOcupado()) return;
        monticulo = new MonticuloMin();
        long t = System.nanoTime();
        monticulo.construir(gestor.listarSinOrden());
        t = System.nanoTime() - t;
        extraidos.setLength(0);
        cantidadExtraidos = 0;
        extraidosEtiqueta.setText("Montículo construido con " + VentanaPrincipal.formatoEntero(monticulo.tamaño())
                + " estudiantes en " + VentanaPrincipal.formatoTiempo(t) + ". La raíz (posición 0) siempre es el menor puntaje.");
        lienzo.revalidate();
        lienzo.repaint();
    }

    private void extraer() {
        long t = System.nanoTime();
        Estudiante e = monticulo.extraerMin();
        t = System.nanoTime() - t;
        if (e == null) {
            extraidosEtiqueta.setText("El montículo está vacío. Presione Reconstruir.");
        } else {
            cantidadExtraidos++;
            if (cantidadExtraidos <= 15) extraidos.append(cantidadExtraidos == 1 ? "" : ", ").append(e.getPuntajeSocioeconomico());
            else if (cantidadExtraidos == 16) extraidos.append(", ...");
            extraidosEtiqueta.setText("Extraídos en orden (" + cantidadExtraidos + "): " + extraidos
                    + "   ·   última extracción: " + VentanaPrincipal.formatoTiempo(t));
        }
        lienzo.repaint();
    }

    private int nivelesVisibles() {
        int altura = 0;
        for (int n = monticulo.tamaño(); n > 0; n >>= 1) altura++;
        return Math.max(1, Math.min((Integer) niveles.getValue(), altura));
    }

    private class Lienzo extends JPanel {
        Lienzo() {
            setBackground(Color.WHITE);
        }

        @Override
        public Dimension getPreferredSize() {
            int nv = nivelesVisibles();
            int visibles = Math.min(monticulo.tamaño(), (1 << nv) - 1);
            int ancho = Math.max(Math.max(700, (1 << (nv - 1)) * PanelArbolAVL.ANCHO_MIN_NODO), 40 + visibles * CELDA);
            return new Dimension(ancho, 60 + nv * ALTO_NIVEL + 90);
        }

        @Override
        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0;
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            if (ventana.isOcupado()) {
                PanelArbolAVL.mensaje(g, "Procesando datos...");
                return;
            }
            if (monticulo.estaVacio()) {
                PanelArbolAVL.mensaje(g, "El montículo está vacío. Registre o genere estudiantes y presione Reconstruir.");
                return;
            }
            int nv = nivelesVisibles();
            int visibles = Math.min(monticulo.tamaño(), (1 << nv) - 1);
            int ancho = getWidth();

            // Aristas padre -> hijo (posiciones del arreglo: hijos de i son 2i+1 y 2i+2)
            g.setColor(new Color(0xA9B4BE));
            g.setStroke(new BasicStroke(1.2f));
            for (int i = 1; i < visibles; i++) {
                int p = (i - 1) / 2;
                g.drawLine(x(i, ancho), y(i), x(p, ancho), y(p));
            }
            for (int i = 0; i < visibles; i++) {
                Estudiante e = monticulo.obtener(i);
                Color relleno = (i == 0) ? Estilo.RESALTADO : Estilo.NODO;
                PanelArbolAVL.dibujarNodo(g, x(i, ancho), y(i), relleno, String.valueOf(e.getPuntajeSocioeconomico()), "[" + i + "]", null);
            }

            // El mismo monticulo visto como arreglo
            int yArr = 50 + nv * ALTO_NIVEL + 10;
            g.setColor(Estilo.TEXTO_SUAVE);
            g.setFont(g.getFont().deriveFont(Font.BOLD, 12f));
            g.drawString("Representación real en memoria (arreglo): hijo izq = 2i+1, hijo der = 2i+2, padre = (i-1)/2"
                    + (monticulo.tamaño() > visibles ? "   (se muestran " + visibles + " de " + VentanaPrincipal.formatoEntero(monticulo.tamaño()) + ")" : ""), 20, yArr);
            for (int i = 0; i < visibles; i++) {
                int xc = 20 + i * CELDA;
                g.setColor(i == 0 ? Estilo.RESALTADO : Estilo.NODO);
                g.fillRect(xc, yArr + 22, CELDA, 30);
                g.setColor(Estilo.NODO_BORDE);
                g.drawRect(xc, yArr + 22, CELDA, 30);
                g.setFont(g.getFont().deriveFont(Font.PLAIN, 10f));
                g.drawString(String.valueOf(i), xc + 3, yArr + 18);
                g.setFont(g.getFont().deriveFont(Font.BOLD, 12f));
                FontMetrics fm = g.getFontMetrics();
                String txt = String.valueOf(monticulo.obtener(i).getPuntajeSocioeconomico());
                g.drawString(txt, xc + (CELDA - fm.stringWidth(txt)) / 2, yArr + 42);
            }
        }

        /** Coordenada x del elemento i segun su nivel y su posicion dentro del nivel. */
        private int x(int i, int ancho) {
            int nivel = 31 - Integer.numberOfLeadingZeros(i + 1);
            int posicion = i + 1 - (1 << nivel);
            return 20 + (int) ((posicion + 0.5) * (ancho - 40) / (1 << nivel));
        }

        private int y(int i) {
            int nivel = 31 - Integer.numberOfLeadingZeros(i + 1);
            return 45 + nivel * ALTO_NIVEL;
        }
    }
}
