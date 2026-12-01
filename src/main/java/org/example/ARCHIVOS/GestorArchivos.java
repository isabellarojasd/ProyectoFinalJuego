
package org.example.ARCHIVOS;

import org.example.EXEPCIONES.ArchivoJuegoException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;

/**
 * Gestiona la lectura y escritura de archivos del videojuego.
 * Centraliza el almacenamiento de información en la carpeta Datos.
 */
public class GestorArchivos {

    private static final String CARPETA_DATOS = "Datos";

    private final Path rutaBase;

    /**
     * Construye el gestor de archivos.
     * Crea la carpeta Datos si todavía no existe.
     */
    public GestorArchivos() {
        this.rutaBase = Path.of(CARPETA_DATOS);

        try {
            Files.createDirectories(rutaBase);
        } catch (IOException e) {
            throw new ArchivoJuegoException(
                    "No se pudo crear la carpeta de datos: " + e.getMessage()
            );
        }
    }

    /**
     * Guarda contenido en un archivo.
     * Si el archivo ya existe, reemplaza su contenido.
     *
     * @param nombreArchivo nombre del archivo
     * @param contenido información que se desea guardar
     */
    public void guardarTexto(String nombreArchivo, String contenido) {
        Path archivo = obtenerRuta(nombreArchivo);

        try {
            Files.writeString(
                    archivo,
                    contenido,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING
            );
        } catch (IOException e) {
            throw new ArchivoJuegoException(
                    "No se pudo guardar el archivo: " + e.getMessage()
            );
        }
    }

    /**
     * Agrega una línea al final de un archivo.
     *
     * @param nombreArchivo nombre del archivo
     * @param contenido información que se desea agregar
     */
    public void agregarLinea(String nombreArchivo, String contenido) {
        Path archivo = obtenerRuta(nombreArchivo);

        try {
            Files.writeString(
                    archivo,
                    contenido + System.lineSeparator(),
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );
        } catch (IOException e) {
            throw new ArchivoJuegoException(
                    "No se pudo agregar información al archivo: "
                            + e.getMessage()
            );
        }
    }

    /**
     * Lee todo el contenido de un archivo.
     *
     * @param nombreArchivo nombre del archivo
     * @return contenido completo del archivo
     */
    public String leerTexto(String nombreArchivo) {
        Path archivo = obtenerRuta(nombreArchivo);

        try {
            if (!Files.exists(archivo)) {
                return "";
            }

            return Files.readString(archivo, StandardCharsets.UTF_8);

        } catch (IOException e) {
            throw new ArchivoJuegoException(
                    "No se pudo leer el archivo: " + e.getMessage()
            );
        }
    }

    /**
     * Lee un archivo y devuelve su contenido separado por líneas.
     *
     * @param nombreArchivo nombre del archivo
     * @return lista de líneas del archivo
     */
    public List<String> leerLineas(String nombreArchivo) {
        Path archivo = obtenerRuta(nombreArchivo);

        try {
            if (!Files.exists(archivo)) {
                return List.of();
            }

            return Files.readAllLines(archivo, StandardCharsets.UTF_8);

        } catch (IOException e) {
            throw new ArchivoJuegoException(
                    "No se pudieron leer las líneas: " + e.getMessage()
            );
        }
    }

    /**
     * Comprueba si un archivo existe.
     *
     * @param nombreArchivo nombre del archivo
     * @return true si existe
     */
    public boolean existeArchivo(String nombreArchivo) {
        return Files.exists(obtenerRuta(nombreArchivo));
    }

    /**
     * Obtiene la ruta de un archivo dentro de la carpeta Datos.
     *
     * @param nombreArchivo nombre del archivo
     * @return ruta validada del archivo
     */
    private Path obtenerRuta(String nombreArchivo) {
        if (nombreArchivo == null || nombreArchivo.isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre del archivo no puede estar vacío."
            );
        }

        Path nombre = Path.of(nombreArchivo);

        if (nombre.isAbsolute() || nombre.getNameCount() != 1
                || nombreArchivo.equals(".") || nombreArchivo.equals("..")) {
            throw new IllegalArgumentException(
                    "Solo se permite utilizar nombres de archivo."
            );
        }

        return rutaBase.resolve(nombre).normalize();
    }
}
