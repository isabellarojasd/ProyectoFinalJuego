
package org.example.CONTROLLER;

import org.example.BACK.EstadoJuego;
import org.example.BACK.Jugador;
import org.example.BACK.Partida;

import javax.swing.SwingUtilities;
import java.util.function.Consumer;

/**
 * Controlador principal del videojuego.
 * Conecta la lógica de la partida con la interfaz gráfica
 * y administra los hilos de ejecución.
 */
public class ControladorJuego {

    private final Partida partida;
    private final HiloJuego hiloJuego;
    private final HiloEnemigos hiloEnemigos;

    private final Consumer<Partida> actualizarVista;
    private final Runnable accionGameOver;

    private boolean notificacionGameOverEnviada;

    /**
     * Construye el controlador e inicializa los hilos.
     *
     * @param jugador jugador que participará en la partida
     * @param actualizarVista acción para refrescar la interfaz gráfica
     * @param accionGameOver acción que se ejecutará al terminar la partida
     */
    public ControladorJuego(
            Jugador jugador,
            Consumer<Partida> actualizarVista,
            Runnable accionGameOver) {

        this.partida = new Partida(jugador);
        this.actualizarVista = actualizarVista;
        this.accionGameOver = accionGameOver;
        this.notificacionGameOverEnviada = false;

        this.hiloJuego = new HiloJuego(
                partida,
                this::notificarActualizacion
        );

        this.hiloEnemigos = new HiloEnemigos(partida);
    }

    /**
     * Inicia la partida y sus respectivos hilos.
     */
    public void iniciarPartida() {
        if (partida.getEstado() != EstadoJuego.INICIO) {
            return;
        }

        partida.iniciar();

        hiloJuego.iniciarHilo();
        hiloEnemigos.iniciarHilo();

        notificarActualizacion();
    }

    /**
     * Pausa la partida.
     */
    public void pausarPartida() {
        if (partida.getEstado() == EstadoJuego.JUGANDO) {
            partida.pausar();
            notificarActualizacion();
        }
    }

    /**
     * Reanuda una partida pausada.
     */
    public void reanudarPartida() {
        if (partida.getEstado() == EstadoJuego.PAUSADO) {
            partida.reanudar();
            notificarActualizacion();
        }
    }

    /**
     * Finaliza la partida y detiene los hilos.
     */
    public void finalizarPartida() {
        if (partida.getEstado() != EstadoJuego.GAME_OVER) {
            partida.finalizar();
        }

        detenerHilos();
        notificarActualizacion();
    }

    /**
     * Establece la dirección de movimiento de la luciérnaga.
     *
     * @param dx dirección horizontal
     * @param dy dirección vertical
     */
    public void moverLuciernaga(int dx, int dy) {
        if (partida.getEstado() == EstadoJuego.JUGANDO) {
            partida.getLuciernaga().establecerDireccion(dx, dy);
        }
    }

    /**
     * Detiene el movimiento de la luciérnaga.
     */
    public void detenerMovimiento() {
        partida.getLuciernaga().detenerMovimiento();
    }

    /**
     * Comprueba el estado de la partida y actualiza la interfaz.
     */
    private void notificarActualizacion() {

        if (partida.haTerminado()) {
            detenerHilos();

            if (!notificacionGameOverEnviada) {
                notificacionGameOverEnviada = true;

                if (accionGameOver != null) {
                    SwingUtilities.invokeLater(accionGameOver);
                }
            }
        }

        if (actualizarVista != null) {
            SwingUtilities.invokeLater(
                    () -> actualizarVista.accept(partida)
            );
        }
    }

    /**
     * Detiene los dos hilos de ejecución.
     */
    private void detenerHilos() {
        hiloJuego.detenerHilo();
        hiloEnemigos.detenerHilo();
    }

    /**
     * Obtiene la partida actual.
     *
     * @return partida administrada por el controlador
     */
    public Partida getPartida() {
        return partida;
    }

    /**
     * Comprueba si la partida está activa.
     *
     * @return true si está jugando
     */
    public boolean estaJugando() {
        return partida.getEstado() == EstadoJuego.JUGANDO;
    }

    /**
     * Comprueba si la partida terminó.
     *
     * @return true si terminó
     */
    public boolean haTerminado() {
        return partida.haTerminado();
    }
}
