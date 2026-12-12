package unal.residencias.ui;

import unal.residencias.Estudiante;
import unal.residencias.GestorResidencias;
import unal.residencias.estructuras.ListaDinamica;
import unal.residencias.estructuras.TablaHash;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;

/**
 * Ventana principal del prototipo. A la izquierda estan las operaciones (RF1-RF8);
 * en el centro, pestañas con los listados (RF4, RF6) y los dibujos del arbol AVL y del monticulo.
 */
public class VentanaPrincipal extends JFrame {

    private final GestorResidencias gestor;
    private final ModeloTablaEstudiantes modeloTodos = new ModeloTablaEstudiantes();
    private final ModeloTablaEstudiantes modeloCon = new ModeloTablaEstudiantes();
    private final ModeloTablaEstudiantes modeloSin = new ModeloTablaEstudiantes();
    private final JTabbedPane pestañas = new JTabbedPane();
    private final Estilo.Indicador indEstudiantes = new Estilo.Indicador("estudiantes");
    private final Estilo.Indicador indCupos = new Estilo.Indicador("cupos");
    private final Estilo.Indicador indAsignados = new Estilo.Indicador("con residencia");
    private final Estilo.Indicador indAltura = new Estilo.Indicador("altura del AVL");
    private final Estilo.Indicador indHash = new Estilo.Indicador("carga tabla hash");
    private final JLabel estado = new JLabel(" ");
    private final JPanel barraEstado = new JPanel(new BorderLayout());
    private final PanelOperaciones operaciones;
    private final PanelArbolAVL panelArbol;
    private final PanelMonticulo panelMonticulo;
    private volatile boolean ocupado;

