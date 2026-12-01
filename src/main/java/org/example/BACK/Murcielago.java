
package org.example.BACK;

import java.util.List;
import java.util.Random;

/**
 * Representa un enemigo del videojuego Luciérnaga Nocturna.
 *
 * La clase administra el movimiento, la detección, la persecución,
 * la activación de emboscadas y el regreso a los escondites.
 *
 * Existen tres tipos de murciélagos:
 *
 * PATRULLERO:
 * Se desplaza horizontalmente y reaparece al salir de los límites
 * del escenario.
 *
 * PERSEGUIDOR:
 * Detecta a la luciérnaga dentro de un radio determinado y la persigue
 * mientras permanezca dentro de dicho radio.
 *
 * EMBOSCADA:
 * Permanece oculto en un arbusto hasta detectar a la luciérnaga.
 * Una vez activado, la persigue hasta que la luciérnaga sale del
 * radio de detección. En ese momento regresa al arbusto disponible
 * más cercano o a uno nuevo creado por la partida.
 *
 * @author Equipo Luciérnaga Nocturna
 * @version 3.3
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

    /** Indica si la emboscada ya fue activada. */
    private boolean emboscadaActivada;

    /** Arbusto donde permanece oculto el murciélago. */
    private Arbusto arbusto;

    /** Arbusto al que se dirige cuando debe ocultarse. */
    private Arbusto arbustoDestino;

    /** Indica si está regresando a un arbusto. */
    private boolean regresandoAlArbusto;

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

    /** Radio de detección predeterminado, en píxeles. */
    private static final double RADIO_DETECCION_PREDETERMINADO = 220.0;

    /**
     * Construye un murciélago patrullero.
     *
     * Mantiene la compatibilidad con el constructor original.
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
     * @param velocidad Velocidad inicial del enemigo.
     * @param tipo Tipo de comportamiento del murciélago.
     */
    public Murcielago(
            int x,
            int y,
            int velocidad,
            TipoMurcielago tipo) {

        super(x, y, 45, 35);

        this.velocidad = Math.max(1, velocidad);

        this.tipo = tipo != null
                ? tipo
                : TipoMurcielago.PATRULLERO;

        this.random = new Random();
        this.direccion = random.nextBoolean() ? 1 : -1;

        this.radioDeteccion = RADIO_DETECCION_PREDETERMINADO;

        this.visible = true;
        this.emboscadaActivada = false;

        this.arbusto = null;
        this.arbustoDestino = null;
        this.regresandoAlArbusto = false;

        this.frameAnimacion = 0;
        this.ultimoCambioFrame = System.currentTimeMillis();
    }

    /**
     * Actualiza el movimiento del murciélago utilizando las dimensiones
     * del escenario.
     *
     * Este método conserva el comportamiento de los patrulleros.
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
     * @param anchoPantalla Ancho del escenario.
     * @param altoPantalla Alto del escenario.
     * @param luciernaga Luciérnaga que sirve como objetivo.
     */
    public void actualizar(
            int anchoPantalla,
            int altoPantalla,
            Luciernaga luciernaga) {

        if (!isActivo() || luciernaga == null) {
            return;
        }

        // Si está regresando a un escondite, continúa ese movimiento.
        if (tipo == TipoMurcielago.EMBOSCADA
                && regresandoAlArbusto) {

            regresarAlArbusto();

            if (visible) {
                actualizarAnimacion();
            }

            return;
        }

        switch (tipo) {

            case PATRULLERO:

                actualizar(anchoPantalla, altoPantalla);
                return;

            case PERSEGUIDOR:

                if (visible) {
                    perseguirDentroDelRadio(luciernaga);
                }
                break;

            case EMBOSCADA:

                // Si todavía está oculto, comprueba si puede activarse.
                if (!emboscadaActivada) {
                    comprobarActivacionEmboscada(luciernaga);
                }

                /*
                 * Mientras permanezca activado y no haya comenzado
                 * el regreso al arbusto, continúa persiguiendo.
                 */
                if (emboscadaActivada && visible
                        && !regresandoAlArbusto) {

                    perseguirSiempre(luciernaga);
                }

                break;
        }

        if (visible) {
            actualizarAnimacion();
        }
    }

    /**
     * Actualiza el movimiento utilizando dimensiones predeterminadas.
     *
     * Se conserva por compatibilidad con ObjetoJuego.
     */
    @Override
    public void actualizar() {
        actualizar(800, 600);
    }

    /**
     * Comprueba si el perseguidor está dentro del radio de detección.
     *
     * @param luciernaga Luciérnaga que debe perseguir.
     */
    private void perseguirDentroDelRadio(Luciernaga luciernaga) {

        double distancia = calcularDistanciaALuciernaga(luciernaga);

        if (distancia <= radioDeteccion) {
            moverHacia(luciernaga);
        }
    }

    /**
     * Persigue continuamente a la luciérnaga.
     *
     * @param luciernaga Luciérnaga que debe perseguir.
     */
    private void perseguirSiempre(Luciernaga luciernaga) {
        moverHacia(luciernaga);
    }

    /**
     * Calcula la distancia entre el centro del murciélago y el centro
     * de la luciérnaga.
     *
     * @param luciernaga Luciérnaga objetivo.
     * @return Distancia entre ambos objetos en píxeles.
     */
    private double calcularDistanciaALuciernaga(
            Luciernaga luciernaga) {

        double murcielagoX = getX() + getAncho() / 2.0;
        double murcielagoY = getY() + getAlto() / 2.0;

        double luciernagaX = luciernaga.getX()
                + luciernaga.getAncho() / 2.0;

        double luciernagaY = luciernaga.getY()
                + luciernaga.getAlto() / 2.0;

        return Math.hypot(
                luciernagaX - murcielagoX,
                luciernagaY - murcielagoY
        );
    }

    /**
     * Comprueba si la luciérnaga se encuentra fuera del radio
     * de detección del murciélago de emboscada.
     *
     * Solo devuelve true cuando el emboscador está activo,
     * visible, activado y todavía no está regresando al arbusto.
     *
     * @param luciernaga Luciérnaga que se utiliza como referencia.
     * @return true si salió del radio; false en caso contrario.
     */
    public boolean estaFueraDelRadio(Luciernaga luciernaga) {

        if (tipo != TipoMurcielago.EMBOSCADA
                || !isActivo()
                || !visible
                || !emboscadaActivada
                || regresandoAlArbusto
                || luciernaga == null) {

            return false;
        }

        return calcularDistanciaALuciernaga(luciernaga)
                > radioDeteccion;
    }

    /**
     * Desplaza al murciélago hacia la posición actual de la luciérnaga.
     *
     * Utiliza un vector normalizado para evitar que el movimiento
     * diagonal sea más rápido que el movimiento horizontal o vertical.
     *
     * @param luciernaga Luciérnaga que debe alcanzar.
     */
    private void moverHacia(Luciernaga luciernaga) {

        double murcielagoX = getX() + getAncho() / 2.0;
        double murcielagoY = getY() + getAlto() / 2.0;

        double luciernagaX = luciernaga.getX()
                + luciernaga.getAncho() / 2.0;

        double luciernagaY = luciernaga.getY()
                + luciernaga.getAlto() / 2.0;

        double diferenciaX = luciernagaX - murcielagoX;
        double diferenciaY = luciernagaY - murcielagoY;

        double distancia = Math.hypot(diferenciaX, diferenciaY);

        if (distancia == 0) {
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

        // Evitar desplazamientos nulos por redondeo.
        if (desplazamientoX == 0
                && Math.abs(diferenciaX) > 0.5) {

            desplazamientoX = diferenciaX > 0 ? 1 : -1;
        }

        if (desplazamientoY == 0
                && Math.abs(diferenciaY) > 0.5) {

            desplazamientoY = diferenciaY > 0 ? 1 : -1;
        }

        mover(desplazamientoX, desplazamientoY);

        direccion = diferenciaX >= 0 ? 1 : -1;
    }

    /**
     * Comprueba si la luciérnaga está dentro del radio de detección
     * y, si es así, inicia la emboscada.
     *
     * @param luciernaga Luciérnaga que puede activar la emboscada.
     */
    private void comprobarActivacionEmboscada(
            Luciernaga luciernaga) {

        double distancia = calcularDistanciaALuciernaga(luciernaga);

        if (distancia <= radioDeteccion) {
            activarEmboscada();
        }
    }

    /**
     * Activa la emboscada y libera el murciélago de su arbusto.
     *
     * @return true si la emboscada fue activada correctamente.
     */
    public boolean activarEmboscada() {

        if (tipo != TipoMurcielago.EMBOSCADA
                || emboscadaActivada
                || !isActivo()
                || regresandoAlArbusto) {

            return false;
        }

        emboscadaActivada = true;
        visible = true;

        if (arbusto != null) {
            arbusto.liberar();
            arbusto = null;
        }

        return true;
    }

    /**
     * Asigna un arbusto como escondite del murciélago.
     *
     * @param arbusto Arbusto donde permanecerá escondido.
     * @return true si pudo ocultarse correctamente.
     */
    public boolean configurarArbusto(Arbusto arbusto) {

        if (tipo != TipoMurcielago.EMBOSCADA
                || arbusto == null
                || !isActivo()
                || emboscadaActivada
                || regresandoAlArbusto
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
     * Inicia el regreso al arbusto desocupado más cercano.
     *
     * @param arbustos Lista de arbustos del escenario.
     * @return true si encontró un arbusto y comenzó el regreso.
     */
    public boolean regresarAlArbustoMasCercano(
            List<Arbusto> arbustos) {

        if (tipo != TipoMurcielago.EMBOSCADA
                || !isActivo()
                || !visible
                || !emboscadaActivada
                || regresandoAlArbusto
                || arbustos == null
                || arbustos.isEmpty()) {

            return false;
        }

        Arbusto arbustoMasCercano = null;
        double menorDistancia = Double.MAX_VALUE;

        double murcielagoX = getX() + getAncho() / 2.0;
        double murcielagoY = getY() + getAlto() / 2.0;

        for (Arbusto candidato : arbustos) {

            if (candidato == null
                    || !candidato.isActivo()
                    || candidato.estaOcupado()) {

                continue;
            }

            double arbustoX = candidato.getX()
                    + candidato.getAncho() / 2.0;

            double arbustoY = candidato.getY()
                    + candidato.getAlto() / 2.0;

            double distancia = Math.hypot(
                    arbustoX - murcielagoX,
                    arbustoY - murcielagoY
            );

            if (distancia < menorDistancia) {
                menorDistancia = distancia;
                arbustoMasCercano = candidato;
            }
        }

        if (arbustoMasCercano == null) {
            return false;
        }

        arbustoDestino = arbustoMasCercano;
        regresandoAlArbusto = true;

        return true;
    }

    /**
     * Actualiza el desplazamiento del murciélago hacia su arbusto destino.
     *
     * Al llegar al escondite, el murciélago vuelve a ocultarse
     * y queda preparado para una nueva emboscada.
     */
    private void regresarAlArbusto() {

        if (arbustoDestino == null) {
            regresandoAlArbusto = false;
            return;
        }

        if (!arbustoDestino.isActivo()
                || arbustoDestino.estaOcupado()) {

            arbustoDestino = null;
            regresandoAlArbusto = false;
            return;
        }

        double destinoX = arbustoDestino.getX()
                + (arbustoDestino.getAncho() - getAncho()) / 2.0;

        double destinoY = arbustoDestino.getY()
                + (arbustoDestino.getAlto() - getAlto()) / 2.0;

        double diferenciaX = destinoX - getX();
        double diferenciaY = destinoY - getY();

        double distancia = Math.hypot(diferenciaX, diferenciaY);

        // Comprobar si ya llegó al escondite.
        if (distancia <= velocidad) {

            setPosicion(
                    (int) Math.round(destinoX),
                    (int) Math.round(destinoY)
            );

            if (arbustoDestino.ocultar(this)) {

                arbusto = arbustoDestino;

                visible = false;
                emboscadaActivada = false;

                arbustoDestino = null;
                regresandoAlArbusto = false;

            } else {

                arbustoDestino = null;
                regresandoAlArbusto = false;
            }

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

        if (desplazamientoX == 0
                && Math.abs(diferenciaX) > 0.5) {

            desplazamientoX = diferenciaX > 0 ? 1 : -1;
        }

        if (desplazamientoY == 0
                && Math.abs(diferenciaY) > 0.5) {

            desplazamientoY = diferenciaY > 0 ? 1 : -1;
        }

        mover(desplazamientoX, desplazamientoY);

        direccion = diferenciaX >= 0 ? 1 : -1;
    }

    /**
     * Reinicia la posición del murciélago cuando sale de los límites
     * del escenario.
     *
     * @param anchoPantalla Ancho del escenario.
     * @param altoPantalla Alto del escenario.
     */
    public void reiniciarPosicion(
            int anchoPantalla,
            int altoPantalla) {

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
     * Comprueba si el murciélago está regresando a un arbusto.
     *
     * @return true si está regresando; false en caso contrario.
     */
    public boolean estaRegresandoAlArbusto() {
        return regresandoAlArbusto;
    }

    /**
     * Obtiene el arbusto asociado al murciélago.
     *
     * @return Arbusto asociado o null si no tiene uno.
     */
    public Arbusto getArbusto() {
        return arbusto;
    }

    /**
     * Obtiene el arbusto al que se dirige.
     *
     * @return Arbusto de destino o null si no está regresando.
     */
    public Arbusto getArbustoDestino() {
        return arbustoDestino;
    }
}
