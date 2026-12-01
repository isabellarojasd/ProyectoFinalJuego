
package org.example.BACK;

import java.util.Random;

/**
 * Representa una particula de polen recolectable
 * dentro del videojuego Luciernaga Nocturna.
 *
 * Al recogerla, el jugador obtiene 30 puntos.
 *
 * Hereda las propiedades generales de ObjetoJuego.
 *
 * @author Equipo Luciernaga Nocturna
 * @version 1.0
 */
public class Polen extends ObjetoJuego {

    // Valor de la recompensa
    private static final int PUNTOS = 30;

    // Generador de posiciones aleatorias
    private final Random random;

    // Control de animacion
    private int frameAnimacion;
    private long ultimoCambioFrame;

    private static final int TOTAL_FRAMES = 2;
    private static final long INTERVALO_ANIMACION = 250;

    /**
     * Constructor de la particula de polen.
     *
     * @param x posicion horizontal inicial
     * @param y posicion vertical inicial
     */
    public Polen(int x, int y) {

        super(x, y, 20, 20);

        this.random = new Random();
        this.frameAnimacion = 0;
        this.ultimoCambioFrame = System.currentTimeMillis();
    }

    /**
     * Actualiza la animacion del polen.
     * El polen permanece en su posicion hasta ser recolectado.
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
     * Obtiene los puntos que entrega esta recompensa.
     *
     * @return cantidad de puntos
     */
    public int getPuntos() {
        return PUNTOS;
    }

    /**
     * Recolecta la particula de polen.
     * Una particula solamente puede recolectarse una vez.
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
     * Genera una nueva posicion aleatoria para el polen.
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
