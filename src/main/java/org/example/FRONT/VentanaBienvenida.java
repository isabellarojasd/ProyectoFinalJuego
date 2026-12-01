package org.example.FRONT;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;

/**
 * Pantalla de bienvenida: logo UAM, título, integrantes y botones.
 * No contiene lógica; el controlador escucha los botones mediante los getters.
 */
public class VentanaBienvenida extends JPanel {

    /**
     * Atributo btnJugar (uso interno de la clase).
     */
    private final JButton btnJugar = Estilo.boton("Jugar");

    /**
     * Atributo btnInstrucciones (uso interno de la clase).
     */
    private final JButton btnInstrucciones = Estilo.boton("Instrucciones");

    /**
     * Crea la pantalla.
     *
     * @param integrantes nombres de los integrantes, mostrados bajo el título
     */
    public VentanaBienvenida(String integrantes) {
        setLayout(new BorderLayout());
        setBackground(Estilo.FONDO);

        JLabel logo = new JLabel(new ImageIcon(Recursos.imagen("Luciernaga/LogoUam/logo_uam.png")), SwingConstants.CENTER);
        logo.setBorder(BorderFactory.createEmptyBorder(30, 0, 0, 0));
        add(logo, BorderLayout.NORTH);

        JPanel centro = new JPanel();
        centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
        centro.setOpaque(false);
        centro.add(javax.swing.Box.createVerticalStrut(50));
        centro.add(Estilo.etiqueta("Luciérnaga Nocturna", 44, true, Estilo.DORADO));
        centro.add(javax.swing.Box.createVerticalStrut(10));
        centro.add(Estilo.etiqueta("Recolecta polen y escapa de los murciélagos", 18, false, Estilo.TEXTO));
        centro.add(javax.swing.Box.createVerticalStrut(40));
        centro.add(Estilo.etiqueta("Integrantes: " + integrantes, 16, false, Estilo.TEXTO));
        centro.add(Estilo.etiqueta("Programación Orientada a Objetos - UAM", 14, false, Estilo.TEXTO));
        add(centro, BorderLayout.CENTER);

        JPanel botones = new JPanel();
        botones.setOpaque(false);
        botones.setBorder(BorderFactory.createEmptyBorder(0, 0, 50, 0));
        botones.add(btnJugar);
        botones.add(btnInstrucciones);
        add(botones, BorderLayout.SOUTH);
    }

    /**
     * Devuelve el elemento descrito a continuación.
     *
     * @return botón que lleva al ingreso de nombre
     */
    public JButton getBtnJugar() { return btnJugar; }

    /**
     * Devuelve el elemento descrito a continuación.
     *
     * @return botón que lleva a las instrucciones
     */
    public JButton getBtnInstrucciones() { return btnInstrucciones; }
}