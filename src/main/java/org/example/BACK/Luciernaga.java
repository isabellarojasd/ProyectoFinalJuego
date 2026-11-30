
package org.example.BACK;

/**
 * Representa al personaje principal del videojuego Luciernaga Nocturna.
 * Permite controlar su movimiento, animacion y transformacion dorada.
 *
 * Hereda las propiedades generales de ObjetoJuego.
 *
 * @author Equipo Luciernaga Nocturna
 * @version 1.0
 */
public class Luciernaga extends ObjetoJuego {

    // Velocidad de movimiento
    private int velocidad;

    // Direccion del movimiento
    private int direccionX;
    private int direccionY;

    // Estado del poder especial
    private boolean modoDorado;
    private long tiempoFinPoder;

    // Control de animacion
    private int frameAnimacion;
    private long ultimoCambioFrame;

    // Configuracion del personaje
    private static final int VELOCIDAD_INICIAL = 5;
    private static final int DURACION_PODER = 8000;
    private static final int TOTAL_FRAMES = 2;
    private static final long INTERVALO_ANIMACION = 150;

    /**
     * Constructor de la luciernaga.
     *
     * @param x posicion horizontal inicial
     * @param y posicion vertical inicial
     */
    public Luciernaga(int x, int y) {

        super(x, y, 40, 40);

        this.velocidad = VELOCIDAD_INICIAL;
        this.direccionX = 0;
        this.direccionY = 0;

        this.modoDorado = false;
        this.tiempoFinPoder = 0;

        this.frameAnimacion = 0;
        this.ultimoCambioFrame = System.currentTimeMillis();
    }

    /**
     * Establece la direccion del movimiento.
     *
     * @param dx direccion horizontal (-1, 0 o 1)
     * @param dy direccion vertical (-1, 0 o 1)
     */
    public void establecerDireccion(int dx, int dy) {

        this.direccionX = Integer.compare(dx, 0);
        this.direccionY = Integer.compare(dy, 0);
    }

    /**
     * Detiene el movimiento de la luciernaga.
     */
    public void detenerMovimiento() {

        this.direccionX = 0;
        this.direccionY = 0;
    }

    /**
     * Actualiza la posicion del personaje dentro de una pantalla.
     *
     * @param anchoPantalla ancho de la pantalla
     * @param altoPantalla alto de la pantalla
     */
    public void actualizar(int anchoPantalla, int altoPantalla) {

        actualizarPoder();

        // Calcula el desplazamiento
        int desplazamientoX = direccionX * velocidad;
        int desplazamientoY = direccionY * velocidad;

        // Evita que el movimiento diagonal sea mas rapido
        if (direccionX != 0 && direccionY != 0) {
            desplazamientoX = (int) Math.round(desplazamientoX * 0.707);
            desplazamientoY = (int) Math.round(desplazamientoY * 0.707);
        }

        // Actualiza la posicion
        mover(desplazamientoX, desplazamientoY);

        // Limita el movimiento horizontal
        int nuevaX = Math.max(0,
                Math.min(getX(), anchoPantalla - getAncho()));

        // Limita el movimiento vertical
        int nuevaY = Math.max(0,
                Math.min(getY(), altoPantalla - getAlto()));

        setPosicion(nuevaX, nuevaY);

        actualizarAnimacion();
    }

    /**
     * Actualiza el personaje utilizando dimensiones predeterminadas.
     */
    @Override
    public void actualizar() {

        actualizar(800, 600);
    }

    /**
     * Activa la transformacion dorada durante ocho segundos.
     */
    public void activarModoDorado() {

        this.modoDorado = true;
        this.tiempoFinPoder = System.currentTimeMillis() + DURACION_PODER;
    }

    /**
     * Comprueba si el poder especial sigue activo.
     */
    public void actualizarPoder() {

        if (modoDorado &&
                System.currentTimeMillis() >= tiempoFinPoder) {

            modoDorado = false;
            tiempoFinPoder = 0;
        }
    }

    /**
     * Comprueba si la luciernaga tiene activo el poder especial.
     *
     * @return true si esta en modo dorado
     */
    public boolean estaEnModoDorado() {

        actualizarPoder();
        return modoDorado;
    }

    /**
     * Obtiene los segundos restantes del poder especial.
     *
     * @return segundos restantes
     */
    public int getSegundosRestantesPoder() {

        actualizarPoder();

        if (!modoDorado) {
            return 0;
        }

        long restante = tiempoFinPoder - System.currentTimeMillis();

        return (int) Math.ceil(restante / 1000.0);
    }

    /**
     * Actualiza el fotograma de animacion de la luciernaga.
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

    public boolean isModoDorado() {
        return estaEnModoDorado();
    }

    public int getFrameAnimacion() {
        return frameAnimacion;
    }
}
