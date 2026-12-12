package unal.residencias.utils;

import unal.residencias.Estudiante;
import unal.residencias.GestorResidencias;
import unal.residencias.estructuras.ListaDinamica;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Guarda y carga los estudiantes en un archivo de texto separado por ';'.
 * Formato:
 *   #cupos;500
 *   id;nombre;puntaje
 *   1000000001;Ana Gómez Díaz;245
 */
public class ArchivoCSV {

    /** Resultado de una carga: cuantas filas entraron y cuantas se omitieron por error. */
    public static class ResultadoCarga {
        public int cargados;
        public int omitidos;
        public String primerError;
    }

    public static void guardar(GestorResidencias gestor, File archivo) throws IOException {
        ListaDinamica lista = gestor.listarPorPuntaje();
        try (BufferedWriter w = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivo), StandardCharsets.UTF_8))) {
            w.write("#cupos;" + gestor.getCuposDisponibles());
            w.newLine();
            w.write("id;nombre;puntaje");
            w.newLine();
            for (int i = 0; i < lista.tamaño(); i++) {
                Estudiante e = lista.obtener(i);
                w.write(e.getId() + ";" + e.getNombreCompleto() + ";" + e.getPuntajeSocioeconomico());
                w.newLine();
            }
        }
    }

    /** Agrega al gestor los estudiantes del archivo. Las filas con errores (ID repetido, etc.) se omiten. */
    public static ResultadoCarga cargar(GestorResidencias gestor, File archivo) throws IOException {
        ResultadoCarga r = new ResultadoCarga();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(archivo), StandardCharsets.UTF_8))) {
            String linea;
            int numero = 0;
            while ((linea = br.readLine()) != null) {
                numero++;
                linea = linea.trim();
                if (numero == 1 && linea.startsWith("﻿")) linea = linea.substring(1); // BOM de Excel
                if (linea.isEmpty() || linea.toLowerCase().startsWith("id;")) continue;
                String[] partes = linea.split(";");
                try {
                    if (linea.startsWith("#cupos")) {
                        gestor.configurarCupos(Integer.parseInt(partes[1].trim()));
                        continue;
                    }
                    if (partes.length != 3) throw new IllegalArgumentException("se esperaban 3 columnas");
                    gestor.registrarEstudiante(partes[0], partes[1], Integer.parseInt(partes[2].trim()));
                    r.cargados++;
                } catch (RuntimeException ex) {
                    r.omitidos++;
                    if (r.primerError == null) r.primerError = "Línea " + numero + ": " + ex.getMessage();
                }
            }
        }
        return r;
    }
}
