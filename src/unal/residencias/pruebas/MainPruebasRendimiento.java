package unal.residencias.pruebas;

import unal.residencias.Estudiante;
import unal.residencias.estructuras.ArbolAVL;
import unal.residencias.estructuras.ListaDinamica;
import unal.residencias.estructuras.MonticuloMin;
import unal.residencias.estructuras.TablaHash;
import unal.residencias.utils.GeneradorDatos;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Random;

/**
 * Analisis empirico de rendimiento (entrega final).
 *  - Tamaños n = 10^4, 10^5, 10^6.
 *  - Por cada n: 1 ejecucion de calentamiento (no se cuenta) + REPETICIONES medidas; se reporta promedio y desviacion.
 *  - Cronometro: System.nanoTime().
 *  - Las operaciones individuales (buscar, eliminar, modificar) se miden sobre M operaciones y se reporta el costo por operacion.
 * Salida: resultados/rendimiento.csv y graficas PNG en resultados/.
 * Ejecutar con memoria suficiente: java -Xmx2g -cp out unal.residencias.pruebas.MainPruebasRendimiento
 */
public class MainPruebasRendimiento {

    static final int[] TAMAÑOS = {10_000, 100_000, 1_000_000};
    static final int REPETICIONES = 5;
    static final int M = 10_000;            // operaciones individuales medidas
    static final int M_RECORRIDO = 50;      // busquedas O(n) recorriendo el AVL (son lentas)

    // Nombres de las mediciones: {estructura, operacion, complejidad teorica, unidad}
    static final String[][] MEDICIONES = {
        {"Tabla hash", "Insertar n estudiantes", "O(n) total, O(1) c/u", "ms"},
        {"Tabla hash", "Buscar por ID", "O(1) promedio", "ns/op"},
        {"Tabla hash", "Eliminar por ID", "O(1) promedio", "ns/op"},
        {"Árbol AVL", "Insertar n estudiantes", "O(n log n) total", "ms"},
        {"Árbol AVL", "Buscar por (puntaje, ID)", "O(log n)", "ns/op"},
        {"Árbol AVL", "Buscar solo por ID (recorrido)", "O(n)", "ns/op"},
        {"Árbol AVL", "Eliminar", "O(log n)", "ns/op"},
        {"Sistema (hash + AVL)", "Modificar puntaje (RF7)", "O(log n)", "ns/op"},
        {"Árbol AVL", "Asignar k = n/10 cupos (in-orden parcial)", "O(log n + k)", "ms"},
        {"Montículo", "Asignar k = n/10 cupos (heapify + k extracciones)", "O(n + k log n)", "ms"},
        {"Montículo", "Construir (heapify de Floyd)", "O(n)", "ms"},
        {"Montículo", "Insertar n uno a uno", "O(n log n)", "ms"},
        {"Lista dinámica", "Agregar n al final", "O(n) total, O(1) amortizado", "ms"},
        {"Lista dinámica", "Acceso por índice aleatorio", "O(1)", "ns/op"},
    };

    static long sumaControl; // evita que el compilador JIT elimine codigo "sin efecto"

    public static void main(String[] args) throws IOException {
        Locale.setDefault(Locale.ROOT);
        File carpeta = new File("resultados");
        carpeta.mkdirs();
        double[][][] valores = new double[MEDICIONES.length][TAMAÑOS.length][REPETICIONES];

        System.out.println("=== ANÁLISIS DE RENDIMIENTO SAPRU (entrega final) ===");
        System.out.println("Java " + System.getProperty("java.version") + " | repeticiones medidas por tamaño: " + REPETICIONES + " (+1 de calentamiento)");

        for (int t = 0; t < TAMAÑOS.length; t++) {
            int n = TAMAÑOS[t];
            System.out.println("\n--- n = " + n + " ---");
            ListaDinamica datos = GeneradorDatos.generar(n, new Random(2026 + t), null);
            for (int rep = -1; rep < REPETICIONES; rep++) {
                double[] r = ejecutarRonda(datos, new Random(rep + 10L * t));
                if (rep >= 0) {
                    for (int m = 0; m < MEDICIONES.length; m++) valores[m][t][rep] = r[m];
                    System.out.println("  repetición " + (rep + 1) + " lista");
                } else {
                    System.out.println("  calentamiento listo");
                }
            }
        }

        double[][] promedios = guardarCSV(valores, new File(carpeta, "rendimiento.csv"));
        imprimirTabla(promedios);
        generarGraficas(promedios, carpeta);
        System.out.println("\nArchivos generados en: " + carpeta.getAbsolutePath() + "   (control " + (sumaControl % 10) + ")");
    }

