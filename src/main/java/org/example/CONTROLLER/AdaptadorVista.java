
package org.example.CONTROLLER;

import org.example.BACK.*;
import org.example.FRONT.ElementoVisual;
import org.example.FRONT.PanelJuego;
import org.example.FRONT.TipoElemento;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapta el estado de la partida a los elementos que necesita
 * la interfaz gráfica.
 *
 * Comunica los estados de movimiento, orientación, transformación
 * dorada y DASH del personaje principal.
 *
 * También controla qué enemigos deben representarse visualmente,
 * evitando mostrar los murciélagos que permanecen escondidos.
 *
 * @author Equipo Luciérnaga Nocturna
 * @version 2.0
 */
public class AdaptadorVista {

    /**
     * Constructor privado para evitar la creación de instancias
     * de esta clase.
     */
    private AdaptadorVista() {
        // Evita crear instancias de esta clase.
    }

    /**
     * Actualiza los elementos visuales y el marcador a partir
     * del estado actual de la partida.
     *
     * Los murciélagos solamente se agregan a la interfaz cuando
     * están activos y visibles.
     *
     * @param partida Partida que contiene el estado del juego.
     * @param panel Panel donde se representan los elementos visuales.
     */
    public static void actualizar(Partida partida, PanelJuego panel) {

        if (partida == null || panel == null) {
            return;
        }

        synchronized (partida) {

            List<ElementoVisual> elementos = new ArrayList<>();

            Luciernaga luciernaga = partida.getLuciernaga();

            boolean enMovimiento = luciernaga.estaEnMovimiento();
            boolean dashActivo = luciernaga.estaEnDash();

            // Actualiza la orientación normal del personaje.
            if (enMovimiento) {

                int dx = luciernaga.getDireccionX();
                int dy = luciernaga.getDireccionY();

                if (Math.abs(dx) >= Math.abs(dy) && dx != 0) {

                    panel.setOrientacionLuciernaga(
                            dx > 0 ? "derecha" : "izquierda"
                    );

                } else if (dy != 0) {

                    panel.setOrientacionLuciernaga(
                            dy > 0 ? "frente" : "espalda"
                    );
                }
            }

            // Comunica el estado del DASH al panel.
            panel.setDashActivo(dashActivo);

            // Actualiza la orientación específica del DASH.
            if (dashActivo) {

                int dxDash = luciernaga.getDireccionDashX();
                int dyDash = luciernaga.getDireccionDashY();

                if (Math.abs(dxDash) >= Math.abs(dyDash)
                        && dxDash != 0) {

                    panel.setOrientacionDash(
                            dxDash > 0 ? "derecha" : "izquierda"
                    );

                } else if (dyDash != 0) {

                    panel.setOrientacionDash(
                            dyDash > 0 ? "frente" : "espalda"
                    );
                }
            }

            // Agrega los arbustos antes de los personajes para dibujarlos al fondo.
            for (Arbusto arbusto : partida.getArbustos()) {

                if (arbusto.isActivo()) {
                    elementos.add(new ElementoVisual(
                            TipoElemento.ARBUSTO,
                            arbusto.getX(),
                            arbusto.getY(),
                            arbusto.getAncho(),
                            arbusto.getAlto()
                    ));
                }
            }

            // Agrega la luciérnaga con su estado de movimiento.
            elementos.add(new ElementoVisual(
                    TipoElemento.LUCIERNAGA,
                    luciernaga.getX(),
                    luciernaga.getY(),
                    luciernaga.getAncho(),
                    luciernaga.getAlto(),
                    enMovimiento
            ));

            // Agrega únicamente los murciélagos activos y visibles.
            for (Murcielago murcielago : partida.getMurcielagos()) {

                if (murcielago.isActivo() && murcielago.estaVisible()) {

                    elementos.add(new ElementoVisual(
                            TipoElemento.MURCIELAGO,
                            murcielago.getX(),
                            murcielago.getY(),
                            murcielago.getAncho(),
                            murcielago.getAlto()
                    ));
                }
            }

            // Agrega el polen si se encuentra activo.
            Polen polen = partida.getPolen();

            if (polen.isActivo()) {

                elementos.add(new ElementoVisual(
                        TipoElemento.POLEN,
                        polen.getX(),
                        polen.getY(),
                        polen.getAncho(),
                        polen.getAlto()
                ));
            }

            // Agrega el rocío si se encuentra activo.
            Rocio rocio = partida.getRocio();

            if (rocio.isActivo()) {

                elementos.add(new ElementoVisual(
                        TipoElemento.ROCIO,
                        rocio.getX(),
                        rocio.getY(),
                        rocio.getAncho(),
                        rocio.getAlto()
                ));
            }

            // Agrega la flor solar si se encuentra activa.
            FlorSolar flor = partida.getFlorSolar();

            if (flor.isActivo()) {

                elementos.add(new ElementoVisual(
                        TipoElemento.FLOR_SOLAR,
                        flor.getX(),
                        flor.getY(),
                        flor.getAncho(),
                        flor.getAlto()
                ));
            }

            Jugador jugador = partida.getJugador();

            boolean modoDorado = luciernaga.estaEnModoDorado();
            int segundosPoder = luciernaga.getSegundosRestantesPoder();

            // Actualiza los elementos y el marcador del juego.
            panel.setElementos(elementos);

            panel.setMarcador(
                    jugador.getNombre(),
                    jugador.getPuntaje(),
                    jugador.getVidas(),
                    (int) partida.getTiempoJugado(),
                    modoDorado,
                    segundosPoder
            );

            panel.repaint();
        }
    }
}
