
package org.example.CONTROLLER;

import org.example.BACK.EstadoJuego;
import org.example.BACK.Partida;

/**
 * Hilo encargado de actualizar el movimiento de los enemigos
 * durante la ejecución de una partida.
 */
public class HiloEnemigos implements Runnable {

    private static final int INTERVALO_MOVIMIENTO = 25;

    private final Partida partida;

    private volatile boolean ejecutando;
    private Thread hilo;

    /**
     * Construye el hilo de movimiento de enemigos.
     *
     * @param partida partida cuyos enemigos serán actualizados
     */
    public HiloEnemigos(Partida partida) {
        if (partida == null) {
            throw new IllegalArgumentException("La partida no puede ser nula.");
        }

        this.partida = partida;
        this.ejecutando = false;
    }

    /**
     * Inicia el hilo encargado del movimiento de enemigos.
     */
    public synchronized void iniciarHilo() {
        if (ejecutando) {
            return;
        }

        ejecutando = true;
        hilo = new Thread(this, "Hilo-Movimiento-Enemigos");
        hilo.start();
    }

    /**
     * Ejecuta el ciclo de actualización de los enemigos.
     */
    @Override
    public void run() {
        while (ejecutando) {
            try {
                if (partida.getEstado() == EstadoJuego.JUGANDO) {
                    partida.actualizarMurcielagos();
                }

                Thread.sleep(INTERVALO_MOVIMIENTO);

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }

        ejecutando = false;
    }

    /**
     * Detiene el hilo de movimiento de enemigos.
     */
    public synchronized void detenerHilo() {
        ejecutando = false;

        if (hilo != null) {
            hilo.interrupt();
            hilo = null;
        }
    }

    /**
     * Comprueba si el hilo está ejecutándose.
     *
     * @return true si el hilo está activo
     */
    public boolean estaEjecutando() {
        return ejecutando;
    }
}
