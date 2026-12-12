package unal.residencias.pruebas;

import unal.residencias.Estudiante;
import unal.residencias.GestorResidencias;
import unal.residencias.estructuras.ArbolAVL;
import unal.residencias.estructuras.ListaDinamica;
import unal.residencias.estructuras.MonticuloMin;
import unal.residencias.estructuras.TablaHash;
import unal.residencias.utils.ArchivoCSV;

import java.io.File;
import java.io.IOException;
import java.util.Random;

/**
 * Pruebas funcionales (de correccion) de las estructuras y del sistema.
 * No usa librerias externas: cada prueba compara el resultado esperado con el obtenido.
 * Ejecutar: java -cp bin unal.residencias.pruebas.PruebasFuncionales
 */
public class PruebasFuncionales {

    private static int aprobadas = 0;
    private static int fallidas = 0;

    static void verificar(boolean condicion, String descripcion) {
        if (condicion) {
            aprobadas++;
            System.out.println("  [OK]    " + descripcion);
        } else {
            fallidas++;
            System.out.println("  [FALLA] " + descripcion);
        }
    }

    public static void main(String[] args) {
        System.out.println("=== PRUEBAS FUNCIONALES SAPRU ===");
        probarTablaHash();
        probarArbolAVL();
        probarMonticulo();
        probarGestor();

        System.out.println("\nResultado: " + aprobadas + " aprobadas, " + fallidas + " fallidas.");
        if (fallidas > 0) System.exit(1);
    }

    static void probarTablaHash() {
        System.out.println("\n-- Tabla hash --");
        TablaHash tabla = new TablaHash();
        Estudiante a = new Estudiante("1001", "Ana", 300);
        Estudiante b = new Estudiante("1002", "Luis", 150);

        verificar(tabla.insertar(a.getId(), a), "inserta un estudiante nuevo");
        verificar(tabla.insertar(b.getId(), b), "inserta un segundo estudiante");
        verificar(!tabla.insertar("1001", new Estudiante("1001", "Otro", 1)), "rechaza un ID repetido");
        verificar(tabla.tamaño() == 2, "el tamaño es 2");
        verificar(tabla.buscar("1002") == b, "encuentra un estudiante por su ID");
        verificar(tabla.buscar("9999") == null, "retorna null si el ID no existe");
        verificar(tabla.eliminar("1001") == a, "elimina y retorna el estudiante");
        verificar(tabla.buscar("1001") == null && tabla.tamaño() == 1, "despues de eliminar ya no se encuentra");
        verificar(tabla.eliminar("1001") == null, "eliminar un ID inexistente retorna null");

        // Carga masiva: obliga a redimensionar varias veces
        TablaHash grande = new TablaHash();
        int n = 200_000;
        for (int i = 0; i < n; i++) {
            String id = String.valueOf(1_000_000_000L + i);
            grande.insertar(id, new Estudiante(id, "E" + i, i % 1000));
        }
        boolean todosEncontrados = true;
        for (int i = 0; i < n; i++) {
            Estudiante e = grande.buscar(String.valueOf(1_000_000_000L + i));
            if (e == null || !e.getNombreCompleto().equals("E" + i)) { todosEncontrados = false; break; }
        }
        verificar(todosEncontrados, "encuentra los " + n + " estudiantes tras redimensionar");
        verificar(grande.factorCarga() <= 0.75, "el factor de carga se mantiene <= 0.75 (" + String.format("%.2f", grande.factorCarga()) + ")");
        verificar(grande.longitudMaximaCadena() <= 10, "la cadena mas larga es corta (" + grande.longitudMaximaCadena() + "): la funcion hash reparte bien");

        Random r = new Random(7);
        int eliminados = 0;
        for (int i = 0; i < n; i += 2) if (grande.eliminar(String.valueOf(1_000_000_000L + i)) != null) eliminados++;
        verificar(eliminados == n / 2 && grande.tamaño() == n - n / 2, "elimina la mitad y el tamaño es correcto");
        verificar(grande.buscar(String.valueOf(1_000_000_000L + 1 + 2 * r.nextInt(n / 2))) != null, "los no eliminados siguen estando");

        ListaDinamica todos = new ListaDinamica();
        grande.recorrer(todos);
        verificar(todos.tamaño() == grande.tamaño(), "recorrer entrega exactamente todos los valores");
    }

