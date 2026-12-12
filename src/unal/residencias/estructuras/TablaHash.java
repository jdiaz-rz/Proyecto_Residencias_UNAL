package unal.residencias.estructuras;

import unal.residencias.Estudiante;

/**
 * Tabla hash implementada desde cero con encadenamiento separado.
 * Clave: ID del estudiante (String). Valor: referencia al objeto Estudiante.
 *
 * Complejidad (promedio, con factor de carga <= 0.75):
 *   insertar, buscar, eliminar  -> O(1)
 *   redimensionar               -> O(n), pero amortizado O(1) por insercion
 *   recorrer todos los valores  -> O(n + capacidad)
 * Peor caso teorico (todas las claves en una misma cubeta): O(n).
 */
public class TablaHash {

    private static final double FACTOR_CARGA_MAXIMO = 0.75;

    /** Nodo de la lista enlazada de cada cubeta. */
    private static class NodoHash {
        final String clave;
        Estudiante valor;
        NodoHash siguiente;

        NodoHash(String clave, Estudiante valor, NodoHash siguiente) {
            this.clave = clave;
            this.valor = valor;
            this.siguiente = siguiente;
        }
    }

    private NodoHash[] cubetas;
    private int tamaño;

    public TablaHash() {
        this(16);
    }

    public TablaHash(int capacidadInicial) {
        int capacidad = 16;
        while (capacidad < capacidadInicial) capacidad <<= 1; // potencia de 2
        cubetas = new NodoHash[capacidad];
    }

    /**
     * Funcion hash propia: polinomio de base 31 sobre los caracteres del ID,
     * seguido de una mezcla de bits para repartir mejor las claves parecidas
     * (IDs consecutivos) entre las cubetas.
     */
    static int hash(String clave) {
        int h = 0;
        for (int i = 0; i < clave.length(); i++) {
            h = 31 * h + clave.charAt(i);
        }
        h ^= (h >>> 16);
        h *= 0x85ebca6b;
        h ^= (h >>> 13);
        h *= 0xc2b2ae35;
        h ^= (h >>> 16);
        return h;
    }

    private static int indice(String clave, int capacidad) {
        return hash(clave) & (capacidad - 1); // equivale a modulo con capacidad potencia de 2
    }

    /** Inserta el par (clave, valor). Retorna false si la clave ya existia. O(1) promedio. */
    public boolean insertar(String clave, Estudiante valor) {
        int i = indice(clave, cubetas.length);
        for (NodoHash n = cubetas[i]; n != null; n = n.siguiente) {
            if (n.clave.equals(clave)) return false;
        }
        cubetas[i] = new NodoHash(clave, valor, cubetas[i]);
        tamaño++;
        if (tamaño > cubetas.length * FACTOR_CARGA_MAXIMO) redimensionar();
        return true;
    }

    /** Retorna el estudiante con esa clave o null si no existe. O(1) promedio. */
    public Estudiante buscar(String clave) {
        for (NodoHash n = cubetas[indice(clave, cubetas.length)]; n != null; n = n.siguiente) {
            if (n.clave.equals(clave)) return n.valor;
        }
        return null;
    }

    public boolean contiene(String clave) {
        return buscar(clave) != null;
    }

    /** Elimina la clave y retorna su valor, o null si no existia. O(1) promedio. */
    public Estudiante eliminar(String clave) {
        int i = indice(clave, cubetas.length);
        NodoHash anterior = null;
        for (NodoHash n = cubetas[i]; n != null; anterior = n, n = n.siguiente) {
            if (n.clave.equals(clave)) {
                if (anterior == null) cubetas[i] = n.siguiente;
                else anterior.siguiente = n.siguiente;
                tamaño--;
                return n.valor;
            }
        }
        return null;
    }

    /** Duplica la capacidad y reubica cada nodo en su nueva cubeta. O(n). */
    private void redimensionar() {
        NodoHash[] nuevas = new NodoHash[cubetas.length * 2];
        for (NodoHash cabeza : cubetas) {
            NodoHash n = cabeza;
            while (n != null) {
                NodoHash siguiente = n.siguiente;
                int i = indice(n.clave, nuevas.length);
                n.siguiente = nuevas[i];
                nuevas[i] = n;
                n = siguiente;
            }
        }
        cubetas = nuevas;
    }

    /** Agrega todos los valores a la lista (en el orden de las cubetas, sin ordenar). O(n + capacidad). */
    public void recorrer(ListaDinamica destino) {
        for (NodoHash cabeza : cubetas) {
            for (NodoHash n = cabeza; n != null; n = n.siguiente) destino.agregar(n.valor);
        }
    }

    public void limpiar() {
        cubetas = new NodoHash[16];
        tamaño = 0;
    }

    public int tamaño() { return tamaño; }

    public int capacidad() { return cubetas.length; }

    public double factorCarga() { return (double) tamaño / cubetas.length; }

    /** Longitud de la cadena mas larga: sirve para comprobar que la funcion hash reparte bien. */
    public int longitudMaximaCadena() {
        int maximo = 0;
        for (NodoHash cabeza : cubetas) {
            int largo = 0;
            for (NodoHash n = cabeza; n != null; n = n.siguiente) largo++;
            if (largo > maximo) maximo = largo;
        }
        return maximo;
    }
}
