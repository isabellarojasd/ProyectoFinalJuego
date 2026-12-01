
package org.example.CONTROLLER;

import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.HashSet;
import java.util.Set;

import org.example.ARCHIVOS.GestorRanking;
import org.example.BACK.Jugador;
import org.example.BACK.Partida;
import org.example.FRONT.*;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * Coordina la navegacion entre las pantallas del videojuego
 * y conecta la interfaz con el controlador de cada partida.
 *
 * Administra las entradas del teclado para controlar el movimiento
 * y las habilidades especiales del personaje.
 *
 * @author Equipo Luciernaga Nocturna
 * @version 1.0
 */
public class ControladorNavegacion {

    private final VentanaPrincipal ventana;
    private final VentanaBienvenida bienvenida;
    private final VentanaInstrucciones instrucciones;
    private final VentanaNombre nombre;
    private final PanelJuego panelJuego;
    private final VentanaGameOver gameOver;

    private final Set<Integer> teclasPresionadas = new HashSet<>();

    private final GestorRanking gestorRanking;
    private final ControladorSonido sonido;

    private ControladorJuego controladorJuego;

    /**
     * Construye el controlador de navegacion e inicializa
     * las pantallas, los eventos y los controles del teclado.
     *
     * @param integrantes informacion de los integrantes del equipo.
     */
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
     * Conecta los botones de navegacion de las diferentes pantallas.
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
     * Muestra la pantalla para ingresar el nombre del jugador.
     */
    private void mostrarNombre() {

        nombre.limpiar();
        ventana.mostrarPantalla(VentanaPrincipal.NOMBRE);
        nombre.getCampoNombre().requestFocusInWindow();
    }

    /**
     * Crea e inicia una nueva partida.
     * Limpia las teclas registradas antes de comenzar.
     */
    private void comenzarPartida() {

        teclasPresionadas.clear();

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
     * Actualiza los elementos graficos de la partida.
     *
     * @param partida partida cuyo estado se mostrara en pantalla.
     */
    private void actualizarVista(Partida partida) {

        AdaptadorVista.actualizar(partida, panelJuego);
    }

    /**
     * Registra el resultado de la partida y muestra
     * la pantalla final con la informacion del ranking.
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
     * Regresa al inicio y prepara la interfaz
     * para comenzar una nueva partida.
     */
    private void volverAlInicio() {

        teclasPresionadas.clear();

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
     * Configura las teclas de movimiento y la activacion del DASH.
     * Tambien controla la perdida del foco de la ventana.
     */
    private void configurarTeclado() {

        InputMap input = panelJuego.getInputMap(
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );

        ActionMap actions = panelJuego.getActionMap();

        registrarTecla(input, actions, KeyEvent.VK_UP,
                "arriba", 0, -1);

        registrarTecla(input, actions, KeyEvent.VK_DOWN,
                "abajo", 0, 1);

        registrarTecla(input, actions, KeyEvent.VK_LEFT,
                "izquierda", -1, 0);

        registrarTecla(input, actions, KeyEvent.VK_RIGHT,
                "derecha", 1, 0);

        // Registra la activacion del DASH con la barra espaciadora.
        registrarDash(input, actions);

        // Evita que queden teclas activas si el usuario cambia de ventana.
        ventana.addWindowFocusListener(new WindowAdapter() {

            @Override
            public void windowLostFocus(WindowEvent e) {

                teclasPresionadas.clear();

                if (controladorJuego != null) {
                    controladorJuego.detenerMovimiento();
                }
            }
        });
    }

    /**
     * Registra los eventos de presion y liberacion de una tecla.
     *
     * @param input mapa de entradas del componente.
     * @param actions mapa de acciones del componente.
     * @param codigoTecla codigo de la tecla del teclado.
     * @param nombreAccion identificador de la accion.
     * @param dx direccion horizontal asociada.
     * @param dy direccion vertical asociada.
     */
    private void registrarTecla(
            InputMap input,
            ActionMap actions,
            int codigoTecla,
            String nombreAccion,
            int dx,
            int dy) {

        String accionPresionar = nombreAccion + "Presionar";
        String accionSoltar = nombreAccion + "Soltar";

        input.put(
                KeyStroke.getKeyStroke(codigoTecla, 0, false),
                accionPresionar
        );

        input.put(
                KeyStroke.getKeyStroke(codigoTecla, 0, true),
                accionSoltar
        );

        actions.put(accionPresionar, new AbstractAction() {

            @Override
            public void actionPerformed(ActionEvent e) {

                teclasPresionadas.add(codigoTecla);
                actualizarMovimiento();
            }
        });

        actions.put(accionSoltar, new AbstractAction() {

            @Override
            public void actionPerformed(ActionEvent e) {

                teclasPresionadas.remove(codigoTecla);
                actualizarMovimiento();
            }
        });
    }

    /**
     * Registra la barra espaciadora para activar el DASH.
     * Evita activaciones repetidas mientras la tecla permanece presionada.
     *
     * @param input mapa de entradas del componente.
     * @param actions mapa de acciones del componente.
     */
    private void registrarDash(InputMap input, ActionMap actions) {

        input.put(
                KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0, false),
                "dashPresionar"
        );

        input.put(
                KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0, true),
                "dashSoltar"
        );

        actions.put("dashPresionar", new AbstractAction() {

            @Override
            public void actionPerformed(ActionEvent e) {

                // Solo activa el DASH en la primera pulsacion.
                if (teclasPresionadas.add(KeyEvent.VK_SPACE)
                        && controladorJuego != null) {

                    controladorJuego.activarDash();
                }
            }
        });

        actions.put("dashSoltar", new AbstractAction() {

            @Override
            public void actionPerformed(ActionEvent e) {

                teclasPresionadas.remove(KeyEvent.VK_SPACE);
            }
        });
    }

    /**
     * Calcula la direccion del personaje segun las flechas
     * que se encuentran presionadas en ese momento.
     */
    private void actualizarMovimiento() {

        if (controladorJuego == null) {
            return;
        }

        int dx = 0;
        int dy = 0;

        if (teclasPresionadas.contains(KeyEvent.VK_LEFT)) {
            dx--;
        }

        if (teclasPresionadas.contains(KeyEvent.VK_RIGHT)) {
            dx++;
        }

        if (teclasPresionadas.contains(KeyEvent.VK_UP)) {
            dy--;
        }

        if (teclasPresionadas.contains(KeyEvent.VK_DOWN)) {
            dy++;
        }

        if (dx == 0 && dy == 0) {
            controladorJuego.detenerMovimiento();
        } else {
            controladorJuego.moverLuciernaga(dx, dy);
        }
    }
}
