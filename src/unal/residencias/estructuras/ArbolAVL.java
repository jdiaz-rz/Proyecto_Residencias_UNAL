package unal.residencias.estructuras;

import unal.residencias.Estudiante;

/**
 * Arbol AVL implementado desde cero. Ordena a los estudiantes por prioridad:
 * puntaje socioeconomico ascendente y, en caso de empate, por ID.
 *
 * Complejidad:
 *   insertar, eliminar, buscar(puntaje, id) -> O(log n)
 *   seleccionar los k de menor puntaje      -> O(log n + k)
 *   recorrido in-orden completo              -> O(n)
 *   buscar solo por ID (sin conocer puntaje) -> O(n)  (por eso se usa la tabla hash)
 */
public class ArbolAVL {
    private NodoAVL raiz;
    private int tamaño;

    // ------------------------------------------------------------------ utilidades

    private int altura(NodoAVL n) {
        return n == null ? 0 : n.altura;
    }

    private int max(int a, int b) {
        return (a > b) ? a : b;
    }

    private int getBalance(NodoAVL n) {
        return n == null ? 0 : altura(n.izquierdo) - altura(n.derecho);
    }

    private void actualizarAltura(NodoAVL n) {
        n.altura = 1 + max(altura(n.izquierdo), altura(n.derecho));
    }

    private NodoAVL rotacionDerecha(NodoAVL y) {
        NodoAVL x = y.izquierdo;
        NodoAVL T2 = x.derecho;
        x.derecho = y;
        y.izquierdo = T2;
        y.altura = max(altura(y.izquierdo), altura(y.derecho)) + 1;
        x.altura = max(altura(x.izquierdo), altura(x.derecho)) + 1;
        return x;
    }

    private NodoAVL rotacionIzquierda(NodoAVL x) {
        NodoAVL y = x.derecho;
        NodoAVL T2 = y.izquierdo;
        y.izquierdo = x;
        x.derecho = T2;
        x.altura = max(altura(x.izquierdo), altura(x.derecho)) + 1;
        y.altura = max(altura(y.izquierdo), altura(y.derecho)) + 1;
        return y;
    }

    /** Aplica la rotacion que corresponda (LL, LR, RR, RL). Se usa al insertar y al eliminar. */
    private NodoAVL balancear(NodoAVL nodo) {
        actualizarAltura(nodo);
        int balance = getBalance(nodo);

        // Caso Izquierda - Izquierda
        if (balance > 1 && getBalance(nodo.izquierdo) >= 0)
            return rotacionDerecha(nodo);

        // Caso Izquierda - Derecha
        if (balance > 1 && getBalance(nodo.izquierdo) < 0) {
            nodo.izquierdo = rotacionIzquierda(nodo.izquierdo);
            return rotacionDerecha(nodo);
        }

        // Caso Derecha - Derecha
        if (balance < -1 && getBalance(nodo.derecho) <= 0)
            return rotacionIzquierda(nodo);

        // Caso Derecha - Izquierda
        if (balance < -1 && getBalance(nodo.derecho) > 0) {
            nodo.derecho = rotacionDerecha(nodo.derecho);
            return rotacionIzquierda(nodo);
        }

        return nodo;
    }

    // ------------------------------------------------------------------ insercion

    /** Inserta un estudiante. Retorna false si ya estaba (mismo puntaje e ID). O(log n). */
    public boolean insertar(Estudiante estudiante) {
        int antes = tamaño;
        raiz = insertarRecursivo(raiz, estudiante);
        return tamaño > antes;
    }

    private NodoAVL insertarRecursivo(NodoAVL nodo, Estudiante estudiante) {
        if (nodo == null) {
            tamaño++;
            return new NodoAVL(estudiante);
        }

        // Insercion normal de BST (puntaje y, en empate, ID)
        int cmp = Estudiante.compararPorPrioridad(estudiante, nodo.estudiante);
        if (cmp < 0) {
            nodo.izquierdo = insertarRecursivo(nodo.izquierdo, estudiante);
        } else if (cmp > 0) {
            nodo.derecho = insertarRecursivo(nodo.derecho, estudiante);
        } else {
            return nodo; // duplicado exacto: no se inserta
        }
        return balancear(nodo);
    }

    // ------------------------------------------------------------------ eliminacion

    /**
     * Elimina al estudiante usando su puntaje e ID ACTUALES como llave. O(log n).
     * Importante: si se va a cambiar el puntaje, primero se elimina y despues se modifica.
     */
    public boolean eliminar(Estudiante estudiante) {
        int antes = tamaño;
        raiz = eliminarRecursivo(raiz, estudiante);
        return tamaño < antes;
    }

