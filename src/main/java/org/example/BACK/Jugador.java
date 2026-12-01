
package org.example.BACK;

/**
 * Representa al jugador que participa en Luciernaga Nocturna.
 * Administra su nombre, puntaje, vidas y tiempo de juego.
 *
 * @author Equipo Luciernaga Nocturna
 * @version 1.0
 */
public class Jugador {

    // Configuracion de las vidas
    private static final int VIDAS_INICIALES = 3;
    private static final int VIDAS_MAXIMAS = 3;

    // Datos del jugador
    private String nombre;
    private int puntaje;
    private int vidas;
    private long tiempoJugado;

    /**
     * Constructor del jugador.
     *
     * @param nombre nombre del jugador
     */
    public Jugador(String nombre) {

        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El nombre del jugador no puede estar vacio."
            );
        }

        this.nombre = nombre.trim();
        this.puntaje = 0;
        this.vidas = VIDAS_INICIALES;
        this.tiempoJugado = 0;
    }

    /**
     * Agrega puntos al puntaje del jugador.
     *
     * @param puntos cantidad de puntos que se agregaran
     */
    public void sumarPuntos(int puntos) {

        if (puntos > 0) {
            this.puntaje += puntos;
        }
    }

    /**
     * Resta una vida al jugador.
     */
    public void perderVida() {

        if (vidas > 0) {
            vidas--;
        }
    }

    /**
     * Recupera una vida sin superar el maximo permitido.
     */
    public void recuperarVida() {

        if (vidas < VIDAS_MAXIMAS) {
            vidas++;
        }
    }

    /**
     * Comprueba si el jugador continua con vida.
     *
     * @return true si tiene al menos una vida
     */
    public boolean estaVivo() {
        return vidas > 0;
    }

    /**
     * Actualiza el tiempo total de juego.
     *
     * @param tiempoJugado tiempo transcurrido en segundos
     */
    public void setTiempoJugado(long tiempoJugado) {

        if (tiempoJugado >= 0) {
            this.tiempoJugado = tiempoJugado;
        }
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {

        if (nombre != null && !nombre.trim().isEmpty()) {
            this.nombre = nombre.trim();
        }
    }

    public int getPuntaje() {
        return puntaje;
    }

    public int getVidas() {
        return vidas;
    }

    public long getTiempoJugado() {
        return tiempoJugado;
    }

    public int getVidasMaximas() {
        return VIDAS_MAXIMAS;
    }
}
