
package org.example.CONTROLLER;

import org.example.BACK.EstadoJuego;
import org.example.BACK.Jugador;
import org.example.BACK.Partida;

import javax.swing.SwingUtilities;
import java.util.function.Consumer;

/**
 * Controlador principal del videojuego.
 * Conecta la logica de la partida con la interfaz grafica
 * y administra los hilos de ejecucion.
 *
 * Tambien coordina las acciones de movimiento y habilidades
 * especiales del personaje principal.
 *
 * @author Equipo Luciernaga Nocturna
 * @version 1.0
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
     * @param jugador jugador que participara en la partida.
     * @param actualizarVista accion para refrescar la interfaz grafica.
     * @param accionGameOver accion que se ejecutara al terminar la partida.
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
     * Pausa la partida cuando se encuentra en ejecucion.
     */
    public void pausarPartida() {

        if (partida.getEstado() == EstadoJuego.JUGANDO) {
            partida.pausar();
            notificarActualizacion();
        }
    }

    /**
     * Reanuda una partida que se encuentra pausada.
     */
    public void reanudarPartida() {

        if (partida.getEstado() == EstadoJuego.PAUSADO) {
            partida.reanudar();
            notificarActualizacion();
        }
    }

    /**
     * Finaliza la partida y detiene los hilos de ejecucion.
     */
    public void finalizarPartida() {

        if (partida.getEstado() != EstadoJuego.GAME_OVER) {
            partida.finalizar();
        }

        detenerHilos();
        notificarActualizacion();
    }

    /**
     * Establece la direccion de movimiento de la luciernaga.
     *
     * @param dx direccion horizontal.
     * @param dy direccion vertical.
     */
    public void moverLuciernaga(int dx, int dy) {

        if (partida.getEstado() == EstadoJuego.JUGANDO) {
            partida.getLuciernaga().establecerDireccion(dx, dy);
        }
    }

    /**
     * Detiene el movimiento normal de la luciernaga.
     */
    public void detenerMovimiento() {

        partida.getLuciernaga().detenerMovimiento();
    }

    /**
     * Solicita activar el DASH de la luciernaga.
     * La habilidad solamente puede activarse durante una partida
     * en ejecucion y cuando cumple las condiciones establecidas.
     *
     * @return true si el DASH se activo correctamente.
     */
    public boolean activarDash() {

        if (partida.getEstado() != EstadoJuego.JUGANDO) {
            return false;
        }

        return partida.getLuciernaga().activarDash();
    }

    /**
     * Comprueba el estado de la partida y actualiza la interfaz.
     * Tambien gestiona la notificacion de finalizacion del juego.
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
     * Detiene los dos hilos de ejecucion.
     */
    private void detenerHilos() {

        hiloJuego.detenerHilo();
        hiloEnemigos.detenerHilo();
    }

    /**
     * Obtiene la partida actual.
     *
     * @return partida administrada por el controlador.
     */
    public Partida getPartida() {
        return partida;
    }

    /**
     * Comprueba si la partida se encuentra activa.
     *
     * @return true si la partida esta en ejecucion.
     */
    public boolean estaJugando() {
        return partida.getEstado() == EstadoJuego.JUGANDO;
    }

    /**
     * Comprueba si la partida termino.
     *
     * @return true si la partida ha finalizado.
     */
    public boolean haTerminado() {
        return partida.haTerminado();
    }
}
