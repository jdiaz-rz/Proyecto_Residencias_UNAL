package unal.residencias;

import unal.residencias.estructuras.ArbolAVL;
import unal.residencias.estructuras.ListaDinamica;
import unal.residencias.estructuras.MonticuloMin;
import unal.residencias.estructuras.TablaHash;
import unal.residencias.utils.GeneradorDatos;

import java.util.Random;

/**
 * Logica central de SAPRU. Combina tres estructuras hechas a mano:
 *  - TablaHash   (ID -> Estudiante): consulta, modificacion y eliminacion por ID en O(1) promedio.
 *  - ArbolAVL    (orden por puntaje): listado ordenado y reubicacion de prioridad en O(log n).
 *  - MonticuloMin: alternativa para la asignacion de cupos (se compara contra el AVL).
 * Cada estudiante es un unico objeto; la tabla y el arbol guardan referencias al mismo objeto.
 */
public class GestorResidencias {

    public static final int PUNTAJE_MINIMO = 0;
    public static final int PUNTAJE_MAXIMO = 1000;

    /** Estructura usada para elegir a los estudiantes de menor puntaje (RF5). */
    public enum MetodoAsignacion {
        ARBOL_AVL("Árbol AVL"), MONTICULO("Montículo mínimo");

        private final String nombre;
        MetodoAsignacion(String nombre) { this.nombre = nombre; }
        @Override public String toString() { return nombre; }
    }

    private final TablaHash indicePorId = new TablaHash();
    private final ArbolAVL arbolPrioridad = new ArbolAVL();
    private ListaDinamica asignadosActuales = new ListaDinamica();
    private int cuposDisponibles;
    private boolean asignacionRealizada;
    private MetodoAsignacion ultimoMetodo = MetodoAsignacion.ARBOL_AVL;

    // ------------------------------------------------------------------ RF1

    /** RF1: define cuantos cupos hay. Si ya se habia asignado, se recalcula. */
    public void configurarCupos(int cupos) {
        if (cupos < 0) throw new IllegalArgumentException("Los cupos no pueden ser negativos.");
        cuposDisponibles = cupos;
        reasignarSiCorresponde();
    }

    // ------------------------------------------------------------------ RF2

    /** RF2: registra un estudiante en la tabla hash y en el arbol AVL. O(log n). */
    public Estudiante registrarEstudiante(String id, String nombre, int puntaje) {
        id = (id == null) ? "" : id.trim();
        nombre = (nombre == null) ? "" : nombre.trim();
        validarId(id);
        if (nombre.isEmpty()) throw new IllegalArgumentException("El nombre no puede estar vacío.");
        if (nombre.contains(";")) throw new IllegalArgumentException("El nombre no puede contener ';'.");
        validarPuntaje(puntaje);
        if (indicePorId.contiene(id)) throw new IllegalArgumentException("Ya existe un estudiante con el ID " + id + ".");

        Estudiante e = new Estudiante(id, nombre, puntaje);
        indicePorId.insertar(id, e);
        arbolPrioridad.insertar(e);
        reasignarSiCorresponde();
        return e;
    }

    /** Agrega 'cantidad' estudiantes aleatorios con IDs que no chocan con los existentes. */
    public void generarAleatorios(int cantidad, Random random) {
        ListaDinamica nuevos = GeneradorDatos.generar(cantidad, random, indicePorId);
        for (int i = 0; i < nuevos.tamaño(); i++) {
            Estudiante e = nuevos.obtener(i);
            indicePorId.insertar(e.getId(), e);
            arbolPrioridad.insertar(e);
        }
        reasignarSiCorresponde();
    }

    // ------------------------------------------------------------------ RF3

    /** RF3: datos completos de un estudiante por su ID. O(1) promedio (tabla hash). */
    public Estudiante buscarPorId(String id) {
        return (id == null) ? null : indicePorId.buscar(id.trim());
    }

    // ------------------------------------------------------------------ RF4

    /** RF4: todos los estudiantes en orden creciente de puntaje. O(n) (recorrido in-orden). */
    public ListaDinamica listarPorPuntaje() {
        ListaDinamica lista = new ListaDinamica();
        arbolPrioridad.recorrerInOrden(lista);
        return lista;
    }

    // ------------------------------------------------------------------ RF5

