package org.example.FRONT;

/**
 * Datos mínimos que la vista necesita para dibujar un objeto del juego:
 * qué es, dónde está y qué tamaño tiene. Es inmutable.
 * El controlador convierte los objetos del modelo en {@code ElementoVisual}
 * en cada cuadro, así la vista no depende del modelo.
 */
public class ElementoVisual {

    /**
     * Atributo tipo (uso interno de la clase).
     */
    private final TipoElemento tipo;
    /**
     * Atributo x (uso interno de la clase).
     */
    private final int x;
    /**
     * Atributo y (uso interno de la clase).
     */
    private final int y;
    /**
     * Atributo ancho (uso interno de la clase).
     */
    private final int ancho;
    /**
     * Atributo alto (uso interno de la clase).
     */
    private final int alto;

    /**
     * Crea un elemento visual.
     *
     * @param tipo  tipo de elemento (define el sprite)
     * @param x     posición horizontal en píxeles
     * @param y     posición vertical en píxeles
     * @param ancho ancho con el que se dibuja
     * @param alto  alto con el que se dibuja
     */
    public ElementoVisual(TipoElemento tipo, int x, int y, int ancho, int alto) {
        this.tipo = tipo;
        this.x = x;
        this.y = y;
        this.ancho = ancho;
        this.alto = alto;
    }

    /**
     * Devuelve el elemento descrito a continuación.
     *
     * @return tipo de elemento
     */
    public TipoElemento getTipo() {
        return tipo;
    }

    /**
     * Devuelve el elemento descrito a continuación.
     *
     * @return posición horizontal
     */
    public int getX() {
        return x;
    }

    /**
     * Devuelve el elemento descrito a continuación.
     *
     * @return posición vertical
     */
    public int getY() {
        return y;
    }

    /**
     * Devuelve el elemento descrito a continuación.
     *
     * @return ancho de dibujo
     */
    public int getAncho() {
        return ancho;
    }

    /**
     * Devuelve el elemento descrito a continuación.
     *
     * @return alto de dibujo
     */
    public int getAlto() {
        return alto;
    }
}