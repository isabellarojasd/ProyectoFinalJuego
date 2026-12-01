
package org.example.BACK;

import java.util.Random;

/**
 * Representa un enemigo del videojuego Luciérnaga Nocturna.
 *
 * Los murciélagos pueden presentar tres comportamientos:
 *
 * PATRULLERO: se desplaza horizontalmente y reaparece al salir
 * de los límites del escenario.
 *
 * PERSEGUIDOR: detecta a la luciérnaga dentro de un radio determinado
 * y se desplaza hacia su posición.
 *
 * EMBOSCADA: permanece oculto en un arbusto hasta que la luciérnaga
 * se aproxima lo suficiente para activar su ataque.
 *
 * Hereda las propiedades generales de ObjetoJuego.
 *
 * @author Equipo Luciernaga Nocturna
 * @version 2.0
 */
public class Murcielago extends ObjetoJuego {

    /** Velocidad de desplazamiento del murciélago. */
    private int velocidad;

    /** Dirección horizontal: 1 derecha, -1 izquierda. */
    private int direccion;

    /** Tipo de comportamiento del murciélago. */
    private TipoMurcielago tipo;

    /** Radio de detección de la luciérnaga. */
    private double radioDeteccion;

    /** Indica si el murciélago está visible en el escenario. */
    private boolean visible;

    /** Indica si el murciélago de emboscada ya fue activado. */
    private boolean emboscadaActivada;

    /** Arbusto donde permanece escondido el murciélago. */
    private Arbusto arbusto;

    /** Control del fotograma de animación. */
    private int frameAnimacion;

    /** Momento del último cambio de fotograma. */
    private long ultimoCambioFrame;

    /** Generador de posiciones y direcciones aleatorias. */
    private final Random random;

    /** Cantidad total de fotogramas de animación. */
    private static final int TOTAL_FRAMES = 2;

    /** Tiempo entre cambios de fotograma, en milisegundos. */
    private static final long INTERVALO_ANIMACION = 150;

    /** Radio de detección predeterminado. */
    private static final double RADIO_DETECCION_PREDETERMINADO = 220.0;

    /**
     * Construye un murciélago patrullero.
     *
     * Mantiene la compatibilidad con el constructor original utilizado
     * por las versiones anteriores de Partida.
     *
     * @param x Posición horizontal inicial.
     * @param y Posición vertical inicial.
     * @param velocidad Velocidad inicial de desplazamiento.
     */
    public Murcielago(int x, int y, int velocidad) {
        this(x, y, velocidad, TipoMurcielago.PATRULLERO);
    }

    /**
     * Construye un murciélago con un comportamiento específico.
     *
     * @param x Posición horizontal inicial.
     * @param y Posición vertical inicial.
     * @param velocidad Velocidad inicial de desplazamiento.
     * @param tipo Tipo de comportamiento del murciélago.
     */
    public Murcielago(int x, int y, int velocidad, TipoMurcielago tipo) {

        super(x, y, 45, 35);

        this.velocidad = Math.max(1, velocidad);
        this.tipo = tipo != null ? tipo : TipoMurcielago.PATRULLERO;

        this.random = new Random();
        this.direccion = random.nextBoolean() ? 1 : -1;

        this.radioDeteccion = RADIO_DETECCION_PREDETERMINADO;
        this.visible = true;
        this.emboscadaActivada = false;
        this.arbusto = null;

        this.frameAnimacion = 0;
        this.ultimoCambioFrame = System.currentTimeMillis();
    }

    /**
     * Actualiza el movimiento del murciélago utilizando las dimensiones
     * del escenario.
     *
     * Este método conserva el comportamiento original de los patrulleros.
     * Los perseguidores y las emboscadas necesitan recibir también
     * la posición de la luciérnaga mediante el método correspondiente.
     *
     * @param anchoPantalla Ancho del escenario.
     * @param altoPantalla Alto del escenario.
     */
    public void actualizar(int anchoPantalla, int altoPantalla) {

        if (!isActivo() || !visible) {
            return;
        }

        if (tipo == TipoMurcielago.PATRULLERO) {

            mover(velocidad * direccion, 0);

            if (direccion == 1 && getX() > anchoPantalla) {

                reiniciarPosicion(anchoPantalla, altoPantalla);

            } else if (direccion == -1
                    && getX() + getAncho() < 0) {

                reiniciarPosicion(anchoPantalla, altoPantalla);
            }
        }

        actualizarAnimacion();
    }

