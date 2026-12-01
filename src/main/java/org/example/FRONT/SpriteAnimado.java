
package org.example.FRONT;

import java.awt.image.BufferedImage;

/**
 * Representa una animación mediante un conjunto de imágenes o cuadros
 * que avanzan automáticamente según el tiempo transcurrido.
 *
 * Permite controlar la velocidad de reproducción, consultar el cuadro
 * actual y reiniciar la animación desde el principio.
 */
public class SpriteAnimado {

    /**
     * Arreglo de imágenes que componen la animación.
     * Los cuadros se almacenan en el orden en que deben reproducirse.
     */
    private final BufferedImage[] cuadros;

    /**
     * Tiempo que debe permanecer visible cada cuadro, expresado
     * en milisegundos.
     */
    private final int msPorCuadro;

    /**
     * Índice del cuadro que se está mostrando actualmente.
     */
    private int indiceActual;

    /**
     * Marca de tiempo del último cambio de cuadro, expresada
     * en nanosegundos.
     */
    private long ultimoCambioFrame;

    /**
     * Construye una animación a partir de un arreglo de imágenes
     * y establece la duración de cada cuadro.
     *
     * @param cuadros imágenes que componen la animación, en orden
     * @param msPorCuadro duración de cada cuadro en milisegundos
     * @throws IllegalArgumentException si el arreglo es nulo,
     * está vacío o la duración no es positiva
     */
    public SpriteAnimado(BufferedImage[] cuadros, int msPorCuadro) {

        if (cuadros == null || cuadros.length == 0) {
            throw new IllegalArgumentException(
                    "La animación debe tener al menos un cuadro."
            );
        }

        if (msPorCuadro <= 0) {
            throw new IllegalArgumentException(
                    "Los milisegundos por cuadro deben ser mayores que cero."
            );
        }

        this.cuadros = cuadros.clone();
        this.msPorCuadro = msPorCuadro;

        this.indiceActual = 0;
        this.ultimoCambioFrame = System.nanoTime();
    }

    /**
     * Calcula qué cuadro debe mostrarse según el tiempo transcurrido.
     *
     * Si ha pasado el intervalo establecido, avanza los cuadros
     * correspondientes. La animación se reproduce en bucle.
     *
     * @return imagen que debe dibujarse actualmente
     */
    public synchronized BufferedImage getCuadroActual() {

        long tiempoActual = System.nanoTime();

        long intervalo = msPorCuadro * 1_000_000L;
        long tiempoTranscurrido = tiempoActual - ultimoCambioFrame;

        if (tiempoTranscurrido >= intervalo) {

            long cuadrosAvanzados = tiempoTranscurrido / intervalo;

            indiceActual = (int) (
                    (indiceActual + cuadrosAvanzados) % cuadros.length
            );

            ultimoCambioFrame += cuadrosAvanzados * intervalo;
        }

        return cuadros[indiceActual];
    }

    /**
     * Reinicia la animación y establece el primer cuadro como
     * imagen actual.
     */
    public synchronized void reiniciar() {

        indiceActual = 0;
        ultimoCambioFrame = System.nanoTime();
    }

    /**
     * Consulta el índice del cuadro que se está mostrando.
     *
     * @return índice actual del cuadro
     */
    public synchronized int getIndiceActual() {
        return indiceActual;
    }

    /**
     * Devuelve la cantidad total de imágenes que contiene
     * la animación.
     *
     * @return número total de cuadros
     */
    public synchronized int getCantidadCuadros() {
        return cuadros.length;
    }
}
