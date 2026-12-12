package unal.residencias.ui;

import unal.residencias.Estudiante;
import unal.residencias.GestorResidencias;
import unal.residencias.GestorResidencias.MetodoAsignacion;
import unal.residencias.utils.ArchivoCSV;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.Scrollable;
import javax.swing.SpinnerNumberModel;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.io.File;
import java.util.Random;

/**
 * Formularios de la izquierda. Cada boton llama a un requisito funcional del gestor,
 * mide cuanto tardo la operacion y muestra el resultado en la barra de estado.
 */
public class PanelOperaciones extends JPanel implements Scrollable {

    private final GestorResidencias gestor;
    private final VentanaPrincipal ventana;

    private final JSpinner cupos = new JSpinner(new SpinnerNumberModel(5, 0, 10_000_000, 1));
    private final JComboBox<MetodoAsignacion> metodo = new JComboBox<>(MetodoAsignacion.values());
    private final JTextField idNuevo = new JTextField();
    private final JTextField nombreNuevo = new JTextField();
    private final JSpinner puntajeNuevo = new JSpinner(new SpinnerNumberModel(500, GestorResidencias.PUNTAJE_MINIMO, GestorResidencias.PUNTAJE_MAXIMO, 1));
    private final JTextField idConsulta = new JTextField();
    private final JLabel resultado = new JLabel();
    private final JSpinner puntajeModificado = new JSpinner(new SpinnerNumberModel(500, GestorResidencias.PUNTAJE_MINIMO, GestorResidencias.PUNTAJE_MAXIMO, 1));
    private final JSpinner cantidadAleatorios = new JSpinner(new SpinnerNumberModel(20, 1, 1_000_000, 10));