    /**
     * Actualiza el comportamiento del murciélago teniendo en cuenta
     * la posición actual de la luciérnaga.
     *
     * Permite ejecutar los tres comportamientos de los enemigos.
     *
     * @param anchoPantalla Ancho del escenario.
     * @param altoPantalla Alto del escenario.
     * @param luciernaga Luciérnaga que sirve como objetivo de detección.
     */
    public void actualizar(
            int anchoPantalla,
            int altoPantalla,
            Luciernaga luciernaga) {

        if (!isActivo() || luciernaga == null) {
            return;
        }

        switch (tipo) {

            case PATRULLERO:

                actualizar(anchoPantalla, altoPantalla);
                return;

            case PERSEGUIDOR:

                if (visible) {
                    perseguir(luciernaga);
                }
                break;

            case EMBOSCADA:

                if (!emboscadaActivada) {
                    comprobarActivacionEmboscada(luciernaga);
                }

                if (emboscadaActivada && visible) {
                    perseguir(luciernaga);
                }
                break;
        }

        if (visible) {
            actualizarAnimacion();
        }
    }

    /**
     * Actualiza el movimiento utilizando dimensiones predeterminadas.
     */
    @Override
    public void actualizar() {
        actualizar(800, 600);
    }

    /**
     * Persigue a la luciérnaga cuando se encuentra dentro del radio
     * de detección establecido.
     *
     * El movimiento se realiza mediante un vector normalizado para
     * evitar que el desplazamiento diagonal sea más rápido.
     *
     * @param luciernaga Objetivo que debe perseguir.
     */
    private void perseguir(Luciernaga luciernaga) {

        double murcielagoX = getX() + getAncho() / 2.0;
        double murcielagoY = getY() + getAlto() / 2.0;

        double luciernagaX = luciernaga.getX()
                + luciernaga.getAncho() / 2.0;

        double luciernagaY = luciernaga.getY()
                + luciernaga.getAlto() / 2.0;

        double diferenciaX = luciernagaX - murcielagoX;
        double diferenciaY = luciernagaY - murcielagoY;

        double distancia = Math.hypot(diferenciaX, diferenciaY);

        // Si la luciérnaga está fuera del radio, deja de perseguirla.
        if (distancia > radioDeteccion || distancia == 0) {
            return;
        }

        double movimientoX = diferenciaX / distancia;
        double movimientoY = diferenciaY / distancia;

        int desplazamientoX = (int) Math.round(
                movimientoX * velocidad
        );

        int desplazamientoY = (int) Math.round(
                movimientoY * velocidad
        );

        // Evita que el redondeo produzca un movimiento nulo.
        if (desplazamientoX == 0 && Math.abs(diferenciaX) > 0.5) {
            desplazamientoX = diferenciaX > 0 ? 1 : -1;
        }

        if (desplazamientoY == 0 && Math.abs(diferenciaY) > 0.5) {
            desplazamientoY = diferenciaY > 0 ? 1 : -1;
        }

        mover(desplazamientoX, desplazamientoY);

        direccion = diferenciaX >= 0 ? 1 : -1;
    }

    /**
     * Comprueba si la luciérnaga se encuentra suficientemente cerca
     * para activar una emboscada.
     *
     * Cuando se activa, el murciélago abandona su escondite y se vuelve
     * visible en el escenario.
     *
     * @param luciernaga Luciérnaga que puede activar la emboscada.
     */
    private void comprobarActivacionEmboscada(Luciernaga luciernaga) {

        double murcielagoX = getX() + getAncho() / 2.0;
        double murcielagoY = getY() + getAlto() / 2.0;

        double luciernagaX = luciernaga.getX()
                + luciernaga.getAncho() / 2.0;

        double luciernagaY = luciernaga.getY()
                + luciernaga.getAlto() / 2.0;

        double distancia = Math.hypot(
                luciernagaX - murcielagoX,
                luciernagaY - murcielagoY
        );

        if (distancia <= radioDeteccion) {
            activarEmboscada();
        }
    }

    /**
     * Activa la emboscada y libera el murciélago de su arbusto.
     *
     * El murciélago se vuelve visible y comienza a perseguir
     * a la luciérnaga en las siguientes actualizaciones.
     */
    public void activarEmboscada() {

        if (tipo != TipoMurcielago.EMBOSCADA
                || emboscadaActivada
                || !isActivo()) {
            return;
        }

        emboscadaActivada = true;
        visible = true;

        if (arbusto != null) {
            arbusto.liberar();
            arbusto = null;
        }
    }

