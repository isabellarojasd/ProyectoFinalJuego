
package org.example.BACK;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Administra la logica principal de una partida de Luciernaga Nocturna.
 *
 * Coordina al jugador, la luciernaga, los enemigos, las recompensas,
 * las colisiones, el tiempo y la dificultad progresiva.
 *
 * @author Equipo Luciernaga Nocturna
 * @version 1.0
 */
public class Partida {

    // Dimensiones del escenario
    private static final int ANCHO_PANTALLA = 800;
    private static final int ALTO_PANTALLA = 600;

    // Configuracion de enemigos
    private static final int CANTIDAD_MURCIELAGOS = 4;
    private static final int VELOCIDAD_INICIAL = 3;
    private static final int INCREMENTO_DIFICULTAD = 1;
    private static final int VELOCIDAD_MAXIMA = 12;

    // Intervalos de aparicion de recompensas
    private static final long TIEMPO_POLEN = 2500;
    private static final long TIEMPO_ROCIO = 8000;
    private static final long TIEMPO_FLOR = 12000;

    // Control de colisiones
    private static final long TIEMPO_INVULNERABILIDAD = 1000;

    // Elementos principales
    private Jugador jugador;
    private Luciernaga luciernaga;

    private List<Murcielago> murcielagos;

    private Polen polen;
    private Rocio rocio;
    private FlorSolar florSolar;

    // Estado de la partida
    private EstadoJuego estado;

    // Generador aleatorio
    private final Random random;

    // Control del tiempo
    private long tiempoInicio;
    private long tiempoPausa;
    private long tiempoPausadoAcumulado;

    // Control de dificultad
    private int nivelDificultad;

    // Control de colisiones
    private long ultimoDano;

    // Control de aparicion de recompensas
    private long proximaAparicionPolen;
    private long proximaAparicionRocio;
    private long proximaAparicionFlor;

