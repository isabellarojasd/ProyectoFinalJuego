package org.example.FRONT;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.Dimension;
import java.awt.Font;

/**
 * Pantalla donde el jugador escribe su nombre antes de empezar.
 */
public class VentanaNombre extends PanelFondo {

    /**
     * Atributo campoNombre (uso interno de la clase).
     */
    private final JTextField campoNombre = new JTextField(15);

    /**
     * Atributo btnComenzar (uso interno de la clase).
     */
    private final JButton btnComenzar = Estilo.boton("Comenzar");

    /**
     * Atributo btnVolver (uso interno de la clase).
     */
    private final JButton btnVolver = Estilo.boton("Volver");

    /**
     * Atributo mensaje (uso interno de la clase).
     */
    private final JLabel mensaje = Estilo.etiqueta(" ", 14, false, new java.awt.Color(255, 130, 130));

    /**
     * Crea la pantalla de ingreso de nombre.
     */
    public VentanaNombre() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Estilo.FONDO);
        setBorder(BorderFactory.createEmptyBorder(150, 0, 0, 0));

        add(Estilo.etiqueta("¿Cómo te llamas?", 36, true, Estilo.DORADO));
        add(javax.swing.Box.createVerticalStrut(30));

        campoNombre.setFont(new Font("SansSerif", Font.PLAIN, 22));
        campoNombre.setHorizontalAlignment(SwingConstants.CENTER);
        campoNombre.setMaximumSize(new Dimension(320, 40));
        campoNombre.setAlignmentX(CENTER_ALIGNMENT);
        add(campoNombre);

        add(javax.swing.Box.createVerticalStrut(10));
        add(mensaje);
        add(javax.swing.Box.createVerticalStrut(20));

        JPanel botones = new JPanel();
        botones.setOpaque(false);
        botones.add(btnVolver);
        botones.add(btnComenzar);
        add(botones);
    }

    /**
     * Devuelve el elemento descrito a continuación.
     *
     * @return el nombre escrito, sin espacios al inicio ni al final
     */
    public String getNombre() { return campoNombre.getText().trim(); }

    /**
     * Borra el campo de texto y el mensaje de error.
     */
    public void limpiar() {
        campoNombre.setText("");
        mensaje.setText(" ");
    }

    /**
     * Muestra un mensaje de error bajo el campo (por ejemplo, nombre vacío).
     *
     * @param texto el mensaje
     */
    public void mostrarError(String texto) { mensaje.setText(texto); }

    /**
     * Devuelve el elemento descrito a continuación.
     *
     * @return botón que inicia la partida
     */
    public JButton getBtnComenzar() { return btnComenzar; }

    /**
     * Devuelve el elemento descrito a continuación.
     *
     * @return botón para regresar a la bienvenida
     */
    public JButton getBtnVolver() { return btnVolver; }

    /**
     * Devuelve el elemento descrito a continuación.
     *
     * @return campo de texto (útil si el controlador quiere reaccionar a Enter)
     */
    public JTextField getCampoNombre() { return campoNombre; }
}