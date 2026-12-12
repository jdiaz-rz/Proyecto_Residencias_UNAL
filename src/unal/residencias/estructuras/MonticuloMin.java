package unal.residencias.estructuras;

import unal.residencias.Estudiante;

/**
 * Monticulo minimo (min-heap) implementado desde cero sobre un arreglo.
 * La raiz (posicion 0) siempre es el estudiante de MENOR puntaje (mayor prioridad).
 * Para el nodo en la posicion i: hijo izquierdo = 2i+1, hijo derecho = 2i+2, padre = (i-1)/2.
 *
 * Complejidad:
 *   construir a partir de n elementos (heapify de Floyd) -> O(n)
 *   insertar                                             -> O(log n)
 *   extraerMin                                           -> O(log n)
 *   verMin                                               -> O(1)
 */
public class MonticuloMin {
    private Estudiante[] datos;
    private int tamaño;

    public MonticuloMin() {
        datos = new Estudiante[16];
    }

    /**
     * Construye el monticulo con todos los elementos de la lista en O(n):
     * se copian al arreglo y se "hunden" los nodos internos desde el ultimo hasta la raiz.
     */
    public void construir(ListaDinamica lista) {
        int n = lista.tamaño();
        datos = new Estudiante[Math.max(16, n)];
        for (int i = 0; i < n; i++) datos[i] = lista.obtener(i);
        tamaño = n;
        for (int i = n / 2 - 1; i >= 0; i--) bajar(i);
    }

    /** Inserta al final y lo hace subir hasta su posicion. O(log n). */
    public void insertar(Estudiante e) {
        if (tamaño == datos.length) {
            Estudiante[] nuevo = new Estudiante[datos.length * 2];
            System.arraycopy(datos, 0, nuevo, 0, tamaño);
            datos = nuevo;
        }
        datos[tamaño] = e;
        subir(tamaño);
        tamaño++;
    }

    /** Retira y retorna el estudiante de menor puntaje, o null si esta vacio. O(log n). */
    public Estudiante extraerMin() {
        if (tamaño == 0) return null;
        Estudiante minimo = datos[0];
        tamaño--;
        datos[0] = datos[tamaño];
        datos[tamaño] = null;
        if (tamaño > 0) bajar(0);
        return minimo;
    }

    public Estudiante verMin() {
        return tamaño == 0 ? null : datos[0];
    }

    private boolean menor(int i, int j) {
        return Estudiante.compararPorPrioridad(datos[i], datos[j]) < 0;
    }

    private void intercambiar(int i, int j) {
        Estudiante t = datos[i];
        datos[i] = datos[j];
        datos[j] = t;
    }

    private void subir(int i) {
        while (i > 0) {
            int padre = (i - 1) / 2;
            if (!menor(i, padre)) break;
            intercambiar(i, padre);
            i = padre;
        }
    }

    private void bajar(int i) {
        while (true) {
            int izq = 2 * i + 1;
            if (izq >= tamaño) break;
            int der = izq + 1;
            int hijoMenor = (der < tamaño && menor(der, izq)) ? der : izq;
            if (!menor(hijoMenor, i)) break;
            intercambiar(i, hijoMenor);
            i = hijoMenor;
        }
    }

    public int tamaño() { return tamaño; }

    public boolean estaVacio() { return tamaño == 0; }

    /** Acceso a la posicion i del arreglo interno (para dibujar el monticulo). */
    public Estudiante obtener(int i) { return datos[i]; }

    /** Verifica la propiedad de monticulo: cada padre es menor o igual que sus hijos. */
    public boolean esValido() {
        for (int i = 1; i < tamaño; i++) {
            if (menor(i, (i - 1) / 2)) return false;
        }
        return true;
    }
}