    /** Ejecuta todas las mediciones una vez. Retorna un valor por cada fila de MEDICIONES. */
    static double[] ejecutarRonda(ListaDinamica datos, Random rnd) {
        int n = datos.tamaño();
        int k = n / 10;
        double[] r = new double[MEDICIONES.length];
        int[] indices = new int[M];
        for (int i = 0; i < M; i++) indices[i] = rnd.nextInt(n);

        // ---------------- Tabla hash
        long t0 = System.nanoTime();
        TablaHash hash = new TablaHash();
        for (int i = 0; i < n; i++) hash.insertar(datos.obtener(i).getId(), datos.obtener(i));
        r[0] = ms(t0);

        t0 = System.nanoTime();
        for (int i = 0; i < M; i++) sumaControl += hash.buscar(datos.obtener(indices[i]).getId()).getPuntajeSocioeconomico();
        r[1] = nsPorOp(t0, M);

        // ---------------- Arbol AVL
        t0 = System.nanoTime();
        ArbolAVL avl = new ArbolAVL();
        for (int i = 0; i < n; i++) avl.insertar(datos.obtener(i));
        r[3] = ms(t0);

        t0 = System.nanoTime();
        for (int i = 0; i < M; i++) {
            Estudiante e = datos.obtener(indices[i]);
            sumaControl += avl.buscar(e.getPuntajeSocioeconomico(), e.getId()).getPuntajeSocioeconomico();
        }
        r[4] = nsPorOp(t0, M);

        t0 = System.nanoTime();
        for (int i = 0; i < M_RECORRIDO; i++) {
            sumaControl += avl.buscarPorIdRecorriendo(datos.obtener(indices[i]).getId()).getPuntajeSocioeconomico();
        }
        r[5] = nsPorOp(t0, M_RECORRIDO);

        // ---------------- Asignacion de cupos: AVL vs monticulo (mismo resultado, distinto costo)
        t0 = System.nanoTime();
        ListaDinamica elegidosAVL = new ListaDinamica();
        avl.extraerMinimos(k, elegidosAVL);
        r[8] = ms(t0);
        sumaControl += elegidosAVL.tamaño();

        ListaDinamica sinOrden = new ListaDinamica();
        hash.recorrer(sinOrden); // la entrada del monticulo llega sin ordenar (como en el sistema)
        t0 = System.nanoTime();
        MonticuloMin heapAsignacion = new MonticuloMin();
        heapAsignacion.construir(sinOrden);
        for (int i = 0; i < k; i++) sumaControl += heapAsignacion.extraerMin().getPuntajeSocioeconomico();
        r[9] = ms(t0);

        // ---------------- Monticulo por si solo
        t0 = System.nanoTime();
        MonticuloMin heap1 = new MonticuloMin();
        heap1.construir(sinOrden);
        r[10] = ms(t0);
        sumaControl += heap1.verMin().getPuntajeSocioeconomico();

        t0 = System.nanoTime();
        MonticuloMin heap2 = new MonticuloMin();
        for (int i = 0; i < n; i++) heap2.insertar(sinOrden.obtener(i));
        r[11] = ms(t0);
        sumaControl += heap2.verMin().getPuntajeSocioeconomico();

        // ---------------- Modificar puntaje (hash + AVL eliminar + AVL insertar), como en RF7
        t0 = System.nanoTime();
        for (int i = 0; i < M; i++) {
            Estudiante e = hash.buscar(datos.obtener(indices[i]).getId());
            avl.eliminar(e);
            e.setPuntajeSocioeconomico((e.getPuntajeSocioeconomico() + 37) % 1001);
            avl.insertar(e);
        }
        r[7] = nsPorOp(t0, M);

        // ---------------- Eliminaciones (al final porque modifican las estructuras)
        // Se eliminan M estudiantes distintos: los primeros M de la lista (orden aleatorio de generacion)
        t0 = System.nanoTime();
        for (int i = 0; i < M; i++) avl.eliminar(datos.obtener(i));
        r[6] = nsPorOp(t0, M);

        t0 = System.nanoTime();
        for (int i = 0; i < M; i++) hash.eliminar(datos.obtener(i).getId());
        r[2] = nsPorOp(t0, M);
        if (avl.tamaño() != n - M || hash.tamaño() != n - M) throw new IllegalStateException("eliminación incorrecta");

        // ---------------- Lista dinamica
        t0 = System.nanoTime();
        ListaDinamica lista = new ListaDinamica();
        for (int i = 0; i < n; i++) lista.agregar(datos.obtener(i));
        r[12] = ms(t0);

        t0 = System.nanoTime();
        for (int i = 0; i < M; i++) sumaControl += lista.obtener(indices[i]).getPuntajeSocioeconomico();
        r[13] = nsPorOp(t0, M);

        return r;
    }