    /** Retorna true si la lista esta ordenada por prioridad (puntaje y luego ID). */
    static boolean estaOrdenada(ListaDinamica lista) {
        for (int i = 1; i < lista.tamaño(); i++) {
            if (Estudiante.compararPorPrioridad(lista.obtener(i - 1), lista.obtener(i)) >= 0) return false;
        }
        return true;
    }

    static void probarArbolAVL() {
        System.out.println("\n-- Arbol AVL --");
        ArbolAVL arbol = new ArbolAVL();

        // Insercion en orden creciente: sin balanceo seria una "lista" de altura n
        for (int i = 1; i <= 1023; i++) arbol.insertar(new Estudiante(String.valueOf(i), "E" + i, i));
        verificar(arbol.esValido(), "insertar 1023 puntajes crecientes deja un AVL valido");
        verificar(arbol.altura() <= 11, "la altura es logaritmica (" + arbol.altura() + " para 1023 nodos)");

        ArbolAVL a2 = new ArbolAVL();
        Random r = new Random(42);
        int n = 50_000;
        Estudiante[] est = new Estudiante[n];
        for (int i = 0; i < n; i++) {
            est[i] = new Estudiante(String.valueOf(5_000_000 + i), "E" + i, r.nextInt(1000)); // muchos empates
            a2.insertar(est[i]);
        }
        verificar(a2.tamaño() == n && a2.esValido(), "inserta " + n + " estudiantes con puntajes repetidos y sigue valido");
        verificar(!a2.insertar(est[0]), "no inserta dos veces al mismo estudiante");

        ListaDinamica orden = new ListaDinamica();
        a2.recorrerInOrden(orden);
        verificar(orden.tamaño() == n && estaOrdenada(orden), "el recorrido in-orden sale ordenado por puntaje");

        ListaDinamica primeros = new ListaDinamica();
        a2.extraerMinimos(100, primeros);
        boolean coinciden = primeros.tamaño() == 100;
        for (int i = 0; coinciden && i < 100; i++) coinciden = primeros.obtener(i) == orden.obtener(i);
        verificar(coinciden, "seleccionar 100 minimos devuelve los 100 primeros del orden");

        verificar(a2.buscar(est[123].getPuntajeSocioeconomico(), est[123].getId()) == est[123], "busca por (puntaje, ID)");
        verificar(a2.buscarPorIdRecorriendo(est[456].getId()) == est[456], "busca por ID recorriendo el arbol");

        // Eliminar la mitad (casos de hoja, 1 hijo y 2 hijos)
        boolean eliminacionesOk = true;
        for (int i = 0; i < n; i += 2) eliminacionesOk &= a2.eliminar(est[i]);
        verificar(eliminacionesOk && a2.tamaño() == n / 2, "elimina " + (n / 2) + " estudiantes");
        verificar(a2.esValido(), "despues de eliminar sigue balanceado y ordenado");
        verificar(a2.buscar(est[0].getPuntajeSocioeconomico(), est[0].getId()) == null, "un eliminado ya no se encuentra");
        verificar(a2.buscar(est[1].getPuntajeSocioeconomico(), est[1].getId()) == est[1], "un no eliminado sigue estando");
        verificar(!a2.eliminar(est[0]), "eliminar a alguien que no esta retorna false");

        // Modificar puntaje = eliminar con el puntaje viejo + cambiar + reinsertar
        Estudiante m = est[1];
        a2.eliminar(m);
        m.setPuntajeSocioeconomico(-5);
        a2.insertar(m);
        ListaDinamica uno = new ListaDinamica();
        a2.extraerMinimos(1, uno);
        verificar(uno.obtener(0) == m && a2.esValido(), "al bajar el puntaje, el estudiante pasa a ser el primero");
    }

