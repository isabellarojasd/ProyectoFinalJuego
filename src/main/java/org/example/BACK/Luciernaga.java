
package org.example.BACK;

/**
 * Representa al personaje principal del videojuego Luciernaga Nocturna.
 * Permite controlar su movimiento, animacion, dash y transformacion dorada.
 *
 * Hereda las propiedades generales de ObjetoJuego.
 *
 * @author Equipo Luciernaga Nocturna
 * @version 1.0
 */
public class Luciernaga extends ObjetoJuego {

    // Velocidad de movimiento del personaje.
    private int velocidad;

    // Direccion del movimiento normal.
    private int direccionX;
    private int direccionY;

    // Estado del poder especial.
    private boolean modoDorado;
    private long tiempoFinPoder;

    // Control de animacion.
    private int frameAnimacion;
    private long ultimoCambioFrame;

    // Estado y configuracion del DASH.
    private boolean dashActivo;
    private int direccionDashX;
    private int direccionDashY;
    private long tiempoFinDash;
    private long tiempoFinRecargaDash;

    // Configuracion general del personaje.
    private static final int VELOCIDAD_INICIAL = 5;
    private static final int DURACION_PODER = 8000;
    private static final int TOTAL_FRAMES = 2;
    private static final long INTERVALO_ANIMACION = 150;

    // Configuracion del DASH.
    private static final long DURACION_DASH = 120;
    private static final long RECARGA_DASH = 4000;
    private static final int MULTIPLICADOR_DASH = 3;

    /**
     * Construye una nueva luciernaga e inicializa sus propiedades.
     *
     * @param x posicion horizontal inicial.
     * @param y posicion vertical inicial.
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

        this.dashActivo = false;
        this.direccionDashX = 0;
        this.direccionDashY = 0;
        this.tiempoFinDash = 0;
        this.tiempoFinRecargaDash = 0;
    }

    /**
     * Establece la direccion del movimiento de la luciernaga.
     *
     * @param dx direccion horizontal (-1, 0 o 1).
     * @param dy direccion vertical (-1, 0 o 1).
     */
    public void establecerDireccion(int dx, int dy) {

        this.direccionX = Integer.compare(dx, 0);
        this.direccionY = Integer.compare(dy, 0);
    }

    /**
     * Detiene el movimiento normal de la luciernaga.
     */
    public void detenerMovimiento() {

        this.direccionX = 0;
        this.direccionY = 0;
    }

    /**
     * Activa el DASH en la direccion actual del personaje.
     * Comprueba que exista movimiento y que la habilidad
     * no se encuentre activa ni en periodo de recuperacion.
     *
     * @return true si el DASH se activo correctamente.
     */
    public boolean activarDash() {

        actualizarDash();

        long ahora = System.currentTimeMillis();

        if (!estaEnMovimiento()
                || dashActivo
                || ahora < tiempoFinRecargaDash) {
            return false;
        }

        direccionDashX = direccionX;
        direccionDashY = direccionY;

        dashActivo = true;
        tiempoFinDash = ahora + DURACION_DASH;
        tiempoFinRecargaDash = tiempoFinDash + RECARGA_DASH;

        return true;
    }

    /**
     * Actualiza el estado temporal del DASH.
     * Desactiva la habilidad cuando termina su duracion.
     */
    private void actualizarDash() {

        if (dashActivo
                && System.currentTimeMillis() >= tiempoFinDash) {

            dashActivo = false;
        }
    }

    /**
     * Comprueba si la luciernaga tiene el DASH activo.
     *
     * @return true si el impulso se encuentra activo.
     */
    public boolean estaEnDash() {

        actualizarDash();
        return dashActivo;
    }

    /**
     * Obtiene la direccion horizontal utilizada durante el DASH.
     *
     * @return direccion horizontal del impulso.
     */
    public int getDireccionDashX() {
        return direccionDashX;
    }

    /**
     * Obtiene la direccion vertical utilizada durante el DASH.
     *
     * @return direccion vertical del impulso.
     */
    public int getDireccionDashY() {
        return direccionDashY;
    }

