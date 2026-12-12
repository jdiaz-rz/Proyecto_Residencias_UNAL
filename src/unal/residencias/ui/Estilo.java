package unal.residencias.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.UIManager;
import javax.swing.border.AbstractBorder;
import javax.swing.border.Border;
import javax.swing.plaf.FontUIResource;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.util.Enumeration;

/** Colores, letras y componentes reutilizables para que toda la ventana tenga el mismo estilo. */
public final class Estilo {

    private Estilo() { }

    // ---------------------------------------------------------------- paleta
    static final Color PRIMARIO = new Color(0x1F6F5C);
    static final Color PRIMARIO_HOVER = new Color(0x185A4B);
    static final Color PRIMARIO_OSCURO = new Color(0x123F35);
    static final Color ACENTO = new Color(0xF2B544);
    static final Color FONDO = new Color(0xEEF2F4);
    static final Color TARJETA = Color.WHITE;
    static final Color BORDE_SUAVE = new Color(0xD5DCE1);
    static final Color TEXTO = new Color(0x1F2933);
    static final Color TEXTO_SUAVE = new Color(0x5F6B76);
    static final Color PELIGRO = new Color(0xB83A2E);
    static final Color PELIGRO_HOVER = new Color(0x962E24);

    // Colores de las estructuras (tablas y dibujos)
    static final Color NODO = new Color(0xE3EEF9);
    static final Color NODO_BORDE = new Color(0x4A6FA5);
    static final Color CON_RESIDENCIA = new Color(0xD7F0DE);
    static final Color CON_RESIDENCIA_TEXTO = new Color(0x1E7B3A);
    static final Color RESALTADO = ACENTO;
    static final Color FILA_ALTERNA = new Color(0xF7F9FA);

    // ---------------------------------------------------------------- letras
    static final Font BASE = new Font("Segoe UI", Font.PLAIN, 13);
    static final Font NEGRITA = BASE.deriveFont(Font.BOLD);
    static final Font TITULO = new Font("Segoe UI", Font.BOLD, 22);

    /** Aplica la letra base a todos los componentes de Swing (se llama una vez al iniciar). */
    public static void aplicarGlobal() {
        Enumeration<Object> claves = UIManager.getDefaults().keys();
        while (claves.hasMoreElements()) {
            Object clave = claves.nextElement();
            if (UIManager.get(clave) instanceof FontUIResource) UIManager.put(clave, new FontUIResource(BASE));
        }
        UIManager.put("ToolTip.background", new Color(0xFFFDF2));
        UIManager.put("ToolTip.border", BorderFactory.createLineBorder(BORDE_SUAVE));
    }

    // ---------------------------------------------------------------- botones

    enum Tipo { PRIMARIO, SECUNDARIO, PELIGRO }

    /** Boton plano con esquinas redondeadas, color segun su tipo y texto de ayuda al pasar el mouse. */
    static JButton boton(String texto, Tipo tipo, String ayuda, Runnable accion) {
        BotonPlano b = new BotonPlano(texto, tipo);
        b.setToolTipText("<html><div style='width:260px'>" + ayuda + "</div></html>");
        b.addActionListener(e -> accion.run());
        return b;
    }

    static final class BotonPlano extends JButton {
        private final Tipo tipo;