    private NodoAVL eliminarRecursivo(NodoAVL nodo, Estudiante estudiante) {
        if (nodo == null) return null; // no estaba

        int cmp = Estudiante.compararPorPrioridad(estudiante, nodo.estudiante);
        if (cmp < 0) {
            nodo.izquierdo = eliminarRecursivo(nodo.izquierdo, estudiante);
        } else if (cmp > 0) {
            nodo.derecho = eliminarRecursivo(nodo.derecho, estudiante);
        } else {
            // Nodo encontrado
            if (nodo.izquierdo == null || nodo.derecho == null) {
                tamaño--;
                return (nodo.izquierdo != null) ? nodo.izquierdo : nodo.derecho; // 0 o 1 hijo
            }
            // 2 hijos: se reemplaza por el sucesor (minimo del subarbol derecho)
            NodoAVL sucesor = nodo.derecho;
            while (sucesor.izquierdo != null) sucesor = sucesor.izquierdo;
            nodo.estudiante = sucesor.estudiante;
            nodo.derecho = eliminarRecursivo(nodo.derecho, sucesor.estudiante);
        }
        return balancear(nodo);
    }

    // ------------------------------------------------------------------ busquedas

    /** Busca por la llave del arbol (puntaje + ID). O(log n). */
    public Estudiante buscar(int puntaje, String id) {
        NodoAVL n = raiz;
        while (n != null) {
            Estudiante e = n.estudiante;
            int cmp;
            if (puntaje != e.getPuntajeSocioeconomico()) cmp = puntaje < e.getPuntajeSocioeconomico() ? -1 : 1;
            else cmp = id.compareTo(e.getId());
            if (cmp == 0) return e;
            n = (cmp < 0) ? n.izquierdo : n.derecho;
        }
        return null;
    }

    /**
     * Busca solo por ID recorriendo el arbol completo. O(n).
     * Existe unicamente para comparar contra la tabla hash en las pruebas de rendimiento.
     */
    public Estudiante buscarPorIdRecorriendo(String id) {
        return buscarPorIdRecursivo(raiz, id);
    }

    private Estudiante buscarPorIdRecursivo(NodoAVL nodo, String id) {
        if (nodo == null) return null;
        if (nodo.estudiante.getId().equals(id)) return nodo.estudiante;
        Estudiante e = buscarPorIdRecursivo(nodo.izquierdo, id);
        return (e != null) ? e : buscarPorIdRecursivo(nodo.derecho, id);
    }

    // ------------------------------------------------------------------ recorridos

    /** Recorrido in-orden completo: todos los estudiantes por puntaje ascendente. O(n). */
    public void recorrerInOrden(ListaDinamica destino) {
        recorrerInOrdenRecursivo(raiz, destino);
    }

    private void recorrerInOrdenRecursivo(NodoAVL nodo, ListaDinamica destino) {
        if (nodo == null) return;
        recorrerInOrdenRecursivo(nodo.izquierdo, destino);
        destino.agregar(nodo.estudiante);
        recorrerInOrdenRecursivo(nodo.derecho, destino);
    }

    /**
     * Selecciona (sin eliminar) los 'cantidad' estudiantes de menor puntaje
     * con un recorrido in-orden parcial. O(log n + k).
     */
    public void extraerMinimos(int cantidad, ListaDinamica asignados) {
        extraerMinimosRecursivo(raiz, cantidad, asignados);
    }

    private void extraerMinimosRecursivo(NodoAVL nodo, int cantidad, ListaDinamica asignados) {
        if (nodo == null || asignados.tamaño() >= cantidad) return;

        extraerMinimosRecursivo(nodo.izquierdo, cantidad, asignados);

        if (asignados.tamaño() < cantidad) {
            asignados.agregar(nodo.estudiante);
        }

        extraerMinimosRecursivo(nodo.derecho, cantidad, asignados);
    }

    // ------------------------------------------------------------------ consultas generales

    public int tamaño() { return tamaño; }

    public int altura() { return altura(raiz); }

    public NodoAVL getRaiz() { return raiz; }

    public void limpiar() {
        raiz = null;
        tamaño = 0;
    }

    /**
     * Verifica las propiedades del AVL: orden de BST, alturas correctas
     * y factor de balance entre -1 y 1 en todos los nodos. Se usa en las pruebas.
     */
    public boolean esValido() {
        return validar(raiz, null, null) >= 0;
    }

    /** Retorna la altura del subarbol si es valido, o -1 si viola alguna propiedad. */
    private int validar(NodoAVL n, Estudiante menor, Estudiante mayor) {
        if (n == null) return 0;
        if (menor != null && Estudiante.compararPorPrioridad(n.estudiante, menor) <= 0) return -1;
        if (mayor != null && Estudiante.compararPorPrioridad(n.estudiante, mayor) >= 0) return -1;
        int hi = validar(n.izquierdo, menor, n.estudiante);
        int hd = validar(n.derecho, n.estudiante, mayor);
        if (hi < 0 || hd < 0) return -1;
        if (hi - hd > 1 || hd - hi > 1) return -1;
        int h = 1 + max(hi, hd);
        return (h == n.altura) ? h : -1;
    }
}
