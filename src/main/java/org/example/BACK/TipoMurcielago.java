
package org.example.BACK;

/**
 * Define los tipos de comportamiento de los murcielagos
 * presentes en Luciernaga Nocturna.
 *
 * Cada tipo determina la estrategia de movimiento y ataque
 * que utilizara el enemigo durante la partida.
 *
 * @author Equipo Luciernaga Nocturna
 * @version 1.0
 */
public enum TipoMurcielago {

    /**
     * Murcielago que se desplaza horizontalmente
     * atravesando el escenario.
     */
    PATRULLERO,

    /**
     * Murcielago que detecta y persigue
     * la posicion de la luciernaga.
     */
    PERSEGUIDOR,

    /**
     * Murcielago que permanece oculto en un arbusto
     * hasta detectar la proximidad de la luciernaga.
     */
    EMBOSCADA
}
