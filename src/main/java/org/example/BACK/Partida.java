
package org.example.BACK;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Administra la lógica principal de una partida de Luciérnaga Nocturna.
 *
 * Coordina al jugador, la luciérnaga, los enemigos, los arbustos,
 * la estela del DASH, las recompensas, las colisiones, el tiempo
 * y la dificultad progresiva.
 *
 * @author Equipo Luciérnaga Nocturna
 * @version 2.0
 */
public class Partida {

    /** Dimensiones del escenario. */
    private static final int ANCHO_PANTALLA = 800;
    private static final int ALTO_PANTALLA = 600;

    /** Configuración de enemigos. */
    private static final int CANTIDAD_MURCIELAGOS = 4;
    private static final int VELOCIDAD_INICIAL = 3;
    private static final int INCREMENTO_DIFICULTAD = 1;
    private static final int VELOCIDAD_MAXIMA = 12;

    /** Intervalos de aparición de recompensas. */
    private static final long TIEMPO_POLEN = 2500;
    private static final long TIEMPO_ROCIO = 8000;
    private static final long TIEMPO_FLOR = 12000;

    /** Tiempo de invulnerabilidad después de recibir daño. */
    private static final long TIEMPO_INVULNERABILIDAD = 1000;

    /** Elementos principales de la partida. */
    private Jugador jugador;
    private Luciernaga luciernaga;

    /** Lista de enemigos de la partida. */
    private List<Murcielago> murcielagos;

    /** Lista de escondites disponibles para las emboscadas. */
    private List<Arbusto> arbustos;

    /** Estela generada durante el DASH. */
    private EstelaDash estelaDash;

    /** Indica si el DASH estaba activo en la actualización anterior. */
    private boolean dashActivoAnterior;

    /** Recompensas del escenario. */
    private Polen polen;
    private Rocio rocio;
    private FlorSolar florSolar;

    /** Estado actual de la partida. */
    private EstadoJuego estado;

    /** Generador de números aleatorios. */
    private final Random random;

    /** Control del tiempo de juego. */
    private long tiempoInicio;
    private long tiempoPausa;
    private long tiempoPausadoAcumulado;

    /** Nivel actual de dificultad. */
    private int nivelDificultad;

    /** Momento del último daño recibido. */
    private long ultimoDano;

    /** Próximos tiempos de aparición de las recompensas. */
    private long proximaAparicionPolen;
    private long proximaAparicionRocio;
    private long proximaAparicionFlor;

    /**
     * Construye una partida para el jugador indicado.
     *
     * @param jugador Jugador que participará en el videojuego.
     * @throws IllegalArgumentException Si el jugador es nulo.
     */
    public Partida(Jugador jugador) {

        if (jugador == null) {
            throw new IllegalArgumentException(
                    "El jugador no puede ser nulo."
            );
        }

        this.jugador = jugador;
        this.random = new Random();

        this.estado = EstadoJuego.INICIO;

        this.tiempoInicio = 0;
        this.tiempoPausa = 0;
        this.tiempoPausadoAcumulado = 0;

        this.nivelDificultad = 0;
        this.ultimoDano = 0;

        this.proximaAparicionPolen = 0;
        this.proximaAparicionRocio = 0;
        this.proximaAparicionFlor = 0;

        inicializarElementos();
    }

    /**
     * Inicializa los elementos de una partida nueva.
     *
     * Crea la luciérnaga, los cuatro murciélagos, los arbustos,
     * la estela del DASH y las recompensas.
     */
    private void inicializarElementos() {

        // Crear luciérnaga en el centro del escenario.
        luciernaga = new Luciernaga(
                ANCHO_PANTALLA / 2,
                ALTO_PANTALLA / 2
        );

        // Inicializar la estela del DASH.
        estelaDash = new EstelaDash();
        dashActivoAnterior = false;

        // Crear los escondites.
        inicializarArbustos();

        // Crear los enemigos.
        inicializarMurcielagos();

        // Crear recompensas.
        polen = new Polen(
                random.nextInt(ANCHO_PANTALLA - 20),
                random.nextInt(ALTO_PANTALLA - 20)
        );

        rocio = new Rocio(
                random.nextInt(ANCHO_PANTALLA - 22),
                random.nextInt(ALTO_PANTALLA - 28)
        );

        florSolar = new FlorSolar(
                random.nextInt(ANCHO_PANTALLA - 32),
                random.nextInt(ALTO_PANTALLA - 32)
        );
    }

    /**
     * Crea los arbustos que funcionan como escondites.
     *
     * Los arbustos se mantienen en el BACK. Su representación visual
     * se integrará posteriormente desde el controlador y el FRONT.
     */
    private void inicializarArbustos() {

        arbustos = new ArrayList<>();

        arbustos.add(new Arbusto(80, 100, 75, 55));
        arbustos.add(new Arbusto(620, 100, 75, 55));
        arbustos.add(new Arbusto(350, 470, 75, 55));
    }

