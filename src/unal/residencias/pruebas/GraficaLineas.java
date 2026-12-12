package unal.residencias.pruebas;

import javax.imageio.ImageIO;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

/**
 * Dibuja una grafica de lineas en escala logaritmica (log-log) y la guarda como PNG.
 * En escala log-log la pendiente de cada linea revela la complejidad:
 * pendiente ~1 = O(n), pendiente ~0 = O(1) u O(log n).
 * Se hace con Java puro (sin librerias externas).
 */
public class GraficaLineas {

    private static final Color[] COLORES = {
        new Color(31, 119, 180), new Color(214, 39, 40), new Color(44, 160, 44),
        new Color(255, 127, 14), new Color(148, 103, 189), new Color(140, 86, 75)
    };
    private static final int ANCHO = 900, ALTO = 560;
    private static final int IZQ = 95, DER = 250, ARR = 60, ABA = 70;

    private final String titulo;
    private final String ejeY;
    private final String[] nombres = new String[COLORES.length];
    private final double[][] xs = new double[COLORES.length][];
    private final double[][] ys = new double[COLORES.length][];
    private int series;

    public GraficaLineas(String titulo, String ejeY) {
        this.titulo = titulo;
        this.ejeY = ejeY;
    }

    public GraficaLineas serie(String nombre, double[] x, double[] y) {
        nombres[series] = nombre;
        xs[series] = x;
        ys[series] = y;
        series++;
        return this;
    }

    public void guardar(File archivo) throws IOException {
        double minX = Double.MAX_VALUE, maxX = 0, minY = Double.MAX_VALUE, maxY = 0;
        for (int s = 0; s < series; s++) {
            for (int i = 0; i < xs[s].length; i++) {
                minX = Math.min(minX, xs[s][i]); maxX = Math.max(maxX, xs[s][i]);
                double y = Math.max(ys[s][i], 1e-6);
                minY = Math.min(minY, y); maxY = Math.max(maxY, y);
            }
        }
        double lx0 = Math.floor(Math.log10(minX)), lx1 = Math.ceil(Math.log10(maxX));
        double ly0 = Math.floor(Math.log10(minY)), ly1 = Math.ceil(Math.log10(maxY));
        if (ly1 - ly0 < 1) ly1 = ly0 + 1;

        BufferedImage img = new BufferedImage(ANCHO, ALTO, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, ANCHO, ALTO);

        int x0 = IZQ, x1 = ANCHO - DER, y0 = ALTO - ABA, y1 = ARR;

        // Cuadricula y etiquetas (una por potencia de 10)
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        FontMetrics fm = g.getFontMetrics();
        for (double e = ly0; e <= ly1; e++) {
            int y = mapear(e, ly0, ly1, y0, y1);
            g.setColor(new Color(225, 225, 225));
            g.drawLine(x0, y, x1, y);
            g.setColor(Color.DARK_GRAY);
            String t = potencia(e);
            g.drawString(t, x0 - 8 - fm.stringWidth(t), y + 4);
        }
        for (double e = lx0; e <= lx1; e++) {
            int x = mapear(e, lx0, lx1, x0, x1);
            g.setColor(new Color(225, 225, 225));
            g.drawLine(x, y0, x, y1);
            g.setColor(Color.DARK_GRAY);
            String t = potencia(e);
            g.drawString(t, x - fm.stringWidth(t) / 2, y0 + 18);
        }
        g.setColor(Color.BLACK);
        g.drawRect(x0, y1, x1 - x0, y0 - y1);

        // Titulos
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        g.drawString(titulo, x0, 32);
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        g.drawString("Número de estudiantes (n) — escala logarítmica", x0 + 120, ALTO - 25);
        Graphics2D gv = (Graphics2D) g.create();
        gv.rotate(-Math.PI / 2);
        String textoY = ejeY + " — escala logarítmica";
        gv.drawString(textoY, -((y0 + y1) / 2 + gv.getFontMetrics().stringWidth(textoY) / 2), 25);
        gv.dispose();

        // Series y leyenda
        for (int s = 0; s < series; s++) {
            Color c = COLORES[s];
            g.setColor(c);
            g.setStroke(new BasicStroke(2.4f));
            int px = -1, py = -1;
            for (int i = 0; i < xs[s].length; i++) {
                int x = mapear(Math.log10(xs[s][i]), lx0, lx1, x0, x1);
                int y = mapear(Math.log10(Math.max(ys[s][i], 1e-6)), ly0, ly1, y0, y1);
                if (px >= 0) g.drawLine(px, py, x, y);
                g.fillOval(x - 5, y - 5, 10, 10);
                px = x;
                py = y;
            }
            int ly = y1 + 20 + s * 26;
            g.fillRect(x1 + 18, ly - 6, 22, 5);
            g.setColor(Color.BLACK);
            g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
            g.drawString(nombres[s], x1 + 46, ly);
        }
        g.dispose();
        ImageIO.write(img, "png", archivo);
    }

    private static int mapear(double v, double a, double b, int pa, int pb) {
        return (int) Math.round(pa + (v - a) / (b - a) * (pb - pa));
    }

    private static String potencia(double e) {
        int k = (int) e;
        if (k >= 0 && k <= 3) return String.valueOf((long) Math.pow(10, k));
        return "10^" + k;
    }
}