    /**
     * Constructor de la partida.
     *
     * @param jugador jugador que participara en el videojuego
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

        inicializarElementos();
    }

    /**
     * Inicializa los elementos de una partida nueva.
     */
    private void inicializarElementos() {

        // Crear luciernaga en el centro del escenario
        luciernaga = new Luciernaga(
                ANCHO_PANTALLA / 2,
                ALTO_PANTALLA / 2
        );

        // Crear lista de enemigos
        murcielagos = new ArrayList<>();

        for (int i = 0; i < CANTIDAD_MURCIELAGOS; i++) {

            int x = random.nextInt(ANCHO_PANTALLA);
            int y = random.nextInt(ALTO_PANTALLA);

            int velocidad = VELOCIDAD_INICIAL + random.nextInt(2);

            murcielagos.add(
                    new Murcielago(x, y, velocidad)
            );
        }

        // Crear recompensas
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
     * Este metodo sera ejecutado por el hilo principal del juego.
     */
    public synchronized void actualizar() {

        if (estado != EstadoJuego.JUGANDO) {
            return;
        }

        // Actualizar movimiento de la luciernaga
        luciernaga.actualizar(
                ANCHO_PANTALLA,
                ALTO_PANTALLA
        );

        // Actualizar recompensas
        actualizarRecompensas();

        // Comprobar colisiones
        verificarColisiones();

        // Actualizar dificultad
        actualizarDificultad();

        // Comprobar si la partida termino
        if (!jugador.estaVivo()) {
            finalizar();
        }

        actualizarTiempoJugador();
    }

    /**
     * Actualiza el movimiento de los murcielagos.
     * Este metodo sera utilizado por el hilo de enemigos.
     */
    public synchronized void actualizarMurcielagos() {

        if (estado != EstadoJuego.JUGANDO) {
            return;
        }

        for (Murcielago murcielago : murcielagos) {

            murcielago.actualizar(
                    ANCHO_PANTALLA,
                    ALTO_PANTALLA
            );
        }
    }

    /**
     * Actualiza las recompensas y controla su reaparicion.
     */
    private void actualizarRecompensas() {

        long tiempoActual = System.currentTimeMillis();

        polen.actualizar();
        rocio.actualizar();
        florSolar.actualizar();

        // Reaparicion del polen
        if (!polen.isActivo()
                && tiempoActual >= proximaAparicionPolen) {

            polen.generarNuevaPosicion(
                    ANCHO_PANTALLA,
                    ALTO_PANTALLA
            );
        }

        // Reaparicion del rocio
        if (!rocio.isActivo()
                && tiempoActual >= proximaAparicionRocio) {

            rocio.generarNuevaPosicion(
                    ANCHO_PANTALLA,
                    ALTO_PANTALLA
            );
        }

        // Reaparicion de la flor solar
        if (!florSolar.isActivo()
                && tiempoActual >= proximaAparicionFlor) {

            florSolar.generarNuevaPosicion(
                    ANCHO_PANTALLA,
                    ALTO_PANTALLA
            );
        }
    }

    /**
     * Comprueba las colisiones entre la luciernaga
     * y los diferentes objetos del escenario.
     */
    public synchronized void verificarColisiones() {

        if (estado != EstadoJuego.JUGANDO) {
            return;
        }

        if (!luciernaga.isActivo()) {
            return;
        }

        // Obtener limites de la luciernaga
        var limitesLuciernaga = luciernaga.getLimites();

        long tiempoActual = System.currentTimeMillis();

        // Colision con el polen
        if (polen.isActivo()
                && limitesLuciernaga.intersects(polen.getLimites())) {

            if (polen.recolectar()) {

                int puntos = polen.getPuntos();

                // Duplicar puntos durante el poder dorado
                if (luciernaga.estaEnModoDorado()) {
                    puntos *= 2;
                }

                jugador.sumarPuntos(puntos);

                proximaAparicionPolen =
                        tiempoActual + TIEMPO_POLEN;
            }
        }

        // Colision con el rocio
        if (rocio.isActivo()
                && limitesLuciernaga.intersects(rocio.getLimites())) {

            if (rocio.recolectar()) {

                jugador.recuperarVida();

                proximaAparicionRocio =
                        tiempoActual + TIEMPO_ROCIO;
            }
        }

        // Colision con la flor solar
        if (florSolar.isActivo()
                && limitesLuciernaga.intersects(florSolar.getLimites())) {

            if (florSolar.recolectar()) {

                luciernaga.activarModoDorado();

                proximaAparicionFlor =
                        tiempoActual + TIEMPO_FLOR;
            }
        }

        // Colision con los murcielagos
        if (!luciernaga.estaEnModoDorado()
                && tiempoActual - ultimoDano >= TIEMPO_INVULNERABILIDAD) {

            for (Murcielago murcielago : murcielagos) {

                if (murcielago.isActivo()
                        && limitesLuciernaga.intersects(
                        murcielago.getLimites())) {

                    jugador.perderVida();

                    ultimoDano = tiempoActual;

                    // Reubicar al personaje para evitar
                    // colisiones repetidas en el mismo lugar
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
     * Finaliza la partida.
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

    public boolean haTerminado() {
        return estado == EstadoJuego.GAME_OVER;
    }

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

    public Jugador getJugador() {
        return jugador;
    }

    public Luciernaga getLuciernaga() {
        return luciernaga;
    }

    public List<Murcielago> getMurcielagos() {
        return Collections.unmodifiableList(murcielagos);
    }

    public Polen getPolen() {
        return polen;
    }

    public Rocio getRocio() {
        return rocio;
    }

    public FlorSolar getFlorSolar() {
        return florSolar;
    }

    public EstadoJuego getEstado() {
        return estado;
    }

    public int getNivelDificultad() {
        return nivelDificultad;
    }

    public int getAnchoPantalla() {
        return ANCHO_PANTALLA;
    }

    public int getAltoPantalla() {
        return ALTO_PANTALLA;
    }
}