    public PanelOperaciones(GestorResidencias gestor, VentanaPrincipal ventana) {
        this.gestor = gestor;
        this.ventana = ventana;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Estilo.FONDO);
        setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 6));

        add(seccionCupos());
        add(Box.createVerticalStrut(10));
        add(seccionRegistro());
        add(Box.createVerticalStrut(10));
        add(seccionConsulta());
        add(Box.createVerticalStrut(10));
        add(seccionDatos());
        add(Box.createVerticalGlue());

        cupos.setToolTipText("Cuántos cupos de residencia hay disponibles (RF1).");
        metodo.setToolTipText("<html>Estructura usada para elegir a los de menor puntaje.<br>"
                + "Árbol AVL: O(log n + k), es la más rápida.<br>Montículo: O(n + k log n), se deja para comparar.</html>");
        idConsulta.setToolTipText("Escriba un ID y presione Enter, o haga doble clic en una fila de la tabla.");
        cantidadAleatorios.setToolTipText("Cuántos estudiantes inventados se agregan (de 1 a 1.000.000).");
    }

    // El panel se ajusta al ancho visible (sin barra horizontal) y solo se desplaza en vertical.
    @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
    @Override public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 16; }
    @Override public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return r.height; }
    @Override public boolean getScrollableTracksViewportWidth() { return true; }
    @Override public boolean getScrollableTracksViewportHeight() { return false; }

    // ------------------------------------------------------------------ construccion de secciones

    /** Fila con una etiqueta y un campo. */
    private JPanel fila(String etiqueta, JComponent campo) {
        JPanel f = new JPanel(new GridLayout(1, 2, 8, 0));
        f.setOpaque(false);
        JLabel l = new JLabel(etiqueta);
        l.setForeground(Estilo.TEXTO_SUAVE);
        f.add(l);
        f.add(campo);
        return limitarAlto(f);
    }

    /** Fila con uno o varios botones del mismo ancho. */
    private JPanel botones(JButton... bs) {
        JPanel f = new JPanel(new GridLayout(1, bs.length, 8, 0));
        f.setOpaque(false);
        for (JButton b : bs) f.add(b);
        return limitarAlto(f);
    }

    private JPanel limitarAlto(JPanel p) {
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, p.getPreferredSize().height + 6));
        return p;
    }

    private JPanel seccionCupos() {
        JPanel p = Estilo.tarjeta("1", "Cupos y asignación", "RF1 · RF5 — a menor puntaje, mayor prioridad");
        p.add(fila("Cupos disponibles", cupos));
        p.add(fila("Asignar usando", metodo));
        p.add(botones(
                Estilo.boton("Guardar cupos", Estilo.Tipo.SECUNDARIO,
                        "<b>RF1.</b> Guarda la cantidad de cupos. Si ya se había asignado, la asignación se recalcula sola.",
                        this::guardarCupos),
                Estilo.boton("Asignar cupos", Estilo.Tipo.PRIMARIO,
                        "<b>RF5.</b> Da los cupos a los estudiantes de menor puntaje usando la estructura elegida. "
                                + "Los resultados aparecen en las pestañas <i>Con residencia</i> y <i>Sin residencia</i> (RF6).",
                        this::asignar)));
        return p;
    }

    private JPanel seccionRegistro() {
        JPanel p = Estilo.tarjeta("2", "Registrar estudiante", "RF2 — se guarda en la tabla hash y en el árbol AVL");
        p.add(fila("ID", idNuevo));
        p.add(fila("Nombre completo", nombreNuevo));
        p.add(fila("Puntaje (0 a 1000)", puntajeNuevo));
        p.add(botones(Estilo.boton("Registrar estudiante", Estilo.Tipo.PRIMARIO,
                "<b>RF2.</b> Agrega al estudiante. El ID no se puede repetir y el puntaje debe estar entre 0 y 1000.",
                this::registrar)));
        return p;
    }

    private JPanel seccionConsulta() {
        JPanel p = Estilo.tarjeta("3", "Consultar, modificar o eliminar", "RF3 · RF7 · RF8 — búsqueda por ID con tabla hash");
        p.add(fila("ID del estudiante", idConsulta));
        idConsulta.addActionListener(e -> consultar(idConsulta.getText()));
        p.add(botones(
                Estilo.boton("Buscar", Estilo.Tipo.PRIMARIO,
                        "<b>RF3.</b> Muestra los datos completos del estudiante buscándolo en la tabla hash, O(1) promedio.",
                        () -> consultar(idConsulta.getText())),
                Estilo.boton("Comparar con árbol", Estilo.Tipo.SECUNDARIO,
                        "Mide la misma búsqueda por ID en la tabla hash y recorriendo el árbol AVL, O(n), "
                                + "para ver la diferencia de tiempo.",
                        this::compararBusqueda)));

        resultado.setOpaque(true);
        resultado.setBackground(Estilo.FONDO);
        resultado.setBorder(BorderFactory.createCompoundBorder(Estilo.bordeRedondeado(Estilo.BORDE_SUAVE, 10),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        resultado.setVerticalAlignment(JLabel.TOP);
        JPanel caja = new JPanel(new BorderLayout());
        caja.setOpaque(false);
        caja.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
        caja.add(resultado);
        caja.setAlignmentX(Component.LEFT_ALIGNMENT);
        caja.setPreferredSize(new Dimension(10, 104));
        caja.setMaximumSize(new Dimension(Integer.MAX_VALUE, 104));
        p.add(caja);
        mostrarMensaje("Escriba un ID y presione&nbsp;<b>Buscar</b>, o haga doble clic en una fila de la tabla.");

        p.add(fila("Nuevo puntaje", puntajeModificado));
        p.add(botones(
                Estilo.boton("Modificar puntaje", Estilo.Tipo.SECUNDARIO,
                        "<b>RF7.</b> Cambia el puntaje del estudiante consultado. El sistema lo saca del árbol AVL, "
                                + "le pone el nuevo puntaje y lo vuelve a insertar en su nueva posición.",
                        this::modificar),
                Estilo.boton("Eliminar", Estilo.Tipo.PELIGRO,
                        "<b>RF8.</b> Borra al estudiante consultado de la tabla hash y del árbol AVL (pide confirmación).",
                        this::eliminar)));
        return p;
    }

    private JPanel seccionDatos() {
        JPanel p = Estilo.tarjeta("4", "Datos de prueba y archivos", "Datos aleatorios o archivo .csv");
        p.add(fila("Cantidad aleatoria", cantidadAleatorios));
        p.add(botones(Estilo.boton("Generar aleatorios", Estilo.Tipo.PRIMARIO,
                "Agrega estudiantes inventados con ID único, nombre y puntaje al azar. Sirve para probar con muchos datos.",
                this::generar)));
        p.add(botones(
                Estilo.boton("Cargar archivo…", Estilo.Tipo.SECUNDARIO,
                        "Lee estudiantes y cupos de un archivo .csv (por ejemplo, datos/estudiantes_ejemplo.csv). "
                                + "Las filas con errores se omiten.",
                        this::cargar),
                Estilo.boton("Guardar archivo…", Estilo.Tipo.SECUNDARIO,
                        "Guarda todos los estudiantes y los cupos en un archivo .csv para cargarlos después.",
                        this::guardar)));
        p.add(botones(Estilo.boton("Borrar todos los datos", Estilo.Tipo.PELIGRO,
                "Vacía el programa (pide confirmación). Los archivos guardados no se tocan.",
                this::borrarTodo)));
        JLabel nota = new JLabel("<html><div style='color:#5F6B76'>Con más de 100.000 estudiantes, generar o cargar "
                + "puede tardar unos segundos.</div></html>");
        nota.setAlignmentX(Component.LEFT_ALIGNMENT);
        nota.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));
        p.add(nota);
        return p;
    }

    // ------------------------------------------------------------------ acciones

    private void guardarCupos() {
        try {
            long t = System.nanoTime();
            gestor.configurarCupos((Integer) cupos.getValue());
            t = System.nanoTime() - t;
            ventana.refrescar();
            ventana.mostrarEstado("RF1: cupos disponibles = " + VentanaPrincipal.formatoEntero(gestor.getCuposDisponibles())
                    + (gestor.isAsignacionRealizada() ? " (se reasignó automáticamente en " + VentanaPrincipal.formatoTiempo(t) + ")" : "."));
        } catch (IllegalArgumentException ex) {
            ventana.mostrarError(ex.getMessage());
        }
    }

    private void asignar() {
        try {
            gestor.configurarCupos((Integer) cupos.getValue());
            MetodoAsignacion m = (MetodoAsignacion) metodo.getSelectedItem();
            long t = System.nanoTime();
            int asignados = gestor.asignarCupos(m);
            t = System.nanoTime() - t;
            ventana.refrescar();
            ventana.mostrarEstado("RF5: se asignaron " + VentanaPrincipal.formatoEntero(asignados) + " cupos con "
                    + m + " en " + VentanaPrincipal.formatoTiempo(t) + ". Vea las pestañas RF6.");
        } catch (IllegalArgumentException ex) {
            ventana.mostrarError(ex.getMessage());
        }
    }

    private void registrar() {
        try {
            long t = System.nanoTime();
            Estudiante e = gestor.registrarEstudiante(idNuevo.getText(), nombreNuevo.getText(), (Integer) puntajeNuevo.getValue());
            t = System.nanoTime() - t;
            idNuevo.setText("");
            nombreNuevo.setText("");
            ventana.refrescar();
            ventana.resaltar(e);
            ventana.mostrarEstado("RF2: registrado " + e.getNombreCompleto() + " (hash + AVL) en " + VentanaPrincipal.formatoTiempo(t) + ".");
        } catch (IllegalArgumentException ex) {
            ventana.mostrarError(ex.getMessage());
        }
    }

    /** RF3: busca en la tabla hash y muestra los datos completos. */
    public void consultar(String id) {
        idConsulta.setText(id == null ? "" : id.trim());
        long t = System.nanoTime();
        Estudiante e = gestor.buscarPorId(id);
        t = System.nanoTime() - t;
        if (e == null) {
            mostrarMensaje("<span style='color:#B83A2E'>No existe un estudiante con el ID <b>" + idConsulta.getText() + "</b>.</span>");
            ventana.resaltar(null);
            ventana.mostrarEstado("RF3: ID no encontrado (búsqueda en tabla hash: " + VentanaPrincipal.formatoTiempo(t) + ").");
            return;
        }
        mostrarEstudiante(e);
        puntajeModificado.setValue(e.getPuntajeSocioeconomico());
        ventana.resaltar(e);
        ventana.mostrarEstado("RF3: estudiante encontrado con la tabla hash en " + VentanaPrincipal.formatoTiempo(t) + " (O(1) promedio).");
    }

    private void mostrarMensaje(String html) {
        resultado.setText("<html>" + html + "</html>");
    }

    private void mostrarEstudiante(Estudiante e) {
        String estado = e.isAsignado()
                ? "<span style='color:#1E7B3A'><b>● Con residencia</b></span>"
                : "<span style='color:#5F6B76'>○ Sin residencia</span>";
        mostrarMensaje("<b style='font-size:11px'>" + e.getNombreCompleto() + "</b><br>"
                + "ID: " + e.getId() + "<br>"
                + "Puntaje: <b>" + e.getPuntajeSocioeconomico() + "</b><br>" + estado);
    }

    /** Muestra la diferencia entre buscar por ID en la tabla hash (O(1)) y recorriendo el AVL (O(n)). */
    private void compararBusqueda() {
        String id = idConsulta.getText().trim();
        if (id.isEmpty()) {
            ventana.mostrarError("Escriba primero un ID para comparar.");
            return;
        }
        long t1 = System.nanoTime();
        Estudiante porHash = gestor.buscarPorId(id);
        t1 = System.nanoTime() - t1;
        long t2 = System.nanoTime();
        Estudiante porArbol = gestor.getArbol().buscarPorIdRecorriendo(id);
        t2 = System.nanoTime() - t2;
        String encontrado = (porHash != null && porHash == porArbol) ? "encontrado" : "no encontrado";
        ventana.mostrarEstado("Búsqueda por ID (" + encontrado + "): tabla hash " + VentanaPrincipal.formatoTiempo(t1)
                + " vs. recorrer el árbol AVL " + VentanaPrincipal.formatoTiempo(t2)
                + ". El AVL está ordenado por puntaje, no por ID, por eso debe recorrerse completo.");
    }

    private void modificar() {
        String id = idConsulta.getText();
        try {
            long t = System.nanoTime();
            Estudiante e = gestor.modificarPuntaje(id, (Integer) puntajeModificado.getValue());
            t = System.nanoTime() - t;
            ventana.refrescar();
            mostrarEstudiante(e);
            ventana.resaltar(e);
            ventana.mostrarEstado("RF7: puntaje actualizado y estudiante reubicado en el AVL en " + VentanaPrincipal.formatoTiempo(t)
                    + (gestor.isAsignacionRealizada() ? " (incluye reasignar cupos)." : "."));
        } catch (IllegalArgumentException ex) {
            ventana.mostrarError(ex.getMessage());
        }
    }

    private void eliminar() {
        Estudiante e = gestor.buscarPorId(idConsulta.getText());
        if (e == null) {
            ventana.mostrarError("No existe un estudiante con el ID '" + idConsulta.getText().trim() + "'.");
            return;
        }
        int r = JOptionPane.showConfirmDialog(ventana, "¿Eliminar a " + e.getNombreCompleto() + " (ID " + e.getId() + ")?",
                "Eliminar estudiante", JOptionPane.YES_NO_OPTION);
        if (r != JOptionPane.YES_OPTION) return;
        long t = System.nanoTime();
        gestor.eliminarEstudiante(e.getId());
        t = System.nanoTime() - t;
        mostrarMensaje("Estudiante <b>" + e.getId() + "</b> eliminado.");
        ventana.resaltar(null);
        ventana.refrescar();
        ventana.mostrarEstado("RF8: eliminado de la tabla hash y del árbol AVL en " + VentanaPrincipal.formatoTiempo(t)
                + (gestor.isAsignacionRealizada() ? " (incluye reasignar cupos)." : "."));
    }

    private void generar() {
        int n = (Integer) cantidadAleatorios.getValue();
        ventana.ejecutarLargo("Generando " + VentanaPrincipal.formatoEntero(n) + " estudiantes aleatorios", () -> {
            gestor.generarAleatorios(n, new Random());
            return "Total en el sistema: " + VentanaPrincipal.formatoEntero(gestor.cantidadEstudiantes()) + ".";
        });
    }

    private JFileChooser selector() {
        File carpeta = new File("datos");
        JFileChooser fc = new JFileChooser(carpeta.isDirectory() ? carpeta : new File("."));
        fc.setFileFilter(new FileNameExtensionFilter("Archivos CSV (separados por ;)", "csv"));
        return fc;
    }

    private void cargar() {
        JFileChooser fc = selector();
        if (fc.showOpenDialog(ventana) != JFileChooser.APPROVE_OPTION) return;
        File archivo = fc.getSelectedFile();
        ventana.ejecutarLargo("Cargando " + archivo.getName(), () -> {
            ArchivoCSV.ResultadoCarga r = ArchivoCSV.cargar(gestor, archivo);
            return r.cargados + " estudiantes cargados, " + r.omitidos + " filas omitidas"
                    + (r.primerError != null ? " (" + r.primerError + ")" : "") + ".";
        });
    }

    private void guardar() {
        JFileChooser fc = selector();
        fc.setSelectedFile(new File("estudiantes.csv"));
        if (fc.showSaveDialog(ventana) != JFileChooser.APPROVE_OPTION) return;
        File elegido = fc.getSelectedFile();
        File archivo = elegido.getName().toLowerCase().endsWith(".csv") ? elegido : new File(elegido.getPath() + ".csv");
        ventana.ejecutarLargo("Guardando " + archivo.getName(), () -> {
            ArchivoCSV.guardar(gestor, archivo);
            return "Archivo: " + archivo.getAbsolutePath();
        });
    }

    private void borrarTodo() {
        int r = JOptionPane.showConfirmDialog(ventana, "¿Borrar todos los estudiantes cargados en el programa?\n"
                + "(Los archivos guardados no se tocan.)", "Borrar datos", JOptionPane.YES_NO_OPTION);
        if (r != JOptionPane.YES_OPTION) return;
        gestor.limpiar();
        mostrarMensaje("Se borraron los datos del programa.");
        ventana.resaltar(null);
        ventana.refrescar();
        ventana.mostrarEstado("Se borraron los datos del programa.");
    }

    // ------------------------------------------------------------------ utilidades para la ventana

    /** Actualiza el campo de cupos cuando cambian desde un archivo cargado. */
    public void sincronizar() {
        cupos.setValue(gestor.getCuposDisponibles());
    }

    /** Activa o desactiva todos los controles (mientras corre una tarea larga). */
    public void habilitar(boolean activo) {
        habilitarRecursivo(this, activo);
    }

    private void habilitarRecursivo(Component c, boolean activo) {
        c.setEnabled(activo);
        if (c instanceof Container) {
            for (Component hijo : ((Container) c).getComponents()) habilitarRecursivo(hijo, activo);
        }
    }
}
