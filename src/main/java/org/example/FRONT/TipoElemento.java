
package org.example.FRONT;

/**
 * Define los tipos de elementos que el panel de juego puede representar
 * visualmente.
 *
 * La vista utiliza estos valores para identificar qué sprite debe
 * dibujar para cada elemento.
 *
 * Las reglas y comportamientos de los elementos pertenecen al modelo,
 * por lo que este enumerado únicamente identifica sus tipos.
 */
public enum TipoElemento {

    /**
     * Representa al jugador principal del juego.
     */
    LUCIERNAGA,

    /**
     * Representa al enemigo que puede quitar vidas al jugador.
     */
    MURCIELAGO,

    /**
     * Representa el objeto recolectable que otorga puntos.
     */
    POLEN,

    /**
     * Representa el objeto que permite recuperar una vida.
     */
    ROCIO,

    /**
     * Representa el potenciador que activa el modo dorado
     * de la luciérnaga.
     */
    FLOR_SOLAR,

    ARBUSTO
}
