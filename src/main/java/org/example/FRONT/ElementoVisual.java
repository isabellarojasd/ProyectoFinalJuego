package org.example.FRONT;

/**
 * Representa los datos visuales necesarios para dibujar un objeto
 * dentro del juego.
 *
 * Contiene el tipo de elemento, su posición, sus dimensiones y
 * su estado de movimiento.
 *
 * Es una clase inmutable: sus atributos se establecen al construir
 * el objeto y no pueden modificarse posteriormente.
 *
 * El controlador transforma los objetos del modelo en instancias
 * de ElementoVisual para que la vista pueda dibujarlos sin depender
 * directamente de las clases del modelo.
 */
public class ElementoVisual {

    /**
     * Tipo de elemento que se va a representar visualmente.
     * Permite identificar qué imagen o sprite debe utilizarse.
     */
    private final TipoElemento tipo;

    /**
     * Posición horizontal del elemento dentro del escenario,
     * expresada en píxeles.
     */
    private final int x;

    /**
     * Posición vertical del elemento dentro del escenario,
     * expresada en píxeles.
     */
    private final int y;

    /**
     * Ancho con el que se dibujará el elemento,
     * expresado en píxeles.
     */
    private final int ancho;

    /**
     * Alto con el que se dibujará el elemento,
     * expresado en píxeles.
     */
    private final int alto;

    /**
     * Indica si el elemento se encuentra en movimiento.
     * Este estado permite que la vista seleccione la animación
     * correspondiente.
     */
    private final boolean enMovimiento;

    /**
     * Orientación visual del elemento (derecha, izquierda, frente
     * o espalda). Se usa con los murciélagos para elegir su animación.
     */
    private final String orientacion;

    /**
     * Construye un elemento visual sin indicar movimiento.
     *
     * Por defecto, el elemento se considera estático.
     *
     * @param tipo tipo de elemento que se va a representar
     * @param x posición horizontal en píxeles
     * @param y posición vertical en píxeles
     * @param ancho ancho de dibujo en píxeles
     * @param alto alto de dibujo en píxeles
     */
    public ElementoVisual(
            TipoElemento tipo,
            int x,
            int y,
            int ancho,
            int alto
    ) {
        this(tipo, x, y, ancho, alto, false);
    }

    /**
     * Construye un elemento visual especificando todos sus datos,
     * incluido su estado de movimiento.
     *
     * @param tipo tipo de elemento que se va a representar
     * @param x posición horizontal en píxeles
     * @param y posición vertical en píxeles
     * @param ancho ancho de dibujo en píxeles
     * @param alto alto de dibujo en píxeles
     * @param enMovimiento indica si el elemento está en movimiento
     */
    public ElementoVisual(
            TipoElemento tipo,
            int x,
            int y,
            int ancho,
            int alto,
            boolean enMovimiento
    ) {
        this.tipo = tipo;
        this.x = x;
        this.y = y;
        this.ancho = ancho;
        this.alto = alto;
        this.enMovimiento = enMovimiento;
        this.orientacion = "frente";
    }

    /**
     * Construye un elemento visual con orientación (murciélagos).
     *
     * @param tipo tipo de elemento que se va a representar
     * @param x posición horizontal en píxeles
     * @param y posición vertical en píxeles
     * @param ancho ancho de dibujo en píxeles
     * @param alto alto de dibujo en píxeles
     * @param orientacion derecha, izquierda, frente o espalda
     */
    public ElementoVisual(
            TipoElemento tipo,
            int x,
            int y,
            int ancho,
            int alto,
            String orientacion
    ) {
        this.tipo = tipo;
        this.x = x;
        this.y = y;
        this.ancho = ancho;
        this.alto = alto;
        this.enMovimiento = true;
        this.orientacion = orientacion != null ? orientacion : "frente";
    }

    /**
     * Obtiene la orientación visual del elemento.
     *
     * @return derecha, izquierda, frente o espalda
     */
    public String getOrientacion() {
        return orientacion;
    }

    /**
     * Obtiene el tipo del elemento visual.
     *
     * @return tipo de elemento
     */
    public TipoElemento getTipo() {
        return tipo;
    }

    /**
     * Obtiene la posición horizontal del elemento.
     *
     * @return coordenada horizontal en píxeles
     */
    public int getX() {
        return x;
    }

    /**
     * Obtiene la posición vertical del elemento.
     *
     * @return coordenada vertical en píxeles
     */
    public int getY() {
        return y;
    }

    /**
     * Obtiene el ancho con el que se dibuja el elemento.
     *
     * @return ancho en píxeles
     */
    public int getAncho() {
        return ancho;
    }

    /**
     * Obtiene el alto con el que se dibuja el elemento.
     *
     * @return alto en píxeles
     */
    public int getAlto() {
        return alto;
    }

    /**
     * Comprueba si el elemento se encuentra en movimiento.
     *
     * @return true si el elemento está en movimiento,
     * false en caso contrario
     */
    public boolean isEnMovimiento() {
        return enMovimiento;
    }
}