    static double ms(long inicio) {
        return (System.nanoTime() - inicio) / 1_000_000.0;
    }

    static double nsPorOp(long inicio, int operaciones) {
        return (System.nanoTime() - inicio) / (double) operaciones;
    }

    /** Escribe el CSV (promedio y desviacion estandar) y retorna los promedios [medicion][tamaño]. */
    static double[][] guardarCSV(double[][][] v, File archivo) throws IOException {
        double[][] promedios = new double[MEDICIONES.length][TAMAÑOS.length];
        try (PrintWriter w = new PrintWriter(archivo, StandardCharsets.UTF_8)) {
            w.println("estructura,operacion,complejidad_teorica,n,repeticiones,unidad,promedio,desviacion_estandar,minimo,maximo");
            for (int m = 0; m < MEDICIONES.length; m++) {
                for (int t = 0; t < TAMAÑOS.length; t++) {
                    double suma = 0, min = Double.MAX_VALUE, max = 0;
                    for (double x : v[m][t]) { suma += x; min = Math.min(min, x); max = Math.max(max, x); }
                    double prom = suma / REPETICIONES;
                    double var = 0;
                    for (double x : v[m][t]) var += (x - prom) * (x - prom);
                    double desv = Math.sqrt(var / (REPETICIONES - 1));
                    promedios[m][t] = prom;
                    w.printf("%s,%s,\"%s\",%d,%d,%s,%.4f,%.4f,%.4f,%.4f%n", MEDICIONES[m][0], MEDICIONES[m][1],
                            MEDICIONES[m][2], TAMAÑOS[t], REPETICIONES, MEDICIONES[m][3], prom, desv, min, max);
                }
            }
        }
        return promedios;
    }

    static void imprimirTabla(double[][] p) {
        System.out.println("\n=== PROMEDIOS (" + REPETICIONES + " repeticiones) ===");
        System.out.printf("%-22s %-50s %-8s %14s %14s %14s%n", "Estructura", "Operación", "Unidad", "n=10^4", "n=10^5", "n=10^6");
        for (int m = 0; m < MEDICIONES.length; m++) {
            System.out.printf("%-22s %-50s %-8s %14.3f %14.3f %14.3f%n", MEDICIONES[m][0], MEDICIONES[m][1],
                    MEDICIONES[m][3], p[m][0], p[m][1], p[m][2]);
        }
    }

    static void generarGraficas(double[][] p, File carpeta) throws IOException {
        double[] x = new double[TAMAÑOS.length];
        for (int i = 0; i < x.length; i++) x[i] = TAMAÑOS[i];

        new GraficaLineas("Inserción de n estudiantes (tiempo total)", "Tiempo (ms)")
                .serie("Tabla hash  O(n)", x, p[0])
                .serie("Árbol AVL  O(n log n)", x, p[3])
                .serie("Montículo: heapify  O(n)", x, p[10])
                .serie("Montículo: n inserciones", x, p[11])
                .serie("Lista dinámica  O(n)", x, p[12])
                .guardar(new File(carpeta, "grafica_insercion.png"));

        new GraficaLineas("Búsqueda de un estudiante por ID (costo por operación)", "Tiempo por operación (ns)")
                .serie("Tabla hash  O(1)", x, p[1])
                .serie("AVL por (puntaje, ID)  O(log n)", x, p[4])
                .serie("AVL solo por ID  O(n)", x, p[5])
                .guardar(new File(carpeta, "grafica_busqueda.png"));

        new GraficaLineas("Asignación de k = n/10 cupos", "Tiempo (ms)")
                .serie("Árbol AVL  O(log n + k)", x, p[8])
                .serie("Montículo  O(n + k log n)", x, p[9])
                .guardar(new File(carpeta, "grafica_asignacion.png"));

        new GraficaLineas("Operaciones individuales (costo por operación)", "Tiempo por operación (ns)")
                .serie("Hash: eliminar  O(1)", x, p[2])
                .serie("AVL: eliminar  O(log n)", x, p[6])
                .serie("Modificar puntaje  O(log n)", x, p[7])
                .serie("Lista: acceso  O(1)", x, p[13])
                .guardar(new File(carpeta, "grafica_operaciones.png"));
    }
}
