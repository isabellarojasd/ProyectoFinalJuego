
package org.example.BACK;

import java.awt.Rectangle;

/**
 * Clase abstracta que representa un objeto general del videojuego.
 * Contiene las propiedades y comportamientos comunes de los elementos
 * que aparecen en la pantalla.
 *
 * Las clases Luciernaga, Murcielago, Polen, Rocio y FlorSolar
 * heredarán de esta clase.
 *
 * @author Equipo Luciernaga Nocturna
 * @version 1.0
 */
public abstract class ObjetoJuego {

    // Atributos protegidos mediante encapsulamiento
    private int x;
    private int y;
    private int ancho;
    private int alto;
    private boolean activo;

    /**
     * Constructor de la clase ObjetoJuego.
     *
     * @param x posicion horizontal del objeto
     * @param y posicion vertical del objeto
     * @param ancho ancho del objeto
     * @param alto alto del objeto
     */
    public ObjetoJuego(int x, int y, int ancho, int alto) {

        if (ancho <= 0 || alto <= 0) {
            throw new IllegalArgumentException(
                    "El ancho y el alto deben ser mayores que cero."
            );
        }

        this.x = x;
        this.y = y;
        this.ancho = ancho;
        this.alto = alto;
        this.activo = true;
    }

    /**
     * Actualiza el comportamiento del objeto.
     * Cada clase hija implementara su propia logica.
     */
    public abstract void actualizar();

    /**
     * Obtiene el rectangulo que representa los limites del objeto.
     *
     * @return rectangulo utilizado para detectar colisiones
     */
    public Rectangle getLimites() {
        return new Rectangle(x, y, ancho, alto);
    }

    /**
     * Establece la posicion del objeto.
     *
     * @param x nueva posicion horizontal
     * @param y nueva posicion vertical
     */
    public void setPosicion(int x, int y) {
        this.x = x;
        this.y = y;
    }

    /**
     * Desplaza el objeto segun los valores recibidos.
     *
     * @param dx desplazamiento horizontal
     * @param dy desplazamiento vertical
     */
    public void mover(int dx, int dy) {
        this.x += dx;
        this.y += dy;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getAncho() {
        return ancho;
    }

    public int getAlto() {
        return alto;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }
}
