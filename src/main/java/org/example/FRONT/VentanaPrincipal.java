
package org.example.FRONT;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JLabel;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Font;

/**
 * Ventana principal del videojuego Luciérnaga Nocturna.
 * Administra la navegación entre las diferentes pantallas.
 */
public class VentanaPrincipal extends JFrame {

    private static final String BIENVENIDA = "BIENVENIDA";
    private static final String INSTRUCCIONES = "INSTRUCCIONES";
    private static final String NOMBRE = "NOMBRE";
    private static final String JUEGO = "JUEGO";
    private static final String GAME_OVER = "GAME_OVER";

    private final CardLayout administradorTarjetas;
    private final JPanel contenedorPrincipal;

    /**
     * Construye y configura la ventana principal.
     */
    public VentanaPrincipal() {
        setTitle("Luciérnaga Nocturna");
        setSize(900, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        administradorTarjetas = new CardLayout();
        contenedorPrincipal = new JPanel(administradorTarjetas);

        inicializarPantallas();

        add(contenedorPrincipal);

        mostrarBienvenida();
    }

    /**
     * Inicializa las tarjetas que contendrán las pantallas.
     */
    private void inicializarPantallas() {
        contenedorPrincipal.add(
                crearPantallaTemporal("Pantalla de bienvenida"),
                BIENVENIDA
        );

        contenedorPrincipal.add(
                crearPantallaTemporal("Pantalla de instrucciones"),
                INSTRUCCIONES
        );

        contenedorPrincipal.add(
                crearPantallaTemporal("Pantalla de ingreso de nombre"),
                NOMBRE
        );

        contenedorPrincipal.add(
                crearPantallaTemporal("Pantalla del juego"),
                JUEGO
        );

        contenedorPrincipal.add(
                crearPantallaTemporal("Pantalla Game Over"),
                GAME_OVER
        );
    }

    /**
     * Crea una pantalla provisional mientras se desarrollan
     * los paneles definitivos.
     *
     * @param mensaje texto que identifica la pantalla
     * @return panel provisional
     */
    private JPanel crearPantallaTemporal(String mensaje) {
        JPanel panel = new JPanel();
        panel.setBackground(new Color(15, 25, 35));

        JLabel etiqueta = new JLabel(mensaje);
        etiqueta.setForeground(Color.WHITE);
        etiqueta.setFont(new Font("Arial", Font.BOLD, 24));

        panel.add(etiqueta);

        return panel;
    }

    /**
     * Muestra la pantalla de bienvenida.
     */
    public void mostrarBienvenida() {
        administradorTarjetas.show(contenedorPrincipal, BIENVENIDA);
    }

    /**
     * Muestra la pantalla de instrucciones.
     */
    public void mostrarInstrucciones() {
        administradorTarjetas.show(contenedorPrincipal, INSTRUCCIONES);
    }

    /**
     * Muestra la pantalla de ingreso del nombre.
     */
    public void mostrarNombre() {
        administradorTarjetas.show(contenedorPrincipal, NOMBRE);
    }

    /**
     * Muestra la pantalla principal del videojuego.
     */
    public void mostrarJuego() {
        administradorTarjetas.show(contenedorPrincipal, JUEGO);
    }

    /**
     * Muestra la pantalla de Game Over.
     */
    public void mostrarGameOver() {
        administradorTarjetas.show(contenedorPrincipal, GAME_OVER);
    }
}