    /**
     * Crea los cuatro enemigos con sus comportamientos iniciales.
     *
     * Distribución:
     * - Dos patrulleros.
     * - Un perseguidor.
     * - Una emboscada oculta en un arbusto.
     */
    private void inicializarMurcielagos() {

        murcielagos = new ArrayList<>();

        // Crear dos murciélagos patrulleros.
        for (int i = 0; i < 2; i++) {

            int x = random.nextInt(ANCHO_PANTALLA);
            int y = random.nextInt(ALTO_PANTALLA);

            int velocidad = VELOCIDAD_INICIAL + random.nextInt(2);

            murcielagos.add(
                    new Murcielago(
                            x,
                            y,
                            velocidad,
                            TipoMurcielago.PATRULLERO
                    )
            );
        }

        // Crear un murciélago perseguidor.
        murcielagos.add(
                new Murcielago(
                        random.nextInt(ANCHO_PANTALLA),
                        random.nextInt(ALTO_PANTALLA),
                        VELOCIDAD_INICIAL,
                        TipoMurcielago.PERSEGUIDOR
                )
        );

        // Crear un murciélago de emboscada.
        Murcielago emboscada = new Murcielago(
                0,
                0,
                VELOCIDAD_INICIAL,
                TipoMurcielago.EMBOSCADA
        );

        // Configurar su escondite.
        Arbusto escondite = arbustos.get(0);

        emboscada.configurarArbusto(escondite);

        murcielagos.add(emboscada);
    }

    /**
     * Inicia la partida.
     */
    public void iniciar() {

        if (estado != EstadoJuego.INICIO) {
            return;
        }

        estado = EstadoJuego.JUGANDO;

        tiempoInicio = System.currentTimeMillis();

        actualizarTiempoJugador();
    }

    /**
     * Pausa temporalmente la partida.
     */
    public void pausar() {

        if (estado == EstadoJuego.JUGANDO) {

            tiempoPausa = System.currentTimeMillis();

            actualizarTiempoJugador();

            estado = EstadoJuego.PAUSADO;
        }
    }

    /**
     * Reanuda una partida pausada.
     */
    public void reanudar() {

        if (estado == EstadoJuego.PAUSADO) {

            tiempoPausadoAcumulado +=
                    System.currentTimeMillis() - tiempoPausa;

            estado = EstadoJuego.JUGANDO;
        }
    }

    /**
     * Actualiza los elementos principales de la partida.
     *
     * Este método es ejecutado por el hilo principal del juego.
     */
    public synchronized void actualizar() {

        if (estado != EstadoJuego.JUGANDO) {
            return;
        }

        // Actualizar movimiento de la luciérnaga.
        luciernaga.actualizar(
                ANCHO_PANTALLA,
                ALTO_PANTALLA
        );

        // Registrar el recorrido del DASH.
        actualizarEstelaDash();

        // Comprobar colisiones de la estela.
        verificarColisionesEstela();

        // Actualizar recompensas.
        actualizarRecompensas();

        // Comprobar colisiones generales.
        verificarColisiones();

        // Actualizar dificultad.
        actualizarDificultad();

        // Comprobar si la partida terminó.
        if (!jugador.estaVivo()) {
            finalizar();
        }

        actualizarTiempoJugador();
    }

    /**
     * Actualiza el registro de posiciones de la estela del DASH.
     *
     * Cuando comienza el DASH se inicializa la estela.
     * Mientras permanece activo, se registra el recorrido real
     * de la luciérnaga.
     */
    private void actualizarEstelaDash() {

        boolean dashActivo = luciernaga.estaEnDash();

        if (dashActivo) {

            // Detectar el inicio del DASH.
            if (!dashActivoAnterior) {

                estelaDash.iniciar(
                        luciernaga.getX(),
                        luciernaga.getY(),
                        luciernaga.getAncho(),
                        luciernaga.getAlto()
                );
            }

            // Registrar la posición actual.
            estelaDash.registrarPosicion(
                    luciernaga.getX(),
                    luciernaga.getY(),
                    luciernaga.getAncho(),
                    luciernaga.getAlto()
            );
        }

        dashActivoAnterior = dashActivo;
    }

    /**
     * Actualiza el movimiento de los murciélagos.
     *
     * Este método es utilizado por el hilo de enemigos.
     * Cada murciélago recibe la posición actual de la luciérnaga
     * para ejecutar su comportamiento correspondiente.
     */
    public synchronized void actualizarMurcielagos() {

        if (estado != EstadoJuego.JUGANDO) {
            return;
        }

        for (Murcielago murcielago : murcielagos) {

            murcielago.actualizar(
                    ANCHO_PANTALLA,
                    ALTO_PANTALLA,
                    luciernaga
            );
        }

        // Comprobar si algún enemigo toca la estela.
        verificarColisionesEstela();
    }