    static void probarMonticulo() {
        System.out.println("\n-- Monticulo minimo --");
        MonticuloMin vacio = new MonticuloMin();
        verificar(vacio.extraerMin() == null && vacio.estaVacio(), "extraer de un monticulo vacio retorna null");

        Random r = new Random(99);
        int n = 50_000;
        ListaDinamica datos = new ListaDinamica();
        for (int i = 0; i < n; i++) datos.agregar(new Estudiante(String.valueOf(7_000_000 + i), "E" + i, r.nextInt(1000)));

        MonticuloMin construido = new MonticuloMin();
        construido.construir(datos);
        verificar(construido.tamaño() == n && construido.esValido(), "construir (heapify O(n)) con " + n + " elementos cumple la propiedad");

        ListaDinamica extraidos = new ListaDinamica();
        while (!construido.estaVacio()) extraidos.agregar(construido.extraerMin());
        verificar(extraidos.tamaño() == n && estaOrdenada(extraidos), "extraer todos los minimos los entrega en orden");

        MonticuloMin porInsercion = new MonticuloMin();
        for (int i = 0; i < n; i++) porInsercion.insertar(datos.obtener(i));
        verificar(porInsercion.esValido(), "insertar uno a uno tambien cumple la propiedad");
        verificar(porInsercion.verMin() == extraidos.obtener(0), "el minimo coincide con el primero del orden");

        // Comparar contra el AVL: los k primeros deben ser los mismos estudiantes
        ArbolAVL arbol = new ArbolAVL();
        for (int i = 0; i < n; i++) arbol.insertar(datos.obtener(i));
        ListaDinamica porAVL = new ListaDinamica();
        arbol.extraerMinimos(500, porAVL);
        MonticuloMin m = new MonticuloMin();
        m.construir(datos);
        boolean iguales = true;
        for (int i = 0; i < 500; i++) iguales &= (m.extraerMin() == porAVL.obtener(i));
        verificar(iguales, "el monticulo y el AVL eligen exactamente los mismos 500 estudiantes");
    }

    static boolean lanzaError(Runnable accion) {
        try {
            accion.run();
            return false;
        } catch (IllegalArgumentException e) {
            return true;
        }
    }

