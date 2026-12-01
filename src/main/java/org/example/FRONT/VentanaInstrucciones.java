package org.example.FRONT;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Font;
import javax.swing.JLabel;

/**
 * Pantalla con las reglas del juego y los controles.
 */
public class VentanaInstrucciones extends PanelFondo {

    /**
     * Atributo btnVolver (uso interno de la clase).
     */
    private final JButton btnVolver = Estilo.boton("Volver");

    /**
     * Atributo btnJugar (uso interno de la clase).
     */
    private final JButton btnJugar = Estilo.boton("Jugar");

    /**
     * Crea la pantalla de instrucciones.
     */
    public VentanaInstrucciones() {
        setLayout(new BorderLayout());
        setBackground(Estilo.FONDO);

        JPanel centro = new JPanel();
        centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
        centro.setOpaque(false);
        centro.setBorder(BorderFactory.createEmptyBorder(30, 60, 10, 60));

        centro.add(Estilo.etiqueta("Instrucciones", 36, true, Estilo.DORADO));
        centro.add(javax.swing.Box.createVerticalStrut(20));

        String[] reglas = {
                "Muévete con las flechas del teclado.",
                "Barra espaciadora: DASH, un impulso rápido en la dirección en que te mueves",
                "(debes estar en movimiento; se recarga 4 segundos).",
                "Los murciélagos que toques con el recorrido del DASH mueren.",
                "Polen: +30 puntos.",
                "Si un murciélago te toca pierdes 1 vida (empiezas con 3).",
                "Gota de rocío: recuperas 1 vida (máximo 3).",
                "Flor solar: durante 8 segundos eres dorada, ganas doble puntaje",
                "y los murciélagos no te dañan.",
                "Cada 30 segundos los murciélagos van más rápido.",
                "Si pierdes las 3 vidas, es Game Over."
        };
        for (String regla : reglas) {
            JLabel l = Estilo.etiqueta(regla, 18, false, Estilo.TEXTO);
            l.setFont(new Font("SansSerif", Font.PLAIN, 18));
            centro.add(l);
            centro.add(javax.swing.Box.createVerticalStrut(8));
        }
        add(centro, BorderLayout.CENTER);

        JPanel botones = new JPanel();
        botones.setOpaque(false);
        botones.setBorder(BorderFactory.createEmptyBorder(0, 0, 40, 0));
        botones.add(btnVolver);
        botones.add(btnJugar);
        add(botones, BorderLayout.SOUTH);
    }

    /**
     * Devuelve el elemento descrito a continuación.
     *
     * @return botón para regresar a la bienvenida
     */
    public JButton getBtnVolver() { return btnVolver; }

    /**
     * Devuelve el elemento descrito a continuación.
     *
     * @return botón para ir directo al ingreso de nombre
     */
    public JButton getBtnJugar() { return btnJugar; }
}