    /**
     * Comprueba las colisiones entre la estela del DASH
     * y los murciélagos activos y visibles.
     *
     * Los murciélagos que entran en contacto con el recorrido
     * son eliminados de la partida.
     */
    private void verificarColisionesEstela() {

        if (estelaDash == null || !estelaDash.estaActiva()) {
            return;
        }

        for (Murcielago murcielago : murcielagos) {

            if (!murcielago.isActivo() || !murcielago.estaVisible()) {
                continue;
            }

            if (estelaDash.colisionaCon(murcielago.getLimites())) {
                murcielago.setActivo(false);
            }
        }
    }

    /**
     * Actualiza las recompensas y controla su reaparición.
     */
    private void actualizarRecompensas() {

        long tiempoActual = System.currentTimeMillis();

        polen.actualizar();
        rocio.actualizar();
        florSolar.actualizar();

        // Reaparición del polen.
        if (!polen.isActivo()
                && tiempoActual >= proximaAparicionPolen) {

            polen.generarNuevaPosicion(
                    ANCHO_PANTALLA,
                    ALTO_PANTALLA
            );
        }

        // Reaparición del rocío.
        if (!rocio.isActivo()
                && tiempoActual >= proximaAparicionRocio) {

            rocio.generarNuevaPosicion(
                    ANCHO_PANTALLA,
                    ALTO_PANTALLA
            );
        }

        // Reaparición de la flor solar.
        if (!florSolar.isActivo()
                && tiempoActual >= proximaAparicionFlor) {

            florSolar.generarNuevaPosicion(
                    ANCHO_PANTALLA,
                    ALTO_PANTALLA
            );
        }
    }

    /**
     * Comprueba las colisiones entre la luciérnaga y los objetos
     * del escenario.
     *
     * Conserva las recompensas, el sistema de vidas y la
     * invulnerabilidad después de recibir daño.
     */
    public synchronized void verificarColisiones() {

        if (estado != EstadoJuego.JUGANDO) {
            return;
        }

        if (!luciernaga.isActivo()) {
            return;
        }

        // Obtener límites de la luciérnaga.
        var limitesLuciernaga = luciernaga.getLimites();

        long tiempoActual = System.currentTimeMillis();

        // Colisión con el polen.
        if (polen.isActivo()
                && limitesLuciernaga.intersects(polen.getLimites())) {

            if (polen.recolectar()) {

                int puntos = polen.getPuntos();

                // Duplicar puntos durante el poder dorado.
                if (luciernaga.estaEnModoDorado()) {
                    puntos *= 2;
                }

                jugador.sumarPuntos(puntos);

                proximaAparicionPolen =
                        tiempoActual + TIEMPO_POLEN;
            }
        }

        // Colisión con el rocío.
        if (rocio.isActivo()
                && limitesLuciernaga.intersects(rocio.getLimites())) {

            if (rocio.recolectar()) {

                jugador.recuperarVida();

                proximaAparicionRocio =
                        tiempoActual + TIEMPO_ROCIO;
            }
        }

        // Colisión con la flor solar.
        if (florSolar.isActivo()
                && limitesLuciernaga.intersects(florSolar.getLimites())) {

            if (florSolar.recolectar()) {

                luciernaga.activarModoDorado();

                proximaAparicionFlor =
                        tiempoActual + TIEMPO_FLOR;
            }
        }

        // Colisión con los murciélagos.
        if (!luciernaga.estaEnModoDorado()
                && tiempoActual - ultimoDano >= TIEMPO_INVULNERABILIDAD) {

            for (Murcielago murcielago : murcielagos) {

                if (murcielago.isActivo()
                        && murcielago.estaVisible()
                        && limitesLuciernaga.intersects(
                        murcielago.getLimites())) {

                    jugador.perderVida();

                    ultimoDano = tiempoActual;

                    // Reubicar al personaje para evitar
                    // colisiones repetidas en el mismo lugar.
                    luciernaga.setPosicion(
                            ANCHO_PANTALLA / 2,
                            ALTO_PANTALLA / 2
                    );

                    break;
                }
            }
        }
    }

    /**
     * Aumenta progresivamente la velocidad de los enemigos
     * cada treinta segundos de juego.
     *
     * La velocidad máxima se mantiene limitada para evitar
     * que los enemigos superen el valor establecido.
     */
    private void actualizarDificultad() {

        int nuevoNivel = (int) (getTiempoJugado() / 30);

        while (nivelDificultad < nuevoNivel) {

            nivelDificultad++;

            for (Murcielago murcielago : murcielagos) {

                if (murcielago.getVelocidad() < VELOCIDAD_MAXIMA) {

                    murcielago.aumentarVelocidad(
                            INCREMENTO_DIFICULTAD
                    );

                    if (murcielago.getVelocidad() > VELOCIDAD_MAXIMA) {
                        murcielago.setVelocidad(VELOCIDAD_MAXIMA);
                    }
                }
            }
        }
    }

