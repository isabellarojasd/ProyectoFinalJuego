
package org.example.FRONT;

import org.example.CONTROLLER.ControladorNavegacion;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Clase principal que inicia el videojuego Luciérnaga Nocturna.
 */
public class Main {

    /**
     * Punto de entrada de la aplicación.
     *
     * @param args argumentos de ejecución
     */
    public static void main(String[] args) {

        try {
            UIManager.setLookAndFeel(
                    UIManager.getSystemLookAndFeelClassName()
            );
        } catch (Exception e) {
            System.err.println(
                    "No se pudo aplicar el estilo del sistema: "
                            + e.getMessage()
            );
        }

        SwingUtilities.invokeLater(() -> {
            new ControladorNavegacion(
                    "Equipo de desarrollo"
            );
        });
    }
}