    /**
     * Actualiza la posicion del personaje dentro de los limites
     * establecidos para el escenario.
     *
     * Durante el DASH utiliza una velocidad multiplicada
     * y conserva la direccion en la que se activo el impulso.
     *
     * @param anchoPantalla ancho de la pantalla.
     * @param altoPantalla alto de la pantalla.
     */
    public void actualizar(int anchoPantalla, int altoPantalla) {

        actualizarPoder();
        actualizarDash();

        int dx = dashActivo ? direccionDashX : direccionX;
        int dy = dashActivo ? direccionDashY : direccionY;

        int velocidadActual = dashActivo
                ? velocidad * MULTIPLICADOR_DASH
                : velocidad;

        int desplazamientoX = dx * velocidadActual;
        int desplazamientoY = dy * velocidadActual;

        // Evita que el movimiento diagonal sea mas rapido.
        if (dx != 0 && dy != 0) {

            desplazamientoX = (int) Math.round(
                    desplazamientoX * 0.707
            );

            desplazamientoY = (int) Math.round(
                    desplazamientoY * 0.707
            );
        }

        // Actualiza la posicion del personaje.
        mover(desplazamientoX, desplazamientoY);

        // Limita el movimiento horizontal.
        int nuevaX = Math.max(
                0,
                Math.min(getX(), anchoPantalla - getAncho())
        );

        // Limita el movimiento vertical.
        int nuevaY = Math.max(
                0,
                Math.min(getY(), altoPantalla - getAlto())
        );

        setPosicion(nuevaX, nuevaY);

        actualizarAnimacion();
    }

    /**
     * Actualiza el personaje utilizando las dimensiones
     * predeterminadas del escenario.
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
     * Desactiva la transformacion cuando termina su duracion.
     */
    public void actualizarPoder() {

        if (modoDorado
                && System.currentTimeMillis() >= tiempoFinPoder) {

            modoDorado = false;
            tiempoFinPoder = 0;
        }
    }

    /**
     * Comprueba si la luciernaga tiene activo el poder especial.
     *
     * @return true si se encuentra en modo dorado.
     */
    public boolean estaEnModoDorado() {

        actualizarPoder();
        return modoDorado;
    }

    /**
     * Obtiene los segundos restantes del poder especial.
     *
     * @return segundos restantes de la transformacion dorada.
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
     * Actualiza el fotograma de animacion del personaje
     * segun el intervalo de tiempo establecido.
     */
    private void actualizarAnimacion() {

        long tiempoActual = System.currentTimeMillis();

        if (tiempoActual - ultimoCambioFrame >= INTERVALO_ANIMACION) {

            frameAnimacion = (frameAnimacion + 1) % TOTAL_FRAMES;
            ultimoCambioFrame = tiempoActual;
        }
    }

    /**
     * Obtiene la velocidad actual de la luciernaga.
     *
     * @return velocidad de movimiento.
     */
    public int getVelocidad() {
        return velocidad;
    }

    /**
     * Establece una nueva velocidad para el personaje.
     *
     * @param velocidad nueva velocidad, debe ser mayor que cero.
     */
    public void setVelocidad(int velocidad) {

        if (velocidad > 0) {
            this.velocidad = velocidad;
        }
    }

    /**
     * Comprueba si el personaje se encuentra en modo dorado.
     *
     * @return true si el poder especial esta activo.
     */
    public boolean isModoDorado() {
        return estaEnModoDorado();
    }

    /**
     * Obtiene el fotograma actual de la animacion.
     *
     * @return indice del fotograma actual.
     */
    public int getFrameAnimacion() {
        return frameAnimacion;
    }

    /**
     * Comprueba si la luciernaga esta realizando un movimiento.
     *
     * @return true si existe una direccion de movimiento.
     */
    public boolean estaEnMovimiento() {
        return direccionX != 0 || direccionY != 0;
    }

    /**
     * Obtiene la direccion horizontal actual del personaje.
     *
     * @return direccion horizontal (-1, 0 o 1).
     */
    public int getDireccionX() {
        return direccionX;
    }

    /**
     * Obtiene la direccion vertical actual del personaje.
     *
     * @return direccion vertical (-1, 0 o 1).
     */
    public int getDireccionY() {
        return direccionY;
    }
}