    /**
     * Actualiza el tiempo registrado del jugador.
     */
    private void actualizarTiempoJugador() {

        if (tiempoInicio == 0) {
            return;
        }

        long tiempoFinal;

        if (estado == EstadoJuego.PAUSADO) {
            tiempoFinal = tiempoPausa;
        } else {
            tiempoFinal = System.currentTimeMillis();
        }

        long tiempoTranscurrido = tiempoFinal
                - tiempoInicio
                - tiempoPausadoAcumulado;

        jugador.setTiempoJugado(
                Math.max(0, tiempoTranscurrido / 1000)
        );
    }

    /**
     * Finaliza la partida y detiene el movimiento de la luciérnaga.
     */
    public void finalizar() {

        if (estado == EstadoJuego.GAME_OVER) {
            return;
        }

        actualizarTiempoJugador();

        estado = EstadoJuego.GAME_OVER;

        luciernaga.detenerMovimiento();
    }

    /**
     * Reinicia todos los elementos para comenzar otra partida
     * con el mismo jugador.
     */
    public synchronized void reiniciar() {

        jugador = new Jugador(jugador.getNombre());

        estado = EstadoJuego.INICIO;

        tiempoInicio = 0;
        tiempoPausa = 0;
        tiempoPausadoAcumulado = 0;

        nivelDificultad = 0;
        ultimoDano = 0;

        proximaAparicionPolen = 0;
        proximaAparicionRocio = 0;
        proximaAparicionFlor = 0;

        inicializarElementos();
    }

    /**
     * Comprueba si la partida ha terminado.
     *
     * @return true si terminó; false en caso contrario.
     */
    public boolean haTerminado() {
        return estado == EstadoJuego.GAME_OVER;
    }

    /**
     * Obtiene el tiempo transcurrido de la partida en segundos.
     *
     * @return Tiempo jugado en segundos.
     */
    public long getTiempoJugado() {

        if (tiempoInicio == 0) {
            return 0;
        }

        long tiempoFinal;

        if (estado == EstadoJuego.PAUSADO) {
            tiempoFinal = tiempoPausa;
        } else {
            tiempoFinal = System.currentTimeMillis();
        }

        return Math.max(
                0,
                (tiempoFinal - tiempoInicio - tiempoPausadoAcumulado) / 1000
        );
    }

    /**
     * Obtiene el jugador de la partida.
     *
     * @return Jugador actual.
     */
    public Jugador getJugador() {
        return jugador;
    }

    /**
     * Obtiene la luciérnaga de la partida.
     *
     * @return Luciérnaga actual.
     */
    public Luciernaga getLuciernaga() {
        return luciernaga;
    }

    /**
     * Obtiene la lista de murciélagos.
     *
     * @return Lista no modificable de murciélagos.
     */
    public List<Murcielago> getMurcielagos() {
        return Collections.unmodifiableList(murcielagos);
    }

    /**
     * Obtiene los arbustos del escenario.
     *
     * @return Lista no modificable de arbustos.
     */
    public List<Arbusto> getArbustos() {
        return Collections.unmodifiableList(arbustos);
    }

    /**
     * Obtiene la estela del DASH.
     *
     * @return Estela actual de la luciérnaga.
     */
    public EstelaDash getEstelaDash() {
        return estelaDash;
    }

    /**
     * Obtiene el polen de la partida.
     *
     * @return Polen actual.
     */
    public Polen getPolen() {
        return polen;
    }

    /**
     * Obtiene el rocío de la partida.
     *
     * @return Rocío actual.
     */
    public Rocio getRocio() {
        return rocio;
    }

    /**
     * Obtiene la flor solar de la partida.
     *
     * @return Flor solar actual.
     */
    public FlorSolar getFlorSolar() {
        return florSolar;
    }

    /**
     * Obtiene el estado actual de la partida.
     *
     * @return Estado de juego.
     */
    public EstadoJuego getEstado() {
        return estado;
    }

    /**
     * Obtiene el nivel de dificultad actual.
     *
     * @return Nivel de dificultad.
     */
    public int getNivelDificultad() {
        return nivelDificultad;
    }

    /**
     * Obtiene el ancho del escenario.
     *
     * @return Ancho de pantalla en píxeles.
     */
    public int getAnchoPantalla() {
        return ANCHO_PANTALLA;
    }

    /**
     * Obtiene el alto del escenario.
     *
     * @return Alto de pantalla en píxeles.
     */
    public int getAltoPantalla() {
        return ALTO_PANTALLA;
    }
}
