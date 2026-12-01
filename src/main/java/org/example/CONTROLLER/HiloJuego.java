
package org.example.CONTROLLER;

import org.example.BACK.EstadoJuego;
import org.example.BACK.Partida;

/**
 * Hilo encargado de ejecutar el ciclo principal de la partida.
 * Actualiza la lógica del juego mientras la partida esté activa.
 */
public class HiloJuego implements Runnable {

    private static final int INTERVALO_ACTUALIZACION = 16;

    private final Partida partida;
    private final Runnable accionDespuesDeActualizar;

    private volatile boolean ejecutando;
    private Thread hilo;

    /**
     * Construye el hilo principal del juego.
     *
     * @param partida partida que se va a actualizar
     * @param accionDespuesDeActualizar acción adicional después de cada actualización
     */
    public HiloJuego(Partida partida, Runnable accionDespuesDeActualizar) {
        if (partida == null) {
            throw new IllegalArgumentException("La partida no puede ser nula.");
        }

        this.partida = partida;
        this.accionDespuesDeActualizar = accionDespuesDeActualizar;
        this.ejecutando = false;
    }

    /**
     * Inicia la ejecución del hilo.
     */
    public synchronized void iniciarHilo() {
        if (ejecutando) {
            return;
        }

        ejecutando = true;
        hilo = new Thread(this, "Hilo-Principal-Juego");
        hilo.start();
    }

    /**
     * Ejecuta el ciclo principal del juego.
     */
    @Override
    public void run() {
        while (ejecutando) {
            try {
                if (partida.getEstado() == EstadoJuego.JUGANDO) {
                    partida.actualizar();

                    if (accionDespuesDeActualizar != null) {
                        accionDespuesDeActualizar.run();
                    }
                }

                Thread.sleep(INTERVALO_ACTUALIZACION);

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }

        ejecutando = false;
    }

    /**
     * Detiene la ejecución del hilo.
     */
    public synchronized void detenerHilo() {
        ejecutando = false;

        if (hilo != null) {
            hilo.interrupt();
            hilo = null;
        }
    }

    /**
     * Indica si el hilo está ejecutándose.
     *
     * @return true si está activo
     */
    public boolean estaEjecutando() {
        return ejecutando;
    }
}