    static void probarGestor() {
        System.out.println("\n-- Gestor de residencias (RF1 a RF8) --");
        GestorResidencias g = new GestorResidencias();

        // RF2
        g.registrarEstudiante("100", "Ana Gómez", 300);
        g.registrarEstudiante("200", "Luis Pérez", 100);
        g.registrarEstudiante("300", "Sara Díaz", 500);
        g.registrarEstudiante("400", "Tomás Ruiz", 200);
        verificar(g.cantidadEstudiantes() == 4, "RF2: registra 4 estudiantes");
        verificar(lanzaError(() -> g.registrarEstudiante("100", "Repetido", 50)), "RF2: rechaza un ID repetido");
        verificar(lanzaError(() -> g.registrarEstudiante("999", "Fuera de rango", 5000)), "RF2: rechaza un puntaje fuera de rango");
        verificar(lanzaError(() -> g.registrarEstudiante("", "Sin ID", 10)), "RF2: rechaza un ID vacío");

        // RF3
        verificar(g.buscarPorId("300").getNombreCompleto().equals("Sara Díaz"), "RF3: consulta por ID");
        verificar(g.buscarPorId("777") == null, "RF3: un ID inexistente retorna null");

        // RF4
        ListaDinamica orden = g.listarPorPuntaje();
        verificar(orden.tamaño() == 4 && orden.obtener(0).getId().equals("200") && orden.obtener(3).getId().equals("300"),
                "RF4: lista en orden creciente de puntaje (200, 400, 100, 300)");

        // RF1 + RF5 + RF6
        g.configurarCupos(2);
        verificar(g.asignarCupos(GestorResidencias.MetodoAsignacion.ARBOL_AVL) == 2, "RF1/RF5: asigna 2 cupos");
        verificar(g.buscarPorId("200").isAsignado() && g.buscarPorId("400").isAsignado() && !g.buscarPorId("100").isAsignado(),
                "RF5: los cupos van a los 2 puntajes más bajos");
        verificar(g.listarAsignados().tamaño() == 2 && g.listarNoAsignados().tamaño() == 2, "RF6: 2 con residencia y 2 sin residencia");

        // RF7: al bajar el puntaje de Sara, debe entrar y salir Tomás
        g.modificarPuntaje("300", 50);
        verificar(g.listarPorPuntaje().obtener(0).getId().equals("300"), "RF7: tras modificar, Sara pasa a ser la primera");
        verificar(g.buscarPorId("300").isAsignado() && !g.buscarPorId("400").isAsignado(), "RF7: la asignación se actualiza sola");
        verificar(g.getArbol().esValido(), "RF7: el árbol sigue válido");

        // RF8
        g.eliminarEstudiante("200");
        verificar(g.buscarPorId("200") == null && g.cantidadEstudiantes() == 3, "RF8: elimina por ID");
        verificar(g.listarPorPuntaje().tamaño() == 3, "RF8: también sale del árbol");
        verificar(g.buscarPorId("400").isAsignado(), "RF8: el cupo liberado pasa al siguiente (Tomás)");
        verificar(lanzaError(() -> g.eliminarEstudiante("200")), "RF8: eliminar dos veces da error");

        // Mas cupos que estudiantes
        g.configurarCupos(10);
        verificar(g.cantidadAsignados() == 3, "con más cupos que estudiantes, todos quedan asignados");

        // Comparacion de metodos con datos aleatorios
        GestorResidencias g2 = new GestorResidencias();
        g2.generarAleatorios(20_000, new Random(5));
        verificar(g2.cantidadEstudiantes() == 20_000, "genera 20000 estudiantes aleatorios con IDs únicos");
        g2.configurarCupos(2_000);
        g2.asignarCupos(GestorResidencias.MetodoAsignacion.ARBOL_AVL);
        ListaDinamica conAVL = g2.listarAsignados();
        g2.asignarCupos(GestorResidencias.MetodoAsignacion.MONTICULO);
        ListaDinamica conHeap = g2.listarAsignados();
        boolean mismos = conAVL.tamaño() == 2_000 && conHeap.tamaño() == 2_000;
        for (int i = 0; mismos && i < 2_000; i++) mismos = conAVL.obtener(i) == conHeap.obtener(i);
        verificar(mismos, "AVL y montículo asignan exactamente a los mismos 2000 estudiantes");

        // Guardar y cargar archivo
        try {
            File tmp = File.createTempFile("sapru", ".csv");
            tmp.deleteOnExit();
            ArchivoCSV.guardar(g2, tmp);
            GestorResidencias g3 = new GestorResidencias();
            ArchivoCSV.ResultadoCarga r = ArchivoCSV.cargar(g3, tmp);
            Estudiante cualquiera = conAVL.obtener(17);
            Estudiante cargado = g3.buscarPorId(cualquiera.getId());
            verificar(r.cargados == 20_000 && r.omitidos == 0 && g3.getCuposDisponibles() == 2_000,
                    "guardar y cargar el archivo conserva los 20000 estudiantes y los cupos");
            verificar(cargado != null && cargado.getNombreCompleto().equals(cualquiera.getNombreCompleto())
                    && cargado.getPuntajeSocioeconomico() == cualquiera.getPuntajeSocioeconomico(),
                    "los datos de un estudiante cargado coinciden (nombre con tildes incluido)");
        } catch (IOException e) {
            verificar(false, "guardar/cargar archivo: " + e.getMessage());
        }
    }
}
