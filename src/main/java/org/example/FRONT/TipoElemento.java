package org.example.FRONT;

/**
 * Tipos de elementos que el panel de juego sabe dibujar.
 * La vista solo conoce el tipo para elegir el sprite; las reglas viven en el modelo.
 */
public enum TipoElemento {
    /**
     * El jugador.
     */
    LUCIERNAGA,

    /**
     * Enemigo que quita vidas.
     */
    MURCIELAGO,

    /**
     * Da puntos.
     */
    POLEN,

    /**
     * Devuelve una vida.
     */
    ROCIO,

    /**
     * Power-up que vuelve dorada a la luciérnaga.
     */
    FLOR_SOLAR
}