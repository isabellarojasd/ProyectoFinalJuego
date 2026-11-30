
package org.example.CONTROLLER;

import org.example.ARCHIVOS.GestorRanking;
import org.example.BACK.Jugador;
import org.example.BACK.Partida;
import org.example.FRONT.*;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * Coordina la navegación entre las pantallas del videojuego
 * y conecta la interfaz con el controlador de cada partida.
 */
public class ControladorNavegacion {

    private final VentanaPrincipal ventana;
    private final VentanaBienvenida bienvenida;
    private final VentanaInstrucciones instrucciones;
    private final VentanaNombre nombre;
    private final PanelJuego panelJuego;
    private final VentanaGameOver gameOver;

    private final GestorRanking gestorRanking;
    private final ControladorSonido sonido;

    private ControladorJuego controladorJuego;

    public ControladorNavegacion(String integrantes) {

        ventana = new VentanaPrincipal();

        bienvenida = new VentanaBienvenida(integrantes);
        instrucciones = new VentanaInstrucciones();
        nombre = new VentanaNombre();
        panelJuego = new PanelJuego();
        gameOver = new VentanaGameOver();

        gestorRanking = new GestorRanking();
        sonido = new ControladorSonido();

        registrarPantallas();
        configurarNavegacion();
        configurarTeclado();

        sonido.reproducirInicio();

        ventana.mostrarPantalla(VentanaPrincipal.BIENVENIDA);
        ventana.setVisible(true);
    }

    /**
     * Registra las cinco pantallas en la ventana principal.
     */
    private void registrarPantallas() {

        ventana.agregarPantalla(
                bienvenida, VentanaPrincipal.BIENVENIDA);

        ventana.agregarPantalla(
                instrucciones, VentanaPrincipal.INSTRUCCIONES);

        ventana.agregarPantalla(
                nombre, VentanaPrincipal.NOMBRE);

        ventana.agregarPantalla(
                panelJuego, VentanaPrincipal.JUEGO);

        ventana.agregarPantalla(
                gameOver, VentanaPrincipal.GAME_OVER);
    }

    /**
     * Conecta los botones de navegación.
     */
    private void configurarNavegacion() {

        bienvenida.getBtnJugar().addActionListener(e -> mostrarNombre());

        bienvenida.getBtnInstrucciones().addActionListener(
                e -> ventana.mostrarPantalla(
                        VentanaPrincipal.INSTRUCCIONES));

        instrucciones.getBtnVolver().addActionListener(
                e -> ventana.mostrarPantalla(
                        VentanaPrincipal.BIENVENIDA));

        instrucciones.getBtnJugar().addActionListener(
                e -> mostrarNombre());

        nombre.getBtnVolver().addActionListener(
                e -> ventana.mostrarPantalla(
                        VentanaPrincipal.BIENVENIDA));

        nombre.getBtnComenzar().addActionListener(
                e -> comenzarPartida());

        nombre.getCampoNombre().addActionListener(
                e -> comenzarPartida());

        gameOver.getBtnInicio().addActionListener(
                e -> volverAlInicio());
    }

    /**
     * Muestra la pantalla para ingresar el nombre.
     */
    private void mostrarNombre() {
        nombre.limpiar();
        ventana.mostrarPantalla(VentanaPrincipal.NOMBRE);
        nombre.getCampoNombre().requestFocusInWindow();
    }

    /**
     * Crea e inicia una nueva partida.
     */
    private void comenzarPartida() {

        String nombreJugador = nombre.getNombre();

        if (nombreJugador.isBlank()) {
            nombre.mostrarError("Por favor, escribe tu nombre.");
            return;
        }

        Jugador jugador = new Jugador(nombreJugador);

        controladorJuego = new ControladorJuego(
                jugador,
                this::actualizarVista,
                this::finalizarPartida
        );

        ventana.mostrarPantalla(VentanaPrincipal.JUEGO);

        panelJuego.requestFocusInWindow();

        sonido.detenerTodos();
        sonido.reproducirMusica();

        controladorJuego.iniciarPartida();
    }

    /**
     * Actualiza los elementos gráficos de la partida.
     */
    private void actualizarVista(Partida partida) {
        AdaptadorVista.actualizar(partida, panelJuego);
    }

    /**
     * Registra el resultado y muestra la pantalla final.
     */
    private void finalizarPartida() {

        if (controladorJuego == null) {
            return;
        }

        Partida partida = controladorJuego.getPartida();
        Jugador jugador = partida.getJugador();

        sonido.reproducirGameOver();

        gestorRanking.guardarPuntaje(jugador);

        gameOver.setResultado(
                jugador.getNombre(),
                jugador.getPuntaje(),
                (int) jugador.getTiempoJugado()
        );

        List<String> lineasRanking = new ArrayList<>();

        List<Jugador> ranking = gestorRanking.obtenerRanking();

        for (int i = 0; i < ranking.size(); i++) {
            Jugador jugadorRanking = ranking.get(i);

            lineasRanking.add(
                    (i + 1) + ". "
                            + jugadorRanking.getNombre()
                            + " - "
                            + jugadorRanking.getPuntaje()
                            + " puntos"
            );
        }

        gameOver.setTop3(lineasRanking);

        ventana.mostrarPantalla(VentanaPrincipal.GAME_OVER);
    }

    /**
     * Regresa al inicio y prepara la interfaz para otra partida.
     */
    private void volverAlInicio() {

        if (controladorJuego != null
                && !controladorJuego.haTerminado()) {
            controladorJuego.finalizarPartida();
        }

        controladorJuego = null;

        panelJuego.setElementos(new ArrayList<>());
        panelJuego.repaint();

        nombre.limpiar();

        sonido.detenerTodos();
        sonido.reproducirInicio();

        ventana.mostrarPantalla(VentanaPrincipal.BIENVENIDA);
    }

    /**
     * Configura las teclas de movimiento mediante Key Bindings.
     */
    private void configurarTeclado() {

        InputMap input = panelJuego.getInputMap(
                JComponent.WHEN_IN_FOCUSED_WINDOW);

        ActionMap actions = panelJuego.getActionMap();

        registrarTecla(input, actions, "UP",
                "arriba", 0, -1);

        registrarTecla(input, actions, "DOWN",
                "abajo", 0, 1);

        registrarTecla(input, actions, "LEFT",
                "izquierda", -1, 0);

        registrarTecla(input, actions, "RIGHT",
                "derecha", 1, 0);
    }

    /**
     * Registra una tecla de movimiento.
     */
    private void registrarTecla(
            InputMap input,
            ActionMap actions,
            String tecla,
            String nombreAccion,
            int dx,
            int dy) {

        input.put(
                KeyStroke.getKeyStroke("pressed " + tecla),
                nombreAccion
        );

        input.put(
                KeyStroke.getKeyStroke("released " + tecla),
                nombreAccion + "Soltar"
        );

        actions.put(nombreAccion, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (controladorJuego != null) {
                    controladorJuego.moverLuciernaga(dx, dy);
                }
            }
        });

        actions.put(nombreAccion + "Soltar", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (controladorJuego != null) {
                    controladorJuego.detenerMovimiento();
                }
            }
        });
    }
}
