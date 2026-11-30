
package org.example.FRONT;

import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.CardLayout;

/**
 * Ventana única de la aplicación. Cambia de pantalla con un CardLayout,
 * así "Volver al inicio" no necesita cerrar ni abrir ventanas.
 */
public class VentanaPrincipal extends JFrame {

    /**
     * Nombre de la pantalla de bienvenida.
     */
    public static final String BIENVENIDA = "bienvenida";

    /**
     * Nombre de la pantalla de instrucciones.
     */
    public static final String INSTRUCCIONES = "instrucciones";

    /**
     * Nombre de la pantalla de ingreso de nombre.
     */
    public static final String NOMBRE = "nombre";

    /**
     * Nombre de la pantalla de juego.
     */
    public static final String JUEGO = "juego";

    /**
     * Nombre de la pantalla de game over.
     */
    public static final String GAME_OVER = "gameover";

    /**
     * Atributo cards (uso interno de la clase).
     */
    private final CardLayout cards = new CardLayout();

    /**
     * Atributo contenedor (uso interno de la clase).
     */
    private final JPanel contenedor = new JPanel(cards);

    /**
     * Crea la ventana de 800x600 centrada en la pantalla.
     */
    public VentanaPrincipal() {
        setTitle("Luciérnaga Nocturna");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        contenedor.setPreferredSize(new java.awt.Dimension(800, 600));
        add(contenedor);
        pack();
        setLocationRelativeTo(null);
    }

    /**
     * Registra una pantalla.
     *
     * @param panel la pantalla
     * @param nombre identificador con el que se mostrará después
     */
    public void agregarPantalla(JPanel panel, String nombre) {
        contenedor.add(panel, nombre);
    }

    /**
     * Muestra una pantalla ya registrada.
     *
     * @param nombre identificador con el que se mostrará
     */
    public void mostrarPantalla(String nombre) {
        cards.show(contenedor, nombre);
    }
}