        BotonPlano(String texto, Tipo tipo) {
            super(texto);
            this.tipo = tipo;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setFont(NEGRITA);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(7, 12, 7, 12));
            setForeground(tipo == Tipo.SECUNDARIO ? PRIMARIO : Color.WHITE);
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            boolean encima = getModel().isRollover() || getModel().isPressed();
            Color fondo;
            Color borde = null;
            if (!isEnabled()) {
                fondo = new Color(0xE1E5E8);
            } else if (tipo == Tipo.PRIMARIO) {
                fondo = encima ? PRIMARIO_HOVER : PRIMARIO;
            } else if (tipo == Tipo.PELIGRO) {
                fondo = encima ? PELIGRO_HOVER : PELIGRO;
            } else {
                fondo = encima ? new Color(0xE4F1ED) : Color.WHITE;
                borde = PRIMARIO;
            }
            g.setColor(fondo);
            g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            if (borde != null && isEnabled()) {
                g.setColor(borde);
                g.setStroke(new BasicStroke(1.2f));
                g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            }
            g.dispose();
            setForeground(!isEnabled() ? TEXTO_SUAVE : tipo == Tipo.SECUNDARIO ? PRIMARIO : Color.WHITE);
            super.paintComponent(g0);
        }
    }

    // ---------------------------------------------------------------- tarjetas

    /** Borde redondeado de 1 px. */
    static Border bordeRedondeado(Color color, int radio) {
        return new AbstractBorder() {
            @Override
            public void paintBorder(Component c, Graphics g0, int x, int y, int w, int h) {
                Graphics2D g = (Graphics2D) g0.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(color);
                g.drawRoundRect(x, y, w - 1, h - 1, radio, radio);
                g.dispose();
            }

            @Override
            public Insets getBorderInsets(Component c) {
                return new Insets(1, 1, 1, 1);
            }
        };
    }

    /** Panel blanco con borde redondeado y un encabezado: circulo con el numero del paso + titulo + subtitulo. */
    static JPanel tarjeta(String numero, String titulo, String subtitulo) {
        JPanel p = new JPanel();
        p.setLayout(new javax.swing.BoxLayout(p, javax.swing.BoxLayout.Y_AXIS));
        p.setBackground(TARJETA);
        p.setBorder(BorderFactory.createCompoundBorder(bordeRedondeado(BORDE_SUAVE, 14),
                BorderFactory.createEmptyBorder(10, 12, 12, 12)));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel encabezado = new JPanel(new BorderLayout(10, 0));
        encabezado.setOpaque(false);
        encabezado.add(new Insignia(numero), BorderLayout.WEST);
        JLabel t = new JLabel("<html><b style='font-size:11px'>" + titulo + "</b><br><span style='color:#5F6B76'>"
                + subtitulo + "</span></html>");
        t.setForeground(TEXTO);
        encabezado.add(t, BorderLayout.CENTER);
        encabezado.setAlignmentX(Component.LEFT_ALIGNMENT);
        encabezado.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        encabezado.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, encabezado.getPreferredSize().height));
        p.add(encabezado);
        return p;
    }

    /** Circulo de color con el numero del paso. */
    static final class Insignia extends JLabel {
        Insignia(String texto) {
            super(texto, CENTER);
            setFont(NEGRITA.deriveFont(14f));
            setForeground(Color.WHITE);
            setPreferredSize(new java.awt.Dimension(28, 28));
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(PRIMARIO);
            int d = Math.min(getWidth(), getHeight());
            g.fillOval((getWidth() - d) / 2, (getHeight() - d) / 2, d, d);
            g.dispose();
            super.paintComponent(g0);
        }
    }

    /** Indicador del encabezado: numero grande y descripcion pequeña. */
    static final class Indicador extends JPanel {
        private final JLabel valor = new JLabel("0");

        Indicador(String descripcion) {
            setLayout(new BorderLayout());
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 6));
            valor.setFont(NEGRITA.deriveFont(20f));
            valor.setForeground(Color.WHITE);
            JLabel d = new JLabel(descripcion + "  ");
            d.setForeground(new Color(0xBFD9D1));
            d.setFont(BASE.deriveFont(11f));
            add(valor, BorderLayout.CENTER);
            add(d, BorderLayout.SOUTH);
        }

        void setValor(String texto) {
            valor.setText(texto);
        }
    }

    /** Dibuja un texto centrado en (x, y). */
    static void textoCentrado(Graphics2D g, String texto, int x, int y) {
        FontMetrics fm = g.getFontMetrics();
        g.drawString(texto, x - fm.stringWidth(texto) / 2, y + fm.getAscent() / 2 - 2);
    }
}
