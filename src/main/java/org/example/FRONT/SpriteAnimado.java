package org.example.FRONT;

import java.awt.image.BufferedImage;

/**
 * Sprite animado: un arreglo de cuadros y un índice que avanza con el tiempo.
 * Es como un flipbook: mostrar los cuadros uno tras otro crea la sensación de movimiento.
 */
public class SpriteAnimado {

    /**
     * Atributo cuadros (uso interno de la clase).
     */
    private final BufferedImage[] cuadros;
    /**
     * Atributo msPorCuadro (uso interno de la clase).
     */
    private final int msPorCuadro;

    /**
     * Crea un sprite animado.
     *
     * @param cuadros     imágenes de la animación, en orden
     * @param msPorCuadro milisegundos que dura cada cuadro (unos 150 va bien)
     */
    public SpriteAnimado(BufferedImage[] cuadros, int msPorCuadro) {
        this.cuadros = cuadros;
        this.msPorCuadro = msPorCuadro;
    }

    /**
     * Calcula qué cuadro toca mostrar según el reloj del sistema.
     *
     * @return la imagen que debe dibujarse ahora
     */
    public BufferedImage getCuadroActual() {
        int indice = (int) ((System.currentTimeMillis() / msPorCuadro) % cuadros.length);
        return cuadros[indice];
    }
}