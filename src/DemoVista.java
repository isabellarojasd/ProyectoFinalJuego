import controlador.ControladorSonido;
import vista.ElementoVisual;
import vista.PanelJuego;
import vista.TipoElemento;
import vista.VentanaBienvenida;
import vista.VentanaGameOver;
import vista.VentanaInstrucciones;
import vista.VentanaNombre;
import vista.VentanaPrincipal;

import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * DEMO TEMPORAL de la parte Vista. Muestra todas las pantallas funcionando con
 * datos falsos (las flechas mueven la luciérnaga; los murciélagos y el polen
 * son decorativos). Cuando exista el modelo real, el ControladorJuego de
 * tu compañero reemplaza a esta clase y esta se puede borrar.
 */
public class DemoVista {

    private static int lx = 380;
    private static int ly = 300;
    private static boolean izq;
    private static boolean der;
    private static boolean arr;
    private static boolean abj;
    private static int segundos;
    private static Timer reloj;
    private static Timer bucle;

    /**
     * Punto de entrada de la demo.
     *
     * @param args no se usan
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(DemoVista::iniciar);
    }

    private static void iniciar() {
        VentanaPrincipal ventana = new VentanaPrincipal();
        VentanaBienvenida bienvenida = new VentanaBienvenida("Nombre 1 y Nombre 2");
        VentanaInstrucciones instrucciones = new VentanaInstrucciones();
        VentanaNombre nombre = new VentanaNombre();
        PanelJuego juego = new PanelJuego();
        VentanaGameOver gameOver = new VentanaGameOver();
        ControladorSonido sonido = new ControladorSonido();

        ventana.agregarPantalla(bienvenida, VentanaPrincipal.BIENVENIDA);
        ventana.agregarPantalla(instrucciones, VentanaPrincipal.INSTRUCCIONES);
        ventana.agregarPantalla(nombre, VentanaPrincipal.NOMBRE);
        ventana.agregarPantalla(juego, VentanaPrincipal.JUEGO);
        ventana.agregarPantalla(gameOver, VentanaPrincipal.GAME_OVER);

        // Navegación (esto es lo que hará el controlador real)
        bienvenida.getBtnJugar().addActionListener(e -> ventana.mostrarPantalla(VentanaPrincipal.NOMBRE));
        bienvenida.getBtnInstrucciones().addActionListener(e -> ventana.mostrarPantalla(VentanaPrincipal.INSTRUCCIONES));
        instrucciones.getBtnVolver().addActionListener(e -> ventana.mostrarPantalla(VentanaPrincipal.BIENVENIDA));
        instrucciones.getBtnJugar().addActionListener(e -> ventana.mostrarPantalla(VentanaPrincipal.NOMBRE));
        nombre.getBtnVolver().addActionListener(e -> ventana.mostrarPantalla(VentanaPrincipal.BIENVENIDA));
        nombre.getBtnComenzar().addActionListener(e -> {
            if (nombre.getNombre().isEmpty()) {
                nombre.mostrarError("Escribe tu nombre para continuar");
                return;
            }
            empezarDemo(ventana, juego, gameOver, sonido, nombre.getNombre());
        });
        gameOver.getBtnInicio().addActionListener(e -> {
            nombre.limpiar();
            sonido.reproducir(ControladorSonido.INICIO);
            ventana.mostrarPantalla(VentanaPrincipal.BIENVENIDA);
        });

        configurarTeclas(juego);
        ventana.mostrarPantalla(VentanaPrincipal.BIENVENIDA);
        ventana.setVisible(true);
        sonido.reproducir(ControladorSonido.INICIO);
    }

    private static void empezarDemo(VentanaPrincipal ventana, PanelJuego juego, VentanaGameOver gameOver,
                                    ControladorSonido sonido, String jugador) {
        lx = 380;
        ly = 300;
        segundos = 0;
        ventana.mostrarPantalla(VentanaPrincipal.JUEGO);
        juego.requestFocusInWindow();
        sonido.reproducirEnBucle(ControladorSonido.JUEGO);

        reloj = new Timer(1000, e -> segundos++);
        reloj.start();

        bucle = new Timer(16, e -> {
            int paso = 5;
            if (izq) lx -= paso;
            if (der) lx += paso;
            if (arr) ly -= paso;
            if (abj) ly += paso;
            lx = Math.max(0, Math.min(736, lx));
            ly = Math.max(0, Math.min(536, ly));

            int vaiven = (int) (Math.sin(System.currentTimeMillis() / 500.0) * 120);
            List<ElementoVisual> lista = new ArrayList<>();
            lista.add(new ElementoVisual(TipoElemento.LUCIERNAGA, lx, ly, 64, 64));
            lista.add(new ElementoVisual(TipoElemento.MURCIELAGO, 300 + vaiven, 120, 80, 56));
            lista.add(new ElementoVisual(TipoElemento.MURCIELAGO, 500 - vaiven, 420, 80, 56));
            lista.add(new ElementoVisual(TipoElemento.POLEN, 150, 250, 40, 40));
            lista.add(new ElementoVisual(TipoElemento.POLEN, 620, 200, 40, 40));
            lista.add(new ElementoVisual(TipoElemento.ROCIO, 200, 470, 40, 40));
            lista.add(new ElementoVisual(TipoElemento.FLOR_SOLAR, 650, 480, 52, 52));
            juego.setElementos(lista);
            boolean dorada = (segundos / 4) % 2 == 1; // demo: alterna cada 4 s
            juego.setMarcador(jugador, segundos * 30, 3 - (segundos / 5) % 3, segundos, dorada, 8 - segundos % 4);
            juego.repaint();

            if (segundos >= 12) { // la demo termina sola a los 12 s
                terminarDemo(ventana, gameOver, sonido, jugador);
            }
        });
        bucle.start();
    }

    private static void terminarDemo(VentanaPrincipal ventana, VentanaGameOver gameOver,
                                     ControladorSonido sonido, String jugador) {
        bucle.stop();
        reloj.stop();
        sonido.detener(ControladorSonido.JUEGO);
        sonido.reproducir(ControladorSonido.GAME_OVER);
        gameOver.setResultado(jugador, segundos * 30, segundos);
        gameOver.setTop3(Arrays.asList("1. " + jugador + " - " + segundos * 30 + " pts - " + segundos + " s",
                "2. Ana - 240 pts - 10 s", "3. Luis - 120 pts - 6 s"));
        ventana.mostrarPantalla(VentanaPrincipal.GAME_OVER);
    }

    private static void configurarTeclas(PanelJuego juego) {
        asignar(juego, "LEFT", () -> izq = true, () -> izq = false);
        asignar(juego, "RIGHT", () -> der = true, () -> der = false);
        asignar(juego, "UP", () -> arr = true, () -> arr = false);
        asignar(juego, "DOWN", () -> abj = true, () -> abj = false);
    }

    private static void asignar(PanelJuego p, String tecla, Runnable alPresionar, Runnable alSoltar) {
        p.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("pressed " + tecla), "p" + tecla);
        p.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("released " + tecla), "r" + tecla);
        p.getActionMap().put("p" + tecla, new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { alPresionar.run(); }
        });
        p.getActionMap().put("r" + tecla, new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { alSoltar.run(); }
        });
    }
}