    /**
     * RF5: asigna los cupos a los estudiantes de menor puntaje.
     *  - ARBOL_AVL : recorrido in-orden parcial           -> O(k + log n)
     *  - MONTICULO : heapify de todos + k extracciones    -> O(n + k log n)
     * Retorna cuantos estudiantes quedaron con cupo.
     */
    public int asignarCupos(MetodoAsignacion metodo) {
        // Quitar la asignacion anterior: solo se recorren los que la tenian, O(k)
        for (int i = 0; i < asignadosActuales.tamaño(); i++) asignadosActuales.obtener(i).setAsignado(false);

        int k = Math.min(cuposDisponibles, indicePorId.tamaño());
        ListaDinamica elegidos = new ListaDinamica();

        if (metodo == MetodoAsignacion.ARBOL_AVL) {
            arbolPrioridad.extraerMinimos(k, elegidos);
        } else {
            ListaDinamica todos = new ListaDinamica();
            indicePorId.recorrer(todos);           // datos sin ordenar
            MonticuloMin monticulo = new MonticuloMin();
            monticulo.construir(todos);            // O(n)
            for (int i = 0; i < k; i++) elegidos.agregar(monticulo.extraerMin()); // O(k log n)
        }

        for (int i = 0; i < elegidos.tamaño(); i++) elegidos.obtener(i).setAsignado(true);
        asignadosActuales = elegidos;
        asignacionRealizada = true;
        ultimoMetodo = metodo;
        return elegidos.tamaño();
    }

    // ------------------------------------------------------------------ RF6

    /** RF6: estudiantes con residencia, ordenados por puntaje. */
    public ListaDinamica listarAsignados() {
        return filtrar(true);
    }

    /** RF6: estudiantes sin residencia, ordenados por puntaje. */
    public ListaDinamica listarNoAsignados() {
        return filtrar(false);
    }

    private ListaDinamica filtrar(boolean asignado) {
        ListaDinamica todos = listarPorPuntaje();
        ListaDinamica resultado = new ListaDinamica();
        for (int i = 0; i < todos.tamaño(); i++) {
            if (todos.obtener(i).isAsignado() == asignado) resultado.agregar(todos.obtener(i));
        }
        return resultado;
    }

    // ------------------------------------------------------------------ RF7

    /**
     * RF7: cambia el puntaje y reubica al estudiante. Hash O(1) + AVL eliminar O(log n) + insertar O(log n).
     * Si ya habia asignacion, se recalcula para que el cambio se refleje en los cupos.
     */
    public Estudiante modificarPuntaje(String id, int nuevoPuntaje) {
        validarPuntaje(nuevoPuntaje);
        Estudiante e = buscarPorId(id);
        if (e == null) throw new IllegalArgumentException("No existe un estudiante con el ID " + id + ".");
        arbolPrioridad.eliminar(e);              // se elimina con el puntaje VIEJO
        e.setPuntajeSocioeconomico(nuevoPuntaje);
        arbolPrioridad.insertar(e);              // se reinserta con el puntaje NUEVO
        reasignarSiCorresponde();
        return e;
    }

    // ------------------------------------------------------------------ RF8

    /** RF8: elimina al estudiante de la tabla hash y del arbol. O(log n). */
    public Estudiante eliminarEstudiante(String id) {
        Estudiante e = (id == null) ? null : indicePorId.eliminar(id.trim());
        if (e == null) throw new IllegalArgumentException("No existe un estudiante con el ID " + id + ".");
        arbolPrioridad.eliminar(e);
        e.setAsignado(false);
        reasignarSiCorresponde();
        return e;
    }

    // ------------------------------------------------------------------ utilidades

    /** Si ya se habian asignado cupos, se vuelven a asignar para reflejar el cambio. */
    private void reasignarSiCorresponde() {
        if (asignacionRealizada) asignarCupos(ultimoMetodo);
    }

    public void limpiar() {
        indicePorId.limpiar();
        arbolPrioridad.limpiar();
        asignadosActuales = new ListaDinamica();
        asignacionRealizada = false;
    }

    private static void validarId(String id) {
        if (id.isEmpty()) throw new IllegalArgumentException("El ID no puede estar vacío.");
        for (int i = 0; i < id.length(); i++) {
            char c = id.charAt(i);
            if (!Character.isLetterOrDigit(c) && c != '-') {
                throw new IllegalArgumentException("El ID solo puede tener letras, números o '-'.");
            }
        }
    }

    private static void validarPuntaje(int puntaje) {
        if (puntaje < PUNTAJE_MINIMO || puntaje > PUNTAJE_MAXIMO) {
            throw new IllegalArgumentException("El puntaje debe estar entre " + PUNTAJE_MINIMO + " y " + PUNTAJE_MAXIMO + ".");
        }
    }

    public int cantidadEstudiantes() { return indicePorId.tamaño(); }

    public int getCuposDisponibles() { return cuposDisponibles; }

    public boolean isAsignacionRealizada() { return asignacionRealizada; }

    public int cantidadAsignados() { return asignadosActuales.tamaño(); }

    public MetodoAsignacion getUltimoMetodo() { return ultimoMetodo; }

    /** Acceso de solo lectura al arbol (para dibujarlo en la ventana). */
    public ArbolAVL getArbol() { return arbolPrioridad; }

    /** Acceso de solo lectura a la tabla hash (para mostrar sus estadisticas). */
    public TablaHash getTabla() { return indicePorId; }

    /** Todos los estudiantes sin ordenar (orden de la tabla hash). Se usa para construir el monticulo. */
    public ListaDinamica listarSinOrden() {
        ListaDinamica lista = new ListaDinamica();
        indicePorId.recorrer(lista);
        return lista;
    }
}
