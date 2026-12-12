package unal.residencias.ui;

import unal.residencias.Estudiante;
import unal.residencias.estructuras.ListaDinamica;

import javax.swing.table.AbstractTableModel;

/** Adapta una ListaDinamica de estudiantes para mostrarla en una JTable (sin copiar los datos). */
public class ModeloTablaEstudiantes extends AbstractTableModel {

    private static final String[] COLUMNAS = {"#", "ID", "Nombre completo", "Puntaje", "Estado"};
    private ListaDinamica datos = new ListaDinamica();

    public void setDatos(ListaDinamica nuevos) {
        datos = nuevos;
        fireTableDataChanged();
    }

    public Estudiante getEstudiante(int fila) {
        return datos.obtener(fila);
    }

    @Override public int getRowCount() { return datos.tamaño(); }

    @Override public int getColumnCount() { return COLUMNAS.length; }

    @Override public String getColumnName(int columna) { return COLUMNAS[columna]; }

    @Override
    public Class<?> getColumnClass(int columna) {
        return (columna == 0 || columna == 3) ? Integer.class : String.class;
    }

    @Override
    public Object getValueAt(int fila, int columna) {
        Estudiante e = datos.obtener(fila);
        switch (columna) {
            case 0: return fila + 1;
            case 1: return e.getId();
            case 2: return e.getNombreCompleto();
            case 3: return e.getPuntajeSocioeconomico();
            default: return e.isAsignado() ? "Con residencia" : "Sin residencia";
        }
    }
}
