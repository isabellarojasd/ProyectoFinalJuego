
package org.example.BACK;

import java.util.Random;

/**
 * Representa la flor solar, un objeto especial
 * recolectable dentro del videojuego Luciernaga Nocturna.
 *
 * Al recogerla, permite activar el poder especial
 * de la luciernaga durante ocho segundos.
 *
 * Hereda las propiedades generales de ObjetoJuego.
 *
 * @author Equipo Luciernaga Nocturna
 * @version 1.0
 */
public class FlorSolar extends ObjetoJuego {

    // Duracion del poder en milisegundos
    private static final int DURACION_PODER = 8000;

    // Generador de posiciones aleatorias
    private final Random random;

    // Control de animacion
    private int frameAnimacion;
    private long ultimoCambioFrame;

    private static final int TOTAL_FRAMES = 2;
    private static final long INTERVALO_ANIMACION = 180;

    /**
     * Constructor de la flor solar.
     *
     * @param x posicion horizontal inicial
     * @param y posicion vertical inicial
     */
    public FlorSolar(int x, int y) {

        super(x, y, 32, 32);

        this.random = new Random();
        this.frameAnimacion = 0;
        this.ultimoCambioFrame = System.currentTimeMillis();
    }

    /**
     * Actualiza la animacion de la flor solar.
     */
    @Override
    public void actualizar() {

        if (!isActivo()) {
            return;
        }

        long tiempoActual = System.currentTimeMillis();

        if (tiempoActual - ultimoCambioFrame >= INTERVALO_ANIMACION) {

            frameAnimacion = (frameAnimacion + 1) % TOTAL_FRAMES;

            ultimoCambioFrame = tiempoActual;
        }
    }

    /**
     * Obtiene la duracion del poder especial.
     *
     * @return duracion en milisegundos
     */
    public int getDuracionPoder() {
        return DURACION_PODER;
    }

    /**
     * Permite recolectar la flor solar.
     *
     * @return true si fue recolectada correctamente
     */
    public boolean recolectar() {

        if (!isActivo()) {
            return false;
        }

        setActivo(false);

        return true;
    }

    /**
     * Genera una nueva posicion aleatoria para la flor.
     *
     * @param anchoPantalla ancho del escenario
     * @param altoPantalla alto del escenario
     */
    public void generarNuevaPosicion(int anchoPantalla, int altoPantalla) {

        if (anchoPantalla < getAncho() || altoPantalla < getAlto()) {
            throw new IllegalArgumentException(
                    "El escenario es demasiado pequeno."
            );
        }

        int nuevaX = random.nextInt(anchoPantalla - getAncho() + 1);
        int nuevaY = random.nextInt(altoPantalla - getAlto() + 1);

        setPosicion(nuevaX, nuevaY);
        setActivo(true);
    }

    public int getFrameAnimacion() {
        return frameAnimacion;
    }
}
