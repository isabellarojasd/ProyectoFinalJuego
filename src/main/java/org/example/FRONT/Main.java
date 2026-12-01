
package org.example.FRONT;

import org.example.CONTROLLER.ControladorNavegacion;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Clase principal encargada de iniciar la aplicación
 * Luciérnaga Nocturna.
 *
 * Configura la apariencia visual de Swing y delega la inicialización
 * de la navegación al controlador correspondiente.
 */
public class Main {

    /**
     * Punto de entrada de la aplicación.
     *
     * Configura el estilo visual del sistema operativo y programa
     * la creación del controlador de navegación dentro del hilo
     * de eventos de Swing.
     *
     * @param args argumentos recibidos al ejecutar la aplicación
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
