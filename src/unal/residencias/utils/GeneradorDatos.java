package unal.residencias.utils;

import unal.residencias.Estudiante;
import unal.residencias.estructuras.ListaDinamica;
import unal.residencias.estructuras.TablaHash;

import java.util.Random;

/**
 * Genera estudiantes aleatorios (mockup data) para pruebas y para la demostracion.
 * Los IDs tienen 10 digitos y se garantiza que no se repiten usando nuestra propia TablaHash.
 */
public class GeneradorDatos {

    private static final String[] NOMBRES = {
        "Ana", "Luis", "Camila", "Andrés", "Valentina", "Santiago", "Laura", "Mateo", "Sofía", "Daniel",
        "Mariana", "Julián", "Isabella", "Nicolás", "Gabriela", "Sebastián", "Paula", "Juan", "Natalia", "Simón",
        "Carolina", "David", "Daniela", "Felipe", "Manuela", "Alejandro", "Sara", "Tomás", "Lucía", "Diego"
    };
    private static final String[] APELLIDOS = {
        "Rodríguez", "Gómez", "González", "Martínez", "García", "López", "Hernández", "Sánchez", "Ramírez", "Pérez",
        "Díaz", "Torres", "Rojas", "Vargas", "Moreno", "Gutiérrez", "Jiménez", "Muñoz", "Castro", "Ortiz",
        "Álvarez", "Ruiz", "Suárez", "Romero", "Herrera", "Medina", "Aguilar", "Cárdenas", "Prada", "Narváez"
    };

    /**
     * Genera 'cantidad' estudiantes con ID unico de 10 digitos, nombre y puntaje entre 0 y 1000.
     * @param existentes IDs que ya estan en el sistema (puede ser null).
     */
    public static ListaDinamica generar(int cantidad, Random random, TablaHash existentes) {
        ListaDinamica lista = new ListaDinamica();
        TablaHash usados = new TablaHash(cantidad * 2);
        for (int i = 0; i < cantidad; i++) {
            String id;
            do {
                id = String.valueOf(1_000_000_000L + random.nextInt(900_000_000));
            } while (usados.contiene(id) || (existentes != null && existentes.contiene(id)));

            String nombre = NOMBRES[random.nextInt(NOMBRES.length)] + " "
                    + APELLIDOS[random.nextInt(APELLIDOS.length)] + " "
                    + APELLIDOS[random.nextInt(APELLIDOS.length)];
            Estudiante e = new Estudiante(id, nombre, random.nextInt(1001));
            usados.insertar(id, e);
            lista.agregar(e);
        }
        return lista;
    }

    /** Version usada por las pruebas de rendimiento de la entrega 2. */
    public static ListaDinamica generarMockupData(int cantidad) {
        return generar(cantidad, new Random(), null);
    }
}
