
package org.example.BACK;

import java.util.Random;

/**
 * Representa una gota de rocio recolectable
 * dentro del videojuego Luciernaga Nocturna.
 *
 * Al recogerla, el jugador puede recuperar una vida.
 *
 * Hereda las propiedades generales de ObjetoJuego.
 *
 * @author Equipo Luciernaga Nocturna
 * @version 1.0
 */
public class Rocio extends ObjetoJuego {

    // Cantidad de vidas que recupera
    private static final int VIDAS_RECUPERADAS = 1;

    // Generador de posiciones aleatorias
    private final Random random;

    // Control de animacion
    private int frameAnimacion;
    private long ultimoCambioFrame;

    private static final int TOTAL_FRAMES = 2;
    private static final long INTERVALO_ANIMACION = 250;

    /**
     * Constructor de la gota de rocio.
     *
     * @param x posicion horizontal inicial
     * @param y posicion vertical inicial
     */
    public Rocio(int x, int y) {

        super(x, y, 22, 28);

        this.random = new Random();
        this.frameAnimacion = 0;
        this.ultimoCambioFrame = System.currentTimeMillis();
    }

    /**
     * Actualiza la animacion de la gota de rocio.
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
     * Obtiene la cantidad de vidas que recupera.
     *
     * @return cantidad de vidas recuperadas
     */
    public int getVidasRecuperadas() {
        return VIDAS_RECUPERADAS;
    }

    /**
     * Permite recolectar la gota de rocio.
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
     * Genera una nueva posicion aleatoria para la gota.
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
