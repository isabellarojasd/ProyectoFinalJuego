
package org.example.BACK;

import java.util.Random;

/**
 * Representa un enemigo del videojuego Luciernaga Nocturna.
 * Los murcielagos se desplazan horizontalmente por la pantalla
 * y pueden causar dano al jugador cuando entran en contacto
 * con la luciernaga.
 *
 * Hereda las propiedades generales de ObjetoJuego.
 *
 * @author Equipo Luciernaga Nocturna
 * @version 1.0
 */
public class Murcielago extends ObjetoJuego {

    // Velocidad de desplazamiento
    private int velocidad;

    // Direccion horizontal: 1 derecha, -1 izquierda
    private int direccion;

    // Control de animacion
    private int frameAnimacion;
    private long ultimoCambioFrame;

    // Generador de posiciones aleatorias
    private final Random random;

    // Configuracion de animacion
    private static final int TOTAL_FRAMES = 2;
    private static final long INTERVALO_ANIMACION = 150;

    /**
     * Constructor del murcielago.
     *
     * @param x posicion horizontal inicial
     * @param y posicion vertical inicial
     * @param velocidad velocidad inicial de desplazamiento
     */
    public Murcielago(int x, int y, int velocidad) {

        super(x, y, 45, 35);

        this.velocidad = Math.max(1, velocidad);
        this.random = new Random();

        this.direccion = random.nextBoolean() ? 1 : -1;

        this.frameAnimacion = 0;
        this.ultimoCambioFrame = System.currentTimeMillis();
    }

    /**
     * Actualiza el movimiento del murcielago.
     *
     * @param anchoPantalla ancho del escenario
     * @param altoPantalla alto del escenario
     */
    public void actualizar(int anchoPantalla, int altoPantalla) {

        if (!isActivo()) {
            return;
        }

        // Desplaza el murcielago horizontalmente
        mover(velocidad * direccion, 0);

        // Comprueba si salio de la pantalla
        if (direccion == 1 && getX() > anchoPantalla) {

            reiniciarPosicion(anchoPantalla, altoPantalla);

        } else if (direccion == -1 && getX() + getAncho() < 0) {

            reiniciarPosicion(anchoPantalla, altoPantalla);
        }

        actualizarAnimacion();
    }

    /**
     * Actualiza el movimiento usando dimensiones predeterminadas.
     */
    @Override
    public void actualizar() {

        actualizar(800, 600);
    }

    /**
     * Reinicia la posicion del murcielago cuando sale
     * de los limites de la pantalla.
     *
     * @param anchoPantalla ancho del escenario
     * @param altoPantalla alto del escenario
     */
    public void reiniciarPosicion(int anchoPantalla, int altoPantalla) {

        if (direccion == 1) {
            setPosicion(-getAncho(), generarPosicionVertical(altoPantalla));
        } else {
            setPosicion(anchoPantalla, generarPosicionVertical(altoPantalla));
        }
    }

    /**
     * Genera una posicion vertical aleatoria.
     *
     * @param altoPantalla altura del escenario
     * @return posicion vertical generada
     */
    private int generarPosicionVertical(int altoPantalla) {

        int limite = Math.max(1, altoPantalla - getAlto());

        return random.nextInt(limite);
    }

    /**
     * Aumenta la velocidad del murcielago.
     *
     * @param incremento cantidad de velocidad que se agrega
     */
    public void aumentarVelocidad(int incremento) {

        if (incremento > 0) {
            velocidad += incremento;
        }
    }

    /**
     * Actualiza el fotograma de animacion de las alas.
     */
    private void actualizarAnimacion() {

        long tiempoActual = System.currentTimeMillis();

        if (tiempoActual - ultimoCambioFrame >= INTERVALO_ANIMACION) {

            frameAnimacion = (frameAnimacion + 1) % TOTAL_FRAMES;

            ultimoCambioFrame = tiempoActual;
        }
    }

    public int getVelocidad() {
        return velocidad;
    }

    public void setVelocidad(int velocidad) {

        if (velocidad > 0) {
            this.velocidad = velocidad;
        }
    }

    public int getDireccion() {
        return direccion;
    }

    public int getFrameAnimacion() {
        return frameAnimacion;
    }
}
