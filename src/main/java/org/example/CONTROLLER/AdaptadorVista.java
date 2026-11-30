
package org.example.CONTROLLER;

import org.example.BACK.*;
import org.example.FRONT.ElementoVisual;
import org.example.FRONT.PanelJuego;
import org.example.FRONT.TipoElemento;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapta el estado de la partida a los elementos
 * que necesita la interfaz gráfica.
 */
public class AdaptadorVista {

    private AdaptadorVista() {
        // Evita crear instancias de esta clase.
    }

    /**
     * Actualiza los elementos visuales y el marcador
     * a partir del estado actual de la partida.
     */
    public static void actualizar(Partida partida, PanelJuego panel) {

        if (partida == null || panel == null) {
            return;
        }

        synchronized (partida) {

            List<ElementoVisual> elementos = new ArrayList<>();

            Luciernaga luciernaga = partida.getLuciernaga();

            elementos.add(new ElementoVisual(
                    TipoElemento.LUCIERNAGA,
                    luciernaga.getX(),
                    luciernaga.getY(),
                    luciernaga.getAncho(),
                    luciernaga.getAlto()
            ));

            for (Murcielago murcielago : partida.getMurcielagos()) {

                if (murcielago.isActivo()) {
                    elementos.add(new ElementoVisual(
                            TipoElemento.MURCIELAGO,
                            murcielago.getX(),
                            murcielago.getY(),
                            murcielago.getAncho(),
                            murcielago.getAlto()
                    ));
                }
            }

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