    public VentanaPrincipal(GestorResidencias gestor) {
        super("SAPRU - Sistema de Asignación Prioritaria de Residencias Universitarias");
        this.gestor = gestor;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1150, 720));
        setSize(1400, 860);
        setLocationRelativeTo(null);
        getContentPane().setBackground(Estilo.FONDO);

        operaciones = new PanelOperaciones(gestor, this);
        panelArbol = new PanelArbolAVL(gestor, this);
        panelMonticulo = new PanelMonticulo(gestor, this);

        pestañas.setFont(Estilo.BASE);
        pestañas.addTab("Todos por puntaje (RF4)", envolver(crearTabla(modeloTodos)));
        pestañas.addTab("Con residencia (RF6)", envolver(crearTabla(modeloCon)));
        pestañas.addTab("Sin residencia (RF6)", envolver(crearTabla(modeloSin)));
        pestañas.addTab("Árbol AVL (dibujo)", panelArbol);
        pestañas.addTab("Montículo (dibujo)", panelMonticulo);
        pestañas.setToolTipTextAt(0, "Recorrido in-orden del árbol AVL: todos los estudiantes del menor al mayor puntaje.");
        pestañas.setToolTipTextAt(1, "Estudiantes que obtuvieron cupo, ordenados por puntaje.");
        pestañas.setToolTipTextAt(2, "Estudiantes que se quedaron sin cupo, ordenados por puntaje.");
        pestañas.setToolTipTextAt(3, "Dibujo del árbol AVL real que usa el sistema.");
        pestañas.setToolTipTextAt(4, "Demostración del montículo mínimo: construirlo y extraer el mínimo paso a paso.");

        JPanel centro = new JPanel(new BorderLayout());
        centro.setBackground(Estilo.FONDO);
        centro.setBorder(BorderFactory.createEmptyBorder(10, 4, 0, 12));
        centro.add(pestañas, BorderLayout.CENTER);

        JScrollPane izquierda = new JScrollPane(operaciones);
        izquierda.setPreferredSize(new Dimension(400, 600));
        izquierda.setBorder(BorderFactory.createEmptyBorder());
        izquierda.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        izquierda.getViewport().setBackground(Estilo.FONDO);

        estado.setFont(Estilo.BASE);
        barraEstado.setBackground(Color.WHITE);
        barraEstado.add(estado, BorderLayout.CENTER);

        setLayout(new BorderLayout());
        add(crearEncabezado(), BorderLayout.NORTH);
        add(izquierda, BorderLayout.WEST);
        add(centro, BorderLayout.CENTER);
        add(barraEstado, BorderLayout.SOUTH);

        refrescar();
        mostrarEstado("Listo. Cargue datos/estudiantes_ejemplo.csv, genere datos aleatorios o registre estudiantes.");
    }

    private JPanel crearEncabezado() {
        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setBackground(Estilo.PRIMARIO_OSCURO);
        encabezado.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));

        JLabel titulo = new JLabel("<html><span style='font-size:20px'><b>SAPRU</b></span>"
                + "<span style='font-size:12px'>&nbsp;&nbsp;Residencias UNAL</span><br>"
                + "<span style='font-size:10px;color:#BFD9D1'>Sistema de Asignación Prioritaria de Residencias Universitarias"
                + "</span></html>");
        titulo.setForeground(Color.WHITE);
        encabezado.add(titulo, BorderLayout.CENTER);

        JPanel indicadores = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        indicadores.setOpaque(false);
        indicadores.add(indEstudiantes);
        indicadores.add(indCupos);
        indicadores.add(indAsignados);
        indicadores.add(indAltura);
        indicadores.add(indHash);
        JPanel ayuda = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 6));
        ayuda.setOpaque(false);
        ayuda.setBorder(BorderFactory.createEmptyBorder(0, 22, 0, 0));
        ayuda.add(Estilo.boton("¿Cómo se usa?", Estilo.Tipo.SECUNDARIO,
                "Muestra una guía corta de cómo usar el programa.", this::mostrarAyuda));
        indicadores.add(ayuda);
        encabezado.add(indicadores, BorderLayout.EAST);
        return encabezado;
    }

    private JScrollPane envolver(JTable tabla) {
        JScrollPane s = new JScrollPane(tabla);
        s.setBorder(BorderFactory.createLineBorder(Estilo.BORDE_SUAVE));
        s.getViewport().setBackground(Color.WHITE);
        return s;
    }

    /** Tabla con filas alternadas, estudiantes con residencia en verde y doble clic para consultar. */
    private JTable crearTabla(ModeloTablaEstudiantes modelo) {
        JTable tabla = new JTable(modelo);
        tabla.setFillsViewportHeight(true);
        tabla.setRowHeight(28);
        tabla.setShowVerticalLines(false);
        tabla.setGridColor(new Color(0xE6EAED));
        tabla.setSelectionBackground(new Color(0xFCE9C0));
        tabla.setSelectionForeground(Estilo.TEXTO);
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.getTableHeader().setFont(Estilo.NEGRITA);
        tabla.getTableHeader().setPreferredSize(new Dimension(0, 32));
        int[] anchos = {60, 120, 330, 80, 150};
        for (int i = 0; i < anchos.length; i++) tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);

        DefaultTableCellRenderer pintor = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object valor, boolean seleccionada,
                                                           boolean foco, int fila, int columna) {
                super.getTableCellRendererComponent(t, valor, seleccionada, false, fila, columna);
                Estudiante e = modelo.getEstudiante(fila);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                setHorizontalAlignment((columna == 0 || columna == 3) ? RIGHT : LEFT);
                setFont(columna == 3 ? Estilo.NEGRITA : Estilo.BASE);
                if (!seleccionada) {
                    setBackground(e.isAsignado() ? Estilo.CON_RESIDENCIA : (fila % 2 == 0 ? Color.WHITE : Estilo.FILA_ALTERNA));
                    setForeground(columna == 4 && e.isAsignado() ? Estilo.CON_RESIDENCIA_TEXTO
                            : columna == 4 || columna == 0 ? Estilo.TEXTO_SUAVE : Estilo.TEXTO);
                }
                if (columna == 4) setText(e.isAsignado() ? "●  Con residencia" : "○  Sin residencia");
                return this;
            }
        };
        tabla.setDefaultRenderer(Object.class, pintor);
        tabla.setDefaultRenderer(Integer.class, pintor);
        tabla.setDefaultRenderer(String.class, pintor);
        tabla.setToolTipText("Doble clic en una fila para consultar, modificar o eliminar a ese estudiante.");

        tabla.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int fila = tabla.getSelectedRow();
                if (e.getClickCount() == 2 && fila >= 0) operaciones.consultar(modelo.getEstudiante(fila).getId());
            }
        });
        return tabla;
    }

    /** Vuelve a leer las estructuras y actualiza listados, dibujos e indicadores. */
    public void refrescar() {
        ListaDinamica todos = gestor.listarPorPuntaje();     // recorrido in-orden del AVL
        ListaDinamica con = new ListaDinamica();
        ListaDinamica sin = new ListaDinamica();
        for (int i = 0; i < todos.tamaño(); i++) {
            Estudiante e = todos.obtener(i);
            if (e.isAsignado()) con.agregar(e); else sin.agregar(e);
        }
        modeloTodos.setDatos(todos);
        modeloCon.setDatos(con);
        modeloSin.setDatos(sin);
        pestañas.setTitleAt(0, "Todos por puntaje (RF4) · " + formatoEntero(todos.tamaño()));
        pestañas.setTitleAt(1, "Con residencia (RF6) · " + formatoEntero(con.tamaño()));
        pestañas.setTitleAt(2, "Sin residencia (RF6) · " + formatoEntero(sin.tamaño()));

        TablaHash t = gestor.getTabla();
        indEstudiantes.setValor(formatoEntero(gestor.cantidadEstudiantes()));
        indCupos.setValor(formatoEntero(gestor.getCuposDisponibles()));
        indAsignados.setValor(formatoEntero(con.tamaño()));
        indAltura.setValor(String.valueOf(gestor.getArbol().altura()));
        indHash.setValor(String.format("%.0f %%", t.factorCarga() * 100));

        operaciones.sincronizar();
        panelArbol.actualizar();
        panelMonticulo.reconstruir();
    }

    /**
     * Ejecuta una tarea larga (generar o cargar muchos datos) sin congelar la ventana.
     * La tarea retorna un texto que se agrega al mensaje de estado.
     */
    public void ejecutarLargo(String descripcion, Callable<String> tarea) {
        ocupado = true;
        operaciones.habilitar(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        mostrarEstado(descripcion + "...");
        panelArbol.actualizar();

        new SwingWorker<String, Void>() {
            private long nanos;

            @Override
            protected String doInBackground() throws Exception {
                long inicio = System.nanoTime();
                String detalle = tarea.call();
                nanos = System.nanoTime() - inicio;
                return detalle;
            }

            @Override
            protected void done() {
                ocupado = false;
                operaciones.habilitar(true);
                setCursor(Cursor.getDefaultCursor());
                try {
                    String detalle = get();
                    refrescar();
                    mostrarEstado(descripcion + " en " + formatoTiempo(nanos) + ". " + (detalle == null ? "" : detalle));
                } catch (ExecutionException ex) {
                    refrescar();
                    mostrarError(ex.getCause().getMessage());
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                }
            }
        }.execute();
    }

    public boolean isOcupado() { return ocupado; }

    public void mostrarEstado(String mensaje) {
        pintarEstado(Estilo.PRIMARIO, mensaje);
    }

    public void mostrarError(String mensaje) {
        pintarEstado(Estilo.PELIGRO, "Error: " + mensaje);
        JOptionPane.showMessageDialog(this, mensaje, "No se pudo completar", JOptionPane.WARNING_MESSAGE);
    }

    private void pintarEstado(Color color, String texto) {
        estado.setForeground(color.darker());
        estado.setText(texto);
        barraEstado.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 6, 0, 0, color), BorderFactory.createEmptyBorder(9, 14, 9, 14)));
    }

    /** Marca un estudiante (color naranja) en el dibujo del arbol. */
    public void resaltar(Estudiante e) {
        panelArbol.setResaltado(e);
    }

    private void mostrarAyuda() {
        JOptionPane.showMessageDialog(this, "<html><div style='width:430px'>"
                + "<h3>Cómo usar SAPRU</h3><ol>"
                + "<li><b>Cargar datos (paso 4):</b> <i>Cargar archivo</i> con <code>datos/estudiantes_ejemplo.csv</code>, "
                + "o <i>Generar aleatorios</i> (hasta 1.000.000).</li>"
                + "<li><b>Asignar (paso 1):</b> escriba los cupos, elija la estructura y pulse <i>Asignar cupos</i>.</li>"
                + "<li><b>Ver resultados:</b> pestañas <i>Todos por puntaje</i>, <i>Con residencia</i> y <i>Sin residencia</i> "
                + "(verde = tiene cupo).</li>"
                + "<li><b>Consultar (paso 3):</b> escriba un ID o haga doble clic en una fila. Desde ahí puede modificar "
                + "el puntaje o eliminar al estudiante; los cupos se recalculan solos.</li>"
                + "<li><b>Ver las estructuras:</b> pestañas <i>Árbol AVL</i> y <i>Montículo</i>.</li></ol>"
                + "<p>Pase el mouse sobre cualquier botón para ver qué hace. La barra inferior muestra cuánto tardó cada operación.</p>"
                + "</div></html>", "Ayuda", JOptionPane.INFORMATION_MESSAGE);
    }

    static String formatoTiempo(long nanos) {
        if (nanos < 1_000) return nanos + " ns";
        if (nanos < 1_000_000) return String.format("%.1f µs", nanos / 1_000.0);
        if (nanos < 1_000_000_000) return String.format("%.2f ms", nanos / 1_000_000.0);
        return String.format("%.2f s", nanos / 1_000_000_000.0);
    }

    static String formatoEntero(long n) {
        return String.format("%,d", n).replace(',', '.');
    }
}
