
package org.example.EXEPCIONES;

/**
 * Excepción personalizada para gestionar errores relacionados
 * con los archivos utilizados por el videojuego.
 */
public class ArchivoJuegoException extends RuntimeException {

    /**
     * Construye una excepción con un mensaje descriptivo.
     *
     * @param mensaje descripción del error
     */
    public ArchivoJuegoException(String mensaje) {
        super(mensaje);
    }

    /**
     * Construye una excepción con un mensaje y su causa original.
     *
     * @param mensaje descripción del error
     * @param causa excepción que originó el problema
     */
    public ArchivoJuegoException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
