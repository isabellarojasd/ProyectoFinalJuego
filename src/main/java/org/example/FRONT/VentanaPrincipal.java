
package org.example.FRONT;

import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.CardLayout;

/**
 * Representa la ventana principal de la aplicación Luciérnaga Nocturna.
 *
 * Administra las diferentes pantallas del juego mediante un CardLayout,
 * permitiendo cambiar entre ellas sin necesidad de crear o cerrar
 * ventanas adicionales.
 *
 * Las pantallas se registran en un contenedor y se identifican mediante
 * nombres que permiten mostrarlas cuando sea necesario.
 */
public class VentanaPrincipal extends JFrame {

    /**
     * Identificador de la pantalla de bienvenida.
     */
    public static final String BIENVENIDA = "bienvenida";

    /**
     * Identificador de la pantalla de instrucciones.
     */
    public static final String INSTRUCCIONES = "instrucciones";

    /**
     * Identificador de la pantalla para ingresar el nombre del jugador.
     */
    public static final String NOMBRE = "nombre";

    /**
     * Identificador de la pantalla principal del juego.
     */
    public static final String JUEGO = "juego";

    /**
     * Identificador de la pantalla de finalización de la partida.
     */
    public static final String GAME_OVER = "gameover";

    /**
     * Administrador encargado de controlar la visualización
     * de las diferentes pantallas.
     */
    private final CardLayout cards = new CardLayout();

    /**
     * Contenedor que almacena todas las pantallas de la aplicación.
     */
    private final JPanel contenedor = new JPanel(cards);

    /**
     * Construye la ventana principal de la aplicación.
     *
     * Configura el título, las dimensiones, el comportamiento
     * al cerrar y la ubicación centrada en la pantalla.
     */
    public VentanaPrincipal() {

        setTitle("Luciérnaga Nocturna");

        setDefaultCloseOperation(EXIT_ON_CLOSE);

        setResizable(false);

        contenedor.setPreferredSize(
                new java.awt.Dimension(800, 600)
        );

        add(contenedor);

        pack();

        setLocationRelativeTo(null);
    }

    /**
     * Registra una pantalla dentro del contenedor principal.
     *
     * @param panel panel que representa la pantalla que se desea agregar
     * @param nombre identificador utilizado para mostrar posteriormente
     *               la pantalla
     */
    public void agregarPantalla(JPanel panel, String nombre) {

        contenedor.add(panel, nombre);
    }

    /**
     * Muestra una pantalla que previamente fue registrada.
     *
     * Utiliza el identificador asociado a cada panel para realizar
     * el cambio de pantalla mediante CardLayout.
     *
     * @param nombre identificador de la pantalla que se desea mostrar
     */
    public void mostrarPantalla(String nombre) {

        cards.show(contenedor, nombre);
    }
}