    /**
     * Asigna un arbusto como escondite del murciélago.
     *
     * Este método solamente permite asignar escondites a murciélagos
     * de tipo EMBOSCADA.
     *
     * @param arbusto Arbusto donde permanecerá oculto.
     * @return true si pudo ocultarse correctamente.
     */
    public boolean configurarArbusto(Arbusto arbusto) {

        if (tipo != TipoMurcielago.EMBOSCADA
                || arbusto == null
                || !isActivo()
                || emboscadaActivada
                || this.arbusto != null) {
            return false;
        }

        if (!arbusto.ocultar(this)) {
            return false;
        }

        this.arbusto = arbusto;
        this.visible = false;

        return true;
    }

    /**
     * Reinicia la posición del murciélago cuando sale de los límites
     * del escenario.
     *
     * @param anchoPantalla Ancho del escenario.
     * @param altoPantalla Alto del escenario.
     */
    public void reiniciarPosicion(int anchoPantalla, int altoPantalla) {

        if (direccion == 1) {

            setPosicion(
                    -getAncho(),
                    generarPosicionVertical(altoPantalla)
            );

        } else {

            setPosicion(
                    anchoPantalla,
                    generarPosicionVertical(altoPantalla)
            );
        }
    }

    /**
     * Genera una posición vertical aleatoria dentro del escenario.
     *
     * @param altoPantalla Altura del escenario.
     * @return Posición vertical generada.
     */
    private int generarPosicionVertical(int altoPantalla) {

        int limite = Math.max(1, altoPantalla - getAlto());

        return random.nextInt(limite);
    }

    /**
     * Aumenta la velocidad del murciélago.
     *
     * @param incremento Cantidad de velocidad que se agrega.
     */
    public void aumentarVelocidad(int incremento) {

        if (incremento > 0) {
            velocidad += incremento;
        }
    }

    /**
     * Actualiza el fotograma de animación de las alas.
     */
    private void actualizarAnimacion() {

        long tiempoActual = System.currentTimeMillis();

        if (tiempoActual - ultimoCambioFrame >= INTERVALO_ANIMACION) {

            frameAnimacion = (frameAnimacion + 1) % TOTAL_FRAMES;

            ultimoCambioFrame = tiempoActual;
        }
    }

    /**
     * Obtiene la velocidad actual.
     *
     * @return Velocidad del murciélago.
     */
    public int getVelocidad() {
        return velocidad;
    }

    /**
     * Modifica la velocidad del murciélago.
     *
     * @param velocidad Nueva velocidad, debe ser positiva.
     */
    public void setVelocidad(int velocidad) {

        if (velocidad > 0) {
            this.velocidad = velocidad;
        }
    }

    /**
     * Obtiene la dirección horizontal actual.
     *
     * @return 1 si se dirige a la derecha o -1 si se dirige a la izquierda.
     */
    public int getDireccion() {
        return direccion;
    }

    /**
     * Obtiene el fotograma actual de animación.
     *
     * @return Índice del fotograma de animación.
     */
    public int getFrameAnimacion() {
        return frameAnimacion;
    }

    /**
     * Obtiene el tipo de comportamiento del murciélago.
     *
     * @return Tipo de murciélago.
     */
    public TipoMurcielago getTipo() {
        return tipo;
    }

    /**
     * Obtiene el radio de detección.
     *
     * @return Radio de detección en píxeles.
     */
    public double getRadioDeteccion() {
        return radioDeteccion;
    }

    /**
     * Establece el radio de detección del murciélago.
     *
     * @param radioDeteccion Nuevo radio, debe ser positivo.
     */
    public void setRadioDeteccion(double radioDeteccion) {

        if (radioDeteccion > 0) {
            this.radioDeteccion = radioDeteccion;
        }
    }

    /**
     * Comprueba si el murciélago está visible en el escenario.
     *
     * @return true si está visible; false si permanece escondido.
     */
    public boolean estaVisible() {
        return visible;
    }

    /**
     * Comprueba si la emboscada ya fue activada.
     *
     * @return true si ya se activó; false en caso contrario.
     */
    public boolean estaEmboscadaActivada() {
        return emboscadaActivada;
    }

    /**
     * Obtiene el arbusto asociado al murciélago.
     *
     * @return Arbusto asociado o null si no tiene uno.
     */
    public Arbusto getArbusto() {
        return arbusto;
    }
}
